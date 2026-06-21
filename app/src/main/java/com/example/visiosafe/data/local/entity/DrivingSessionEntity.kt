package com.example.visiosafe.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "driving_sessions")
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
    val dominantEventStatus: String?
)