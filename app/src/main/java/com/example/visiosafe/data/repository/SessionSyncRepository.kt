package com.example.visiosafe.data.repository

import com.example.visiosafe.data.local.relation.SessionWithEvents
import com.example.visiosafe.data.remote.ApiClient
import com.example.visiosafe.data.remote.sync.SyncApi
import com.example.visiosafe.data.remote.sync.SyncDriverEventRequestDto
import com.example.visiosafe.data.remote.sync.SyncDrivingSessionRequestDto
import com.example.visiosafe.data.remote.sync.SyncSessionsRequestDto
import com.example.visiosafe.data.remote.sync.SyncSessionsResponseDto
import com.google.gson.JsonParser
import java.io.IOException
import java.util.UUID
import retrofit2.Response
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SessionSyncResult {

    data object NoPendingSessions : SessionSyncResult

    data class Success(
        val synchronizedSessionsCount: Int
    ) : SessionSyncResult

    data class Failure(
        val message: String,
        val statusCode: Int? = null,
        val synchronizedSessionsCount: Int = 0,
        val requiresLogin: Boolean = false
    ) : SessionSyncResult
}

class SessionSyncRepository(
    private val sessionRepository: SessionRepository,
    private val authSessionRepository: AuthSessionRepository,
    private val syncApi: SyncApi = ApiClient.syncApi
) {
    private val syncMutex = Mutex()

    suspend fun syncPendingSessions(
        ownerUserId: Int
    ): SessionSyncResult {
        return syncMutex.withLock {
            syncPendingSessionsInternal(
                ownerUserId = ownerUserId
            )
        }
    }

    private suspend fun syncPendingSessionsInternal(
        ownerUserId: Int
    ): SessionSyncResult {
        require(ownerUserId > 0)

        val pendingSessions = sessionRepository
            .getPendingSessionsWithEvents(
                ownerUserId = ownerUserId
            )

        if (pendingSessions.isEmpty()) {
            return SessionSyncResult.NoPendingSessions
        }

        var synchronizedCount = 0

        for (batch in pendingSessions.chunked(50)) {
            val request = try {
                SyncSessionsRequestDto(
                    sessions = batch.map {
                        it.toSyncRequest()
                    }
                )
            } catch (exception: IllegalArgumentException) {
                return SessionSyncResult.Failure(
                    message = exception.message
                        ?: "Existe una sesión local con identificador inválido.",
                    synchronizedSessionsCount = synchronizedCount
                )
            }

            when (val result = uploadBatch(request)) {
                is BatchUploadResult.Success -> {
                    val expectedIds = batch
                        .map { it.session.sessionId }
                        .toSet()

                    val confirmedIds = (
                            result.response.createdSessionIds +
                                    result.response.alreadySyncedSessionIds
                            )
                        .distinct()
                        .filter { it in expectedIds }

                    if (confirmedIds.size != expectedIds.size) {
                        return SessionSyncResult.Failure(
                            message = "El servidor no confirmó todos los turnos enviados.",
                            synchronizedSessionsCount = synchronizedCount
                        )
                    }

                    sessionRepository.markSessionsAsSynced(
                        ownerUserId = ownerUserId,
                        sessionIds = confirmedIds,
                        syncedAtEpochMs =
                            System.currentTimeMillis()
                    )

                    synchronizedCount += confirmedIds.size
                }

                is BatchUploadResult.Failure -> {
                    return SessionSyncResult.Failure(
                        message = result.message,
                        statusCode = result.statusCode,
                        synchronizedSessionsCount =
                            synchronizedCount,
                        requiresLogin =
                            result.requiresLogin
                    )
                }
            }
        }

        return SessionSyncResult.Success(
            synchronizedSessionsCount = synchronizedCount
        )
    }

    private suspend fun uploadBatch(
        request: SyncSessionsRequestDto
    ): BatchUploadResult {
        val accessToken = when (
            val tokenResult =
                authSessionRepository.getValidAccessToken()
        ) {
            is AuthResult.Success -> {
                tokenResult.data
            }

            is AuthResult.Failure -> {
                return BatchUploadResult.Failure(
                    message = tokenResult.message,
                    statusCode = tokenResult.statusCode,
                    requiresLogin =
                        tokenResult.statusCode == 401
                )
            }
        }

        return try {
            var response = syncApi.syncSessions(
                authorization = "Bearer $accessToken",
                request = request
            )

            /*
             * El access token podría haber sido invalidado
             * aunque aún no haya llegado a su hora local de expiración.
             * Se intenta renovar una sola vez y se reintenta el lote.
             */
            if (response.code() == 401) {
                val refreshResult =
                    authSessionRepository
                        .refreshCurrentSession()

                val refreshedAccessToken = when (refreshResult) {
                    is AuthResult.Success -> {
                        refreshResult.data.accessToken
                    }

                    is AuthResult.Failure -> {
                        return BatchUploadResult.Failure(
                            message = refreshResult.message,
                            statusCode = refreshResult.statusCode,
                            requiresLogin =
                                refreshResult.statusCode == 401
                        )
                    }
                }

                response = syncApi.syncSessions(
                    authorization =
                        "Bearer $refreshedAccessToken",
                    request = request
                )
            }

            response.toBatchUploadResult()
        } catch (_: IOException) {
            BatchUploadResult.Failure(
                message = "No se pudo conectar con VisioSafe. " +
                        "El turno seguirá pendiente de sincronización."
            )
        } catch (_: Exception) {
            BatchUploadResult.Failure(
                message = "Ocurrió un error al sincronizar el historial."
            )
        }
    }

    private fun Response<SyncSessionsResponseDto>
            .toBatchUploadResult(): BatchUploadResult {

        val responseBody = body()

        if (isSuccessful && responseBody != null) {
            return BatchUploadResult.Success(
                response = responseBody
            )
        }

        return BatchUploadResult.Failure(
            message = extractErrorMessage(this),
            statusCode = code(),
            requiresLogin = code() == 401
        )
    }

    private fun SessionWithEvents.toSyncRequest():
            SyncDrivingSessionRequestDto {

        validateUuid(
            value = session.sessionId,
            fieldName = "sessionId"
        )

        val eventRequests = events.map { event ->
            validateUuid(
                value = event.eventId,
                fieldName = "eventId"
            )

            SyncDriverEventRequestDto(
                clientEventId = event.eventId,
                status = event.status,
                severity = event.severity,
                startedAtEpochMs = event.startedAtEpochMs,
                endedAtEpochMs = event.endedAtEpochMs,
                durationMs = event.durationMs,
                acknowledgedAtEpochMs =
                    event.acknowledgedAtEpochMs
            )
        }

        return SyncDrivingSessionRequestDto(
            clientSessionId = session.sessionId,
            startedAtEpochMs = session.startedAtEpochMs,
            endedAtEpochMs = session.endedAtEpochMs,
            totalDurationMs = session.totalDurationMs,
            totalEvents = session.totalEvents,
            totalRiskDurationMs =
                session.totalRiskDurationMs,
            safetyScore = session.safetyScore,
            safetyLevel = session.safetyLevel,
            dominantEventStatus =
                session.dominantEventStatus,
            events = eventRequests
        )
    }

    private fun validateUuid(
        value: String,
        fieldName: String
    ) {
        try {
            UUID.fromString(value)
        } catch (_: IllegalArgumentException) {
            throw IllegalArgumentException(
                "El valor $fieldName no tiene formato UUID."
            )
        }
    }

    private fun extractErrorMessage(
        response: Response<*>
    ): String {
        val rawError = runCatching {
            response.errorBody()?.string()
        }.getOrNull().orEmpty()

        if (rawError.isBlank()) {
            return "El servidor no pudo completar la sincronización."
        }

        val detail = runCatching {
            JsonParser
                .parseString(rawError)
                .asJsonObject
                .get("detail")
        }.getOrNull()

        return when {
            detail == null ->
                "El servidor devolvió una respuesta no válida."

            detail.isJsonPrimitive ->
                detail.asString

            detail.isJsonArray ->
                detail.asJsonArray
                    .firstOrNull()
                    ?.let { item ->
                        runCatching {
                            item.asJsonObject
                                .get("msg")
                                ?.asString
                        }.getOrNull()
                    }
                    ?: "Los datos enviados no son válidos."

            else ->
                "El servidor devolvió una respuesta no válida."
        }
    }

    private sealed interface BatchUploadResult {

        data class Success(
            val response: SyncSessionsResponseDto
        ) : BatchUploadResult

        data class Failure(
            val message: String,
            val statusCode: Int? = null,
            val requiresLogin: Boolean = false
        ) : BatchUploadResult
    }
}