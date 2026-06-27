package com.example.visiosafe.data.auth

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.visiosafe.data.security.EncryptedValue
import com.example.visiosafe.data.security.SessionCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.authSessionDataStore by preferencesDataStore(
    name = "visiosafe_auth_session"
)

class SecureSessionStore(
    context: Context,
    private val sessionCipher: SessionCipher = SessionCipher()
) {
    private val appContext = context.applicationContext

    val session: Flow<AuthSession?> =
        appContext.authSessionDataStore.data.map { preferences ->
            preferences.toAuthSessionOrNull()
        }

    suspend fun save(
        session: AuthSession
    ) {
        val encryptedAccessToken = sessionCipher.encrypt(
            session.accessToken
        )

        val encryptedRefreshToken = sessionCipher.encrypt(
            session.refreshToken
        )

        appContext.authSessionDataStore.edit { preferences ->
            preferences[Keys.USER_ID] = session.userId
            preferences[Keys.EMAIL] = session.email

            preferences[Keys.ACCESS_TOKEN] =
                encryptedAccessToken.cipherText

            preferences[Keys.ACCESS_TOKEN_IV] =
                encryptedAccessToken.initializationVector

            preferences[Keys.ACCESS_TOKEN_EXPIRES_AT] =
                session.accessTokenExpiresAtEpochMs

            preferences[Keys.REFRESH_TOKEN] =
                encryptedRefreshToken.cipherText

            preferences[Keys.REFRESH_TOKEN_IV] =
                encryptedRefreshToken.initializationVector

            preferences[Keys.REFRESH_TOKEN_EXPIRES_AT] =
                session.refreshTokenExpiresAtEpochMs
        }
    }

    suspend fun clear() {
        appContext.authSessionDataStore.edit { preferences ->
            preferences.clearSessionValues()
        }
    }

    private fun Preferences.toAuthSessionOrNull(): AuthSession? {
        val userId = this[Keys.USER_ID] ?: return null
        val email = this[Keys.EMAIL] ?: return null

        val encryptedAccessToken =
            this[Keys.ACCESS_TOKEN] ?: return null

        val accessTokenIv =
            this[Keys.ACCESS_TOKEN_IV] ?: return null

        val accessTokenExpiresAt =
            this[Keys.ACCESS_TOKEN_EXPIRES_AT] ?: return null

        val encryptedRefreshToken =
            this[Keys.REFRESH_TOKEN] ?: return null

        val refreshTokenIv =
            this[Keys.REFRESH_TOKEN_IV] ?: return null

        val refreshTokenExpiresAt =
            this[Keys.REFRESH_TOKEN_EXPIRES_AT] ?: return null

        return runCatching {
            AuthSession(
                userId = userId,
                email = email,

                accessToken = sessionCipher.decrypt(
                    EncryptedValue(
                        cipherText = encryptedAccessToken,
                        initializationVector = accessTokenIv
                    )
                ),

                accessTokenExpiresAtEpochMs =
                    accessTokenExpiresAt,

                refreshToken = sessionCipher.decrypt(
                    EncryptedValue(
                        cipherText = encryptedRefreshToken,
                        initializationVector = refreshTokenIv
                    )
                ),

                refreshTokenExpiresAtEpochMs =
                    refreshTokenExpiresAt
            )
        }.getOrNull()
    }

    private fun androidx.datastore.preferences.core.MutablePreferences
            .clearSessionValues() {

        remove(Keys.USER_ID)
        remove(Keys.EMAIL)

        remove(Keys.ACCESS_TOKEN)
        remove(Keys.ACCESS_TOKEN_IV)
        remove(Keys.ACCESS_TOKEN_EXPIRES_AT)

        remove(Keys.REFRESH_TOKEN)
        remove(Keys.REFRESH_TOKEN_IV)
        remove(Keys.REFRESH_TOKEN_EXPIRES_AT)
    }

    private object Keys {
        val USER_ID =
            intPreferencesKey("auth_user_id")

        val EMAIL =
            stringPreferencesKey("auth_email")

        val ACCESS_TOKEN =
            stringPreferencesKey("auth_access_token")

        val ACCESS_TOKEN_IV =
            stringPreferencesKey("auth_access_token_iv")

        val ACCESS_TOKEN_EXPIRES_AT =
            longPreferencesKey(
                "auth_access_token_expires_at"
            )

        val REFRESH_TOKEN =
            stringPreferencesKey("auth_refresh_token")

        val REFRESH_TOKEN_IV =
            stringPreferencesKey("auth_refresh_token_iv")

        val REFRESH_TOKEN_EXPIRES_AT =
            longPreferencesKey(
                "auth_refresh_token_expires_at"
            )
    }
}