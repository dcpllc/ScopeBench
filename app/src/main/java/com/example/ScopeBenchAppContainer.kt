package com.example

import android.content.Context
import com.example.data.db.ScopeBenchDatabase
import com.example.data.preferences.BenchPreferences
import com.example.data.repository.ChecklistRepository
import com.example.data.repository.RepairLogRepository
import com.example.data.storage.PhotoStorageManager
import com.example.hardware.UsbHostMonitor

class ScopeBenchAppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: ScopeBenchDatabase = ScopeBenchDatabase.getInstance(appContext)
    val photoStorageManager: PhotoStorageManager = PhotoStorageManager(appContext)
    val benchPreferences: BenchPreferences = BenchPreferences(appContext)
    val repairLogRepository: RepairLogRepository = RepairLogRepository(
        repairLogDao = database.repairLogDao(),
        photoDao = database.inspectionPhotoDao(),
        storageManager = photoStorageManager
    )
    val checklistRepository: ChecklistRepository = ChecklistRepository(database.checklistDao())
    val usbHostMonitor: UsbHostMonitor = UsbHostMonitor(appContext)
}
