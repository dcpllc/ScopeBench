package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RepairLogEntity::class,
        InspectionPhotoEntity::class,
        ChecklistProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ScopeBenchDatabase : RoomDatabase() {
    abstract fun repairLogDao(): RepairLogDao
    abstract fun inspectionPhotoDao(): InspectionPhotoDao
    abstract fun checklistDao(): ChecklistDao

    companion object {
        @Volatile
        private var INSTANCE: ScopeBenchDatabase? = null

        fun getInstance(context: Context): ScopeBenchDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ScopeBenchDatabase::class.java,
                    "scopebench.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
