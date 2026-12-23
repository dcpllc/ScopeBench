package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.InspectionPhotoEntity
import com.example.data.db.RepairLogEntity
import com.example.data.preferences.BenchPreferences
import com.example.data.preferences.BenchPrefs
import com.example.data.repository.ChecklistRepository
import com.example.data.repository.RepairLogRepository
import com.example.domain.CompatibilityResult
import com.example.domain.LatencyProfile
import com.example.domain.LensSpec
import com.example.domain.RepairGoal
import com.example.domain.TargetDevice
import com.example.domain.TomlovCatalog
import com.example.hardware.HardwareStatus
import com.example.hardware.UsbHostMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BenchUiState(
    val hardware: HardwareStatus = HardwareStatus(),
    val prefs: BenchPrefs = BenchPrefs(),
    val recentLogs: List<RepairLogEntity> = emptyList(),
    val totalPhotos: Int = 0,
    val completedSteps: Int = 0,
    val totalSteps: Int = TomlovCatalog.checklistGroups.sumOf { it.steps.size }
)

class BenchViewModel(
    private val usbHostMonitor: UsbHostMonitor,
    private val benchPreferences: BenchPreferences,
    repairLogRepository: RepairLogRepository,
    checklistRepository: ChecklistRepository
) : ViewModel() {

    val uiState: StateFlow<BenchUiState> = combine(
        usbHostMonitor.status,
        benchPreferences.prefsFlow,
        repairLogRepository.allLogs,
        repairLogRepository.allPhotos,
        checklistRepository.progress
    ) { hw, prefs, logs, photos, progress ->
        BenchUiState(
            hardware = hw,
            prefs = prefs,
            recentLogs = logs.take(4),
            totalPhotos = photos.size,
            completedSteps = progress.count { it.completed },
            totalSteps = TomlovCatalog.checklistGroups.sumOf { it.steps.size }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BenchUiState()
    )

    fun refreshUsb() {
        usbHostMonitor.scanDevices("Manual USB OTG scan completed")
    }

    fun requestUsbPermission(deviceIndex: Int) {
        val device = uiState.value.hardware.connectedDevices.getOrNull(deviceIndex)?.rawDevice ?: return
        usbHostMonitor.requestUsbPermission(device)
    }

    fun setDefaultScope(scopeName: String) {
        val current = uiState.value.prefs
        viewModelScope.launch {
            benchPreferences.updateDefaultSetup(scopeName, current.defaultConnection, current.defaultLens)
        }
    }
}

enum class GuideTab(val label: String) {
    COMPAT("Compat"),
    SETUP("Setup"),
    CALCS("Calcs")
}

data class GuideUiState(
    val activeTab: GuideTab = GuideTab.COMPAT,
    val selectedDevice: TargetDevice = TargetDevice.ANDROID,
    val selectedScopeId: String = "dm602_flex",
    val selectedGoal: RepairGoal = RepairGoal.INSPECTION,
    val compatibility: CompatibilityResult = TomlovCatalog.evaluateCompatibility(
        TargetDevice.ANDROID, "dm602_flex", RepairGoal.INSPECTION
    ),
    val completedStepIds: Set<String> = emptySet(),
    val selectedLensCode: String = "L",
    val workingDistanceMm: Float = 150f,
    val selectedLatencyId: String = "hdmi_direct",
    val tvGameModeEnabled: Boolean = true
) {
    val selectedLens: LensSpec
        get() = TomlovCatalog.lenses.firstOrNull { it.code == selectedLensCode }
            ?: TomlovCatalog.lenses.first()

    val selectedLatency: LatencyProfile
        get() = TomlovCatalog.latencyProfiles.firstOrNull { it.id == selectedLatencyId }
            ?: TomlovCatalog.latencyProfiles.first()
}

class GuideViewModel(
    private val checklistRepository: ChecklistRepository,
    private val benchPreferences: BenchPreferences
) : ViewModel() {

    private val localState = MutableStateFlow(GuideUiState())

    val uiState: StateFlow<GuideUiState> = combine(
        localState,
        checklistRepository.progress
    ) { state, progress ->
        val completed = progress.filter { it.completed }.map { it.stepId }.toSet()
        state.copy(completedStepIds = completed)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GuideUiState()
    )

    fun selectTab(tab: GuideTab) {
        localState.value = localState.value.copy(activeTab = tab)
    }

    fun selectDevice(device: TargetDevice) {
        val current = localState.value
        val result = TomlovCatalog.evaluateCompatibility(device, current.selectedScopeId, current.selectedGoal)
        localState.value = current.copy(selectedDevice = device, compatibility = result)
    }

    fun selectScope(scopeId: String) {
        val current = localState.value
        val result = TomlovCatalog.evaluateCompatibility(current.selectedDevice, scopeId, current.selectedGoal)
        localState.value = current.copy(selectedScopeId = scopeId, compatibility = result)
    }

    fun selectGoal(goal: RepairGoal) {
        val current = localState.value
        val result = TomlovCatalog.evaluateCompatibility(current.selectedDevice, current.selectedScopeId, goal)
        localState.value = current.copy(selectedGoal = goal, compatibility = result)
    }

    fun saveSetupAsDefault() {
        val current = localState.value
        val scopeName = TomlovCatalog.scopes.firstOrNull { it.id == current.selectedScopeId }?.name
            ?: "DM602 Flex"
        val lensName = "Lens ${current.selectedLensCode}"
        viewModelScope.launch {
            benchPreferences.updateDefaultSetup(
                scope = scopeName,
                connection = current.compatibility.method.label,
                lens = lensName
            )
        }
    }

    fun toggleStep(stepId: String, groupKey: String, checked: Boolean) {
        viewModelScope.launch {
            checklistRepository.toggleStep(stepId, groupKey, checked)
        }
    }

    fun resetChecklistGroup(groupKey: String) {
        viewModelScope.launch {
            checklistRepository.resetGroup(groupKey)
        }
    }

    fun selectLens(code: String) {
        val spec = TomlovCatalog.lenses.firstOrNull { it.code == code } ?: return
        val mid = (spec.minDistanceMm + spec.maxDistanceMm) / 2f
        localState.value = localState.value.copy(selectedLensCode = code, workingDistanceMm = mid)
    }

    fun updateWorkingDistance(mm: Float) {
        localState.value = localState.value.copy(workingDistanceMm = mm)
    }

    fun selectLatencyProfile(id: String) {
        localState.value = localState.value.copy(selectedLatencyId = id)
    }

    fun toggleTvGameMode(enabled: Boolean) {
        localState.value = localState.value.copy(tvGameModeEnabled = enabled)
    }
}
