package com.example.visiosafe.camera

data class FaceMetrics(
    val detected: Boolean,
    val centerX: Float,
    val centerY: Float,
    val ear: Float,
    val mar: Float,
    val yaw: Float = 0f,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val faceMatrix: List<Float> = emptyList()
)