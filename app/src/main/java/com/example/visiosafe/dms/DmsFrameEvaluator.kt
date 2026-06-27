package com.example.visiosafe.dms

import android.os.SystemClock
import com.example.visiosafe.camera.FaceMetrics
import com.example.visiosafe.camera.UserCalibration
import com.example.visiosafe.camera.utils.calculateHeadDeviationDegrees
import kotlin.math.abs
import kotlin.math.max

data class DmsEvaluationResult(
    val status: DriverStatus,
    val eyeClosed: Boolean,
    val microsleep: Boolean,
    val eyeClosedDurationMs: Long,
    val mouthOpen: Boolean,
    val faceMissing: Boolean,
    val headDeviation: Boolean,
    val outOfFrame: Boolean
)

class DmsFrameEvaluator(
    private val fatigueDurationMs: Long = 1_200L,
    private val microsleepDurationMs: Long = 2_500L,
    private val yawnDurationMs: Long = 1_000L,
    private val faceMissingDurationMs: Long = 2_500L,
    private val outOfFrameDurationMs: Long = 2_000L,
    private val headDeviationDurationMs: Long = 1_500L,
    private val headDeviationEnterDegrees: Float = 14f,
    private val headDeviationExitDegrees: Float = 10f
) {

    private val earSmoother = Ema(alpha = 0.25f)
    private val marSmoother = Ema(alpha = 0.25f)
    private val centerXSmoother = Ema(alpha = 0.20f)
    private val centerYSmoother = Ema(alpha = 0.20f)
    private val headDeviationSmoother = Ema(alpha = 0.20f)

    private val eyeClosedTracker = DurationTracker()
    private val mouthOpenTracker = DurationTracker()
    private val faceMissingTracker = DurationTracker()
    private val outOfFrameTracker = DurationTracker()
    private val headDeviationTracker = DurationTracker()

    private var eyeClosedLatched = false
    private var mouthOpenLatched = false
    private var outOfFrameLatched = false
    private var headDeviationLatched = false

    init {
        require(microsleepDurationMs > fatigueDurationMs) {
            "El límite de microsueño debe ser mayor que el límite de fatiga."
        }
    }

    fun evaluate(
        metrics: FaceMetrics,
        calibration: UserCalibration?
    ): DmsEvaluationResult {

        val now = SystemClock.elapsedRealtime()

        if (!metrics.detected) {
            return evaluateMissingFace(now)
        }

        faceMissingTracker.reset()

        val earBase = calibration?.earBase ?: 0.18f
        val marBase = calibration?.marBase ?: 0.02f

        val smoothedEar = earSmoother.update(metrics.ear)
        val smoothedMar = marSmoother.update(metrics.mar)

        val smoothedCenterX = centerXSmoother.update(metrics.centerX)
        val smoothedCenterY = centerYSmoother.update(metrics.centerY)

        // Fatiga: histéresis para evitar cambios rápidos cerca del umbral.
        val eyeEnterThreshold = earBase * 0.55f
        val eyeExitThreshold = earBase * 0.65f

        if (!eyeClosedLatched && smoothedEar < eyeEnterThreshold) {
            eyeClosedLatched = true
        } else if (eyeClosedLatched && smoothedEar > eyeExitThreshold) {
            eyeClosedLatched = false
        }

        // Bostezo: MAR relativo a la calibración, con mínimo absoluto.
        val yawnEnterThreshold = max(
            marBase * 6f,
            0.18f
        )

        val yawnExitThreshold = yawnEnterThreshold * 0.70f

        if (!mouthOpenLatched && smoothedMar > yawnEnterThreshold) {
            mouthOpenLatched = true
        } else if (mouthOpenLatched && smoothedMar < yawnExitThreshold) {
            mouthOpenLatched = false
        }

        // Posición relativa al montaje calibrado.
        val centerXBase = calibration?.centerXBase ?: 0.5f
        val centerYBase = calibration?.centerYBase ?: 0.5f

        val deltaX = abs(smoothedCenterX - centerXBase)
        val deltaY = abs(smoothedCenterY - centerYBase)

        val outOfFrameEnter =
            smoothedCenterX !in 0.05f..0.95f ||
                    smoothedCenterY !in 0.05f..0.95f ||
                    deltaX > 0.26f ||
                    deltaY > 0.24f

        val outOfFrameExit =
            smoothedCenterX in 0.08f..0.92f &&
                    smoothedCenterY in 0.08f..0.92f &&
                    deltaX < 0.20f &&
                    deltaY < 0.18f

        if (!outOfFrameLatched && outOfFrameEnter) {
            outOfFrameLatched = true
        } else if (outOfFrameLatched && outOfFrameExit) {
            outOfFrameLatched = false
        }

        // Desviación general de cabeza respecto a la postura calibrada.
        val baseMatrix = calibration?.faceMatrixBase.orEmpty()

        val hasPoseReference =
            metrics.faceMatrix.size >= 16 &&
                    baseMatrix.size >= 16

        val headDeviationActive =
            if (hasPoseReference) {

                val rawHeadDeviation = calculateHeadDeviationDegrees(
                    currentMatrix = metrics.faceMatrix,
                    baseMatrix = baseMatrix
                )

                val smoothedHeadDeviation =
                    headDeviationSmoother.update(rawHeadDeviation)

                if (
                    !headDeviationLatched &&
                    smoothedHeadDeviation >= headDeviationEnterDegrees
                ) {
                    headDeviationLatched = true
                } else if (
                    headDeviationLatched &&
                    smoothedHeadDeviation <= headDeviationExitDegrees
                ) {
                    headDeviationLatched = false
                }

                headDeviationLatched

            } else {
                headDeviationLatched = false
                false
            }

        val eyeClosedDuration =
            eyeClosedTracker.update(eyeClosedLatched, now)

        val microsleep =
            eyeClosedDuration >= microsleepDurationMs

        val mouthOpenDuration =
            mouthOpenTracker.update(mouthOpenLatched, now)

        val outOfFrameDuration =
            outOfFrameTracker.update(outOfFrameLatched, now)

        val headDeviationDuration =
            headDeviationTracker.update(headDeviationActive, now)

        val eyeClosed =
            eyeClosedDuration >= fatigueDurationMs

        val mouthOpen =
            mouthOpenDuration >= yawnDurationMs

        val outOfFrame =
            outOfFrameDuration >= outOfFrameDurationMs

        val headDeviation =
            headDeviationDuration >= headDeviationDurationMs

        val status =
            when {
                microsleep -> DriverStatus.MICROSLEEP
                eyeClosed -> DriverStatus.FATIGUE
                mouthOpen -> DriverStatus.YAWN
                outOfFrame -> DriverStatus.OUT_OF_FRAME
                headDeviation -> DriverStatus.DISTRACTION
                else -> DriverStatus.ATTENTIVE
            }

        return DmsEvaluationResult(
            status = status,
            eyeClosed = eyeClosed,
            microsleep = microsleep,
            eyeClosedDurationMs = eyeClosedDuration,
            mouthOpen = mouthOpen,
            faceMissing = false,
            headDeviation = headDeviation,
            outOfFrame = outOfFrame
        )
    }

    private fun evaluateMissingFace(
        now: Long
    ): DmsEvaluationResult {

        val faceMissingDuration =
            faceMissingTracker.update(true, now)

        resetVisibleConditions()

        val faceMissing =
            faceMissingDuration >= faceMissingDurationMs

        if (faceMissing) {
            resetSignalFilters()
        }

        return DmsEvaluationResult(
            status =
                if (faceMissing) {
                    DriverStatus.FACE_MISSING
                } else {
                    DriverStatus.ATTENTIVE
                },
            eyeClosed = false,
            microsleep = false,
            eyeClosedDurationMs = 0L,
            mouthOpen = false,
            faceMissing = faceMissing,
            headDeviation = false,
            outOfFrame = false
        )
    }

    private fun resetVisibleConditions() {
        eyeClosedLatched = false
        mouthOpenLatched = false
        outOfFrameLatched = false
        headDeviationLatched = false

        eyeClosedTracker.reset()
        mouthOpenTracker.reset()
        outOfFrameTracker.reset()
        headDeviationTracker.reset()
    }

    private fun resetSignalFilters() {
        earSmoother.reset()
        marSmoother.reset()
        centerXSmoother.reset()
        centerYSmoother.reset()
        headDeviationSmoother.reset()
    }

    fun reset() {
        resetVisibleConditions()
        faceMissingTracker.reset()
        resetSignalFilters()
    }
}

private class Ema(
    private val alpha: Float
) {
    private var value: Float? = null

    fun update(sample: Float): Float {
        val previous = value

        value =
            if (previous == null) {
                sample
            } else {
                alpha * sample + (1f - alpha) * previous
            }

        return value ?: sample
    }

    fun reset() {
        value = null
    }
}

private class DurationTracker {

    private var startedAt: Long? = null

    fun update(
        active: Boolean,
        now: Long
    ): Long {

        if (!active) {
            startedAt = null
            return 0L
        }

        if (startedAt == null) {
            startedAt = now
        }

        return now - (startedAt ?: now)
    }

    fun reset() {
        startedAt = null
    }
}