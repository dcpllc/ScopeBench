package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RepairLogDao {
    @Query("SELECT * FROM repair_logs ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<RepairLogEntity>>

    @Query("SELECT * FROM repair_logs WHERE id = :id")
    fun observeById(id: Long): Flow<RepairLogEntity?>

    @Query("SELECT * FROM repair_logs WHERE id = :id")
    suspend fun getById(id: Long): RepairLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: RepairLogEntity): Long

    @Update
    suspend fun update(log: RepairLogEntity)

    @Query("DELETE FROM repair_logs WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface InspectionPhotoDao {
    @Query("SELECT * FROM inspection_photos ORDER BY capturedAt DESC")
    fun observeAll(): Flow<List<InspectionPhotoEntity>>

    @Query("SELECT * FROM inspection_photos WHERE logId = :logId ORDER BY capturedAt DESC")
    fun observeForLog(logId: Long): Flow<List<InspectionPhotoEntity>>

    @Query("SELECT * FROM inspection_photos WHERE id = :photoId")
    fun observeById(photoId: Long): Flow<InspectionPhotoEntity?>

    @Query("SELECT * FROM inspection_photos WHERE id = :photoId")
    suspend fun getById(photoId: Long): InspectionPhotoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: InspectionPhotoEntity): Long

    @Update
    suspend fun update(photo: InspectionPhotoEntity)

    @Delete
    suspend fun delete(photo: InspectionPhotoEntity)
}

@Dao
interface ChecklistDao {
    @Query("SELECT * FROM checklist_progress")
    fun observeAll(): Flow<List<ChecklistProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ChecklistProgressEntity)

    @Query("DELETE FROM checklist_progress WHERE groupKey = :groupKey")
    suspend fun resetGroup(groupKey: String)

    @Query("DELETE FROM checklist_progress")
    suspend fun resetAll()
}
