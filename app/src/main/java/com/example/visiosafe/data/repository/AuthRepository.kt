package com.example.visiosafe.data.repository

import com.example.visiosafe.data.remote.ApiClient
import com.example.visiosafe.data.remote.auth.AuthApi
import com.example.visiosafe.data.remote.auth.LoginRequest
import com.example.visiosafe.data.remote.auth.RefreshTokenRequest
import com.example.visiosafe.data.remote.auth.RegisterRequest
import com.example.visiosafe.data.remote.auth.TokenPairResponseDto
import com.example.visiosafe.data.remote.auth.UserResponseDto
import com.google.gson.JsonParser
import java.io.IOException
import retrofit2.Response

sealed interface AuthResult<out T> {

    data class Success<T>(
        val data: T
    ) : AuthResult<T>

    data class Failure(
        val message: String,
        val statusCode: Int? = null
    ) : AuthResult<Nothing>
}

class AuthRepository(
    private val authApi: AuthApi = ApiClient.authApi
) {

    suspend fun register(
        email: String,
        password: String
    ): AuthResult<UserResponseDto> {
        return execute {
            authApi.register(
                RegisterRequest(
                    email = email.trim(),
                    password = password
                )
            )
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): AuthResult<TokenPairResponseDto> {
        return execute {
            authApi.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
        }
    }

    suspend fun logout(
        refreshToken: String
    ): AuthResult<Unit> {
        return try {
            val response = authApi.logout(
                RefreshTokenRequest(
                    refreshToken = refreshToken
                )
            )

            if (response.isSuccessful) {
                AuthResult.Success(Unit)
            } else {
                AuthResult.Failure(
                    message = extractErrorMessage(response),
                    statusCode = response.code()
                )
            }
        } catch (_: IOException) {
            AuthResult.Failure(
                message = "No se pudo cerrar la sesión en el servidor."
            )
        } catch (_: Exception) {
            AuthResult.Failure(
                message = "Ocurrió un error al cerrar sesión."
            )
        }
    }

    suspend fun refresh(
        refreshToken: String
    ): AuthResult<TokenPairResponseDto> {
        return execute {
            authApi.refresh(
                RefreshTokenRequest(
                    refreshToken = refreshToken
                )
            )
        }
    }

    suspend fun getCurrentUser(
        accessToken: String
    ): AuthResult<UserResponseDto> {
        if (accessToken.isBlank()) {
            return AuthResult.Failure(
                message = "No hay una sesión activa."
            )
        }

        return execute {
            authApi.getMe(
                authorization = "Bearer $accessToken"
            )
        }
    }

    private suspend fun <T> execute(
        request: suspend () -> Response<T>
    ): AuthResult<T> {
        return try {
            val response = request()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                AuthResult.Success(body)
            } else {
                AuthResult.Failure(
                    message = extractErrorMessage(response),
                    statusCode = response.code()
                )
            }
        } catch (_: IOException) {
            AuthResult.Failure(
                message = "No se pudo conectar con VisioSafe. " +
                        "Verifica tu conexión e inténtalo nuevamente."
            )
        } catch (_: Exception) {
            AuthResult.Failure(
                message = "Ocurrió un error inesperado. " +
                        "Inténtalo nuevamente."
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
            return "El servidor no pudo completar la operación."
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

            detail.isJsonArray -> {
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
            }

            else ->
                "El servidor devolvió una respuesta no válida."
        }
    }
}