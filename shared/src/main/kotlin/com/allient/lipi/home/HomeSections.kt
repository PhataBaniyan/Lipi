package com.allient.lipi.home

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allient.lipi.FolioButtonGroup
import com.allient.lipi.FolioButtonGroupItem
import com.allient.lipi.FolioMotion
import com.allient.lipi.FolioPageSurface
import com.allient.lipi.FolioShapes
import com.allient.lipi.LIPI_MARK_DOT_R
import com.allient.lipi.LIPI_MARK_DOT_X
import com.allient.lipi.LIPI_MARK_DOT_Y
import com.allient.lipi.LIPI_MARK_STROKE
import com.allient.lipi.LIPI_MARK_VIEWPORT
import com.allient.lipi.shared.R
import androidx.compose.ui.res.stringResource

/**
 * A section's title in the expressive display face, a hairline drawing itself across the free space
 * (left to right, once) and the item count in tabular figures, so counts line up down the page.
 */
@Composable
internal fun SectionHeader(key: String, title: String, count: Int, foldable: Boolean, open: Boolean, onToggle: () -> Unit) {
    val style = LocalHomeStyle.current
    val hairline = remember { Animatable(0f) }
    val spec = FolioMotion.defaultSpatial<Float>()
    LaunchedEffect(title) { hairline.animateTo(1f, spec) }
    Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 2.dp).testTag("section-$key"), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLargeEmphasized, color = HomeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Canvas(Modifier.weight(1f).padding(horizontal = 12.dp).height(1.dp)) {
            drawLine(HomeHairline, Offset(0f, size.height / 2f), Offset(size.width * hairline.value, size.height / 2f), strokeWidth = 1.dp.toPx())
        }
        Text(count.toString(), style = MaterialTheme.typography.labelMediumEmphasized, color = HomeMuted)
        if (foldable) Row(Modifier.clip(RoundedCornerShape(style.item)).clickable(onClick = onToggle).padding(horizontal = 8.dp, vertical = 6.dp).testTag("fold-$key"),
            verticalAlignment = Alignment.CenterVertically) {
            Text(if (open) stringResource(R.string.home_fold) else stringResource(R.string.home_unfold, count), color = style.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            if (!open) HomeSymbol(Symbol.ChevronRight, Modifier.padding(start = 2.dp).size(14.dp), tint = style.accent)
        }
    }
}

@Composable
internal fun MenuCaret(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.size(40.dp).clip(CircleShape).clickable(onClick = onClick).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        HomeSymbol(Symbol.ChevronDown, Modifier.size(15.dp))
    }
}

@Composable
internal fun SelectionMark(selected: Boolean, modifier: Modifier = Modifier) {
    val style = LocalHomeStyle.current
    Box(modifier.size(24.dp).clip(CircleShape).background(if (selected) style.accent else com.allient.lipi.FolioColors.Surface).border(1.5.dp, if (selected) style.accent else HomeLine, CircleShape),
        contentAlignment = Alignment.Center) { if (selected) HomeSymbol(Symbol.Check, Modifier.size(14.dp), tint = Color.White) }
}

/** The silhouette a library tile wears, one per kind of object (DESIGN.md, Library P1). */
internal enum class TileSilhouette { Notebook, Canvas, Book, Board }

/** One library item as a grid card or a list row. [selected] is null outside selection mode. */
@Composable
internal fun LibraryTile(
    grid: Boolean, title: String, subtitle: String, menuLabel: String, onMenu: () -> Unit, modifier: Modifier,
    selected: Boolean?, highlighted: Boolean = false, subtitleColor: Color = HomeMuted, previewBackground: Color = com.allient.lipi.FolioColors.Surface,
    silhouette: TileSilhouette = TileSilhouette.Notebook,
    preview: @Composable BoxScope.() -> Unit,
) {
    val style = LocalHomeStyle.current
    val marked = highlighted || selected == true
    if (grid) Column(modifier.fillMaxWidth()) {
        // Created objects wear the folded page corner; a book is content and keeps a soft rectangle,
        // its spine the silhouette that says "book".
        val shape = if (silhouette == TileSilhouette.Book) MaterialTheme.shapes.medium else FolioShapes.PageCorner
        Box(Modifier.fillMaxWidth().aspectRatio(.75f).clip(shape).border(if (marked) 2.dp else 1.dp, if (marked) style.accent else HomeLine, shape)
            .background(if (highlighted) style.soft else previewBackground), contentAlignment = Alignment.Center) {
            if (silhouette == TileSilhouette.Canvas || silhouette == TileSilhouette.Board) DotGrid(Modifier.matchParentSize())
            preview()
            if (silhouette == TileSilhouette.Book) BookSpine(Modifier.align(Alignment.CenterStart).fillMaxHeight().width(7.dp))
            if (selected != null) SelectionMark(selected, Modifier.align(Alignment.TopEnd).padding(7.dp))
        }
        Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium, color = HomeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (selected == null) MenuCaret(menuLabel, onMenu, Modifier.offset(x = 10.dp))
        }
        Text(subtitle, fontSize = 10.sp, lineHeight = 13.sp, color = subtitleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    } else {
        val shape = MaterialTheme.shapes.medium
        Row(Modifier.fillMaxWidth().clip(shape).background(if (marked) style.soft else com.allient.lipi.FolioColors.SurfaceRaised).then(modifier).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (selected != null) SelectionMark(selected, Modifier.padding(end = 10.dp))
            val previewShape = if (silhouette == TileSilhouette.Book) RoundedCornerShape(style.item / 2) else FolioShapes.pageCorner(FolioShapes.PageCornerSize.Small)
            Box(Modifier.width(44.dp).aspectRatio(.75f).clip(previewShape).border(1.dp, HomeLine, previewShape).background(previewBackground),
                contentAlignment = Alignment.Center) {
                if (silhouette == TileSilhouette.Canvas || silhouette == TileSilhouette.Board) DotGrid(Modifier.matchParentSize())
                preview()
                if (silhouette == TileSilhouette.Book) BookSpine(Modifier.align(Alignment.CenterStart).fillMaxHeight().width(4.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, color = HomeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, Modifier.padding(top = 2.dp), fontSize = 11.sp, lineHeight = 14.sp, color = subtitleColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (selected == null) MenuCaret(menuLabel, onMenu)
        }
    }
}

/** A field of dots behind a canvas tile: the infinite canvas's own paper. */
@Composable
private fun DotGrid(modifier: Modifier) {
    val dot = LocalHomeStyle.current.accent.copy(alpha = .22f)
    Canvas(modifier) {
        val gap = 14.dp.toPx()
        val radius = 1.1.dp.toPx()
        var y = gap / 2f
        while (y < size.height) {
            var x = gap / 2f
            while (x < size.width) {
                drawCircle(dot, radius, Offset(x, y))
                x += gap
            }
            y += gap
        }
    }
}

/** The bound edge of a book, drawn over the cover's start so a book reads as a book. */
@Composable
private fun BookSpine(modifier: Modifier) {
    Box(modifier.background(Brush.horizontalGradient(listOf(HomeInk.copy(alpha = .82f), HomeInk.copy(alpha = .10f))))) {
        Box(Modifier.fillMaxHeight().width(1.dp).align(Alignment.CenterEnd).background(Color.White.copy(alpha = .30f)))
    }
}

/** Up to four library thumbnails, with empty cells preserving portrait proportions. */
@Composable
internal fun <T> FolderMosaic(items: List<T>, preview: @Composable (T, Modifier) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.padding(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(2) { row ->
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(2) { column ->
                    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(HomeSidebarBackground)) {
                        items.getOrNull(row * 2 + column)?.let { preview(it, Modifier.fillMaxSize()) }
                    }
                }
            }
        }
    }
}

/** Small label drawn over a card thumbnail; [pill] makes it a round arch (the canvas infinity mark). */
@Composable
internal fun TileBadge(text: String, modifier: Modifier, filled: Boolean = false, tag: String? = null, pill: Boolean = false, description: String? = null) {
    val style = LocalHomeStyle.current
    val shape = if (pill) CircleShape else RoundedCornerShape(10.dp)
    Box(modifier.padding(6.dp).clip(shape).background(if (filled) style.accent else com.allient.lipi.FolioColors.Surface).border(1.dp, if (filled) style.accent else HomeHairline, shape)
        .padding(horizontal = 7.dp, vertical = 2.dp)
        .then(if (tag != null) Modifier.testTag(tag) else Modifier)
        .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)) {
        Text(text, fontSize = 9.sp, lineHeight = 12.sp, fontWeight = FontWeight.Medium, color = if (filled) Color.White else HomeInk)
    }
}

/**
 * The empty library's hero: a blank sheet in the folded page corner shape that settles onto the desk
 * (a tiny rotation to zero) while a dotted pen path draws the Lipi mark once. [actions] are the quick
 * starts under the text (New notebook / New canvas).
 */
@Composable
internal fun PaperHeroEmpty(title: String, hint: String, modifier: Modifier = Modifier, actions: List<FolioButtonGroupItem> = emptyList()) {
    val settle = remember { Animatable(0f) }
    val spec = FolioMotion.defaultSpatial<Float>()
    LaunchedEffect(Unit) { settle.animateTo(1f, spec) }
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FolioPageSurface(
            Modifier.widthIn(max = 360.dp).fillMaxWidth()
                .graphicsLayer { rotationZ = (1f - settle.value) * -2.5f; alpha = settle.value.coerceIn(0f, 1f) },
            shape = FolioShapes.PageCornerLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, HomeHairline),
            shadowElevation = 3.dp,
        ) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                DottedLipiMark(Modifier.size(132.dp))
                Text(title, Modifier.padding(top = 10.dp), style = MaterialTheme.typography.titleLargeEmphasized, color = HomeInk, textAlign = TextAlign.Center)
                Text(hint, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium, color = HomeMuted, textAlign = TextAlign.Center)
                if (actions.isNotEmpty()) FolioButtonGroup(actions, Modifier.padding(top = 20.dp))
            }
        }
    }
}

/** The Lipi mark as a dotted pen trail that draws itself once, the pen nib at its head and the i's dot landing last. */
@Composable
private fun DottedLipiMark(modifier: Modifier) {
    val style = LocalHomeStyle.current
    val stroke = remember { PathParser().parsePathString(LIPI_MARK_STROKE).toPath() }
    val measure = remember { PathMeasure().apply { setPath(stroke, false) } }
    val length = remember { measure.length }
    val piece = remember { Path() }
    val progress = remember { Animatable(0f) }
    val spec = FolioMotion.slowSpatial<Float>()
    LaunchedEffect(Unit) { progress.animateTo(1f, spec) }
    Canvas(modifier) {
        val scale = size.minDimension / LIPI_MARK_VIEWPORT
        val offsetX = (size.width - LIPI_MARK_VIEWPORT * scale) / 2f
        withTransform({
            translate(offsetX, 0f)
            scale(scale, scale, Offset.Zero)
        }) {
            val drawn = progress.value
            piece.reset()
            measure.getSegment(0f, length * drawn, piece, true)
            drawPath(piece, style.accent, style = Stroke(
                width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 16f)),
            ))
            if (drawn > .82f) {
                val land = ((drawn - .82f) / .18f).coerceIn(0f, 1f)
                drawCircle(style.accent, LIPI_MARK_DOT_R * land, Offset(LIPI_MARK_DOT_X, LIPI_MARK_DOT_Y))
            }
            if (drawn in .01f..0.99f) {
                val head = measure.getPosition(length * drawn)
                drawCircle(style.accent.copy(alpha = .20f), 30f, head)
                drawCircle(HomeInk, 9f, head)
            }
        }
    }
}
