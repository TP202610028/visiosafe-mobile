package com.example.visiosafe.camera

data class FaceMetrics(

    val detected:Boolean,

    val centerX:Float,

    val centerY:Float,

    val ear:Float,

    val mar:Float

)