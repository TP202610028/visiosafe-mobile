package com.example.visiosafe.dms

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class DriverAlertFeedbackManager(
    context: Context
) {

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

    fun trigger(
        status: DriverStatus,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ) {
        cancel()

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
                        0, 300, 90, 300,
                        90, 300, 90, 300
                    ),
                    toneDurationMs = 900
                )
            }
        }

        feedback ?: return

        if (vibrationEnabled) {
            vibrate(feedback.vibrationPattern)
        }

        if (soundEnabled) {
            toneGenerator.startTone(
                ToneGenerator.TONE_PROP_BEEP,
                feedback.toneDurationMs
            )
        }
    }

    fun cancel() {
        vibrator?.cancel()
        toneGenerator.stopTone()
    }

    fun release() {
        cancel()
        toneGenerator.release()
    }

    private fun vibrate(
        pattern: LongArray
    ) {
        val deviceVibrator = vibrator ?: return

        if (!deviceVibrator.hasVibrator()) {
            return
        }

        deviceVibrator.vibrate(
            VibrationEffect.createWaveform(
                pattern,
                -1
            )
        )
    }

    private data class AlertFeedback(
        val vibrationPattern: LongArray,
        val toneDurationMs: Int
    )
}