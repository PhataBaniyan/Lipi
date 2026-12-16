package com.allient.lipi.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.allient.lipi.FolioButton
import com.allient.lipi.FolioButtonVariant
import com.allient.lipi.FolioDialog
import com.allient.lipi.FolioShapes
import com.allient.lipi.NewNoteMemory
import com.allient.lipi.PagePaper
import com.allient.lipi.paperColourName
import com.allient.lipi.shared.R
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette

/** Opens the host's colour picker for [initial] (an ARGB colour); [onApply] gets the chosen one and the name typed for it (empty when none). */
typealias ColourPicker = @Composable (initial: Int, onDismiss: () -> Unit, onApply: (argb: Int, name: String) -> Unit) -> Unit

/** The saved custom colours and how to change them; [change] applies a transform to the one shared memory, so no change made elsewhere meanwhile is lost. */
class PaperColourBook(val memory: NewNoteMemory = NewNoteMemory(), val change: ((NewNoteMemory) -> NewNoteMemory) -> Unit = {})

/** The menu id of a stored paper colour: "white" for none, else the stored value. */
fun paperMenuId(stored: String): String = PagePaper.stored(stored).ifEmpty { "white" }

/** A round swatch of the colour with this menu id or stored value; [selected] rings it in the accent. */
@Composable
fun PaperSwatch(id: String, size: Int = 20, selected: Boolean = false) {
    Box(
        Modifier.size(size.dp).clip(CircleShape)
            .background(Color(PagePaper.argb(PagePaper.stored(id))))
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                CircleShape,
            ),
    )
}

/**
 * The entries of every paper colour menu: White, Beige, Dark gray and the other presets, then the saved custom colours (named
 * ones first, labelled with their name), then [current] when it is a custom colour that is not saved (labelled with its hex, so
 * the check has a row and it can be saved), then "Custom…" (id `custom`). Presets have no ⋯ menu; saved colours offer Rename and
 * Delete, an unsaved current one offers Save colour.
 */
@Composable
fun paperColourChoices(memory: NewNoteMemory, current: String, onRename: (String) -> Unit = {}, onDelete: (String) -> Unit = {}, onSave: (String) -> Unit = {}): List<Choice> {
    val now = PagePaper.stored(current).takeIf { PagePaper.isHex(it) && PagePaper.presets.none { p -> p.id == it } && it !in memory.recents }
    val rename = stringResource(R.string.paper_colour_rename); val delete = stringResource(R.string.paper_colour_delete); val save = stringResource(R.string.paper_colour_save)
    @Composable fun moreFor(hex: String) = stringResource(R.string.paper_colour_more, memory.nameOf(hex))
    return PagePaper.presets.map { preset -> Choice(preset.id, paperColourName(preset.id), leading = { PaperSwatch(preset.id, selected = preset.id == current) }) } +
        listOfNotNull(now).map { hex -> Choice(hex, hex, leading = { PaperSwatch(hex, selected = hex == current) }, actions = listOf(ChoiceAction("paper-colour-save", save) { onSave(hex) }), actionsLabel = moreFor(hex)) } +
        memory.saved.map { hex -> Choice(hex, memory.nameOf(hex), leading = { PaperSwatch(hex, selected = hex == current) },
            actions = listOf(ChoiceAction("paper-colour-rename", rename) { onRename(hex) }, ChoiceAction("paper-colour-delete", delete) { onDelete(hex) }), actionsLabel = moreFor(hex)) } +
        Choice("custom", stringResource(R.string.paper_custom), leading = { Icon(Lucide.Palette, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) })
}

/**
 * A paper colour dropdown with everything about custom colours: the saved list with Rename / Delete per row, Save colour for a
 * colour the page has but the list lacks, the host's picker behind "Custom…" (with an optional name) and the rename and delete
 * dialogs. [colour] is the menu id ("white", "beige", "dark" or "#RRGGBB"); [onPick] gets the same kind of id. With [rememberPicked]
 * a colour made in the picker is saved at once (the editor applies it at once); otherwise it is saved only when it gets a name,
 * because the New note sheets save the colour when the note is made.
 *
 * With [swatches] the three everyday papers (white, beige, dark) are toggle buttons in front of the dropdown, which keeps the
 * long list (every preset, the custom colours, Custom…).
 */
@Composable
fun PaperColourField(
    tag: String, description: String, colour: String, book: PaperColourBook, picker: ColourPicker?, rememberPicked: Boolean, onPick: (String) -> Unit,
    swatches: Boolean = false,
) {
    var picking by rememberSaveable(tag) { mutableStateOf(false) }
    var renaming by rememberSaveable(tag) { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable(tag) { mutableStateOf<String?>(null) }
    val memory = book.memory
    if (picking && picker != null) picker(PagePaper.argb(PagePaper.stored(colour)), { picking = false }) { argb, name ->
        picking = false
        val picked = PagePaper.fromArgb(argb)
        if (rememberPicked || name.isNotBlank()) book.change { m -> m.withRecent(picked).let { if (name.isBlank()) it else it.rename(picked, name) } }
        onPick(paperMenuId(picked))
    }
    renaming?.let { hex -> RenameColourDialog(hex, memory.names[hex].orEmpty(), { renaming = null }) { name -> renaming = null; book.change { it.rename(hex, name) } } }
    deleting?.let { hex -> DeleteColourDialog(memory.nameOf(hex), { deleting = null }) { deleting = null; book.change { it.delete(hex) } } }
    val choices = paperColourChoices(memory, colour, onRename = { renaming = it },
        onDelete = { hex -> if (hex in memory.names) deleting = hex else book.change { it.delete(hex) } },
        onSave = { hex -> book.change { it.withRecent(hex) }; renaming = hex })
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        if (swatches) PagePaper.presets.take(3).forEach { preset ->
            PaperSwatchToggle(preset.id, colour == preset.id, "$tag-swatch-${preset.id}") { onPick(preset.id) }
        }
        FlatSelect(tag, description, choices.filter { picker != null || it.id != "custom" }, colour, { id -> if (id == "custom") picking = true else onPick(id) }, { PaperSwatch(colour) })
    }
}

/**
 * One paper as a toggle button: a round swatch in the circle of the row, morphing to a small folded page with an accent
 * ring when it is the paper in use. The touch target is 48 dp; the tag names the swatch.
 */
@Composable
fun PaperSwatchToggle(id: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val name = paperColourName(id)
    val shape = if (selected) FolioShapes.PageCornerSmall else CircleShape
    val container by animateColorAsState(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
    val edge by animateDpAsState(if (selected) 2.dp else 1.dp)
    Box(
        Modifier.size(48.dp).testTag(tag).clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name; this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(34.dp).clip(shape).background(container)
                .border(edge, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape),
            contentAlignment = Alignment.Center,
        ) { PaperSwatch(id, size = 20) }
    }
}

@Composable
private fun RenameColourDialog(hex: String, start: String, onDismiss: () -> Unit, onDone: (String) -> Unit) {
    var name by rememberSaveable(hex) { mutableStateOf(start) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    FolioDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.paper_colour_rename),
        confirmButton = { FolioButton(stringResource(R.string.paper_colour_done), onClick = { onDone(name) }, modifier = Modifier.testTag("paper-colour-name-done")) },
        dismissButton = { FolioButton(stringResource(R.string.paper_colour_cancel), onClick = onDismiss, variant = FolioButtonVariant.Text) },
    ) {
        OutlinedTextField(name, { name = it.replace('\n', ' ').take(NewNoteMemory.MAX_NAME) }, singleLine = true,
            label = { Text(stringResource(R.string.paper_colour_name)) }, placeholder = { Text(hex) }, supportingText = { Text(stringResource(R.string.paper_colour_name_hint)) },
            leadingIcon = { PaperSwatch(hex) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { onDone(name) }),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).focusRequester(focus).testTag("paper-colour-name-field"))
    }
}

@Composable
private fun DeleteColourDialog(label: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    FolioDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.paper_colour_delete_title, label),
        text = stringResource(R.string.paper_colour_delete_detail),
        confirmButton = { FolioButton(stringResource(R.string.paper_colour_delete), onClick = onConfirm, modifier = Modifier.testTag("paper-colour-delete-confirm")) },
        dismissButton = { FolioButton(stringResource(R.string.paper_colour_cancel), onClick = onDismiss, variant = FolioButtonVariant.Text) },
    )
}
