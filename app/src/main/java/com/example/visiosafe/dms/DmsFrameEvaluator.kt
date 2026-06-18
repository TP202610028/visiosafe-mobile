package com.example.visiosafe.dms

import com.example.visiosafe.camera.FaceMetrics
import com.example.visiosafe.camera.UserCalibration
import kotlin.math.max

data class DmsEvaluationResult(
    val status: DriverStatus,
    val eyeClosed: Boolean,
    val mouthOpen: Boolean,
    val faceMissing: Boolean,
    val outOfFrame: Boolean
)

class DmsFrameEvaluator(
    private val closedEyeLimitFrames: Int = 12,
    private val yawnLimitFrames: Int = 10,
    private val faceMissingLimitFrames: Int = 25,
    private val outOfFrameLimitFrames: Int = 25
) {

    private var closedEyeFrames = 0
    private var mouthOpenFrames = 0
    private var faceMissingFrames = 0
    private var outOfFrameFrames = 0

    fun evaluate(
        metrics: FaceMetrics,
        calibration: UserCalibration?
    ): DmsEvaluationResult {

        if (!metrics.detected) {

            faceMissingFrames++

            closedEyeFrames = 0
            mouthOpenFrames = 0
            outOfFrameFrames = 0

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

        val outOfFrameNow =
            metrics.centerX !in 0.22f..0.78f ||
                    metrics.centerY !in 0.18f..0.82f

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

        if (outOfFrameNow) {
            outOfFrameFrames++
        } else {
            outOfFrameFrames = 0
        }

        val eyeClosed = closedEyeFrames >= closedEyeLimitFrames
        val mouthOpen = mouthOpenFrames >= yawnLimitFrames
        val outOfFrame = outOfFrameFrames >= outOfFrameLimitFrames

        val status =
            when {
                eyeClosed -> DriverStatus.FATIGUE
                mouthOpen -> DriverStatus.YAWN
                outOfFrame -> DriverStatus.OUT_OF_FRAME
                else -> DriverStatus.ATTENTIVE
            }

        return DmsEvaluationResult(
            status = status,
            eyeClosed = eyeClosed,
            mouthOpen = mouthOpen,
            faceMissing = false,
            outOfFrame = outOfFrame
        )
    }

    fun reset() {
        closedEyeFrames = 0
        mouthOpenFrames = 0
        faceMissingFrames = 0
        outOfFrameFrames = 0
    }
}