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
        ORDER BY endedAtEpochMs DESC
        """
    )
    fun observeSessionsWithEvents(): Flow<List<SessionWithEvents>>

    @Transaction
    @Query(
        """
        SELECT * FROM driving_sessions
        WHERE sessionId = :sessionId
        LIMIT 1
        """
    )
    suspend fun getSessionWithEvents(
        sessionId: String
    ): SessionWithEvents?

    @Query(
        """
        SELECT COUNT(*) FROM driving_sessions
        """
    )
    suspend fun getSessionCount(): Int

    @Query(
        """
    DELETE FROM driving_sessions
    """
    )
    suspend fun clearAllSessions()
}