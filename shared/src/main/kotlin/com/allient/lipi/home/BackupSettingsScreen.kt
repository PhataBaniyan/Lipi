package com.allient.lipi.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allient.lipi.FolioButton
import com.allient.lipi.FolioButtonGroupItem
import com.allient.lipi.FolioDialog
import com.allient.lipi.FolioListRow
import com.allient.lipi.FolioPageSurface
import com.allient.lipi.FolioShapes
import com.allient.lipi.FolioTopAppBar
import com.allient.lipi.LucideGlyph
import com.allient.lipi.shared.R
import androidx.compose.ui.res.stringResource
import com.composables.icons.lucide.ArchiveRestore
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.FileInput
import com.composables.icons.lucide.Folder
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Layers
import com.composables.icons.lucide.Lucide

/** One kept backup file in the backup folder. */
data class BackupVersionUi(val id: String, val date: String, val size: String)

data class BackupSettingsUi(
    val enabled: Boolean = false,
    /** The backup folder's name in the app language; null when no folder was chosen. */
    val folder: String? = null,
    /** For example "Last backup 12:41 · 3 versions · 84 MB". */
    val status: String = "",
    val lastFile: String? = null,
    val running: Boolean = false,
    val choosingFolder: Boolean = false,
    val error: String? = null,
    val savingNotes: Boolean = false,
    val versions: List<BackupVersionUi> = emptyList(),
    /** How many backups are kept, and the choices offered. */
    val keep: Int = 3,
    val keepOptions: List<Int> = listOf(3),
) {
    /** The folder card shows once a folder was chosen, or while smart backups are on (to choose one). */
    val showsFolder: Boolean get() = enabled || folder != null
}

@Composable
fun BackupSettingsScreen(state: BackupSettingsUi, onBack: () -> Unit, onEnabled: (Boolean) -> Unit,
                         onChooseFolder: () -> Unit, onBackUpNow: () -> Unit, onRestore: () -> Unit,
                         onExportBackup: () -> Unit = {}, onRestoreVersion: (String) -> Unit = {}, onKeep: (Int) -> Unit = {},
                         onDeleteVersion: (String) -> Unit = {}) {
    val busy = state.running || state.choosingFolder
    var confirmRestore by remember { mutableStateOf<BackupVersionUi?>(null) }
    var confirmDelete by remember { mutableStateOf<BackupVersionUi?>(null) }
    // Deleting asks twice: the backup file is gone for good.
    var finalDelete by remember { mutableStateOf<BackupVersionUi?>(null) }
    confirmDelete?.let { version ->
        FolioDialog(
            onDismissRequest = { confirmDelete = null },
            title = stringResource(R.string.backup_delete_title),
            text = stringResource(R.string.backup_delete_text, version.date, version.size),
            footerGroup = listOf(
                FolioButtonGroupItem(stringResource(R.string.home_cancel), { confirmDelete = null }),
                FolioButtonGroupItem(stringResource(R.string.home_delete), { confirmDelete = null; finalDelete = version }, tag = "backup-delete-confirm", danger = true),
            ),
        )
    }
    finalDelete?.let { version ->
        FolioDialog(
            onDismissRequest = { finalDelete = null },
            title = stringResource(R.string.backup_delete_final_title),
            text = stringResource(R.string.backup_delete_final_text),
            footerGroup = listOf(
                FolioButtonGroupItem(stringResource(R.string.home_cancel), { finalDelete = null }),
                FolioButtonGroupItem(stringResource(R.string.backup_delete_forever), { finalDelete = null; onDeleteVersion(version.id) }, tag = "backup-delete-final", danger = true),
            ),
        )
    }
    confirmRestore?.let { version ->
        FolioDialog(
            onDismissRequest = { confirmRestore = null },
            title = stringResource(R.string.backup_restore_version_title),
            text = stringResource(R.string.backup_restore_version_text, version.date),
            footerGroup = listOf(
                FolioButtonGroupItem(stringResource(R.string.home_cancel), { confirmRestore = null }),
                FolioButtonGroupItem(stringResource(R.string.home_restore), { confirmRestore = null; onRestoreVersion(version.id) }, tag = "backup-restore-confirm"),
            ),
        )
    }
    Column(Modifier.fillMaxSize().testTag("backup-settings-screen").background(HomeBackground)) {
        FolioTopAppBar(
            title = stringResource(R.string.backup_settings_title),
            navigationIcon = {
                Box(Modifier.testTag("backup-settings-back")) {
                    HomeIconButton(Symbol.Back, stringResource(R.string.home_back), false, onBack, tag = "back")
                }
            },
        )
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                BackupStatusPanel(state, busy, onBackUpNow)

                PreferenceGroup(stringResource(R.string.backup_smart_title)) {
                    val smartLabel = stringResource(R.string.backup_smart_title)
                    PreferenceRow(stringResource(if (state.enabled) R.string.backup_on_status else R.string.backup_choose_to_start),
                        stringResource(if (state.enabled) R.string.backup_on_detail else R.string.backup_off_detail),
                        Modifier.toggleable(state.enabled, enabled = !state.choosingFolder && !state.savingNotes, role = Role.Switch) { onEnabled(it) }
                            .testTag("backup-enabled").semantics { contentDescription = smartLabel },
                        leading = { PreferenceIcon(Lucide.ArchiveRestore) }) {
                        PreferenceSwitch(state.enabled) { onEnabled(it) }
                    }
                    if (state.showsFolder) {
                        PreferenceDivider()
                        PreferenceRow(stringResource(R.string.backup_folder), leading = { PreferenceIcon(Lucide.Folder) }, below = {
                            // The folder name sits under its row title, full width, so long paths wrap instead of squeezing the button.
                            Text(state.folder ?: stringResource(R.string.backup_no_folder_selected), Modifier.testTag("backup-folder-path"),
                                style = MaterialTheme.typography.bodySmall, lineHeight = 18.sp,
                                color = if (state.folder != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                        }) {
                            OutlinedButton(onClick = onChooseFolder, enabled = !busy && !state.savingNotes, shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline), modifier = Modifier.heightIn(min = 48.dp).testTag("backup-choose-folder")) {
                                Text(stringResource(R.string.backup_change_folder), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        PreferenceDivider()
                        PreferenceRow(stringResource(R.string.backup_keep_count), leading = { PreferenceIcon(Lucide.Layers) }) {
                            PreferenceSelect(state.keepOptions.map { it to it.toString() }, state.keep, "backup-keep", "backup-keep-option", onSelect = onKeep)
                        }
                    }
                    if (!state.enabled && state.lastFile != null) {
                        PreferenceDivider()
                        Text(stringResource(R.string.backup_files_kept), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (state.versions.isNotEmpty()) PreferenceGroup(stringResource(R.string.backup_versions)) {
                    state.versions.forEachIndexed { index, version ->
                        if (index > 0) PreferenceDivider()
                        PreferenceRow(version.date, version.size, Modifier.testTag("backup-version"), leading = { PreferenceIcon(Lucide.Clock) }) {
                            TextButton(onClick = { confirmRestore = version }, enabled = !busy && !state.savingNotes) {
                                Text(stringResource(R.string.home_restore), color = MaterialTheme.colorScheme.primary)
                            }
                            TextButton(onClick = { confirmDelete = version }, enabled = !busy && !state.savingNotes, modifier = Modifier.testTag("backup-delete")) {
                                Text(stringResource(R.string.home_delete), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                PreferenceGroup(stringResource(R.string.backup_group_file)) {
                    FolioListRow(
                        title = stringResource(R.string.home_export_library),
                        leadingContent = { PreferenceIcon(Lucide.Download) },
                        onClick = { if (!busy && !state.savingNotes) onExportBackup() },
                        enabled = !busy && !state.savingNotes,
                        modifier = Modifier.testTag("backup-export-library"),
                        trailingContent = { HomeSymbol(Symbol.ChevronRight, Modifier.padding(end = 8.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    )
                    PreferenceDivider()
                    FolioListRow(
                        title = stringResource(R.string.backup_restore_from),
                        leadingContent = { PreferenceIcon(Lucide.FileInput) },
                        onClick = { if (!busy) onRestore() },
                        enabled = !busy,
                        modifier = Modifier.testTag("backup-restore"),
                        trailingContent = { HomeSymbol(Symbol.ChevronRight, Modifier.padding(end = 8.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    )
                }
            }
        }
    }
}

/**
 * The top of the screen answers "are my notes backed up?": a state chip, the last backup underneath,
 * any problem in an error surface, and Back up now.
 */
@Composable
private fun BackupStatusPanel(state: BackupSettingsUi, busy: Boolean, onBackUpNow: () -> Unit) {
    val label = stringResource(when {
        state.choosingFolder -> R.string.backup_state_setting_up; state.running -> R.string.backup_state_running
        state.error != null -> R.string.backup_state_attention; state.enabled -> R.string.backup_state_on; else -> R.string.backup_state_off
    })
    val attention = state.error != null
    val active = state.enabled || busy
    val chipContainer = when {
        attention -> MaterialTheme.colorScheme.errorContainer
        active -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val chipContent = when {
        attention -> MaterialTheme.colorScheme.onErrorContainer
        active -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val dot = when {
        attention -> MaterialTheme.colorScheme.error
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
    FolioPageSurface(Modifier.padding(top = 20.dp).fillMaxWidth(), shape = FolioShapes.PageCornerLarge,
        color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 520.dp
                val text = @Composable {
                    Column {
                        Surface(shape = CircleShape, color = chipContainer) {
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
                                Text(label, style = MaterialTheme.typography.labelLarge, color = chipContent)
                            }
                        }
                        if (state.status.isNotEmpty()) Text(state.status, Modifier.padding(top = 10.dp).testTag("backup-last-success"),
                            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        state.lastFile?.let { Text(it, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.MiddleEllipsis) }
                        if (state.savingNotes) Text(stringResource(R.string.backup_saving_notes), Modifier.padding(top = 2.dp),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                val button = @Composable { modifier: Modifier ->
                    FolioButton(text = stringResource(if (state.running) R.string.backup_state_running else R.string.backup_now),
                        onClick = onBackUpNow, enabled = state.enabled && !busy && !state.savingNotes, loading = state.running,
                        leadingIcon = Lucide.ArchiveRestore, modifier = modifier.heightIn(min = 48.dp).testTag("backup-now"))
                }
                if (wide) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(Modifier.weight(1f)) { text() }
                    button(Modifier)
                } else Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { text(); button(Modifier.fillMaxWidth()) }
            }
            state.error?.let { error ->
                Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.errorContainer)
                    .padding(14.dp).testTag("backup-error"), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LucideGlyph(Lucide.Info, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onErrorContainer)
                    Text(error, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall, lineHeight = 19.sp)
                }
            }
        }
    }
}
