package com.example.visiosafe.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.visiosafe.data.local.dao.DrivingSessionDao
import com.example.visiosafe.data.local.entity.DriverEventEntity
import com.example.visiosafe.data.local.entity.DrivingSessionEntity

@Database(
    entities = [
        DrivingSessionEntity::class,
        DriverEventEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class VisioSafeDatabase : RoomDatabase() {

    abstract fun drivingSessionDao(): DrivingSessionDao

    companion object {

        @Volatile
        private var instance: VisioSafeDatabase? = null

        fun getInstance(
            context: Context
        ): VisioSafeDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VisioSafeDatabase::class.java,
                    "visiosafe_database"
                ).build().also {
                    instance = it
                }
            }
        }
    }
}