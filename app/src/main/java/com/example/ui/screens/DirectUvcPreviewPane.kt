package com.example.ui.screens

import android.view.TextureView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hardware.ExternalIntentHelper
import com.example.hardware.HardwareStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BenchObsidian
import com.example.ui.theme.CarbonSlate
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.DiagnosticCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.OptimalEmerald
import com.example.ui.theme.PrecisionAmber
import com.example.ui.theme.RestrictedCoral
import com.example.ui.theme.SteelDeck
import com.mikimn.droiduvc.StreamFormat
import com.mikimn.droiduvc.StreamMode
import com.mikimn.droiduvc.compose.UvcCameraPreview
import com.mikimn.droiduvc.compose.UvcCameraState
import com.mikimn.droiduvc.compose.rememberIsStarted
import com.mikimn.droiduvc.compose.rememberUvcCamera

@Composable
fun DirectUvcPreviewPane(
    hardware: HardwareStatus,
    selectedMode: StreamMode?,
    uvcError: String?,
    retryNonce: Int,
    rotationDegrees: Int,
    flipHorizontal: Boolean,
    flipVertical: Boolean,
    zoomRatio: Float,
    onRequestUsbPermission: () -> Unit,
    onRefreshHardware: () -> Unit,
    onSelectPreset: (Int, Int, Int) -> Unit,
    onRetry: () -> Unit,
    onStreamStateChanged: (StreamMode?, Exception?) -> Unit,
    onOpenRearMacro: () -> Unit,
    onOpenUsbInspector: () -> Unit,
    onTextureViewReady: (TextureView) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uvcSnapshot = hardware.primaryUvcDevice

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BenchObsidian),
        contentAlignment = Alignment.Center
    ) {
        // Guard 1: 32-bit ABI without DroidUVC native binary
        if (!hardware.nativeUvcAbiSupported) {
            StatusRecoveryCard(
                title = "32-bit Device Detected",
                body = "Your device ABIs (${hardware.supportedAbis.joinToString()}) do not include arm64-v8a or x86_64 required for embedded Direct UVC streaming. Use Ext. HAL, Rear Macro, or the USB Camera companion app.",
                accent = PrecisionAmber,
                primaryLabel = "Open USB Camera App",
                onPrimary = { ExternalIntentHelper.launchExternalUvcAppOrStore(context) },
                secondaryLabel = "Use Rear Macro",
                onSecondary = onOpenRearMacro
            )
            return@Box
        }

        // Guard 2: Tomlov stuck in Mass Storage mode (0x08)
        if (hardware.hasScopeInMassStorageMode) {
            val mscName = hardware.massStorageDevices.firstOrNull()?.productName ?: "USB Storage"
            StatusRecoveryCard(
                title = "Switch Scope to PC Camera Mode",
                body = "Detected \"$mscName\" as USB Mass Storage (0x08), NOT a UVC video camera. On the DM601/DM602 screen, press the physical Down button to highlight PC Camera, then press OK.",
                accent = PrecisionAmber,
                primaryLabel = "Rescan After Switching",
                onPrimary = onRefreshHardware,
                secondaryLabel = "USB Inspector",
                onSecondary = onOpenUsbInspector
            )
            return@Box
        }

        // Guard 3: No UVC / composite video device attached yet
        if (uvcSnapshot == null) {
            StatusRecoveryCard(
                title = "Waiting for USB Microscope",
                body = "1. Turn on USB OTG (OPPO/vivo/OnePlus: Settings > Additional settings).\n2. Use a verified Micro-USB OTG data cable.\n3. Power scope via USB & select PC Camera (Down → OK).",
                accent = DiagnosticCyan,
                primaryLabel = "Scan USB Bus",
                onPrimary = onRefreshHardware,
                secondaryLabel = "Use Rear Macro",
                onSecondary = onOpenRearMacro
            )
            return@Box
        }

        // Guard 4: USB Host permission not yet granted
        if (!uvcSnapshot.hasPermission) {
            val deniedHint = if (uvcSnapshot.permissionDeniedRecently) {
                "\n\nPrevious prompt was denied — tap Allow USB Access below or unplug and replug the cable."
            } else {
                ""
            }
            StatusRecoveryCard(
                title = "Allow USB Access",
                body = "Detected ${uvcSnapshot.productName} (${uvcSnapshot.vendorIdHex}:${uvcSnapshot.productIdHex}). Grant Android USB Host permission to start live streaming.$deniedHint",
                accent = PrecisionAmber,
                primaryLabel = "Allow USB Access",
                onPrimary = onRequestUsbPermission,
                secondaryLabel = "USB Inspector",
                onSecondary = onOpenUsbInspector
            )
            return@Box
        }

        // Wait until lifecycle is started so libuvc cleans up cleanly in background
        if (!rememberIsStarted()) {
            CircularProgressIndicator(color = DiagnosticCyan)
            return@Box
        }

        // Safe Direct UVC stream via DroidUVC (re-opened cleanly when retryNonce changes)
        key(uvcSnapshot.deviceId, retryNonce) {
            val cameraState = rememberUvcCamera(uvcSnapshot.rawDevice)

            when (cameraState) {
                is UvcCameraState.Opening -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(color = DiagnosticCyan)
                        Text(
                            text = "Opening ${uvcSnapshot.productName}…",
                            style = MaterialTheme.typography.titleSmall,
                            color = DiagnosticCyan
                        )
                        Text(
                            text = "Negotiating USB UVC video interface",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is UvcCameraState.Failed -> {
                    BlackScreenRecoveryCard(
                        errorMessage = cameraState.message,
                        likelyNeedsHub = uvcSnapshot.likelyNeedsPoweredHub,
                        onTry640 = { onSelectPreset(640, 480, 30) },
                        onTry720 = { onSelectPreset(1280, 720, 30) },
                        onRetry = onRetry,
                        onOpenExternal = { ExternalIntentHelper.launchExternalUvcAppOrStore(context) }
                    )
                }

                is UvcCameraState.Ready -> {
                    val modes = cameraState.modes
                    val preferredMode = resolvePreferredMode(selectedMode, modes)

                    UvcCameraPreview(
                        cameraState.camera,
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = rotationDegrees.toFloat()
                                scaleX = (if (flipHorizontal) -1f else 1f) * zoomRatio
                                scaleY = (if (flipVertical) -1f else 1f) * zoomRatio
                            },
                        preferredMode,
                        onStreamStateChanged,
                        onTextureViewReady
                    )

                    // Show compact inline black-screen recovery overlay if streaming threw an error
                    if (!uvcError.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 96.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BlackScreenRecoveryCard(
                                errorMessage = uvcError,
                                likelyNeedsHub = uvcSnapshot.likelyNeedsPoweredHub,
                                onTry640 = { onSelectPreset(640, 480, 30) },
                                onTry720 = { onSelectPreset(1280, 720, 30) },
                                onRetry = onRetry,
                                onOpenExternal = { ExternalIntentHelper.launchExternalUvcAppOrStore(context) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolvePreferredMode(
    requested: StreamMode?,
    available: List<StreamMode>
): StreamMode? {
    if (available.isEmpty()) return requested
    if (requested != null) {
        val exact = available.firstOrNull {
            it.width == requested.width &&
                it.height == requested.height &&
                it.format == requested.format
        }
        if (exact != null) return exact
        val sizeMatch = available.firstOrNull {
            it.width == requested.width && it.height == requested.height
        }
        if (sizeMatch != null) return sizeMatch
    }
    // Prefer MJPEG 720p then 640×480 to avoid USB power dropouts / black screens
    return available.firstOrNull { it.format == StreamFormat.MJPEG && it.width == 1280 && it.height == 720 }
        ?: available.firstOrNull { it.format == StreamFormat.MJPEG && it.width == 640 && it.height == 480 }
        ?: available.firstOrNull { it.format == StreamFormat.MJPEG && it.width <= 1280 }
        ?: available.firstOrNull { it.format.isRenderable }
        ?: available.firstOrNull()
}

@Composable
private fun StatusRecoveryCard(
    title: String,
    body: String,
    accent: androidx.compose.ui.graphics.Color,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(24.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CarbonSlate.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Usb,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("uvc_primary_action_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = BenchObsidian
                )
            ) {
                Text(primaryLabel, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text(secondaryLabel, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun BlackScreenRecoveryCard(
    errorMessage: String,
    likelyNeedsHub: Boolean,
    onTry640: () -> Unit,
    onTry720: () -> Unit,
    onRetry: () -> Unit,
    onOpenExternal: () -> Unit
) {
    Surface(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CarbonSlate.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, RestrictedCoral.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = RestrictedCoral
                )
                Text(
                    text = "UVC Stream Failed / Black Screen",
                    style = MaterialTheme.typography.titleMedium,
                    color = RestrictedCoral
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CoralContainer.copy(alpha = 0.6f)
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(10.dp)
                )
            }
            if (likelyNeedsHub) {
                Text(
                    text = "High-bandwidth endpoint detected: connect through a powered USB OTG hub if stream drops or stays black.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrecisionAmber
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecoveryPill("640×480 MJPEG", DiagnosticCyan, "uvc_try_640_btn", onTry640)
                RecoveryPill("1280×720 MJPEG", PrecisionAmber, "uvc_try_720_btn", onTry720)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("uvc_retry_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrecisionAmber,
                        contentColor = BenchObsidian
                    )
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry")
                }
                OutlinedButton(
                    onClick = onOpenExternal,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("USB Camera")
                }
            }
        }
    }
}

@Composable
private fun RecoveryPill(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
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
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
