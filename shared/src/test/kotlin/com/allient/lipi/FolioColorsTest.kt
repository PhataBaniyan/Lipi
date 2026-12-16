package com.allient.lipi

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * The design language's colours (DESIGN.md): paper-first light surfaces, ink chrome in both themes, one
 * warm tertiary, and enough contrast to read.
 */
class FolioColorsTest {
    @AfterTest fun back() { FolioColors.dark = false }

    @Test
    fun lightIsPaperFirst() {
        FolioColors.dark = false
        assertEquals(Color(0xFF1E2B28), FolioColors.Ink)
        assertEquals(Color(0xFF2F7A68), FolioColors.Sage)
        assertNotEquals(Color.White, FolioColors.Surface, "cards and panels are cream paper, not pure white")
        assertNotEquals(Color.White, FolioColors.Background, "the screen background is paper, not pure white")
        assertEquals(Color.White, FolioColors.Page, "the written page is the one pure white surface")
    }

    @Test
    fun inkChromeIsDarkWithCreamGlyphsInBothThemes() {
        for (dark in listOf(false, true)) {
            FolioColors.dark = dark
            assertTrue(luminance(FolioColors.InkChrome) < .12f, "ink chrome must stay dark, dark=$dark")
            assertTrue(luminance(FolioColors.OnInkChrome) > .35f, "glyphs on ink chrome must be cream, dark=$dark")
            assertTrue(contrast(FolioColors.OnInkChrome, FolioColors.InkChrome) >= 7f, "cream on ink chrome, dark=$dark")
            assertTrue(contrast(FolioColors.InkChromeMuted, FolioColors.InkChrome) >= 4.5f, "muted on ink chrome, dark=$dark")
        }
    }

    @Test
    fun thereIsExactlyOneWarmTertiary() {
        for (dark in listOf(false, true)) {
            FolioColors.dark = dark
            val clay = FolioColors.Clay
            assertTrue(clay.red > clay.blue, "the tertiary is warm (clay), dark=$dark")
        }
    }

    @Test
    fun darkSurfacesAreDarkAndTextIsLight() {
        FolioColors.dark = true
        for (surface in listOf(FolioColors.Background, FolioColors.Sidebar, FolioColors.Surface, FolioColors.SurfaceRaised, FolioColors.Tile, FolioColors.Desk))
            assertTrue(luminance(surface) < .12f, "dark surface too bright: $surface")
        for (text in listOf(FolioColors.Ink, FolioColors.Muted, FolioColors.ChromeMuted))
            assertTrue(luminance(text) > .35f, "dark text too dim: $text")
        assertEquals(Color(0xFF1E2B28), FolioColors.Surface, "cards are the brand ink")
    }

    @Test
    fun textKeepsContrastOnItsSurfaceInBothThemes() {
        for (dark in listOf(false, true)) {
            FolioColors.dark = dark
            assertTrue(contrast(FolioColors.Ink, FolioColors.Background) >= 7f, "ink on background, dark=$dark")
            assertTrue(contrast(FolioColors.Ink, FolioColors.Surface) >= 7f, "ink on surface, dark=$dark")
            assertTrue(contrast(FolioColors.Muted, FolioColors.Surface) >= 4.5f, "muted on surface, dark=$dark")
            assertTrue(contrast(FolioColors.Muted, FolioColors.Background) >= 4.5f, "muted on background, dark=$dark")
        }
    }

    @Test
    fun everyThemedTokenChangesWithTheTheme() {
        fun tokens() = listOf(
            FolioColors.Background, FolioColors.Sidebar, FolioColors.Surface, FolioColors.SurfaceRaised, FolioColors.Tile,
            FolioColors.AccentSoft, FolioColors.Desk, FolioColors.InkChrome, FolioColors.Ink, FolioColors.Muted, FolioColors.ChromeMuted,
            FolioColors.Hairline, FolioColors.Line, FolioColors.ChromeLine, FolioColors.Sage, FolioColors.SageStrong, FolioColors.Clay,
            FolioColors.Danger, FolioColors.DangerContainer, FolioColors.OnDangerContainer, FolioColors.WarningContainer,
        )
        FolioColors.dark = false; val light = tokens()
        FolioColors.dark = true; val dark = tokens()
        light.indices.forEach { assertNotEquals(light[it], dark[it], "token $it is the same in both themes") }
    }

    @Test
    fun fixedTokensStayFixed() {
        fun tokens() = listOf(FolioColors.Page, FolioColors.OnAccent, FolioColors.OnInkChrome, FolioColors.InkChromeMuted, FolioColors.InkChromeLine, FolioColors.Selection)
        FolioColors.dark = false; val light = tokens()
        FolioColors.dark = true; val dark = tokens()
        assertEquals(light, dark, "page paper, on-accent and on-ink chrome must not follow the theme")
        assertEquals(Color.White, FolioColors.Page)
        assertEquals(Color(0xFFF6F1E6), FolioColors.OnInkChrome)
    }

    private fun channel(v: Float) = if (v <= .03928f) v / 12.92f else ((v + .055f) / 1.055f).toDouble().pow(2.4).toFloat()
    private fun luminance(c: Color) = .2126f * channel(c.red) + .7152f * channel(c.green) + .0722f * channel(c.blue)
    private fun contrast(a: Color, b: Color): Float { val x = luminance(a); val y = luminance(b); return (maxOf(x, y) + .05f) / (minOf(x, y) + .05f) }
}
