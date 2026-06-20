package com.example.visiosafe.ui.screens.calibration

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.visiosafe.camera.CalibrationManager
import com.example.visiosafe.camera.CameraPreview
import com.example.visiosafe.camera.FaceMetrics
import com.example.visiosafe.camera.UserCalibration
import android.util.Log
import com.example.visiosafe.camera.UserSession
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset

@Composable
fun CalibrationScreen(
    onCalibrationFinished:()->Unit
){
    // esto vendrá desde MediaPipe
    var faceDetected by remember {
        mutableStateOf(false)
    }
    var calibrationCompleted by remember {
        mutableStateOf(false)
    }
    val accentColor=
        if(faceDetected)
            Color(0xFF00E676)
        else
            Color(0xFFFFC107)
    var noseX by remember {
        mutableFloatStateOf(0f)
    }
    var noseY by remember {
        mutableFloatStateOf(0f)
    }
    var progress by remember {
        mutableFloatStateOf(0f)
    }
    var currentEAR by remember { mutableFloatStateOf(0f) }
    var currentMAR by remember { mutableFloatStateOf(0f) }
    var currentYaw by remember { mutableFloatStateOf(0f) }
    var currentPitch by remember { mutableFloatStateOf(0f) }
    var currentRoll by remember { mutableFloatStateOf(0f) }
    var earSamples by remember { mutableStateOf(mutableListOf<Float>()) }
    var marSamples by remember { mutableStateOf(mutableListOf<Float>()) }
    var yawSamples by remember { mutableStateOf(mutableListOf<Float>()) }
    var pitchSamples by remember { mutableStateOf(mutableListOf<Float>()) }
    var rollSamples by remember { mutableStateOf(mutableListOf<Float>()) }
    var centerXSamples by remember { mutableStateOf(mutableListOf<Float>()) }
    var centerYSamples by remember { mutableStateOf(mutableListOf<Float>()) }
    var currentFaceMatrix by remember { mutableStateOf<List<Float>>(emptyList()) }
    Box(
        modifier=Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF010B1F),
                        Color.Black
                    )
                )
            )
            .safeDrawingPadding()
    ){
        Column(
            modifier=Modifier
                .fillMaxSize()
                .padding(20.dp),
        ){

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(
                        rememberScrollState()
                    )
            ){
                Text(
                    "CALIBRACIÓN INICIAL",
                    color=Color(0xFF00C8FF),
                    fontSize=14.sp,
                    fontWeight=FontWeight.Bold
                )

                Spacer(
                    Modifier.height(10.dp)
                )

                Text(
                    "Mantenga su postura normal de conducción",
                    color=Color.White,
                    fontSize=28.sp,
                    fontWeight=FontWeight.Bold
                )

                Spacer(
                    Modifier.height(8.dp)
                )

                Text(
                    "Coloque el dispositivo en su soporte, mire hacia la vía y mantenga su postura normal durante unos segundos.",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(
                    Modifier.height(25.dp)
                )

                FaceCaptureCard(
                    accentColor=accentColor,
                    faceDetected=faceDetected,
                    onFaceDetected = { metrics ->
                        faceDetected = metrics.detected
                        noseX = metrics.centerX
                        noseY = metrics.centerY
                        currentEAR = metrics.ear
                        currentMAR = metrics.mar
                        currentYaw = metrics.yaw
                        currentPitch = metrics.pitch
                        currentRoll = metrics.roll
                        currentFaceMatrix = metrics.faceMatrix
                    }
                )

                Spacer(
                    Modifier.height(15.dp)
                )

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = Color(0xFF00E676)
                )

                Spacer(
                    Modifier.height(8.dp)
                )

                Text(
                    text=
                        when{
                            calibrationCompleted -> "Calibración completada"
                            faceDetected -> "Mantenga el rostro estable..."
                            else -> "Ubique el dispositivo y asegúrese de que su rostro sea visible"
                        },
                    color=Color.White,
                    fontSize=14.sp
                )
            }
            Column{
                Button(
                    modifier=Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    enabled=calibrationCompleted,
                    colors=ButtonDefaults.buttonColors(
                        containerColor= Color(0xFF00E676),
                        disabledContainerColor= Color(0xFF253557),
                        contentColor=Color.Black
                    ),
                    shape=RoundedCornerShape(18.dp),
                    onClick={
                        onCalibrationFinished()
                    }
                ){
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(
                        Modifier.width(10.dp)
                    )

                    Text(
                        "Ir al Dashboard",
                        fontSize=16.sp,
                        fontWeight=FontWeight.Bold
                    )

                }

                Spacer(
                    Modifier.height(10.dp)
                )

                TextButton(
                    modifier=Modifier.fillMaxWidth(),
                    onClick={
                        faceDetected = false
                        calibrationCompleted = false

                        earSamples.clear()
                        marSamples.clear()
                        yawSamples.clear()
                        pitchSamples.clear()
                        rollSamples.clear()
                        centerXSamples.clear()
                        centerYSamples.clear()

                        progress = 0f
                    }
                ){
                    Icon(
                        Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier=Modifier.size(16.dp)
                    )

                    Spacer(
                        Modifier.width(8.dp)
                    )

                    Text(
                        "Reiniciar calibración",
                        fontSize=16.sp,
                        fontWeight=FontWeight.Bold
                    )
                }

                Spacer(
                    Modifier.height(15.dp)
                )
            }
        }
    }
    LaunchedEffect(
        faceDetected,
        noseX,
        noseY,
        calibrationCompleted
    ){
        if(calibrationCompleted){
            return@LaunchedEffect
        }
        while(true){
            val faceUsable =
                faceDetected &&
                        noseX in 0.08f..0.92f &&
                        noseY in 0.08f..0.92f &&
                        currentEAR > 0f &&
                        currentFaceMatrix.size >= 16

            if(
                faceUsable
            ){
                progress += 0.02f
                earSamples.add(currentEAR)
                marSamples.add(currentMAR)
                yawSamples.add(currentYaw)
                pitchSamples.add(currentPitch)
                rollSamples.add(currentRoll)
                centerXSamples.add(noseX)
                centerYSamples.add(noseY)
            }
            else{
                progress = 0f
            }

            if(progress >= 1f){
                val avgEAR = earSamples.average().toFloat()
                val avgMAR = marSamples.average().toFloat()
                val avgYaw = yawSamples.average().toFloat()
                val avgPitch = pitchSamples.average().toFloat()
                val avgRoll = rollSamples.average().toFloat()
                val avgCenterX = centerXSamples.average().toFloat()
                val avgCenterY = centerYSamples.average().toFloat()

                CalibrationManager.calibration = UserCalibration(
                    earBase = avgEAR,
                    marBase = avgMAR,
                    yawBase = avgYaw,
                    pitchBase = avgPitch,
                    rollBase = avgRoll,
                    centerXBase = avgCenterX,
                    centerYBase = avgCenterY,
                    faceMatrixBase = currentFaceMatrix
                )
                Log.d(
                    "Calibration",
                    """
                    EAR promedio: $avgEAR
                    MAR promedio: $avgMAR
                
                    YAW promedio: $avgYaw
                    PITCH promedio: $avgPitch
                    ROLL promedio: $avgRoll
                
                    CENTER X promedio: $avgCenterX
                    CENTER Y promedio: $avgCenterY
                
                    Calibración:
                    ${CalibrationManager.calibration}
                    """.trimIndent()
                )
                UserSession.calibrationCompleted =
                    true
                calibrationCompleted=true
                break
            }

            kotlinx.coroutines.delay(
                100
            )
        }
    }
}

@Composable
fun FaceCaptureCard(
    accentColor: Color,
    faceDetected:Boolean,
    onFaceDetected:(
        FaceMetrics
    )->Unit
){
    Box(
        modifier=Modifier
            .fillMaxWidth()
            .height(350.dp)
            .clip(
                RoundedCornerShape(30.dp)
            )
            .background(
                Color(0xFF0D142B)
            )
            .border(
                1.dp,
                accentColor.copy(.4f),
                RoundedCornerShape(30.dp)
            ),
        contentAlignment=Alignment.Center
    ){
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onFaceDetected=onFaceDetected
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(.15f)
                )
        )

        CalibrationGuideFrame(
            color = accentColor
        )

        Surface(
            modifier=Modifier
                .align(
                    Alignment.BottomCenter
                )
                .padding(
                    bottom=20.dp
                ),
            color=
                Color.Black.copy(.4f),
            shape=RoundedCornerShape(
                20.dp
            ),
            border=
                androidx.compose.foundation.BorderStroke(
                    1.dp,
                    accentColor
                )
        ){
            Text(
                if(faceDetected)
                    "Rostro detectado"
                else
                    "Posicione su rostro",
                modifier=Modifier.padding(
                    horizontal=25.dp,
                    vertical=10.dp
                ),
                color=accentColor,
                fontWeight=FontWeight.Bold
            )
        }
    }
}

@Composable
fun CalibrationStep(
    completed:Boolean,
    text:String
){
    Row(
        verticalAlignment=Alignment.CenterVertically
    ){
        Box(
            modifier=Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(
                    if(completed)
                        Color(0xFF00E676)
                    else
                        Color.DarkGray
                )
        )

        Spacer(
            Modifier.width(15.dp)
        )

        Text(
            text,
            color=
                if(completed)
                    Color.White
                else
                    Color.Gray,
            fontSize=14.sp
        )
    }

    Spacer(
        Modifier.height(15.dp)
    )
}

@Composable
fun CalibrationGuideFrame(
    color: Color
) {
    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        val strokeWidth = 6f
        val cornerLength = 48f

        val left = size.width * 0.12f
        val right = size.width * 0.88f
        val top = size.height * 0.16f
        val bottom = size.height * 0.84f

        drawLine(
            color = color,
            start = Offset(left, top),
            end = Offset(left + cornerLength, top),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = Offset(left, top),
            end = Offset(left, top + cornerLength),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = Offset(right, top),
            end = Offset(right - cornerLength, top),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = Offset(right, top),
            end = Offset(right, top + cornerLength),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = Offset(left, bottom),
            end = Offset(left + cornerLength, bottom),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = Offset(left, bottom),
            end = Offset(left, bottom - cornerLength),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = Offset(right, bottom),
            end = Offset(right - cornerLength, bottom),
            strokeWidth = strokeWidth
        )

        drawLine(
            color = color,
            start = Offset(right, bottom),
            end = Offset(right, bottom - cornerLength),
            strokeWidth = strokeWidth
        )
    }
}