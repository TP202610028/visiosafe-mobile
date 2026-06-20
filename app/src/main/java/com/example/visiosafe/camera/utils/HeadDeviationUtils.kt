package com.example.visiosafe.camera.utils

import kotlin.math.acos

fun calculateHeadDeviationDegrees(
    currentMatrix: List<Float>,
    baseMatrix: List<Float>
): Float {

    if (currentMatrix.size < 16 || baseMatrix.size < 16) {
        return 0f
    }

    val rotationIndexes = intArrayOf(
        0, 1, 2,
        4, 5, 6,
        8, 9, 10
    )

    val trace = rotationIndexes.sumOf { index ->
        (currentMatrix[index] * baseMatrix[index]).toDouble()
    }

    val cosine = ((trace - 1.0) / 2.0)
        .coerceIn(-1.0, 1.0)

    return Math.toDegrees(
        acos(cosine)
    ).toFloat()
}