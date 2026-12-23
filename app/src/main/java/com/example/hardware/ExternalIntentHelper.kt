package com.example.hardware

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.example.data.db.InspectionPhotoEntity
import com.example.data.db.RepairLogEntity
import com.example.data.storage.PhotoStorageManager

object ExternalIntentHelper {

    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStart(context, intent)
    }

    fun openOtgOrSystemSettings(context: Context) {
        val candidates = listOf(
            Intent("android.settings.WIRELESS_SETTINGS"),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (safeStart(context, intent)) return
        }
    }

    fun launchExternalUvcAppOrStore(context: Context, packageName: String = "com.harryo.usbcamera") {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            safeStart(context, launchIntent)
            return
        }
        val storeIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$packageName")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!safeStart(context, storeIntent)) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            safeStart(context, webIntent)
        }
    }

    fun shareCustomerReport(
        context: Context,
        log: RepairLogEntity,
        photos: List<InspectionPhotoEntity>,
        storageManager: PhotoStorageManager
    ): Boolean {
        val reportText = buildString {
            appendLine("ScopeBench Repair Inspection Report")
            appendLine("Ticket: ${log.ticketCode}")
            if (log.customerName.isNotBlank()) appendLine("Customer: ${log.customerName}")
            appendLine("Device: ${log.phoneModel.ifBlank { "Unspecified" }}")
            appendLine("Status: ${log.status}")
            appendLine("Equipment: Tomlov ${log.microscopeModel} · ${log.lensUsed} · ${log.connectionMode}")
            if (log.defectTags.isNotEmpty()) {
                appendLine("Findings: ${log.defectTags.joinToString(", ")}")
            }
            if (log.notes.isNotBlank()) {
                appendLine()
                appendLine("Technician Notes:")
                appendLine(log.notes)
            }
            appendLine()
            appendLine("Attached Inspection Photos: ${photos.size}")
        }

        val shareUris = photos.mapNotNull { storageManager.getShareableUri(it.displayPath) }

        val intent = if (shareUris.size > 1) {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/*"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(shareUris))
                putExtra(Intent.EXTRA_SUBJECT, "Repair Report: ${log.ticketCode}")
                putExtra(Intent.EXTRA_TEXT, reportText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else if (shareUris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, shareUris.first())
                putExtra(Intent.EXTRA_SUBJECT, "Repair Report: ${log.ticketCode}")
                putExtra(Intent.EXTRA_TEXT, reportText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Repair Report: ${log.ticketCode}")
                putExtra(Intent.EXTRA_TEXT, reportText)
            }
        }

        return try {
            val chooser = Intent.createChooser(intent, "Share Customer Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun safeStart(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
