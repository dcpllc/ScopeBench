package com.example.domain

enum class VerdictLevel(val label: String) {
    OPTIMAL("Optimal"),
    VIABLE("Viable"),
    CAUTION("Caution"),
    UNSUPPORTED("Not Supported")
}

data class ScopeModelSpec(
    val id: String,
    val name: String,
    val screenSpec: String,
    val ports: String,
    val dualOutput: Boolean,
    val notes: String
)

enum class TargetDevice(val label: String, val subtitle: String) {
    ANDROID("Android Phone / Tablet", "Requires USB OTG support"),
    IPHONE("iPhone (iOS)", "No generic UVC drivers"),
    IPAD("USB-C iPad (iPadOS 17+)", "Pro 11\" 1st+ / 12.9\" 3rd+"),
    HDMI_MONITOR("HDMI Monitor / TV", "Zero-app direct display")
}

enum class RepairGoal(val label: String) {
    INSPECTION("Board Inspection"),
    DOCUMENTATION("Customer Photos"),
    RECORD_WITH_REMOTE("Video w/ Remote"),
    MICRO_SOLDERING("Live Soldering")
}

enum class ConnectionMethod(val label: String) {
    DIRECT_USB("Direct USB UVC"),
    HDMI_CAPTURE("HDMI Capture Card"),
    DIRECT_HDMI("Direct HDMI Output")
}

data class CompatibilityResult(
    val verdict: VerdictLevel,
    val method: ConnectionMethod,
    val headline: String,
    val cableAndAdapter: String,
    val recommendedApps: String,
    val latencyText: String,
    val frameRateText: String,
    val onboardControlsText: String,
    val sdRecordingActive: Boolean,
    val irRemoteActive: Boolean,
    val details: String,
    val benchWarning: String? = null
)

data class LensSpec(
    val code: String,
    val name: String,
    val magnification: String,
    val minDistanceMm: Int,
    val maxDistanceMm: Int,
    val toolClearance: VerdictLevel,
    val bestFor: String,
    val warning: String
)

data class LatencyProfile(
    val id: String,
    val label: String,
    val connectionType: String,
    val minMs: Int,
    val maxMs: Int,
    val fpsRange: String,
    val resolution: String,
    val solderingVerdict: VerdictLevel,
    val remoteActive: Boolean,
    val note: String
)

data class ChecklistStep(
    val id: String,
    val groupKey: String,
    val title: String,
    val instruction: String,
    val tip: String? = null
)

data class ChecklistGroup(
    val key: String,
    val title: String,
    val subtitle: String,
    val steps: List<ChecklistStep>
)

object TomlovCatalog {

    val scopes = listOf(
        ScopeModelSpec(
            id = "dm601",
            name = "DM601",
            screenSpec = "1024×600 IPS LCD",
            ports = "Micro USB · HDMI · Micro-SD",
            dualOutput = false,
            notes = "No battery (needs 5V/2A DC or USB host). Official software Windows/macOS only; no Wi-Fi."
        ),
        ScopeModelSpec(
            id = "dm602",
            name = "DM602",
            screenSpec = "1280×800 IPS LCD",
            ports = "Micro USB · HDMI · Micro-SD",
            dualOutput = false,
            notes = "Higher-resolution integrated panel than DM601; identical USB PC Camera and HDMI behavior."
        ),
        ScopeModelSpec(
            id = "dm602_pro",
            name = "DM602 Pro",
            screenSpec = "10.1\" 1280×800 IPS",
            ports = "Micro USB · HDMI · Micro-SD",
            dualOutput = false,
            notes = "10.1-inch bench display. Official apps remain Windows/macOS only — no Max-see Wi-Fi."
        ),
        ScopeModelSpec(
            id = "dm602_flex",
            name = "DM602 Flex",
            screenSpec = "10.1\" 1280×800 IPS",
            ports = "Micro USB · HDMI · Micro-SD",
            dualOutput = true,
            notes = "Supports simultaneous built-in 10.1\" screen viewing and external HDMI output."
        )
    )

    val lenses = listOf(
        LensSpec(
            code = "L",
            name = "Lens L (Soldering)",
            magnification = "60x–200x",
            minDistanceMm = 90,
            maxDistanceMm = 240,
            toolClearance = VerdictLevel.OPTIMAL,
            bestFor = "Hot-air rework, micro-soldering, IC reballing, jumper wires",
            warning = "Primary recommended lens for phone repair benches — leaves full room for irons and tweezers."
        ),
        LensSpec(
            code = "A",
            name = "Lens A (General)",
            magnification = "2x–700x",
            minDistanceMm = 18,
            maxDistanceMm = 110,
            toolClearance = VerdictLevel.CAUTION,
            bestFor = "Whole-board corrosion overview and mid-range pad inspection",
            warning = "Moderate clearance; hot-air nozzles may crowd the lens barrel at higher magnification."
        ),
        LensSpec(
            code = "D",
            name = "Lens D (Slide / Macro)",
            magnification = "1000x–2000x",
            minDistanceMm = 4,
            maxDistanceMm = 5,
            toolClearance = VerdictLevel.UNSUPPORTED,
            bestFor = "Static micro-trace / corrosion crystal stills only",
            warning = "Focuses just 4–5 mm above the board — zero clearance for soldering tools or hot air."
        )
    )

    val latencyProfiles = listOf(
        LatencyProfile(
            id = "hdmi_direct",
            label = "Direct HDMI Monitor",
            connectionType = "Single High-Speed HDMI (<6 ft)",
            minMs = 10,
            maxMs = 30,
            fpsRange = "60 fps",
            resolution = "1080p",
            solderingVerdict = VerdictLevel.OPTIMAL,
            remoteActive = true,
            note = "True responsive micro-soldering feed. Vendor figures place latency below 10–30 ms."
        ),
        LatencyProfile(
            id = "hdmi_tv_nopc",
            label = "HDMI TV (Post-Processing ON)",
            connectionType = "HDMI without Game/PC Mode",
            minMs = 60,
            maxMs = 150,
            fpsRange = "60 fps",
            resolution = "1080p",
            solderingVerdict = VerdictLevel.CAUTION,
            remoteActive = true,
            note = "TV image smoothing adds 50–120 ms lag. Enable Game Mode or PC Mode to fix."
        ),
        LatencyProfile(
            id = "usb_uvc_720",
            label = "USB UVC (720p MJPEG)",
            connectionType = "Micro-USB → OTG Data Cable",
            minMs = 80,
            maxMs = 180,
            fpsRange = "30–60 fps",
            resolution = "1280×720",
            solderingVerdict = VerdictLevel.VIABLE,
            remoteActive = false,
            note = "Lower motion blur when sliding a board; disables scope buttons, IR remote, and SD card."
        ),
        LatencyProfile(
            id = "usb_uvc_hd",
            label = "USB UVC (1080p / High Res)",
            connectionType = "Micro-USB → OTG Data Cable",
            minMs = 140,
            maxMs = 300,
            fpsRange = "15–30 fps",
            resolution = "1080p+",
            solderingVerdict = VerdictLevel.UNSUPPORTED,
            remoteActive = false,
            note = "Compression + USB packet decode feels sluggish for tweezers and soldering tips."
        ),
        LatencyProfile(
            id = "rec_4k",
            label = "4K Video Recording (24 fps)",
            connectionType = "Internal Micro-SD Capture",
            minMs = 42,
            maxMs = 90,
            fpsRange = "24 fps",
            resolution = "2880×2160",
            solderingVerdict = VerdictLevel.CAUTION,
            remoteActive = true,
            note = "Great for crisp archival stills/clips, but 24 fps creates motion blur during live rework."
        )
    )

    val checklistGroups = listOf(
        ChecklistGroup(
            key = "android_otg",
            title = "Android USB OTG Setup",
            subtitle = "Connect DM601/DM602 in PC Camera mode",
            steps = listOf(
                ChecklistStep(
                    id = "otg_1",
                    groupKey = "android_otg",
                    title = "Verify USB OTG Toggle",
                    instruction = "Confirm OTG is active. Samsung Galaxy and Google Pixel enable OTG automatically.",
                    tip = "OPPO, vivo, realme, and OnePlus require enabling Settings > Additional settings > OTG connection (often auto-turns off after 10 min idle)."
                ),
                ChecklistStep(
                    id = "otg_2",
                    groupKey = "android_otg",
                    title = "Use a Verified Data Cable",
                    instruction = "Grab a Micro-USB to USB-C/Micro-USB OTG data cable or adapter — avoid power-only phone charging leads."
                ),
                ChecklistStep(
                    id = "otg_3",
                    groupKey = "android_otg",
                    title = "Launch UVC Viewer App First",
                    instruction = "Open ScopeBench or your UVC viewer (e.g., USB Camera, USB CamWizard) before plugging in the scope."
                ),
                ChecklistStep(
                    id = "otg_4",
                    groupKey = "android_otg",
                    title = "Select PC Camera Mode",
                    instruction = "When the microscope powers on over USB, press physical Down to highlight PC Camera, then press OK."
                ),
                ChecklistStep(
                    id = "otg_5",
                    groupKey = "android_otg",
                    title = "Approve Dual Permissions",
                    instruction = "Tap Allow on the Android USB device prompt AND grant standard Camera permission.",
                    tip = "Since Android 10, approving only USB Host access leaves the UVC preview black."
                )
            )
        ),
        ChecklistGroup(
            key = "black_screen_fix",
            title = "Black Screen & Dropouts",
            subtitle = "Troubleshoot flickering, freezes, or no video",
            steps = listOf(
                ChecklistStep(
                    id = "fix_1",
                    groupKey = "black_screen_fix",
                    title = "Check Camera App Permission",
                    instruction = "Verify Settings > Apps > Permissions > Camera is Allowed for the viewer app."
                ),
                ChecklistStep(
                    id = "fix_2",
                    groupKey = "black_screen_fix",
                    title = "Drop Resolution to 640×480 / 720p",
                    instruction = "Switch stream format to 640×480 or 1280×720 MJPEG first, confirm image, then step up toward 1080p."
                ),
                ChecklistStep(
                    id = "fix_3",
                    groupKey = "black_screen_fix",
                    title = "Add Powered USB OTG Hub",
                    instruction = "In PC Camera mode the scope draws operating power from the phone port instead of its wall adapter.",
                    tip = "A powered OTG hub stabilizes bus voltage and stops high-res flickering or random disconnects."
                ),
                ChecklistStep(
                    id = "fix_4",
                    groupKey = "black_screen_fix",
                    title = "Check Android 14 Freeze Quirk",
                    instruction = "Apps using older open-source UVCAndroid libraries can freeze on one frame (e.g., Galaxy A-series on Android 14).",
                    tip = "Switch to an actively maintained client such as USB Camera (com.harryo.usbcamera)."
                )
            )
        ),
        ChecklistGroup(
            key = "hdmi_setup",
            title = "HDMI & Capture Card Bench",
            subtitle = "Keep IR remote, freeze, crosshairs & Micro-SD",
            steps = listOf(
                ChecklistStep(
                    id = "hdmi_1",
                    groupKey = "hdmi_setup",
                    title = "Power with 5V/2A Wall Adapter",
                    instruction = "Do not switch to PC Camera mode — power the microscope independently with its included 5V/2A AC adapter."
                ),
                ChecklistStep(
                    id = "hdmi_2",
                    groupKey = "hdmi_setup",
                    title = "Use Single High-Speed HDMI (<6 ft)",
                    instruction = "Connect a single-piece High-Speed HDMI cable rated 10.2 or 18 Gbps; avoid chained couplers that strain the socket."
                ),
                ChecklistStep(
                    id = "hdmi_3",
                    groupKey = "hdmi_setup",
                    title = "Enable Game Mode / PC Mode",
                    instruction = "On external TVs, turn on Game Mode or PC Mode to cut 50–120 ms of post-processing latency."
                ),
                ChecklistStep(
                    id = "hdmi_4",
                    groupKey = "hdmi_setup",
                    title = "Select 1080p 60 fps Output",
                    instruction = "Prioritize frame rate over 2880×2160 @ 24 fps during active rework to eliminate board-panning blur."
                )
            )
        ),
        ChecklistGroup(
            key = "safe_shutdown",
            title = "Safe Shutdown & Bench Care",
            subtitle = "Prevent lost menu changes & lens crowding",
            steps = listOf(
                ChecklistStep(
                    id = "care_1",
                    groupKey = "safe_shutdown",
                    title = "Install Lens L for Soldering",
                    instruction = "Use Lens L (60x–200x, 90–240 mm working distance) instead of Lens D (4–5 mm) before hot-air or iron rework."
                ),
                ChecklistStep(
                    id = "care_2",
                    groupKey = "safe_shutdown",
                    title = "Power Off via Display Button",
                    instruction = "Always hold the physical Power button on the scope display housing after changing menu settings.",
                    tip = "Unplugging the cable or flipping an inline switch discards unsaved menu adjustments."
                )
            )
        ),
        ChecklistGroup(
            key = "xiaomi_adb_install",
            title = "Xiaomi / HyperOS Install & OTG",
            subtitle = "Fix INSTALL_FAILED_USER_RESTRICTED & keep USB active",
            steps = listOf(
                ChecklistStep(
                    id = "miui_1",
                    groupKey = "xiaomi_adb_install",
                    title = "Enable Install via USB",
                    instruction = "Open Settings > Additional settings > Developer options and turn ON 'Install via USB'.",
                    tip = "MIUI/HyperOS may require signing in to a Mi Account with a SIM on mobile data once to unlock this toggle."
                ),
                ChecklistStep(
                    id = "miui_2",
                    groupKey = "xiaomi_adb_install",
                    title = "Turn OFF Verify apps over USB",
                    instruction = "In Developer options, turn OFF 'Verify apps over USB' so the security scanner does not block or time out debug APKs."
                ),
                ChecklistStep(
                    id = "miui_3",
                    groupKey = "xiaomi_adb_install",
                    title = "Approve 10-Second Install Popup",
                    instruction = "Keep the phone unlocked while running adb install -r, then tap Install before the countdown expires.",
                    tip = "Check 'Remember my choice' on the dialog to stop repeat prompts."
                ),
                ChecklistStep(
                    id = "miui_4",
                    groupKey = "xiaomi_adb_install",
                    title = "File Manager Sideload Fallback",
                    instruction = "If ADB still returns USER_RESTRICTED, push app-debug.apk to /sdcard/Download/, open it in File Manager, and allow 'Install unknown apps'."
                ),
                ChecklistStep(
                    id = "miui_5",
                    groupKey = "xiaomi_adb_install",
                    title = "Set Battery Saver to No Restrictions",
                    instruction = "Go to App info > Battery saver for ScopeBench and choose 'No restrictions' so HyperOS does not throttle USB Host transfers."
                ),
                ChecklistStep(
                    id = "miui_6",
                    groupKey = "xiaomi_adb_install",
                    title = "Post-Install Scope Verification",
                    instruction = "Open Viewer, grant Camera permission, plug in a data-capable OTG cable, switch the scope to PC Camera (Down > OK), and approve the USB prompt.",
                    tip = "If the live feed stays black, tap the 640×480 MJPEG recovery preset first."
                )
            )
        )
    )

    fun evaluateCompatibility(
        device: TargetDevice,
        scopeId: String,
        goal: RepairGoal
    ): CompatibilityResult {
        val scope = scopes.firstOrNull { it.id == scopeId } ?: scopes.last()
        val flexNote = if (scope.dualOutput) {
            " On ${scope.name}, built-in 10.1\" IPS stays active alongside external HDMI output."
        } else {
            ""
        }

        return when (device) {
            TargetDevice.IPHONE -> CompatibilityResult(
                verdict = VerdictLevel.UNSUPPORTED,
                method = ConnectionMethod.DIRECT_USB,
                headline = "Not Supported on Standard iPhones",
                cableAndAdapter = "N/A — standard USB-C / Lightning cables will not work",
                recommendedApps = "None for generic UVC (requires specialized MFi bridge like Accsoon SeeMo)",
                latencyText = "N/A",
                frameRateText = "N/A",
                onboardControlsText = "Not usable via iPhone",
                sdRecordingActive = false,
                irRemoteActive = false,
                details = "Apple restricts generic USB UVC cameras and capture cards on iOS — even USB-C iPhone 15 Pro models fail to initialize standard UVC feeds without specialized MFi-certified hardware bridges. Official Tomlov apps are Windows/macOS only, and Max-see requires wireless models (DM1/DM1S/DM301).",
                benchWarning = "Use an Android OTG phone, a USB-C iPad (iPadOS 17+), or direct HDMI instead."
            )

            TargetDevice.HDMI_MONITOR -> CompatibilityResult(
                verdict = if (goal == RepairGoal.DOCUMENTATION) VerdictLevel.VIABLE else VerdictLevel.OPTIMAL,
                method = ConnectionMethod.DIRECT_HDMI,
                headline = if (goal == RepairGoal.MICRO_SOLDERING) "Best Setup for Live Micro-Soldering" else "Fastest Zero-Lag Bench Display",
                cableAndAdapter = "Single-piece High-Speed HDMI cable under 6 ft (10.2 or 18 Gbps) + 5V/2A adapter",
                recommendedApps = "None required (plug-and-play hardware output)",
                latencyText = "<10–30 ms (enable TV Game/PC Mode)",
                frameRateText = "True 1080p 60 fps",
                onboardControlsText = "Active (IR zoom, freeze, rotation, crosshairs)",
                sdRecordingActive = true,
                irRemoteActive = true,
                details = "Direct HDMI bypasses USB compression and software decode completely, giving responsive tweezer and soldering-iron feel at 1080p60.$flexNote",
                benchWarning = if (goal == RepairGoal.DOCUMENTATION) {
                    "To send photos directly to a customer's ticket on your phone, record to Micro-SD and import or use Android USB OTG."
                } else {
                    "Avoid chained HDMI couplers that strain the scope socket. Turn on Game Mode / PC Mode on TVs."
                }
            )

            TargetDevice.IPAD -> {
                if (goal == RepairGoal.RECORD_WITH_REMOTE) {
                    CompatibilityResult(
                        verdict = VerdictLevel.VIABLE,
                        method = ConnectionMethod.HDMI_CAPTURE,
                        headline = "HDMI Capture Card Keeps Remote Active",
                        cableAndAdapter = "High-Speed HDMI cable + USB 3.0 UVC HDMI Capture Card + USB-C hub (5V/2A powers scope)",
                        recommendedApps = "CamX - USB Camera or Video Assist (iPadOS 17+)",
                        latencyText = "UVC decode delay (varies by card & app)",
                        frameRateText = "Up to 1080p 30–60 fps (card dependent)",
                        onboardControlsText = "Active (IR freeze, crosshairs, rotate)",
                        sdRecordingActive = true,
                        irRemoteActive = true,
                        details = "Requires a USB-C iPad running iPadOS 17+ (e.g., 11\" iPad Pro 1st gen+ or 12.9\" iPad Pro 3rd gen+). Routing HDMI through a capture dongle keeps ${scope.name} out of PC mode.$flexNote",
                        benchWarning = "Higher-draw HDMI capture cards may require a powered USB hub. Not ideal for live soldering."
                    )
                } else {
                    val verdict = if (goal == RepairGoal.MICRO_SOLDERING) VerdictLevel.CAUTION else VerdictLevel.VIABLE
                    CompatibilityResult(
                        verdict = verdict,
                        method = ConnectionMethod.DIRECT_USB,
                        headline = if (goal == RepairGoal.MICRO_SOLDERING) "Lag Warning — Avoid for Live Soldering" else "Portable Tablet Diagnostic Viewer",
                        cableAndAdapter = "Micro-USB to USB-C data cable (iPadOS 17+ USB-C iPad only)",
                        recommendedApps = "CamX - USB Camera or Genki Studio",
                        latencyText = "USB UVC compression & decode lag",
                        frameRateText = "~15–30 fps at high res (drop to 720p for fluidity)",
                        onboardControlsText = "Disabled in PC Camera mode",
                        sdRecordingActive = false,
                        irRemoteActive = false,
                        details = "iPadOS 17 introduced native AVCaptureDevice UVC access on USB-C iPads. Switching to PC Camera mode disables physical buttons, IR remote, and Micro-SD recording.",
                        benchWarning = if (goal == RepairGoal.MICRO_SOLDERING) "Use the ${scope.name} built-in IPS screen or direct HDMI for active board rework." else null
                    )
                }
            }

            TargetDevice.ANDROID -> {
                when (goal) {
                    RepairGoal.RECORD_WITH_REMOTE -> CompatibilityResult(
                        verdict = VerdictLevel.VIABLE,
                        method = ConnectionMethod.HDMI_CAPTURE,
                        headline = "HDMI Capture Card Preserves Scope Controls",
                        cableAndAdapter = "HDMI cable + USB 3.0 UVC HDMI capture card + OTG/USB-C adapter (scope on 5V/2A)",
                        recommendedApps = "ScopeBench Viewer (HAL) · USB Camera · USB CamWizard",
                        latencyText = "UVC decode delay (card & app dependent)",
                        frameRateText = "30–60 fps (depends on capture dongle)",
                        onboardControlsText = "Active (IR remote, freeze, crosshairs)",
                        sdRecordingActive = true,
                        irRemoteActive = true,
                        details = "Keeping ${scope.name} out of USB PC Camera mode retains full IR remote and Micro-SD saving while recording customer clips directly to Android.$flexNote",
                        benchWarning = "May need a powered USB hub to avoid bus-power disconnects from higher-draw capture cards."
                    )

                    RepairGoal.MICRO_SOLDERING -> CompatibilityResult(
                        verdict = VerdictLevel.CAUTION,
                        method = ConnectionMethod.DIRECT_USB,
                        headline = "Poorly Suited for Live Micro-Soldering",
                        cableAndAdapter = "Micro-USB to USB-C/Micro-USB OTG data cable (powered hub recommended)",
                        recommendedApps = "Use built-in IPS screen or Direct HDMI instead",
                        latencyText = "Vendor estimate: 80–300 ms",
                        frameRateText = "~15–30 fps at higher resolutions",
                        onboardControlsText = "Disabled in PC Camera mode",
                        sdRecordingActive = false,
                        irRemoteActive = false,
                        details = "USB UVC video must be compressed, packetized over USB, and software-decoded — making tweezers and iron tips lag noticeably. Also disables scope buttons, IR remote, and Micro-SD saving.",
                        benchWarning = "Switch active soldering back to ${scope.name}'s IPS LCD (${scope.screenSpec}) or a direct HDMI monitor (<10–30 ms)."
                    )

                    RepairGoal.INSPECTION, RepairGoal.DOCUMENTATION -> CompatibilityResult(
                        verdict = VerdictLevel.OPTIMAL,
                        method = ConnectionMethod.DIRECT_USB,
                        headline = "Great for Board Inspection & Customer Docs",
                        cableAndAdapter = "Verified Micro-USB to USB-C/Micro-USB OTG data cable (powered hub if flickering)",
                        recommendedApps = "ScopeBench Viewer · USB Camera (com.harryo.usbcamera) · USB CamWizard",
                        latencyText = "Vendor estimate: 80–300 ms",
                        frameRateText = "720p @ 30–60 fps · 1080p @ ~15–30 fps",
                        onboardControlsText = "Disabled (use app HUD crosshairs/freeze)",
                        sdRecordingActive = false,
                        irRemoteActive = false,
                        details = "Direct UVC PC Camera mode streams straight to Android for inspecting corrosion, photographing torn pads, and annotating customer reports locally. Note: requires both USB Host permission and Android Camera permission (Android 10+).",
                        benchWarning = "Power-only charging leads will not enumerate the scope. If image stays black, drop resolution to 640×480 or 720p MJPEG."
                    )
                }
            }
        }
    }
}
