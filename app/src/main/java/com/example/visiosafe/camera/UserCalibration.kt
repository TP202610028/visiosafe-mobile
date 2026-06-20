package com.example.visiosafe.camera

data class UserCalibration(
    val earBase: Float,
    val marBase: Float,
    val yawBase: Float,
    val pitchBase: Float,
    val rollBase: Float,
    val centerXBase: Float = 0.5f,
    val centerYBase: Float = 0.5f,
    val faceMatrixBase: List<Float> = emptyList()
)