package com.example.visiosafe.camera.utils

import kotlin.math.pow
import kotlin.math.sqrt

fun distance(
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float
): Float {
    return sqrt(
        (x2 - x1).pow(2) +
                (y2 - y1).pow(2)
    )
}

fun calculateEAR(
    points: List<Pair<Float,Float>>
): Float {

    val vertical1 =
        distance(
            points[1].first,
            points[1].second,
            points[5].first,
            points[5].second
        )

    val vertical2 =
        distance(
            points[2].first,
            points[2].second,
            points[4].first,
            points[4].second
        )

    val horizontal =
        distance(
            points[0].first,
            points[0].second,
            points[3].first,
            points[3].second
        )

    return (
            vertical1 +
                    vertical2
            )/(2f*horizontal)

}

fun calculateMAR(
    points: List<Pair<Float,Float>>
): Float {
    val vertical =
        distance(
            points[0].first,
            points[0].second,
            points[1].first,
            points[1].second
        )

    val horizontal =
        distance(
            points[2].first,
            points[2].second,
            points[3].first,
            points[3].second
        )

    return vertical/horizontal
}