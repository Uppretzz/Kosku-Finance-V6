package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.example.data.backup.BackupPreview
import com.example.data.local.entity.BackupMetadataEntity
import com.example.data.preferences.BackupPreferences
import com.example.ui.components.AnimatedGlassModalHost
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassIconButton
import com.example.ui.components.SelectableGlassChip
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.util.Formatters

@Composable
fun BackupRestoreScreen(
    backupPrefs: BackupPreferences,
    history: List<BackupMetadataEntity>,
    isBusy: Boolean,
    pendingRestorePreview: BackupPreview?,
    onBack: () -> Unit,
    onDirectorySelected: (android.net.Uri, String) -> Unit,
    onToggleAutoBackup: (Boolean) -> Unit,
    onSetRetention: (Int) -> Unit,
    onSetScheduleHours: (Int) -> Unit,
    onBackupNow: () -> Unit,
    onExportBackupUri: (android.net.Uri) -> Unit,
    onSelectRestoreUri: (android.net.Uri) -> Unit,
    onConfirmRestore: () -> Unit,
    onDismissRestore: () -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current
    val context = LocalContext.current

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
            val label = DocumentFile.fromTreeUri(context, uri)?.name ?: uri.lastPathSegment ?: "Folder"
            onDirectorySelected(uri, label)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) onExportBackupUri(uri)
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onSelectRestoreUri(uri)
    }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassAppBar(
            title = strings.backupTitle,
            subtitle = strings.backupSubtitle,
            navigationIcon = {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.closeButton,
                    testTag = "backup_back_button",
                )
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Status / Error Banner
            if (backupPrefs.lastBackupError != null) {
                item {
                    GlassCard(testTag = "backup_error_card") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.expense)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(backupPrefs.lastBackupStatus, style = MaterialTheme.typography.titleMedium, color = colors.expense)
                                Text(backupPrefs.lastBackupError, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            GlassButton(onClick = { folderPicker.launch(null) }, isPrimary = false, modifier = Modifier.weight(1f)) {
                                Text(strings.reselectFolderButton)
                            }
                            GlassButton(onClick = onBackupNow, isPrimary = true, modifier = Modifier.weight(1f)) {
                                Text(strings.retryButton)
                            }
                        }
                    }
                }
            }

            // Automatic Backup Card
            item {
                GlassCard(testTag = "auto_backup_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.automaticBackup, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = strings.autoBackupDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                            )
                        }
                        Switch(
                            checked = backupPrefs.autoBackupEnabled,
                            onCheckedChange = onToggleAutoBackup,
                            modifier = Modifier.testTag("auto_backup_switch"),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("${strings.backupDirectoryLabel}: ${backupPrefs.backupDirectoryLabel}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${strings.lastBackupLabel}: ${backupPrefs.lastBackupMillis?.let { Formatters.formatDateTime(it, appearance.language) } ?: strings.notSet} • ${backupPrefs.lastBackupStatus}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassButton(
                        onClick = { folderPicker.launch(null) },
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "choose_backup_folder_button",
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.chooseBackupLocation)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("${strings.retainVersionsLabel}: ${backupPrefs.retentionCount}", style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 5, 10, 15).forEach { count ->
                            SelectableGlassChip(
                                label = "$count",
                                selected = backupPrefs.retentionCount == count,
                                onClick = { onSetRetention(count) },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(strings.periodicScheduleLabel, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15 to "15h", 24 to "1d", 72 to "3d", 168 to "7d").forEach { (hrs, lbl) ->
                            SelectableGlassChip(
                                label = lbl,
                                selected = backupPrefs.scheduleIntervalHours == hrs,
                                onClick = { onSetScheduleHours(hrs) },
                            )
                        }
                    }
                }
            }

            // Manual Backup & Export Card
            item {
                GlassCard(testTag = "manual_backup_card") {
                    Text(strings.manualBackupExport, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.manualBackupDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (isBusy) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        GlassButton(
                            onClick = onBackupNow,
                            enabled = !isBusy,
                            isPrimary = true,
                            modifier = Modifier.weight(1f),
                            testTag = "backup_now_button",
                        ) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.backupNow)
                        }
                        GlassButton(
                            onClick = { exportLauncher.launch("kosku_backup_${System.currentTimeMillis()}.json") },
                            enabled = !isBusy,
                            isPrimary = false,
                            modifier = Modifier.weight(1f),
                            testTag = "export_backup_button",
                        ) {
                            Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.exportFile)
                        }
                    }
                }
            }

            // Restore Card
            item {
                GlassCard(testTag = "restore_backup_card") {
                    Text(strings.restoreFromBackup, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.restoreDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GlassButton(
                        onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                        enabled = !isBusy,
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "select_restore_file_button",
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.selectBackupFile)
                    }
                }
            }

            // Backup History
            if (history.isNotEmpty()) {
                item {
                    Text(strings.backupActivityLog, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                }
                items(history, key = { it.id }) { entry ->
                    GlassCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = if (entry.isAutoBackup) "Auto • ${entry.fileName}" else "Manual • ${entry.fileName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = entry.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (entry.status == "SUCCESS") colors.income else colors.expense,
                            )
                        }
                        Text(
                            text = "${Formatters.formatDateTime(entry.timestampMillis, appearance.language)} • ${entry.message}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText,
                        )
                    }
                }
            }
        }
    }

    AnimatedGlassModalHost(targetState = pendingRestorePreview) { preview, visible, onExitFinished ->
        GlassDialog(
            visible = visible,
            onDismissRequest = onDismissRestore,
            onExitFinished = onExitFinished,
            title = strings.confirmRestoreTitle,
        ) {
            Text(
                text = "${preview.format} (v${preview.schemaVersion}) • ${Formatters.formatDateTime(preview.createdAtMillis, appearance.language)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• ${strings.walletLabel}: ${preview.walletCount}\n• ${strings.transactionsTitle}: ${preview.transactionCount}\n• ${strings.categoryLabel}: ${preview.categoryCount}\n• ${strings.budgetsTitle}: ${preview.budgetCount}\n• ${strings.savingsGoalsTitle}: ${preview.goalCount}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                GlassButton(onClick = onDismissRestore, isPrimary = false, modifier = Modifier.weight(1f)) {
                    Text(strings.cancelButton)
                }
                GlassButton(
                    onClick = onConfirmRestore,
                    isPrimary = true,
                    modifier = Modifier.weight(1f),
                    testTag = "confirm_restore_button",
                ) {
                    Text(strings.restoreNowButton)
                }
            }
        }
    }
}
