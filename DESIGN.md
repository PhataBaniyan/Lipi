# Lipi design language

The redesign brief, kept in the repo so every change follows one spec. AGENTS.md still holds the engineering rules; this file holds the visual ones.

## Point of view

Lipi's identity is in the product, not the theme: **paper, ink, sage on cream, and the handwriting gesture**. Expressive is about *emphasis* (one hero per screen) and *emotion* in the surface you touch most, not more colour and bounce.

> **Lipi is a writing surface, not a document manager.** The page is the brightest thing on screen, the chrome is ink, and the gesture the UI celebrates is a stroke being made.

Rules: keep the palette and Geist; stop using one rounded rectangle for everything; replace docked rows with floating, collapsing controls; selection changes *shape*, not just tint; animate the chrome, never the ink canvas; spend hero moments on the first-run writing gesture and the New-note page preview.

## Shape

- One ownable silhouette: **the folded page corner** (a rounded rectangle with one corner folded), echoing the mark. Use it for the FAB, dialog corners, sheet headers, selected segments and tile badges. Never on text fields or paragraph containers.
- Shape by role: **tools = pill**, **created objects = page corner**, **content = soft rectangle**, **badges = small circle/arch**.
- `MaterialShapes` only for decoration (badges, avatars, empty art), one or two per screen.

## Colour

- **Paper first.** Light mode: cards and panels are cream paper, not pure white; white is reserved for the page you write on so it stays the brightest surface.
- **Ink chrome.** The tool rail and reader bar may be ink-dark with cream glyphs even in light mode. Dark mode is an ink theme (warm green-black), never grey or pure black.
- Keep sage as primary, add exactly one warm tertiary (graphite or clay). No rainbow accents and **no dynamic colour**.

## Typography

- Keep Geist as the UI face. A handwritten accent (Caveat/Kalam) only for the "Lipi" wordmark and one hero line per screen; never for labels, buttons, body or settings.
- Use the emphasized roles: `headlineLargeEmphasized` for the library title, `titleLargeEmphasized` for section headers, `labelLargeEmphasized` for segments. Three levels per screen is enough.
- Increase size contrast: display-scale titles next to 11-12 sp metadata. Tighten display letter spacing (-0.5 to -1 sp). Tabular figures for page counts, percentages and dates.

## Motion

- `MotionScheme.expressive()` is set. `defaultSpatialSpec()` for moves/morphs, `fastEffectsSpec()` for fades/tints, `slowSpatialSpec()` only for hero moments.
- Signature language: **"ink draws, paper lands."** Things appear by being drawn (path progress), paper settles (tiny rotation to 0 plus a spring), selections are circled, panels use shared-axis motion. Not everything scales and bounces.
- Container transforms (`sharedBounds`) for tile to editor, book to reader, template to preview, caller to dialog. Note shared elements do not cross `Dialog`/`ModalBottomSheet` windows ([Compose docs](https://developer.android.com/develop/ui/compose/animation/shared-elements)); animate those from the invoking position instead.
- Respect reduced motion. Never animate canvas content or page bitmaps.

## Surfaces

### Library (`NotebookHome.kt`, `HomeSections.kt`, `HomeSidebar.kt`, `HomeBoards.kt`)
- **P0** Collapsing `MediumFlexibleTopAppBar` instead of the large bar. Filter chips become a connected `ButtonGroup` of `ToggleButton`s (All / Notes / Canvas / Books / Live): the selected segment is a filled pill and widens, the rest stay tonal. Selection mode becomes a `HorizontalFloatingToolbar` with a `ButtonGroup` (Move, Favourite) and a `SplitButton` for Delete. Empty state is a paper hero: blank page card in the page-corner shape with a dotted pen path that draws the Lipi mark once, plus a two-item button group (New notebook / New canvas). `LoadingIndicator` for waits, `LinearWavyProgressIndicator` for import progress.
- **P1** A silhouette per object type: notebook = page corner, canvas = dot grid with a pill infinity badge, book = spine edge. At >= 840 dp use `WideNavigationRail` and a `ListDetailPaneScaffold` with the folder tree as supporting pane (phone keeps the short navigation bar). Tile to editor opens with `SharedTransitionLayout` + `Modifier.sharedBounds(...)`.
- **P2** Section headers in `titleLargeEmphasized` with a hairline that draws left-to-right; folder counts in tabular figures.

### New-note / new-canvas sheets (`NewNoteSheet.kt`, `NewCanvasSheet.kt`)
- **P0** The live preview is the hero and redraws with a short stroke animation on every choice (`PathMeasure` progress, `defaultSpatialSpec()`); tile to preview via `sharedBounds`. Template tabs become a connected toggle button group; template tiles toggle with a shape change. 
- **P1** Size/orientation become button groups; paper colour becomes swatch toggle buttons (dropdowns only for long lists). Create pinned as a `SplitButton` in a `HorizontalFloatingToolbar` ("Create", "Create and open").
- **P2** On tablets the sheet is a `SupportingPaneScaffold` with the preview in the main pane.

### Editor chrome (`NotebookEditor.kt`, `NoteToolbox.kt`, `NotebookChrome.kt`, `BrushPresets.kt`, `NotebookPanels.kt`, `DrawingToolsUi.kt`)
- **P0** Collapse the toolbox to the selected tool plus a vibrant pen button (ink colour and width preview), expanding on tap. Selection actions become a `HorizontalFloatingToolbar` with a `ButtonGroup` (Convert to text, Cut, Move) and overflow.
- **P1** The selected pen morphs into a pill with colour and width, the rest are small circles; eraser modes are connected toggle buttons. Panels enter with `AnimatedContent` shared-axis motion, morphing out of the toolbar. Zoom controls become a floating toolbar (keep the logarithmic mapping).
- **P2** Focus mode is truly edge-to-edge; page changes animate only the chrome.

### Reader (`ReaderActivity.kt`, `ReaderChrome.kt`, `ReaderSelectionToolbar.kt`, `ReaderMarkEditor.kt`, `ReaderBookmarks.kt`, `ReaderSplitPane.kt`)
- **P0** Connected pen toggle group where the selected pen grows into a pill with its stroke preview. Read/Annotate and page navigation as `ButtonGroup` + `SplitButton` (prev | next).
- **P1** `LoadingIndicator` for page waits. Book cover to reader via `sharedBounds`.
- **P2** Annotation list rows as expressive segmented list items; mark modes as shape-morphing toggles.

### Settings, dialogs, onboarding (`HomeScreens.kt`, `HomeSettings.kt`, `BackupSettingsScreen.kt`, `FolioComponents.kt`)
- **P0** Each settings group is a stacked paper sheet in the page-corner shape with an emphasized label (rows stay 64 dp). Theme/corners/view become button groups when there are <= 4 options. Dialogs get the page-corner shape and a button-group footer. Onboarding hero: **"Write your first line."** on a real small canvas, kept as the first note.
- **P1** Accent swatches get a hand-drawn ring and ink-blot preview, morphing on pick. About draws the Lipi mark once on entry; privacy is a paper note. Empty Recent/Favourites/folder/search states share the paper-sheet art. Profession picker is illustrated.
- **P2** Reset moves into a separated danger sheet with a confirm button group. Loading nib animation shortens to about 900 ms.

## Anti-patterns

1. One rounded rectangle for every object; an all-pill UI.
2. Stock top bar (menu, centred title, three icons) and a plus FAB with a generic menu.
3. A filter-chip row as the only structure; a four-icon bottom bar on tablets.
4. Generic empty state (44 dp line icon, bold line, grey hint).
5. Expressive shapes everywhere (cookie avatars, scalloped chips, wavy everything): it reads as a Material demo.
6. Dynamic colour / wallpaper palette.
7. Handwriting fonts for UI copy; script everywhere.
8. Springy motion on every dense tool interaction; expressive as decoration.
9. Card-in-card tonal stacks with no informational purpose.
10. Novelty replacing familiar patterns (lists, text fields, navigation).
11. Glassmorphism, gradients and huge blur shadows.

## Sources

- M3 Expressive: https://m3.material.io/blog/building-with-m3-expressive, https://m3.material.io/styles/motion/overview/how-it-works
- Research: https://design.google/library/expressive-material-design-google-research
- Compose Material 3 1.5.0: https://developer.android.com/jetpack/androidx/releases/compose-material3
- Compose adaptive layouts: https://developer.android.com/develop/ui/compose/layouts/adaptive
- Shared element transitions: https://developer.android.com/develop/ui/compose/animation/shared-elements
- Goodnotes redesign: https://goodnotes.com/blog/the-new-goodnotes
- Samsung Notes One UI 8.5: https://sammobile.com/news/here-is-how-one-ui-8-5-is-reshaping-samsung-notes
- Concepts canvas: https://concepts.app/en/tutorials/working-with-your-infinite-canvas
