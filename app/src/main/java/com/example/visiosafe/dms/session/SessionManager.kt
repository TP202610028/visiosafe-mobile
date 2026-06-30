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

    /*
     * Guarda únicamente los periodos donde el monitoreo estuvo
     * realmente activo. El tiempo pausado nunca se acumula.
     */
    private var completedActiveDurationMs: Long = 0L
    private var activeSegmentStartedElapsedMs: Long? = null
    private var isPaused: Boolean = false

    fun startSession(
        nowEpochMs: Long = System.currentTimeMillis(),
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ) {
        sessionId = UUID.randomUUID().toString()
        sessionStartedAtEpochMs = nowEpochMs

        completedEvents.clear()

        activeEvent = null
        activeEventStartedElapsedMs = null

        completedActiveDurationMs = 0L
        activeSegmentStartedElapsedMs = nowElapsedMs
        isPaused = false
    }

    fun pauseSession(
        nowEpochMs: Long = System.currentTimeMillis(),
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): Boolean {
        if (sessionId == null || isPaused) {
            return false
        }

        /*
         * Un evento abierto se cierra exactamente al pausar.
         * Así su duración no incluye el periodo detenido.
         */
        resolveActiveEvent(
            nowEpochMs = nowEpochMs,
            nowElapsedMs = nowElapsedMs
        )

        closeActiveSegment(
            nowElapsedMs = nowElapsedMs
        )

        isPaused = true

        return true
    }

    fun resumeSession(
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): Boolean {
        if (sessionId == null || !isPaused) {
            return false
        }

        isPaused = false
        activeSegmentStartedElapsedMs = nowElapsedMs

        return true
    }

    fun updateDriverStatus(
        status: DriverStatus,
        nowEpochMs: Long = System.currentTimeMillis(),
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): Boolean {
        if (sessionId == null || isPaused) {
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
        if (isPaused) {
            return false
        }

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

    fun currentEffectiveDurationMs(
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): Long {
        val activeSegmentDuration =
            if (!isPaused) {
                val startedAt =
                    activeSegmentStartedElapsedMs

                if (startedAt == null) {
                    0L
                } else {
                    (nowElapsedMs - startedAt)
                        .coerceAtLeast(0L)
                }
            } else {
                0L
            }

        return (
                completedActiveDurationMs +
                        activeSegmentDuration
                ).coerceAtLeast(0L)
    }

    fun snapshot(
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): DrivingSession? {
        val currentSessionId = sessionId ?: return null

        return DrivingSession(
            id = currentSessionId,
            startedAtEpochMs = sessionStartedAtEpochMs,
            effectiveDurationMs = currentEffectiveDurationMs(
                nowElapsedMs = nowElapsedMs
            ),
            events = completedEvents.toList(),
            activeEvent = activeEvent
        )
    }

    fun endSession(
        nowEpochMs: Long = System.currentTimeMillis(),
        nowElapsedMs: Long = SystemClock.elapsedRealtime()
    ): DrivingSession? {
        val currentSessionId = sessionId ?: return null

        if (!isPaused) {
            resolveActiveEvent(
                nowEpochMs = nowEpochMs,
                nowElapsedMs = nowElapsedMs
            )

            closeActiveSegment(
                nowElapsedMs = nowElapsedMs
            )
        }

        val finishedSession = DrivingSession(
            id = currentSessionId,
            startedAtEpochMs = sessionStartedAtEpochMs,
            endedAtEpochMs = nowEpochMs,
            effectiveDurationMs = completedActiveDurationMs,
            events = completedEvents.toList(),
            activeEvent = null
        )

        clear()

        return finishedSession
    }

    private fun closeActiveSegment(
        nowElapsedMs: Long
    ) {
        val startedAt =
            activeSegmentStartedElapsedMs ?: return

        completedActiveDurationMs +=
            (nowElapsedMs - startedAt)
                .coerceAtLeast(0L)

        activeSegmentStartedElapsedMs = null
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

        completedActiveDurationMs = 0L
        activeSegmentStartedElapsedMs = null
        isPaused = false
    }
}