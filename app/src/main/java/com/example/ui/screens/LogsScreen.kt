package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.DefectTags
import com.example.data.db.RepairStatuses
import com.example.domain.TomlovCatalog
import com.example.ui.components.formatShortDate
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BenchObsidian
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.DiagnosticCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OptimalEmerald
import com.example.ui.theme.PrecisionAmber
import com.example.ui.theme.SteelDeck
import com.example.viewmodel.LogsUiState
import java.io.File

@Composable
fun LogsScreen(
    state: LogsUiState,
    onSearchChange: (String) -> Unit,
    onToggleStatusFilter: (String) -> Unit,
    onToggleDefectFilter: (String) -> Unit,
    onCreateLog: (
        ticketCode: String,
        customer: String,
        phoneModel: String,
        microscope: String,
        connection: String,
        lens: String,
        defects: List<String>,
        notes: String
    ) -> Unit,
    onOpenLog: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BenchObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(top = 14.dp)
        ) {
            // Header + Search
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Repair Logs",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${state.logs.size} local tickets · zero cloud sync",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("logs_search_input"),
                    placeholder = { Text("Search ticket, phone model, customer...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = DiagnosticCyan
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DiagnosticCyan,
                        unfocusedBorderColor = HairlineBorder,
                        focusedContainerColor = CarbonSlate,
                        unfocusedContainerColor = CarbonSlate
                    )
                )

                // Status & Defect Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RepairStatuses.all.forEach { status ->
                        val selected = state.selectedStatusFilter == status
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleStatusFilter(status) },
                            label = { Text(status) },
                            modifier = Modifier.height(48.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberContainer,
                                selectedLabelColor = PrecisionAmber,
                                containerColor = CarbonSlate,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBorder,
                                selectedBorderColor = PrecisionAmber
                            )
                        )
                    }
                    DefectTags.all.forEach { tag ->
                        val selected = state.selectedDefectFilter == tag
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleDefectFilter(tag) },
                            label = { Text(tag) },
                            modifier = Modifier.height(48.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanContainer,
                                selectedLabelColor = DiagnosticCyan,
                                containerColor = CarbonSlate,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBorder,
                                selectedBorderColor = DiagnosticCyan
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            val displayed = state.filteredLogs
            if (displayed.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pcb_empty_1797972748418),
                            contentDescription = "Minimal smartphone circuit board illustration",
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = if (state.logs.isEmpty()) "No Inspection Logs Yet" else "No Matching Repair Logs",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.logs.isEmpty()) {
                                "Create a local ticket or capture from the Viewer to document corrosion, torn pads, and jumper wires."
                            } else {
                                "Try clearing your search query or active filter chips."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.logs.isEmpty()) {
                            Button(
                                onClick = { showCreateDialog = true },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("logs_create_first_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PrecisionAmber,
                                    contentColor = BenchObsidian
                                )
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Create First Log")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayed, key = { it.id }) { log ->
                        val photoCount = state.photoCountsByLog[log.id] ?: 0
                        val coverPath = state.coverPathByLog[log.id].orEmpty()
                        val statusColor = when (log.status) {
                            RepairStatuses.REPAIRED -> OptimalEmerald
                            RepairStatuses.DOCUMENTED -> DiagnosticCyan
                            else -> PrecisionAmber
                        }
                        val statusBg = when (log.status) {
                            RepairStatuses.REPAIRED -> EmeraldContainer
                            RepairStatuses.DOCUMENTED -> CyanContainer
                            else -> AmberContainer
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenLog(log.id) }
                                .testTag("log_item_${log.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = CarbonSlate,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Cover Thumbnail
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SteelDeck),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (coverPath.isNotBlank() && File(coverPath).exists()) {
                                        AsyncImage(
                                            model = File(coverPath),
                                            contentDescription = "Inspection photo thumbnail for ${log.ticketCode}",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.PhotoCamera,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = log.ticketCode,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DiagnosticCyan
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = statusBg
                                        ) {
                                            Text(
                                                text = log.status.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = statusColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = log.phoneModel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${log.microscopeModel} · ${log.lensUsed} · $photoCount photo${if (photoCount == 1) "" else "s"} · ${formatShortDate(log.updatedAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (log.defectTags.isNotEmpty()) {
                                        Text(
                                            text = log.defectTags.joinToString(" · "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PrecisionAmber,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("logs_fab_create"),
            containerColor = PrecisionAmber,
            contentColor = BenchObsidian
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "New repair log"
            )
        }
    }

    if (showCreateDialog) {
        CreateRepairLogDialog(
            suggestedTicket = "SB-${1001 + state.logs.size}",
            onDismiss = { showCreateDialog = false },
            onSave = { ticket, customer, phone, scope, conn, lens, defects, notes ->
                showCreateDialog = false
                onCreateLog(ticket, customer, phone, scope, conn, lens, defects, notes)
            }
        )
    }
}

@Composable
private fun CreateRepairLogDialog(
    suggestedTicket: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, List<String>, String) -> Unit
) {
    var ticket by remember { mutableStateOf(suggestedTicket) }
    var customer by remember { mutableStateOf("") }
    var phoneModel by remember { mutableStateOf("") }
    var selectedScope by remember { mutableStateOf("DM602 Flex") }
    var selectedLens by remember { mutableStateOf("Lens L") }
    var notes by remember { mutableStateOf("") }
    val selectedDefects = remember { mutableStateListOf("Corrosion") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSlate,
        title = {
            Text(
                text = "New Inspection Log",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = ticket,
                    onValueChange = { ticket = it },
                    label = { Text("Ticket Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phoneModel,
                    onValueChange = { phoneModel = it },
                    label = { Text("Phone / Board Model") },
                    placeholder = { Text("e.g., iPhone 14 Logic Board, S23 Ultra") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_log_phone_input")
                )
                OutlinedTextField(
                    value = customer,
                    onValueChange = { customer = it },
                    label = { Text("Customer Name (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Microscope",
                    style = MaterialTheme.typography.labelSmall,
                    color = DiagnosticCyan
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TomlovCatalog.scopes.forEach { scope ->
                        FilterChip(
                            selected = selectedScope == scope.name,
                            onClick = { selectedScope = scope.name },
                            label = { Text(scope.name) }
                        )
                    }
                }

                Text(
                    text = "Lens Used",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrecisionAmber
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Lens L", "Lens A", "Lens D").forEach { lens ->
                        FilterChip(
                            selected = selectedLens == lens,
                            onClick = { selectedLens = lens },
                            label = { Text(lens) }
                        )
                    }
                }

                Text(
                    text = "Defect Tags",
                    style = MaterialTheme.typography.labelSmall,
                    color = OptimalEmerald
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefectTags.all.forEach { tag ->
                        val active = selectedDefects.contains(tag)
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) selectedDefects.remove(tag) else selectedDefects.add(tag)
                            },
                            label = { Text(tag) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Diagnostic Notes") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ticket,
                        customer,
                        phoneModel,
                        selectedScope,
                        "Direct USB UVC",
                        selectedLens,
                        selectedDefects.toList(),
                        notes
                    )
                },
                modifier = Modifier.testTag("new_log_save_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrecisionAmber,
                    contentColor = BenchObsidian
                )
            ) {
                Text("Create Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
