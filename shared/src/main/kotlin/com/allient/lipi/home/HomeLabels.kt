package com.allient.lipi.home

import androidx.compose.runtime.Composable
import com.allient.lipi.shared.R
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

// Labels for library preference values. The IDs ("sage", "rounded", "edited", "classic"…) are what Folio stores;
// only these display names are translated.

internal fun accentNameRes(id: String): Int? = when (id) {
    "sage" -> R.string.accent_sage; "morning" -> R.string.accent_morning; "evening" -> R.string.accent_evening
    "sea" -> R.string.accent_sea; "forest" -> R.string.accent_forest; "lavender" -> R.string.accent_lavender
    "desert" -> R.string.accent_desert; "graphite" -> R.string.accent_graphite
    else -> null
}

internal fun cornerStyleRes(id: String): Int? = when (id) {
    "sharp" -> R.string.prefs_corners_sharp; "rounded" -> R.string.prefs_corners_rounded; "soft" -> R.string.prefs_corners_soft
    else -> null
}

internal fun sortLabelRes(id: String): Int? = when (id) {
    HomeSort.Edited -> R.string.sort_edited; HomeSort.Created -> R.string.sort_created
    HomeSort.Type -> R.string.sort_type; HomeSort.Name -> R.string.sort_name
    else -> null
}

internal fun folderStyleRes(id: String): Int? = when (id) {
    "classic" -> R.string.folder_style_classic; "papers" -> R.string.folder_style_papers; "tabbed" -> R.string.folder_style_tabbed
    "open" -> R.string.folder_style_open; "mosaic" -> R.string.folder_style_mosaic
    else -> null
}

internal fun folderColorRes(id: String): Int? = when (id) {
    "sage" -> R.string.folder_color_sage; "blue" -> R.string.folder_color_blue; "lavender" -> R.string.folder_color_lavender
    "rose" -> R.string.folder_color_rose; "peach" -> R.string.folder_color_peach; "sand" -> R.string.folder_color_sand
    else -> null
}

/** "3 notebooks", "1 canvas"… for the library tab being shown ("notes", "canvas", "books" or "all"). */
internal fun libraryCountPlural(segment: String): Int = when (segment) {
    "notes" -> R.plurals.home_count_notebooks
    "canvas" -> R.plurals.home_count_canvases
    "books" -> R.plurals.home_count_books
    else -> R.plurals.home_count_items
}

@Composable
private fun label(@StringRes res: Int?, fallback: String) = res?.let { stringResource(it) } ?: fallback

@Composable internal fun accentName(preset: AccentPreset): String = label(accentNameRes(preset.id), preset.name)
@Composable internal fun cornerStyleName(id: String): String = label(cornerStyleRes(id), CornerStyles.firstOrNull { it.first == id }?.second ?: id)
@Composable internal fun themeName(id: String): String = when (id) {
    "light" -> stringResource(R.string.theme_light)
    "dark" -> stringResource(R.string.theme_dark)
    else -> stringResource(R.string.theme_system)
}
@Composable internal fun sortName(id: String): String = label(sortLabelRes(id), HomeSort.all.firstOrNull { it.first == id }?.second ?: id)
@Composable internal fun folderStyleName(id: String): String = label(folderStyleRes(id), id)
@Composable internal fun folderColorName(id: String): String = label(folderColorRes(id), id.replaceFirstChar { it.uppercase() })

/** A [TrashRules.retentionOptions] choice: "7 days", "30 days" or "Never auto-delete". */
@Composable
internal fun retentionName(days: Int): String =
    if (days > 0) pluralStringResource(R.plurals.prefs_retention_days, days, days) else stringResource(R.string.prefs_retention_never)
