package com.example.visiosafe.data.repository

import com.example.visiosafe.data.local.dao.DrivingSessionDao
import com.example.visiosafe.data.local.entity.DriverEventEntity
import com.example.visiosafe.data.local.entity.DrivingSessionEntity
import com.example.visiosafe.data.local.relation.SessionWithEvents
import com.example.visiosafe.dms.session.DrivingSession
import com.example.visiosafe.dms.session.SessionMetrics
import kotlinx.coroutines.flow.Flow

class SessionRepository(
    private val dao: DrivingSessionDao
) {

    suspend fun saveCompletedSession(
        session: DrivingSession,
        metrics: SessionMetrics
    ) {
        val endedAtEpochMs = checkNotNull(
            session.endedAtEpochMs
        ) {
            "Solo se pueden guardar sesiones finalizadas."
        }

        val sessionEntity = DrivingSessionEntity(
            sessionId = session.id,
            startedAtEpochMs = session.startedAtEpochMs,
            endedAtEpochMs = endedAtEpochMs,

            totalDurationMs = metrics.totalDurationMs,
            totalEvents = metrics.totalEvents,
            totalRiskDurationMs = metrics.totalRiskDurationMs,

            safetyScore = metrics.safetyScore,
            safetyLevel = metrics.safetyLevel.name,
            dominantEventStatus = metrics.dominantEvent?.name
        )

        val eventEntities = session.events.map { event ->
            DriverEventEntity(
                eventId = event.id,
                sessionId = session.id,

                status = event.status.name,
                severity = event.severity.name,

                startedAtEpochMs = event.startedAtEpochMs,
                endedAtEpochMs = event.endedAtEpochMs,
                durationMs = event.durationMs,

                acknowledgedAtEpochMs = event.acknowledgedAtEpochMs
            )
        }

        dao.insertSessionWithEvents(
            session = sessionEntity,
            events = eventEntities
        )
    }

    fun observeSessionsWithEvents(): Flow<List<SessionWithEvents>> {
        return dao.observeSessionsWithEvents()
    }

    suspend fun getSessionWithEvents(
        sessionId: String
    ): SessionWithEvents? {
        return dao.getSessionWithEvents(sessionId)
    }

    suspend fun getSessionCount(): Int {
        return dao.getSessionCount()
    }

    suspend fun clearHistory() {
        dao.clearAllSessions()
    }
}