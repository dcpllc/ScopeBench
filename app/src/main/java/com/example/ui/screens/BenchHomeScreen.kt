package com.example.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.TomlovCatalog
import com.example.hardware.ExternalIntentHelper
import com.example.ui.components.ActionTile
import com.example.ui.components.BenchCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecPill
import com.example.ui.components.StatusDot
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
import com.example.ui.theme.RestrictedCoral
import com.example.ui.theme.SteelDeck
import com.example.viewmodel.BenchUiState
import com.example.viewmodel.GuideTab

@Composable
fun BenchHomeScreen(
    state: BenchUiState,
    onRefreshUsb: () -> Unit,
    onRequestUsbPermission: (Int) -> Unit,
    onSelectDefaultScope: (String) -> Unit,
    onNavigateToViewer: () -> Unit,
    onNavigateToGuide: (GuideTab) -> Unit,
    onNavigateToLogs: () -> Unit,
    onOpenLogDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Brand Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ScopeBench",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "TOMLOV DM601 · DM602 · PRO · FLEX",
                            style = MaterialTheme.typography.labelSmall,
                            color = DiagnosticCyan
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyanContainer,
                        border = BorderStroke(1.dp, DiagnosticCyan.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusDot(
                                active = state.hardware.uvcDevices.isNotEmpty() || state.hardware.externalCameraDetected,
                                activeColor = OptimalEmerald,
                                inactiveColor = PrecisionAmber
                            )
                            Text(
                                text = state.prefs.defaultMicroscope,
                                style = MaterialTheme.typography.labelSmall,
                                color = DiagnosticCyan
                            )
                        }
                    }
                }
            }

            // Hero Bench Card with Generated Photography
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onNavigateToViewer)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_bench_hero_1797972748603),
                        contentDescription = "Dark phone repair workbench with digital microscope above a smartphone logic board",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        BenchObsidian.copy(alpha = 0.94f),
                                        BenchObsidian.copy(alpha = 0.72f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AmberContainer,
                            border = BorderStroke(1.dp, PrecisionAmber.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "BENCH SUITE · LOCAL STORAGE",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrecisionAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Inspect. Document.\nVerify before soldering.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Open Live Viewer & HUD",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DiagnosticCyan
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = DiagnosticCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Active Scope Selector Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TomlovCatalog.scopes.forEach { scope ->
                        val selected = state.prefs.defaultMicroscope == scope.name
                        Surface(
                            modifier = Modifier
                                .testTag("scope_chip_${scope.id}")
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectDefaultScope(scope.name) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) AmberContainer else CarbonSlate,
                            border = BorderStroke(
                                1.dp,
                                if (selected) PrecisionAmber else HairlineBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = scope.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) PrecisionAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (scope.dualOutput) {
                                    Text(
                                        text = "DUAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DiagnosticCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live USB Host & Permission Readiness Monitor
            item {
                val hw = state.hardware
                val uvcDevice = hw.primaryUvcDevice
                BenchCard(
                    modifier = Modifier.animateContentSize(),
                    borderColor = if (hw.hasAnyUvcReady) OptimalEmerald.copy(alpha = 0.5f) else HairlineBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (hw.uvcDevices.isNotEmpty()) EmeraldContainer else CyanContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Usb,
                                    contentDescription = "USB Host status",
                                    tint = if (hw.uvcDevices.isNotEmpty()) OptimalEmerald else DiagnosticCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "USB OTG Readiness",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = hw.lastScanMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpecPill(
                            label = "USB Host",
                            value = when {
                                !hw.usbHostSupported -> "No OTG"
                                hw.uvcDevices.isNotEmpty() -> "UVC Found"
                                hw.connectedDevices.isNotEmpty() -> "${hw.connectedDevices.size} Attached"
                                else -> "Standby"
                            },
                            accent = when {
                                !hw.usbHostSupported -> RestrictedCoral
                                hw.uvcDevices.isNotEmpty() -> OptimalEmerald
                                else -> DiagnosticCyan
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SpecPill(
                            label = "Camera Perm",
                            value = if (hw.cameraPermissionGranted) "Allowed" else "Needed",
                            accent = if (hw.cameraPermissionGranted) OptimalEmerald else PrecisionAmber,
                            modifier = Modifier.weight(1f)
                        )
                        SpecPill(
                            label = "Direct UVC",
                            value = when {
                                !hw.nativeUvcAbiSupported -> "32-bit Only"
                                hw.uvcDevices.any { it.hasPermission } -> "Stream Ready"
                                hw.externalCameraDetected -> "HAL Ready"
                                else -> "Standby"
                            },
                            accent = when {
                                !hw.nativeUvcAbiSupported -> PrecisionAmber
                                hw.uvcDevices.any { it.hasPermission } -> OptimalEmerald
                                hw.externalCameraDetected -> OptimalEmerald
                                else -> DiagnosticCyan
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (hw.hasScopeInMassStorageMode) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberContainer,
                            border = BorderStroke(1.dp, PrecisionAmber.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = PrecisionAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "USB Mass Storage (0x08) detected — switch your Tomlov scope to PC Camera mode (press Down → OK).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (uvcDevice != null && !uvcDevice.hasPermission) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onRequestUsbPermission(0) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("bench_allow_usb_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrecisionAmber,
                                contentColor = BenchObsidian
                            )
                        ) {
                            Text("Allow USB Access: ${uvcDevice.productName}")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRefreshUsb,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("bench_scan_usb_button"),
                            border = BorderStroke(1.dp, DiagnosticCyan.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = DiagnosticCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Scan USB", color = DiagnosticCyan)
                        }
                        OutlinedButton(
                            onClick = { ExternalIntentHelper.openOtgOrSystemSettings(context) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("bench_otg_settings_button"),
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("OTG Settings", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val report = hw.buildDiagnosticReport()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("ScopeBench Diagnostics", report))
                            Toast.makeText(context, "Diagnostic report copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bench_copy_diagnostics_button"),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            tint = DiagnosticCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Hardware Diagnostics", color = DiagnosticCyan)
                    }
                }
            }

            // Quick Actions Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Bench Tools")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActionTile(
                            title = "Live Viewer",
                            subtitle = "HUD · Crosshairs · Freeze",
                            icon = Icons.Outlined.Videocam,
                            accent = DiagnosticCyan,
                            testTag = "tile_live_viewer",
                            onClick = onNavigateToViewer,
                            modifier = Modifier.weight(1f)
                        )
                        ActionTile(
                            title = "Compat Matrix",
                            subtitle = "Android · iPad · HDMI",
                            icon = Icons.Outlined.CompareArrows,
                            accent = PrecisionAmber,
                            testTag = "tile_compat_matrix",
                            onClick = { onNavigateToGuide(GuideTab.COMPAT) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActionTile(
                            title = "Setup Wizard",
                            subtitle = "${state.completedSteps}/${state.totalSteps} steps done",
                            icon = Icons.Outlined.Checklist,
                            accent = OptimalEmerald,
                            testTag = "tile_setup_wizard",
                            onClick = { onNavigateToGuide(GuideTab.SETUP) },
                            modifier = Modifier.weight(1f)
                        )
                        ActionTile(
                            title = "Lens & Lag Calcs",
                            subtitle = "90–240 mm · <30 ms HDMI",
                            icon = Icons.Outlined.Build,
                            accent = PrecisionAmber,
                            testTag = "tile_calculators",
                            onClick = { onNavigateToGuide(GuideTab.CALCS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Setup Progress Bar + Key Bench Warnings
            item {
                BenchCard(
                    containerColor = SteelDeck,
                    borderColor = PrecisionAmber.copy(alpha = 0.35f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "Micro-soldering latency warning",
                            tint = PrecisionAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "USB UVC vs. Live Soldering",
                            style = MaterialTheme.typography.titleSmall,
                            color = PrecisionAmber
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "USB PC Camera mode adds 80–300 ms lag and disables buttons, IR remote, and Micro-SD saving. Use Lens L (90–240 mm) with direct HDMI (<10–30 ms, 1080p60) for active rework, and power off via the physical display button to save menu settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    val progressFraction = if (state.totalSteps > 0) {
                        state.completedSteps.toFloat() / state.totalSteps.toFloat()
                    } else 0f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CHECKLIST PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(progressFraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = DiagnosticCyan
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = DiagnosticCyan,
                        trackColor = BenchObsidian
                    )
                }
            }

            // Recent Inspection Logs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Recent Repair Logs (${state.totalPhotos} photos)",
                        actionLabel = "View All",
                        onActionClick = onNavigateToLogs
                    )
                    if (state.recentLogs.isEmpty()) {
                        BenchCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToLogs)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AmberContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddCircle,
                                        contentDescription = "Create repair log",
                                        tint = PrecisionAmber
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Start your first inspection log",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Save torn pads, corrosion & jumper notes locally.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        state.recentLogs.forEach { log ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenLogDetail(log.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = CarbonSlate,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = log.ticketCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = DiagnosticCyan
                                            )
                                            Text(
                                                text = log.phoneModel,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${log.microscopeModel} · ${log.lensUsed} · ${formatShortDate(log.updatedAt)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SteelDeck
                                    ) {
                                        Text(
                                            text = log.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PrecisionAmber,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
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
}
