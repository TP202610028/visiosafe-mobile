package com.example.visiosafe.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "driving_sessions",
    indices = [
        Index(value = ["ownerUserId"]),
        Index(value = ["ownerUserId", "syncState"])
    ]
)
data class DrivingSessionEntity(
    @PrimaryKey
    val sessionId: String,

    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long,

    val totalDurationMs: Long,
    val totalEvents: Int,
    val totalRiskDurationMs: Long,

    val safetyScore: Int,
    val safetyLevel: String,
    val dominantEventStatus: String?,

    val ownerUserId: Int?,

    @ColumnInfo(
        defaultValue = "'LEGACY_LOCAL'"
    )
    val syncState: String,

    val syncedAtEpochMs: Long?
)