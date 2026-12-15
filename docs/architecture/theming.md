---
title: "Theming and colours"
description: "How Lipi's light and dark themes work, where every interface colour is defined, and the rules for using them."
---

Lipi has a Theme preference (Preferences → Appearance): **Device setting** (default), **Light** and **Dark**. It applies to the whole app at once: library, sheets, dialogs, the notebook editor chrome, the reader and live boards.

## One palette

Every interface colour is a token in `shared/.../FolioColors.kt`, with its light and dark value side by side. A token is a getter that reads `FolioColors.dark`, which is Compose state, so anything that reads a token is redrawn when the theme changes, in composition and in draw code alike. `FolioTheme` sets `dark` from the preference and the device setting, and builds the Material colour scheme from the same tokens (`folioColorScheme`).

| Token | Light | Dark | Used for |
|---|---|---|---|
| `Background` | `#FBF8F2` | `#14201D` | screens |
| `Sidebar` | `#F6F1E6` | `#0F1715` | sidebar, navigation |
| `Surface` | white | `#1E2B28` (brand ink) | cards, sheets, dialogs, menus, editor panels |
| `SurfaceRaised` | `#F3F4F2` | `#2A3A36` | fields, chips, pressed rows |
| `Tile` | `#FAFAFA` | `#263632` | behind folder, book and template thumbnails |
| `AccentSoft` | `#E3EFEA` | `#234339` | selected rows, soft buttons |
| `Desk` | `#E4E4E0` | `#0C1311` | the desk around a page |
| `Ink` / `Muted` / `ChromeMuted` | `#1E2B28` / `#66716D` / `#7D8582` | `#F6F1E6` / `#A3B0AA` / `#9FADA7` | text and icons |
| `Hairline` / `Line` / `ChromeLine` | `#E6E1D6` / `#CBC5B8` / `#E2E2E2` | `#2A3A36` / `#3B4D48` / `#31423D` | dividers and borders |
| `Sage`, `SageStrong` | `#2F7A68`, `#287463` | `#4F9A86`, `#3F8F7A` | chrome that is not tied to the chosen accent |
| `Danger`, `DangerContainer`, `OnDangerContainer`, `WarningContainer` | | | errors and warnings |

The dark theme is the brand's own ink: surfaces are steps of the deep green-black `#1E2B28`, text is the cream of the paper, and the chosen accent is lifted 20 % (`FolioColors.accent`) so it reads on dark. It is not neutral grey and not pure black. `FolioBrand.Ink`, `Paper`, `Cream`, `Muted`, `Hairline`, `HomeInk`, `ChromeInk` and the other older names are getters over these tokens, so existing code follows the theme without being edited.

## What does not change

The theme changes only the chrome around a page. Page paper, templates, ink and brush colours, pictures, thumbnails of a page, exports and the page-colour choices (`PagePaper`) are the person's work and never read the theme; a notebook looks the same on any device. A person who wants a dark page picks the dark paper colour, as before. The selection frame colour (`FolioColors.Selection`) is the same in both themes because it sits on the page.

## Rules

- A screen never writes a chrome colour: no `Color(0xFF…)`, `Color.White` or `Color.Black` for a surface, text, border or icon. Use a token, `MaterialTheme.colorScheme`, or `LocalHomeStyle`.
- A colour that needs a new meaning gets a new token with both values in `FolioColors.kt`, never a local constant.
- `Color.White` is fine for text or icons on the accent colour, and for a page drawn as a page.
- Do not cache a token in a `val` at file level or in `remember` without the theme as a key: use a getter.
- `FolioColorsTest` checks that light keeps the brand colours, that dark surfaces are dark, that text keeps its contrast (7:1 for ink, 4.5:1 for muted text) and that every token changes with the theme. Add new surface and text tokens to it.

## Expressive foundation

The theme is Material 3 Expressive: `FolioTheme` (`shared/.../FolioTheme.kt`) calls `MaterialExpressiveTheme` with the brand colour scheme, `MotionScheme.expressive()` (spring-based motion), the Geist type scale and the shapes of the corner style. This changes shape, motion and component behaviour; the palette stays the brand's own.

- **Shapes** (`folioShapes`): the five classic Material sizes plus the increased ones, per corner style. Default/rounded: 8/12/16/24/32 dp (increased 28/36, extra-extra-large 44). Soft: 12/18/26/34/44 (38/48/56). Sharp: 4/6/8/12/16 (14/18/22).
- **Type** (`folioTypography` in `FolioBrand.kt`): Geist with an expressive hierarchy: bold display/headlines, semibold titles, medium labels, regular body.
- **Components** (`shared/.../FolioComponents.kt`): the shared layer every screen uses: `FolioTopAppBar` (small and large), `FolioButton` (filled, tonal, outlined, text), `FolioChip` (assist and filter), `FolioSegmentedRow`, `FolioButtonGroup`, `FolioBottomSheet`, `FolioDialog`, `FolioSearchField`, `FolioListRow`, `FolioLoading`, `FolioWavyProgress` and `FolioFabMenu`. They read only theme tokens, take a `Modifier` and keep accessibility descriptions on icon-only content.
- **Rule:** when a screen needs one of these, it uses the `FolioComponents` wrapper, not the raw Material component, so expressive behaviour and brand styling stay in one place. New shared components go there too. Material's experimental APIs (Expressive components, top app bars, sheets, dialogs) are opted into in that file, never scattered through screens.

## System bars and launch

`values-night/themes.xml` (and `values-night-v31`) give the window a dark background when the device is in dark mode, so the first frame is not cream. If the preference differs from the device, the first frame can show the device's colour for a moment before Compose draws.

## Reader

The reader's own Light, Sepia and Dark settings still style the book's pages. Its interface follows the app theme, and turns dark too when the book theme is Dark.

## Reader pages and new notebooks

- **PDF page theme** (reader → Contrast → Page theme, `pdfNight` in `reader-preferences`: `auto`, `off`, `on`): `auto` follows the app theme. Dark pages draw the page through a colour matrix that inverts lightness and turns the hue back (`NIGHT_PAGES` in `ReaderImageAdjustments.kt`), so text is light and colours keep their hue. Display only: the PDF, exports and marks are untouched. The EPUB reader keeps its own Light, Sepia and Dark themes.
- **New notebooks in the dark theme** start on Lipi's ink-green paper (`#1E2B28`, a custom page colour, so no format change) when no other colour was chosen before. Templates already derive their lines from the paper (`PagePaper.ruleColour`), so they have a dark look on it. Notebooks and canvases are not inverted: the live ink layer cannot be filtered without losing low latency.
- **Theme select** (Preferences → Appearance): each option has an icon (phone for Device setting, sun, moon). There is no separate quick toggle button in the library or the Preferences header.
