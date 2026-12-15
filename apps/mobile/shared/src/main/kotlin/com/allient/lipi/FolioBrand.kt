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

/**
 * Folio brand kit v1.0 (packages/brand): the fixed brand colours, type and marks. The chrome colours the older code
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

/**
 * Geist on Material 3's type scale, with an expressive hierarchy: display and headlines bold, titles
 * semibold, labels medium and body regular. Sizes come from the Material defaults; the family and the
 * weights are Folio's.
 */
@Composable
fun folioTypography(): Typography {
    val family = folioFontFamily()
    return remember(family) {
        val base = Typography()
        fun TextStyle.geist(weight: FontWeight) = copy(fontFamily = family, fontWeight = weight)
        Typography(
            displayLarge = base.displayLarge.geist(FontWeight.Bold), displayMedium = base.displayMedium.geist(FontWeight.Bold), displaySmall = base.displaySmall.geist(FontWeight.Bold),
            headlineLarge = base.headlineLarge.geist(FontWeight.Bold), headlineMedium = base.headlineMedium.geist(FontWeight.Bold), headlineSmall = base.headlineSmall.geist(FontWeight.Bold),
            titleLarge = base.titleLarge.geist(FontWeight.SemiBold), titleMedium = base.titleMedium.geist(FontWeight.SemiBold), titleSmall = base.titleSmall.geist(FontWeight.SemiBold),
            bodyLarge = base.bodyLarge.geist(FontWeight.Normal), bodyMedium = base.bodyMedium.geist(FontWeight.Normal), bodySmall = base.bodySmall.geist(FontWeight.Normal),
            labelLarge = base.labelLarge.geist(FontWeight.Medium), labelMedium = base.labelMedium.geist(FontWeight.Medium), labelSmall = base.labelSmall.geist(FontWeight.Medium),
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
