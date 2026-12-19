package me.kekvrose.medlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.kekvrose.medlog.data.Case
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditCaseScreen(
    caseId: UUID?,           // null = new case
    viewModel: CaseViewModel,
    onNavigateBack: () -> Unit,
) {
    // Form state
    var date by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var diagnosis by rememberSaveable { mutableStateOf("") }
    var surgery by rememberSaveable { mutableStateOf("") }
    var anaesthesia by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("") }
    var anaesthesiologist by rememberSaveable { mutableStateOf("") }
    var events by rememberSaveable { mutableStateOf("") }
    var remarks by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf(listOf<String>()) }
    var tagInput by rememberSaveable { mutableStateOf("") }
    var existingId by rememberSaveable { mutableStateOf<String?>(null) }
    var createdAt by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }

    var showDatePicker by remember { mutableStateOf(false) }

    // Load existing case
    LaunchedEffect(caseId) {
        if (caseId != null) {
            viewModel.getCaseById(caseId)?.let { c ->
                date = c.date
                diagnosis = c.diagnosis
                surgery = c.surgery
                anaesthesia = c.anaesthesia
                role = c.role
                anaesthesiologist = c.anaesthesiologist
                events = c.events
                remarks = c.remarks
                tags = c.tags
                existingId = c.id.toString()
                createdAt = c.createdAt
            }
        }
    }

    val title = if (caseId == null) "New Case" else "Edit Case"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val id = existingId?.let { UUID.fromString(it) } ?: UUID.randomUUID()
                            viewModel.saveCase(
                                Case(
                                    id = id,
                                    date = date,
                                    diagnosis = diagnosis,
                                    surgery = surgery,
                                    anaesthesia = anaesthesia,
                                    role = role,
                                    anaesthesiologist = anaesthesiologist,
                                    events = events,
                                    remarks = remarks,
                                    tags = tags,
                                    createdAt = createdAt,
                                    updatedAt = System.currentTimeMillis(),
                                )
                            )
                            onNavigateBack()
                        }
                    ) { Text("Save") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Date
            OutlinedTextField(
                value = date.toString(),
                onValueChange = {},
                label = { Text("Date") },
                readOnly = true,
                trailingIcon = {
                    TextButton(onClick = { showDatePicker = true }) { Text("Change") }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = diagnosis, onValueChange = { diagnosis = it },
                label = { Text("Diagnosis") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = surgery, onValueChange = { surgery = it },
                label = { Text("Surgery") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = anaesthesia, onValueChange = { anaesthesia = it },
                label = { Text("Anaesthesia given") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = role, onValueChange = { role = it },
                label = { Text("Role") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = anaesthesiologist, onValueChange = { anaesthesiologist = it },
                label = { Text("Anaesthesiologist") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = events, onValueChange = { events = it },
                label = { Text("Any events") }, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = remarks, onValueChange = { remarks = it },
                label = { Text("Remarks") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // Tags
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it.trimStart('#') },
                    label = { Text("Add tag") },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val t = tagInput.trim()
                        if (t.isNotEmpty() && !tags.contains(t)) {
                            tags = tags + t
                        }
                        tagInput = ""
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) { Text("Add") }
            }

            if (tags.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    tags.forEach { tag ->
                        FilterChip(
                            selected = false,
                            onClick = { tags = tags - tag },
                            label = { Text("#$tag") },
                            trailingIcon = {
                                Icon(Icons.Default.Clear, contentDescription = "Remove tag")
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = date
                .atStartOfDay(ZoneId.of("UTC"))
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
