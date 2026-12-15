---
title: Modules
description: How Folio's code is split across its Gradle modules and the rules that keep it organised.
---

Folio ships on Android only. `apps/mobile` is one Gradle build with three modules: `shared` (an Android library with the library UI and pure logic), `spatial` (a plain Kotlin JVM library) and `androidApp` (the application).

## Today

| Module | Type | What lives there | May import |
|---|---|---|---|
| `shared` | Android library (`com.android.library`, Jetpack Compose) | Home screens, folder editor, backup settings UI, templates, reader models, brand (`FolioBrand`), pure utils (`TextUtils.kt`), its strings and fonts (`src/main/res`) | Kotlin stdlib, AndroidX Compose and lifecycle, `android.*` only where the UI needs it |
| `spatial` | Kotlin JVM library (`org.jetbrains.kotlin.jvm`) | `RTree<T>`, a dynamic R-tree for 2D boxes (port of RBush, MIT); nothing Folio-specific | Kotlin stdlib only |
| `androidApp` | Android application | Activities, editor, ink engine, storage (SQLite + `org.json`), files and backups, PDF/EPUB engines, OCR, in-app updates | Anything |

`shared` is a library, so it can use Android APIs, but its models and helpers stay plain Kotlin: only the Compose UI touches `android.*`. `spatial` has no Android dependency at all, so it stays reusable outside the app.

## Rules

1. **Put logic that doesn't need Android in `shared`.** Models, validation, sorting, search, text and geometry helpers belong there; `androidApp` calls them.
2. **Keep platform services in `androidApp`.** Activities, storage, files, the reader and the ink engine live there. `shared` takes plain values through its APIs; avoid passing `Context` or Android framework types through them.
3. **One helper, one place.** Shared helpers go in `shared/src/main/kotlin` (`TextUtils.kt`); Android view helpers go in `androidApp/ViewUtils.kt` (`dp()`, `ReaderChromeBands`). Search before adding a new one.
4. **Lifetimes.** ViewModels hold the `Application`, never an Activity or View. Objects with listeners (`PlayUpdates`, `PenSettings`, preference listeners) register once and unregister in `onDestroy`/`onCleared`. Views cancel their coroutine scopes in `onDetachedFromWindow`. Native handles (Pdfium, MediaRecorder, Readium publications) are closed by their owner.
5. **No work on the main thread** beyond layout and drawing: storage, JSON, rendering PDFs and OCR run on worker threads or `Dispatchers.IO`.
6. **Spatial queries use the R-tree.** "Which strokes are near this point or in this box" goes through `StrokeIndex.near` (padded by the tool's reach, then the tool's exact test), not a loop over the page; other items that need it use `RTree` from `:spatial`. Not for work that visits every stroke anyway (drawing, saving), for a handful of items, or off the main thread with the page's index (it is main-thread only). Each new user gets a full-scan comparison in `StrokeIndexTest`.

## Strings and other resources

`shared` keeps its strings, fonts, drawables and assets as ordinary Android resources (`src/main/res/values*/strings*.xml`, `res/font`, `res/drawable`, `assets/licenses`), read with `stringResource(R.string.…)`, `pluralStringResource(R.plurals.…)` and `painterResource(R.drawable.…)` from `androidx.compose.ui.res`, like `androidApp`. Translate every language folder together: a missing entry falls back to English.

## Performance notes

- Release builds run R8 (`isMinifyEnabled`, `isShrinkResources`). Keep rules for JNI and reflective libraries (Pdfium, zstd, Jetpack Ink, PDFBox, Readium, ML Kit) are in `androidApp/proguard-rules.pro`. After adding a library, test the release build: R8 problems only show up there (ML Kit OCR broke until its rules were added).
- Stroke points are stored with 5 decimals. Full float precision made pages about twice as large and pushed `org.json` onto its slow `BigInteger` path; a debug build took ~40 s to open a 1.6 MB library on a loaded emulator.
- Debug builds are much slower than release on ART. Judge performance on `just release`.
- Spray ink (`NaturalMediaRenderer`) draws 12 circles per dab, a dab per `max(.7, width*.08)` units of path. Recording a page of it runs on the main thread (`CompletedInkPageCache`), and a page of thousands of dense strokes caused ANRs ("Input dispatching timed out" inside `drawCircle`). Dabs outside the canvas clip are skipped (their seeds still advance, so pixels are unchanged), one `Random` is reseeded per dab, and `CompletedInkPageCache.SPRAY_DAB_BUDGET` (100,000 dabs per recording) makes the spray past it lighter (4x the spacing). Pages under the budget render exactly as before. `SprayRenderPerfTest` pins pixel equality with the old loop.
- A page's strokes are kept in an R-tree (`StrokeIndex` over `:spatial`'s `RTree`) so the eraser, lasso, Fill, scribble, taps and connectors look only at the strokes near them. It is built on a worker for pages of 256 strokes or more and kept in step on the main thread; until it is ready, tools walk the page. See `investigations/heavy-page-anr.md` for measurements.
- Known hot spots, in order of payoff:
  1. `NotebookStorage.load()` parses every page of every notebook at startup. Load notebook summaries first and pages on open.
  2. `NotebookEditor` is one large composable; splitting the toolbar, rail and sheets would limit recomposition.
  3. `InkCanvasView.onDraw` allocates per frame (`PageOrder.objects`); cache per page revision.
  4. Library thumbnails render on every launch; cache them on disk by page revision.
