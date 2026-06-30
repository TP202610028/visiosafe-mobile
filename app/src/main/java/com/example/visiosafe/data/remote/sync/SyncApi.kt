package com.example.visiosafe.data.remote.sync

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface SyncApi {

    @POST("sync/sessions")
    suspend fun syncSessions(
        @Header("Authorization")
        authorization: String,

        @Body request: SyncSessionsRequestDto
    ): Response<SyncSessionsResponseDto>

    @DELETE("sync/sessions/{client_session_id}")
    suspend fun deleteSession(
        @Header("Authorization")
        authorization: String,

        @Path("client_session_id")
        clientSessionId: String
    ): Response<Unit>
}