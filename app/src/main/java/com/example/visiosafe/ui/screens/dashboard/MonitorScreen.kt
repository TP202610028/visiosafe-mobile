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
import com.example.visiosafe.camera.CalibrationManager
import com.example.visiosafe.dms.DmsFrameEvaluator
import com.example.visiosafe.dms.DriverStatus
import androidx.compose.material.icons.outlined.WarningAmber
import android.os.SystemClock
import android.text.format.DateUtils
import kotlinx.coroutines.delay
import com.example.visiosafe.dms.PoseDelta
import com.example.visiosafe.dms.calculatePoseDelta
import com.example.visiosafe.camera.utils.calculateHeadDeviationDegrees
import com.example.visiosafe.dms.MountValidationEvaluator
import com.example.visiosafe.dms.MountValidationResult
import com.example.visiosafe.dms.MountValidationStatus
import com.example.visiosafe.dms.isMoreSevereThan
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.example.visiosafe.dms.DriverAlertFeedbackManager
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.material.icons.outlined.Pause

private enum class MonitorVerificationAction {
    START,
    RESUME
}

@Composable
fun MonitorScreen(
    isMonitoring: Boolean,
    isPaused: Boolean,
    effectiveDurationMs: Long,
    startVerificationRequest: Boolean,
    onVerificationRequestHandled: () -> Unit,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    onDriverStatusChanged: (DriverStatus) -> Unit,
    onAlertAcknowledged: (DriverStatus) -> Unit,
    onStartMonitoring: () -> Unit,
    onPauseMonitoring: () -> Unit,
    onResumeMonitoring: () -> Unit,
    onEndMonitoring: () -> Unit
) {
    var verificationAction by remember {
        mutableStateOf<MonitorVerificationAction?>(null)
    }

    LaunchedEffect(
        startVerificationRequest,
        isMonitoring
    ) {
        if (
            startVerificationRequest &&
            !isMonitoring
        ) {
            verificationAction =
                MonitorVerificationAction.START

            onVerificationRequestHandled()
        }
    }

    when {
        verificationAction != null -> {
            MountVerificationView(
                onVerified = {
                    val action = verificationAction

                    verificationAction = null

                    when (action) {
                        MonitorVerificationAction.START ->
                            onStartMonitoring()

                        MonitorVerificationAction.RESUME ->
                            onResumeMonitoring()

                        null -> Unit
                    }
                },
                onCancel = {
                    verificationAction = null
                }
            )
        }

        isMonitoring && isPaused -> {
            PausedMonitorView(
                effectiveDurationMs = effectiveDurationMs,
                onResumeRequested = {
                    verificationAction =
                        MonitorVerificationAction.RESUME
                },
                onEndMonitoring = onEndMonitoring
            )
        }

        isMonitoring -> {
            ActiveMonitorView(
                effectiveDurationMs = effectiveDurationMs,
                soundEnabled = soundEnabled,
                vibrationEnabled = vibrationEnabled,
                onDriverStatusChanged = onDriverStatusChanged,
                onAlertAcknowledged = onAlertAcknowledged,
                onPauseMonitoring = onPauseMonitoring,
                onEndMonitoring = onEndMonitoring
            )
        }

        else -> {
            InactiveMonitorView(
                onStartMonitoring = {
                    verificationAction =
                        MonitorVerificationAction.START
                }
            )
        }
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
    effectiveDurationMs: Long,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    onDriverStatusChanged: (DriverStatus) -> Unit,
    onAlertAcknowledged: (DriverStatus) -> Unit,
    onPauseMonitoring: () -> Unit,
    onEndMonitoring: () -> Unit
) {
    val evaluator = remember {
        DmsFrameEvaluator()
    }
    val context = LocalContext.current
    val feedbackManager = remember(context) {
        DriverAlertFeedbackManager(context)
    }
    val currentSoundEnabled by rememberUpdatedState(soundEnabled)
    val currentVibrationEnabled by rememberUpdatedState(
        vibrationEnabled
    )
    DisposableEffect(feedbackManager) {
        onDispose {
            feedbackManager.release()
        }
    }
    var driverStatus by remember {
        mutableStateOf(DriverStatus.ATTENTIVE)
    }
    var activeAlert by remember {
        mutableStateOf<DriverStatus?>(null)
    }
    LaunchedEffect(activeAlert) {
        activeAlert?.let { status ->
            feedbackManager.trigger(
                status = status,
                soundEnabled = currentSoundEnabled,
                vibrationEnabled = currentVibrationEnabled
            )
        }
    }
    var lastDismissedAlertStatus by remember {
        mutableStateOf<DriverStatus?>(null)
    }
    var lastDismissedAlertAt by remember {
        mutableLongStateOf(0L)
    }
    val alertCooldownMs = 8000L
    val statusColor = driverStatus.color()
    var currentEAR by remember {
        mutableFloatStateOf(0f)
    }
    var currentMAR by remember {
        mutableFloatStateOf(0f)
    }
    var poseDelta by remember {
        mutableStateOf(
            PoseDelta(
                yaw = 0f,
                pitch = 0f,
                roll = 0f
            )
        )
    }
    var headDeviationDegrees by remember {
        mutableFloatStateOf(0f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {

        StatusBadge(
            modifier = Modifier.align(Alignment.TopEnd),
            text = driverStatus.label(),
            color = statusColor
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
                accentColor = statusColor,
                onMetricsChanged = { metrics ->
                    currentEAR = metrics.ear
                    currentMAR = metrics.mar
                    headDeviationDegrees = calculateHeadDeviationDegrees(
                        currentMatrix = metrics.faceMatrix,
                        baseMatrix = CalibrationManager.calibration?.faceMatrixBase ?: emptyList()
                    )
                    poseDelta = calculatePoseDelta(
                        metrics = metrics,
                        calibration = CalibrationManager.calibration
                    )
                    val result = evaluator.evaluate(
                        metrics = metrics,
                        calibration = CalibrationManager.calibration
                    )
                    val newStatus = result.status
                    driverStatus = newStatus
                    onDriverStatusChanged(newStatus)
                    if (newStatus != DriverStatus.ATTENTIVE) {

                        val now = System.currentTimeMillis()

                        val blockedByCooldown =
                            lastDismissedAlertStatus == newStatus &&
                                    now - lastDismissedAlertAt < alertCooldownMs

                        val canShowNewAlert =
                            activeAlert == null && !blockedByCooldown

                        val shouldEscalateCurrentAlert =
                            activeAlert?.let { currentAlert ->
                                newStatus.isMoreSevereThan(currentAlert)
                            } ?: false

                        if (canShowNewAlert || shouldEscalateCurrentAlert) {
                            activeAlert = newStatus
                        }
                    }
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
                        text = formatMonitorDuration(effectiveDurationMs / 1_000L),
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
                        color =
                            if (driverStatus == DriverStatus.FATIGUE)
                                Color(0xFFFF3B47)
                            else
                                Color(0xFF00E676)
                    )

                    LiveMetricChip(
                        modifier = Modifier.weight(1f),
                        label = "MAR",
                        value = "%.2f".format(currentMAR),
                        color =
                            if (driverStatus == DriverStatus.YAWN)
                                Color(0xFFFFC107)
                            else
                                Color(0xFF00C8FF)
                    )

                    LiveMetricChip(
                        modifier = Modifier.weight(1f),
                        label = "Pose",
                        value = "${"%.0f".format(headDeviationDegrees)}°",
                        color =
                            if (driverStatus == DriverStatus.DISTRACTION) {
                                Color(0xFFFF9800)
                            } else {
                                Color(0xFF00E676)
                            }
                    )
                }

                Spacer(
                    Modifier.height(8.dp)
                )

                Text(
                    text = "ΔYaw: ${"%.2f".format(poseDelta.yaw)}  ·  " +
                            "ΔPitch: ${"%.2f".format(poseDelta.pitch)}  ·  " +
                            "ΔRoll: ${"%.0f".format(poseDelta.roll)}°",
                    color = Color(0xFF7F8AA8),
                    fontSize = 12.sp
                )

                Spacer(
                    Modifier.height(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            Color(0xFFFFC107).copy(alpha = 0.75f)
                        ),
                        onClick = onPauseMonitoring
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Pause,
                            contentDescription = null,
                            tint = Color(0xFFFFC107)
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Pausar",
                            color = Color(0xFFFFC107),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                Color(0xFFFF3B47).copy(alpha = 0.85f),
                            contentColor = Color.White
                        ),
                        onClick = onEndMonitoring
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Finalizar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        activeAlert?.let { alertStatus ->
            DriverAlertOverlay(
                status = alertStatus,
                color = alertStatus.color(),
                onDismiss = {
                    lastDismissedAlertStatus = alertStatus
                    lastDismissedAlertAt = System.currentTimeMillis()
                    onAlertAcknowledged(alertStatus)
                    feedbackManager.cancel()
                    activeAlert = null
                }
            )
        }
    }
}

@Composable
private fun PausedMonitorView(
    effectiveDurationMs: Long,
    onResumeRequested: () -> Unit,
    onEndMonitoring: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        StatusBadge(
            modifier = Modifier.align(Alignment.TopEnd),
            text = "PAUSADO",
            color = Color(0xFFFFC107)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Pause,
                contentDescription = null,
                tint = Color(0xFFFFC107),
                modifier = Modifier.size(64.dp)
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Turno pausado",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "La cámara, las alertas y el puntaje están detenidos.",
                color = Color(0xFFB6BDD2),
                fontSize = 16.sp
            )

            Spacer(Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color(0xFF061B25),
                border = BorderStroke(
                    1.dp,
                    Color(0xFFFFC107).copy(alpha = 0.6f)
                )
            ) {
                Text(
                    text = formatMonitorDuration(
                        effectiveDurationMs / 1_000L
                    ),
                    color = Color(0xFFFFC107),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 8.dp
                    )
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Al reanudar se validará nuevamente tu posición frente a la cámara.",
                color = Color(0xFF7F8AA8),
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00C8FF),
                    contentColor = Color.Black
                ),
                onClick = onResumeRequested
            ) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = null
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Reanudar monitoreo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    1.dp,
                    Color(0xFFFF6675).copy(alpha = 0.8f)
                ),
                onClick = onEndMonitoring
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = null,
                    tint = Color(0xFFFF6675)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Finalizar turno",
                    color = Color(0xFFFF6675),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DetectionPanel(
    accentColor: Color,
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
    val faceBadgeColor =
        if (faceDetected)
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

        val left = size.width * 0.08f
        val right = size.width * 0.92f
        val top = size.height * 0.10f
        val bottom = size.height * 0.90f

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

@Composable
fun DriverAlertOverlay(
    status: DriverStatus,
    color: Color,
    onDismiss: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Color.Black.copy(alpha = 0.35f)
            ),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
                .border(
                    width = 1.dp,
                    color = color.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(26.dp)
                ),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF111827)
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Surface(
                    modifier = Modifier.size(82.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = color.copy(alpha = 0.16f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = color.copy(alpha = 0.65f)
                    )
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Spacer(
                    Modifier.height(20.dp)
                )

                Text(
                    text = status.alertTitle(),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    Modifier.height(10.dp)
                )

                Text(
                    text = status.alertMessage(),
                    color = Color(0xFFC8CEDF),
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(
                    Modifier.height(24.dp)
                )

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = color,
                        contentColor = Color.Black
                    ),
                    onClick = {
                        onDismiss()
                    }
                ) {

                    Text(
                        text = status.alertAction(),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun MountVerificationView(
    onVerified: () -> Unit,
    onCancel: () -> Unit
) {

    val evaluator = remember {
        MountValidationEvaluator()
    }

    var validationResult by remember {
        mutableStateOf(
            MountValidationResult(
                status = MountValidationStatus.CHECKING,
                progress = 0f,
                message = "Buscando rostro..."
            )
        )
    }

    var verificationFinished by remember {
        mutableStateOf(false)
    }

    val accentColor =
        when (validationResult.status) {
            MountValidationStatus.VALIDATED ->
                Color(0xFF00E676)

            MountValidationStatus.CHECKING ->
                Color(0xFF00C8FF)

            else ->
                Color(0xFFFFC107)
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "VERIFICACIÓN DEL MONTAJE",
            color = Color(0xFF00C8FF),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            Modifier.height(10.dp)
        )

        Text(
            text = "Verificando posición del dispositivo",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            Modifier.height(8.dp)
        )

        Text(
            text = "Mantenga la postura normal de conducción.",
            color = Color.Gray,
            fontSize = 14.sp
        )

        Spacer(
            Modifier.height(24.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(390.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF0D142B))
                .border(
                    width = 1.dp,
                    color = accentColor.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(28.dp)
                )
        ) {

            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                onFaceDetected = { metrics ->

                    if (!verificationFinished) {

                        val result = evaluator.evaluate(
                            metrics = metrics,
                            calibration = CalibrationManager.calibration
                        )

                        validationResult = result

                        if (result.isValid) {
                            verificationFinished = true
                            onVerified()
                        }
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.18f))
            )

            FaceFrameOverlay(
                color = accentColor
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(18.dp),
                color = Color.Black.copy(alpha = 0.50f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = accentColor
                )
            ) {

                Text(
                    text = validationResult.message,
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    )
                )
            }
        }

        Spacer(
            Modifier.height(18.dp)
        )

        LinearProgressIndicator(
            progress = { validationResult.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = accentColor
        )

        Spacer(
            Modifier.height(16.dp)
        )

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = Color(0xFF7F8AA8)
            ),
            onClick = {
                evaluator.reset()
                onCancel()
            }
        ) {
            Text(
                text = "Cancelar",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun DriverStatus.label(): String {
    return when (this) {
        DriverStatus.ATTENTIVE -> "ATENTO"
        DriverStatus.FATIGUE -> "FATIGA"
        DriverStatus.YAWN -> "BOSTEZO"
        DriverStatus.OUT_OF_FRAME -> "FUERA DE ENCUADRE"
        DriverStatus.DISTRACTION -> "DISTRACCIÓN"
        DriverStatus.FACE_MISSING -> "ROSTRO NO DETECTADO"
        DriverStatus.MICROSLEEP -> "SOMNOLENCIA CRÍTICA"
    }
}

private fun DriverStatus.color(): Color {
    return when (this) {
        DriverStatus.ATTENTIVE -> Color(0xFF00E676)
        DriverStatus.FATIGUE -> Color(0xFFFF3B47)
        DriverStatus.YAWN -> Color(0xFFFFC107)
        DriverStatus.OUT_OF_FRAME -> Color(0xFFFF9800)
        DriverStatus.DISTRACTION -> Color(0xFFFF9800)
        DriverStatus.FACE_MISSING -> Color(0xFFFF3B47)
        DriverStatus.MICROSLEEP -> Color(0xFFFF1744)
    }
}

private fun DriverStatus.alertTitle(): String {
    return when (this) {
        DriverStatus.ATTENTIVE -> "Todo en orden"
        DriverStatus.FATIGUE -> "Fatiga detectada"
        DriverStatus.YAWN -> "Bostezo detectado"
        DriverStatus.OUT_OF_FRAME -> "Fuera de encuadre"
        DriverStatus.DISTRACTION -> "Distracción detectada"
        DriverStatus.FACE_MISSING -> "Rostro no detectado"
        DriverStatus.MICROSLEEP -> "Posible microsueño"
    }
}

private fun DriverStatus.alertMessage(): String {
    return when (this) {
        DriverStatus.ATTENTIVE ->
            "El conductor se mantiene atento."

        DriverStatus.FATIGUE ->
            "Se detectaron signos de somnolencia. Mantén los ojos abiertos y considera detenerte si estás cansado."

        DriverStatus.YAWN ->
            "Se detectó un posible bostezo. Mantente alerta y evalúa tomar un descanso."

        DriverStatus.OUT_OF_FRAME ->
            "Tu rostro está fuera del rango de detección. Ajusta tu posición frente a la cámara."

        DriverStatus.DISTRACTION ->
            "Tu cabeza se mantiene alejada de la postura normal de conducción. Vuelve tu atención a la vía."

        DriverStatus.FACE_MISSING ->
            "No se detecta tu rostro. Revisa la cámara, iluminación o posición del dispositivo."

        DriverStatus.MICROSLEEP ->
            "Se detectó un cierre ocular prolongado. Mantenga el control del vehículo y deténgase únicamente cuando sea seguro hacerlo."
    }
}

private fun DriverStatus.alertAction(): String {
    return when (this) {
        DriverStatus.ATTENTIVE -> "Continuar"
        DriverStatus.FATIGUE -> "Estoy despierto"
        DriverStatus.YAWN -> "Estoy atento"
        DriverStatus.OUT_OF_FRAME -> "Revisar posición"
        DriverStatus.DISTRACTION -> "Estoy atento"
        DriverStatus.FACE_MISSING -> "Corregir cámara"
        DriverStatus.MICROSLEEP -> "Reconocer alerta"
    }
}

private fun formatElapsedTime(elapsedMillis: Long): String {
    val totalMinutes = elapsedMillis / 60000

    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return "%02dh %02dm".format(hours, minutes)
}

private fun formatMonitorDuration(
    totalSeconds: Long
): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0L)

    val hours = safeSeconds / 3_600L
    val minutes = (safeSeconds % 3_600L) / 60L

    return "%02dh %02dm".format(hours, minutes)
}