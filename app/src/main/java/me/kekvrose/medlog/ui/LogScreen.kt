package me.kekvrose.medlog.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.kekvrose.medlog.R
import me.kekvrose.medlog.data.Case
import java.util.UUID

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
    ExperimentalFoundationApi::class,
)
@Composable
fun LogScreen(
    viewModel: CaseViewModel,
    onAddCase: () -> Unit,
    onEditCase: (UUID) -> Unit,
) {
    val cases by viewModel.cases.collectAsState()
    val tagCounts by viewModel.tagCounts.collectAsState()
    val activeFilter by viewModel.activeTagFilter.collectAsState()

    var caseToDelete by remember { mutableStateOf<Case?>(null) }
    var showTagMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_name)) },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (activeFilter != null) {
                            FilterChip(
                                selected = true,
                                onClick = { viewModel.setTagFilter(null) },
                                label = { Text("#$activeFilter") },
                                trailingIcon = {
                                    Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.tag_clear_filter))
                                },
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        } else {
                            TextButton(onClick = { showTagMenu = true }) {
                                Text(stringResource(R.string.filter))
                            }
                            DropdownMenu(
                                expanded = showTagMenu,
                                onDismissRequest = { showTagMenu = false }
                            ) {
                                tagCounts.forEach { tc ->
                                    DropdownMenuItem(
                                        text = { Text("#${tc.tag}  (${tc.count})") },
                                        onClick = {
                                            viewModel.setTagFilter(tc.tag)
                                            showTagMenu = false
                                        }
                                    )
                                }
                                if (tagCounts.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.no_tags_yet)) },
                                        onClick = { showTagMenu = false }
                                    )
                                }
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddCase) {
                Icon(Icons.Default.Add, contentDescription = "Add case")
            }
        }
    ) { innerPadding ->
        if (cases.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No cases yet", style = MaterialTheme.typography.bodyLarge)
                Text("Tap + to log your first case", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = innerPadding.calculateBottomPadding() + 80.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cases, key = { it.id.toString() }) { case ->
                    var showMenu by remember { mutableStateOf(false) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { onEditCase(case.id) },
                                onLongClick = { showMenu = true }
                            ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = case.date.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = case.diagnosis.ifBlank { "No diagnosis" },
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (case.surgery.isNotBlank()) {
                                Text(
                                    text = case.surgery,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (case.tags.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    case.tags.forEach { tag ->
                                        SuggestionChip(
                                            onClick = { viewModel.setTagFilter(tag) },
                                            label = { Text("#$tag") }
                                        )
                                    }
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Edit") },
                                onClick = {
                                    showMenu = false
                                    onEditCase(case.id)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    showMenu = false
                                    caseToDelete = case
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    caseToDelete?.let { case ->
        AlertDialog(
            onDismissRequest = { caseToDelete = null },
            title = { Text("Delete case?") },
            text = {
                Text("\"${case.diagnosis.ifBlank { "this case" }}\" will be permanently deleted.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCase(case)
                    caseToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { caseToDelete = null }) { Text("Cancel") }
            }
        )
    }
}
