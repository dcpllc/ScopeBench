package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.db.DefectTags
import com.example.data.db.InspectionPhotoEntity
import com.example.data.db.RepairLogEntity
import com.example.data.db.RepairStatuses
import com.example.data.storage.PhotoStorageManager
import com.example.hardware.ExternalIntentHelper
import com.example.ui.components.BenchCard
import com.example.ui.components.SpecPill
import com.example.ui.components.formatShortDate
import com.example.ui.theme.BenchObsidian
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.DiagnosticCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OptimalEmerald
import com.example.ui.theme.PrecisionAmber
import com.example.ui.theme.RestrictedCoral
import com.example.ui.theme.SteelDeck
import java.io.File

@Composable
fun LogDetailScreen(
    log: RepairLogEntity?,
    photos: List<InspectionPhotoEntity>,
    storageManager: PhotoStorageManager,
    onBack: () -> Unit,
    onUpdateLog: (RepairLogEntity) -> Unit,
    onDeleteLog: () -> Unit,
    onImportPhoto: (Uri) -> Unit,
    onOpenViewerForLog: (Long) -> Unit,
    onOpenPhotoAnnotator: (Long) -> Unit,
    onDeletePhoto: (InspectionPhotoEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var editableNotes by remember(log?.id) { mutableStateOf(log?.notes.orEmpty()) }

    LaunchedEffect(log?.notes) {
        if (log != null && editableNotes.isEmpty() && log.notes.isNotEmpty()) {
            editableNotes = log.notes
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportPhoto(uri)
    }

    if (log == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(BenchObsidian),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Repair log not found",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BenchObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("log_detail_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to repair logs",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column {
                            Text(
                                text = log.ticketCode,
                                style = MaterialTheme.typography.labelMedium,
                                color = DiagnosticCyan
                            )
                            Text(
                                text = log.phoneModel,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = {
                                ExternalIntentHelper.shareCustomerReport(
                                    context,
                                    log.copy(notes = editableNotes),
                                    photos,
                                    storageManager
                                )
                            },
                            modifier = Modifier.testTag("log_detail_share_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Export customer report",
                                tint = PrecisionAmber
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("log_detail_delete_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete repair log",
                                tint = RestrictedCoral
                            )
                        }
                    }
                }
            }

            // Metadata & Status Selector
            item {
                BenchCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpecPill(
                            label = "Microscope",
                            value = log.microscopeModel,
                            accent = DiagnosticCyan,
                            modifier = Modifier.weight(1f)
                        )
                        SpecPill(
                            label = "Lens",
                            value = log.lensUsed,
                            accent = PrecisionAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RepairStatuses.all.forEach { status ->
                            FilterChip(
                                selected = log.status == status,
                                onClick = { onUpdateLog(log.copy(status = status)) },
                                label = { Text(status) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Defect Tags",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DefectTags.all.forEach { tag ->
                            val active = log.defectTags.contains(tag)
                            FilterChip(
                                selected = active,
                                onClick = {
                                    val updated = log.defectTags.toMutableList()
                                    if (active) updated.remove(tag) else updated.add(tag)
                                    onUpdateLog(log.copy(defectTagsCsv = updated.joinToString(", ")))
                                },
                                label = { Text(tag) },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    if (log.customerName.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Customer: ${log.customerName} · Updated ${formatShortDate(log.updatedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Photos Section
            item {
                BenchCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Inspection Photos (${photos.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onOpenViewerForLog(log.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrecisionAmber,
                                contentColor = BenchObsidian
                            )
                        ) {
                            Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Capture")
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, DiagnosticCyan.copy(alpha = 0.6f))
                        ) {
                            Icon(
                                Icons.Outlined.PhotoLibrary,
                                contentDescription = null,
                                tint = DiagnosticCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Import", color = DiagnosticCyan)
                        }
                    }

                    if (photos.isEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "No photos linked yet. Capture directly from the Viewer or import from your gallery / Micro-SD card.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            photos.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { photo ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onOpenPhotoAnnotator(photo.id) }
                                                .testTag("photo_card_${photo.id}"),
                                            shape = RoundedCornerShape(12.dp),
                                            color = SteelDeck,
                                            border = BorderStroke(
                                                1.dp,
                                                if (!photo.annotatedPath.isNullOrBlank()) OptimalEmerald else HairlineBorder
                                            )
                                        ) {
                                            Column {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(4f / 3f)
                                                ) {
                                                    AsyncImage(
                                                        model = File(photo.displayPath),
                                                        contentDescription = photo.caption.ifBlank { "Inspection photo" },
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    if (!photo.annotatedPath.isNullOrBlank()) {
                                                        Surface(
                                                            modifier = Modifier
                                                                .align(Alignment.TopStart)
                                                                .padding(6.dp),
                                                            shape = RoundedCornerShape(6.dp),
                                                            color = CarbonSlate.copy(alpha = 0.88f)
                                                        ) {
                                                            Text(
                                                                text = "ANNOTATED",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = OptimalEmerald,
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Edit,
                                                            contentDescription = null,
                                                            tint = DiagnosticCyan,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = "Annotate",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = DiagnosticCyan
                                                        )
                                                    }
                                                    IconButton(onClick = { onDeletePhoto(photo) }) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.DeleteOutline,
                                                            contentDescription = "Delete photo",
                                                            tint = RestrictedCoral,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (rowItems.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Technician Notes
            item {
                BenchCard {
                    Text(
                        text = "Technician Diagnostic Notes",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editableNotes,
                        onValueChange = { editableNotes = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 8,
                        placeholder = { Text("Pad numbers, jumper wire routing, IC findings...") }
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onUpdateLog(log.copy(notes = editableNotes.trim())) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("log_detail_save_notes_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanContainer,
                            contentColor = DiagnosticCyan
                        )
                    ) {
                        Text("Save Notes")
                    }
                }
            }

            // Export Customer Report CTA
            item {
                Button(
                    onClick = {
                        ExternalIntentHelper.shareCustomerReport(
                            context,
                            log.copy(notes = editableNotes),
                            photos,
                            storageManager
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("log_detail_export_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrecisionAmber,
                        contentColor = BenchObsidian
                    )
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export Customer Report (${photos.size} photos)")
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CarbonSlate,
            title = { Text("Delete ${log.ticketCode}?") },
            text = { Text("This removes the local repair log and all ${photos.size} linked inspection photos from this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteLog()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RestrictedCoral, contentColor = BenchObsidian)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
