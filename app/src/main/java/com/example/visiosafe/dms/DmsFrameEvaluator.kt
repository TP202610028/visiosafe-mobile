package com.example.visiosafe.dms

import com.example.visiosafe.camera.FaceMetrics
import com.example.visiosafe.camera.UserCalibration
import kotlin.math.max
import kotlin.math.abs
import com.example.visiosafe.camera.utils.calculateHeadDeviationDegrees

data class DmsEvaluationResult(
    val status: DriverStatus,
    val eyeClosed: Boolean,
    val mouthOpen: Boolean,
    val faceMissing: Boolean,
    val headDeviation: Boolean,
    val outOfFrame: Boolean
)

class DmsFrameEvaluator(
    private val closedEyeLimitFrames: Int = 12,
    private val yawnLimitFrames: Int = 10,
    private val faceMissingLimitFrames: Int = 25,
    private val outOfFrameLimitFrames: Int = 25,
    private val headDeviationLimitFrames: Int = 20,
    private val headDeviationThresholdDegrees: Float = 14f
) {

    private var closedEyeFrames = 0
    private var mouthOpenFrames = 0
    private var faceMissingFrames = 0
    private var outOfFrameFrames = 0
    private var headDeviationFrames = 0

    fun evaluate(
        metrics: FaceMetrics,
        calibration: UserCalibration?
    ): DmsEvaluationResult {

        if (!metrics.detected) {

            faceMissingFrames++

            closedEyeFrames = 0
            mouthOpenFrames = 0
            outOfFrameFrames = 0
            headDeviationFrames = 0

            val faceMissing = faceMissingFrames >= faceMissingLimitFrames

            return DmsEvaluationResult(
                status =
                    if (faceMissing)
                        DriverStatus.FACE_MISSING
                    else
                        DriverStatus.ATTENTIVE,
                eyeClosed = false,
                mouthOpen = false,
                faceMissing = faceMissing,
                headDeviation = false,
                outOfFrame = false
            )
        }

        faceMissingFrames = 0

        val earBase = calibration?.earBase ?: 0.18f
        val marBase = calibration?.marBase ?: 0.02f

        val eyeClosedThreshold = earBase * 0.55f
        val mouthOpenThreshold = max(
            marBase * 6f,
            0.18f
        )

        val eyeClosedNow =
            metrics.ear > 0f && metrics.ear < eyeClosedThreshold

        val mouthOpenNow =
            metrics.mar > mouthOpenThreshold

        val centerXBase = calibration?.centerXBase ?: 0.5f
        val centerYBase = calibration?.centerYBase ?: 0.5f

        val deltaX = abs(metrics.centerX - centerXBase)
        val deltaY = abs(metrics.centerY - centerYBase)

        val outOfFrameNow =
            metrics.centerX !in 0.05f..0.95f ||
                    metrics.centerY !in 0.05f..0.95f ||
                    deltaX > 0.26f ||
                    deltaY > 0.24f

        val hasPoseReference =
            metrics.faceMatrix.size >= 16 &&
                    (calibration?.faceMatrixBase?.size ?: 0) >= 16

        val headDeviationDegrees =
            if (hasPoseReference) {
                calculateHeadDeviationDegrees(
                    currentMatrix = metrics.faceMatrix,
                    baseMatrix = calibration!!.faceMatrixBase
                )
            } else {
                0f
            }

        val headDeviationNow =
            hasPoseReference &&
                    headDeviationDegrees >= headDeviationThresholdDegrees

        if (eyeClosedNow) {
            closedEyeFrames++
        } else {
            closedEyeFrames = 0
        }

        if (mouthOpenNow) {
            mouthOpenFrames++
        } else {
            mouthOpenFrames = 0
        }

        if (headDeviationNow) {
            headDeviationFrames++
        } else {
            headDeviationFrames = 0
        }

        if (outOfFrameNow) {
            outOfFrameFrames++
        } else {
            outOfFrameFrames = 0
        }

        val eyeClosed = closedEyeFrames >= closedEyeLimitFrames
        val mouthOpen = mouthOpenFrames >= yawnLimitFrames
        val outOfFrame = outOfFrameFrames >= outOfFrameLimitFrames
        val headDeviation = headDeviationFrames >= headDeviationLimitFrames

        val status =
            when {
                eyeClosed -> DriverStatus.FATIGUE
                mouthOpen -> DriverStatus.YAWN
                outOfFrame -> DriverStatus.OUT_OF_FRAME
                headDeviation -> DriverStatus.DISTRACTION
                else -> DriverStatus.ATTENTIVE
            }

        return DmsEvaluationResult(
            status = status,
            eyeClosed = eyeClosed,
            mouthOpen = mouthOpen,
            faceMissing = false,
            headDeviation = headDeviation,
            outOfFrame = outOfFrame
        )
    }

    fun reset() {
        closedEyeFrames = 0
        mouthOpenFrames = 0
        faceMissingFrames = 0
        headDeviationFrames = 0
        outOfFrameFrames = 0
    }
}