package com.example.visiosafe.dms.session

import java.util.UUID

data class DrivingSession(
    val id: String = UUID.randomUUID().toString(),
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,
    val events: List<DriverEvent> = emptyList(),
    val activeEvent: DriverEvent? = null
)