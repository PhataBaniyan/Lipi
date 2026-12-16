package com.allient.lipi.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.allient.lipi.FolioListRow
import com.allient.lipi.FolioTopAppBar
import com.allient.lipi.shared.R
import com.composables.icons.lucide.ArchiveRestore
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.Trash2

/**
 * The Settings destination: one hub of grouped rows for the screens that used to hang off the
 * library's sidebar (Preferences, Backup settings, Trash, About). Each row opens the existing
 * screen, which keeps its own back action; this hub is a top-level destination.
 */
@Composable
internal fun SettingsHub(
    trashRetentionDays: Int,
    appVersion: String,
    onOpenPreferences: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(HomeBackground).testTag("settings-screen")) {
        FolioTopAppBar(title = stringResource(R.string.nav_settings), large = true)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                PreferenceGroup(stringResource(R.string.prefs_group_library)) {
                    FolioListRow(
                        title = stringResource(R.string.prefs_title),
                        leadingContent = { PreferenceIcon(Lucide.Settings) },
                        onClick = onOpenPreferences,
                        modifier = Modifier.testTag("sidebar-preferences"),
                        trailingContent = { HomeSymbol(Symbol.ChevronRight, Modifier.padding(end = 8.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    )
                    PreferenceDivider()
                    FolioListRow(
                        title = stringResource(R.string.backup_settings_title),
                        supportingText = stringResource(R.string.prefs_backup_detail),
                        leadingContent = { PreferenceIcon(Lucide.ArchiveRestore) },
                        onClick = onOpenBackup,
                        modifier = Modifier.testTag("home-settings"),
                        trailingContent = { HomeSymbol(Symbol.ChevronRight, Modifier.padding(end = 8.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    )
                    PreferenceDivider()
                    FolioListRow(
                        title = stringResource(R.string.home_trash_title),
                        supportingText = retentionText(trashRetentionDays),
                        leadingContent = { PreferenceIcon(Lucide.Trash2) },
                        onClick = onOpenTrash,
                        modifier = Modifier.testTag("sidebar-trash-bin"),
                        trailingContent = { HomeSymbol(Symbol.ChevronRight, Modifier.padding(end = 8.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    )
                }
                PreferenceGroup(stringResource(R.string.about_title)) {
                    FolioListRow(
                        title = stringResource(R.string.about_title),
                        supportingText = stringResource(R.string.about_version, appVersion),
                        leadingContent = { PreferenceIcon(Lucide.Info) },
                        onClick = onOpenAbout,
                        modifier = Modifier.testTag("sidebar-about"),
                        trailingContent = { HomeSymbol(Symbol.ChevronRight, Modifier.padding(end = 8.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    )
                }
            }
        }
    }
}
