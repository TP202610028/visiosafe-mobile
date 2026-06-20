package com.example.visiosafe.ui.screens.summary

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.visiosafe.dms.DriverStatus
import com.example.visiosafe.dms.session.DriverEvent
import com.example.visiosafe.dms.session.DrivingSession
import com.example.visiosafe.dms.session.SafetyLevel
import com.example.visiosafe.dms.session.SessionMetrics
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun TurnSummaryScreen(
    session: DrivingSession,
    metrics: SessionMetrics,
    onViewHistory: () -> Unit,
    onGoHome: () -> Unit
) {
    val scoreColor = metrics.safetyLevel.color()

    Scaffold(
        containerColor = Color(0xFF080C16),
        bottomBar = {
            SummaryActionBar(
                onViewHistory = onViewHistory,
                onGoHome = onGoHome
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A0E18),
                            Color(0xFF060912)
                        )
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(
                text = "TURNO FINALIZADO",
                color = Color(0xFF00C8FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Resumen del Turno",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(22.dp))

            ScoreCard(
                score = metrics.safetyScore,
                level = metrics.safetyLevel,
                color = scoreColor
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "TIEMPO MONITOREADO",
                color = Color(0xFF7D89A8),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            TimeMonitoredCard(
                durationMs = metrics.totalDurationMs,
                startedAtEpochMs = session.startedAtEpochMs,
                endedAtEpochMs = session.endedAtEpochMs
            )

            Spacer(Modifier.height(22.dp))

            Text(
                text = "EVENTOS DETECTADOS",
                color = Color(0xFF7D89A8),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EventCountCard(
                    modifier = Modifier.weight(1f),
                    count = metrics.fatigueCount + metrics.microsleepCount,
                    label = "Alertas de fatiga",
                    color = Color(0xFFFF4D5E)
                )

                EventCountCard(
                    modifier = Modifier.weight(1f),
                    count = metrics.distractionCount,
                    label = "Alertas de distracción",
                    color = Color(0xFF00E676)
                )
            }

            Spacer(Modifier.height(22.dp))

            TimelineSection(
                events = session.events
            )

            Spacer(Modifier.height(22.dp))

            ScoreBreakdownCard(metrics)

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ScoreCard(
    score: Int,
    level: SafetyLevel,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = color.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11172A)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PUNTAJE DE SEGURIDAD",
                color = Color(0xFF7D89A8),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = score.toString(),
                color = color,
                fontSize = 68.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = level.summaryText(),
                color = color,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TimeMonitoredCard(
    durationMs: Long,
    startedAtEpochMs: Long,
    endedAtEpochMs: Long?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.AccessTime,
                contentDescription = null,
                tint = Color(0xFF00C8FF),
                modifier = Modifier.size(30.dp)
            )

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    text = formatDuration(durationMs),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${formatClock(startedAtEpochMs)} – ${
                        endedAtEpochMs?.let(::formatClock) ?: "En curso"
                    }",
                    color = Color(0xFF7D89A8),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun EventCountCard(
    modifier: Modifier,
    count: Int,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier
            .height(140.dp)
            .border(
                width = 1.dp,
                color = color.copy(alpha = 0.40f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = count.toString(),
                color = color,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = label,
                color = Color(0xFF7D89A8),
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun TimelineSection(
    events: List<DriverEvent>
) {
    Text(
        text = "LÍNEA DE TIEMPO",
        color = Color(0xFF7D89A8),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(12.dp))

    if (events.isEmpty()) {
        EmptyTimelineCard()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(
                min = 110.dp,
                max = 250.dp
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = events.sortedByDescending { it.startedAtEpochMs },
            key = { it.id }
        ) { event ->
            TimelineEventCard(event)
        }
    }
}

@Composable
private fun TimelineEventCard(
    event: DriverEvent
) {
    val eventColor = event.status.timelineColor()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = eventColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = eventColor,
                modifier = Modifier.size(22.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    text = event.status.timelineLabel(),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${formatClock(event.startedAtEpochMs)} · ${
                        formatEventDuration(event.durationMs ?: 0L)
                    }",
                    color = Color(0xFF7D89A8),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun EmptyTimelineCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Text(
            text = "No se registraron eventos relevantes.",
            modifier = Modifier.padding(16.dp),
            color = Color(0xFF7D89A8),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ScoreBreakdownCard(
    metrics: SessionMetrics
) {
    val fatiguePenalty =
        metrics.penaltyByStatus[DriverStatus.FATIGUE].orZero() +
                metrics.penaltyByStatus[DriverStatus.MICROSLEEP].orZero()

    val distractionPenalty =
        metrics.penaltyByStatus[DriverStatus.DISTRACTION].orZero()

    val trackingPenalty =
        metrics.penaltyByStatus[DriverStatus.FACE_MISSING].orZero() +
                metrics.penaltyByStatus[DriverStatus.OUT_OF_FRAME].orZero()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFF00C8FF).copy(alpha = 0.25f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF08202A)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "DESGLOSE DEL PUNTAJE",
                color = Color(0xFF00C8FF),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(14.dp))

            BreakdownRow(
                label = "Base inicial",
                value = "+100",
                valueColor = Color(0xFF00E676)
            )

            BreakdownRow(
                label = "Fatiga / microsueño",
                value = "-$fatiguePenalty",
                valueColor = Color(0xFFFF4D5E)
            )

            BreakdownRow(
                label = "Distracción",
                value = "-$distractionPenalty",
                valueColor = Color(0xFFFF9800)
            )

            BreakdownRow(
                label = "Seguimiento no disponible",
                value = "-$trackingPenalty",
                valueColor = Color(0xFFFFC107)
            )
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = Color(0xFFB6BDD2),
            fontSize = 14.sp
        )

        Text(
            text = value,
            color = valueColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SummaryActionBar(
    onViewHistory: () -> Unit,
    onGoHome: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF090D18)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    horizontal = 20.dp,
                    vertical = 14.dp
                )
        ) {
            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color(0xFF00C8FF).copy(alpha = 0.55f)
                ),
                onClick = onViewHistory
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = Color(0xFF00C8FF)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Ver Historial",
                    color = Color(0xFF00C8FF),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(10.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF151B2C),
                    contentColor = Color(0xFF7D89A8)
                ),
                onClick = onGoHome
            ) {
                Icon(
                    imageVector = Icons.Outlined.Home,
                    contentDescription = null
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Ir al Inicio",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun Int?.orZero(): Int = this ?: 0

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1_000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L

    return when {
        hours > 0L -> "${hours}h ${minutes}m"
        minutes > 0L -> "${hours}h ${minutes}m"
        else -> "${seconds}s"
    }
}

private fun formatEventDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1_000L).coerceAtLeast(0L)

    return when {
        totalSeconds >= 60L -> {
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L
            "${minutes}m ${seconds}s"
        }

        else -> "${totalSeconds}s"
    }
}

private fun formatClock(epochMs: Long): String {
    return SimpleDateFormat(
        "hh:mm a",
        Locale.getDefault()
    ).format(Date(epochMs))
}

private fun SafetyLevel.summaryText(): String {
    return when (this) {
        SafetyLevel.EXCELLENT -> "Excelente"
        SafetyLevel.ACCEPTABLE -> "Buena"
        SafetyLevel.CAUTION -> "Mejorar"
        SafetyLevel.HIGH_RISK -> "Riesgo elevado"
        SafetyLevel.CRITICAL -> "Crítico"
    }
}

private fun SafetyLevel.color(): Color {
    return when (this) {
        SafetyLevel.EXCELLENT -> Color(0xFF00E676)
        SafetyLevel.ACCEPTABLE -> Color(0xFF00C8FF)
        SafetyLevel.CAUTION -> Color(0xFFFFC107)
        SafetyLevel.HIGH_RISK -> Color(0xFFFF9800)
        SafetyLevel.CRITICAL -> Color(0xFFFF1744)
    }
}

private fun DriverStatus.timelineLabel(): String {
    return when (this) {
        DriverStatus.YAWN -> "Bostezo detectado"
        DriverStatus.DISTRACTION -> "Distracción detectada"
        DriverStatus.OUT_OF_FRAME -> "Fuera de encuadre"
        DriverStatus.FACE_MISSING -> "Rostro no detectado"
        DriverStatus.FATIGUE -> "Fatiga detectada"
        DriverStatus.MICROSLEEP -> "Posible microsueño"
        DriverStatus.ATTENTIVE -> "Sin evento"
    }
}

private fun DriverStatus.timelineColor(): Color {
    return when (this) {
        DriverStatus.YAWN -> Color(0xFFFFC107)
        DriverStatus.DISTRACTION -> Color(0xFF00E676)
        DriverStatus.OUT_OF_FRAME -> Color(0xFFFF9800)
        DriverStatus.FACE_MISSING -> Color(0xFFFF4D5E)
        DriverStatus.FATIGUE -> Color(0xFFFF4D5E)
        DriverStatus.MICROSLEEP -> Color(0xFFFF1744)
        DriverStatus.ATTENTIVE -> Color(0xFF7D89A8)
    }
}