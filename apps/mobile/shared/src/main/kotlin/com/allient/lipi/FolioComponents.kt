@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.allient.lipi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.allient.lipi.shared.R
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.X

/*
 * The shared expression of Lipi's interface on Material 3 Expressive: every later screen uses these
 * wrappers instead of the raw Material components where one exists here. They are purely
 * presentational (state comes in, events go out), take a Modifier for layout, read their colours
 * from the theme (never a literal), and work in the light and the dark theme alike.
 *
 * APIs marked with a KDoc note are Material's experimental ones; the file opts into them.
 */

// ---------------------------------------------------------------------------------------------
// Top app bar

/**
 * Lipi's top app bar: the small one-row bar, or the large one with the title on its own row below
 * (it collapses into the small bar as the content scrolls when a [scrollBehavior] is given).
 * Material 3's [TopAppBar]/[LargeTopAppBar], ExperimentalMaterial3Api.
 *
 * @param navigationIcon the leading control (a back or menu button).
 * @param actions the controls at the end of the row.
 */
@Composable
fun FolioTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (large) {
        LargeTopAppBar(
            title = { Text(title) },
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
        )
    } else {
        TopAppBar(
            title = { Text(title) },
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons

/** The four Material button emphases: filled (the main action), tonal, outlined and text. */
enum class FolioButtonVariant { Filled, Tonal, Outlined, Text }

/**
 * A Material 3 Expressive button: its rounded shape morphs to a squarer one while pressed
 * ([ButtonDefaults.shapes]). [leadingIcon] is decorative; the [text] labels the action.
 * [loading] swaps the icon for a small spinner while the action runs.
 */
@Composable
fun FolioButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: FolioButtonVariant = FolioButtonVariant.Filled,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    loading: Boolean = false,
) {
    val content: @Composable RowScope.() -> Unit = {
        if (loading) {
            CircularProgressIndicator(Modifier.size(ButtonDefaults.IconSize), color = LocalContentColor.current, strokeWidth = 2.dp)
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        } else if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        }
        Text(text)
    }
    val shapes = ButtonDefaults.shapes()
    when (variant) {
        FolioButtonVariant.Filled -> Button(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, content = content)
        FolioButtonVariant.Tonal -> FilledTonalButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, content = content)
        FolioButtonVariant.Outlined -> OutlinedButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, content = content)
        FolioButtonVariant.Text -> TextButton(onClick = onClick, shapes = shapes, modifier = modifier, enabled = enabled, content = content)
    }
}

// ---------------------------------------------------------------------------------------------
// Chips

/** Whether a [FolioChip] is a plain assist chip or a selectable filter chip. */
enum class FolioChipVariant { Assist, Filter }

/**
 * A compact action or filter: Material 3's [AssistChip] (an action) or [FilterChip] (a choice,
 * [selected] shows its state). [leadingIcon] is decorative; [label] names the chip.
 */
@Composable
fun FolioChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: FolioChipVariant = FolioChipVariant.Assist,
    selected: Boolean = false,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val icon: (@Composable () -> Unit)? = if (leadingIcon != null) {
        { Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp)) }
    } else null
    when (variant) {
        FolioChipVariant.Assist -> AssistChip(onClick = onClick, label = { Text(label) }, modifier = modifier, enabled = enabled, leadingIcon = icon)
        FolioChipVariant.Filter -> FilterChip(selected = selected, onClick = onClick, label = { Text(label) }, modifier = modifier, enabled = enabled, leadingIcon = icon)
    }
}

// ---------------------------------------------------------------------------------------------
// Segmented buttons and button groups

/**
 * One choice out of [options] as a row of connected segmented buttons (Material 3's
 * [SingleChoiceSegmentedButtonRow]). Generic over the option type; [label] names each one,
 * [icon] optionally draws a leading glyph and [tag] gives each a stable test tag.
 */
@Composable
fun <T> FolioSegmentedRow(
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ((T) -> ImageVector)? = null,
    tag: ((T) -> String)? = null,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelected(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                enabled = enabled,
                modifier = if (tag != null) Modifier.testTag(tag(option)) else Modifier,
                icon = if (icon != null) {
                    { Icon(icon(option), contentDescription = null, modifier = Modifier.size(SegmentedButtonDefaults.IconSize)) }
                } else {
                    { SegmentedButtonDefaults.Icon(option == selected) }
                },
                label = { Text(label(option)) },
            )
        }
    }
}

/** One action of a [FolioButtonGroup]. [icon] is drawn before the label and is decorative. */
data class FolioButtonGroupItem(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
)

/**
 * Material 3 Expressive's [ButtonGroup]: a row of related actions that share one container, the
 * pressed one growing wider ([expandedRatio]) and the rest squeezing beside it. Items that no
 * longer fit move into the overflow menu.
 */
@Composable
fun FolioButtonGroup(
    items: List<FolioButtonGroupItem>,
    modifier: Modifier = Modifier,
    expandedRatio: Float = ButtonGroupDefaults.ExpandedRatio,
) {
    ButtonGroup(
        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
        modifier = modifier,
        expandedRatio = expandedRatio,
    ) {
        items.forEach { item ->
            clickableItem(
                onClick = item.onClick,
                label = item.label,
                icon = { item.icon?.let { Icon(it, contentDescription = null) } },
                enabled = item.enabled,
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Sheets and dialogs

/**
 * A modal bottom sheet in the expressive shape, with the standard drag handle: Material 3's
 * [ModalBottomSheet], ExperimentalMaterial3Api.
 */
@Composable
fun FolioBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        content = content,
    )
}

/**
 * A themed dialog on [FolioDialogSurface] (Material 3's [BasicAlertDialog], ExperimentalMaterial3Api):
 * an optional icon, title and text, any [content] of your own, and the confirm and dismiss controls
 * at the end of the surface. Like Material dialogs it follows the theme.
 */
@Composable
fun FolioDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    text: String? = null,
    icon: ImageVector? = null,
    confirmButton: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    BasicAlertDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        FolioDialogSurface {
            Column(Modifier.padding(24.dp)) {
                if (icon != null) Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 16.dp))
                if (title != null) Text(title, style = MaterialTheme.typography.headlineSmall)
                if (text != null) {
                    Text(
                        text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = if (title != null) 16.dp else 0.dp),
                    )
                }
                content?.invoke(this)
                if (confirmButton != null || dismissButton != null) {
                    Row(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                        dismissButton?.invoke()
                        confirmButton?.invoke()
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Search and lists

/**
 * A search field with the search glyph in front and, once there is text, a clear button that empties
 * it. Enter/Search on the keyboard runs [onSearch].
 */
@Composable
fun FolioSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    onSearch: () -> Unit = {},
    clearDescription: String = stringResource(R.string.home_clear),
) {
    val placeholderContent: (@Composable () -> Unit)? = if (placeholder != null) {
        { Text(placeholder) }
    } else null
    val clearIcon: (@Composable () -> Unit)? = if (query.isNotEmpty()) {
        {
            IconButton(onClick = { onQueryChange("") }) {
                Icon(Lucide.X, contentDescription = clearDescription)
            }
        }
    } else null
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        placeholder = placeholderContent,
        leadingIcon = { Icon(Lucide.Search, contentDescription = null) },
        trailingIcon = clearIcon,
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
    )
}

/**
 * One row of a list: a leading icon or content, a title, optional supporting text and trailing
 * content. With [onClick] it is a Material clickable list item (ripple and button semantics
 * included); without one it is a plain row.
 */
@Composable
fun FolioListRow(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val headline: @Composable () -> Unit = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) }
    val supporting: (@Composable () -> Unit)? = if (supportingText != null) {
        {
            Text(
                supportingText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else null
    val leading: (@Composable () -> Unit)? = when {
        leadingContent != null -> leadingContent
        leadingIcon != null -> { { Icon(leadingIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) } }
        else -> null
    }
    val colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    if (onClick != null) {
        ListItem(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            leadingContent = leading,
            trailingContent = trailingContent,
            supportingContent = supporting,
            colors = colors,
            content = headline,
        )
    } else {
        ListItem(
            modifier = modifier,
            headlineContent = headline,
            supportingContent = supporting,
            leadingContent = leading,
            trailingContent = trailingContent,
            colors = colors,
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Loading and progress

/**
 * Material 3 Expressive's [LoadingIndicator] (the shape-morphing spinner) in the theme's primary
 * colour. The other [FolioLoading] is the app's opening animation; this one is for a wait inside a
 * screen. ExperimentalMaterial3ExpressiveApi.
 */
@Composable
fun FolioLoading(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    LoadingIndicator(modifier = modifier, color = color)
}

/**
 * A linear wavy progress bar (Material 3's [LinearWavyProgressIndicator]): [progress] runs 0..1, or
 * pass a null-returning lambda for the indeterminate wave. ExperimentalMaterial3ExpressiveApi.
 */
@Composable
fun FolioWavyProgress(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    LinearWavyProgressIndicator(progress = progress, modifier = modifier, color = color, trackColor = trackColor)
}

// ---------------------------------------------------------------------------------------------
// Floating action button menu

/** One action of a [FolioFabMenu]. [icon] is decorative; [label] names the action; [tag] is its test tag. */
data class FolioFabMenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val tag: String? = null,
)

/**
 * Material 3 Expressive's [FloatingActionButtonMenu]: a toggle FAB ([icon], described by
 * [contentDescription]) that opens a column of labelled actions. The caller owns [expanded].
 * ExperimentalMaterial3ExpressiveApi.
 */
@Composable
fun FolioFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<FolioFabMenuItem>,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    FloatingActionButtonMenu(
        expanded = expanded,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(checked = expanded, onCheckedChange = onExpandedChange) {
                Icon(icon, contentDescription = contentDescription)
            }
        },
    ) {
        items.forEach { item ->
            FloatingActionButtonMenuItem(
                onClick = item.onClick,
                text = { Text(item.label) },
                icon = { Icon(item.icon, contentDescription = null) },
                modifier = if (item.tag != null) Modifier.testTag(item.tag) else Modifier,
            )
        }
    }
}
