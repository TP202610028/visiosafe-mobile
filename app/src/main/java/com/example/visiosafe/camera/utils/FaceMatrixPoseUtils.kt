package com.example.visiosafe.camera.utils

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.sqrt

data class MatrixRotation(
    val rotationX: Float,
    val rotationY: Float,
    val rotationZ: Float
)

fun extractRotationFromFaceMatrix(
    matrix: FloatArray
): MatrixRotation {

    if (matrix.size < 16) {
        return MatrixRotation(
            rotationX = 0f,
            rotationY = 0f,
            rotationZ = 0f
        )
    }

    /*
     * Matriz 4x4 en formato column-major:
     *
     * [ 0,  4,  8, 12 ]
     * [ 1,  5,  9, 13 ]
     * [ 2,  6, 10, 14 ]
     * [ 3,  7, 11, 15 ]
     */

    val r00 = matrix[0]
    val r10 = matrix[1]
    val r20 = matrix[2]

    val r11 = matrix[5]
    val r12 = matrix[9]

    val r21 = matrix[6]
    val r22 = matrix[10]

    val axisY = sqrt(
        (r00 * r00 + r10 * r10).toDouble()
    ).toFloat()

    val singular = axisY < 0.00001f

    val rotationX: Float
    val rotationY: Float
    val rotationZ: Float

    if (!singular) {
        rotationX = Math.toDegrees(
            atan2(r21.toDouble(), r22.toDouble())
        ).toFloat()

        rotationY = Math.toDegrees(
            atan2(
                (-r20).toDouble(),
                axisY.toDouble()
            )
        ).toFloat()

        rotationZ = Math.toDegrees(
            atan2(r10.toDouble(), r00.toDouble())
        ).toFloat()
    } else {
        rotationX = Math.toDegrees(
            atan2((-r12).toDouble(), r11.toDouble())
        ).toFloat()

        rotationY = Math.toDegrees(
            asin((-r20).coerceIn(-1f, 1f).toDouble())
        ).toFloat()

        rotationZ = 0f
    }

    return MatrixRotation(
        rotationX = rotationX,
        rotationY = rotationY,
        rotationZ = rotationZ
    )
}