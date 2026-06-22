package com.example.visiosafe.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.visiosafe.camera.UserCalibration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.visioSafeDataStore by preferencesDataStore(
    name = "visiosafe_preferences"
)

data class AppStartupState(
    val onboardingCompleted: Boolean = false,
    val privacyAccepted: Boolean = false,
    val calibration: UserCalibration? = null,
    val calibrationSavedAtEpochMs: Long? = null
) {
    val hasValidCalibration: Boolean
        get() = calibration != null

    val canOpenDashboard: Boolean
        get() = onboardingCompleted &&
                privacyAccepted &&
                hasValidCalibration
}

data class DriverMonitoringSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
)

class AppPreferencesRepository(
    private val context: Context
) {

    val startupState: Flow<AppStartupState> =
        context.visioSafeDataStore.data.map { preferences ->
            AppStartupState(
                onboardingCompleted =
                    preferences[Keys.ONBOARDING_COMPLETED] ?: false,

                privacyAccepted =
                    preferences[Keys.PRIVACY_ACCEPTED] ?: false,

                calibration = preferences.readCalibration(),

                calibrationSavedAtEpochMs =
                    preferences[Keys.CALIBRATION_SAVED_AT]
            )
        }

    val monitoringSettings: Flow<DriverMonitoringSettings> =
        context.visioSafeDataStore.data.map { preferences ->
            DriverMonitoringSettings(
                soundEnabled =
                    preferences[Keys.SOUND_ENABLED] ?: true,

                vibrationEnabled =
                    preferences[Keys.VIBRATION_ENABLED] ?: true
            )
        }

    suspend fun markOnboardingCompleted() {
        context.visioSafeDataStore.edit { preferences ->
            preferences[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun acceptPrivacy() {
        context.visioSafeDataStore.edit { preferences ->
            preferences[Keys.PRIVACY_ACCEPTED] = true
        }
    }

    suspend fun saveCalibration(
        calibration: UserCalibration
    ) {
        require(calibration.faceMatrixBase.size >= 16) {
            "La matriz facial de calibración no es válida."
        }

        context.visioSafeDataStore.edit { preferences ->
            preferences[Keys.CALIBRATION_COMPLETED] = true
            preferences[Keys.CALIBRATION_VERSION] = 1
            preferences[Keys.CALIBRATION_SAVED_AT] =
                System.currentTimeMillis()

            preferences[Keys.EAR_BASE] = calibration.earBase
            preferences[Keys.MAR_BASE] = calibration.marBase

            preferences[Keys.YAW_BASE] = calibration.yawBase
            preferences[Keys.PITCH_BASE] = calibration.pitchBase
            preferences[Keys.ROLL_BASE] = calibration.rollBase

            preferences[Keys.CENTER_X_BASE] = calibration.centerXBase
            preferences[Keys.CENTER_Y_BASE] = calibration.centerYBase

            preferences[Keys.FACE_MATRIX_BASE] =
                calibration.faceMatrixBase.joinToString(",")
        }
    }

    suspend fun clearCalibration() {
        context.visioSafeDataStore.edit { preferences ->
            preferences.removeCalibrationValues()
        }
    }

    private fun Preferences.readCalibration(): UserCalibration? {
        val calibrationCompleted =
            this[Keys.CALIBRATION_COMPLETED] ?: false

        if (!calibrationCompleted) {
            return null
        }

        val earBase = this[Keys.EAR_BASE] ?: return null
        val marBase = this[Keys.MAR_BASE] ?: return null

        val yawBase = this[Keys.YAW_BASE] ?: return null
        val pitchBase = this[Keys.PITCH_BASE] ?: return null
        val rollBase = this[Keys.ROLL_BASE] ?: return null

        val centerXBase = this[Keys.CENTER_X_BASE] ?: return null
        val centerYBase = this[Keys.CENTER_Y_BASE] ?: return null

        val faceMatrixBase =
            this[Keys.FACE_MATRIX_BASE]
                ?.split(",")
                ?.mapNotNull { value ->
                    value.trim().toFloatOrNull()
                }
                .orEmpty()

        if (faceMatrixBase.size < 16) {
            return null
        }

        return UserCalibration(
            earBase = earBase,
            marBase = marBase,
            yawBase = yawBase,
            pitchBase = pitchBase,
            rollBase = rollBase,
            centerXBase = centerXBase,
            centerYBase = centerYBase,
            faceMatrixBase = faceMatrixBase
        )
    }

    private fun MutablePreferences.removeCalibrationValues() {
        remove(Keys.CALIBRATION_COMPLETED)
        remove(Keys.CALIBRATION_VERSION)
        remove(Keys.CALIBRATION_SAVED_AT)

        remove(Keys.EAR_BASE)
        remove(Keys.MAR_BASE)

        remove(Keys.YAW_BASE)
        remove(Keys.PITCH_BASE)
        remove(Keys.ROLL_BASE)

        remove(Keys.CENTER_X_BASE)
        remove(Keys.CENTER_Y_BASE)

        remove(Keys.FACE_MATRIX_BASE)
    }

    private object Keys {
        val ONBOARDING_COMPLETED =
            booleanPreferencesKey("onboarding_completed")

        val PRIVACY_ACCEPTED =
            booleanPreferencesKey("privacy_accepted")

        val CALIBRATION_COMPLETED =
            booleanPreferencesKey("calibration_completed")

        val CALIBRATION_VERSION =
            intPreferencesKey("calibration_version")

        val CALIBRATION_SAVED_AT =
            longPreferencesKey("calibration_saved_at")

        val EAR_BASE =
            floatPreferencesKey("ear_base")

        val MAR_BASE =
            floatPreferencesKey("mar_base")

        val YAW_BASE =
            floatPreferencesKey("yaw_base")

        val PITCH_BASE =
            floatPreferencesKey("pitch_base")

        val ROLL_BASE =
            floatPreferencesKey("roll_base")

        val CENTER_X_BASE =
            floatPreferencesKey("center_x_base")

        val CENTER_Y_BASE =
            floatPreferencesKey("center_y_base")

        val FACE_MATRIX_BASE =
            stringPreferencesKey("face_matrix_base")

        val SOUND_ENABLED =
            booleanPreferencesKey("sound_enabled")

        val VIBRATION_ENABLED =
            booleanPreferencesKey("vibration_enabled")
    }

    suspend fun setSoundEnabled(
        enabled: Boolean
    ) {
        context.visioSafeDataStore.edit { preferences ->
            preferences[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setVibrationEnabled(
        enabled: Boolean
    ) {
        context.visioSafeDataStore.edit { preferences ->
            preferences[Keys.VIBRATION_ENABLED] = enabled
        }
    }
}