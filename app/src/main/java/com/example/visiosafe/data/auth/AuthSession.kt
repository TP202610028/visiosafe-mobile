package com.example.visiosafe.data.auth

data class AuthSession(
    val userId: Int,
    val email: String,

    val accessToken: String,
    val accessTokenExpiresAtEpochMs: Long,

    val refreshToken: String,
    val refreshTokenExpiresAtEpochMs: Long
) {
    fun hasUsableAccessToken(
        nowEpochMs: Long = System.currentTimeMillis()
    ): Boolean {
        return accessTokenExpiresAtEpochMs >
                nowEpochMs + 30_000L
    }

    fun hasUsableRefreshToken(
        nowEpochMs: Long = System.currentTimeMillis()
    ): Boolean {
        return refreshTokenExpiresAtEpochMs >
                nowEpochMs + 30_000L
    }
}