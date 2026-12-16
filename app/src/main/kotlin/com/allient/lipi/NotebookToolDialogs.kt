package com.allient.lipi

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun ToolDialog(title: String, onDismiss: () -> Unit, expanded: Boolean = false,
                        footer: (@Composable () -> Unit)? = null,
                        /** The content is laid out edge to edge and does its own scrolling (a pinned bar and tabs over a grid), in a wider dialog. */
                        flush: Boolean = false,
                        /** A dialog that keeps one height (capped to the screen) whatever it shows, so switching tabs does not resize it. Its content does its own scrolling, so a header in it stays pinned. */
                        fixedHeight: Dp? = null,
                        // The close button's test tag ("action-close-pens") stays English: pass the English title when [title] is translated.
                        tag: String = title,
                        content: @Composable ColumnScope.() -> Unit) {
    val availableHeight = LocalConfiguration.current.screenHeightDp.dp * .94f
    // Shared-axis entry for a panel: it slides in from the end while it fades, on the theme's motion specs.
    val spatialOffset = FolioMotion.defaultSpatial<IntOffset>()
    val fade = FolioMotion.fastEffects<Float>()
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = !(expanded || flush))) {
        FolioDialogSurface(modifier = Modifier.semantics { testTagsAsResourceId = true }) {
            Column(Modifier.widthIn(max = if (flush) 580.dp else if (expanded) 500.dp else 440.dp)
                .then(if (expanded || flush) Modifier.fillMaxWidth(.94f).height(availableHeight)
                    else if (fixedHeight != null) Modifier.height(minOf(fixedHeight, availableHeight))
                    else Modifier.heightIn(max = minOf(720.dp, availableHeight)))) {
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    AnimatedContent(targetState = title, modifier = Modifier.weight(1f),
                        transitionSpec = {
                            (slideInHorizontally(animationSpec = spatialOffset) { it / 12 } + fadeIn(animationSpec = fade)) togetherWith ExitTransition.None
                        }, label = "panel title") { shown -> Text(shown, style = MaterialTheme.typography.titleLarge) }
                    InkToolButton(InkIcon.Close, stringResource(R.string.tools_close_named, title), onDismiss, tag = "Close $tag")
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                AnimatedContent(targetState = tag, modifier = Modifier.weight(1f, fill = expanded || flush || fixedHeight != null),
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = spatialOffset) { it / 12 } + fadeIn(animationSpec = fade)) togetherWith ExitTransition.None
                    }, label = "tool panel") { target ->
                    // Only the incoming panel is drawn: the old one leaves at once, so nothing is composed twice.
                    if (target == tag) {
                        Column(Modifier.fillMaxWidth().fillMaxHeight().then(if (flush) Modifier else if (fixedHeight != null) Modifier.padding(20.dp) else Modifier.verticalScroll(rememberScrollState()).padding(20.dp)),
                            verticalArrangement = Arrangement.spacedBy(if (flush) 0.dp else 12.dp), content = content)
                    }
                }
                footer?.let {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow).padding(horizontal = 20.dp, vertical = 12.dp)) { it() }
                }
            }
        }
    }
}

@Composable
internal fun ToolAction(icon: InkIcon, label: String, description: String? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            InkSymbol(icon, Modifier.size(20.dp))
        }
        Column(Modifier.padding(start = 14.dp).weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            description?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp)) }
        }
        InkSymbol(InkIcon.Next, Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A square-ish action: icon over its name, for panels where several short actions sit side by side. */
@Composable
internal fun ToolTile(icon: InkIcon, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.height(76.dp).clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.surfaceContainerLow)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)) {
        InkSymbol(icon)
        Text(label, style = MaterialTheme.typography.labelMedium, lineHeight = 13.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
