package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.view.TextureView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.VideocamOff
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.hardware.ExternalIntentHelper
import com.example.hardware.UsbDeviceKind
import com.example.ui.components.StatusDot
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
import com.example.viewmodel.ViewerSourceMode
import com.example.viewmodel.ViewerUiState
import com.mikimn.droiduvc.StreamMode

private val CrosshairPalette = listOf(
    DiagnosticCyan,
    PrecisionAmber,
    OptimalEmerald,
    Color.White
)

private val ResolutionPresets = listOf(
    "640×480" to "Lowest lag · black-screen fix",
    "1280×720" to "Balanced MJPEG · 30–60 fps",
    "1920×1080" to "Sharpest detail · higher USB load"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewerScreen(
    state: ViewerUiState,
    onRefreshHardware: () -> Unit,
    onRequestUsbPermission: (Int) -> Unit,
    onRequestPrimaryUvcPermission: () -> Unit,
    onSelectSourceMode: (ViewerSourceMode) -> Unit,
    onSelectUvcPreset: (Int, Int, Int) -> Unit,
    onRetryUvcStream: () -> Unit,
    onUvcStreamStateChanged: (StreamMode?, Exception?) -> Unit,
    onSetFrozenFrame: (Bitmap?) -> Unit,
    onSetZoom: (Float) -> Unit,
    onRotate90: () -> Unit,
    onToggleFlipH: () -> Unit,
    onToggleFlipV: () -> Unit,
    onToggleCrosshair: () -> Unit,
    onSetCrosshairColor: (Int) -> Unit,
    onSetCrosshairThickness: (Float) -> Unit,
    onToggleGrid: () -> Unit,
    onSetResolutionPreset: (String) -> Unit,
    onSetShowUsbSheet: (Boolean) -> Unit,
    onSetShowHudPanel: (Boolean) -> Unit,
    onCaptureBitmap: (Bitmap, ViewerSourceMode) -> Unit,
    onImportPhotoUri: (android.net.Uri) -> Unit,
    onOpenAnnotate: (Long) -> Unit,
    onClearBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var uvcTextureViewRef by remember { mutableStateOf<TextureView?>(null) }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }

    // Re-check Camera permission & USB devices whenever returning from Android Settings (fixes permission loops!)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCameraPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                onRefreshHardware()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPerm = granted
        onRefreshHardware()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportPhotoUri(uri)
    }

    LaunchedEffect(Unit) {
        onRefreshHardware()
    }

    // Apply zoom to live CameraX instance when active
    LaunchedEffect(state.zoomRatio, cameraRef, state.sourceMode) {
        if (state.sourceMode != ViewerSourceMode.DIRECT_UVC) {
            try {
                cameraRef?.cameraControl?.setZoomRatio(state.zoomRatio.coerceIn(1f, 6f))
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BenchObsidian)
    ) {
        if (!hasCameraPerm) {
            CameraPermissionGate(
                onGrantPermission = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onOpenSettings = { ExternalIntentHelper.openAppSettings(context) },
                onImportPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onOpenUsbInspector = { onSetShowUsbSheet(true) }
            )
        } else {
            // Main Video / Optical Viewport
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            if (zoom != 1f) {
                                onSetZoom(state.zoomRatio * zoom)
                            }
                        }
                    }
            ) {
                if (state.isFrozen && state.frozenBitmap != null) {
                    Image(
                        bitmap = state.frozenBitmap.asImageBitmap(),
                        contentDescription = "Frozen microscope inspection frame",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = state.rotationDegrees.toFloat()
                                scaleX = (if (state.flipHorizontal) -1f else 1f) * state.zoomRatio
                                scaleY = (if (state.flipVertical) -1f else 1f) * state.zoomRatio
                            },
                        contentScale = ContentScale.Fit
                    )
                } else {
                    when (state.sourceMode) {
                        ViewerSourceMode.DIRECT_UVC -> {
                            DirectUvcPreviewPane(
                                hardware = state.hardware,
                                selectedMode = state.selectedUvcMode,
                                uvcError = state.uvcError,
                                retryNonce = state.uvcRetryNonce,
                                rotationDegrees = state.rotationDegrees,
                                flipHorizontal = state.flipHorizontal,
                                flipVertical = state.flipVertical,
                                zoomRatio = state.zoomRatio,
                                onRequestUsbPermission = onRequestPrimaryUvcPermission,
                                onRefreshHardware = onRefreshHardware,
                                onSelectPreset = onSelectUvcPreset,
                                onRetry = onRetryUvcStream,
                                onStreamStateChanged = onUvcStreamStateChanged,
                                onOpenRearMacro = { onSelectSourceMode(ViewerSourceMode.REAR_MACRO) },
                                onOpenUsbInspector = { onSetShowUsbSheet(true) },
                                onTextureViewReady = { tv -> uvcTextureViewRef = tv }
                            )
                        }

                        ViewerSourceMode.EXTERNAL_HAL, ViewerSourceMode.REAR_MACRO -> {
                            AndroidView(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        rotationZ = state.rotationDegrees.toFloat()
                                        scaleX = if (state.flipHorizontal) -1f else 1f
                                        scaleY = if (state.flipVertical) -1f else 1f
                                    },
                                factory = { ctx ->
                                    PreviewView(ctx).apply {
                                        scaleType = PreviewView.ScaleType.FIT_CENTER
                                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                        previewViewRef = this
                                    }
                                },
                                update = { view -> previewViewRef = view }
                            )

                            DisposableEffect(state.sourceMode, state.hardware.externalCameraDetected, lifecycleOwner) {
                                val providerFuture = ProcessCameraProvider.getInstance(context)
                                var boundProvider: ProcessCameraProvider? = null
                                val executor = ContextCompat.getMainExecutor(context)

                                providerFuture.addListener({
                                    try {
                                        val provider = providerFuture.get()
                                        boundProvider = provider
                                        val preview = Preview.Builder().build().also { p ->
                                            previewViewRef?.let { pv -> p.surfaceProvider = pv.surfaceProvider }
                                        }
                                        val imageCapture = ImageCapture.Builder()
                                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                            .build()

                                        val selector = if (state.sourceMode == ViewerSourceMode.EXTERNAL_HAL) {
                                            val ext = CameraSelector.Builder()
                                                .requireLensFacing(CameraSelector.LENS_FACING_EXTERNAL)
                                                .build()
                                            if (!provider.hasCamera(ext)) {
                                                provider.unbindAll()
                                                cameraRef = null
                                                cameraError = "This Android kernel does not expose USB scopes via Camera2 External HAL. Switch to Direct UVC mode above."
                                                return@addListener
                                            }
                                            ext
                                        } else {
                                            when {
                                                provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                                                    CameraSelector.DEFAULT_BACK_CAMERA
                                                provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                                else -> {
                                                    cameraError = "No internal camera available on this device."
                                                    return@addListener
                                                }
                                            }
                                        }

                                        provider.unbindAll()
                                        cameraRef = provider.bindToLifecycle(
                                            lifecycleOwner,
                                            selector,
                                            preview,
                                            imageCapture
                                        )
                                        cameraError = null
                                    } catch (e: Exception) {
                                        cameraError = e.localizedMessage ?: "Unable to start camera preview"
                                    }
                                }, executor)

                                onDispose {
                                    try {
                                        boundProvider?.unbindAll()
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                        }
                    }
                }

                // Reticle Crosshair & Grid Overlay Canvas
                val reticleColor = CrosshairPalette.getOrElse(state.prefs.crosshairColorIndex) { DiagnosticCyan }
                if (state.prefs.crosshairEnabled || state.prefs.gridEnabled) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f

                        if (state.prefs.gridEnabled) {
                            val step = 64.dp.toPx()
                            var x = cx % step
                            while (x < w) {
                                drawLine(reticleColor.copy(alpha = 0.2f), Offset(x, 0f), Offset(x, h), 1f)
                                x += step
                            }
                            var y = cy % step
                            while (y < h) {
                                drawLine(reticleColor.copy(alpha = 0.2f), Offset(0f, y), Offset(w, y), 1f)
                                y += step
                            }
                        }

                        if (state.prefs.crosshairEnabled) {
                            val stroke = state.prefs.crosshairThickness.dp.toPx()
                            drawLine(reticleColor.copy(alpha = 0.85f), Offset(0f, cy), Offset(w, cy), stroke)
                            drawLine(reticleColor.copy(alpha = 0.85f), Offset(cx, 0f), Offset(cx, h), stroke)
                            drawCircle(
                                color = reticleColor.copy(alpha = 0.7f),
                                radius = 26.dp.toPx(),
                                center = Offset(cx, cy),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                            )
                            drawCircle(
                                color = PrecisionAmber,
                                radius = 2.5.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                        }
                    }
                }

                // CameraX error pill (only for HAL / Rear Macro modes)
                if (state.sourceMode != ViewerSourceMode.DIRECT_UVC && cameraError != null) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonSlate.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, PrecisionAmber.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VideocamOff,
                                contentDescription = null,
                                tint = PrecisionAmber,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = cameraError.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onSelectSourceMode(ViewerSourceMode.DIRECT_UVC) },
                                    modifier = Modifier.height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrecisionAmber,
                                        contentColor = BenchObsidian
                                    )
                                ) {
                                    Text("Switch to Direct UVC")
                                }
                                OutlinedButton(
                                    onClick = { onSelectSourceMode(ViewerSourceMode.REAR_MACRO) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Rear Macro")
                                }
                            }
                        }
                    }
                }
            }

            // Top HUD Header: Explicit 3-Mode Source Switcher + USB Inspector Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSetShowUsbSheet(true) }
                            .testTag("viewer_usb_status_chip"),
                        shape = RoundedCornerShape(12.dp),
                        color = CarbonSlate.copy(alpha = 0.9f),
                        border = BorderStroke(
                            1.dp,
                            when {
                                state.hardware.hasAnyUvcReady -> OptimalEmerald
                                state.hardware.hasScopeInMassStorageMode -> PrecisionAmber
                                else -> HairlineBorder
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusDot(
                                active = state.hardware.hasAnyUvcReady || state.activeStreamLabel != null,
                                activeColor = OptimalEmerald,
                                inactiveColor = PrecisionAmber
                            )
                            Column {
                                Text(
                                    text = state.sourceMode.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.sourceMode == ViewerSourceMode.DIRECT_UVC) OptimalEmerald else DiagnosticCyan
                                )
                                Text(
                                    text = state.activeStreamLabel
                                        ?: "${state.prefs.resolutionPreset} · ${String.format("%.1fx", state.zoomRatio)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (state.isFrozen) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CyanContainer,
                                border = BorderStroke(1.dp, DiagnosticCyan)
                            ) {
                                Text(
                                    text = "FROZEN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DiagnosticCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                )
                            }
                        }
                        HudIconButton(
                            icon = Icons.Outlined.Usb,
                            contentDescription = "Open USB Host Inspector",
                            tint = if (state.hardware.uvcDevices.isNotEmpty()) OptimalEmerald else DiagnosticCyan,
                            testTag = "viewer_usb_inspector_btn",
                            onClick = { onSetShowUsbSheet(true) }
                        )
                    }
                }

                // Explicit 3-mode source selector chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ViewerSourceMode.entries.forEach { mode ->
                        val selected = state.sourceMode == mode
                        Surface(
                            modifier = Modifier
                                .testTag("viewer_mode_${mode.name.lowercase()}")
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectSourceMode(mode) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) CyanContainer else CarbonSlate.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (selected) DiagnosticCyan else HairlineBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) DiagnosticCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Capture Saved Banner
            AnimatedVisibility(
                visible = state.statusBanner != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 120.dp, start = 16.dp, end = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, OptimalEmerald)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.statusBanner ?: "",
                            style = MaterialTheme.typography.labelLarge,
                            color = OptimalEmerald
                        )
                        state.lastCapturedPhotoId?.let { photoId ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onClearBanner()
                                        onOpenAnnotate(photoId)
                                    }
                                    .testTag("viewer_annotate_saved_btn"),
                                color = PrecisionAmber
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = BenchObsidian,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Annotate",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BenchObsidian,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        IconButton(onClick = onClearBanner) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss notification",
                                tint = OptimalEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Optical Controls & Shutter Dock
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(visible = state.showHudPanel) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonSlate.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "HUD & Stream Controls",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = String.format("Zoom %.1fx", state.zoomRatio),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DiagnosticCyan
                                )
                            }

                            Slider(
                                value = state.zoomRatio,
                                onValueChange = onSetZoom,
                                valueRange = 1f..6f,
                                colors = SliderDefaults.colors(
                                    thumbColor = DiagnosticCyan,
                                    activeTrackColor = DiagnosticCyan
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Reticle", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                CrosshairPalette.forEachIndexed { idx, color ->
                                    val selected = state.prefs.crosshairColorIndex == idx
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(color.copy(alpha = 0.2f))
                                            .border(if (selected) 2.5.dp else 1.dp, if (selected) color else HairlineBorder, CircleShape)
                                            .clickable { onSetCrosshairColor(idx) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(color))
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = onToggleGrid,
                                    modifier = Modifier.height(48.dp),
                                    border = BorderStroke(1.dp, if (state.prefs.gridEnabled) DiagnosticCyan else HairlineBorder)
                                ) {
                                    Icon(Icons.Outlined.GridOn, null, tint = if (state.prefs.gridEnabled) DiagnosticCyan else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Grid")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Width", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Slider(
                                    value = state.prefs.crosshairThickness,
                                    onValueChange = onSetCrosshairThickness,
                                    valueRange = 1f..4.5f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(thumbColor = PrecisionAmber, activeTrackColor = PrecisionAmber)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ResolutionPresets.forEach { (preset, note) ->
                                    val selected = state.prefs.resolutionPreset == preset
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSetResolutionPreset(preset) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) AmberContainer else SteelDeck,
                                        border = BorderStroke(1.dp, if (selected) PrecisionAmber else HairlineBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                            Text(preset, style = MaterialTheme.typography.labelMedium, color = if (selected) PrecisionAmber else MaterialTheme.colorScheme.onSurface)
                                            Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Primary Bench Action Bar
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CarbonSlate.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("viewer_import_photo_btn")
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, "Import inspection photo", tint = MaterialTheme.colorScheme.onSurface)
                        }

                        IconButton(
                            onClick = {
                                if (state.isFrozen) {
                                    onSetFrozenFrame(null)
                                } else {
                                    val bmp = if (state.sourceMode == ViewerSourceMode.DIRECT_UVC) {
                                        uvcTextureViewRef?.bitmap
                                    } else {
                                        previewViewRef?.bitmap
                                    }
                                    bmp?.let { onSetFrozenFrame(it) }
                                }
                            },
                            modifier = Modifier.testTag("viewer_freeze_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AcUnit,
                                contentDescription = if (state.isFrozen) "Unfreeze preview" else "Freeze frame",
                                tint = if (state.isFrozen) DiagnosticCyan else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !state.isSaving) {
                                    val raw = when {
                                        state.isFrozen && state.frozenBitmap != null -> state.frozenBitmap
                                        state.sourceMode == ViewerSourceMode.DIRECT_UVC -> uvcTextureViewRef?.bitmap
                                        else -> previewViewRef?.bitmap
                                    }
                                    if (raw != null) {
                                        val transformed = applyBitmapTransform(
                                            raw,
                                            state.rotationDegrees,
                                            state.flipHorizontal,
                                            state.flipVertical
                                        )
                                        onCaptureBitmap(transformed, state.sourceMode)
                                    } else {
                                        Toast.makeText(context, "No active video frame to capture yet", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .testTag("viewer_shutter_btn"),
                            shape = CircleShape,
                            color = PrecisionAmber,
                            border = BorderStroke(3.dp, Color.White.copy(alpha = 0.85f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Camera, "Capture board photo", tint = BenchObsidian, modifier = Modifier.size(28.dp))
                            }
                        }

                        IconButton(onClick = onToggleCrosshair, modifier = Modifier.testTag("viewer_crosshair_btn")) {
                            Icon(
                                Icons.Outlined.CenterFocusStrong,
                                "Toggle crosshair overlay",
                                tint = if (state.prefs.crosshairEnabled) DiagnosticCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = { onSetShowHudPanel(!state.showHudPanel) }, modifier = Modifier.testTag("viewer_hud_tune_btn")) {
                            Icon(
                                Icons.Outlined.Tune,
                                "Open HUD tuning panel",
                                tint = if (state.showHudPanel) PrecisionAmber else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Quick Flip / Rotate Mini Bar
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CarbonSlate.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onRotate90, modifier = Modifier.testTag("viewer_rotate_btn")) {
                                Icon(Icons.Outlined.RotateRight, "Rotate 90 degrees", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = onToggleFlipH, modifier = Modifier.testTag("viewer_flip_h_btn")) {
                                Icon(Icons.Outlined.Flip, "Flip horizontal", tint = if (state.flipHorizontal) DiagnosticCyan else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = onToggleFlipV, modifier = Modifier.testTag("viewer_flip_v_btn")) {
                                Icon(
                                    Icons.Outlined.Flip,
                                    "Flip vertical",
                                    tint = if (state.flipVertical) PrecisionAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = 90f }
                                )
                            }
                            state.activeLog?.let { activeLog ->
                                Text(
                                    text = "→ ${activeLog.ticketCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrecisionAmber,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // USB Host Inspector & Diagnostics Sheet
        if (state.showUsbSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { onSetShowUsbSheet(false) },
                sheetState = sheetState,
                containerColor = CarbonSlate,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("USB Host Inspector", style = MaterialTheme.typography.headlineSmall)
                            Text(state.hardware.lastScanMessage, style = MaterialTheme.typography.bodySmall, color = DiagnosticCyan)
                        }
                        IconButton(onClick = onRefreshHardware) {
                            Icon(Icons.Outlined.Refresh, "Rescan USB devices", tint = DiagnosticCyan)
                        }
                    }

                    // Copyable Hardware Diagnostic Report
                    OutlinedButton(
                        onClick = {
                            val report = state.hardware.buildDiagnosticReport(state.uvcError)
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("ScopeBench Diagnostics", report))
                            Toast.makeText(context, "Diagnostic report copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("usb_copy_diagnostics_btn"),
                        border = BorderStroke(1.dp, DiagnosticCyan.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Outlined.ContentCopy, null, tint = DiagnosticCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Copy Hardware Diagnostics", color = DiagnosticCyan)
                    }

                    if (state.hardware.connectedDevices.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SteelDeck,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("No USB devices currently attached", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "1. Confirm USB Host/OTG is active (check Settings > Additional settings on OPPO/vivo/realme/OnePlus).\n2. Verify your Micro-USB cable supports data (not charge-only).\n3. Press physical Down → PC Camera → OK on the scope.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        state.hardware.connectedDevices.forEachIndexed { index, device ->
                            val badgeColor = when (device.kind) {
                                UsbDeviceKind.UVC_VIDEO -> OptimalEmerald
                                UsbDeviceKind.MASS_STORAGE -> PrecisionAmber
                                UsbDeviceKind.COMPOSITE_IAD -> DiagnosticCyan
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SteelDeck,
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(device.productName, style = MaterialTheme.typography.titleSmall)
                                        Text(device.kind.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = badgeColor)
                                    }
                                    Text(
                                        "${device.manufacturerName} · VID ${device.vendorIdHex} · PID ${device.productIdHex} · Class ${device.deviceClassHex}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DiagnosticCyan
                                    )
                                    Text(
                                        "Ifaces: ${device.interfaceCount} (vid=${device.videoInterfaceCount}, msc=${device.massStorageInterfaceCount}) · Max Pkt: ${device.maxEndpointPacketBytes} B",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (device.kind == UsbDeviceKind.MASS_STORAGE) {
                                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.WarningAmber, null, tint = PrecisionAmber, modifier = Modifier.size(16.dp))
                                            Text(
                                                "Tomlov is in Mass Storage mode — press Down → PC Camera → OK on the scope display.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PrecisionAmber
                                            )
                                        }
                                    }
                                    if (device.likelyNeedsPoweredHub) {
                                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.WarningAmber, null, tint = PrecisionAmber, modifier = Modifier.size(16.dp))
                                            Text(
                                                "High-bandwidth UVC endpoint — use a powered USB OTG hub if video flickers or stays black.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PrecisionAmber
                                            )
                                        }
                                    }
                                    if (!device.hasPermission) {
                                        Button(
                                            onClick = { onRequestUsbPermission(index) },
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrecisionAmber, contentColor = BenchObsidian)
                                        ) {
                                            Text(if (device.permissionDeniedRecently) "Retry USB Permission" else "Request USB Permission")
                                        }
                                    } else {
                                        Text("USB Host permission: Granted", style = MaterialTheme.typography.labelSmall, color = OptimalEmerald)
                                    }
                                }
                            }
                        }
                    }

                    // External companion launcher
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AmberContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, PrecisionAmber.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Alternative UVC Viewer", style = MaterialTheme.typography.titleSmall, color = PrecisionAmber)
                            Text(
                                "If your phone still refuses to initialize the stream, try USB Camera (com.harryo.usbcamera) and import captured images into ScopeBench for annotation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { ExternalIntentHelper.launchExternalUvcAppOrStore(context) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                border = BorderStroke(1.dp, PrecisionAmber)
                            ) {
                                Icon(Icons.Outlined.OpenInNew, null, tint = PrecisionAmber, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open / Install USB Camera", color = PrecisionAmber)
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun CameraPermissionGate(
    onGrantPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onImportPhoto: () -> Unit,
    onOpenUsbInspector: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CarbonSlate,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(AmberContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Camera, null, tint = PrecisionAmber, modifier = Modifier.size(30.dp))
                }
                Text("Step 1 of 2: Camera Permission", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Since Android 10, opening any USB UVC microscope feed requires Camera permission in addition to USB Host access. Returning from Settings refreshes automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onGrantPermission,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("viewer_grant_camera_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrecisionAmber, contentColor = BenchObsidian)
                ) {
                    Text("Grant Camera Access")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onImportPhoto, modifier = Modifier.weight(1f).height(48.dp), border = BorderStroke(1.dp, DiagnosticCyan.copy(alpha = 0.6f))) {
                        Text("Import Photo", color = DiagnosticCyan)
                    }
                    OutlinedButton(onClick = onOpenUsbInspector, modifier = Modifier.weight(1f).height(48.dp), border = BorderStroke(1.dp, HairlineBorder)) {
                        Text("USB Scan", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(48.dp), border = BorderStroke(1.dp, HairlineBorder)) {
                    Icon(Icons.Outlined.Settings, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open App Settings")
                }
            }
        }
    }
}

@Composable
private fun HudIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = CarbonSlate.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

private fun applyBitmapTransform(source: Bitmap, rotationDegrees: Int, flipH: Boolean, flipV: Boolean): Bitmap {
    if (rotationDegrees == 0 && !flipH && !flipV) return source
    return try {
        val matrix = Matrix().apply {
            postScale(if (flipH) -1f else 1f, if (flipV) -1f else 1f)
            if (rotationDegrees != 0) postRotate(rotationDegrees.toFloat())
        }
        Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    } catch (_: Exception) {
        source
    }
}
