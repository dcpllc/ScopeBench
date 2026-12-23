package com.example.hardware

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class UsbDeviceKind(val label: String) {
    UVC_VIDEO("UVC Video (0x0E)"),
    MASS_STORAGE("Mass Storage (0x08)"),
    COMPOSITE_IAD("Composite IAD (0xEF)"),
    HUB("USB Hub (0x09)"),
    OTHER("Other USB")
}

data class UsbDeviceSnapshot(
    val deviceId: Int,
    val deviceName: String,
    val productName: String,
    val manufacturerName: String,
    val vendorIdHex: String,
    val productIdHex: String,
    val deviceClassHex: String,
    val kind: UsbDeviceKind,
    val isUvcVideoDevice: Boolean,
    val interfaceCount: Int,
    val videoInterfaceCount: Int,
    val massStorageInterfaceCount: Int,
    val maxEndpointPacketBytes: Int,
    val hasPermission: Boolean,
    val permissionDeniedRecently: Boolean,
    val likelyNeedsPoweredHub: Boolean,
    val rawDevice: UsbDevice
)

data class Camera2Summary(
    val id: String,
    val facingLabel: String
)

data class HardwareStatus(
    val usbHostSupported: Boolean = true,
    val nativeUvcAbiSupported: Boolean = true,
    val supportedAbis: List<String> = emptyList(),
    val connectedDevices: List<UsbDeviceSnapshot> = emptyList(),
    val camera2Devices: List<Camera2Summary> = emptyList(),
    val externalCameraDetected: Boolean = false,
    val rearCameraAvailable: Boolean = true,
    val cameraPermissionGranted: Boolean = false,
    val lastScanMessage: String = "Ready to scan USB OTG bus",
    val lastScanTimestamp: Long = 0L
) {
    val uvcDevices: List<UsbDeviceSnapshot>
        get() = connectedDevices.filter { it.isUvcVideoDevice }

    val massStorageDevices: List<UsbDeviceSnapshot>
        get() = connectedDevices.filter { it.kind == UsbDeviceKind.MASS_STORAGE }

    val primaryUvcDevice: UsbDeviceSnapshot?
        get() = uvcDevices.firstOrNull()
            ?: connectedDevices.firstOrNull { it.kind == UsbDeviceKind.COMPOSITE_IAD }

    val hasAnyUvcReady: Boolean
        get() = uvcDevices.any { it.hasPermission } && cameraPermissionGranted

    val hasScopeInMassStorageMode: Boolean
        get() = uvcDevices.isEmpty() && massStorageDevices.isNotEmpty()

    fun buildDiagnosticReport(extraViewerError: String? = null): String = buildString {
        appendLine("ScopeBench Hardware Diagnostics (v1.1 / build 2)")
        appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
        appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        appendLine("ABIs: ${supportedAbis.joinToString(", ").ifBlank { "unknown" }}")
        appendLine("USB Host (OTG) feature: $usbHostSupported")
        appendLine("DroidUVC native ABI supported: $nativeUvcAbiSupported (requires arm64-v8a or x86_64)")
        appendLine("CAMERA runtime permission: $cameraPermissionGranted")
        appendLine("Camera2 External HAL detected: $externalCameraDetected")
        appendLine("Camera2 IDs (${camera2Devices.size}): ${camera2Devices.joinToString { "${it.id}:${it.facingLabel}" }.ifBlank { "none" }}")
        appendLine("USB Devices (${connectedDevices.size}):")
        if (connectedDevices.isEmpty()) {
            appendLine("  (none detected by UsbManager)")
        } else {
            connectedDevices.forEach { d ->
                appendLine(
                    "  - ${d.productName} [${d.kind.label}] VID=${d.vendorIdHex} PID=${d.productIdHex} " +
                        "class=${d.deviceClassHex} ifaces=${d.interfaceCount} (vid=${d.videoInterfaceCount}, msc=${d.massStorageInterfaceCount}) " +
                        "maxPkt=${d.maxEndpointPacketBytes}B perm=${d.hasPermission} denied=${d.permissionDeniedRecently}"
                )
            }
        }
        appendLine("Last scan: $lastScanMessage")
        if (!extraViewerError.isNullOrBlank()) {
            appendLine("Last viewer error: $extraViewerError")
        }
    }
}

class UsbHostMonitor(private val context: Context) {

    private val usbManager: UsbManager? =
        context.getSystemService(Context.USB_SERVICE) as? UsbManager
    private val cameraManager: CameraManager? =
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val actionUsbPermission = "${context.packageName}.USB_PERMISSION"

    private val _status = MutableStateFlow(HardwareStatus())
    val status: StateFlow<HardwareStatus> = _status.asStateFlow()

    private val deniedDeviceIds = mutableSetOf<Int>()
    private var receiversRegistered = false

    // System USB attach/detach broadcasts require RECEIVER_EXPORTED on Android 14+ OEM ROMs
    private val systemUsbReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    scanDevices("USB device attached — inspecting descriptors")
                }

                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    deniedDeviceIds.clear()
                    scanDevices("USB device detached")
                }
            }
        }
    }

    // App-private USB permission callback stays RECEIVER_NOT_EXPORTED
    private val permissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action != actionUsbPermission) return
            val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
            }
            val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
            if (device != null) {
                if (granted) deniedDeviceIds.remove(device.deviceId)
                else deniedDeviceIds.add(device.deviceId)
            }
            val msg = if (granted) {
                "USB Host permission granted for ${device?.productName ?: "device"}"
            } else {
                "USB Host permission denied — unplug/replug or tap Allow USB Access"
            }
            scanDevices(msg)
        }
    }

    fun start() {
        if (!receiversRegistered) {
            val sysFilter = IntentFilter().apply {
                addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
                addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
            }
            ContextCompat.registerReceiver(
                context,
                systemUsbReceiver,
                sysFilter,
                ContextCompat.RECEIVER_EXPORTED
            )

            val permFilter = IntentFilter(actionUsbPermission)
            ContextCompat.registerReceiver(
                context,
                permissionReceiver,
                permFilter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            receiversRegistered = true
        }
        scanDevices()
    }

    fun stop() {
        if (receiversRegistered) {
            try {
                context.unregisterReceiver(systemUsbReceiver)
            } catch (_: Exception) {
            }
            try {
                context.unregisterReceiver(permissionReceiver)
            } catch (_: Exception) {
            }
            receiversRegistered = false
        }
    }

    fun scanDevices(customMessage: String? = null) {
        val usbHostSupported =
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
        val abis = Build.SUPPORTED_ABIS?.toList().orEmpty()
        val nativeUvcSupported = abis.any { it == "arm64-v8a" || it == "x86_64" }

        val cameraGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        var hasExternalCam = false
        var hasRearCam = false
        val camSummaries = mutableListOf<Camera2Summary>()
        try {
            cameraManager?.cameraIdList?.forEach { camId ->
                val chars = cameraManager.getCameraCharacteristics(camId)
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                val facingLabel = when (facing) {
                    CameraCharacteristics.LENS_FACING_EXTERNAL -> {
                        hasExternalCam = true
                        "EXT"
                    }

                    CameraCharacteristics.LENS_FACING_BACK -> {
                        hasRearCam = true
                        "BACK"
                    }

                    CameraCharacteristics.LENS_FACING_FRONT -> "FRONT"
                    else -> "OTHER"
                }
                camSummaries.add(Camera2Summary(camId, facingLabel))
            }
        } catch (_: Exception) {
        }

        val snapshots = if (usbHostSupported && usbManager != null) {
            try {
                usbManager.deviceList.values.map { device ->
                    var videoInterfaces = 0
                    var massStorageInterfaces = 0
                    var maxPacket = 0
                    for (i in 0 until device.interfaceCount) {
                        val iface = device.getInterface(i)
                        when (iface.interfaceClass) {
                            UsbConstants.USB_CLASS_VIDEO -> videoInterfaces++
                            UsbConstants.USB_CLASS_MASS_STORAGE -> massStorageInterfaces++
                        }
                        for (e in 0 until iface.endpointCount) {
                            val ep = iface.getEndpoint(e)
                            if (ep.maxPacketSize > maxPacket) {
                                maxPacket = ep.maxPacketSize
                            }
                        }
                    }
                    val isVideo = videoInterfaces > 0 ||
                        device.deviceClass == UsbConstants.USB_CLASS_VIDEO
                    val kind = when {
                        isVideo -> UsbDeviceKind.UVC_VIDEO
                        massStorageInterfaces > 0 || device.deviceClass == UsbConstants.USB_CLASS_MASS_STORAGE ->
                            UsbDeviceKind.MASS_STORAGE
                        device.deviceClass == 0xEF -> UsbDeviceKind.COMPOSITE_IAD
                        device.deviceClass == UsbConstants.USB_CLASS_HUB -> UsbDeviceKind.HUB
                        else -> UsbDeviceKind.OTHER
                    }
                    val hasPerm = try {
                        usbManager.hasPermission(device)
                    } catch (_: Exception) {
                        false
                    }
                    if (hasPerm) deniedDeviceIds.remove(device.deviceId)

                    UsbDeviceSnapshot(
                        deviceId = device.deviceId,
                        deviceName = device.deviceName,
                        productName = device.productName?.takeIf { it.isNotBlank() }
                            ?: "USB Device",
                        manufacturerName = device.manufacturerName?.takeIf { it.isNotBlank() }
                            ?: "Unknown Vendor",
                        vendorIdHex = String.format("0x%04X", device.vendorId),
                        productIdHex = String.format("0x%04X", device.productId),
                        deviceClassHex = String.format("0x%02X", device.deviceClass),
                        kind = kind,
                        isUvcVideoDevice = isVideo,
                        interfaceCount = device.interfaceCount,
                        videoInterfaceCount = videoInterfaces,
                        massStorageInterfaceCount = massStorageInterfaces,
                        maxEndpointPacketBytes = maxPacket,
                        hasPermission = hasPerm,
                        permissionDeniedRecently = deniedDeviceIds.contains(device.deviceId),
                        likelyNeedsPoweredHub = isVideo && (maxPacket >= 512 || videoInterfaces >= 2),
                        rawDevice = device
                    )
                }.sortedWith(
                    compareByDescending<UsbDeviceSnapshot> { it.isUvcVideoDevice }
                        .thenByDescending { it.kind == UsbDeviceKind.MASS_STORAGE }
                        .thenByDescending { it.kind == UsbDeviceKind.COMPOSITE_IAD }
                )
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val defaultMessage = when {
            !usbHostSupported -> "This device reports no USB Host (OTG) hardware support"
            snapshots.any { it.isUvcVideoDevice && it.hasPermission } ->
                "UVC microscope ready — open Direct UVC in Viewer"
            snapshots.any { it.isUvcVideoDevice } ->
                "UVC device found — tap Allow USB Access"
            snapshots.any { it.kind == UsbDeviceKind.MASS_STORAGE } ->
                "Detected in Mass Storage mode — press Down → PC Camera → OK on scope"
            snapshots.any { it.kind == UsbDeviceKind.COMPOSITE_IAD } ->
                "Composite USB device detected — check Viewer or USB Inspector"
            snapshots.isNotEmpty() ->
                "${snapshots.size} USB device(s) attached (none advertising UVC Video class)"
            hasExternalCam ->
                "External Camera HAL device detected"
            else ->
                "No USB microscope detected — verify OTG cable & PC Camera mode"
        }

        _status.value = HardwareStatus(
            usbHostSupported = usbHostSupported,
            nativeUvcAbiSupported = nativeUvcSupported,
            supportedAbis = abis,
            connectedDevices = snapshots,
            camera2Devices = camSummaries,
            externalCameraDetected = hasExternalCam,
            rearCameraAvailable = hasRearCam,
            cameraPermissionGranted = cameraGranted,
            lastScanMessage = customMessage ?: defaultMessage,
            lastScanTimestamp = System.currentTimeMillis()
        )
    }

    fun requestUsbPermission(device: UsbDevice) {
        val manager = usbManager ?: return
        if (manager.hasPermission(device)) {
            deniedDeviceIds.remove(device.deviceId)
            scanDevices("USB Host permission already granted for ${device.productName ?: "device"}")
            return
        }
        val explicitIntent = Intent(actionUsbPermission).apply {
            setPackage(context.packageName)
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        // Unique requestCode per deviceId avoids PendingIntent collisions on USB hubs/capture cards
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            device.deviceId,
            explicitIntent,
            flags
        )
        try {
            manager.requestPermission(device, pendingIntent)
        } catch (e: Exception) {
            scanDevices("USB permission request failed: ${e.localizedMessage ?: "unknown error"}")
        }
    }
}
