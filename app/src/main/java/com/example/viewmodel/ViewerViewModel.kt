package com.example.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.InspectionPhotoEntity
import com.example.data.db.PhotoSources
import com.example.data.db.RepairLogEntity
import com.example.data.db.RepairStatuses
import com.example.data.preferences.BenchPreferences
import com.example.data.preferences.BenchPrefs
import com.example.data.repository.RepairLogRepository
import com.example.data.storage.PhotoStorageManager
import com.example.hardware.HardwareStatus
import com.example.hardware.UsbHostMonitor
import com.mikimn.droiduvc.StreamFormat
import com.mikimn.droiduvc.StreamMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ViewerSourceMode(val label: String) {
    DIRECT_UVC("Direct UVC"),
    EXTERNAL_HAL("Ext. HAL"),
    REAR_MACRO("Rear Macro")
}

data class ViewerUiState(
    val hardware: HardwareStatus = HardwareStatus(),
    val prefs: BenchPrefs = BenchPrefs(),
    val logs: List<RepairLogEntity> = emptyList(),
    val activeLogId: Long? = null,
    val sourceMode: ViewerSourceMode = ViewerSourceMode.DIRECT_UVC,
    val userLockedSource: Boolean = false,
    val selectedUvcMode: StreamMode? = null,
    val activeStreamLabel: String? = null,
    val uvcError: String? = null,
    val uvcRetryNonce: Int = 0,
    val isFrozen: Boolean = false,
    val frozenBitmap: Bitmap? = null,
    val zoomRatio: Float = 1f,
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val showUsbSheet: Boolean = false,
    val showHudPanel: Boolean = false,
    val isSaving: Boolean = false,
    val lastCapturedPhotoId: Long? = null,
    val lastCapturedLogId: Long? = null,
    val statusBanner: String? = null
) {
    val activeLog: RepairLogEntity?
        get() = logs.firstOrNull { it.id == activeLogId } ?: logs.firstOrNull()
}

class ViewerViewModel(
    private val usbHostMonitor: UsbHostMonitor,
    private val benchPreferences: BenchPreferences,
    private val repairLogRepository: RepairLogRepository,
    private val photoStorageManager: PhotoStorageManager
) : ViewModel() {

    private val localState = MutableStateFlow(ViewerUiState())

    val uiState: StateFlow<ViewerUiState> = combine(
        localState,
        usbHostMonitor.status,
        benchPreferences.prefsFlow,
        repairLogRepository.allLogs
    ) { local, hw, prefs, logs ->
        val resolvedActiveId = local.activeLogId?.takeIf { id -> logs.any { it.id == id } }
            ?: logs.firstOrNull()?.id

        // Prefer Direct UVC when a USB video device is attached unless user locked another source
        val effectiveMode = if (!local.userLockedSource) {
            when {
                hw.uvcDevices.isNotEmpty() && hw.nativeUvcAbiSupported -> ViewerSourceMode.DIRECT_UVC
                hw.externalCameraDetected -> ViewerSourceMode.EXTERNAL_HAL
                hw.uvcDevices.isNotEmpty() -> ViewerSourceMode.DIRECT_UVC
                else -> local.sourceMode
            }
        } else {
            local.sourceMode
        }

        local.copy(
            hardware = hw,
            prefs = prefs,
            logs = logs,
            activeLogId = resolvedActiveId,
            sourceMode = effectiveMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ViewerUiState()
    )

    fun refreshHardware() {
        usbHostMonitor.scanDevices()
    }

    fun requestUsbPermission(deviceIndex: Int) {
        val device = uiState.value.hardware.connectedDevices.getOrNull(deviceIndex)?.rawDevice ?: return
        usbHostMonitor.requestUsbPermission(device)
    }

    fun requestPrimaryUvcPermission() {
        val device = uiState.value.hardware.primaryUvcDevice?.rawDevice ?: return
        usbHostMonitor.requestUsbPermission(device)
    }

    fun selectSourceMode(mode: ViewerSourceMode) {
        localState.value = localState.value.copy(
            sourceMode = mode,
            userLockedSource = true,
            isFrozen = false,
            frozenBitmap = null,
            uvcError = null,
            activeStreamLabel = null
        )
    }

    fun selectUvcPreset(width: Int, height: Int, fps: Int = 30) {
        val preset = "${width}×${height}"
        localState.value = localState.value.copy(
            selectedUvcMode = StreamMode(StreamFormat.MJPEG, width, height, fps),
            uvcError = null,
            uvcRetryNonce = localState.value.uvcRetryNonce + 1
        )
        viewModelScope.launch {
            benchPreferences.setResolutionPreset(preset)
        }
    }

    fun selectStreamModeDirect(mode: StreamMode) {
        localState.value = localState.value.copy(
            selectedUvcMode = mode,
            uvcError = null,
            uvcRetryNonce = localState.value.uvcRetryNonce + 1
        )
        viewModelScope.launch {
            benchPreferences.setResolutionPreset("${mode.width}×${mode.height}")
        }
    }

    fun retryUvcStream() {
        localState.value = localState.value.copy(
            uvcError = null,
            uvcRetryNonce = localState.value.uvcRetryNonce + 1
        )
        usbHostMonitor.scanDevices("Retrying USB UVC stream...")
    }

    fun updateUvcStreamState(activeMode: StreamMode?, error: Exception?) {
        val label = activeMode?.let { "${it.width}×${it.height} ${it.format.name} @${it.fps}fps" }
        val errText = error?.let { it.message ?: it.javaClass.simpleName }
        localState.value = localState.value.copy(
            activeStreamLabel = label,
            uvcError = errText
        )
    }

    fun setFrozenFrame(bitmap: Bitmap?) {
        val old = localState.value.frozenBitmap
        if (old != null && old != bitmap && !old.isRecycled) {
            old.recycle()
        }
        localState.value = localState.value.copy(
            isFrozen = bitmap != null,
            frozenBitmap = bitmap
        )
    }

    fun setZoom(zoom: Float) {
        localState.value = localState.value.copy(zoomRatio = zoom.coerceIn(1f, 6f))
    }

    fun rotate90() {
        val next = (localState.value.rotationDegrees + 90) % 360
        localState.value = localState.value.copy(rotationDegrees = next)
    }

    fun toggleFlipHorizontal() {
        localState.value = localState.value.copy(flipHorizontal = !localState.value.flipHorizontal)
    }

    fun toggleFlipVertical() {
        localState.value = localState.value.copy(flipVertical = !localState.value.flipVertical)
    }

    fun toggleCrosshair() {
        val next = !uiState.value.prefs.crosshairEnabled
        viewModelScope.launch { benchPreferences.setCrosshairEnabled(next) }
    }

    fun setCrosshairColor(index: Int) {
        viewModelScope.launch { benchPreferences.setCrosshairColor(index) }
    }

    fun setCrosshairThickness(thickness: Float) {
        viewModelScope.launch { benchPreferences.setCrosshairThickness(thickness) }
    }

    fun toggleGrid() {
        val next = !uiState.value.prefs.gridEnabled
        viewModelScope.launch { benchPreferences.setGridEnabled(next) }
    }

    fun setResolutionPreset(preset: String) {
        viewModelScope.launch { benchPreferences.setResolutionPreset(preset) }
        when (preset) {
            "640×480" -> selectUvcPreset(640, 480, 30)
            "1280×720" -> selectUvcPreset(1280, 720, 30)
            "1920×1080" -> selectUvcPreset(1920, 1080, 30)
        }
    }

    fun setShowUsbSheet(show: Boolean) {
        localState.value = localState.value.copy(showUsbSheet = show)
        if (show) usbHostMonitor.scanDevices()
    }

    fun setShowHudPanel(show: Boolean) {
        localState.value = localState.value.copy(showHudPanel = show)
    }

    fun selectActiveLog(logId: Long) {
        localState.value = localState.value.copy(activeLogId = logId)
    }

    fun clearBanner() {
        localState.value = localState.value.copy(statusBanner = null, lastCapturedPhotoId = null)
    }

    fun saveCapturedBitmap(bitmap: Bitmap, sourceMode: ViewerSourceMode) {
        viewModelScope.launch {
            localState.value = localState.value.copy(isSaving = true)
            val isExternal = sourceMode != ViewerSourceMode.REAR_MACRO
            val path = photoStorageManager.saveBitmap(
                bitmap,
                when (sourceMode) {
                    ViewerSourceMode.DIRECT_UVC -> "uvc"
                    ViewerSourceMode.EXTERNAL_HAL -> "hal"
                    ViewerSourceMode.REAR_MACRO -> "cam"
                }
            )
            val targetLogId = ensureTargetLogId()
            val photoId = repairLogRepository.addPhoto(
                InspectionPhotoEntity(
                    logId = targetLogId,
                    originalPath = path,
                    caption = "Captured via ${sourceMode.label} (${uiState.value.activeStreamLabel ?: uiState.value.prefs.resolutionPreset})",
                    sourceType = if (isExternal) PhotoSources.EXTERNAL_UVC else PhotoSources.DEVICE_MACRO
                )
            )
            localState.value = localState.value.copy(
                isSaving = false,
                lastCapturedPhotoId = photoId,
                lastCapturedLogId = targetLogId,
                statusBanner = "Saved to inspection log"
            )
        }
    }

    fun importPhotoFromPicker(uri: Uri) {
        viewModelScope.launch {
            localState.value = localState.value.copy(isSaving = true)
            val path = photoStorageManager.copyFromUri(uri)
            if (path == null) {
                localState.value = localState.value.copy(
                    isSaving = false,
                    statusBanner = "Could not import selected photo"
                )
                return@launch
            }
            val targetLogId = ensureTargetLogId()
            val photoId = repairLogRepository.addPhoto(
                InspectionPhotoEntity(
                    logId = targetLogId,
                    originalPath = path,
                    caption = "Imported inspection image",
                    sourceType = PhotoSources.IMPORTED
                )
            )
            localState.value = localState.value.copy(
                isSaving = false,
                lastCapturedPhotoId = photoId,
                lastCapturedLogId = targetLogId,
                statusBanner = "Photo imported to repair log"
            )
        }
    }

    private suspend fun ensureTargetLogId(): Long {
        uiState.value.activeLogId?.let { return it }
        val prefs = uiState.value.prefs
        val count = uiState.value.logs.size + 1
        val ticket = "SB-${1000 + count}"
        return repairLogRepository.createLog(
            RepairLogEntity(
                ticketCode = ticket,
                customerName = "",
                phoneModel = "Unspecified Board",
                microscopeModel = prefs.defaultMicroscope,
                connectionMode = prefs.defaultConnection,
                lensUsed = prefs.defaultLens,
                defectTagsCsv = "Corrosion",
                status = RepairStatuses.OPEN,
                notes = "Auto-created from Viewer capture."
            )
        )
    }

    override fun onCleared() {
        localState.value.frozenBitmap?.let { if (!it.isRecycled) it.recycle() }
        super.onCleared()
    }
}
