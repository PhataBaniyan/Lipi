package com.allient.lipi.home

import com.allient.lipi.shared.R
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.selection.toggleable
import com.allient.lipi.FolioButtonGroupItem
import com.allient.lipi.FolioDialog
import com.allient.lipi.FolioListRow
import com.allient.lipi.FolioMotion
import com.allient.lipi.FolioPageSurface
import com.allient.lipi.FolioSegmentedRow
import com.allient.lipi.FolioShapes
import com.allient.lipi.FolioToggleGroup
import com.allient.lipi.FolioTopAppBar
import com.allient.lipi.LIPI_MARK_DOT_R
import com.allient.lipi.LIPI_MARK_DOT_X
import com.allient.lipi.LIPI_MARK_DOT_Y
import com.allient.lipi.LIPI_MARK_STROKE
import com.allient.lipi.LIPI_MARK_VIEWPORT
import com.allient.lipi.LucideGlyph
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import com.composables.icons.lucide.ArchiveRestore
import com.composables.icons.lucide.Bug
import com.composables.icons.lucide.Compass
import com.composables.icons.lucide.ExternalLink
import com.composables.icons.lucide.Gauge
import com.composables.icons.lucide.Github
import com.composables.icons.lucide.Globe
import com.composables.icons.lucide.LayoutGrid
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Maximize2
import com.composables.icons.lucide.Moon
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.PenLine
import com.composables.icons.lucide.Pipette
import com.composables.icons.lucide.Scale
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Shapes
import com.composables.icons.lucide.Shield
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.Smartphone
import com.composables.icons.lucide.Sun
import com.composables.icons.lucide.Trash2

@Composable
private fun ScreenHeader(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        HomeIconButton(Symbol.Back, stringResource(R.string.home_back_to_library), false, onBack, tag = "back-to-library")
        Text(title, Modifier.weight(1f).padding(start = 4.dp), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = HomeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
        trailing()
    }
    HorizontalDivider(color = HomeHairline)
}

@Composable
internal fun retentionText(days: Int) =
    if (days > 0) pluralStringResource(R.plurals.home_trash_retention, days, days) else stringResource(R.string.home_trash_retention_off)

@Composable
internal fun TrashScreen(
    items: List<TrashItem>, retentionDays: Int, now: Long, formatDate: (Long) -> String,
    preview: @Composable (TrashItem, Modifier) -> Unit, onBack: () -> Unit,
    onRestore: (TrashItem) -> Unit, onDelete: (TrashItem) -> Unit, onEmpty: () -> Unit,
) {
    val style = LocalHomeStyle.current
    var confirmDelete by remember { mutableStateOf<TrashItem?>(null) }
    var confirmEmpty by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(HomeBackground).testTag("trash-screen")) {
        ScreenHeader(stringResource(R.string.home_trash_title), onBack) {
            TextButton(onClick = { confirmEmpty = true }, enabled = items.isNotEmpty(), modifier = Modifier.testTag("trash-empty")) { Text(stringResource(R.string.home_trash_empty_action), color = if (items.isNotEmpty()) HomeDanger else HomeMuted) }
        }
        Text(retentionText(retentionDays), Modifier.padding(horizontal = 24.dp, vertical = 14.dp), fontSize = 13.sp, color = HomeMuted)
        if (items.isEmpty()) Column(Modifier.fillMaxWidth().padding(top = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            HomeSymbol(Symbol.Trash, Modifier.size(44.dp), tint = HomeLine)
            Text(stringResource(R.string.home_trash_empty_title), Modifier.padding(top = 16.dp), fontSize = 17.sp, fontWeight = FontWeight.Medium, color = HomeInk)
            Text(stringResource(R.string.home_trash_empty_detail), Modifier.padding(top = 6.dp), fontSize = 13.sp, color = HomeMuted)
        } else BoxWithConstraints(Modifier.fillMaxSize()) {
          // On phones the two actions move under the item so the title is not squeezed.
          val narrow = maxWidth < 560.dp
          LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items, key = { "${it.kind}:${it.id}" }) { item ->
                val left = TrashRules.daysLeft(item.deletedAt, now, retentionDays)
                val actions: @Composable () -> Unit = {
                    TextButton(onClick = { onRestore(item) }, modifier = Modifier.testTag("trash-restore-${item.id}")) { Text(stringResource(R.string.home_restore), color = style.accent) }
                    TextButton(onClick = { confirmDelete = item }, modifier = Modifier.testTag("trash-delete-${item.id}")) { Text(stringResource(R.string.home_delete_permanently), color = HomeDanger, maxLines = 2, fontSize = 13.sp) }
                }
                Column(Modifier.fillMaxWidth().widthIn(max = 900.dp).clip(RoundedCornerShape(style.item)).background(com.allient.lipi.FolioColors.SurfaceRaised).padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("trash-item-${item.id}")) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(44.dp).aspectRatio(.75f).clip(RoundedCornerShape(style.item / 2)).border(1.dp, HomeLine, RoundedCornerShape(style.item / 2)).background(com.allient.lipi.FolioColors.Surface),
                        contentAlignment = Alignment.Center) { preview(item, Modifier.fillMaxSize()) }
                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                        Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = HomeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(stringResource(R.string.home_trash_deleted_on, item.detail, formatDate(item.deletedAt)), Modifier.padding(top = 2.dp), fontSize = 11.sp, color = HomeMuted, maxLines = 2)
                        Text(when (left) { null -> stringResource(R.string.home_trash_kept); 0 -> stringResource(R.string.home_trash_next_start); else -> pluralStringResource(R.plurals.home_trash_days_left, left, left) },
                            Modifier.padding(top = 2.dp), fontSize = 11.sp, color = if (left != null && left <= 3) HomeDanger else HomeMuted)
                    }
                    if (!narrow) actions()
                }
                if (narrow) Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.End) { actions() }
                }
            }
          }
        }
    }
    confirmDelete?.let { item ->
        FolioDialog(
            onDismissRequest = { confirmDelete = null },
            title = stringResource(R.string.home_delete_permanently_title),
            text = stringResource(when (item.kind) {
                "folder" -> R.string.home_delete_folder_forever
                "book" -> R.string.home_delete_book_forever
                else -> R.string.home_delete_note_forever
            }, item.title),
            footerGroup = listOf(
                FolioButtonGroupItem(stringResource(R.string.home_cancel), { confirmDelete = null }),
                FolioButtonGroupItem(stringResource(R.string.home_delete_permanently), { onDelete(item); confirmDelete = null }, tag = "trash-confirm-delete", danger = true),
            ),
        )
    }
    if (confirmEmpty) FolioDialog(
        onDismissRequest = { confirmEmpty = false },
        title = stringResource(R.string.home_empty_trash_title),
        text = pluralStringResource(R.plurals.home_empty_trash_text, items.size, items.size),
        footerGroup = listOf(
            FolioButtonGroupItem(stringResource(R.string.home_cancel), { confirmEmpty = false }),
            FolioButtonGroupItem(stringResource(R.string.home_trash_empty_action), { onEmpty(); confirmEmpty = false }, tag = "trash-confirm-empty", danger = true),
        ),
    )
}

/**
 * A titled group of settings rows on one paper sheet, rows separated by hairlines. The sheet wears
 * the folded page corner and has a second sheet peeking out under it, so a group reads as a stack of
 * paper rather than a card; its label is the emphasized title role.
 */
@Composable
internal fun PreferenceGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    val underSheet = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 6.dp)) {
        Text(title, Modifier.padding(start = 12.dp, end = 8.dp, bottom = 10.dp), style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.primary)
        FolioPageSurface(
            Modifier.fillMaxWidth().drawBehind {
                val inset = 8.dp.toPx()
                val drop = 5.dp.toPx()
                drawRoundRect(
                    color = underSheet,
                    topLeft = Offset(inset, drop),
                    size = Size(size.width - inset * 2, size.height),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                )
            },
            shape = FolioShapes.PageCorner,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(content = content)
        }
    }
}

@Composable
internal fun PreferenceDivider() = HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)

/** The leading mark of a settings row: a soft tile in the accent's container colour with the row's glyph. */
@Composable
internal fun PreferenceIcon(icon: ImageVector) {
    Box(Modifier.size(40.dp).clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center) {
        LucideGlyph(icon, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

/**
 * One setting: an optional leading mark, its name and a short explanation, and its control on the right.
 * [below] is shown under the text across the full width (the accent swatches, a segmented choice).
 */
@Composable
internal fun PreferenceRow(title: String, detail: String? = null, modifier: Modifier = Modifier, below: (@Composable () -> Unit)? = null,
                          leading: (@Composable () -> Unit)? = null, trailing: @Composable () -> Unit = {}) {
    Column(modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.Center) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (detail != null) Text(detail, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 19.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            trailing()
        }
        if (below != null) Box(Modifier.padding(top = 14.dp)) { below() }
    }
}

/**
 * A select: shows the current choice with a chevron and opens a menu of the options, the current one checked.
 * The button is tagged [tag]; each option keeps the tag the old radio rows had (`"$optionTag-<id>"`).
 */
@Composable
internal fun <T> PreferenceSelect(options: List<Pair<T, String>>, selected: T, tag: String, optionTag: String,
                                  leading: (@Composable (T) -> Unit)? = null, onSelect: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second.orEmpty()
    Box {
        Row(Modifier.widthIn(min = 96.dp, max = 220.dp).heightIn(min = 48.dp).clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(role = Role.DropdownList, onClickLabel = current) { open = true }.padding(start = 12.dp, end = 10.dp, top = 6.dp, bottom = 6.dp).testTag(tag),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            leading?.invoke(selected)
            Text(current, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            HomeSymbol(Symbol.ChevronDown, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(open, { open = false }, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
            options.forEach { (id, label) ->
                val chosen = id == selected
                DropdownMenuItem(text = { Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal) },
                    onClick = { open = false; if (!chosen) onSelect(id) },
                    leadingIcon = leading?.let { { it(id) } },
                    trailingIcon = { if (chosen) HomeSymbol(Symbol.Check, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary) else Spacer(Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("$optionTag-$id").semantics { this.selected = chosen })
            }
        }
    }
}

/** The device-language phone icon, or the language's flag. */
@Composable
private fun LanguageMark(tag: String) {
    val flag = com.allient.lipi.AppLanguages.supported.firstOrNull { it.tag == tag }?.flag
    if (flag == null) HomeSymbol(Symbol.Smartphone, Modifier.size(18.dp))
    else Text(flag, fontSize = 18.sp, modifier = Modifier.clearAndSetSemantics { })
}

@Composable
internal fun PreferenceSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(checked, onCheckedChange = null, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary,
        checkedThumbColor = MaterialTheme.colorScheme.onPrimary, uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        uncheckedBorderColor = MaterialTheme.colorScheme.outline, uncheckedThumbColor = MaterialTheme.colorScheme.outline))
}

/**
 * The accent colours as ink blots; the chosen one morphs and a hand-drawn ring settles around it.
 * Each keeps its tag and its "selected" semantics.
 */
@Composable
private fun AccentSwatches(selected: String, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AccentPresets.forEachIndexed { index, preset ->
            val chosen = preset.id == selected
            val name = accentName(preset)
            val ring = remember { Animatable(0f) }
            val spec = FolioMotion.defaultSpatial<Float>()
            LaunchedEffect(chosen) { ring.animateTo(if (chosen) 1f else 0f, spec) }
            val morph by animateFloatAsState(if (chosen) 1f else 0f)
            Box(
                Modifier.size(52.dp).selectable(chosen, role = Role.RadioButton) { onSelect(preset.id) }
                    .testTag("accent-${preset.id}").semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(44.dp)) {
                    val centre = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension * .28f
                    drawInkBlot(centre, radius, index, morph, preset.primary)
                    if (ring.value > 0f) drawHandDrawnRing(centre, radius * 1.65f, ring.value, preset.primary)
                }
            }
        }
    }
}

/** A wobbly ink blot: lobes around [centre], the shape growing and wobbling with [morph] (0..1). */
private fun DrawScope.drawInkBlot(centre: Offset, radius: Float, seed: Int, morph: Float, colour: Color) {
    val lobes = 9
    val wobble = .10f + .10f * morph
    val grow = 1f + .14f * morph
    fun r(i: Int): Float {
        val angle = i * 2f * PI.toFloat() / lobes + seed * 1.7f
        return radius * grow * (1f + wobble * sin(angle * 3f + seed))
    }
    fun point(i: Int): Offset {
        val angle = i * 2f * PI.toFloat() / lobes + seed * 1.7f
        return centre + Offset(cos(angle) * r(i), sin(angle) * r(i))
    }
    val path = Path()
    for (i in 0 until lobes) {
        val from = point(i)
        val to = point(i + 1)
        val mid = (i + .5f) * 2f * PI.toFloat() / lobes + seed * 1.7f
        val bulge = radius * grow * (1.22f + wobble)
        val control = centre + Offset(cos(mid) * bulge, sin(mid) * bulge)
        if (i == 0) path.moveTo(from.x, from.y)
        path.quadraticTo(control.x, control.y, to.x, to.y)
    }
    path.close()
    drawPath(path, colour)
}

/** A hand-drawn ring: an open, slightly wobbly ellipse with crossing ends, drawn to [progress]. */
private fun DrawScope.drawHandDrawnRing(centre: Offset, radius: Float, progress: Float, colour: Color) {
    val path = Path()
    val steps = 48
    // A little over a full turn, so the ends cross like a pen lifted late.
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val angle = -PI.toFloat() / 2f + t * 1.04f * 2f * PI.toFloat()
        val r = radius * (1f + .045f * sin(t * 7f * PI.toFloat() + 1.3f))
        val p = centre + Offset(cos(angle) * r, sin(angle) * r * .97f)
        if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
    }
    val measure = PathMeasure().apply { setPath(path, false) }
    val piece = Path()
    measure.getSegment(0f, measure.length * progress, piece, true)
    drawPath(piece, colour, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
internal fun PreferencesScreen(value: HomePreferences, onChange: (HomePreferences) -> Unit, onBack: () -> Unit, onOpenBackup: () -> Unit, onOpenPen: (() -> Unit)? = null) {
    var confirmReset by remember { mutableStateOf(false) }
    // Resolved here, in a composable body: the segmented rows take plain label lambdas.
    val themeLabels = HashMap<String, String>()
    for (mode in ThemeModes) themeLabels[mode] = themeName(mode)
    val gridLabel = stringResource(R.string.home_view_grid)
    val listLabel = stringResource(R.string.home_view_list)
    val cornerLabels = HashMap<String, String>()
    for ((id, _) in CornerStyles) cornerLabels[id] = cornerStyleName(id)
    Column(Modifier.fillMaxSize().background(HomeBackground).testTag("preferences-screen")) {
        FolioTopAppBar(title = stringResource(R.string.prefs_title),
            navigationIcon = { HomeIconButton(Symbol.Back, stringResource(R.string.home_back_to_library), false, onBack, tag = "back-to-library") })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                PreferenceGroup(stringResource(R.string.prefs_group_general)) {
                    val languages = listOf("" to stringResource(R.string.pref_language_system)) + com.allient.lipi.AppLanguages.supported.map { it.tag to it.nativeName }
                    PreferenceRow(stringResource(R.string.pref_language_title), stringResource(R.string.pref_language_detail), leading = { PreferenceIcon(Lucide.Globe) }) {
                        // A flag beside each language and a phone for "Device language" make the list quick to scan.
                        PreferenceSelect(languages, value.language, "pref-language", "language", leading = { tag -> LanguageMark(tag) }) { onChange(value.copy(language = it)) }
                    }
                    PreferenceDivider()
                    PreferenceRow(stringResource(R.string.profession_pref_title), stringResource(R.string.profession_pref_detail), leading = { PreferenceIcon(Lucide.Compass) }) {
                        val choices = (if (value.profession == com.allient.lipi.Professions.UNSET) listOf(com.allient.lipi.Professions.UNSET) else emptyList()) + com.allient.lipi.Professions.ids
                        PreferenceSelect(choices.map { it to professionName(it) }, value.profession, "pref-profession", "profession") { onChange(value.copy(profession = it)) }
                    }
                    PreferenceDivider()
                    PreferenceRow(stringResource(R.string.prefs_fullscreen_title), stringResource(R.string.prefs_fullscreen_detail),
                        Modifier.toggleable(value.startFullscreen, role = Role.Switch) { onChange(value.copy(startFullscreen = it)) }.testTag("pref-start-fullscreen"),
                        leading = { PreferenceIcon(Lucide.Maximize2) }) {
                        PreferenceSwitch(value.startFullscreen) { onChange(value.copy(startFullscreen = it)) }
                    }
                }
                PreferenceGroup(stringResource(R.string.prefs_group_library)) {
                    PreferenceRow(stringResource(R.string.prefs_view_title), stringResource(R.string.prefs_view_detail),
                        leading = { PreferenceIcon(Lucide.LayoutGrid) }, below = {
                            FolioToggleGroup(
                                options = listOf("grid", "list"),
                                selected = value.viewMode,
                                onSelected = { onChange(value.copy(viewMode = it)) },
                                label = { if (it == "list") listLabel else gridLabel },
                                modifier = Modifier.fillMaxWidth().testTag("pref-view"),
                                tag = { "view-$it" },
                            )
                        })
                    PreferenceDivider()
                    PreferenceRow(stringResource(R.string.prefs_sort_title), stringResource(R.string.prefs_sort_detail), leading = { PreferenceIcon(Lucide.SlidersHorizontal) }) {
                        PreferenceSelect(HomeSort.all.map { (id, _) -> id to sortName(id) }, value.sort, "pref-sort", "sort") { onChange(value.copy(sort = it)) }
                    }
                    PreferenceDivider()
                    PreferenceRow(stringResource(R.string.prefs_trash_title), stringResource(R.string.prefs_trash_detail), leading = { PreferenceIcon(Lucide.Trash2) }) {
                        PreferenceSelect(TrashRules.retentionOptions.map { (days, _) -> days to retentionName(days) }, value.trashRetentionDays, "pref-retention", "retention") {
                            onChange(value.copy(trashRetentionDays = it))
                        }
                    }
                    PreferenceDivider()
                    PreferenceRow(stringResource(R.string.prefs_ink_search_title), stringResource(R.string.prefs_ink_search_detail),
                        Modifier.toggleable(value.searchHandwriting, role = Role.Switch) { onChange(value.copy(searchHandwriting = it)) }.testTag("pref-ink-search"),
                        leading = { PreferenceIcon(Lucide.Search) }) {
                        PreferenceSwitch(value.searchHandwriting) { onChange(value.copy(searchHandwriting = it)) }
                    }
                }
                PreferenceGroup(stringResource(R.string.prefs_group_appearance)) {
                    PreferenceRow(stringResource(R.string.prefs_theme_title), stringResource(R.string.prefs_theme_detail),
                        leading = { PreferenceIcon(Lucide.Palette) }, below = {
                            // The phone stands for "Device setting", as in the language list.
                            FolioToggleGroup(
                                options = ThemeModes,
                                selected = value.theme,
                                onSelected = { if (it != value.theme) onChange(value.copy(theme = it)) },
                                label = { themeLabels[it] ?: it },
                                icon = { id -> when (id) { "light" -> Lucide.Sun; "dark" -> Lucide.Moon; else -> Lucide.Smartphone } },
                                modifier = Modifier.fillMaxWidth().testTag("pref-theme"),
                                tag = { "theme-$it" },
                            )
                        })
                    PreferenceDivider()
                    PreferenceRow(stringResource(R.string.prefs_accent_title), stringResource(R.string.prefs_accent_detail),
                        leading = { PreferenceIcon(Lucide.Pipette) }, below = { AccentSwatches(value.accent) { onChange(value.copy(accent = it)) } })
                    PreferenceDivider()
                    PreferenceRow(stringResource(R.string.prefs_corners_title), stringResource(R.string.prefs_corners_detail),
                        leading = { PreferenceIcon(Lucide.Shapes) }, below = {
                            FolioToggleGroup(
                                options = CornerStyles.map { it.first },
                                selected = value.corners,
                                onSelected = { if (it != value.corners) onChange(value.copy(corners = it)) },
                                label = { cornerLabels[it] ?: it },
                                modifier = Modifier.fillMaxWidth().testTag("pref-corners"),
                                tag = { "corners-$it" },
                            )
                        })
                }
                if (onOpenPen != null) PreferenceGroup(stringResource(R.string.prefs_pen_title)) {
                    PreferenceRow(stringResource(R.string.prefs_pen_pressure_title), stringResource(R.string.prefs_pen_pressure_detail),
                        Modifier.clickable(onClick = onOpenPen).testTag("pref-pen-pressure"), leading = { PreferenceIcon(Lucide.PenLine) }) {
                        HomeSymbol(Symbol.ChevronRight, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                PreferenceGroup(stringResource(R.string.prefs_backup_title)) {
                    PreferenceRow(stringResource(R.string.backup_settings_title), stringResource(R.string.prefs_backup_detail),
                        Modifier.clickable(onClick = onOpenBackup).testTag("pref-backup-settings"), leading = { PreferenceIcon(Lucide.ArchiveRestore) }) {
                        HomeSymbol(Symbol.ChevronRight, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                PreferenceGroup(stringResource(R.string.prefs_privacy_title)) {
                    PreferenceRow(stringResource(R.string.prefs_usage_title), stringResource(R.string.prefs_usage_detail),
                        Modifier.toggleable(value.shareUsageStats, role = Role.Switch) { onChange(value.copy(shareUsageStats = it)) }.testTag("pref-usage-stats"),
                        leading = { PreferenceIcon(Lucide.Gauge) }) {
                        PreferenceSwitch(value.shareUsageStats) { onChange(value.copy(shareUsageStats = it)) }
                    }
                }
                TextButton(onClick = { confirmReset = true }, modifier = Modifier.padding(top = 24.dp).heightIn(min = 48.dp).testTag("pref-reset"), shape = MaterialTheme.shapes.small) {
                    Text(stringResource(R.string.prefs_reset), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (confirmReset) FolioDialog(
        onDismissRequest = { confirmReset = false },
        title = stringResource(R.string.prefs_reset_title),
        footerGroup = listOf(
            FolioButtonGroupItem(stringResource(R.string.home_cancel), { confirmReset = false }),
            FolioButtonGroupItem(stringResource(R.string.prefs_reset_confirm), {
                onChange(HomePreferences(shareUsageStats = value.shareUsageStats, language = value.language, profession = value.profession)); confirmReset = false
            }, tag = "pref-confirm-reset", danger = true),
        ),
    ) {
        // A separated danger sheet: its own paper note in the error tone, apart from the rest of the dialog.
        Surface(Modifier.fillMaxWidth().padding(top = 16.dp), shape = FolioShapes.PageCorner, color = MaterialTheme.colorScheme.errorContainer) {
            Text(stringResource(R.string.prefs_reset_text), Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

/** The Lipi mark drawn once on entry: the script L by the pen, then the i's dot landing. */
@Composable
private fun AboutMark(modifier: Modifier, color: Color) {
    val stroke = remember { PathParser().parsePathString(LIPI_MARK_STROKE).toPath() }
    val measure = remember { PathMeasure().apply { setPath(stroke, false) } }
    val length = remember { measure.length }
    val piece = remember { Path() }
    val progress = remember { Animatable(0f) }
    val spec = FolioMotion.slowSpatial<Float>()
    LaunchedEffect(Unit) { progress.animateTo(1f, spec) }
    Canvas(modifier) {
        // The mark's own bounds (the stroke plus the dot), so it fills the canvas whatever its size.
        val markWidth = LIPI_MARK_DOT_X + LIPI_MARK_DOT_R - 180f
        val markHeight = 390f - 105f
        val box = min(size.width / markWidth, size.height / markHeight) * .94f
        val offsetX = (size.width - markWidth * box) / 2f - 180f * box
        val offsetY = (size.height - markHeight * box) / 2f - 105f * box
        withTransform({
            translate(offsetX, offsetY)
            scale(box, box, Offset.Zero)
        }) {
            piece.reset()
            measure.getSegment(0f, length * progress.value, piece, true)
            drawPath(piece, color, style = Stroke(26f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val land = ((progress.value - .7f) / .3f).coerceIn(0f, 1f)
            if (land > 0f) drawCircle(color, LIPI_MARK_DOT_R * land, Offset(LIPI_MARK_DOT_X, LIPI_MARK_DOT_Y))
        }
    }
}

private data class AboutLink(val tag: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val title: String, val subtitle: String, val url: String)

@Composable
internal fun AboutScreen(version: String, onBack: () -> Unit) {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val inAppBrowser = com.allient.lipi.LocalInAppBrowser.current
    val penButtonTest = com.allient.lipi.LocalPenButtonTest.current
    var librariesOpen by rememberSaveable { mutableStateOf(false) }
    fun openAllient() { inAppBrowser?.invoke(com.allient.lipi.FolioLinks.ALLIENT) ?: uriHandler.openUri(com.allient.lipi.FolioLinks.ALLIENT) }
    val links = listOf(
        AboutLink("github", Lucide.Github, stringResource(R.string.about_link_star), "github.com/PhataBaniyan/Lipi", com.allient.lipi.FolioLinks.GITHUB),
        AboutLink("issues", Lucide.Bug, stringResource(R.string.about_link_issues), stringResource(R.string.about_link_issues_detail), com.allient.lipi.FolioLinks.ISSUES),
    )
    val libraries = listOf("Jetpack Ink" to stringResource(R.string.about_lib_ink), "PDFium" to stringResource(R.string.about_lib_pdfium), "PdfBox-Android" to stringResource(R.string.about_lib_pdfbox),
        "Readium" to stringResource(R.string.about_lib_readium), "ML Kit Text Recognition" to stringResource(R.string.about_lib_mlkit), "ML Kit Digital Ink and Language ID" to stringResource(R.string.about_lib_mlkit_ink), "Zstandard (zstd-jni)" to stringResource(R.string.about_lib_zstd),
        "RBush, quickselect" to stringResource(R.string.about_lib_rbush),
        "Lucide" to stringResource(R.string.about_lib_lucide), "Geist" to stringResource(R.string.about_lib_geist),
        "Excalifont, Caveat, Kalam…" to stringResource(R.string.about_lib_hand_fonts), "Unicode CLDR" to stringResource(R.string.about_lib_cldr))
    Column(Modifier.fillMaxSize().background(HomeBackground).testTag("about-screen")) {
        FolioTopAppBar(title = stringResource(R.string.about_title),
            navigationIcon = { HomeIconButton(Symbol.Back, stringResource(R.string.home_back_to_library), false, onBack, tag = "back-to-library") })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = 680.dp).fillMaxWidth()) {
                // Small "Made at Allient" badge, like the one in the README; opens allient.io inside the app.
                // It is a fixed brand mark (like the wordmark beside it), so its greys do not follow the theme.
                val openAllientLabel = stringResource(R.string.about_open_allient)
                val madeAtAllient = stringResource(R.string.about_made_at_allient)
                @Composable fun MadeAtAllient(modifier: Modifier) {
                    Row(modifier.clip(RoundedCornerShape(4.dp)).height(IntrinsicSize.Min)
                        .clickable(role = Role.Button, onClickLabel = openAllientLabel) { openAllient() }
                        .semantics(mergeDescendants = true) { contentDescription = madeAtAllient }.testTag("about-maintainer"),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.about_made_at), Modifier.fillMaxHeight().background(Color(0xFFE4E7EB)).padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp, color = Color(0xFF4B5563))
                        Box(Modifier.fillMaxHeight().background(Color(0xFFF3F4F6)).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                            com.allient.lipi.AllientLogo(Modifier.height(13.dp))
                        }
                    }
                }
                // On a phone the badge beside the title left the title and tagline a few letters wide (issue #16): it goes on its own line under the version there.
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val compact = maxWidth < 460.dp
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (compact) 14.dp else 18.dp)) {
                        Box(Modifier.size(if (compact) 64.dp else 84.dp).clip(FolioShapes.PageCornerLarge)
                            .background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                            AboutMark(Modifier.size(if (compact) 44.dp else 60.dp), color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Lipi", style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface, letterSpacing = (-.5).sp)
                            Text(stringResource(R.string.about_tagline), Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary)
                            Text(stringResource(R.string.about_version, version), Modifier.padding(top = 10.dp).clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.secondaryContainer).padding(horizontal = 12.dp, vertical = 4.dp).testTag("about-version")
                                .then(if (penButtonTest != null) Modifier.pointerInput(Unit) { detectTapGestures(onLongPress = { penButtonTest() }) } else Modifier),
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer, maxLines = 1)
                            if (compact) MadeAtAllient(Modifier.padding(top = 10.dp))
                        }
                        if (!compact) MadeAtAllient(Modifier.align(Alignment.Top).padding(top = 6.dp))
                    }
                }
                // Privacy as a paper note: the same words, on a sheet of the library's paper.
                FolioPageSurface(Modifier.padding(top = 24.dp).fillMaxWidth(), shape = FolioShapes.PageCornerLarge,
                    color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LucideGlyph(Lucide.Shield, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(stringResource(R.string.about_privacy_title), style = MaterialTheme.typography.titleMediumEmphasized, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(stringResource(R.string.about_privacy_body), style = MaterialTheme.typography.bodyMedium, lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.about_privacy_internet), style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .82f))
                    }
                }
                PreferenceGroup(stringResource(R.string.about_links)) {
                    links.forEachIndexed { index, link ->
                        FolioListRow(title = link.title, supportingText = link.subtitle,
                            leadingContent = { PreferenceIcon(link.icon) },
                            onClick = { uriHandler.openUri(link.url) },
                            modifier = Modifier.testTag("about-link-${link.tag}").semantics { contentDescription = "${link.title}, ${link.subtitle}" },
                            trailingContent = { LucideGlyph(Lucide.ExternalLink, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) })
                        if (index < links.lastIndex) PreferenceDivider()
                    }
                }
                // Closed by default: the credits are long on a phone, and the header opens them.
                Column(Modifier.padding(top = 26.dp).fillMaxWidth()) {
                    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column {
                            Row(Modifier.fillMaxWidth().clickable { librariesOpen = !librariesOpen }.padding(horizontal = 16.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.about_libraries), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary)
                                HomeSymbol(Symbol.ChevronDown, Modifier.size(18.dp).rotate(if (librariesOpen) 180f else 0f), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (librariesOpen) {
                                PreferenceDivider()
                                libraries.forEachIndexed { index, (name, use) ->
                                    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                                        Text(name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(use, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (index < libraries.lastIndex) PreferenceDivider()
                                }
                            }
                        }
                    }
                }
                Text(stringResource(R.string.about_footer), Modifier.padding(top = 24.dp, bottom = 8.dp).clickable(role = Role.Button, onClickLabel = openAllientLabel) { openAllient() }.testTag("about-allient").fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
