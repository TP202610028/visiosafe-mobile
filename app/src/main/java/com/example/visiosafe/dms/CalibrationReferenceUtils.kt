package com.example.visiosafe.camera.utils

fun List<Float>.medianValue(): Float {
    if (isEmpty()) return 0f

    val sorted = sorted()
    val middle = sorted.size / 2

    return if (sorted.size % 2 == 0) {
        (sorted[middle - 1] + sorted[middle]) / 2f
    } else {
        sorted[middle]
    }
}

fun selectRepresentativeFaceMatrix(
    samples: List<List<Float>>
): List<Float> {

    val validSamples = samples.filter {
        it.size >= 16
    }

    if (validSamples.isEmpty()) {
        return emptyList()
    }

    val representative = validSamples.minByOrNull { candidate ->
        validSamples.sumOf { sample ->
            calculateHeadDeviationDegrees(
                currentMatrix = sample,
                baseMatrix = candidate
            ).toDouble()
        }
    }

    return representative?.toList() ?: emptyList()
}