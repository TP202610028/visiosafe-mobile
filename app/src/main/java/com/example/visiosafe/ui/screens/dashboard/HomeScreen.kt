package com.example.visiosafe.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.visiosafe.dms.DriverStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    isMonitoring: Boolean,
    isPaused: Boolean,
    turnStartedAtMillis: Long?,
    dashboardData: HomeDashboardData,
    onStartTurn: () -> Unit
) {
    val monitoredTime = formatHomeDuration(
        dashboardData.todayMonitoredDurationMs
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(
                horizontal = 20.dp,
                vertical = 20.dp
            )
    ) {

        Text(
            text = "Bienvenido, Conductor",
            color = Color(0xFF7F8AA8),
            fontSize = 15.sp
        )

        Spacer(
            Modifier.height(4.dp)
        )

        Text(
            text = "Dashboard",
            color = Color.White,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            Modifier.height(26.dp)
        )

        SystemStatusCard(
            isMonitoring = isMonitoring,
            isPaused = isPaused,
            turnStartedAtMillis = turnStartedAtMillis,
            onStartTurn = onStartTurn
        )

        Spacer(
            Modifier.height(28.dp)
        )

        SectionTitle(
            text = "HOY"
        )

        Spacer(
            Modifier.height(14.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.AccessTime,
                value = monitoredTime.value,
                unit = monitoredTime.unit,
                label = "Tiempo monitoreado",
                color = Color(0xFF00C8FF)
            )

            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.WarningAmber,
                value = dashboardData.todayAlertCount.toString(),
                unit = "",
                label = "Alertas emitidas",
                color = Color(0xFFFFC107)
            )
        }

        Spacer(
            Modifier.height(14.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.TrendingUp,
                value = dashboardData.todaySafetyScore?.toString() ?: "—",
                unit = if (dashboardData.todaySafetyScore != null) "%" else "",
                label = "Puntaje de hoy",
                color = Color(0xFF00E676),
                highlighted = dashboardData.todaySafetyScore != null
            )

            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Shield,
                value = dashboardData.todayCompletedTurns.toString(),
                unit = "",
                label = "Turnos completados",
                color = Color(0xFF00C8FF)
            )
        }

        Spacer(
            Modifier.height(28.dp)
        )

        SectionTitle(
            text = "ÚLTIMA ALERTA"
        )

        Spacer(
            Modifier.height(14.dp)
        )

        LastAlertCard(
            lastAlert = dashboardData.lastAlert
        )

        Spacer(
            Modifier.height(24.dp)
        )

        SafetyTipCard()

        Spacer(
            Modifier.height(24.dp)
        )
    }
}

@Composable
fun SystemStatusCard(
    isMonitoring: Boolean,
    isPaused: Boolean,
    turnStartedAtMillis: Long?,
    onStartTurn: () -> Unit
) {
    val title = when {
        isPaused -> "MONITOREO PAUSADO"
        isMonitoring -> "MONITOREO ACTIVO"
        else -> "SISTEMA LISTO"
    }

    val statusText = when {
        isPaused -> "PAUSADO"
        isMonitoring -> "ACTIVO"
        else -> "INACTIVO"
    }

    val statusColor = when {
        isPaused -> Color(0xFFFFC107)
        isMonitoring -> Color(0xFF00E676)
        else -> Color(0xFF7F8AA8)
    }

    val description = when {
        isPaused ->
            "El turno está pausado. La cámara, las alertas y el puntaje están detenidos."

        isMonitoring ->
            "El sistema está monitoreando el estado del conductor en tiempo real."

        else ->
            "Todos los sistemas operativos. Inicie el monitoreo para comenzar su turno."
    }

    val buttonText = when {
        isPaused -> "Volver al monitor"
        isMonitoring -> "Ver monitoreo"
        else -> "Iniciar turno"
    }

    val buttonColor = when {
        isPaused -> Color(0xFFFFC107)
        isMonitoring -> Color(0xFF00E676)
        else -> Color(0xFF00C8FF)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFF00C8FF).copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF061B25)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Outlined.Security,
                    contentDescription = null,
                    tint = Color(0xFF00C8FF),
                    modifier = Modifier.size(22.dp)
                )

                Spacer(
                    Modifier.width(10.dp)
                )

                Text(
                    text = title,
                    color = if (isMonitoring) Color(0xFF00E676) else Color(0xFF00C8FF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(
                    Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFF26344E)
                ) {

                    Text(
                        text = statusText,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 7.dp
                        )
                    )
                }
            }

            Spacer(
                Modifier.height(18.dp)
            )

            Text(
                text = description,
                color = Color(0xFFB6BDD2),
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

            if (isMonitoring && turnStartedAtMillis != null) {
                Spacer(
                    Modifier.height(14.dp)
                )
                Text(
                    text = "Turno en curso",
                    color = Color(0xFF7F8AA8),
                    fontSize = 13.sp
                )
            }

            Spacer(
                Modifier.height(20.dp)
            )

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.Black
                ),
                onClick = {
                    onStartTurn()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null
                )

                Spacer(
                    Modifier.width(8.dp)
                )

                Text(
                    text = buttonText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun SectionTitle(
    text: String
) {

    Text(
        text = text,
        color = Color(0xFF7F8AA8),
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp
    )
}

@Composable
fun MetricCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    unit: String,
    label: String,
    color: Color,
    highlighted: Boolean = false
) {

    Card(
        modifier = modifier
            .height(140.dp)
            .then(
                if (highlighted) {
                    Modifier.border(
                        width = 1.dp,
                        color = color.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(20.dp)
                    )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0C152A)
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )

            Column {

                Row(
                    verticalAlignment = Alignment.Bottom
                ) {

                    Text(
                        text = value,
                        color = color,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (unit.isNotEmpty()) {

                        Spacer(
                            Modifier.width(4.dp)
                        )

                        Text(
                            text = unit,
                            color = color,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                bottom = 5.dp
                            )
                        )
                    }
                }

                Text(
                    text = label,
                    color = Color(0xFF7F8AA8),
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun LastAlertCard(
    lastAlert: HomeLastAlert?
) {
    val alertColor = lastAlert?.status?.homeColor()
        ?: Color(0xFFFF4D5E)

    val title = lastAlert?.status?.homeLabel()
        ?: "Sin alertas recientes"

    val description = lastAlert?.let { alert ->
        "Registrada ${formatAlertMoment(alert.occurredAtEpochMs)}"
    } ?: "Inicie un turno para comenzar el monitoreo"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = alertColor.copy(alpha = 0.35f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF111827)
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = alertColor.copy(alpha = 0.15f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = alertColor
                    )
                }
            }

            Spacer(
                Modifier.width(14.dp)
            )

            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = description,
                    color = Color(0xFF7F8AA8),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun SafetyTipCard() {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFF00E676).copy(alpha = 0.30f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF061F18)
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(
                text = "CONSEJO DE SEGURIDAD",
                color = Color(0xFF00E676),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                Modifier.height(8.dp)
            )

            Text(
                text = "Descansa al menos 15 minutos por cada 2 horas de conducción continua.",
                color = Color(0xFFD6DAE8),
                fontSize = 15.sp,
                lineHeight = 21.sp
            )
        }
    }
}

private data class HomeDurationDisplay(
    val value: String,
    val unit: String
)

private fun formatHomeDuration(
    durationMs: Long
): HomeDurationDisplay {
    val totalMinutes =
        (durationMs / 60_000L).coerceAtLeast(0L)

    return when {
        totalMinutes >= 60L -> {
            val totalHours =
                durationMs.toDouble() / 3_600_000.0

            HomeDurationDisplay(
                value = String.format(
                    Locale("es", "ES"),
                    "%.1f",
                    totalHours
                ),
                unit = "h"
            )
        }

        else -> {
            HomeDurationDisplay(
                value = totalMinutes.toString(),
                unit = "min"
            )
        }
    }
}

private fun DriverStatus.homeLabel(): String {
    return when (this) {
        DriverStatus.YAWN -> "Bostezo detectado"
        DriverStatus.DISTRACTION -> "Distracción detectada"
        DriverStatus.OUT_OF_FRAME -> "Fuera de encuadre"
        DriverStatus.FACE_MISSING -> "Rostro no detectado"
        DriverStatus.FATIGUE -> "Fatiga detectada"
        DriverStatus.MICROSLEEP -> "Posible microsueño"
        DriverStatus.ATTENTIVE -> "Sin alertas recientes"
    }
}

private fun DriverStatus.homeColor(): Color {
    return when (this) {
        DriverStatus.YAWN -> Color(0xFFFFC107)
        DriverStatus.DISTRACTION -> Color(0xFFFF9800)
        DriverStatus.OUT_OF_FRAME -> Color(0xFFFF9800)
        DriverStatus.FACE_MISSING -> Color(0xFFFF4D5E)
        DriverStatus.FATIGUE -> Color(0xFFFF4D5E)
        DriverStatus.MICROSLEEP -> Color(0xFFFF1744)
        DriverStatus.ATTENTIVE -> Color(0xFF7F8AA8)
    }
}

private fun formatAlertMoment(
    epochMs: Long
): String {
    return SimpleDateFormat(
        "dd MMM · hh:mm a",
        Locale("es", "ES")
    ).format(Date(epochMs))
}