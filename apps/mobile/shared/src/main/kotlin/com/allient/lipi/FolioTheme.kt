package com.allient.lipi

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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.allient.lipi.home.AccentPreset
import com.allient.lipi.home.AccentPresets
import com.allient.lipi.home.HomePreferences
import com.allient.lipi.home.LocalHomeStyle
import com.allient.lipi.home.homeStyle

/**
 * The one place that turns the user's Preferences (accent colour and corner style) into the app's Material theme,
 * so every screen, dialog, sheet and menu follows the selected style. Screens read `MaterialTheme.colorScheme`
 * and `MaterialTheme.shapes`; they never hardcode the accent.
 */
fun folioAccent(id: String): AccentPreset = AccentPresets.firstOrNull { it.id == id } ?: AccentPresets.first()

fun folioColorScheme(accent: AccentPreset, dark: Boolean = false): ColorScheme = if (dark) folioDarkColorScheme(accent) else lightColorScheme(
    primary = accent.primary, onPrimary = Color.White, primaryContainer = accent.soft, onPrimaryContainer = FolioColors.Ink,
    secondary = FolioColors.Ink, onSecondary = Color.White, secondaryContainer = accent.soft, onSecondaryContainer = FolioColors.Ink,
    tertiary = accent.primary,
    background = FolioColors.Background, onBackground = FolioColors.Ink, surface = FolioColors.Surface, onSurface = FolioColors.Ink,
    onSurfaceVariant = FolioColors.Muted, outline = FolioColors.Line, outlineVariant = FolioColors.Hairline,
    surfaceTint = Color.Transparent,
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
        primary = primary, onPrimary = Color.White, primaryContainer = soft, onPrimaryContainer = FolioColors.Ink,
        secondary = FolioColors.Ink, onSecondary = FolioColors.Background, secondaryContainer = soft, onSecondaryContainer = FolioColors.Ink,
        tertiary = primary,
        background = FolioColors.Background, onBackground = FolioColors.Ink, surface = surface, onSurface = FolioColors.Ink,
        onSurfaceVariant = FolioColors.Muted, outline = FolioColors.Line, outlineVariant = FolioColors.Hairline,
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

/**
 * The shape scale for a corner style, on the Material 3 Expressive tokens: the five classic sizes plus the
 * increased ones components use when they grow. "sharp" keeps tight corners, "soft" very round ones, and the
 * stored default ("rounded") sits between them.
 */
fun folioShapes(corners: String): Shapes = when (corners) {
    "sharp" -> Shapes(
        extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(6.dp), medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(12.dp), extraLarge = RoundedCornerShape(16.dp),
        largeIncreased = RoundedCornerShape(14.dp), extraLargeIncreased = RoundedCornerShape(18.dp), extraExtraLarge = RoundedCornerShape(22.dp),
    )
    "soft" -> Shapes(
        extraSmall = RoundedCornerShape(12.dp), small = RoundedCornerShape(18.dp), medium = RoundedCornerShape(26.dp),
        large = RoundedCornerShape(34.dp), extraLarge = RoundedCornerShape(44.dp),
        largeIncreased = RoundedCornerShape(38.dp), extraLargeIncreased = RoundedCornerShape(48.dp), extraExtraLarge = RoundedCornerShape(56.dp),
    )
    else -> Shapes(
        extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(24.dp), extraLarge = RoundedCornerShape(32.dp),
        largeIncreased = RoundedCornerShape(28.dp), extraLargeIncreased = RoundedCornerShape(36.dp), extraExtraLarge = RoundedCornerShape(44.dp),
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

/** Container for every custom dialog: same shape, colour and elevation as Material dialogs, in the selected style. */
@Composable
fun FolioDialogSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh, tonalElevation = 0.dp, content = content)
}
