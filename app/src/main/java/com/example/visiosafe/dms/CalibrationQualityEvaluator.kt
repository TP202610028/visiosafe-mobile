package com.example.visiosafe.dms

import android.os.SystemClock
import com.example.visiosafe.camera.FaceMetrics
import com.example.visiosafe.camera.utils.calculateHeadDeviationDegrees
import kotlin.math.abs

data class CalibrationQualityResult(
    val canTakeSample: Boolean,
    val resetSamples: Boolean,
    val progress: Float,
    val message: String
) {
    val isComplete: Boolean
        get() = progress >= 1f
}

class CalibrationQualityEvaluator(
    private val requiredStableDurationMs: Long = 4_000L,
    private val maxCenterDriftX: Float = 0.035f,
    private val maxCenterDriftY: Float = 0.045f,
    private val maxPoseDeviationDegrees: Float = 6f
) {

    private var stableStartedAt: Long? = null

    private var referenceCenterX = 0f
    private var referenceCenterY = 0f
    private var referenceMatrix: List<Float> = emptyList()

    fun evaluate(
        metrics: FaceMetrics,
        now: Long = SystemClock.elapsedRealtime()
    ): CalibrationQualityResult {

        val faceUsable =
            metrics.detected &&
                    metrics.ear > 0f &&
                    metrics.mar > 0f &&
                    metrics.faceMatrix.size >= 16 &&
                    metrics.centerX in 0.05f..0.95f &&
                    metrics.centerY in 0.05f..0.95f

        if (!faceUsable) {
            clearReference()

            return CalibrationQualityResult(
                canTakeSample = false,
                resetSamples = true,
                progress = 0f,
                message = "Asegure que su rostro, ojos y boca sean visibles."
            )
        }

        if (stableStartedAt == null) {
            return startNewStableWindow(
                metrics = metrics,
                now = now,
                message = "Mantenga su postura normal de conducción."
            )
        }

        val deltaX = abs(metrics.centerX - referenceCenterX)
        val deltaY = abs(metrics.centerY - referenceCenterY)

        val poseDeviation = calculateHeadDeviationDegrees(
            currentMatrix = metrics.faceMatrix,
            baseMatrix = referenceMatrix
        )

        val isStable =
            deltaX <= maxCenterDriftX &&
                    deltaY <= maxCenterDriftY &&
                    poseDeviation <= maxPoseDeviationDegrees

        if (!isStable) {
            return startNewStableWindow(
                metrics = metrics,
                now = now,
                message = "Mantenga la cabeza y el dispositivo estables."
            )
        }

        val elapsed = now - (stableStartedAt ?: now)

        val progress =
            (elapsed.toFloat() / requiredStableDurationMs.toFloat())
                .coerceIn(0f, 1f)

        return CalibrationQualityResult(
            canTakeSample = true,
            resetSamples = false,
            progress = progress,
            message =
                if (progress >= 1f) {
                    "Calibración validada correctamente."
                } else {
                    "Mantenga la postura estable..."
                }
        )
    }

    private fun startNewStableWindow(
        metrics: FaceMetrics,
        now: Long,
        message: String
    ): CalibrationQualityResult {

        stableStartedAt = now
        referenceCenterX = metrics.centerX
        referenceCenterY = metrics.centerY
        referenceMatrix = metrics.faceMatrix.toList()

        return CalibrationQualityResult(
            canTakeSample = true,
            resetSamples = true,
            progress = 0f,
            message = message
        )
    }

    private fun clearReference() {
        stableStartedAt = null
        referenceCenterX = 0f
        referenceCenterY = 0f
        referenceMatrix = emptyList()
    }

    fun reset() {
        clearReference()
    }
}