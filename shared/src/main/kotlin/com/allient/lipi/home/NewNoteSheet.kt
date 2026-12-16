package com.allient.lipi.home

import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import com.composables.icons.lucide.*
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allient.lipi.FolioBrand
import com.allient.lipi.FolioButton
import com.allient.lipi.FolioHorizontalFloatingToolbar
import com.allient.lipi.FolioMotion
import com.allient.lipi.FolioShapes
import com.allient.lipi.FolioSplitAction
import com.allient.lipi.FolioSplitButton
import com.allient.lipi.FolioToggleGroup
import com.allient.lipi.InfinitePaper
import com.allient.lipi.NewNotePage
import com.allient.lipi.NotebookTemplateCatalog
import com.allient.lipi.PagePaper
import com.allient.lipi.Professions
import com.allient.lipi.infinitePaperColorName
import com.allient.lipi.penPressureFilter
import com.allient.lipi.templateCategoryName
import com.allient.lipi.templateName
import com.allient.lipi.shared.R
import androidx.compose.ui.res.stringResource

/** Draws a template on a page of [paperColor] ("" white, "beige", "dark") and [pageAspect] (0 = the portrait page). */
typealias PagePreview = @Composable (template: String, paperColor: String, pageAspect: Float, modifier: Modifier) -> Unit

/**
 * The user's own templates, when the host can keep them (a picture each, shown through the page preview as
 * `custom:<id>`). [items] are newest first; [onAdd] gets "camera", "gallery" or "pdf" and the size and orientation the
 * sheet has chosen; the host reports the result by changing [items].
 */
class OwnTemplates(val items: List<OwnTemplateItem>, val onAdd: (source: String, sizeId: String, landscape: Boolean) -> Unit, val onDelete: (String) -> Unit) {
    companion object {
        /** What the Custom shelf lists: only the templates of the chosen orientation, in the order given (newest first). */
        fun matching(items: List<OwnTemplateItem>, landscape: Boolean): List<OwnTemplateItem> = items.filter { it.landscape == landscape }
    }
}

/** One saved template: its id and whether its picture is a horizontal (wide) page. */
class OwnTemplateItem(val id: String, val landscape: Boolean)

class Choice(val id: String, val label: String, val leading: (@Composable () -> Unit)? = null, val description: String? = null, val actions: List<ChoiceAction> = emptyList(), val actionsLabel: String = "")

/** One entry of a menu row's ⋯ menu; [id] makes its test tag `paper-colour-<id>`-style (see [FlatSelect]). */
class ChoiceAction(val id: String, val label: String, val onClick: () -> Unit)

/**
 * The New note sheet for pages: a live preview and the name on top, paper colour, size and orientation in one row,
 * then the template shelves. Infinite canvases have their own, simpler screen ([CreateCanvasScreen]).
 */
@Composable
internal fun NewNoteSheet(
    name: String, onName: (String) -> Unit, template: String, onTemplate: (String) -> Unit,
    paperColor: String, onPaperColor: (String) -> Unit, sizeId: String, onSize: (String) -> Unit,
    landscape: Boolean, onLandscape: (Boolean) -> Unit, tab: String, onTab: (String) -> Unit,
    preview: PagePreview?, own: OwnTemplates?, onClose: () -> Unit, onCreate: () -> Unit,
    /** The saved custom paper colours with their names, and how to change them; [colourPicker] is the host's picker, without it the menu has no "Custom…". */
    colourBook: PaperColourBook = PaperColourBook(), colourPicker: ColourPicker? = null,
    /** What the person uses Folio for ([Professions]): its shelf comes first and its templates lead Recommended. */
    profession: String = "",
) {
    val shape = NewNotePage.shape(sizeId, landscape)
    val aspect = NewNotePage.pageAspect(sizeId, landscape)
    val stored = PagePaper.stored(paperColor)
    val draw: PagePreview = preview ?: { id, _, _, modifier -> PaperPreview(id, modifier) }
    val tabs = Professions.shelves(if (own != null) NewNotePage.tabs else NewNotePage.tabs.filter { it != "Custom" }, profession)
    val activeTab = tab.takeIf { it in tabs } ?: "Recommended"
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    // A template just added is picked at once; a deleted one is not kept as the choice.
    var known by remember { mutableStateOf(own?.items.orEmpty().map { it.id }.toSet()) }
    LaunchedEffect(own?.items?.map { it.id }) {
        val items = own?.items.orEmpty()
        // A new one is chosen at once; a note takes the shape of its template when that differs from the sheet's.
        items.firstOrNull { it.id !in known }?.let { onTemplate(NewNotePage.CUSTOM_PREFIX + it.id); if (it.landscape != landscape) onLandscape(it.landscape) }
        if (template.startsWith(NewNotePage.CUSTOM_PREFIX) && items.none { it.id == template.removePrefix(NewNotePage.CUSTOM_PREFIX) }) onTemplate("blank")
        known = items.map { it.id }.toSet()
    }
    // The shelf lists only the chosen orientation, so a chosen template of the other one is dropped when the orientation changes.
    LaunchedEffect(landscape) {
        val chosen = own?.items?.firstOrNull { template == NewNotePage.CUSTOM_PREFIX + it.id }
        if (chosen != null && chosen.landscape != landscape) onTemplate("blank")
    }
    val orientation = stringResource(if (landscape) R.string.new_note_horizontal else R.string.new_note_vertical)
    deleting?.let { id -> DeleteOwnTemplateDialog(onConfirm = { own?.onDelete(id); deleting = null }, onDismiss = { deleting = null }) }
    val caption = NewNotePage.size(sizeId).let { stringResource(R.string.new_note_shape_detail, it.id, if (landscape) it.heightMm else it.widthMm, if (landscape) it.widthMm else it.heightMm, orientation) }
    val shown = when (activeTab) {
        "Custom" -> emptyList()
        "Recommended" -> Professions.recommended(NotebookTemplateCatalog.inCategory("Recommended").map { it.id }, profession) { id -> NotebookTemplateCatalog.all.any { it.id == id } }
            .mapNotNull { id -> NotebookTemplateCatalog.all.firstOrNull { it.id == id } }
        else -> NotebookTemplateCatalog.inCategory(activeTab)
    }
    SheetScaffold(
        title = stringResource(R.string.new_note_title), name = name, onName = onName, onClose = onClose, onCreate = onCreate,
        previewShape = shape, previewTag = "new-note-preview", previewDescription = stringResource(R.string.new_note_preview),
        previewKey = listOf(template, stored, sizeId, landscape),
        caption = caption,
        preview = { draw(template, stored, aspect, Modifier.fillMaxSize()) },
        bar = { flow ->
            FlatBar(flow) {
                val colour = paperMenuId(paperColor)
                val vertical = stringResource(R.string.new_note_vertical); val horizontal = stringResource(R.string.new_note_horizontal)

                PaperColourField("new-note-colour", stringResource(R.string.new_note_colour), colour, colourBook, colourPicker, false, onPaperColor, swatches = true)
                FlatSelect("new-note-size", stringResource(R.string.new_note_size), NewNotePage.sizes.map { Choice(it.id, it.id) }, sizeId, onSize, null)
                // Two shapes, two choices: a connected toggle group (scrolling, since the bar itself scrolls).
                FolioToggleGroup(
                    options = listOf("vertical", "horizontal"),
                    selected = if (landscape) "horizontal" else "vertical",
                    onSelected = { onLandscape(it == "horizontal") },
                    label = { if (it == "horizontal") horizontal else vertical },
                    modifier = Modifier.testTag("new-note-orientation"),
                    tag = { "new-note-orientation-$it" },
                    fitContent = true,
                )
            }
        },
        tabs = { SheetTabs(tabs.map { it to templateCategoryName(it) }, activeTab, onTab, "new-note-tab") },
    ) {
                if (activeTab == "Custom" && own != null) {
                    item(key = "custom-add") { AddOwnTemplateTile(shape) { source -> own.onAdd(source, sizeId, landscape) } }
                    ownTemplateTiles(OwnTemplates.matching(own.items, landscape), own.items, { NewNotePage.shape(sizeId, it.landscape) }, { template == NewNotePage.CUSTOM_PREFIX + it.id },
                        { onTemplate(NewNotePage.CUSTOM_PREFIX + it.id) }, { deleting = it }) { item -> draw(NewNotePage.CUSTOM_PREFIX + item.id, stored, NewNotePage.pageAspect(sizeId, item.landscape), Modifier.fillMaxSize()) }
                }
                items(shown, key = { it.id }) { paper ->
                    val on = template == paper.id
                    val label = templateName(paper)
                    val description = if (on) stringResource(R.string.home_selected_suffix, label) else label
                    SheetTile(label, on, shape, "select-template-${paper.id}", description, { onTemplate(paper.id) }) { draw(paper.id, stored, aspect, Modifier.fillMaxSize()) }
                }
    }
}

/**
 * The frame both the New note and the New canvas sheets are built in, so they cannot drift apart: header (close, title,
 * Create), a preview tile in the shape of the page with the name and a one-line caption, the flat [bar], the [tabs] and
 * a centred grid. The bands stay put and only the grid scrolls; on a short tablet the preview, name and bar move to a
 * column beside the tabs and grid, and on a short phone everything scrolls together. [bar] gets whether it should wrap.
 */
@Composable
internal fun SheetScaffold(
    title: String, name: String, onName: (String) -> Unit, onClose: () -> Unit, onCreate: () -> Unit,
    previewShape: Float, previewTag: String, previewDescription: String, caption: String, preview: @Composable () -> Unit,
    bar: @Composable (flow: Boolean) -> Unit, tabs: @Composable () -> Unit,
    /** Any change to it replays the short ink stroke over the preview (the chosen template, colour, size or orientation). */
    previewKey: Any = Unit,
    grid: androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        val wide = maxWidth >= 600.dp
        val pinned = maxHeight >= 560.dp
        val sideBySide = wide && !pinned
        val previewTile: @Composable (Modifier) -> Unit = { tileModifier ->
            PreviewHero(previewShape, previewTag, previewDescription, previewKey, tileModifier) { preview() }
        }
        val nameBlock: @Composable ColumnScope.() -> Unit = {
            OutlinedTextField(name, onName, Modifier.fillMaxWidth().testTag("new-notebook-name"), singleLine = true,
                placeholder = { Text(stringResource(R.string.home_notebook_name)) }, shape = MaterialTheme.shapes.large,
                textStyle = MaterialTheme.typography.titleMedium,
                trailingIcon = { if (name.isNotEmpty()) HomeIconButton(Symbol.Close, stringResource(R.string.home_clear_name), false, { onName("") }, tag = "clear-name") })
            Text(caption, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val topBand: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(if (wide) 180.dp else 140.dp, if (wide) 260.dp else 210.dp), contentAlignment = Alignment.Center) { previewTile(Modifier) }
                Column(Modifier.weight(1f)) { nameBlock() }
            }
        }
        val gridContent: androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit = {
            if (!pinned && !sideBySide) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "top") { topBand() }
                item(span = { GridItemSpan(maxLineSpan) }, key = "bar") { bar(false) }
                item(span = { GridItemSpan(maxLineSpan) }, key = "tabs") { tabs() }
            }
            grid()
        }
        Column(Modifier.widthIn(max = if (sideBySide) 1000.dp else 640.dp).fillMaxSize()) {
            SheetHeader(title, name.isNotBlank(), onClose, onCreate)
            if (sideBySide) {
                Row(Modifier.fillMaxSize()) {
                    Column(Modifier.width(350.dp).padding(start = 16.dp, end = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) { previewTile(Modifier) }
                        nameBlock()
                        bar(true)
                    }
                    Column(Modifier.weight(1f)) {
                        tabs()
                        Spacer(Modifier.height(10.dp))
                        TemplateGrid(wide, gridContent)
                    }
                }
            } else {
                if (pinned) {
                    Column {
                        Box(Modifier.padding(horizontal = 16.dp)) { topBand() }
                        Spacer(Modifier.height(10.dp)); bar(false)
                        tabs()
                    }
                    Spacer(Modifier.height(14.dp))
                }
                TemplateGrid(wide, gridContent)
            }
        }
    }
}

/**
 * The live preview as the sheet's hero: the page in the folded page corner shape, and a short pen stroke drawn over its
 * lower edge every time [redrawKey] changes, so each choice visibly redraws the page ("ink draws, paper lands").
 */
@Composable
private fun PreviewHero(shape: Float, tag: String, description: String, redrawKey: Any, modifier: Modifier = Modifier, preview: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    val spec = FolioMotion.defaultSpatial<Float>()
    LaunchedEffect(redrawKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, spec)
    }
    Box(
        modifier.aspectRatio(1f / shape).clip(FolioShapes.PageCornerLarge)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, FolioShapes.PageCornerLarge)
            .testTag(tag).semantics { contentDescription = description },
    ) {
        preview()
        InkStroke(progress.value, Modifier.matchParentSize())
    }
}

/** A short pen stroke across the bottom of the preview, drawn from its start to [progress] of its length, the nib at its head. */
@Composable
private fun InkStroke(progress: Float, modifier: Modifier) {
    val ink = MaterialTheme.colorScheme.primary
    val measure = remember { PathMeasure() }
    val piece = remember { Path() }
    Canvas(modifier) {
        val path = Path().apply {
            moveTo(size.width * .16f, size.height * .88f)
            cubicTo(size.width * .34f, size.height * .70f, size.width * .54f, size.height * .98f, size.width * .84f, size.height * .74f)
        }
        measure.setPath(path, false)
        piece.reset()
        measure.getSegment(0f, measure.length * progress, piece, true)
        drawPath(piece, ink, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (progress > .02f && progress < .98f) drawCircle(ink, 4.dp.toPx(), measure.getPosition(measure.length * progress))
    }
}

/** A slim flat bar of pill-shaped triggers on a soft tonal band; it wraps when [flow] (a narrow column). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlatBar(flow: Boolean, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        if (flow) FlowRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
        else Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

/**
 * The template shelves under the bar as a connected toggle group: the chosen shelf is a filled pill, the rest stay tonal.
 * The strip scrolls sideways (there can be sixteen shelves). Tags are "[tagPrefix]-id" on each segment; the chosen one's
 * short accent line under the strip keeps "[tagPrefix]-underline".
 */
@Composable
fun SheetTabs(tabs: List<Pair<String, String>>, active: String, onTab: (String) -> Unit, tagPrefix: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        FolioToggleGroup(
            options = tabs.map { it.first },
            selected = active,
            onSelected = onTab,
            label = { id -> tabs.firstOrNull { it.first == id }?.second ?: id },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("$tagPrefix-group"),
            tag = { "$tagPrefix-$it" },
            scrollable = true,
        )
        // A short accent line under the strip: rounded ends, the tab indicator's echo.
        Box(
            Modifier.padding(start = 16.dp, top = 4.dp).width(18.dp).height(2.dp).clip(RoundedCornerShape(1.dp))
                .background(MaterialTheme.colorScheme.primary).testTag("$tagPrefix-underline"),
        )
    }
}

/** How a grid tile is being touched: a light tint when pressed or hovered, an outline when it has keyboard focus. */
class TileHighlight(val tinted: Boolean, val focused: Boolean)

/** Reads the pressed, hovered and focused state of a tile from [source]. The tile itself uses no ripple (`indication = null`). */
@Composable
fun rememberTileHighlight(source: MutableInteractionSource): TileHighlight {
    val pressed by source.collectIsPressedAsState(); val hovered by source.collectIsHoveredAsState(); val focused by source.collectIsFocusedAsState()
    return TileHighlight(pressed || hovered, focused)
}

/**
 * The look of a tile's picture in every state, one rule for the template, canvas, own-template and PDF page grids: the
 * picture is never dimmed; selected has a bold outline in the accent, keyboard focus a lighter one, otherwise a hairline.
 * Pressed or hovered adds a very light tint clipped to the picture only, never behind the name under it. [shape] is the
 * tile's silhouette (the folded page corner for a selected template).
 */
@Composable
fun Modifier.tileFrame(selected: Boolean, highlight: TileHighlight, accent: Color = MaterialTheme.colorScheme.primary, shape: Shape = MaterialTheme.shapes.medium): Modifier {
    val edge = when { selected -> accent; highlight.focused -> accent.copy(alpha = .6f); else -> MaterialTheme.colorScheme.outlineVariant }
    val width by animateDpAsState(if (selected) 3.dp else if (highlight.focused) 2.dp else 1.dp)
    return clip(shape).border(width, edge, shape)
}

/** The tint over a tile's picture while it is pressed or hovered; put it last inside the picture's box. */
@Composable
fun BoxScope.TileTint(highlight: TileHighlight, accent: Color = MaterialTheme.colorScheme.primary) {
    if (highlight.tinted) Box(Modifier.matchParentSize().background(accent.copy(alpha = .08f)))
}

/**
 * A tile of the grid: a page-shaped picture with the accent outline and a check badge when [selected], and its name in a
 * soft accent pill under it, two lines at most. A selected tile changes silhouette to the folded page corner, so the
 * choice reads as a shape, not only a tint. [content] draws the picture.
 */
@Composable
fun SheetTile(label: String, selected: Boolean, shape: Float, tag: String, description: String, onClick: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val source = remember { MutableInteractionSource() }
    val highlight = rememberTileHighlight(source)
    val pictureShape = if (selected) FolioShapes.PageCorner else MaterialTheme.shapes.medium
    Column(Modifier.clickable(interactionSource = source, indication = null, onClick = onClick).testTag(tag).semantics { contentDescription = description }) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f / shape).tileFrame(selected, highlight, shape = pictureShape)) {
            content()
            TileTint(highlight)
            if (selected) {
                Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(22.dp).clip(CircleShape).background(primary), contentAlignment = Alignment.Center) {
                    Icon(Lucide.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
        Box(
            Modifier.fillMaxWidth().padding(top = 4.dp).clip(MaterialTheme.shapes.small)
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                .padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
            Text(label, Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelSmall, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
        }
    }
}


/**
 * The header of a New note or New canvas sheet: the drag handle, close, the title, and Create pinned at the right as a
 * split button in a floating toolbar (the action and its menu travel together). The host opens the created note, so the
 * menu's "Create and open" runs the same creation.
 */
@Composable
internal fun SheetHeader(title: String, canCreate: Boolean, onClose: () -> Unit, onCreate: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        // The expressive sheet's grabber: a short rounded bar, purely decorative on this full-screen sheet.
        Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.width(36.dp).height(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .35f)))
        }
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            HomeIconButton(Symbol.Close, stringResource(R.string.new_note_close), false, onClose, tag = "back")
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
            FolioHorizontalFloatingToolbar {
                FolioSplitButton(
                    text = stringResource(R.string.home_create),
                    onClick = onCreate,
                    actions = listOf(FolioSplitAction(stringResource(R.string.new_note_create_and_open), onCreate, tag = "confirm-create-and-open")),
                    enabled = canCreate,
                    leadingModifier = Modifier.testTag("confirm-create-notebook"),
                )
            }
        }
    }
}

/**
 * The grid of tiles under the bar: the columns (110 dp tiles and gaps) are centred as a group with equal side margins on a
 * tablet, three flexible columns on a phone; a last row keeps the same columns.
 */
@Composable
fun TemplateGrid(wide: Boolean, content: androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val gap = if (wide) 22.dp else 14.dp
        val columns = if (wide) ((this.maxWidth - 32.dp + gap) / (110.dp + gap)).toInt().coerceAtLeast(1) else 3
        val side = if (wide) (this.maxWidth - (110.dp * columns + gap * (columns - 1))) / 2 else 20.dp
        LazyVerticalGrid(
            GridCells.Fixed(columns), Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = side, end = side, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(gap), verticalArrangement = Arrangement.spacedBy(if (wide) 22.dp else 16.dp),
            content = content,
        )
    }
}

/**
 * A pill-shaped dropdown trigger for the flat bar: optional swatch or icon, the current choice and a chevron that turns
 * over while the menu is open. One tap opens the menu (a check on the current choice); the 48 dp touch target is the
 * pill itself.
 */
@Composable
fun FlatSelect(tag: String, description: String, choices: List<Choice>, selected: String, onPick: (String) -> Unit, currentIcon: (@Composable () -> Unit)?, triggerLabel: ((Choice) -> String)? = null) {
    var open by rememberSaveable(tag) { mutableStateOf(false) }
    val primary = MaterialTheme.colorScheme.primary
    val current = choices.firstOrNull { it.id == selected } ?: choices.first()
    val turn by animateFloatAsState(if (open) 180f else 0f)
    Box {
        Row(
            Modifier.heightIn(min = 48.dp).clip(MaterialTheme.shapes.extraLarge).background(MaterialTheme.colorScheme.surfaceContainerHighest)
                .clickable(role = Role.DropdownList) { open = true }.padding(start = 14.dp, end = 10.dp).testTag(tag)
                .semantics { contentDescription = (triggerLabel?.invoke(current) ?: current.label).let { label -> if (description.isEmpty()) label else "$description: $label" } },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            currentIcon?.invoke()
            Text(triggerLabel?.invoke(current) ?: current.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Icon(Lucide.ChevronDown, contentDescription = null, modifier = Modifier.size(18.dp).rotate(turn), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(open, { open = false }, modifier = Modifier.penPressureFilter(), shape = MaterialTheme.shapes.large, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
            choices.forEach { choice ->
                val on = choice.id == current.id
                DropdownMenuItem(text = { Text(choice.label, style = MaterialTheme.typography.bodyLarge, fontWeight = if (on) FontWeight.Medium else FontWeight.Normal, color = if (on) primary else MaterialTheme.colorScheme.onSurface) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("$tag-${choice.id}").semantics { choice.description?.let { contentDescription = it } },
                    leadingIcon = choice.leading,
                    trailingIcon = if (!on && choice.actions.isEmpty()) null else ({
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (on) Icon(Lucide.Check, null, Modifier.size(18.dp), tint = primary)
                            if (choice.actions.isNotEmpty()) RowActions(tag, choice) { open = false }
                        }
                    }),
                    onClick = { onPick(choice.id); open = false })
            }
        }
    }
}

/** The ⋯ button at the end of a menu row (48 dp) and its small menu; [onChosen] closes the parent menu once an entry ran. */
@Composable
private fun RowActions(tag: String, choice: Choice, onChosen: () -> Unit) {
    var open by rememberSaveable("$tag-${choice.id}-actions") { mutableStateOf(false) }
    Box {
        IconButton({ open = true }, Modifier.size(48.dp).testTag("$tag-${choice.id}-more").semantics { contentDescription = choice.actionsLabel }) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                Icon(Lucide.Ellipsis, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        DropdownMenu(open, { open = false }, modifier = Modifier.penPressureFilter(), shape = MaterialTheme.shapes.large, containerColor = MaterialTheme.colorScheme.surfaceContainerHigh) {
            choice.actions.forEach { action ->
                DropdownMenuItem(text = { Text(action.label, style = MaterialTheme.typography.bodyLarge) }, modifier = Modifier.heightIn(min = 48.dp).testTag(action.id),
                    onClick = { open = false; onChosen(); action.onClick() })
            }
        }
    }
}
