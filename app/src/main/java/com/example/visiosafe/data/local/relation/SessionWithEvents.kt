package com.example.visiosafe.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.visiosafe.data.local.entity.DriverEventEntity
import com.example.visiosafe.data.local.entity.DrivingSessionEntity

data class SessionWithEvents(
    @Embedded
    val session: DrivingSessionEntity,

    @Relation(
        parentColumn = "sessionId",
        entityColumn = "sessionId"
    )
    val events: List<DriverEventEntity>
)