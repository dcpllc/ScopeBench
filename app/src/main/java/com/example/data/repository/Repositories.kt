package com.example.data.repository

import com.example.data.db.ChecklistDao
import com.example.data.db.ChecklistProgressEntity
import com.example.data.db.InspectionPhotoDao
import com.example.data.db.InspectionPhotoEntity
import com.example.data.db.RepairLogDao
import com.example.data.db.RepairLogEntity
import com.example.data.storage.PhotoStorageManager
import kotlinx.coroutines.flow.Flow

class RepairLogRepository(
    private val repairLogDao: RepairLogDao,
    private val photoDao: InspectionPhotoDao,
    private val storageManager: PhotoStorageManager
) {
    val allLogs: Flow<List<RepairLogEntity>> = repairLogDao.observeAll()
    val allPhotos: Flow<List<InspectionPhotoEntity>> = photoDao.observeAll()

    fun observeLog(logId: Long): Flow<RepairLogEntity?> = repairLogDao.observeById(logId)
    fun observePhotosForLog(logId: Long): Flow<List<InspectionPhotoEntity>> =
        photoDao.observeForLog(logId)
    fun observePhoto(photoId: Long): Flow<InspectionPhotoEntity?> = photoDao.observeById(photoId)

    suspend fun getLog(logId: Long): RepairLogEntity? = repairLogDao.getById(logId)
    suspend fun getPhoto(photoId: Long): InspectionPhotoEntity? = photoDao.getById(photoId)

    suspend fun createLog(log: RepairLogEntity): Long = repairLogDao.insert(log)

    suspend fun updateLog(log: RepairLogEntity) {
        repairLogDao.update(log.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteLog(logId: Long) {
        repairLogDao.deleteById(logId)
    }

    suspend fun addPhoto(photo: InspectionPhotoEntity): Long {
        val id = photoDao.insert(photo)
        repairLogDao.getById(photo.logId)?.let { log ->
            repairLogDao.update(log.copy(updatedAt = System.currentTimeMillis()))
        }
        return id
    }

    suspend fun updatePhoto(photo: InspectionPhotoEntity) {
        photoDao.update(photo)
        repairLogDao.getById(photo.logId)?.let { log ->
            repairLogDao.update(log.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun deletePhoto(photo: InspectionPhotoEntity) {
        storageManager.deleteFileQuietly(photo.originalPath)
        storageManager.deleteFileQuietly(photo.annotatedPath)
        photoDao.delete(photo)
    }
}

class ChecklistRepository(private val checklistDao: ChecklistDao) {
    val progress: Flow<List<ChecklistProgressEntity>> = checklistDao.observeAll()

    suspend fun toggleStep(stepId: String, groupKey: String, completed: Boolean) {
        checklistDao.upsert(
            ChecklistProgressEntity(
                stepId = stepId,
                groupKey = groupKey,
                completed = completed,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetGroup(groupKey: String) {
        checklistDao.resetGroup(groupKey)
    }

    suspend fun resetAll() {
        checklistDao.resetAll()
    }
}
