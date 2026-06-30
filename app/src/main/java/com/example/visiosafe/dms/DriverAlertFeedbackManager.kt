package com.example.visiosafe.dms

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

private const val CRITICAL_ALERT_CYCLE_MS = 1_800L
private const val CRITICAL_TONE_DURATION_MS = 700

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

    private val feedbackHandler = Handler(
        Looper.getMainLooper()
    )

    private val criticalToneLoop = object : Runnable {
        override fun run() {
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
                startCriticalToneLoop()
            } else {
                toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP,
                    feedback.toneDurationMs
                )
            }
        }
    }

    fun cancel() {
        feedbackHandler.removeCallbacks(
            criticalToneLoop
        )

        vibrator?.cancel()
        toneGenerator.stopTone()
    }

    fun release() {
        cancel()
        toneGenerator.release()
    }

    private fun startCriticalToneLoop() {
        toneGenerator.startTone(
            ToneGenerator.TONE_PROP_BEEP,
            CRITICAL_TONE_DURATION_MS
        )

        feedbackHandler.postDelayed(
            criticalToneLoop,
            CRITICAL_ALERT_CYCLE_MS
        )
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