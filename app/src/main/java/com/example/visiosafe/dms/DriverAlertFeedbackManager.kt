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
            val manager =
                appContext.getSystemService(
                    VibratorManager::class.java
                )

            manager?.defaultVibrator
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

    fun trigger(status: DriverStatus) {
        when (status) {

            DriverStatus.ATTENTIVE -> Unit

            DriverStatus.YAWN,
            DriverStatus.DISTRACTION,
            DriverStatus.OUT_OF_FRAME -> {
                vibrate(
                    longArrayOf(0, 160, 120, 160)
                )

                toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP,
                    350
                )
            }

            DriverStatus.FACE_MISSING,
            DriverStatus.FATIGUE -> {
                vibrate(
                    longArrayOf(0, 220, 100, 220, 100, 220)
                )

                toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP,
                    600
                )
            }

            DriverStatus.MICROSLEEP -> {
                vibrate(
                    longArrayOf(
                        0,
                        300,
                        90,
                        300,
                        90,
                        300,
                        90,
                        300
                    )
                )

                toneGenerator.startTone(
                    ToneGenerator.TONE_PROP_BEEP,
                    900
                )
            }
        }
    }

    fun cancel() {
        vibrator?.cancel()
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
}