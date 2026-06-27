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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import com.example.visiosafe.dms.CalibrationQualityEvaluator
import com.example.visiosafe.camera.utils.medianValue
import com.example.visiosafe.camera.utils.selectRepresentativeFaceMatrix
import androidx.compose.ui.platform.LocalContext
import com.example.visiosafe.data.preferences.AppPreferencesRepository
import kotlinx.coroutines.launch

@Composable
fun CalibrationScreen(
    onCalibrationFinished:()->Unit
){
    val appContext = LocalContext.current.applicationContext
    val appPreferences = remember(appContext) {
        AppPreferencesRepository(appContext)
    }

    val scope = rememberCoroutineScope()

    var fallbackCalibration by remember {
        mutableStateOf(CalibrationManager.calibration)
    }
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
    var progress by remember {
        mutableFloatStateOf(0f)
    }
    val earSamples = remember { mutableStateListOf<Float>() }
    val marSamples = remember { mutableStateListOf<Float>() }
    val yawSamples = remember { mutableStateListOf<Float>() }
    val pitchSamples = remember { mutableStateListOf<Float>() }
    val rollSamples = remember { mutableStateListOf<Float>() }
    val centerXSamples = remember { mutableStateListOf<Float>() }
    val centerYSamples = remember { mutableStateListOf<Float>() }
    val faceMatrixSamples = remember { mutableStateListOf<List<Float>>() }
    val qualityEvaluator = remember {
        CalibrationQualityEvaluator()
    }
    var calibrationMessage by remember {
        mutableStateOf(
            "Coloque el teléfono en el soporte y mantenga su postura normal."
        )
    }
    var calibrationFinalizing by remember {
        mutableStateOf(false)
    }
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
                    accentColor = accentColor,
                    faceDetected = faceDetected,
                    onFaceDetected = { metrics ->

                        faceDetected = metrics.detected

                        if (!calibrationCompleted && !calibrationFinalizing) {

                            val quality = qualityEvaluator.evaluate(metrics)

                            progress = quality.progress
                            calibrationMessage = quality.message

                            if (quality.resetSamples) {
                                earSamples.clear()
                                marSamples.clear()
                                yawSamples.clear()
                                pitchSamples.clear()
                                rollSamples.clear()
                                centerXSamples.clear()
                                centerYSamples.clear()
                                faceMatrixSamples.clear()
                            }

                            if (quality.canTakeSample) {
                                earSamples.add(metrics.ear)
                                marSamples.add(metrics.mar)

                                yawSamples.add(metrics.yaw)
                                pitchSamples.add(metrics.pitch)
                                rollSamples.add(metrics.roll)

                                centerXSamples.add(metrics.centerX)
                                centerYSamples.add(metrics.centerY)

                                faceMatrixSamples.add(
                                    metrics.faceMatrix.toList()
                                )
                            }

                            if (
                                quality.isComplete &&
                                faceMatrixSamples.size >= 20
                            ) {
                                calibrationFinalizing = true

                                val earBase = earSamples.medianValue()
                                val marBase = marSamples.medianValue()

                                val yawBase = yawSamples.medianValue()
                                val pitchBase = pitchSamples.medianValue()
                                val rollBase = rollSamples.medianValue()

                                val centerXBase = centerXSamples.medianValue()
                                val centerYBase = centerYSamples.medianValue()

                                val faceMatrixBase = selectRepresentativeFaceMatrix(
                                    faceMatrixSamples
                                )

                                if (faceMatrixBase.size < 16) {
                                    calibrationFinalizing = false
                                    qualityEvaluator.reset()

                                    earSamples.clear()
                                    marSamples.clear()
                                    yawSamples.clear()
                                    pitchSamples.clear()
                                    rollSamples.clear()
                                    centerXSamples.clear()
                                    centerYSamples.clear()
                                    faceMatrixSamples.clear()

                                    progress = 0f

                                    calibrationMessage =
                                        "No se pudo validar la postura. Intente nuevamente."

                                } else {
                                    val newCalibration = UserCalibration(
                                        earBase = earBase,
                                        marBase = marBase,
                                        yawBase = yawBase,
                                        pitchBase = pitchBase,
                                        rollBase = rollBase,
                                        centerXBase = centerXBase,
                                        centerYBase = centerYBase,
                                        faceMatrixBase = faceMatrixBase
                                    )

                                    calibrationMessage = "Guardando calibración..."

                                    scope.launch {
                                        try {
                                            appPreferences.saveCalibration(newCalibration)

                                            CalibrationManager.calibration = newCalibration
                                            UserSession.calibrationCompleted = true

                                            fallbackCalibration = newCalibration
                                            calibrationCompleted = true

                                            calibrationMessage =
                                                "Calibración completada correctamente."

                                            Log.d(
                                                "Calibration",
                                                """
                                                    EAR base: $earBase
                                                    MAR base: $marBase
                                                    YAW base: $yawBase
                                                    PITCH base: $pitchBase
                                                    ROLL base: $rollBase
                                                    CENTER X base: $centerXBase
                                                    CENTER Y base: $centerYBase
                                                    Muestras válidas: ${faceMatrixSamples.size}
                                                    """.trimIndent()
                                            )
                                        } catch (error: Exception) {
                                            calibrationFinalizing = false

                                            calibrationMessage =
                                                "No se pudo guardar la calibración. Intente nuevamente."

                                            Log.e(
                                                "Calibration",
                                                "Error al guardar calibración",
                                                error
                                            )
                                        }
                                    }
                                }
                            }
                        }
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
                    text = calibrationMessage,
                    color = Color.White,
                    fontSize = 14.sp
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
                        calibrationFinalizing = false

                        CalibrationManager.calibration = fallbackCalibration
                        UserSession.calibrationCompleted = fallbackCalibration != null

                        qualityEvaluator.reset()

                        earSamples.clear()
                        marSamples.clear()
                        yawSamples.clear()
                        pitchSamples.clear()
                        rollSamples.clear()
                        centerXSamples.clear()
                        centerYSamples.clear()
                        faceMatrixSamples.clear()

                        progress = 0f

                        calibrationMessage =
                            "Coloque el teléfono en el soporte y mantenga su postura normal."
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