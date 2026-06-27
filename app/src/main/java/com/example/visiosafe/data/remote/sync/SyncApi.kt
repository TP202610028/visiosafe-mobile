package com.example.visiosafe.data.remote.sync

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SyncApi {

    @POST("sync/sessions")
    suspend fun syncSessions(
        @Header("Authorization")
        authorization: String,

        @Body request: SyncSessionsRequestDto
    ): Response<SyncSessionsResponseDto>
}