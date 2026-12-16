@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.allient.lipi

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.VerticalFloatingToolbar
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.allient.lipi.shared.R
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.EllipsisVertical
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

/**
 * The collapsing medium bar of the design language (Material 3's [MediumFlexibleTopAppBar],
 * ExperimentalMaterial3Api): a one-row bar at rest that opens to a taller title area and collapses as
 * the content scrolls when a [scrollBehavior] is given. The library's title uses it.
 *
 * @param subtitle an optional second line under the title.
 * @param navigationIcon the leading control (a back or menu button).
 * @param actions the controls at the end of the row.
 */
@Composable
fun FolioMediumTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    MediumFlexibleTopAppBar(
        title = { Text(title) },
        modifier = modifier,
        subtitle = if (subtitle != null) {
            { Text(subtitle) }
        } else null,
        navigationIcon = navigationIcon,
        actions = actions,
        scrollBehavior = scrollBehavior,
    )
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

/**
 * One action of a [FolioButtonGroup]. [icon] is drawn before the label and is decorative;
 * [tag] is the item's test tag (kept English whatever the app language); [danger] paints a
 * destructive action in the error colours.
 */
data class FolioButtonGroupItem(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val tag: String? = null,
    val danger: Boolean = false,
)

/**
 * Material 3 Expressive's [ButtonGroup]: a row of related actions that share one container, the
 * pressed one growing wider ([expandedRatio]) and the rest squeezing beside it. Items that no
 * longer fit move into the overflow menu.
 *
 * Each item is a [Button] of its own so it can carry its test tag; the row's ends keep the outer
 * pill corners and the joins between items stay tight, which is the connected ButtonGroup look.
 */
@Composable
fun FolioButtonGroup(
    items: List<FolioButtonGroupItem>,
    modifier: Modifier = Modifier,
    expandedRatio: Float = ButtonGroupDefaults.ExpandedRatio,
) {
    val outer = 20.dp
    val inner = 4.dp
    ButtonGroup(
        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
        modifier = modifier,
        expandedRatio = expandedRatio,
    ) {
        items.forEachIndexed { index, item ->
            customItem(
                buttonGroupContent = {
                    val leadingIcon: (@Composable () -> Unit)? = item.icon?.let { glyph -> { Icon(glyph, contentDescription = null) } }
                    Button(
                        onClick = item.onClick,
                        enabled = item.enabled,
                        modifier = Modifier.weight(1f).then(if (item.tag != null) Modifier.testTag(item.tag) else Modifier),
                        shape = RoundedCornerShape(
                            topStart = if (index == 0) outer else inner, bottomStart = if (index == 0) outer else inner,
                            topEnd = if (index == items.lastIndex) outer else inner, bottomEnd = if (index == items.lastIndex) outer else inner,
                        ),
                        colors = if (item.danger) ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ) else ButtonDefaults.buttonColors(),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                    ) {
                        if (leadingIcon != null) {
                            leadingIcon()
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                        }
                        Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                menuContent = { menuState ->
                    DropdownMenuItem(
                        text = { Text(item.label) },
                        onClick = { menuState.dismiss(); item.onClick() },
                        enabled = item.enabled,
                        leadingIcon = item.icon?.let { glyph -> { Icon(glyph, contentDescription = null) } },
                    )
                },
            )
        }
    }
}

/**
 * One choice out of [options] as a connected [ButtonGroup] of toggle buttons: the selected segment is
 * a filled pill and grows wider than the others, the rest stay tonal. Generic over the option type;
 * [label] names each one for people and for accessibility, [icon] optionally draws a leading glyph and
 * [tag] gives each segment a stable test tag.
 *
 * [scrollable] is for a strip longer than the screen (a template shelf): it scrolls sideways and each
 * segment is as wide as its label instead of sharing the width. [fitContent] keeps the same
 * label-sized segments without their own scrolling, for a bar that already scrolls.
 *
 * The group takes the caller's [modifier] (and test tag); the segments themselves are labelled, which
 * is what screen readers read.
 */
@Composable
fun <T> FolioToggleGroup(
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ((T) -> ImageVector)? = null,
    tag: ((T) -> String)? = null,
    scrollable: Boolean = false,
    fitContent: Boolean = false,
) {
    when {
        scrollable || fitContent -> SegmentRow(
            options, selected, onSelected, label, icon, tag, enabled,
            if (scrollable) modifier.horizontalScroll(rememberScrollState()) else modifier,
        )
        else -> ButtonGroup(overflowIndicator = {}, modifier = modifier) {
            options.forEachIndexed { index, option ->
                customItem(
                    buttonGroupContent = {
                        val checked = option == selected
                        val interaction = remember { MutableInteractionSource() }
                        val optionIcon: (@Composable () -> Unit)? = if (icon != null) {
                            { Icon(icon(option), contentDescription = null) }
                        } else null
                        SegmentToggle(
                            checked = checked, shapes = connectedShapes(index, options.size), enabled = enabled, interaction = interaction,
                            icon = optionIcon, label = label(option), onSelected = { onSelected(option) },
                            modifier = Modifier.weight(if (checked) 1f + ButtonGroupDefaults.ExpandedRatio else 1f).animateWidth(interaction)
                                .then(if (tag != null) Modifier.testTag(tag(option)) else Modifier),
                        )
                    },
                    menuContent = { menuState ->
                        DropdownMenuItem(text = { Text(label(option)) }, onClick = { menuState.dismiss(); onSelected(option) }, enabled = enabled)
                    },
                )
            }
        }
    }
}

/** A strip of label-sized segments in connected shapes; [modifier] may add sideways scrolling. */
@Composable
private fun <T> SegmentRow(
    options: List<T>, selected: T, onSelected: (T) -> Unit, label: (T) -> String,
    icon: ((T) -> ImageVector)?, tag: ((T) -> String)?, enabled: Boolean, modifier: Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        options.forEachIndexed { index, option ->
            val checked = option == selected
            val interaction = remember { MutableInteractionSource() }
            val optionIcon: (@Composable () -> Unit)? = if (icon != null) {
                { Icon(icon(option), contentDescription = null) }
            } else null
            SegmentToggle(
                checked = checked, shapes = connectedShapes(index, options.size), enabled = enabled, interaction = interaction,
                icon = optionIcon, label = label(option), onSelected = { onSelected(option) },
                modifier = Modifier.then(if (tag != null) Modifier.testTag(tag(option)) else Modifier),
            )
        }
    }
}

/** One segment of a [FolioToggleGroup]: a toggle button in the connected shapes of its place in the group. */
@Composable
private fun SegmentToggle(
    checked: Boolean, shapes: ToggleButtonShapes, enabled: Boolean, interaction: MutableInteractionSource,
    icon: (@Composable () -> Unit)?, label: String, onSelected: () -> Unit, modifier: Modifier,
) {
    ToggleButton(
        checked = checked,
        onCheckedChange = { on -> if (on) onSelected() },
        modifier = modifier,
        enabled = enabled,
        shapes = shapes,
        icon = icon,
        contentPadding = PaddingValues(horizontal = 10.dp),
        interactionSource = interaction,
    ) {
        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** The connected shapes of the segment at [index] of [count] (the group's ends keep the outer pill corners). */
@Composable
private fun connectedShapes(index: Int, count: Int): ToggleButtonShapes = when {
    count == 1 -> ToggleButtonDefaults.shapesFor(48.dp)
    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes(
        ToggleButtonDefaults.shape, ToggleButtonDefaults.pressedShape, ButtonGroupDefaults.connectedButtonCheckedShape,
    )
    index == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes(
        ToggleButtonDefaults.shape, ToggleButtonDefaults.pressedShape, ButtonGroupDefaults.connectedButtonCheckedShape,
    )
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes(
        ToggleButtonDefaults.shape, ToggleButtonDefaults.pressedShape, ButtonGroupDefaults.connectedButtonCheckedShape,
    )
}

/** One action in a [FolioSplitButton]'s menu. [icon] is decorative; [label] names the action; [tag] is its test tag. */
data class FolioSplitAction(
    val label: String,
    val onClick: () -> Unit,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val tag: String? = null,
)

/**
 * A primary action with its own menu ([actions]) beside it: Material 3 Expressive's
 * [SplitButtonLayout] with a [SplitButtonDefaults.LeadingButton] and a
 * [SplitButtonDefaults.TrailingButton] that opens a [DropdownMenu]. The two halves share one
 * connected silhouette. [menuContentDescription] describes the menu button for screen readers.
 */
@Composable
fun FolioSplitButton(
    text: String,
    onClick: () -> Unit,
    actions: List<FolioSplitAction>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    leadingModifier: Modifier = Modifier,
    menuContentDescription: String = stringResource(R.string.folio_more_actions),
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.LeadingButton(onClick = onClick, modifier = leadingModifier, enabled = enabled) {
                    if (leadingIcon != null) {
                        Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    }
                    Text(text)
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    checked = expanded,
                    onCheckedChange = { expanded = it },
                    enabled = enabled && actions.isNotEmpty(),
                ) {
                    Icon(Lucide.EllipsisVertical, contentDescription = menuContentDescription)
                }
            },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            actions.forEach { action ->
                val actionIcon: (@Composable () -> Unit)? = action.icon?.let { glyph ->
                    { Icon(glyph, contentDescription = null) }
                }
                DropdownMenuItem(
                    text = { Text(action.label) },
                    onClick = {
                        expanded = false
                        action.onClick()
                    },
                    enabled = action.enabled,
                    leadingIcon = actionIcon,
                    modifier = if (action.tag != null) Modifier.testTag(action.tag) else Modifier,
                )
            }
        }
    }
}

/**
 * A floating toolbar (Material 3 Expressive's [HorizontalFloatingToolbar] or
 * [VerticalFloatingToolbar]): a rounded control cluster that floats over the content instead of a
 * docked row, and collapses when [expanded] is false. Use the horizontal one on a wide layout and
 * the vertical one in a rail; the scoped variants hand their row or column scope to [content].
 */
@Composable
fun FolioFloatingToolbar(
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    expanded: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (vertical) {
        VerticalFloatingToolbar(expanded = expanded, modifier = modifier) { content() }
    } else {
        HorizontalFloatingToolbar(expanded = expanded, modifier = modifier) { content() }
    }
}

/** The horizontal floating toolbar with its [RowScope] for the content. */
@Composable
fun FolioHorizontalFloatingToolbar(
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    HorizontalFloatingToolbar(expanded = expanded, modifier = modifier, content = content)
}

/** The vertical floating toolbar with its [ColumnScope] for the content. */
@Composable
fun FolioVerticalFloatingToolbar(
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    VerticalFloatingToolbar(expanded = expanded, modifier = modifier, content = content)
}


// ---------------------------------------------------------------------------------------------
// Paper surfaces

/**
 * A paper surface in the folded page corner shape ([FolioShapes.PageCorner]): the container for a
 * card, a panel or a dialog body. It reads the theme's surface colour unless [color] says otherwise,
 * and derives its content colour from it.
 */
@Composable
fun FolioPageSurface(
    modifier: Modifier = Modifier,
    shape: Shape = FolioShapes.PageCorner,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border,
        content = content,
    )
}

/**
 * A card of paper: [FolioShapes.PageCorner] and the theme's card colours, clickable when [onClick] is
 * given. Its content is a column, like Material's [Card].
 */
@Composable
fun FolioPaperCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = FolioShapes.PageCorner,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors, elevation = elevation, content = content)
    } else {
        Card(modifier = modifier, shape = shape, colors = colors, elevation = elevation, content = content)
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
 *
 * [footerGroup] is the expressive footer variant: a connected [FolioButtonGroup] of actions (for
 * example Cancel / Save) instead of separate buttons. It is placed before [content] so existing calls
 * with a trailing content lambda keep working.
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
    footerGroup: List<FolioButtonGroupItem>? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    BasicAlertDialog(onDismissRequest = onDismissRequest, modifier = modifier) {
        FolioDialogSurface {
            Column(Modifier.padding(24.dp)) {
                if (icon != null) Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 16.dp))
                if (title != null) Text(title, style = MaterialTheme.typography.headlineSmallEmphasized)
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
                if (footerGroup != null) {
                    FolioButtonGroup(footerGroup, Modifier.fillMaxWidth().padding(top = 24.dp))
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

// ---------------------------------------------------------------------------------------------
// Menus

/**
 * A menu in the expressive container: Material 3's [DropdownMenu] wearing the folded page corner and
 * the warm surface colour, holding [FolioMenuItem]s and [FolioMenuDivider]s.
 */
@Composable
fun FolioMenu(expanded: Boolean, onDismissRequest: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = FolioShapes.PageCorner,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        content = content,
    )
}

/**
 * One entry of an expressive menu: the label in the emphasized body role, an optional 40 dp tonal
 * icon tile, an animated check for a selected choice ([selected], null when the entry is not a
 * choice), and a destructive variant painted in the error colours. Put destructive entries behind
 * a [FolioMenuDivider], the way menus group them.
 */
@Composable
fun FolioMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    selected: Boolean? = null,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = .38f)
        destructive -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    val icon = leadingIcon
    DropdownMenuItem(
        text = { Text(text, style = MaterialTheme.typography.bodyLargeEmphasized, color = contentColor, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = when {
            icon != null -> { { MenuIconTile(icon, destructive) } }
            leadingContent != null -> leadingContent
            else -> null
        },
        trailingIcon = when {
            selected != null -> { { CheckMorph(selected == true) } }
            trailingContent != null -> trailingContent
            else -> null
        },
    )
}

/** The hairline that sets a group of menu entries apart, before the destructive ones. */
@Composable
fun FolioMenuDivider() {
    HorizontalDivider(Modifier.padding(vertical = 6.dp, horizontal = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

/** The 40 dp tonal tile in front of a menu entry's label (the error container for a destructive one). */
@Composable
private fun MenuIconTile(icon: ImageVector, destructive: Boolean) {
    Box(
        Modifier.size(40.dp).clip(FolioShapes.PageCornerSmall)
            .background(if (destructive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp),
            tint = if (destructive) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

/** The check of a selected entry, morphing in and out as the choice changes. */
@Composable
private fun CheckMorph(selected: Boolean) {
    AnimatedContent(
        targetState = selected,
        transitionSpec = { (scaleIn(initialScale = .6f) + fadeIn()) togetherWith (scaleOut(targetScale = .6f) + fadeOut()) },
    ) { on ->
        if (on) Icon(Lucide.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        else Spacer(Modifier.size(20.dp))
    }
}
