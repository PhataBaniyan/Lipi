package com.allient.lipi.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allient.lipi.shared.R
import androidx.compose.ui.res.stringResource

/**
 * The Library's folder drawer: the folder tree (tapping one filters the library to it), the root of
 * the library and a create-folder action. Top-level destinations live in the navigation suite, not here.
 * [currentFolderId] is null at the library root.
 */
@Composable
internal fun FolderDrawer(folders: List<NoteFolder>, currentFolderId: String?, modifier: Modifier,
                          onSelectFolder: (String?) -> Unit, onCreateFolder: () -> Unit) {
    Column(modifier.background(HomeSidebarBackground).padding(horizontal = 12.dp).testTag("home-sidebar")) {
        Row(Modifier.padding(start = 12.dp, top = 20.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            com.allient.lipi.FolioSymbol(Modifier.size(width = 25.dp, height = 28.dp))
            Text("Lipi", Modifier.padding(start = 10.dp), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = HomeInk, letterSpacing = (-.3).sp)
        }
        SidebarItem(Symbol.Notes, stringResource(R.string.sidebar_notes), currentFolderId == null, { onSelectFolder(null) }, tag = "notes")
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, top = 12.dp, bottom = 4.dp).testTag("sidebar-folders"), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.sidebar_folders), Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HomeMuted)
            val createLabel = stringResource(R.string.sidebar_create_folder)
            Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onCreateFolder).semantics { contentDescription = createLabel }.testTag("sidebar-create-folder"),
                contentAlignment = Alignment.Center) { HomeSymbol(Symbol.Plus, Modifier.size(15.dp)) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            folders.folderTree().forEach { (folder, depth) ->
                SidebarItem(null, folder.name, currentFolderId == folder.id, { onSelectFolder(folder.id) }, tag = folder.name.lowercase().replace(' ', '-'),
                    indent = true, folder = folder, depth = depth)
            }
            if (folders.isEmpty()) Text(stringResource(R.string.sidebar_no_folders), Modifier.padding(start = 52.dp, top = 4.dp, bottom = 8.dp), fontSize = 12.sp, color = HomeMuted)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
/** [tag] gives the test tag `sidebar-<tag>`, which stays English whatever the app language. */
private fun SidebarItem(symbol: Symbol?, label: String, selected: Boolean, onClick: () -> Unit, tag: String, indent: Boolean = false, folder: NoteFolder? = null, depth: Int = 0, trailing: @Composable RowScope.() -> Unit = {}) {
    val style = LocalHomeStyle.current
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(style.item)).background(if (selected) style.soft else Color.Transparent)
        .clickable(onClick = onClick).padding(start = if (indent) 40.dp + 16.dp * depth.coerceAtMost(4) else 12.dp, end = 4.dp)
        .testTag("sidebar-$tag").semantics { this.selected = selected },
        verticalAlignment = Alignment.CenterVertically) {
        when {
            folder != null -> FolderArtwork(folder.color, folder.style, Modifier.size(26.dp, 20.dp))
            symbol != null -> HomeSymbol(symbol, Modifier.size(21.dp), tint = if (selected) style.accent else HomeInk)
        }
        Text(label, Modifier.weight(1f).padding(start = 14.dp), fontSize = if (indent) 14.sp else 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = if (selected) style.accent else HomeInk)
        trailing()
    }
}
