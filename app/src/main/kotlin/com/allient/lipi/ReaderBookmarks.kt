package com.allient.lipi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Trash2
import java.text.SimpleDateFormat
import java.util.Date

private val dotLeader = Regex("""(\s*[.·…]){3,}.*$""")

/** The first line of a page that has words, without a contents page's dot leader and number; null for a page without any. */
internal fun bookmarkPreview(pageText: String): String? = pageText.lineSequence()
    .map { it.replace(dotLeader, "").replace(Regex("\\s+"), " ").trim() }
    .firstOrNull { line -> line.any(Char::isLetter) }
    ?.take(120)

/** One bookmark: what is there, when it was marked and on which page, and a bin to remove it. */
@Composable
internal fun BookmarkRow(title: String, createdAt: Long, page: String?, onOpen: () -> Unit, onDelete: () -> Unit) {
    val delete = stringResource(R.string.reader_delete)
    val date = SimpleDateFormat("yyyy-MM-dd HH:mm", LocalConfiguration.current.locales[0]).format(Date(createdAt))
    val supporting = listOfNotNull(date, page?.takeIf { it != title }).joinToString(" · ")
    // A segment of the list, as the other saved marks: a round badge, the page's first words, the bin.
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp).testTag("reader-bookmark")
            .clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = .16f)),
            contentAlignment = Alignment.Center,
        ) { LucideGlyph(Lucide.Bookmark, Modifier.size(18.dp), MaterialTheme.colorScheme.primary) }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
            Text(supporting, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("reader-bookmark-delete").semantics { contentDescription = delete }) {
            LucideGlyph(Lucide.Trash2, Modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
