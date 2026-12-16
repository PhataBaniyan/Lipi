package com.allient.lipi

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import com.allient.lipi.reader.AnnotationKind
import com.allient.lipi.reader.ReaderAnnotation
import com.composables.icons.lucide.*
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat

@Composable
/** [tag] is the stable English name behind the test tag; [label] is the translated text. */
internal fun ReaderGestureToggle(label: String, checked: Boolean, enabled: Boolean = true, tag: String = label, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked, onChange, enabled = enabled, modifier = Modifier.testTag("reader-gesture-${stableControlSlug(tag)}").semantics { contentDescription = label })
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}


@Composable
internal fun ReaderStatusLine(position: String, chapter: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var battery by remember { mutableIntStateOf(-1) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                now = System.currentTimeMillis()
                if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                    battery = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else -1
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK); addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED); addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)?.let { receiver.onReceive(context, it) }
        onDispose { context.unregisterReceiver(receiver) }
    }
    val ink = MaterialTheme.colorScheme.onSurfaceVariant
    Row(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer).padding(horizontal = 16.dp, vertical = 7.dp).testTag("reader-status-line"), verticalAlignment = Alignment.CenterVertically) {
        Text(android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(now)), style = MaterialTheme.typography.labelSmall)
        if (battery >= 0) {
            Canvas(Modifier.padding(start = 10.dp, end = 4.dp).size(20.dp, 10.dp)) {
                drawRect(ink, size = Size(size.width * .88f, size.height), style = Stroke(1.dp.toPx()))
                drawRect(ink, topLeft = Offset(size.width * .9f, size.height * .3f), size = Size(size.width * .1f, size.height * .4f))
                drawRect(ink, topLeft = Offset(2.dp.toPx(), 2.dp.toPx()), size = Size((size.width * .88f - 4.dp.toPx()) * battery / 100f, size.height - 4.dp.toPx()))
            }
            val level = readerPercent(battery / 100.0)
            val description = stringResource(R.string.reader_battery, level)
            Text(level, Modifier.semantics { contentDescription = description }, style = MaterialTheme.typography.labelSmall)
        }
        Text(chapter, Modifier.weight(1f).padding(horizontal = 12.dp), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(position, style = MaterialTheme.typography.labelSmall)
    }
}

/** A brightness slider for the PDF: darker to the left, lighter to the right, the middle is the page as it is. */
@Composable
internal fun ReaderBrightnessRow(label: String, value: Float, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp).heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.width(112.dp), style = MaterialTheme.typography.bodyMedium)
        Slider(value, onChange, Modifier.weight(1f).testTag("reader-brightness").semantics { contentDescription = label }, valueRange = -PDF_BRIGHTNESS_RANGE..PDF_BRIGHTNESS_RANGE)
    }
}

/** How far the PDF brightness slider goes each way, in the colour offset the page is drawn with (0 to 255). */
internal const val PDF_BRIGHTNESS_RANGE = 80f

/** Compact endpoint symbols and a numeric slider, stacked on phone widths. */
@Composable
internal fun ReaderContrastRow(label: String, value: Int, maximum: Int, kind: String, tag: String = label, onChange: (Int) -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    val endpoint: @Composable (Boolean) -> Unit = { strong ->
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            if (kind == "bold") Text("B", fontSize = 26.sp, fontWeight = if (strong) FontWeight.Bold else FontWeight.Light)
            else Canvas(Modifier.size(24.dp)) {
                if (kind == "sharpen") {
                    val triangle = Path().apply { moveTo(size.width / 2, 1f); lineTo(size.width - 1, size.height - 2); lineTo(1f, size.height - 2); close() }
                    drawPath(triangle, ink, style = Stroke(1.dp.toPx()))
                    if (strong) drawPath(Path().apply { moveTo(size.width / 2, 1f); lineTo(size.width - 1, size.height - 2); lineTo(size.width / 2, size.height - 2); close() }, ink)
                    else repeat(3) { n -> val y = size.height * (.45f + n * .16f); drawLine(ink, Offset(size.width * .4f, y), Offset(size.width * .65f, y), 1.dp.toPx()) }
                } else {
                    drawCircle(ink, radius = size.minDimension * .43f, style = Stroke(1.dp.toPx()))
                    if (kind == "dark" && strong) drawArc(ink, -90f, 180f, true, topLeft = Offset(size.width * .07f, size.height * .07f), size = Size(size.width * .86f, size.height * .86f))
                    if (kind == "bleach" && !strong) repeat(3) { n -> drawLine(ink, Offset(size.width * .25f, size.height * (.3f + n * .2f)), Offset(size.width * .75f, size.height * (.3f + n * .2f)), 1.dp.toPx()) }
                }
            }
        }
    }
    val controls: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            endpoint(false)
            Slider(value.toFloat(), { onChange(it.toInt()) }, valueRange = 0f..maximum.toFloat(), steps = maximum - 1,
                modifier = Modifier.weight(1f).testTag("reader-contrast-${stableControlSlug(tag)}").semantics { contentDescription = label })
            endpoint(true)
            Text("$value", Modifier.width(32.dp), style = MaterialTheme.typography.labelMedium, textAlign = androidx.compose.ui.text.style.TextAlign.End)
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp)) {
        if (maxWidth < 440.dp) Column {
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            controls()
        } else Row(Modifier.heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(.3f), style = MaterialTheme.typography.bodyMedium)
            Box(Modifier.weight(.7f)) { controls() }
        }
    }
    HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

/** Deliberately quiet, high-contrast chrome, matching the paper-first reader. Compact: 50 dp tall with a 22 dp icon over a short label. */
@Composable private fun ReaderActionLayout(
    label: String, tag: String, modifier: Modifier, active: Boolean, enabled: Boolean, onClick: () -> Unit,
    icon: @Composable (tint: Color) -> Unit,
) {
    val ink = MaterialTheme.colorScheme.onSurface
    val activeContainer = MaterialTheme.colorScheme.secondaryContainer
    val activeContent = MaterialTheme.colorScheme.onSecondaryContainer
    Column(modifier.testTag("reader-${stableControlSlug(tag)}").heightIn(min = 50.dp).clickable(enabled, role = Role.Button, onClick = onClick)
        .semantics(mergeDescendants = true) { contentDescription = label; selected = active },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.padding(bottom = 1.dp).size(width = 38.dp, height = 28.dp).clip(RoundedCornerShape(14.dp))
            .background(if (active) activeContainer else Color.Transparent), contentAlignment = Alignment.Center) {
            icon(if (!enabled) ink.copy(alpha = .3f) else if (active) activeContent else ink)
        }
        Text(label, fontSize = 10.5.sp, lineHeight = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = when { !enabled -> ink.copy(alpha = .3f); active -> activeContent; else -> ink },
            fontWeight = if (active) FontWeight.SemiBold else null)
    }
}

@Composable internal fun ReaderAction(
    icon: InkIcon, label: String, modifier: Modifier = Modifier,
    active: Boolean = false, enabled: Boolean = true, tag: String = label, onClick: () -> Unit,
) = ReaderActionLayout(label, tag, modifier, active, enabled, onClick) { tint -> InkSymbol(icon, Modifier.size(22.dp), tint) }

/** Same bar button with a Lucide icon, for reader controls that have no custom Folio glyph. */
@Composable internal fun ReaderAction(
    icon: ImageVector, label: String, modifier: Modifier = Modifier,
    active: Boolean = false, enabled: Boolean = true, tag: String = label, onClick: () -> Unit,
) = ReaderActionLayout(label, tag, modifier, active, enabled, onClick) { tint -> LucideGlyph(icon, Modifier.size(22.dp), tint) }

/** The bottom tabs. [tab] values ("Contents", "Progress", …) are state keys and test tags, shown translated. */
@Composable internal fun ReaderTabBar(tab: String, onTab: (String) -> Unit) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            listOf("Contents" to Lucide.TableOfContents, "Progress" to Lucide.Gauge, "Format" to Lucide.ALargeSmall,
                "Contrast" to Lucide.Contrast, "Navigation" to Lucide.Compass, "Split View" to Lucide.Columns2).forEach { (name, icon) ->
                Box(Modifier.weight(1f)) {
                    ReaderAction(icon, readerTabLabel(name), Modifier.fillMaxWidth().padding(vertical = 2.dp), active = tab == name, tag = name) { onTab(name) }
                }
            }
        }
    }
}

@Composable internal fun ReaderSettingRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.widthIn(min = 100.dp).weight(.35f), style = MaterialTheme.typography.bodyMedium)
        InkToolButton(InkIcon.ZoomOut, stringResource(R.string.reader_decrease, label), { onChange((value - 1f).coerceAtLeast(range.start)) }, buttonSize = 48.dp, tint = MaterialTheme.colorScheme.onSurface)
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range, modifier = Modifier.weight(.65f))
        InkToolButton(InkIcon.ZoomIn, stringResource(R.string.reader_increase, label), { onChange((value + 1f).coerceAtMost(range.endInclusive)) }, buttonSize = 48.dp, tint = MaterialTheme.colorScheme.onSurface)
        Text("${value.toInt()}", Modifier.width(30.dp), style = MaterialTheme.typography.labelMedium, textAlign = androidx.compose.ui.text.style.TextAlign.End)
    }
    HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.outlineVariant)
}


/** One reader pen button: the bar [label] ("Pen", "Highlight", …) and the shared notebook preset it draws with. */
internal data class ReaderBrushSlot(val label: String, val brush: BrushStyle)

/** The bar label of a pen: its preset label, with the highlighter shortened so the bar stays compact. */
private fun readerPenLabel(brush: BrushStyle) = if (brush.label == "Highlighter") "Highlight" else brush.label

/**
 * The pens the reader offers: every pen saved in the shared notebook [presets], in the user's order, so colours,
 * widths and several highlighters carry over and one tap picks any of them. The [selected] brush is appended when it
 * is not among them, so the pen in use is always visible. Without any saved pen the catalog's Pen, Highlighter and
 * Pencil stand in.
 */
internal fun readerBrushes(presets: List<BrushStyle>, selected: BrushStyle): List<ReaderBrushSlot> {
    val saved = presets.filterNot { it.eraser }.ifEmpty { listOf("Pen", "Highlighter", "Pencil").map { type -> brushes.first { it.name == type } } }
    val extra = selected.takeIf { pen -> !pen.eraser && saved.none { it.presetId == pen.presetId } }
    return (saved + listOfNotNull(extra)).map { ReaderBrushSlot(readerPenLabel(it), it) }
}

/** [ReaderAction]'s compact layout for drawing tools: the selected tool gets a sage pill and a sage label. */
@Composable private fun ReaderToolAction(
    label: String, tag: String, description: String, modifier: Modifier, active: Boolean,
    onClick: () -> Unit, onLongClick: (() -> Unit)? = null, icon: @Composable (tint: Color) -> Unit,
) {
    val ink = MaterialTheme.colorScheme.onSurface
    val activeContainer = MaterialTheme.colorScheme.secondaryContainer
    val activeContent = MaterialTheme.colorScheme.onSecondaryContainer
    Column(modifier.testTag(tag).heightIn(min = 50.dp).combinedClickable(role = Role.Button, onClick = onClick, onLongClick = onLongClick)
        .semantics(mergeDescendants = true) { contentDescription = description; selected = active },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.padding(bottom = 1.dp).size(width = 38.dp, height = 28.dp).clip(RoundedCornerShape(14.dp))
            .background(if (active) activeContainer else Color.Transparent),
            contentAlignment = Alignment.Center) { icon(if (active) activeContent else ink) }
        Text(label, fontSize = 10.5.sp, lineHeight = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = if (active) activeContent else ink, fontWeight = if (active) FontWeight.SemiBold else null)
    }
}

/** Width of a resting pen in the reader strip and of the selected one, which grows into a pill with its stroke preview. */
private val ReaderPenRestWidth = 40.dp
private val ReaderPenSelectedWidth = 74.dp

/**
 * The reader pens as one connected toggle group (DESIGN.md, reader P0): the pen in use grows into a
 * pill that previews its stroke, the others stay compact. Tap picks a pen and starts drawing; tapping
 * the pen in use again (or long-pressing any pen) opens its settings. The strip scrolls sideways when
 * there are more pens than fit, and follows the pen in use.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable internal fun ReaderBrushButtons(
    slots: List<ReaderBrushSlot>, brushes: BrushPresetsState, drawing: Boolean,
    onBrush: (BrushStyle) -> Unit, onBrushChange: (BrushStyle) -> Unit,
) {
    var settingsFor by remember { mutableStateOf<String?>(null) }
    // Three pens on a phone, five on a tablet, as wide as the old fixed slots.
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 600
    val scroll = rememberScrollState()
    val intoView = remember { BringIntoViewRequester() }
    LaunchedEffect(brushes.selected.presetId, slots.size, drawing) {
        // Only when a pen is picked: the requester is attached to the pen in use, and none is in use while reading.
        if (drawing) runCatching { intoView.bringIntoView() }
    }
    Row(
        Modifier.widthIn(max = 52.dp * (if (compact) 3 else 5)).clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(3.dp).horizontalScroll(scroll),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        slots.forEach { slot ->
            val active = drawing && slot.brush.presetId == brushes.selected.presetId
            val description = stringResource(R.string.reader_brush_description, slot.label, slot.brush.label)
            val width by animateDpAsState(
                if (active) ReaderPenSelectedWidth else ReaderPenRestWidth,
                animationSpec = FolioMotion.defaultSpatial(), label = "reader pen",
            )
            Box {
                Row(
                    Modifier.then(if (active) Modifier.bringIntoViewRequester(intoView) else Modifier)
                        .width(width).height(38.dp).clip(CircleShape)
                        .background(if (active) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                        .combinedClickable(
                            role = Role.Button,
                            onClick = { if (active) settingsFor = slot.brush.presetId else onBrush(slot.brush) },
                            onLongClick = { onBrush(slot.brush); settingsFor = slot.brush.presetId },
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = description
                            selected = active
                        }
                        .testTag("reader-brush-${stableControlSlug(slot.label)}")
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    BrushGlyph(slot.brush.name, slot.brush.color, Modifier.size(width = 17.dp, height = 20.dp))
                    if (active) ReaderStrokePreview(slot.brush)
                }
                DropdownMenu(settingsFor == slot.brush.presetId, onDismissRequest = { settingsFor = null },
                    modifier = Modifier.penPressureFilter().width(360.dp).heightIn(max = 900.dp)) {
                    BrushSettings(brushes.selected, brushes.options, onBrushChange,
                        onAdd = { val added = brushes.add(brushes.selected); onBrush(added); settingsFor = added.presetId },
                        onDelete = { if (brushes.delete()) { onBrush(brushes.selected); settingsFor = null } }, editHint = stringResource(R.string.reader_pen_edit_hint))
                }
            }
        }
    }
}

/** The short line of the selected pen: its ink colour, as thick as the pen writes. */
@Composable private fun ReaderStrokePreview(brush: BrushStyle) {
    val colour = Color(brush.color)
    Canvas(Modifier.width(26.dp).height(14.dp)) {
        val stroke = (brush.width * .5f).coerceIn(1.5f, 7f).dp.toPx()
        drawLine(
            colour.copy(alpha = colour.alpha.coerceAtLeast(.55f)),
            Offset(0f, size.height / 2), Offset(size.width, size.height / 2),
            strokeWidth = stroke, cap = StrokeCap.Round,
        )
    }
}

/**
 * Read or Annotate as one connected pair (DESIGN.md, reader P0): the eye puts the pen down, the pen
 * in use starts drawing. The segment of the current mode grows wider on the group's shared track.
 */
@Composable internal fun ReaderModeGroup(
    reading: Boolean, annotating: Boolean, brush: BrushStyle,
    onRead: () -> Unit, onAnnotate: () -> Unit,
) {
    Row(
        Modifier.height(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReaderModeSegment(reading, stringResource(R.string.reader_read_mode_description), "reader-read", onRead) { tint ->
            InkSymbol(InkIcon.Visibility, Modifier.size(20.dp), tint)
        }
        ReaderModeSegment(annotating, brush.label, "reader-annotate", onAnnotate) {
            BrushGlyph(brush.name, brush.color, Modifier.size(width = 18.dp, height = 20.dp))
        }
    }
}

/** One segment of [ReaderModeGroup]: a pill on the shared track, wider while it is the current mode. */
@Composable private fun ReaderModeSegment(
    selected: Boolean, description: String, tag: String, onClick: () -> Unit, glyph: @Composable (Color) -> Unit,
) {
    val width by animateDpAsState(if (selected) 52.dp else 40.dp, animationSpec = FolioMotion.defaultSpatial(), label = "reader mode")
    Box(
        Modifier.width(width).height(36.dp).clip(CircleShape)
            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                this.selected = selected
            }
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) { glyph(if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface) }
}


/** A thin vertical line that sets the pens section apart from the other buttons of the bar. */
@Composable internal fun ReaderBarDivider() {
    Box(Modifier.height(50.dp).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.width(1.dp).height(30.dp).background(MaterialTheme.colorScheme.outlineVariant))
    }
}

/** The eraser in the same compact style as the reader pens; tapping it while erasing returns to reading. */
@Composable internal fun ReaderEraserAction(active: Boolean, onClick: () -> Unit) =
    ReaderToolAction(stringResource(R.string.reader_eraser), "reader-eraser", stringResource(R.string.reader_eraser), Modifier.width(48.dp), active, onClick) { tint ->
        InkSymbol(InkIcon.Eraser, Modifier.size(22.dp), tint)
    }

@Composable internal fun ReaderFormatRow(label: String, content: @Composable RowScope.() -> Unit) {
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 600
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        if (compact) Text(label, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (!compact) Text(label, Modifier.width(150.dp), style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.SpaceEvenly, content = content)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/** A share (0.0–1.0) as a percentage in the app language ("45%", "45 %"). */
internal fun readerPercent(fraction: Double): String = java.text.NumberFormat.getPercentInstance().format(fraction)

/** The shown name of a saved mark's kind ("Highlight", "Underline", …). */
@Composable internal fun readerKindLabel(kind: AnnotationKind): String = stringResource(when (kind) {
    AnnotationKind.HIGHLIGHT -> R.string.reader_kind_highlight
    AnnotationKind.UNDERLINE -> R.string.reader_kind_underline
    AnnotationKind.INK -> R.string.reader_kind_ink
    AnnotationKind.NOTE -> R.string.reader_kind_note
    AnnotationKind.BOOKMARK -> R.string.reader_kind_bookmark
})

private fun annotationIcon(kind: AnnotationKind): InkIcon = when (kind) {
    AnnotationKind.HIGHLIGHT -> InkIcon.ReaderHighlight
    AnnotationKind.UNDERLINE -> InkIcon.ReaderUnderline
    AnnotationKind.INK -> InkIcon.ReaderHandwriting
    AnnotationKind.NOTE -> InkIcon.Rename
    AnnotationKind.BOOKMARK -> InkIcon.ReaderBookmark
}

/**
 * One saved mark in the contents or annotations list: an expressive segment of the list, with the
 * kind as a round badge, the passage that was marked, its note and page, and a menu for the rest.
 * The whole row opens the mark's page; [onEdit] adds the note editor to the menu.
 */
@Composable internal fun ReaderAnnotationRow(
    mark: ReaderAnnotation, kindLabel: String, pageLabel: String?,
    onOpen: () -> Unit, onDelete: () -> Unit, onEdit: (() -> Unit)? = null,
) {
    var menu by remember { mutableStateOf(false) }
    val tint = when (mark.kind) {
        AnnotationKind.HIGHLIGHT, AnnotationKind.UNDERLINE -> Color(mark.color)
        else -> MaterialTheme.colorScheme.secondary
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp)
            .clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.padding(top = 2.dp).size(34.dp).clip(CircleShape).background(tint.copy(alpha = .25f)),
            contentAlignment = Alignment.Center,
        ) { InkSymbol(annotationIcon(mark.kind), Modifier.size(18.dp), MaterialTheme.colorScheme.onSurface) }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(kindLabel, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                if (pageLabel != null) Text(pageLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            val passage = mark.quote.ifBlank { mark.note }
            if (passage.isNotBlank()) Text(passage, Modifier.padding(top = 2.dp), maxLines = 3, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
            if (mark.note.isNotBlank() && mark.note != passage) Text(
                mark.note, Modifier.padding(top = 2.dp), maxLines = 3, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box {
            val moreLabel = stringResource(R.string.reader_more)
            IconButton(onClick = { menu = true }, modifier = Modifier.size(40.dp).semantics { contentDescription = moreLabel }) {
                LucideGlyph(Lucide.EllipsisVertical, Modifier.size(18.dp), MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FolioMenu(menu, { menu = false }) {
                if (onEdit != null) {
                    FolioMenuItem(stringResource(R.string.reader_edit_note), { menu = false; onEdit() }, leadingIcon = Lucide.PencilLine)
                    FolioMenuDivider()
                }
                FolioMenuItem(stringResource(R.string.reader_delete), { menu = false; onDelete() }, leadingIcon = Lucide.Trash2, destructive = true)
            }
        }
    }
}


/** The translated name of a bottom tab; the English [name] stays the state key and test tag. */
@Composable internal fun readerTabLabel(name: String): String = when (name) {
    "Contents" -> stringResource(R.string.reader_contents)
    "Progress" -> stringResource(R.string.reader_tab_progress)
    "Format" -> stringResource(R.string.reader_tab_format)
    "Contrast" -> stringResource(R.string.reader_tab_contrast)
    "Navigation" -> stringResource(R.string.reader_tab_navigation)
    "Split View" -> stringResource(R.string.reader_tab_split_view)
    else -> name
}

/** Keeps an [InkToolButton]'s English `action-…` test tag when its label is translated (the outer tag wins). */
internal fun Modifier.actionTag(english: String): Modifier = testTag("action-${stableControlSlug(english)}")
