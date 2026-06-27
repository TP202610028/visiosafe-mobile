package com.example.visiosafe.dms

import android.os.SystemClock
import com.example.visiosafe.camera.FaceMetrics
import com.example.visiosafe.camera.UserCalibration
import com.example.visiosafe.camera.utils.calculateHeadDeviationDegrees
import kotlin.math.abs

enum class MountValidationStatus {
    CHECKING,
    FACE_NOT_VISIBLE,
    CALIBRATION_REQUIRED,
    POSITION_MISMATCH,
    POSE_MISMATCH,
    VALIDATED
}

data class MountValidationResult(
    val status: MountValidationStatus,
    val progress: Float,
    val message: String
) {
    val isValid: Boolean
        get() = status == MountValidationStatus.VALIDATED
}

class MountValidationEvaluator(
    private val requiredDurationMs: Long = 2_000L,
    private val maxCenterDeltaX: Float = 0.14f,
    private val maxCenterDeltaY: Float = 0.16f,
    private val maxPoseDeviationDegrees: Float = 12f
) {

    private var validStartedAt: Long? = null

    fun evaluate(
        metrics: FaceMetrics,
        calibration: UserCalibration?,
        now: Long = SystemClock.elapsedRealtime()
    ): MountValidationResult {

        if (
            calibration == null ||
            calibration.faceMatrixBase.size < 16
        ) {
            reset()

            return MountValidationResult(
                status = MountValidationStatus.CALIBRATION_REQUIRED,
                progress = 0f,
                message = "Se requiere una calibración válida."
            )
        }

        val faceUsable =
            metrics.detected &&
                    metrics.ear > 0f &&
                    metrics.mar > 0f &&
                    metrics.faceMatrix.size >= 16

        if (!faceUsable) {
            reset()

            return MountValidationResult(
                status = MountValidationStatus.FACE_NOT_VISIBLE,
                progress = 0f,
                message = "Asegure que su rostro sea visible."
            )
        }

        val deltaX = abs(
            metrics.centerX - calibration.centerXBase
        )

        val deltaY = abs(
            metrics.centerY - calibration.centerYBase
        )

        if (
            deltaX > maxCenterDeltaX ||
            deltaY > maxCenterDeltaY
        ) {
            reset()

            return MountValidationResult(
                status = MountValidationStatus.POSITION_MISMATCH,
                progress = 0f,
                message = "La posición del soporte no coincide con la calibración."
            )
        }

        val poseDeviation = calculateHeadDeviationDegrees(
            currentMatrix = metrics.faceMatrix,
            baseMatrix = calibration.faceMatrixBase
        )

        if (poseDeviation > maxPoseDeviationDegrees) {
            reset()

            return MountValidationResult(
                status = MountValidationStatus.POSE_MISMATCH,
                progress = 0f,
                message = "La orientación actual no coincide con la calibración."
            )
        }

        if (validStartedAt == null) {
            validStartedAt = now
        }

        val elapsed = now - (validStartedAt ?: now)

        val progress =
            (elapsed.toFloat() / requiredDurationMs.toFloat())
                .coerceIn(0f, 1f)

        return MountValidationResult(
            status =
                if (progress >= 1f) {
                    MountValidationStatus.VALIDATED
                } else {
                    MountValidationStatus.CHECKING
                },
            progress = progress,
            message =
                if (progress >= 1f) {
                    "Montaje validado correctamente."
                } else {
                    "Verificando posición del dispositivo..."
                }
        )
    }

    fun reset() {
        validStartedAt = null
    }
}