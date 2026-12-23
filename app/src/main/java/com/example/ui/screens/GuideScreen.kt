package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.SettingsRemote
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.RepairGoal
import com.example.domain.TargetDevice
import com.example.domain.TomlovCatalog
import com.example.domain.VerdictLevel
import com.example.ui.components.BenchCard
import com.example.ui.components.SpecPill
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BenchObsidian
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.DiagnosticCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OptimalEmerald
import com.example.ui.theme.PrecisionAmber
import com.example.ui.theme.RestrictedCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SteelDeck
import com.example.viewmodel.GuideTab
import com.example.viewmodel.GuideUiState

@Composable
fun GuideScreen(
    state: GuideUiState,
    onSelectTab: (GuideTab) -> Unit,
    onSelectDevice: (TargetDevice) -> Unit,
    onSelectScope: (String) -> Unit,
    onSelectGoal: (RepairGoal) -> Unit,
    onSaveDefaultSetup: () -> Unit,
    onToggleStep: (String, String, Boolean) -> Unit,
    onResetGroup: (String) -> Unit,
    onSelectLens: (String) -> Unit,
    onUpdateDistance: (Float) -> Unit,
    onSelectLatency: (String) -> Unit,
    onToggleTvGameMode: (Boolean) -> Unit,
    onOpenViewer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var savedFeedback by remember { mutableStateOf(false) }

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
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                        text = "Bench Guide",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Compatibility · Setup Wizard · Optical Calculators",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GuideTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            selected = state.activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = GuideTab.entries.size
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("guide_tab_${tab.name.lowercase()}"),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = CyanContainer,
                                activeContentColor = DiagnosticCyan,
                                activeBorderColor = DiagnosticCyan.copy(alpha = 0.6f),
                                inactiveContainerColor = CarbonSlate,
                                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                inactiveBorderColor = HairlineBorder
                            )
                        ) {
                            Text(tab.label, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = state.activeTab,
                label = "guide_tab_content"
            ) { tab ->
                when (tab) {
                    GuideTab.COMPAT -> CompatTabContent(
                        state = state,
                        savedFeedback = savedFeedback,
                        onSelectDevice = {
                            savedFeedback = false
                            onSelectDevice(it)
                        },
                        onSelectScope = {
                            savedFeedback = false
                            onSelectScope(it)
                        },
                        onSelectGoal = {
                            savedFeedback = false
                            onSelectGoal(it)
                        },
                        onSaveDefaultSetup = {
                            onSaveDefaultSetup()
                            savedFeedback = true
                        }
                    )

                    GuideTab.SETUP -> SetupWizardTabContent(
                        completedStepIds = state.completedStepIds,
                        onToggleStep = onToggleStep,
                        onResetGroup = onResetGroup,
                        onOpenViewer = onOpenViewer
                    )

                    GuideTab.CALCS -> CalculatorsTabContent(
                        state = state,
                        onSelectLens = onSelectLens,
                        onUpdateDistance = onUpdateDistance,
                        onSelectLatency = onSelectLatency,
                        onToggleTvGameMode = onToggleTvGameMode
                    )
                }
            }
        }
    }
}

@Composable
private fun CompatTabContent(
    state: GuideUiState,
    savedFeedback: Boolean,
    onSelectDevice: (TargetDevice) -> Unit,
    onSelectScope: (String) -> Unit,
    onSelectGoal: (RepairGoal) -> Unit,
    onSaveDefaultSetup: () -> Unit
) {
    val result = state.compatibility
    val verdictBorder = when (result.verdict) {
        VerdictLevel.OPTIMAL -> OptimalEmerald
        VerdictLevel.VIABLE -> DiagnosticCyan
        VerdictLevel.CAUTION -> PrecisionAmber
        VerdictLevel.UNSUPPORTED -> RestrictedCoral
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Step 1: Device
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1 · Target Device or Display",
                    style = MaterialTheme.typography.titleSmall,
                    color = DiagnosticCyan
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetDevice.entries.forEach { device ->
                        val selected = state.selectedDevice == device
                        SelectChip(
                            title = device.label,
                            selected = selected,
                            accent = DiagnosticCyan,
                            testTag = "compat_device_${device.name.lowercase()}",
                            onClick = { onSelectDevice(device) }
                        )
                    }
                }
            }
        }

        // Step 2: Microscope
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "2 · Microscope Model",
                    style = MaterialTheme.typography.titleSmall,
                    color = PrecisionAmber
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TomlovCatalog.scopes.forEach { scope ->
                        val selected = state.selectedScopeId == scope.id
                        SelectChip(
                            title = scope.name,
                            selected = selected,
                            accent = PrecisionAmber,
                            testTag = "compat_scope_${scope.id}",
                            onClick = { onSelectScope(scope.id) }
                        )
                    }
                }
            }
        }

        // Step 3: Repair Goal
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "3 · Primary Repair Goal",
                    style = MaterialTheme.typography.titleSmall,
                    color = OptimalEmerald
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RepairGoal.entries.forEach { goal ->
                        val selected = state.selectedGoal == goal
                        SelectChip(
                            title = goal.label,
                            selected = selected,
                            accent = OptimalEmerald,
                            testTag = "compat_goal_${goal.name.lowercase()}",
                            onClick = { onSelectGoal(goal) }
                        )
                    }
                }
            }
        }

        // Result Card
        item {
            BenchCard(
                borderColor = verdictBorder.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VerdictBadge(verdict = result.verdict)
                    Text(
                        text = result.method.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = result.headline,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = result.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecPill(
                        label = "Latency",
                        value = result.latencyText.substringBefore(" ("),
                        accent = verdictBorder,
                        modifier = Modifier.weight(1f)
                    )
                    SpecPill(
                        label = "Frame Rate",
                        value = result.frameRateText.substringBefore(" ("),
                        accent = DiagnosticCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ControlStatusPill(
                        icon = Icons.Outlined.SettingsRemote,
                        label = "IR Remote",
                        active = result.irRemoteActive,
                        modifier = Modifier.weight(1f)
                    )
                    ControlStatusPill(
                        icon = Icons.Outlined.SdStorage,
                        label = "Micro-SD",
                        active = result.sdRecordingActive,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SteelDeck,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Cable,
                                contentDescription = null,
                                tint = DiagnosticCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Required Hardware",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = result.cableAndAdapter,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "App / Software: ${result.recommendedApps}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrecisionAmber
                        )
                    }
                }

                result.benchWarning?.let { warning ->
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (result.verdict == VerdictLevel.UNSUPPORTED) CoralContainer else AmberContainer,
                        border = BorderStroke(
                            1.dp,
                            (if (result.verdict == VerdictLevel.UNSUPPORTED) RestrictedCoral else PrecisionAmber)
                                .copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (result.verdict == VerdictLevel.UNSUPPORTED) RestrictedCoral else PrecisionAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = warning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (result.verdict != VerdictLevel.UNSUPPORTED) {
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onSaveDefaultSetup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("compat_save_default_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (savedFeedback) OptimalEmerald else PrecisionAmber,
                            contentColor = BenchObsidian
                        )
                    ) {
                        Icon(
                            imageVector = if (savedFeedback) Icons.Outlined.CheckCircle else Icons.Outlined.BookmarkAdded,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (savedFeedback) "Saved as Bench Default" else "Save Setup as Bench Default")
                    }
                }
            }
        }

        // Quick Scope Comparison Card
        item {
            BenchCard {
                Text(
                    text = "Hardware Differences Summary",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                TomlovCatalog.scopes.forEach { scope ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scope.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (scope.dualOutput) DiagnosticCyan else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = scope.screenSpec,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SteelDeck
                        ) {
                            Text(
                                text = if (scope.dualOutput) "Dual Out" else "USB/HDMI",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (scope.dualOutput) OptimalEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Note: None of the DM601/DM602 models include Wi-Fi or an internal battery. Max-see only works with Tomlov wireless scopes (DM1, DM1S, DM301).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SetupWizardTabContent(
    completedStepIds: Set<String>,
    onToggleStep: (String, String, Boolean) -> Unit,
    onResetGroup: (String) -> Unit,
    onOpenViewer: () -> Unit
) {
    val context = LocalContext.current
    var expandedGroup by remember { mutableStateOf("xiaomi_adb_install") }
    val totalSteps = TomlovCatalog.checklistGroups.sumOf { it.steps.size }
    val completedCount = completedStepIds.size
    val overallProgress = if (totalSteps > 0) completedCount.toFloat() / totalSteps else 0f

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BenchCard(containerColor = SteelDeck) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Interactive Setup Checklists",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$completedCount / $totalSteps",
                        style = MaterialTheme.typography.labelMedium,
                        color = OptimalEmerald
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = OptimalEmerald,
                    trackColor = BenchObsidian
                )
            }
        }

        item {
            BenchCard(borderColor = PrecisionAmber.copy(alpha = 0.45f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Terminal,
                        contentDescription = null,
                        tint = PrecisionAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "ADB & Post-Install Check",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "If adb install hits INSTALL_FAILED_USER_RESTRICTED on Xiaomi/MIUI/HyperOS, open a new PowerShell window after installing Platform-Tools, enable 'Install via USB', turn OFF 'Verify apps over USB', keep the screen unlocked, and tap Install within 10s.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                AdbCommandRow(
                    label = "Install / Update via ADB",
                    command = "adb install -r app-debug.apk",
                    testTag = "copy_adb_install_button",
                    onCopy = {
                        copyCommandToClipboard(context, "ADB Install", "adb install -r app-debug.apk")
                    }
                )
                Spacer(Modifier.height(8.dp))
                AdbCommandRow(
                    label = "Fallback: Push for File Manager Sideload",
                    command = "adb push app-debug.apk /sdcard/Download/",
                    testTag = "copy_adb_push_button",
                    onCopy = {
                        copyCommandToClipboard(
                            context,
                            "ADB Push",
                            "adb push app-debug.apk /sdcard/Download/"
                        )
                    }
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOpenViewer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("setup_open_viewer_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanContainer,
                        contentColor = DiagnosticCyan
                    ),
                    border = BorderStroke(1.dp, DiagnosticCyan.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Videocam,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Open Viewer / Check USB")
                }
            }
        }

        items(TomlovCatalog.checklistGroups, key = { it.key }) { group ->
            val groupDone = group.steps.count { completedStepIds.contains(it.id) }
            val isExpanded = expandedGroup == group.key

            BenchCard(
                borderColor = if (groupDone == group.steps.size) OptimalEmerald.copy(alpha = 0.5f) else HairlineBorder
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedGroup = if (isExpanded) "" else group.key }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${group.subtitle} · $groupDone/${group.steps.size} done",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (groupDone == group.steps.size) OptimalEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse section" else "Expand section",
                        tint = DiagnosticCyan
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        group.steps.forEach { step ->
                            val checked = completedStepIds.contains(step.id)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (checked) EmeraldContainer.copy(alpha = 0.45f) else SteelDeck,
                                border = BorderStroke(
                                    1.dp,
                                    if (checked) OptimalEmerald.copy(alpha = 0.4f) else HairlineBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleStep(step.id, group.key, !checked) }
                                    .testTag("checklist_step_${step.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { onToggleStep(step.id, group.key, it) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = OptimalEmerald,
                                            checkmarkColor = BenchObsidian,
                                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(top = 6.dp, end = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = step.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (checked) OptimalEmerald else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = step.instruction,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        step.tip?.let { tip ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.Top,
                                                modifier = Modifier.padding(top = 2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Info,
                                                    contentDescription = null,
                                                    tint = PrecisionAmber,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = tip,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PrecisionAmber
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (groupDone > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { onResetGroup(group.key) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestartAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reset Group", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CalculatorsTabContent(
    state: GuideUiState,
    onSelectLens: (String) -> Unit,
    onUpdateDistance: (Float) -> Unit,
    onSelectLatency: (String) -> Unit,
    onToggleTvGameMode: (Boolean) -> Unit
) {
    val lens = state.selectedLens
    val animDistance by animateFloatAsState(
        targetValue = state.workingDistanceMm,
        animationSpec = spring(),
        label = "lens_distance_anim"
    )
    val toolClearanceLevel = when {
        animDistance >= 85f -> VerdictLevel.OPTIMAL
        animDistance >= 35f -> VerdictLevel.CAUTION
        else -> VerdictLevel.UNSUPPORTED
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Lens Working Distance & Soldering Clearance Visualizer
        item {
            BenchCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lens Working Distance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    VerdictBadge(verdict = toolClearanceLevel)
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TomlovCatalog.lenses.forEach { spec ->
                        val selected = spec.code == state.selectedLensCode
                        SelectChip(
                            title = "Lens ${spec.code} (${spec.magnification})",
                            selected = selected,
                            accent = PrecisionAmber,
                            testTag = "lens_select_${spec.code.lowercase()}",
                            onClick = { onSelectLens(spec.code) }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Interactive Clearance Diagram Canvas
                val clearanceColor = when (toolClearanceLevel) {
                    VerdictLevel.OPTIMAL -> OptimalEmerald
                    VerdictLevel.CAUTION -> PrecisionAmber
                    else -> RestrictedCoral
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(BenchObsidian)
                        .padding(12.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val boardY = h - 22f
                        val centerX = w * 0.5f

                        // PCB Board
                        drawRoundRect(
                            color = Color(0xFF1A3A32),
                            topLeft = Offset(w * 0.14f, boardY),
                            size = Size(w * 0.72f, 16f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        // Solder pads
                        for (i in -3..3) {
                            drawCircle(
                                color = PrecisionAmber,
                                radius = 3.5f,
                                center = Offset(centerX + i * 26f, boardY + 4f)
                            )
                        }

                        // Map distance 4..240mm to vertical lens position
                        val norm = ((animDistance - 4f) / 236f).coerceIn(0f, 1f)
                        val gapPx = 12f + norm * (h - 76f)
                        val lensBottomY = boardY - gapPx

                        // Dashed optical cone
                        drawLine(
                            color = DiagnosticCyan.copy(alpha = 0.5f),
                            start = Offset(centerX - 24f, lensBottomY),
                            end = Offset(centerX - 58f, boardY),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                        )
                        drawLine(
                            color = DiagnosticCyan.copy(alpha = 0.5f),
                            start = Offset(centerX + 24f, lensBottomY),
                            end = Offset(centerX + 58f, boardY),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                        )

                        // Working distance bracket
                        drawLine(
                            color = clearanceColor,
                            start = Offset(centerX, lensBottomY),
                            end = Offset(centerX, boardY),
                            strokeWidth = 3f
                        )

                        // Lens barrel
                        drawRoundRect(
                            color = Color(0xFF232C38),
                            topLeft = Offset(centerX - 36f, 0f),
                            size = Size(72f, lensBottomY.coerceAtLeast(18f)),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRoundRect(
                            color = DiagnosticCyan,
                            topLeft = Offset(centerX - 36f, (lensBottomY - 8f).coerceAtLeast(10f)),
                            size = Size(72f, 8f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )

                        // Soldering Iron Tool approaching from right
                        val ironTipX = centerX + 18f
                        val ironTipY = boardY - 3f
                        drawLine(
                            color = clearanceColor,
                            start = Offset(w - 18f, boardY - 62f),
                            end = Offset(ironTipX, ironTipY),
                            strokeWidth = 8f
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3f,
                            center = Offset(ironTipX, ironTipY)
                        )

                        // Highlight safe zone arc
                        drawCircle(
                            color = clearanceColor.copy(alpha = 0.25f),
                            radius = 24f,
                            center = Offset(centerX, boardY),
                            style = Stroke(width = 2f)
                        )
                    }

                    Surface(
                        modifier = Modifier.align(Alignment.TopStart),
                        shape = RoundedCornerShape(8.dp),
                        color = CarbonSlate.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            text = "${animDistance.toInt()} mm gap",
                            style = MaterialTheme.typography.labelMedium,
                            color = clearanceColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd),
                        shape = RoundedCornerShape(8.dp),
                        color = CarbonSlate.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            text = "${lens.minDistanceMm}–${lens.maxDistanceMm} mm",
                            style = MaterialTheme.typography.labelSmall,
                            color = DiagnosticCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Slider(
                    value = state.workingDistanceMm,
                    onValueChange = onUpdateDistance,
                    valueRange = 4f..240f,
                    modifier = Modifier.testTag("lens_distance_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = PrecisionAmber,
                        activeTrackColor = PrecisionAmber,
                        inactiveTrackColor = SteelDeck
                    )
                )
                Text(
                    text = "${lens.name}: ${lens.bestFor}. ${lens.warning}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Latency & FPS Budget Comparator
        item {
            BenchCard {
                Text(
                    text = "Latency & FPS Comparator",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tomlov vendor estimates comparing micro-soldering responsiveness (lower ms = better feel).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SteelDeck)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TV Game / PC Mode Enabled",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (state.tvGameModeEnabled) "Saving 50–120 ms post-processing lag" else "+50–120 ms added to HDMI TV",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.tvGameModeEnabled) OptimalEmerald else PrecisionAmber
                        )
                    }
                    Switch(
                        checked = state.tvGameModeEnabled,
                        onCheckedChange = onToggleTvGameMode,
                        modifier = Modifier.testTag("tv_game_mode_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BenchObsidian,
                            checkedTrackColor = OptimalEmerald
                        )
                    )
                }

                Spacer(Modifier.height(12.dp))
                TomlovCatalog.latencyProfiles.forEach { profile ->
                    val effectiveMax = if (profile.id == "hdmi_tv_nopc" && state.tvGameModeEnabled) {
                        30
                    } else profile.maxMs
                    val effectiveMin = if (profile.id == "hdmi_tv_nopc" && state.tvGameModeEnabled) {
                        10
                    } else profile.minMs
                    val barColor = when {
                        effectiveMax <= 40 -> OptimalEmerald
                        effectiveMax <= 120 -> DiagnosticCyan
                        effectiveMax <= 190 -> PrecisionAmber
                        else -> RestrictedCoral
                    }
                    val fraction = (effectiveMax / 300f).coerceIn(0.08f, 1f)
                    val animFraction by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = spring(),
                        label = "bar_${profile.id}"
                    )
                    val isSelected = profile.id == state.selectedLatencyId

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectLatency(profile.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) SteelDeck else Color.Transparent,
                        border = BorderStroke(1.dp, if (isSelected) barColor else HairlineBorder.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = profile.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${effectiveMin}–${effectiveMax} ms · ${profile.fpsRange}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = barColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BenchObsidian)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animFraction)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(barColor)
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "${profile.resolution} · ${profile.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SelectChip(
    title: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .testTag(testTag)
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.16f) else CarbonSlate,
        border = BorderStroke(1.dp, if (selected) accent else HairlineBorder)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ControlStatusPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = if (active) OptimalEmerald else RestrictedCoral
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (active) EmeraldContainer.copy(alpha = 0.5f) else CoralContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (active) "Active" else "Disabled",
                    style = MaterialTheme.typography.labelMedium,
                    color = tint,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AdbCommandRow(
    label: String,
    command: String,
    testTag: String,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = BenchObsidian,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = command,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = DiagnosticCyan,
                    maxLines = 2
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag(testTag)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = PrecisionAmber,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun copyCommandToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied: $label", Toast.LENGTH_SHORT).show()
}

