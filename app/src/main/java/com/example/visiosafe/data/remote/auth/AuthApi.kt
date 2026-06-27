package com.example.visiosafe.data.remote.auth

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<UserResponseDto>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<TokenPairResponseDto>

    @POST("auth/refresh")
    suspend fun refresh(
        @Body request: RefreshTokenRequest
    ): Response<TokenPairResponseDto>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequest
    ): Response<Unit>

    @GET("auth/me")
    suspend fun getMe(
        @Header("Authorization")
        authorization: String
    ): Response<UserResponseDto>
}