package com.example.visiosafe.ui.screens.dashboard

import com.example.visiosafe.data.local.relation.SessionWithEvents
import com.example.visiosafe.dms.DriverStatus
import java.util.Calendar
import kotlin.math.roundToInt

data class HomeDashboardData(
    val todayMonitoredDurationMs: Long,
    val todayAlertCount: Int,
    val todaySafetyScore: Int?,
    val todayCompletedTurns: Int,
    val lastAlert: HomeLastAlert?
)

data class HomeLastAlert(
    val status: DriverStatus,
    val occurredAtEpochMs: Long
)

object HomeDashboardCalculator {

    fun calculate(
        sessions: List<SessionWithEvents>,
        nowEpochMs: Long = System.currentTimeMillis()
    ): HomeDashboardData {

        val startOfTodayEpochMs = getStartOfTodayEpochMs(
            nowEpochMs
        )

        val todaySessions = sessions.filter { sessionWithEvents ->
            sessionWithEvents.session.endedAtEpochMs >=
                    startOfTodayEpochMs
        }

        val totalDurationMs = todaySessions.sumOf {
            it.session.totalDurationMs
        }

        val totalAlerts = todaySessions.sumOf {
            it.session.totalEvents
        }

        val weightedSafetyScore =
            calculateWeightedSafetyScore(todaySessions)

        val lastAlert = sessions
            .flatMap { it.events }
            .mapNotNull { event ->
                val status = runCatching {
                    DriverStatus.valueOf(event.status)
                }.getOrNull() ?: return@mapNotNull null

                if (status == DriverStatus.ATTENTIVE) {
                    return@mapNotNull null
                }

                HomeLastAlert(
                    status = status,
                    occurredAtEpochMs = event.startedAtEpochMs
                )
            }
            .maxByOrNull { it.occurredAtEpochMs }

        return HomeDashboardData(
            todayMonitoredDurationMs = totalDurationMs,
            todayAlertCount = totalAlerts,
            todaySafetyScore = weightedSafetyScore,
            todayCompletedTurns = todaySessions.size,
            lastAlert = lastAlert
        )
    }

    private fun calculateWeightedSafetyScore(
        sessions: List<SessionWithEvents>
    ): Int? {
        if (sessions.isEmpty()) {
            return null
        }

        val totalWeight = sessions.sumOf {
            it.session.totalDurationMs.coerceAtLeast(1L)
        }

        val weightedSum = sessions.sumOf { sessionWithEvents ->
            val session = sessionWithEvents.session

            session.safetyScore.toDouble() *
                    session.totalDurationMs
                        .coerceAtLeast(1L)
                        .toDouble()
        }

        return (weightedSum / totalWeight.toDouble())
            .roundToInt()
            .coerceIn(0, 100)
    }

    private fun getStartOfTodayEpochMs(
        nowEpochMs: Long
    ): Long {
        return Calendar.getInstance().apply {
            timeInMillis = nowEpochMs

            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}