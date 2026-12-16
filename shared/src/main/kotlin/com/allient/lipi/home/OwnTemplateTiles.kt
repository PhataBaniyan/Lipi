package com.allient.lipi.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.allient.lipi.FolioBottomSheet
import com.allient.lipi.FolioButton
import com.allient.lipi.FolioButtonVariant
import com.allient.lipi.FolioDialog
import com.allient.lipi.FolioListRow
import com.allient.lipi.FolioShapes
import com.allient.lipi.shared.R
import com.composables.icons.lucide.*

/** The first tile of the Custom shelf: a dashed page in the folded page corner shape with a plus, which opens a sheet with the three places a template can come from. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AddOwnTemplateTile(shape: Float, onAdd: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val add = stringResource(R.string.custom_template_add)
    val outline = MaterialTheme.colorScheme.outline
    val primary = MaterialTheme.colorScheme.primary
    val pageShape = FolioShapes.PageCorner
    Column {
        Box(Modifier.fillMaxWidth().aspectRatio(1f / shape).clip(pageShape).clickable { open = true }.testTag("custom-template-add").semantics { contentDescription = add }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                drawOutline(pageShape.createOutline(size, layoutDirection, this), outline,
                    style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))))
            }
            Box(Modifier.size(44.dp).clip(FolioShapes.PageCornerSmall).background(primary), contentAlignment = Alignment.Center) {
                Icon(Lucide.Plus, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
        Text(add, Modifier.fillMaxWidth().padding(top = 6.dp), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface)
    }
    if (open) FolioBottomSheet(onDismissRequest = { open = false }, modifier = Modifier.testTag("custom-template-sheet")) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
            Text(add, Modifier.padding(horizontal = 12.dp, vertical = 10.dp), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            listOf(Triple("camera", R.string.custom_template_camera, Lucide.Camera), Triple("gallery", R.string.custom_template_gallery, Lucide.Image), Triple("pdf", R.string.custom_template_pdf, Lucide.FileText)).forEach { (source, label, icon) ->
                FolioListRow(title = stringResource(label), leadingIcon = icon, onClick = { open = false; onAdd(source) }, modifier = Modifier.testTag("custom-template-$source"))
            }
            FolioButton(stringResource(R.string.custom_template_cancel), onClick = { open = false }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("custom-template-cancel"), variant = FolioButtonVariant.Text)
        }
    }
}

/**
 * The tiles of the user's own templates, shared by the New note sheet and the editor's Templates dialog: [items] in the
 * order shown (newest first), each in the shape [shapeOf] gives it and top-aligned in the grid's columns, with a trash
 * button. [all] is the whole library, which numbers the names ("Your template 3"). [draw] draws a template's picture.
 */
fun LazyGridScope.ownTemplateTiles(
    items: List<OwnTemplateItem>, all: List<OwnTemplateItem>, shapeOf: (OwnTemplateItem) -> Float, selected: (OwnTemplateItem) -> Boolean,
    onPick: (OwnTemplateItem) -> Unit, onDelete: (String) -> Unit, draw: @Composable BoxScope.(OwnTemplateItem) -> Unit,
) {
    items(items, key = { "custom-${it.id}" }) { item ->
        val value = "custom:${item.id}"
        val on = selected(item)
        val label = stringResource(R.string.custom_template_name, all.size - all.indexOf(item))
        val description = if (on) stringResource(R.string.home_selected_suffix, label) else label
        SheetTile(label, on, shapeOf(item), "select-template-$value", description, { onPick(item) }) {
            draw(item)
            val delete = stringResource(R.string.custom_template_delete_named, label)
            IconButton({ onDelete(item.id) }, Modifier.align(Alignment.TopEnd).size(48.dp).testTag("delete-custom-${item.id}").semantics { contentDescription = delete }) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { HomeSymbol(Symbol.Trash, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurface) }
            }
        }
    }
}

/** "Delete this template?": notes already made from it keep their copy. */
@Composable
fun DeleteOwnTemplateDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    FolioDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.custom_template_delete_title),
        text = stringResource(R.string.custom_template_delete_detail),
        confirmButton = { FolioButton(stringResource(R.string.custom_template_delete), onClick = onConfirm, modifier = Modifier.testTag("confirm-delete-custom-template")) },
        dismissButton = { FolioButton(stringResource(R.string.custom_template_cancel), onClick = onDismiss, variant = FolioButtonVariant.Text) },
    )
}
