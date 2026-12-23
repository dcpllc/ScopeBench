package com.example

import android.content.Intent
import android.hardware.usb.UsbManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.ui.ScopeBenchApp
import com.example.ui.theme.BenchObsidian
import com.example.ui.theme.ScopeBenchTheme

class MainActivity : ComponentActivity() {

    private lateinit var container: ScopeBenchAppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        container = ScopeBenchAppContainer(applicationContext)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(BenchObsidian.toArgb())
        )

        setContent {
            ScopeBenchTheme {
                ScopeBenchApp(container = container)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        container.usbHostMonitor.start()
    }

    override fun onResume() {
        super.onResume()
        // Re-scan permissions and USB descriptors every time user returns from Android Settings
        container.usbHostMonitor.scanDevices()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == UsbManager.ACTION_USB_DEVICE_ATTACHED) {
            container.usbHostMonitor.scanDevices("USB device hot-plugged — ready to connect")
        } else {
            container.usbHostMonitor.scanDevices()
        }
    }

    override fun onStop() {
        container.usbHostMonitor.stop()
        super.onStop()
    }
}
