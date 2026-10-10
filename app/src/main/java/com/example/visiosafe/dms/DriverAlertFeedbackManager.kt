
package com.example.visiosafe.dms

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.example.visiosafe.R

private const val CRITICAL_ALERT_CYCLE_MS = 1_800L
private const val CRITICAL_TONE_DURATION_MS = 700
private const val TAG = "DriverAlertFeedback"

class DriverAlertFeedbackManager(context: Context) {

    private val appContext = context.applicationContext

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(
                VibratorManager::class.java
            )?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(
                Context.VIBRATOR_SERVICE
            ) as? Vibrator
        }

    private val toneGenerator = ToneGenerator(
        AudioManager.STREAM_ALARM,
        90
    )

    private val feedbackHandler = Handler(
        Looper.getMainLooper()
    )

    private var criticalMediaPlayer: MediaPlayer? = null
    private var activeStatus: DriverStatus? = null
    private var lastSoundEnabled: Boolean? = null
    private var lastVibrationEnabled: Boolean? = null
    private var released = false

    private val criticalToneLoop = object : Runnable {
        override fun run() {
            if (
                released ||
                activeStatus != DriverStatus.MICROSLEEP ||
                lastSoundEnabled != true
            ) {
                return
            }

            toneGenerator.startTone(
                ToneGenerator.TONE_PROP_BEEP,
                CRITICAL_TONE_DURATION_MS
            )

            feedbackHandler.postDelayed(
                this,
                CRITICAL_ALERT_CYCLE_MS
            )
        }
    }

    fun trigger(
        status: DriverStatus,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ) {
        if (released) {
            Log.w(TAG, "Se ignoró una alerta después de release()")
            return
        }

        // Evita reiniciar la alerta mientras persista
        // el mismo microsueño con las mismas preferencias.
        if (
            status == DriverStatus.MICROSLEEP &&
            activeStatus == DriverStatus.MICROSLEEP &&
            lastSoundEnabled == soundEnabled &&
            lastVibrationEnabled == vibrationEnabled
        ) {
            return
        }

        cancel()

        activeStatus = status
        lastSoundEnabled = soundEnabled
        lastVibrationEnabled = vibrationEnabled

        val feedback = when (status) {
            DriverStatus.ATTENTIVE -> null

            DriverStatus.YAWN,
            DriverStatus.DISTRACTION,
            DriverStatus.OUT_OF_FRAME -> {
                AlertFeedback(
                    vibrationPattern = longArrayOf(
                        0, 160, 120, 160
                    ),
                    toneDurationMs = 350
                )
            }

            DriverStatus.FACE_MISSING,
            DriverStatus.FATIGUE -> {
                AlertFeedback(
                    vibrationPattern = longArrayOf(
                        0, 220, 100, 220, 100, 220
                    ),
                    toneDurationMs = 600
                )
            }

            DriverStatus.MICROSLEEP -> {
                AlertFeedback(
                    vibrationPattern = longArrayOf(
                        0, 280, 120, 280,
                        120, 280, 720
                    ),
                    toneDurationMs = CRITICAL_TONE_DURATION_MS,
                    repeatVibration = true,
                    repeatSound = true
                )
            }
        }

        feedback ?: return

        if (vibrationEnabled) {
            vibrate(
                pattern = feedback.vibrationPattern,
                repeat = feedback.repeatVibration
            )
        }

        if (soundEnabled) {
            if (feedback.repeatSound) {
                startCriticalAlarmSound()
            } else {
                toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP,
                    feedback.toneDurationMs
                )
            }
        }
    }

    fun cancel() {
        if (released) return

        feedbackHandler.removeCallbacks(
            criticalToneLoop
        )

        stopCriticalMediaPlayer()

        vibrator?.cancel()
        toneGenerator.stopTone()

        activeStatus = null
        lastSoundEnabled = null
        lastVibrationEnabled = null
    }

    fun release() {
        if (released) return

        cancel()
        released = true
        toneGenerator.release()
    }

    private fun startCriticalAlarmSound() {
        if (
            released ||
            activeStatus != DriverStatus.MICROSLEEP ||
            lastSoundEnabled != true
        ) {
            return
        }

        val currentPlayer = criticalMediaPlayer

        if (currentPlayer != null) {
            try {
                if (currentPlayer.isPlaying) return
            } catch (_: IllegalStateException) {
                // El reproductor dejó de estar disponible.
            }

            stopCriticalMediaPlayer()
        }

        feedbackHandler.removeCallbacks(criticalToneLoop)
        toneGenerator.stopTone()

        try {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(
                    AudioAttributes.CONTENT_TYPE_SONIFICATION
                )
                .build()

            val player = MediaPlayer.create(
                appContext,
                R.raw.visiosafe_microsleep_alarm,
                audioAttributes,
                0
            )

            if (player == null) {
                Log.e(TAG, "No se pudo cargar el WAV de microsueño")
                startCriticalToneLoop()
                return
            }

            player.isLooping = true

            player.setOnErrorListener { failedPlayer, what, extra ->
                Log.e(
                    TAG,
                    "Error de MediaPlayer: what=$what, extra=$extra"
                )

                feedbackHandler.post {
                    if (criticalMediaPlayer === failedPlayer) {
                        criticalMediaPlayer = null

                        try {
                            failedPlayer.release()
                        } catch (_: Exception) {
                        }

                        // Alternativa: recuperar el pitido crítico.
                        if (
                            !released &&
                            activeStatus == DriverStatus.MICROSLEEP &&
                            lastSoundEnabled == true
                        ) {
                            startCriticalToneLoop()
                        }
                    }
                }

                true
            }

            criticalMediaPlayer = player
            player.start()

        } catch (e: Exception) {
            Log.e(
                TAG,
                "No se pudo iniciar la alarma personalizada",
                e
            )

            stopCriticalMediaPlayer()
            startCriticalToneLoop()
        }
    }

    private fun startCriticalToneLoop() {
        if (
            released ||
            activeStatus != DriverStatus.MICROSLEEP ||
            lastSoundEnabled != true
        ) {
            return
        }

        feedbackHandler.removeCallbacks(criticalToneLoop)

        toneGenerator.startTone(
            ToneGenerator.TONE_PROP_BEEP,
            CRITICAL_TONE_DURATION_MS
        )

        feedbackHandler.postDelayed(
            criticalToneLoop,
            CRITICAL_ALERT_CYCLE_MS
        )
    }

    private fun stopCriticalMediaPlayer() {
        val player = criticalMediaPlayer ?: return

        criticalMediaPlayer = null

        try {
            player.stop()
        } catch (_: IllegalStateException) {
            // Puede que el reproductor ya haya dejado ese estado.
        }

        try {
            player.release()
        } catch (e: Exception) {
            Log.w(TAG, "No se pudo liberar MediaPlayer", e)
        }
    }

    private fun vibrate(
        pattern: LongArray,
        repeat: Boolean
    ) {
        val deviceVibrator = vibrator ?: return

        if (!deviceVibrator.hasVibrator()) {
            return
        }

        val repeatIndex = if (repeat) 0 else -1

        deviceVibrator.vibrate(
            VibrationEffect.createWaveform(
                pattern,
                repeatIndex
            )
        )
    }

    private data class AlertFeedback(
        val vibrationPattern: LongArray,
        val toneDurationMs: Int,
        val repeatVibration: Boolean = false,
        val repeatSound: Boolean = false
    )
}
