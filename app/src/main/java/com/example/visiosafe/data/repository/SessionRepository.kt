package com.example.visiosafe.data.repository

import com.example.visiosafe.data.local.dao.DrivingSessionDao
import com.example.visiosafe.data.local.entity.DriverEventEntity
import com.example.visiosafe.data.local.entity.DrivingSessionEntity
import com.example.visiosafe.data.local.entity.SessionSyncState
import com.example.visiosafe.data.local.relation.SessionWithEvents
import com.example.visiosafe.dms.session.DrivingSession
import com.example.visiosafe.dms.session.SessionMetrics
import kotlinx.coroutines.flow.Flow

class SessionRepository(
    private val dao: DrivingSessionDao
) {

    suspend fun claimLegacySessionsForUser(
        ownerUserId: Int
    ) {
        require(ownerUserId > 0)

        dao.claimLegacySessionsForUser(
            ownerUserId = ownerUserId
        )
    }

    suspend fun saveCompletedSession(
        ownerUserId: Int,
        session: DrivingSession,
        metrics: SessionMetrics
    ) {
        require(ownerUserId > 0)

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
            dominantEventStatus = metrics.dominantEvent?.name,

            ownerUserId = ownerUserId,
            syncState = SessionSyncState.PENDING,
            syncedAtEpochMs = null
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

    fun observeSessionsWithEvents(
        ownerUserId: Int
    ): Flow<List<SessionWithEvents>> {
        return dao.observeSessionsWithEvents(
            ownerUserId = ownerUserId
        )
    }

    suspend fun getSessionWithEvents(
        sessionId: String,
        ownerUserId: Int
    ): SessionWithEvents? {
        return dao.getSessionWithEvents(
            sessionId = sessionId,
            ownerUserId = ownerUserId
        )
    }

    suspend fun getSessionCount(
        ownerUserId: Int
    ): Int {
        return dao.getSessionCount(
            ownerUserId = ownerUserId
        )
    }

    suspend fun getPendingSessionsWithEvents(
        ownerUserId: Int
    ): List<SessionWithEvents> {
        return dao.getPendingSessionsWithEvents(
            ownerUserId = ownerUserId
        )
    }

    suspend fun getSessionIdsPendingDeletion(
        ownerUserId: Int
    ): List<String> {
        return dao.getSessionIdsPendingDeletion(
            ownerUserId = ownerUserId
        )
    }

    suspend fun markSessionForDeletion(
        ownerUserId: Int,
        sessionId: String
    ): Boolean {
        require(ownerUserId > 0)

        return dao.markSessionForDeletion(
            ownerUserId = ownerUserId,
            sessionId = sessionId
        ) > 0
    }

    suspend fun deleteSessionPermanently(
        ownerUserId: Int,
        sessionId: String
    ): Boolean {
        require(ownerUserId > 0)

        return dao.deleteSessionForUser(
            ownerUserId = ownerUserId,
            sessionId = sessionId
        ) > 0
    }

    suspend fun markSessionsAsSynced(
        ownerUserId: Int,
        sessionIds: List<String>,
        syncedAtEpochMs: Long
    ) {
        if (sessionIds.isEmpty()) {
            return
        }

        dao.markSessionsAsSynced(
            ownerUserId = ownerUserId,
            sessionIds = sessionIds,
            syncedAtEpochMs = syncedAtEpochMs
        )
    }
}