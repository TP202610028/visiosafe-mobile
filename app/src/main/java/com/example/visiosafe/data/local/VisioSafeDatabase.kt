package com.example.visiosafe.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.visiosafe.data.local.dao.DrivingSessionDao
import com.example.visiosafe.data.local.entity.DriverEventEntity
import com.example.visiosafe.data.local.entity.DrivingSessionEntity

@Database(
    entities = [
        DrivingSessionEntity::class,
        DriverEventEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class VisioSafeDatabase : RoomDatabase() {

    abstract fun drivingSessionDao(): DrivingSessionDao

    companion object {

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {
                db.execSQL(
                    """
                    ALTER TABLE driving_sessions
                    ADD COLUMN ownerUserId INTEGER
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    ALTER TABLE driving_sessions
                    ADD COLUMN syncState TEXT NOT NULL
                    DEFAULT 'LEGACY_LOCAL'
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    ALTER TABLE driving_sessions
                    ADD COLUMN syncedAtEpochMs INTEGER
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    index_driving_sessions_ownerUserId
                    ON driving_sessions(ownerUserId)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    index_driving_sessions_ownerUserId_syncState
                    ON driving_sessions(
                        ownerUserId,
                        syncState
                    )
                    """.trimIndent()
                )
            }
        }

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
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also {
                        instance = it
                    }
            }
        }
    }
}