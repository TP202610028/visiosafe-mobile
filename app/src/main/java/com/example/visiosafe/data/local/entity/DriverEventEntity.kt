package com.example.visiosafe.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "driver_events",
    foreignKeys = [
        ForeignKey(
            entity = DrivingSessionEntity::class,
            parentColumns = ["sessionId"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("sessionId"),
        Index("startedAtEpochMs")
    ]
)
data class DriverEventEntity(
    @PrimaryKey
    val eventId: String,

    val sessionId: String,

    val status: String,
    val severity: String,

    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long?,
    val durationMs: Long?,

    val acknowledgedAtEpochMs: Long?
)