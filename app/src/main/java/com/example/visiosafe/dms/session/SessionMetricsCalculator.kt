package com.example.visiosafe.dms.session

import com.example.visiosafe.dms.DriverStatus
import kotlin.math.max

object SessionMetricsCalculator {

    fun calculate(
        session: DrivingSession
    ): SessionMetrics {

        val durationMs =
            session.effectiveDurationMs
                ?: (
                        (
                                session.endedAtEpochMs
                                    ?: System.currentTimeMillis()
                                ) - session.startedAtEpochMs
                        ).coerceAtLeast(0L)

        val events = session.events

        val yawnCount = events.count {
            it.status == DriverStatus.YAWN
        }

        val distractionCount = events.count {
            it.status == DriverStatus.DISTRACTION
        }

        val outOfFrameCount = events.count {
            it.status == DriverStatus.OUT_OF_FRAME
        }

        val faceMissingCount = events.count {
            it.status == DriverStatus.FACE_MISSING
        }

        val fatigueCount = events.count {
            it.status == DriverStatus.FATIGUE
        }

        val microsleepCount = events.count {
            it.status == DriverStatus.MICROSLEEP
        }

        val totalRiskDurationMs = events.sumOf {
            it.durationMs ?: 0L
        }

        val penaltyByStatus = events
            .groupBy { it.status }
            .mapValues { (_, statusEvents) ->
                statusEvents.sumOf { event ->
                    calculateEventPenalty(event)
                }
            }
        val totalPenalty = penaltyByStatus.values.sum()

        val safetyScore =
            (100 - totalPenalty)
                .coerceIn(0, 100)

        val dominantEvent =
            events.maxWithOrNull(
                compareBy<DriverEvent> {
                    eventPriority(it.status)
                }.thenBy {
                    it.durationMs ?: 0L
                }
            )?.status

        return SessionMetrics(
            sessionId = session.id,
            totalDurationMs = durationMs,
            totalEvents = events.size,

            yawnCount = yawnCount,
            distractionCount = distractionCount,
            outOfFrameCount = outOfFrameCount,
            faceMissingCount = faceMissingCount,
            fatigueCount = fatigueCount,
            microsleepCount = microsleepCount,

            totalRiskDurationMs = totalRiskDurationMs,
            safetyScore = safetyScore,
            safetyLevel = calculateSafetyLevel(safetyScore),
            dominantEvent = dominantEvent,
            penaltyByStatus = penaltyByStatus
        )
    }

    private fun calculateEventPenalty(
        event: DriverEvent
    ): Int {

        val basePenalty =
            when (event.status) {
                DriverStatus.YAWN -> 4
                DriverStatus.DISTRACTION -> 7
                DriverStatus.OUT_OF_FRAME -> 5
                DriverStatus.FACE_MISSING -> 8
                DriverStatus.FATIGUE -> 14
                DriverStatus.MICROSLEEP -> 30
                DriverStatus.ATTENTIVE -> 0
            }

        val durationMs = event.durationMs ?: 0L

        val durationBlocks =
            max(
                1,
                ((durationMs + 4_999L) / 5_000L).toInt()
            )

        val extraPenaltyPerBlock =
            when (event.status) {
                DriverStatus.YAWN -> 1
                DriverStatus.DISTRACTION -> 2
                DriverStatus.OUT_OF_FRAME -> 1
                DriverStatus.FACE_MISSING -> 2
                DriverStatus.FATIGUE -> 3
                DriverStatus.MICROSLEEP -> 5
                DriverStatus.ATTENTIVE -> 0
            }

        return basePenalty +
                ((durationBlocks - 1) * extraPenaltyPerBlock)
    }

    private fun calculateSafetyLevel(
        score: Int
    ): SafetyLevel {
        return when {
            score >= 90 -> SafetyLevel.EXCELLENT
            score >= 75 -> SafetyLevel.ACCEPTABLE
            score >= 55 -> SafetyLevel.CAUTION
            score >= 30 -> SafetyLevel.HIGH_RISK
            else -> SafetyLevel.CRITICAL
        }
    }

    private fun eventPriority(
        status: DriverStatus
    ): Int {
        return when (status) {
            DriverStatus.MICROSLEEP -> 6
            DriverStatus.FATIGUE -> 5
            DriverStatus.FACE_MISSING -> 4
            DriverStatus.DISTRACTION -> 3
            DriverStatus.OUT_OF_FRAME -> 2
            DriverStatus.YAWN -> 1
            DriverStatus.ATTENTIVE -> 0
        }
    }
}