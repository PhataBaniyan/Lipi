package com.allient.lipi

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
    FolioListRow(
        title = title,
        modifier = Modifier.testTag("reader-bookmark"),
        supportingText = supporting,
        leadingIcon = Lucide.Bookmark,
        onClick = onOpen,
        trailingContent = {
            IconButton(onClick = onDelete, modifier = Modifier.testTag("reader-bookmark-delete").semantics { contentDescription = delete }) {
                LucideGlyph(Lucide.Trash2, Modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
