package me.kekvrose.medlog.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import me.kekvrose.medlog.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    lastBackupTimestamp: String? = null,
    onBackupNow: () -> Unit = {},
    onRestore: () -> Unit = {},
    /** Runs the export; returns the saved file name on success, throws on failure. */
    onExportJson: (suspend () -> String)? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var exportInProgress by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Export ──────────────────────────────────────────────────────────
            SettingsSectionHeader(stringResource(R.string.export_category_name))

            ListItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !exportInProgress && onExportJson != null) {
                        scope.launch {
                            exportInProgress = true
                            try {
                                val fileName = onExportJson!!()
                                snackbarHostState.showSnackbar(
                                    message = "Saved to Downloads: $fileName"
                                )
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar(
                                    message = "Export failed: ${e.message}"
                                )
                            } finally {
                                exportInProgress = false
                            }
                        }
                    },
                leadingContent = {
                    Icon(Icons.Default.Download, contentDescription = null)
                },
                supportingContent = {
                    Text(
                        text = if (exportInProgress)
                            stringResource(R.string.export_json_in_progress)
                        else
                            stringResource(R.string.export_json_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            ) {
                Text(stringResource(R.string.export_json_title))
            }

            Spacer(Modifier.height(24.dp))

            // ── Backup & Restore ─────────────────────────────────────────────────
            SettingsSectionHeader(stringResource(R.string.backup_category_name))

            ListItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onBackupNow),
                trailingContent = {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                },
                supportingContent = {
                    Text(
                        text = if (lastBackupTimestamp != null) stringResource(
                            R.string.last_backup,
                            lastBackupTimestamp
                        )
                               else stringResource(R.string.never_backed_up),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            ) {
                Text(stringResource(R.string.back_up_now))
            }

            HorizontalDivider(modifier = Modifier.padding(start = 16.dp))

            ListItem(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onRestore),
                trailingContent = {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                },
                supportingContent = {
                    Text(
                        stringResource(R.string.restore_text_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            ) {
                Text(stringResource(R.string.restore_from_backup))
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(lastBackupTimestamp = "19 Dec 2026, 23:10")
}
