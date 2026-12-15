# Lipi brand kit

Version 1.0, October 2026. The full guide is in Spanish: [`docs/GUIA_DE_MARCA.md`](docs/GUIA_DE_MARCA.md) and [`docs/Folio_Guia_de_Marca.pdf`](docs/Folio_Guia_de_Marca.pdf). An English summary is on the docs site ([Brand](../../docs/brand.md)).

![Variants](preview/Folio_Brand_Preview.png)

| Folder | What |
|---|---|
| `svg/` | Vector masters: the Lipi mark (`lipi-icon-primary.svg`), and the Folio kit's icons, symbols, lockups and Play Store art (legacy) |
| `png/` | Folio kit exports at 48, 96, 192, 512 and 1024 px, lockups, Play Store 512 (legacy) |
| `android/res/` | Folio kit adaptive launcher icon with monochrome layer, plus legacy mipmaps |
| `docs/` | Brand guide (Markdown and PDF) |
| `preview/` | Variant sheet |
| `candidates/` | The Lipi mark in SVG and PNG |
| `legacy/` | The earlier generated concepts (A, B, C) and their Python generator; kept for reference, no longer used |

## The Lipi mark

The source is [`candidates/lipi-logo.svg`](candidates/lipi-logo.svg), also kept as [`svg/lipi-icon-primary.svg`](svg/lipi-icon-primary.svg). It is a 512 × 512 rounded square (corner radius 112) in cream `#F6F1E6`, holding a script L drawn in sage `#2F7A68` as one stroke 64 units wide with round ends, and a dot at its shoulder:

```
M180 150 C230 105 320 120 320 175 C320 215 260 235 240 290
C225 330 235 370 280 380 C320 390 355 370 380 340
```

plus a circle at 382, 188 with radius 22. The same paths, without the cream square, are the symbol.

Colours: sage `#2F7A68` for the mark, cream `#F6F1E6` for the icon's background and ink `#1E2B28` for text. Geist is the typeface.

The Folio kit's files (the sage F on folded paper, lockups and Play Store art) stay in this folder for older versions and are not used by the app any more.

## Decision: store icon

The Lipi mark on cream is the icon to publish: `svg/lipi-icon-primary.svg` (or `candidates/lipi-logo.png` at 512 px). The stores apply their own mask, so the rounded square is safe to hand over as is. The Folio kit's `png/folio-store-primary-512.png` files are legacy and not used.

## Where the app uses it

- **Launcher icon:** the Lipi mark. The adaptive background is cream; the foreground is the mark centred in the 72 dp visible area, and the monochrome layer (Android 13 themed icons) is the same mark in one colour. The legacy mipmaps are rendered from the rounded-square SVG (square) and a circular variant (round).
- **In-app marks:** `apps/mobile/shared/src/main/res/drawable/folio_symbol.xml` (sidebar) and `folio_icon_primary.xml` (About), drawn from the file names the code already expects (`folio_*`).
- **Colours and type:** `FolioBrand` and `folioTypography()` in `apps/mobile/shared/src/main/kotlin/com/allient/lipi/FolioBrand.kt` (the class names kept their old spelling).
- **Docs site:** `apps/docs/src/styles/brand.css`, logo `folio-icon-primary.svg`, favicon `folio-symbol-sage.svg`.

When the kit changes, copy the new files here, then repeat the steps above.
