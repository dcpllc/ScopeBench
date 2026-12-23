package com.example.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AnnotationCodec
import com.example.data.db.InspectionPhotoEntity
import com.example.data.db.PhotoAnnotation
import com.example.data.db.PhotoSources
import com.example.data.db.RepairLogEntity
import com.example.data.db.RepairStatuses
import com.example.data.preferences.BenchPreferences
import com.example.data.repository.RepairLogRepository
import com.example.data.storage.PhotoStorageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LogsUiState(
    val logs: List<RepairLogEntity> = emptyList(),
    val photoCountsByLog: Map<Long, Int> = emptyMap(),
    val coverPathByLog: Map<Long, String> = emptyMap(),
    val searchQuery: String = "",
    val selectedStatusFilter: String? = null,
    val selectedDefectFilter: String? = null,
    val defaultMicroscope: String = "DM602 Flex",
    val defaultConnection: String = "Direct USB UVC",
    val defaultLens: String = "Lens L"
) {
    val filteredLogs: List<RepairLogEntity>
        get() = logs.filter { log ->
            val matchesQuery = searchQuery.isBlank() ||
                log.ticketCode.contains(searchQuery, ignoreCase = true) ||
                log.phoneModel.contains(searchQuery, ignoreCase = true) ||
                log.customerName.contains(searchQuery, ignoreCase = true) ||
                log.notes.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatusFilter == null || log.status == selectedStatusFilter
            val matchesDefect = selectedDefectFilter == null || log.defectTags.contains(selectedDefectFilter)
            matchesQuery && matchesStatus && matchesDefect
        }
}

class LogsViewModel(
    private val repairLogRepository: RepairLogRepository,
    private val photoStorageManager: PhotoStorageManager,
    private val benchPreferences: BenchPreferences
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val statusFilter = MutableStateFlow<String?>(null)
    private val defectFilter = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LogsUiState> = combine(
        repairLogRepository.allLogs,
        repairLogRepository.allPhotos,
        searchQuery,
        statusFilter,
        defectFilter
    ) { logs, photos, query, status, defect ->
        val counts = photos.groupingBy { it.logId }.eachCount()
        val covers = photos.groupBy { it.logId }.mapValues { (_, list) ->
            list.firstOrNull()?.displayPath ?: ""
        }
        LogsUiState(
            logs = logs,
            photoCountsByLog = counts,
            coverPathByLog = covers,
            searchQuery = query,
            selectedStatusFilter = status,
            selectedDefectFilter = defect
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LogsUiState()
    )

    fun observeLog(logId: Long): Flow<RepairLogEntity?> = repairLogRepository.observeLog(logId)
    fun observePhotosForLog(logId: Long): Flow<List<InspectionPhotoEntity>> =
        repairLogRepository.observePhotosForLog(logId)
    fun observePhoto(photoId: Long): Flow<InspectionPhotoEntity?> =
        repairLogRepository.observePhoto(photoId)

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setStatusFilter(status: String?) {
        statusFilter.value = if (statusFilter.value == status) null else status
    }

    fun setDefectFilter(defect: String?) {
        defectFilter.value = if (defectFilter.value == defect) null else defect
    }

    fun createLog(
        ticketCode: String,
        customerName: String,
        phoneModel: String,
        microscopeModel: String,
        connectionMode: String,
        lensUsed: String,
        defectTags: List<String>,
        notes: String,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val prefs = benchPreferences.prefsFlow.first()
            val generatedTicket = ticketCode.trim().ifBlank {
                "SB-${1001 + uiState.value.logs.size}"
            }
            val id = repairLogRepository.createLog(
                RepairLogEntity(
                    ticketCode = generatedTicket,
                    customerName = customerName.trim(),
                    phoneModel = phoneModel.trim().ifBlank { "Smartphone Board" },
                    microscopeModel = microscopeModel.ifBlank { prefs.defaultMicroscope },
                    connectionMode = connectionMode.ifBlank { prefs.defaultConnection },
                    lensUsed = lensUsed.ifBlank { prefs.defaultLens },
                    defectTagsCsv = defectTags.joinToString(", "),
                    status = RepairStatuses.OPEN,
                    notes = notes.trim()
                )
            )
            onCreated(id)
        }
    }

    fun updateLog(log: RepairLogEntity) {
        viewModelScope.launch {
            repairLogRepository.updateLog(log)
        }
    }

    fun deleteLog(logId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            val photos = repairLogRepository.observePhotosForLog(logId).first()
            photos.forEach { photoStorageManager.deleteFileQuietly(it.originalPath) }
            photos.forEach { photoStorageManager.deleteFileQuietly(it.annotatedPath) }
            repairLogRepository.deleteLog(logId)
            onDeleted()
        }
    }

    fun importPhotoIntoLog(logId: Long, uri: Uri, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val path = photoStorageManager.copyFromUri(uri)
            if (path == null) {
                onResult(false)
                return@launch
            }
            repairLogRepository.addPhoto(
                InspectionPhotoEntity(
                    logId = logId,
                    originalPath = path,
                    caption = "Imported inspection image",
                    sourceType = PhotoSources.IMPORTED
                )
            )
            onResult(true)
        }
    }

    fun deletePhoto(photo: InspectionPhotoEntity) {
        viewModelScope.launch {
            repairLogRepository.deletePhoto(photo)
        }
    }

    fun saveAnnotations(
        photo: InspectionPhotoEntity,
        annotations: List<PhotoAnnotation>,
        caption: String,
        onSaved: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val encoded = AnnotationCodec.encode(annotations)
            val flattenedPath = if (annotations.isNotEmpty()) {
                photoStorageManager.saveFlattenedAnnotation(photo.originalPath, annotations)
            } else {
                photoStorageManager.deleteFileQuietly(photo.annotatedPath)
                null
            }
            if (flattenedPath != null && flattenedPath != photo.annotatedPath) {
                photoStorageManager.deleteFileQuietly(photo.annotatedPath)
            }
            repairLogRepository.updatePhoto(
                photo.copy(
                    annotationsJson = encoded,
                    annotatedPath = flattenedPath,
                    caption = caption.trim()
                )
            )
            onSaved(true)
        }
    }
}
