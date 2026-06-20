package com.example.visiosafe.dms

import com.example.visiosafe.camera.FaceMetrics
import com.example.visiosafe.camera.UserCalibration

data class PoseDelta(
    val yaw: Float,
    val pitch: Float,
    val roll: Float
)

fun calculatePoseDelta(
    metrics: FaceMetrics,
    calibration: UserCalibration?
): PoseDelta {

    if (!metrics.detected || calibration == null) {
        return PoseDelta(
            yaw = 0f,
            pitch = 0f,
            roll = 0f
        )
    }

    return PoseDelta(
        yaw = metrics.yaw - calibration.yawBase,
        pitch = metrics.pitch - calibration.pitchBase,
        roll = normalizeAngleDelta(
            metrics.roll - calibration.rollBase
        )
    )
}

fun normalizeAngleDelta(value: Float): Float {
    var delta = value

    while (delta > 180f) {
        delta -= 360f
    }

    while (delta < -180f) {
        delta += 360f
    }

    return delta
}