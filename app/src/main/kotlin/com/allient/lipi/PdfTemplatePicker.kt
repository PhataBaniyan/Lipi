package com.allient.lipi

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.allient.lipi.home.TileTint
import com.allient.lipi.home.rememberTileHighlight
import com.allient.lipi.home.tileFrame
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Sage: Color get() = FolioColors.Sage
private val Ink: Color get() = FolioColors.Ink

/**
 * Holds the PDF session the picker opens on a worker. A session offered after the screen has gone (Close, rotation, the
 * process being recreated while it loaded) is closed at once, so its renderer and cache copy never leak; one offered
 * before is closed by [dispose].
 */
internal class PdfSessionHolder {
    private var session: NotebookFiles.PdfSession? = null
    private var disposed = false

    /** False when the screen is gone: [opened] has been closed. */
    @Synchronized fun offer(opened: NotebookFiles.PdfSession): Boolean {
        if (disposed) { opened.close(); return false }
        session = opened
        return true
    }

    /** Closing waits for a page being drawn, so [run] defaults to a worker thread. */
    fun dispose(run: (Runnable) -> Unit = { Thread(it).start() }) {
        val open = synchronized(this) { disposed = true; session.also { session = null } }
        if (open != null) run(Runnable { open.close() })
    }
}

/**
 * Choose pages of a PDF as templates: a grid of every page (thumbnails drawn lazily on a worker, only while on screen),
 * a selection circle on each, **Import n** for the chosen ones. One page makes one template; several make several, in page
 * order. A refused file (too large, corrupt, encrypted) is reported through [onError] and the picker closes.
 */
@Composable
internal fun PdfTemplatePicker(uri: android.net.Uri, files: NotebookFiles, templates: CustomTemplates, onImported: () -> Unit, onError: (Throwable) -> Unit, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var session by remember(uri) { mutableStateOf<NotebookFiles.PdfSession?>(null) }
    val holder = remember(uri) { PdfSessionHolder() }
    // Room left in the library: Select all and the taps stop there, so Import never fails on the limit.
    var room by remember { mutableIntStateOf(CustomTemplates.MAX) }
    var chosen by rememberSaveable(uri.toString()) { mutableStateOf(IntArray(0)) }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(uri) {
        try {
            // Handed to the holder inside the worker, so cancelling while it loads cannot leak the session.
            val opened = withContext(Dispatchers.IO) { room = templates.room(); files.openPdfSession(uri).takeIf { holder.offer(it) } }
            session = opened
            if (opened == null) onClose()
        }
        catch (error: CancellationException) { throw error }
        catch (error: Throwable) { onError(error); onClose() }
    }
    DisposableEffect(uri) { onDispose { holder.dispose() } }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(.94f).fillMaxHeight(.9f).clip(MaterialTheme.shapes.extraLarge).background(MaterialTheme.colorScheme.surface).testTag("template-pdf-picker")) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                FolioButton(stringResource(R.string.template_pdf_close), onClick = onClose, variant = FolioButtonVariant.Text, modifier = Modifier.heightIn(min = 48.dp).testTag("template-pdf-close"))
                Text(stringResource(R.string.template_pdf_title), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                // The primary action, as the Create button of the New note sheet: a filled pill, soft and muted until a page is chosen.
                val importLabel = if (chosen.isEmpty()) stringResource(R.string.template_pdf_import_none) else pluralStringResource(R.plurals.template_pdf_import_pages, chosen.size, chosen.size)
                val canImport = chosen.isNotEmpty() && session != null
                Box(Modifier.testTag("pdf-template-import")) {
                    FolioButton(
                        text = if (busy) "" else importLabel,
                        onClick = {
                            val open = session ?: return@FolioButton
                            if (busy) return@FolioButton
                            busy = true
                            scope.launch {
                                try { withContext(Dispatchers.IO) { templates.addPdfPages(open, chosen.sorted()) }; onImported(); onClose() }
                                catch (error: CancellationException) { throw error }
                                catch (error: Throwable) { busy = false; onError(error) }
                            }
                        },
                        enabled = canImport && !busy,
                        modifier = Modifier.height(48.dp).testTag("template-pdf-import").semantics { contentDescription = importLabel },
                    )
                    // The spinner sits over the button while the pages are written, so the action keeps its place.
                    if (busy) CircularProgressIndicator(Modifier.align(Alignment.Center).size(16.dp).testTag("pdf-template-importing"), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            val open = session
            if (open == null) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { FolioLoading() }
            else {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    FolioButton(stringResource(R.string.template_pdf_select_all), onClick = { chosen = IntArray(minOf(open.pageCount, room)) { it } }, variant = FolioButtonVariant.Text, modifier = Modifier.heightIn(min = 48.dp).testTag("template-pdf-all"))
                    FolioButton(stringResource(R.string.template_pdf_clear), onClick = { chosen = IntArray(0) }, enabled = chosen.isNotEmpty(), variant = FolioButtonVariant.Text, modifier = Modifier.heightIn(min = 48.dp).testTag("template-pdf-clear"))
                    Text(stringResource(R.string.template_pdf_selected, chosen.size), Modifier.weight(1f).padding(end = 8.dp).testTag("template-pdf-count"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, maxLines = 1, softWrap = false)
                }
                if (room < open.pageCount) Text(stringResource(R.string.template_pdf_room, room), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyVerticalGrid(GridCells.Adaptive(104.dp), Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    items((0 until open.pageCount).toList(), key = { it }) { index ->
                        val on = index in chosen
                        val thumbnail by produceState<Bitmap?>(null, open, index) { value = withContext(Dispatchers.IO) { runCatching { open.thumbnail(index, 220) }.getOrNull() } }
                        val label = stringResource(if (on) R.string.template_pdf_page_selected else R.string.template_pdf_page, index + 1)
                        val source = remember { MutableInteractionSource() }
                        val highlight = rememberTileHighlight(source)
                        // No ripple on the cell: the page stays white and unchanged; only a light tint over the page itself shows a touch.
                        Column(Modifier.clickable(interactionSource = source, indication = null, role = Role.Checkbox) { chosen = if (on) chosen.filter { it != index }.toIntArray() else if (chosen.size < room) chosen + index else chosen }
                            .semantics { contentDescription = label; selected = on }.testTag("template-pdf-page-$index")) {
                            Box(Modifier.fillMaxWidth().aspectRatio(.72f).background(Color.White).tileFrame(on, highlight, MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                                thumbnail?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit) }
                                Box(Modifier.align(Alignment.BottomCenter).padding(6.dp).size(24.dp).clip(CircleShape).background(if (on) MaterialTheme.colorScheme.primary else Color.White).border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape), contentAlignment = Alignment.Center) {
                                    if (on) Icon(Lucide.Check, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onPrimary)
                                }
                                TileTint(highlight, MaterialTheme.colorScheme.primary)
                            }
                            Text("${index + 1}", Modifier.fillMaxWidth().padding(top = 4.dp), style = MaterialTheme.typography.labelMedium, color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, fontWeight = if (on) FontWeight.Medium else FontWeight.Normal, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
