package com.example.visiosafe.dms.session

import android.os.SystemClock
import com.example.visiosafe.dms.DriverStatus
import java.util.UUID

class SessionManager {

    private var sessionId: String? = null
    private var sessionStartedAtEpochMs: Long = 0L

    private val completedEvents = mutableListOf<DriverEvent>()

    private var activeEvent: DriverEvent? = null
    private var activeEventStartedElapsedMs: Long? = null

    fun startSession(
        nowEpochMs: Long = System.currentTimeMillis()
    ) {
        sessionId = UUID.randomUUID().toString()
        sessionStartedAtEpochMs = nowEpochMs

        completedEvents.clear()
        activeEvent = null
        activeEventStartedElapsedMs = null
    }

    fun updateDriverStatus(
        status: DriverStatus,
        nowEpochMs: Long = System.currentTimeMillis(),
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): Boolean {

        if (sessionId == null) {
            return false
        }

        if (status == DriverStatus.ATTENTIVE) {
            if (activeEvent != null) {
                resolveActiveEvent(
                    nowEpochMs = nowEpochMs,
                    nowElapsedMs = nowElapsedMs
                )
                return true
            }

            return false
        }

        val currentStatus = activeEvent?.status

        if (currentStatus == status) {
            return false
        }

        if (activeEvent != null) {
            resolveActiveEvent(
                nowEpochMs = nowEpochMs,
                nowElapsedMs = nowElapsedMs
            )
        }

        activeEvent = DriverEvent(
            status = status,
            startedAtEpochMs = nowEpochMs
        )

        activeEventStartedElapsedMs = nowElapsedMs

        return true
    }

    fun acknowledgeActiveEvent(
        status: DriverStatus,
        nowEpochMs: Long = System.currentTimeMillis()
    ): Boolean {

        val currentEvent = activeEvent ?: return false

        if (
            currentEvent.status != status ||
            currentEvent.acknowledgedAtEpochMs != null
        ) {
            return false
        }

        activeEvent = currentEvent.copy(
            acknowledgedAtEpochMs = nowEpochMs
        )

        return true
    }

    fun snapshot(): DrivingSession? {
        val currentSessionId = sessionId ?: return null

        return DrivingSession(
            id = currentSessionId,
            startedAtEpochMs = sessionStartedAtEpochMs,
            events = completedEvents.toList(),
            activeEvent = activeEvent
        )
    }

    fun endSession(
        nowEpochMs: Long = System.currentTimeMillis(),
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): DrivingSession? {

        val currentSessionId = sessionId ?: return null

        resolveActiveEvent(
            nowEpochMs = nowEpochMs,
            nowElapsedMs = nowElapsedMs
        )

        val finishedSession = DrivingSession(
            id = currentSessionId,
            startedAtEpochMs = sessionStartedAtEpochMs,
            endedAtEpochMs = nowEpochMs,
            events = completedEvents.toList(),
            activeEvent = null
        )

        clear()

        return finishedSession
    }

    private fun resolveActiveEvent(
        nowEpochMs: Long,
        nowElapsedMs: Long
    ) {
        val currentEvent = activeEvent ?: return

        val eventStartedElapsedMs =
            activeEventStartedElapsedMs ?: nowElapsedMs

        val durationMs =
            (nowElapsedMs - eventStartedElapsedMs)
                .coerceAtLeast(0L)

        completedEvents.add(
            currentEvent.copy(
                endedAtEpochMs = nowEpochMs,
                durationMs = durationMs
            )
        )

        activeEvent = null
        activeEventStartedElapsedMs = null
    }

    private fun clear() {
        sessionId = null
        sessionStartedAtEpochMs = 0L

        completedEvents.clear()

        activeEvent = null
        activeEventStartedElapsedMs = null
    }
}