package com.example.visiosafe.camera.utils

import kotlin.math.atan2

data class HeadPoseResult(
    val yaw: Float,
    val pitch: Float,
    val roll: Float
)

fun calculateHeadPose(
    nose: Pair<Float, Float>,
    leftEyeOuter: Pair<Float, Float>,
    rightEyeOuter: Pair<Float, Float>,
    mouthLeft: Pair<Float, Float>,
    mouthRight: Pair<Float, Float>,
    chin: Pair<Float, Float>
): HeadPoseResult {

    val eyeCenterX = (leftEyeOuter.first + rightEyeOuter.first) / 2f
    val eyeCenterY = (leftEyeOuter.second + rightEyeOuter.second) / 2f

    val mouthCenterX = (mouthLeft.first + mouthRight.first) / 2f
    val mouthCenterY = (mouthLeft.second + mouthRight.second) / 2f

    val eyeDistance = distance(
        leftEyeOuter.first,
        leftEyeOuter.second,
        rightEyeOuter.first,
        rightEyeOuter.second
    ).coerceAtLeast(0.0001f)

    val faceHeight = distance(
        eyeCenterX,
        eyeCenterY,
        chin.first,
        chin.second
    ).coerceAtLeast(0.0001f)

    val yaw = (nose.first - eyeCenterX) / eyeDistance

    val pitch = (nose.second - mouthCenterY) / faceHeight

    val rollRadians = atan2(
        rightEyeOuter.second - leftEyeOuter.second,
        rightEyeOuter.first - leftEyeOuter.first
    )

    val rollDegrees = Math.toDegrees(
        rollRadians.toDouble()
    ).toFloat()

    return HeadPoseResult(
        yaw = yaw,
        pitch = pitch,
        roll = rollDegrees
    )
}