package com.example.visiosafe.dms.session

import com.example.visiosafe.dms.DriverStatus

enum class SafetyLevel {
    EXCELLENT,
    ACCEPTABLE,
    CAUTION,
    HIGH_RISK,
    CRITICAL
}

data class SessionMetrics(
    val sessionId: String,
    val totalDurationMs: Long,
    val totalEvents: Int,

    val yawnCount: Int,
    val distractionCount: Int,
    val outOfFrameCount: Int,
    val faceMissingCount: Int,
    val fatigueCount: Int,
    val microsleepCount: Int,

    val totalRiskDurationMs: Long,
    val safetyScore: Int,
    val safetyLevel: SafetyLevel,
    val dominantEvent: DriverStatus?,
    val penaltyByStatus: Map<DriverStatus, Int> = emptyMap()
)