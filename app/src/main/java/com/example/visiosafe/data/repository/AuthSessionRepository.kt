package com.example.visiosafe.data.repository

import android.content.Context
import com.example.visiosafe.data.auth.AuthSession
import com.example.visiosafe.data.auth.SecureSessionStore
import com.example.visiosafe.data.remote.auth.TokenPairResponseDto
import com.example.visiosafe.data.remote.auth.UserResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AuthSessionRepository(
    context: Context,
    private val authRepository: AuthRepository = AuthRepository(),
    private val sessionStore: SecureSessionStore =
        SecureSessionStore(context)
) {
    val session: Flow<AuthSession?> =
        sessionStore.session

    suspend fun login(
        email: String,
        password: String
    ): AuthResult<AuthSession> {
        val tokenResult = authRepository.login(
            email = email,
            password = password
        )

        if (tokenResult is AuthResult.Failure) {
            return tokenResult
        }

        val tokens =
            (tokenResult as AuthResult.Success).data

        val userResult = authRepository.getCurrentUser(
            accessToken = tokens.accessToken
        )

        if (userResult is AuthResult.Failure) {
            return userResult
        }

        val user =
            (userResult as AuthResult.Success).data

        val authSession = buildSession(
            user = user,
            tokens = tokens
        )

        sessionStore.save(authSession)

        return AuthResult.Success(authSession)
    }

    suspend fun registerAndLogin(
        email: String,
        password: String
    ): AuthResult<AuthSession> {
        val registerResult = authRepository.register(
            email = email,
            password = password
        )

        if (registerResult is AuthResult.Failure) {
            return registerResult
        }

        return login(
            email = email,
            password = password
        )
    }

    suspend fun refreshCurrentSession(): AuthResult<AuthSession> {
        val currentSession = sessionStore.session.first()

        if (currentSession == null) {
            return AuthResult.Failure(
                message = "No hay una sesión activa."
            )
        }

        val refreshResult = authRepository.refresh(
            refreshToken = currentSession.refreshToken
        )

        if (refreshResult is AuthResult.Failure) {
            if (refreshResult.statusCode == 401) {
                sessionStore.clear()
            }

            return refreshResult
        }

        val tokens =
            (refreshResult as AuthResult.Success).data

        val refreshedSession = currentSession.copy(
            accessToken = tokens.accessToken,
            accessTokenExpiresAtEpochMs =
                expiresAt(tokens.expiresInSeconds),

            refreshToken = tokens.refreshToken,
            refreshTokenExpiresAtEpochMs =
                expiresAt(
                    tokens.refreshExpiresInSeconds
                )
        )

        sessionStore.save(refreshedSession)

        return AuthResult.Success(refreshedSession)
    }

    suspend fun getValidAccessToken(): AuthResult<String> {
        val currentSession = sessionStore.session.first()

        if (currentSession == null) {
            return AuthResult.Failure(
                message = "No hay una sesión activa.",
                statusCode = 401
            )
        }

        if (currentSession.hasUsableAccessToken()) {
            return AuthResult.Success(
                currentSession.accessToken
            )
        }

        if (!currentSession.hasUsableRefreshToken()) {
            sessionStore.clear()

            return AuthResult.Failure(
                message = "Tu sesión venció. Inicia sesión nuevamente.",
                statusCode = 401
            )
        }

        return when (
            val refreshResult = refreshCurrentSession()
        ) {
            is AuthResult.Success -> {
                AuthResult.Success(
                    refreshResult.data.accessToken
                )
            }

            is AuthResult.Failure -> {
                refreshResult
            }
        }
    }

    suspend fun logout(): AuthResult<Unit> {
        val currentSession = sessionStore.session.first()

        /*
         * Se borra primero la sesión local para que el usuario
         * quede desconectado incluso si Render está dormido,
         * no hay internet o falla el cierre remoto.
         */
        sessionStore.clear()

        if (currentSession == null) {
            return AuthResult.Success(Unit)
        }

        return authRepository.logout(
            refreshToken = currentSession.refreshToken
        )
    }

    private fun buildSession(
        user: UserResponseDto,
        tokens: TokenPairResponseDto
    ): AuthSession {
        return AuthSession(
            userId = user.id,
            email = user.email,

            accessToken = tokens.accessToken,
            accessTokenExpiresAtEpochMs =
                expiresAt(tokens.expiresInSeconds),

            refreshToken = tokens.refreshToken,
            refreshTokenExpiresAtEpochMs =
                expiresAt(
                    tokens.refreshExpiresInSeconds
                )
        )
    }

    private fun expiresAt(
        secondsFromNow: Long
    ): Long {
        return System.currentTimeMillis() +
                secondsFromNow
                    .coerceAtLeast(0L)
                    .times(1_000L)
    }

    suspend fun clearLocalSession() {
        sessionStore.clear()
    }
}