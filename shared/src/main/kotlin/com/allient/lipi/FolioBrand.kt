package com.allient.lipi

import androidx.compose.foundation.Image
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.allient.lipi.shared.R
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp

/**
 * Lipi brand kit v1.0: the fixed brand colours, type and marks. The chrome colours the older code
 * reads from here follow the theme: they are [FolioColors] under their brand names, kept so existing code does not change.
 */
object FolioBrand {
    val Sage = Color(0xFF2F7A68)
    val FoldMint = Color(0xFFC7E3D8)
    val Ink: Color get() = FolioColors.Ink
    val Cream: Color get() = FolioColors.Sidebar
    val SageSoft: Color get() = FolioColors.AccentSoft
    /** Lighter cream for large app backgrounds, so white paper and cards still stand out. */
    val Paper: Color get() = FolioColors.Background
    val Muted: Color get() = FolioColors.Muted
    val Hairline: Color get() = FolioColors.Hairline
    val Surface: Color get() = FolioColors.Surface
    val Line: Color get() = FolioColors.Line
}

/** Geist (SIL Open Font License, src/main/assets/licenses/geist-OFL.txt). */
@Composable
fun folioFontFamily(): FontFamily = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
)

/** Tabular figures, for page counts, percentages and dates that must not jump as they change. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/**
 * Geist on Material 3 Expressive's type scale, with a strong hierarchy: display and headlines bold,
 * titles semibold, labels medium, body regular. Every one of the thirty roles (the fifteen classic ones
 * and the fifteen emphasized ones) is filled in: the emphasized roles are the ones screens use for the
 * hero of a screen, a section header or a selected segment. Display sizes keep their expressive jump
 * from the metadata sizes and tighten their letter spacing (-0.5 to -1 sp), and the small labels use
 * tabular figures.
 */
@Composable
fun folioTypography(): Typography {
    val family = folioFontFamily()
    return remember(family) {
        val base = Typography()
        fun TextStyle.geist(weight: FontWeight) = copy(fontFamily = family, fontWeight = weight)
        fun TextStyle.tight(spacing: Float) = copy(letterSpacing = spacing.sp)
        Typography(
            // ---- The classic roles
            displayLarge = base.displayLarge.geist(FontWeight.Bold).tight(-1f),
            displayMedium = base.displayMedium.geist(FontWeight.Bold).tight(-0.75f),
            displaySmall = base.displaySmall.geist(FontWeight.Bold).tight(-0.5f),
            headlineLarge = base.headlineLarge.geist(FontWeight.Bold).tight(-0.25f),
            headlineMedium = base.headlineMedium.geist(FontWeight.Bold),
            headlineSmall = base.headlineSmall.geist(FontWeight.Bold),
            titleLarge = base.titleLarge.geist(FontWeight.SemiBold),
            titleMedium = base.titleMedium.geist(FontWeight.SemiBold),
            titleSmall = base.titleSmall.geist(FontWeight.SemiBold),
            bodyLarge = base.bodyLarge.geist(FontWeight.Normal),
            bodyMedium = base.bodyMedium.geist(FontWeight.Normal),
            bodySmall = base.bodySmall.geist(FontWeight.Normal).tabular(),
            labelLarge = base.labelLarge.geist(FontWeight.Medium),
            labelMedium = base.labelMedium.geist(FontWeight.Medium).tabular(),
            labelSmall = base.labelSmall.geist(FontWeight.Medium).tabular(),
            // ---- The emphasized roles (Material 3 1.5): for the hero of a screen, section headers and segments
            displayLargeEmphasized = base.displayLargeEmphasized.geist(FontWeight.Bold).tight(-1f),
            displayMediumEmphasized = base.displayMediumEmphasized.geist(FontWeight.Bold).tight(-0.75f),
            displaySmallEmphasized = base.displaySmallEmphasized.geist(FontWeight.Bold).tight(-0.5f),
            headlineLargeEmphasized = base.headlineLargeEmphasized.geist(FontWeight.Bold).tight(-0.25f),
            headlineMediumEmphasized = base.headlineMediumEmphasized.geist(FontWeight.Bold),
            headlineSmallEmphasized = base.headlineSmallEmphasized.geist(FontWeight.Bold),
            titleLargeEmphasized = base.titleLargeEmphasized.geist(FontWeight.SemiBold),
            titleMediumEmphasized = base.titleMediumEmphasized.geist(FontWeight.SemiBold),
            titleSmallEmphasized = base.titleSmallEmphasized.geist(FontWeight.SemiBold),
            bodyLargeEmphasized = base.bodyLargeEmphasized.geist(FontWeight.Medium),
            bodyMediumEmphasized = base.bodyMediumEmphasized.geist(FontWeight.Medium),
            bodySmallEmphasized = base.bodySmallEmphasized.geist(FontWeight.Medium).tabular(),
            labelLargeEmphasized = base.labelLargeEmphasized.geist(FontWeight.SemiBold),
            labelMediumEmphasized = base.labelMediumEmphasized.geist(FontWeight.SemiBold).tabular(),
            labelSmallEmphasized = base.labelSmallEmphasized.geist(FontWeight.SemiBold).tabular(),
        )
    }
}

/** The «F.» symbol alone. Its box is 325:364. */
@Composable
fun FolioSymbol(modifier: Modifier = Modifier, color: Color = FolioBrand.Sage) =
    Image(painterResource(R.drawable.folio_symbol), "Lipi", modifier, colorFilter = ColorFilter.tint(color))

/** Primary app icon: sage F on cream paper with the folded corner. Use 64 dp or larger so the fold reads. */
@Composable
fun FolioIcon(modifier: Modifier = Modifier) = Image(painterResource(R.drawable.folio_icon_primary), "Lipi", modifier)

/** Allient wordmark (the company that maintains Folio), as shown in About. */
@Composable
fun AllientLogo(modifier: Modifier = Modifier) = Image(painterResource(R.drawable.allient_logo), "Allient", modifier)
