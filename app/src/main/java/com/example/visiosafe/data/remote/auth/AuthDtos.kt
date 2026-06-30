package com.example.visiosafe.data.remote.auth

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class EmailRequest(
    val email: String
)

data class EmailCodeVerificationRequest(
    val email: String,
    val code: String
)

data class PasswordResetConfirmRequest(
    val email: String,
    val code: String,

    @SerializedName("new_password")
    val newPassword: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token")
    val refreshToken: String
)

data class EmailChallengeResponseDto(
    val message: String,
    val email: String,

    @SerializedName("expires_at")
    val expiresAt: String,

    @SerializedName("resend_available_at")
    val resendAvailableAt: String
)

data class GenericMessageResponseDto(
    val message: String
)

data class UserResponseDto(
    val id: Int,
    val email: String,

    @SerializedName("created_at")
    val createdAt: String
)

data class TokenPairResponseDto(
    @SerializedName("access_token")
    val accessToken: String,

    @SerializedName("refresh_token")
    val refreshToken: String,

    @SerializedName("token_type")
    val tokenType: String,

    @SerializedName("expires_in")
    val expiresInSeconds: Long,

    @SerializedName("refresh_expires_in")
    val refreshExpiresInSeconds: Long
)