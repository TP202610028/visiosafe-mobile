package com.example.visiosafe.dms.session

import com.example.visiosafe.dms.AlertSeverity
import com.example.visiosafe.dms.DriverStatus
import com.example.visiosafe.dms.severity
import java.util.UUID

data class DriverEvent(
    val id: String = UUID.randomUUID().toString(),
    val status: DriverStatus,
    val severity: AlertSeverity = status.severity(),
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,
    val durationMs: Long? = null,
    val acknowledgedAtEpochMs: Long? = null
)