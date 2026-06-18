package com.example.visiosafe.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.visiosafe.camera.CameraPreview
import com.example.visiosafe.camera.FaceMetrics
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.*

@Composable
fun MonitorScreen(
    isMonitoring: Boolean,
    onStartMonitoring: () -> Unit,
    onEndMonitoring: () -> Unit
) {
    if (isMonitoring) {
        ActiveMonitorView(
            onEndMonitoring = onEndMonitoring
        )
    } else {
        InactiveMonitorView(
            onStartMonitoring = onStartMonitoring
        )
    }
}

@Composable
fun InactiveMonitorView(
    onStartMonitoring: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(22.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(108.dp)
                    .border(
                        width = 1.dp,
                        color = Color(0xFF00C8FF).copy(alpha = 0.55f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .background(
                        Color(0xFF00C8FF).copy(alpha = 0.08f),
                        RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    tint = Color(0xFF00C8FF),
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(
                Modifier.height(28.dp)
            )

            Text(
                text = "Monitor inactivo",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                Modifier.height(12.dp)
            )

            Text(
                text = "Inicia el monitoreo para activar la detección en tiempo real",
                color = Color(0xFF7F8AA8),
                fontSize = 17.sp,
                lineHeight = 24.sp
            )
        }

        Button(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00C8FF),
                contentColor = Color.Black
            ),
            onClick = {
                onStartMonitoring()
            }
        ) {

            Icon(
                imageVector = Icons.Outlined.Visibility,
                contentDescription = null
            )

            Spacer(
                Modifier.width(10.dp)
            )

            Text(
                text = "Iniciar Monitoreo",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ActiveMonitorView(
    onEndMonitoring: () -> Unit
) {
    var currentEAR by remember {
        mutableFloatStateOf(0f)
    }
    var currentMAR by remember {
        mutableFloatStateOf(0f)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {

        StatusBadge(
            modifier = Modifier.align(Alignment.TopEnd),
            text = "ATENTO",
            color = Color(0xFF00E676)
        )

        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                Modifier.height(40.dp)
            )

            DetectionPanel(
                onMetricsChanged = { metrics ->
                    currentEAR = metrics.ear
                    currentMAR = metrics.mar
                }
            )

            Spacer(
                Modifier.height(8.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFF061B25),
                    border = BorderStroke(
                        1.dp,
                        Color(0xFF00C8FF).copy(alpha = 0.5f)
                    )
                ) {

                    Text(
                        text = "00:03",
                        color = Color(0xFF00C8FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(
                            horizontal = 18.dp,
                            vertical = 8.dp
                        )
                    )
                }

                Spacer(
                    Modifier.height(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    LiveMetricChip(
                        modifier = Modifier.weight(1f),
                        label = "EAR",
                        value = "%.2f".format(currentEAR),
                        color = Color(0xFF00E676)
                    )

                    LiveMetricChip(
                        modifier = Modifier.weight(1f),
                        label = "MAR",
                        value = "%.2f".format(currentMAR),
                        color = Color(0xFF00C8FF)
                    )

                    LiveMetricChip(
                        modifier = Modifier.weight(1f),
                        label = "Pose",
                        value = "--",
                        color = Color(0xFF00E676)
                    )
                }

                Spacer(
                    Modifier.height(10.dp)
                )

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF3B47).copy(alpha = 0.85f),
                        contentColor = Color.White
                    ),
                    onClick = {
                        onEndMonitoring()
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = null
                    )

                    Spacer(
                        Modifier.width(10.dp)
                    )

                    Text(
                        text = "Finalizar Turno",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DetectionPanel(
    onMetricsChanged: (FaceMetrics) -> Unit
) {
    var faceDetected by remember {
        mutableStateOf(false)
    }
    var currentEAR by remember {
        mutableFloatStateOf(0f)
    }
    var currentMAR by remember {
        mutableFloatStateOf(0f)
    }
    val accentColor =
        if(faceDetected)
            Color(0xFF00E676)
        else
            Color(0xFFFFC107)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
            .clip(
                RoundedCornerShape(30.dp)
            )
            .background(
                Color(0xFF0D162A)
            )
            .border(
                width = 1.dp,
                color = accentColor.copy(alpha = 0.45f),
                shape = RoundedCornerShape(30.dp)
            )
    ) {

        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onFaceDetected = { metrics: FaceMetrics ->
                faceDetected = metrics.detected
                onMetricsChanged(metrics)
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(alpha = 0.18f)
                )
        )

        FaceFrameOverlay(
            color = accentColor
        )

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            shape = RoundedCornerShape(30.dp),
            color = Color.Black.copy(alpha = 0.45f),
            border = BorderStroke(
                1.dp,
                accentColor
            )
        ) {

            Text(
                text =
                    if(faceDetected)
                        "Rostro detectado"
                    else
                        "Buscando rostro",

                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 8.dp
                )
            )
        }
    }
}

@Composable
fun StatusBadge(
    modifier: Modifier = Modifier,
    text: String,
    color: Color
) {

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(30.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(
            1.dp,
            color.copy(alpha = 0.55f)
        )
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(
                        color,
                        CircleShape
                    )
            )

            Spacer(
                Modifier.width(8.dp)
            )

            Text(
                text = text,
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun LiveMetricChip(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF061B25).copy(alpha = 0.9f),
        border = BorderStroke(
            1.dp,
            color.copy(alpha = 0.45f)
        )
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 9.dp
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "$label:",
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )

            Spacer(
                Modifier.width(4.dp)
            )

            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun FaceFrameOverlay(
    color: Color
) {

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {

        val cornerLength = 55f
        val strokeWidth = 7f

        val left = size.width * 0.20f
        val right = size.width * 0.80f
        val top = size.height * 0.22f
        val bottom = size.height * 0.78f

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(left, top),
            end = androidx.compose.ui.geometry.Offset(left + cornerLength, top),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(left, top),
            end = androidx.compose.ui.geometry.Offset(left, top + cornerLength),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(right, top),
            end = androidx.compose.ui.geometry.Offset(right - cornerLength, top),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(right, top),
            end = androidx.compose.ui.geometry.Offset(right, top + cornerLength),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(left, bottom),
            end = androidx.compose.ui.geometry.Offset(left + cornerLength, bottom),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(left, bottom),
            end = androidx.compose.ui.geometry.Offset(left, bottom - cornerLength),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(right, bottom),
            end = androidx.compose.ui.geometry.Offset(right - cornerLength, bottom),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(right, bottom),
            end = androidx.compose.ui.geometry.Offset(right, bottom - cornerLength),
            strokeWidth = strokeWidth
        )
    }
}