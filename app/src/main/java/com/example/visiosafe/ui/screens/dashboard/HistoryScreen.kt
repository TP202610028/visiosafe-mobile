package com.example.visiosafe.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.visiosafe.data.local.entity.DriverEventEntity
import com.example.visiosafe.data.local.entity.DrivingSessionEntity
import com.example.visiosafe.data.local.relation.SessionWithEvents
import com.example.visiosafe.dms.DriverStatus
import com.example.visiosafe.dms.session.SafetyLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HistoryScreen(
    sessions: List<SessionWithEvents>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0E18),
                        Color(0xFF060912)
                    )
                )
            ),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 24.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Historial",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = sessions.size.sessionCountText(),
                color = Color(0xFF7D89A8),
                fontSize = 14.sp
            )

            Spacer(Modifier.height(16.dp))
        }

        item {
            HistoryTotalsCard(sessions)
        }

        if (sessions.isEmpty()) {
            item {
                EmptyHistoryCard()
            }
        } else {
            items(
                items = sessions,
                key = { it.session.sessionId }
            ) { sessionWithEvents ->
                HistorySessionCard(sessionWithEvents)
            }
        }
    }
}

@Composable
private fun HistoryTotalsCard(
    sessions: List<SessionWithEvents>
) {
    val totalDurationMs = sessions.sumOf {
        it.session.totalDurationMs
    }

    val totalAlerts = sessions.sumOf {
        it.session.totalEvents
    }

    val averageScore =
        if (sessions.isEmpty()) {
            0
        } else {
            sessions
                .map { it.session.safetyScore }
                .average()
                .roundToInt()
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 20.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HistoryTotalItem(
                value = formatTotalMonitored(totalDurationMs),
                label = "Total monitoreado",
                color = Color(0xFF00C8FF)
            )

            HistoryTotalItem(
                value = totalAlerts.toString(),
                label = "Total alertas",
                color = Color(0xFFFFC107)
            )

            HistoryTotalItem(
                value = "$averageScore%",
                label = "Puntaje medio",
                color = Color(0xFF00E676)
            )
        }
    }
}

@Composable
private fun HistoryTotalItem(
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = color,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = label,
            color = Color(0xFF7D89A8),
            fontSize = 10.sp
        )
    }
}

@Composable
private fun HistorySessionCard(
    sessionWithEvents: SessionWithEvents
) {
    val session = sessionWithEvents.session
    val events = sessionWithEvents.events

    val level = session.toSafetyLevel()
    val scoreColor = level.scoreColor()

    val fatigueCount =
        events.countStatus(DriverStatus.FATIGUE) +
                events.countStatus(DriverStatus.MICROSLEEP)

    val distractionCount =
        events.countStatus(DriverStatus.DISTRACTION)

    val yawnCount =
        events.countStatus(DriverStatus.YAWN)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = scoreColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = formatHistoryDate(
                            session.startedAtEpochMs
                        ),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "${formatClock(session.startedAtEpochMs)} – ${
                            formatClock(session.endedAtEpochMs)
                        }",
                        color = Color(0xFF7D89A8),
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = "${session.safetyScore}%",
                    color = scoreColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccessTime,
                    contentDescription = null,
                    tint = Color(0xFF7D89A8),
                    modifier = Modifier.size(17.dp)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    text = formatSessionDuration(
                        session.totalDurationMs
                    ),
                    color = Color(0xFFB6BDD2),
                    fontSize = 14.sp
                )

                Spacer(Modifier.width(16.dp))

                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = if (session.totalEvents == 0) {
                        Color(0xFF00E676)
                    } else {
                        Color(0xFFFF4D5E)
                    },
                    modifier = Modifier.size(17.dp)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    text = session.totalEvents.alertCountText(),
                    color = if (session.totalEvents == 0) {
                        Color(0xFF00E676)
                    } else {
                        Color(0xFFFF4D5E)
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (
                fatigueCount > 0 ||
                distractionCount > 0 ||
                yawnCount > 0
            ) {
                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (fatigueCount > 0) {
                        EventChip(
                            text = fatigueCount.eventLabel("fatiga"),
                            color = Color(0xFFFF4D5E)
                        )
                    }

                    if (distractionCount > 0) {
                        EventChip(
                            text = distractionCount.eventLabel("distracción"),
                            color = Color(0xFFFF9800)
                        )
                    }

                    if (yawnCount > 0) {
                        EventChip(
                            text = yawnCount.eventLabel("bostezo"),
                            color = Color(0xFFFFC107)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventChip(
    text: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 6.dp
            ),
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyHistoryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Todavía no hay turnos guardados.",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Finalice un turno monitoreado para verlo aquí.",
                color = Color(0xFF7D89A8),
                fontSize = 14.sp
            )
        }
    }
}

private fun List<DriverEventEntity>.countStatus(
    status: DriverStatus
): Int {
    return count { event ->
        event.status == status.name
    }
}

private fun DrivingSessionEntity.toSafetyLevel(): SafetyLevel {
    return runCatching {
        SafetyLevel.valueOf(safetyLevel)
    }.getOrDefault(
        SafetyLevel.ACCEPTABLE
    )
}

private fun SafetyLevel.scoreColor(): Color {
    return when (this) {
        SafetyLevel.EXCELLENT -> Color(0xFF00E676)
        SafetyLevel.ACCEPTABLE -> Color(0xFF00C8FF)
        SafetyLevel.CAUTION -> Color(0xFFFFC107)
        SafetyLevel.HIGH_RISK -> Color(0xFFFF9800)
        SafetyLevel.CRITICAL -> Color(0xFFFF1744)
    }
}

private fun Int.sessionCountText(): String {
    return when (this) {
        0 -> "Sin sesiones registradas"
        1 -> "1 sesión registrada"
        else -> "$this sesiones registradas"
    }
}

private fun Int.alertCountText(): String {
    return when (this) {
        0 -> "Sin alertas"
        1 -> "1 alerta"
        else -> "$this alertas"
    }
}

private fun Int.eventLabel(label: String): String {
    return "$this $label"
}

private fun formatTotalMonitored(
    durationMs: Long
): String {
    val minutes = durationMs / 60_000L

    return when {
        minutes > 0L -> "${minutes}min"
        else -> "${durationMs / 1_000L}s"
    }
}

private fun formatSessionDuration(
    durationMs: Long
): String {
    val totalSeconds =
        (durationMs / 1_000L).coerceAtLeast(0L)

    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L

    return when {
        hours > 0L -> "${hours}h ${minutes}min"
        minutes > 0L -> "${minutes}min"
        else -> "${seconds}s"
    }
}

private fun formatHistoryDate(
    epochMs: Long
): String {
    return SimpleDateFormat(
        "dd MMM. yyyy",
        Locale("es", "ES")
    ).format(Date(epochMs))
}

private fun formatClock(
    epochMs: Long
): String {
    return SimpleDateFormat(
        "hh:mm a",
        Locale("es", "ES")
    ).format(Date(epochMs))
}