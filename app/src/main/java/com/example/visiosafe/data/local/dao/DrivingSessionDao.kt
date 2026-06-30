package com.example.visiosafe.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.visiosafe.data.local.entity.DriverEventEntity
import com.example.visiosafe.data.local.entity.DrivingSessionEntity
import com.example.visiosafe.data.local.relation.SessionWithEvents
import kotlinx.coroutines.flow.Flow

@Dao
interface DrivingSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(
        session: DrivingSessionEntity
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(
        events: List<DriverEventEntity>
    )

    @Transaction
    suspend fun insertSessionWithEvents(
        session: DrivingSessionEntity,
        events: List<DriverEventEntity>
    ) {
        insertSession(session)

        if (events.isNotEmpty()) {
            insertEvents(events)
        }
    }

    @Transaction
    @Query(
        """
        SELECT * FROM driving_sessions
        WHERE ownerUserId = :ownerUserId
        AND syncState != 'DELETE_PENDING'
        ORDER BY endedAtEpochMs DESC
        """
    )
    fun observeSessionsWithEvents(
        ownerUserId: Int
    ): Flow<List<SessionWithEvents>>

    @Transaction
    @Query(
        """
        SELECT * FROM driving_sessions
        WHERE sessionId = :sessionId
        AND ownerUserId = :ownerUserId
        AND syncState != 'DELETE_PENDING'
        LIMIT 1
        """
    )
    suspend fun getSessionWithEvents(
        sessionId: String,
        ownerUserId: Int
    ): SessionWithEvents?

    @Query(
        """
        SELECT COUNT(*) FROM driving_sessions
        WHERE ownerUserId = :ownerUserId
        AND syncState != 'DELETE_PENDING'
        """
    )
    suspend fun getSessionCount(
        ownerUserId: Int
    ): Int

    @Query(
        """
        UPDATE driving_sessions
        SET ownerUserId = :ownerUserId
        WHERE ownerUserId IS NULL
        AND syncState = 'LEGACY_LOCAL'
        """
    )
    suspend fun claimLegacySessionsForUser(
        ownerUserId: Int
    ): Int

    @Transaction
    @Query(
        """
        SELECT * FROM driving_sessions
        WHERE ownerUserId = :ownerUserId
        AND syncState = 'PENDING'
        ORDER BY endedAtEpochMs ASC
        """
    )
    suspend fun getPendingSessionsWithEvents(
        ownerUserId: Int
    ): List<SessionWithEvents>

    @Query(
        """
        SELECT sessionId FROM driving_sessions
        WHERE ownerUserId = :ownerUserId
        AND syncState = 'DELETE_PENDING'
        ORDER BY endedAtEpochMs ASC
        """
    )
    suspend fun getSessionIdsPendingDeletion(
        ownerUserId: Int
    ): List<String>

    @Query(
        """
        UPDATE driving_sessions
        SET syncState = 'DELETE_PENDING',
            syncedAtEpochMs = NULL
        WHERE ownerUserId = :ownerUserId
        AND sessionId = :sessionId
        AND syncState != 'DELETE_PENDING'
        """
    )
    suspend fun markSessionForDeletion(
        ownerUserId: Int,
        sessionId: String
    ): Int

    @Query(
        """
        DELETE FROM driving_sessions
        WHERE ownerUserId = :ownerUserId
        AND sessionId = :sessionId
        """
    )
    suspend fun deleteSessionForUser(
        ownerUserId: Int,
        sessionId: String
    ): Int

    @Query(
        """
        UPDATE driving_sessions
        SET syncState = 'SYNCED',
            syncedAtEpochMs = :syncedAtEpochMs
        WHERE ownerUserId = :ownerUserId
        AND sessionId IN (:sessionIds)
        AND syncState = 'PENDING'
        """
    )
    suspend fun markSessionsAsSynced(
        ownerUserId: Int,
        sessionIds: List<String>,
        syncedAtEpochMs: Long
    )
}