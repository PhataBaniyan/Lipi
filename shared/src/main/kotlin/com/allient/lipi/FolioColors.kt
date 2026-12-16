package com.allient.lipi

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The one place that defines the colours of Lipi's interface, light and dark side by side, following the
 * design language in DESIGN.md: **paper first**, **ink chrome**, sage as the accent and one warm tertiary.
 *
 * Light mode is a paper desk: the background and the cards, panels and menus are cream, never pure white,
 * because white belongs to the page the person writes on ([Page]). Dark mode is the brand's own ink theme,
 * a warm green-black, never neutral grey or pure black. The rail and the reader bar may be ink-dark with
 * cream glyphs in *both* themes ([InkChrome], [OnInkChrome]): the chrome is ink, the page is paper.
 *
 * A screen never writes a chrome colour of its own: it reads a token from here (or
 * `MaterialTheme.colorScheme`, which [folioColorScheme] builds from the same tokens), so the Theme
 * preference (System, Light, Dark) reaches everything at once.
 *
 * Each token is a getter that reads [dark], which is Compose state: composition and draw code that read a
 * token are redrawn when the theme changes. [FolioTheme] sets [dark] from the Theme preference and the
 * device setting.
 *
 * What does NOT turn dark: page paper, templates, ink and brush colours, picture content, exports and
 * thumbnails of a page (the person's work stays as made); only the chrome around the page changes. Those
 * colours stay where they are (`PaperTemplates`, `PagePaper`, `BrushStyle`…), never here.
 *
 * To add a colour: add a token below with both values, use it, and never a literal `Color(0xFF…)` or
 * `Color.White` for a surface or text in a screen.
 */
object FolioColors {
    /** True while the dark theme is showing. */
    var dark by mutableStateOf(false)

    private fun pick(light: Long, dark: Long) = Color(if (this.dark) dark else light)

    // The dark theme is the brand's own ink: every dark surface is a step of the deep green-black #1E2B28
    // (hue ~165), the text is the cream of the paper, and the accent is lifted a little so sage reads on it.
    // Not neutral grey, not pure black.

    // ---- Surfaces
    /** Screen background: the paper desk (the library, preferences, the area behind sheets). */
    val Background: Color get() = pick(0xFFF7F2E7, 0xFF14201D)
    /** Sidebar and navigation backgrounds, a step deeper than the paper. */
    val Sidebar: Color get() = pick(0xFFF1EBDD, 0xFF0F1715)
    /**
     * Cards, sheets, dialogs, panels, menus: cream paper in the light theme (white is saved for [Page]),
     * the brand ink in the dark one.
     */
    val Surface: Color get() = if (dark) Color(0xFF1E2B28) else Color(0xFFFBF8F2)
    /** A panel one step above [Surface] (a field, a chip, a pressed row). */
    val SurfaceRaised: Color get() = pick(0xFFF3EDE0, 0xFF2A3A36)
    /** The tile behind a folder, book or template thumbnail. */
    val Tile: Color get() = pick(0xFFEFE9DB, 0xFF263632)
    /** Tint of the accent used for selected rows and soft buttons when the preset's own tint is not at hand. */
    val AccentSoft: Color get() = pick(0xFFE3EFEA, 0xFF234339)
    /** The grey desk around a notebook page (the page itself is never this). */
    val Desk: Color get() = pick(0xFFE6E0D4, 0xFF0C1311)
    /**
     * The written page: the one pure white surface, the brightest thing on screen. It never follows the
     * theme, because the person's paper is their work, not chrome.
     */
    val Page: Color get() = Color.White

    // ---- Ink chrome (tool rail, reader bar): dark with cream glyphs in both themes
    /** The ink rail and reader bar. Dark in the light theme and deeper still in the dark one. */
    val InkChrome: Color get() = pick(0xFF1E2B28, 0xFF101B18)
    /** Text, glyphs and dividers on [InkChrome]: the paper's cream, in both themes. */
    val OnInkChrome: Color get() = Color(0xFFF6F1E6)
    /** Secondary glyphs and labels on [InkChrome]. */
    val InkChromeMuted: Color get() = Color(0xFFA3B0AA)
    /** Hairlines and dividers on [InkChrome]. */
    val InkChromeLine: Color get() = Color(0xFF3B4D48)

    // ---- Text and icons
    val Ink: Color get() = pick(0xFF1E2B28, 0xFFF6F1E6)
    val Muted: Color get() = pick(0xFF626D69, 0xFFA3B0AA)
    /** Secondary text and icons in the editor and reader chrome. */
    val ChromeMuted: Color get() = pick(0xFF6F7975, 0xFF9FADA7)
    /** Text and icons on the accent colour. */
    val OnAccent: Color get() = Color.White

    // ---- Lines
    val Hairline: Color get() = pick(0xFFE6E1D6, 0xFF2A3A36)
    /** Borders stronger than [Hairline]. */
    val Line: Color get() = pick(0xFFCBC5B8, 0xFF3B4D48)
    /** Dividers and outlines in the editor and reader chrome. */
    val ChromeLine: Color get() = pick(0xFFE2DCCF, 0xFF31423D)

    // ---- Accent
    /** The accent preset's colour as it is shown: lifted a little in the dark theme so it reads on dark surfaces. */
    fun accent(base: Color): Color = if (dark) androidx.compose.ui.graphics.lerp(base, Color.White, .2f) else base
    /** Sage for chrome that is not tied to the chosen accent (selected checks, the add-page arrow). */
    val Sage: Color get() = if (dark) Color(0xFF4F9A86) else Color(0xFF2F7A68)
    /** Darker sage for primary buttons in the editor chrome. */
    val SageStrong: Color get() = if (dark) Color(0xFF3F8F7A) else Color(0xFF287463)
    /**
     * The one warm tertiary: clay, a burnt-paper orange. It marks the rare warm moment (a hero badge, a
     * folded corner, an emphasis) and is never a second accent competing with sage.
     */
    val Clay: Color get() = pick(0xFFA85C38, 0xFFD99772)

    // ---- Status
    val Danger: Color get() = pick(0xFFB3261E, 0xFFF2B8B5)
    /** Error banners. */
    val DangerContainer: Color get() = pick(0xFFFCEAE7, 0xFF402725)
    val OnDangerContainer: Color get() = pick(0xFF8A2A1D, 0xFFF2B8B5)
    /** Notices that warn without being errors. */
    val WarningContainer: Color get() = pick(0xFFFFF4D6, 0xFF3B3419)
    /** Selection frames and handles on a page: readable on white paper and on dark paper alike, so it does not change. */
    val Selection = Color(0xFF376CB1)
}
