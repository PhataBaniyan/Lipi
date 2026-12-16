package com.allient.lipi

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.allient.lipi.home.AccentPreset
import com.allient.lipi.home.AccentPresets
import com.allient.lipi.home.HomePreferences
import com.allient.lipi.home.LocalHomeStyle
import com.allient.lipi.home.homeStyle
import kotlin.math.min

/**
 * The one place that turns the user's Preferences (accent colour and corner style) into the app's Material theme,
 * so every screen, dialog, sheet and menu follows the selected style. Screens read `MaterialTheme.colorScheme`
 * and `MaterialTheme.shapes`; they never hardcode the accent.
 *
 * Shape and colour by role follow DESIGN.md: tools are pills ([FolioShapes.Tool]), created objects wear the
 * folded page corner ([FolioShapes.PageCorner]), content sits on a soft rectangle ([FolioShapes.Content]).
 */
fun folioAccent(id: String): AccentPreset = AccentPresets.firstOrNull { it.id == id } ?: AccentPresets.first()

fun folioColorScheme(accent: AccentPreset, dark: Boolean = false): ColorScheme = if (dark) folioDarkColorScheme(accent) else lightColorScheme(
    primary = accent.primary, onPrimary = FolioColors.OnAccent, primaryContainer = accent.soft, onPrimaryContainer = FolioColors.Ink,
    secondary = FolioColors.Ink, onSecondary = FolioColors.OnInkChrome, secondaryContainer = accent.soft, onSecondaryContainer = FolioColors.Ink,
    tertiary = FolioColors.Clay, onTertiary = FolioColors.OnAccent,
    tertiaryContainer = lerp(FolioColors.Surface, FolioColors.Clay, .18f), onTertiaryContainer = FolioColors.Ink,
    background = FolioColors.Background, onBackground = FolioColors.Ink, surface = FolioColors.Surface, onSurface = FolioColors.Ink,
    onSurfaceVariant = FolioColors.Muted, outline = FolioColors.Line, outlineVariant = FolioColors.Hairline,
    error = FolioColors.Danger, onError = FolioColors.OnAccent,
    errorContainer = FolioColors.DangerContainer, onErrorContainer = FolioColors.OnDangerContainer,
    surfaceTint = Color.Transparent,
    inverseSurface = FolioColors.InkChrome, inverseOnSurface = FolioColors.OnInkChrome, inversePrimary = accent.soft,
    surfaceContainerLowest = FolioColors.Surface, surfaceContainerLow = FolioColors.Background,
    // Menus, dialogs and sheets: the surface warmed with a touch of the chosen accent.
    surfaceContainer = lerp(FolioColors.Surface, accent.soft, .35f),
    surfaceContainerHigh = lerp(FolioColors.Surface, accent.soft, .6f),
    surfaceContainerHighest = accent.soft,
)

/** The dark theme: warm-neutral dark greens from the brand ink, the accent kept as it is. Menus and dialogs lift a little with the accent. */
private fun folioDarkColorScheme(accent: AccentPreset): ColorScheme {
    val surface = FolioColors.Surface
    val soft = lerp(surface, accent.primary, .28f)
    val primary = FolioColors.accent(accent.primary)
    return darkColorScheme(
        primary = primary, onPrimary = FolioColors.OnAccent, primaryContainer = soft, onPrimaryContainer = FolioColors.Ink,
        secondary = FolioColors.Ink, onSecondary = FolioColors.Background, secondaryContainer = soft, onSecondaryContainer = FolioColors.Ink,
        tertiary = FolioColors.Clay, onTertiary = FolioColors.InkChrome,
        tertiaryContainer = lerp(surface, FolioColors.Clay, .18f), onTertiaryContainer = FolioColors.Ink,
        background = FolioColors.Background, onBackground = FolioColors.Ink, surface = surface, onSurface = FolioColors.Ink,
        onSurfaceVariant = FolioColors.Muted, outline = FolioColors.Line, outlineVariant = FolioColors.Hairline,
        error = FolioColors.Danger, onError = FolioColors.InkChrome,
        errorContainer = FolioColors.DangerContainer, onErrorContainer = FolioColors.OnDangerContainer,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = FolioColors.Background, surfaceContainerLow = surface,
        surfaceContainer = lerp(surface, accent.primary, .08f),
        surfaceContainerHigh = lerp(surface, accent.primary, .14f),
        surfaceContainerHighest = soft,
    )
}

/** Whether the theme in [preferences] is dark right now: "dark", or "system" with the device in dark mode. */
@Composable
fun folioDark(preferences: HomePreferences): Boolean = when (preferences.theme) {
    "dark" -> true
    "light" -> false
    else -> isSystemInDarkTheme()
}

// ---------------------------------------------------------------------------------------------
// Shapes

/**
 * The folded page corner: a rounded rectangle with one corner (the top-end one, so it follows the
 * layout direction) cut on the diagonal as if the paper had been folded over. It echoes Lipi's mark and
 * is the silhouette of a created object (a card, a dialog, a tile badge), never of a text field or a
 * paragraph.
 *
 * The cut corner's [CornerSize] is the size of the fold; the other three corners round normally.
 */
class FoldedPageShape(
    topStart: CornerSize = CornerSize(14.dp),
    topEnd: CornerSize = CornerSize(16.dp),
    bottomEnd: CornerSize = CornerSize(14.dp),
    bottomStart: CornerSize = CornerSize(14.dp),
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) return Outline.Generic(Path())
        val w = size.width
        val h = size.height
        val limit = min(w, h) / 2f
        val ts = topStart.coerceIn(0f, limit)
        val be = bottomEnd.coerceIn(0f, limit)
        val bs = bottomStart.coerceIn(0f, limit)
        val fold = topEnd.coerceIn(0f, limit)
        val rtl = layoutDirection == LayoutDirection.Rtl
        // Clockwise outline in screen coordinates; the folded corner is the top-end one.
        val endX = if (rtl) 0f else w
        val sideX = endX
        val towardEnd = if (rtl) -1f else 1f
        val path = Path()
        path.moveTo(if (rtl) w - ts else ts, 0f)
        path.lineTo(endX - towardEnd * fold, 0f)
        path.lineTo(sideX, fold)
        path.lineTo(sideX, h - be)
        roundedCorner(path, from = Offset(sideX, h - be), corner = Offset(sideX, h), to = Offset(sideX - towardEnd * be, h))
        path.lineTo(if (rtl) w - bs else bs, h)
        roundedCorner(path, from = Offset(if (rtl) w - bs else bs, h), corner = Offset(if (rtl) w else 0f, h), to = Offset(if (rtl) w else 0f, h - bs))
        path.lineTo(if (rtl) w else 0f, ts)
        roundedCorner(path, from = Offset(if (rtl) w else 0f, ts), corner = Offset(if (rtl) w else 0f, 0f), to = Offset(if (rtl) w - ts else ts, 0f))
        path.close()
        return Outline.Generic(path)
    }

    override fun copy(topStart: CornerSize, topEnd: CornerSize, bottomEnd: CornerSize, bottomStart: CornerSize): CornerBasedShape =
        FoldedPageShape(topStart, topEnd, bottomEnd, bottomStart)

    override fun toString(): String = "FoldedPageShape(topStart=$topStart, topEnd=$topEnd, bottomEnd=$bottomEnd, bottomStart=$bottomStart)"
}

/** A quarter-round corner as a cubic curve, from one edge point through the corner to the next. */
private fun roundedCorner(path: Path, from: Offset, corner: Offset, to: Offset) {
    val k = .5523f
    path.cubicTo(
        from.x + (corner.x - from.x) * k, from.y + (corner.y - from.y) * k,
        to.x + (corner.x - to.x) * k, to.y + (corner.y - to.y) * k,
        to.x, to.y,
    )
}

/**
 * The shapes by role, next to the theme's [Shapes] scale:
 * tools are pills, created objects wear the folded page corner, content sits on a soft rectangle.
 */
object FolioShapes {
    /** Tools (segments, pen buttons, chips that act like tools) are pills. */
    val Tool: Shape = CircleShape

    /** Size variants of the folded page corner, from a small badge to a sheet. */
    enum class PageCornerSize(val corner: Dp, val fold: Dp) {
        Small(10.dp, 8.dp),
        Medium(16.dp, 14.dp),
        Large(24.dp, 20.dp),
        Sheet(30.dp, 26.dp),
    }

    /** The folded page corner at [size]. */
    fun pageCorner(size: PageCornerSize = PageCornerSize.Medium): Shape =
        FoldedPageShape(CornerSize(size.corner), CornerSize(size.fold), CornerSize(size.corner), CornerSize(size.corner))

    /** The default folded page corner (a card or dialog). */
    val PageCorner: Shape get() = pageCorner()
    val PageCornerSmall: Shape get() = pageCorner(PageCornerSize.Small)
    val PageCornerLarge: Shape get() = pageCorner(PageCornerSize.Large)
    val PageCornerSheet: Shape get() = pageCorner(PageCornerSize.Sheet)

    /** Created objects (cards, notes, tiles) wear the page corner. */
    val Object: Shape get() = PageCorner

    /** Content (a paragraph container, an image frame) sits on a soft rectangle from the theme's scale. */
    val Content: Shape
        @Composable get() = MaterialTheme.shapes.large
}

/**
 * The shape scale for a corner style, on the Material 3 Expressive tokens: the expressive scale keeps
 * small corners tight and lets the large ones grow, so the hierarchy reads at a glance. "sharp" keeps
 * tighter corners, "soft" very round ones, and the stored default ("rounded") is the expressive scale.
 */
fun folioShapes(corners: String): Shapes = when (corners) {
    "sharp" -> Shapes(
        extraSmall = RoundedCornerShape(2.dp), small = RoundedCornerShape(4.dp), medium = RoundedCornerShape(6.dp),
        large = RoundedCornerShape(10.dp), extraLarge = RoundedCornerShape(16.dp),
        largeIncreased = RoundedCornerShape(12.dp), extraLargeIncreased = RoundedCornerShape(18.dp), extraExtraLarge = RoundedCornerShape(24.dp),
    )
    "soft" -> Shapes(
        extraSmall = RoundedCornerShape(12.dp), small = RoundedCornerShape(18.dp), medium = RoundedCornerShape(24.dp),
        large = RoundedCornerShape(32.dp), extraLarge = RoundedCornerShape(44.dp),
        largeIncreased = RoundedCornerShape(36.dp), extraLargeIncreased = RoundedCornerShape(48.dp), extraExtraLarge = RoundedCornerShape(56.dp),
    )
    else -> Shapes(
        extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp), extraLarge = RoundedCornerShape(28.dp),
        largeIncreased = RoundedCornerShape(20.dp), extraLargeIncreased = RoundedCornerShape(32.dp), extraExtraLarge = RoundedCornerShape(48.dp),
    )
}

/**
 * The app theme: the brand colour scheme ([folioColorScheme]), the Geist type scale ([folioTypography]), the
 * corner style's shapes ([folioShapes]) and Material 3's expressive motion. Colours are the brand's own;
 * expressive changes shape, motion and component behaviour, never the palette.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FolioTheme(preferences: HomePreferences, content: @Composable () -> Unit) {
    val accent = folioAccent(preferences.accent)
    val dark = folioDark(preferences)
    // Set before the content reads it, so the first frame is already in the right theme; kept in step afterwards.
    remember(dark) { FolioColors.dark = dark }
    SideEffect { if (FolioColors.dark != dark) FolioColors.dark = dark }
    MaterialExpressiveTheme(
        colorScheme = folioColorScheme(accent, dark),
        motionScheme = MotionScheme.expressive(),
        shapes = folioShapes(preferences.corners),
        typography = folioTypography(),
    ) {
        CompositionLocalProvider(LocalHomeStyle provides homeStyle(preferences, dark), content = content)
    }
}

/**
 * Container for every custom dialog: the folded page corner, the colour of a dialog in the selected
 * style. Dialogs are paper, so they get the page silhouette rather than a plain rounded rectangle.
 */
@Composable
fun FolioDialogSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier, shape = FolioShapes.PageCorner, color = MaterialTheme.colorScheme.surfaceContainerHigh, tonalElevation = 0.dp, content = content)
}
