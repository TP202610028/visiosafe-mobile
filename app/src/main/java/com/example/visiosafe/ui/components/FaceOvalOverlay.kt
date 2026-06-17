package com.example.visiosafe.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun FaceOvalOverlay(
    accentColor: Color
){
    Canvas(
        modifier=Modifier.fillMaxSize()
    ){
        drawOval(
            color = accentColor,
            style = Stroke(
                width = 6f
            )
        )
    }
}