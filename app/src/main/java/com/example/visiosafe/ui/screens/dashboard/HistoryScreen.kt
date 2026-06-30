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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.util.Calendar
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton

@Composable
fun HistoryScreen(
    sessions: List<SessionWithEvents>,
    onDeleteSession: (String) -> Unit
) {
    var selectedPeriod by remember {
        mutableStateOf(HistoryPeriod.TODAY)
    }

    var selectedFilter by remember {
        mutableStateOf(HistoryFilter.ALL)
    }

    var sessionPendingDeletion by remember {
        mutableStateOf<SessionWithEvents?>(null)
    }

    val sessionsInPeriod = remember(
        sessions,
        selectedPeriod
    ) {
        val nowEpochMs = System.currentTimeMillis()

        sessions.filter { session ->
            session.isWithinPeriod(
                period = selectedPeriod,
                nowEpochMs = nowEpochMs
            )
        }
    }

    val visibleSessions = remember(
        sessionsInPeriod,
        selectedFilter
    ) {
        sessionsInPeriod
            .filter { session ->
                session.matchesFilter(selectedFilter)
            }
            .sortedByDescending { session ->
                session.session.endedAtEpochMs
            }
    }

    val groupedSessions = remember(visibleSessions) {
        visibleSessions.groupBy { session ->
            formatHistoryDate(
                session.session.startedAtEpochMs
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0E18),
                        Color(0xFF060912)
                    )
                )
            )
    ) {
        val sessionToDelete = sessionPendingDeletion

        if (sessionToDelete != null) {
            val session = sessionToDelete.session

            AlertDialog(
                onDismissRequest = {
                    sessionPendingDeletion = null
                },
                containerColor = Color(0xFF11192B),
                titleContentColor = Color.White,
                textContentColor = Color(0xFFB6BDD2),
                title = {
                    Text("¿Eliminar monitoreo?")
                },
                text = {
                    Text(
                        text =
                            "Se eliminará el monitoreo del ${
                                formatHistoryDate(
                                    session.startedAtEpochMs
                                )
                            } (${formatSessionDuration(
                                session.totalDurationMs
                            )}).\n\n" +
                                    "Dejará de estar disponible en este dispositivo " +
                                    "y en tu historial sincronizado. Si no hay Internet, " +
                                    "se ocultará ahora y se eliminará cuando vuelva la conexión."
                    )
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF4D5E),
                            contentColor = Color.Black
                        ),
                        onClick = {
                            onDeleteSession(
                                session.sessionId
                            )

                            sessionPendingDeletion = null
                        }
                    ) {
                        Text(
                            text = "Eliminar",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            sessionPendingDeletion = null
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        HistoryFixedHeader(
            sessions = visibleSessions,
            selectedPeriod = selectedPeriod,
            selectedFilter = selectedFilter,
            onPeriodSelected = { period ->
                selectedPeriod = period
            },
            onFilterSelected = { filter ->
                selectedFilter = filter
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                sessions.isEmpty() -> {
                    item {
                        EmptyHistoryCard()
                    }
                }

                visibleSessions.isEmpty() -> {
                    item {
                        EmptyFilterResultsCard(
                            period = selectedPeriod,
                            filter = selectedFilter
                        )
                    }
                }

                else -> {
                    groupedSessions.forEach { (
                                                  dateLabel,
                                                  dateSessions
                                              ) ->
                        item(
                            key = "date_$dateLabel"
                        ) {
                            HistoryDateHeader(
                                dateLabel = dateLabel
                            )
                        }

                        items(
                            items = dateSessions,
                            key = { item ->
                                item.session.sessionId
                            }
                        ) { sessionWithEvents ->
                            HistorySessionCard(
                                sessionWithEvents = sessionWithEvents,
                                onDelete = {
                                    sessionPendingDeletion = sessionWithEvents
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class HistoryPeriod(
    val label: String
) {
    TODAY("Hoy"),
    LAST_7_DAYS("7 días"),
    LAST_30_DAYS("30 días"),
    ALL("Todo")
}

private enum class HistoryFilter(
    val label: String
) {
    ALL("Todos"),
    FATIGUE("Fatiga"),
    DISTRACTION("Distracción"),
    YAWN("Bostezos"),
    MICROSLEEP("Microsueño")
}

@Composable
private fun HistoryChoiceChip(
    text: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(
            onClick = onClick
        ),
        shape = RoundedCornerShape(999.dp),
        color = color.copy(
            alpha = if (selected) 0.18f else 0.10f
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = color.copy(
                alpha = if (selected) 0.75f else 0.35f
            )
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 8.dp
            ),
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun HistoryDateHeader(
    dateLabel: String
) {
    Text(
        text = dateLabel.uppercase(),
        color = Color(0xFF00C8FF),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(
            top = 8.dp,
            bottom = 2.dp
        )
    )
}

@Composable
private fun HistoryFixedHeader(
    sessions: List<SessionWithEvents>,
    selectedPeriod: HistoryPeriod,
    selectedFilter: HistoryFilter,
    onPeriodSelected: (HistoryPeriod) -> Unit,
    onFilterSelected: (HistoryFilter) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 20.dp,
                vertical = 22.dp
            )
    ) {
        Text(
            text = "Historial",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "${sessions.size.sessionCountText()} · ${selectedPeriod.description()}",
            color = Color(0xFF7D89A8),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(16.dp))

        HistoryTotalsCard(
            sessions = sessions
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = "PERÍODO",
            color = Color(0xFF7D89A8),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryPeriod.entries.forEach { period ->
                HistoryChoiceChip(
                    text = period.label,
                    selected = selectedPeriod == period,
                    color = Color(0xFF00C8FF),
                    onClick = {
                        onPeriodSelected(period)
                    }
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "EVENTO",
            color = Color(0xFF7D89A8),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryFilter.entries.forEach { filter ->
                HistoryChoiceChip(
                    text = filter.label,
                    selected = selectedFilter == filter,
                    color = filter.color(),
                    onClick = {
                        onFilterSelected(filter)
                    }
                )
            }
        }
    }
}

@Composable
private fun HistoryFilterChip(
    filter: HistoryFilter,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color =
        if (selected) {
            Color(0xFF00C8FF)
        } else {
            Color(0xFF7D89A8)
        }

    Surface(
        modifier = Modifier.clickable(
            onClick = onClick
        ),
        shape = RoundedCornerShape(999.dp),
        color = color.copy(
            alpha = if (selected) 0.18f else 0.10f
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = color.copy(
                alpha = if (selected) 0.70f else 0.35f
            )
        )
    ) {
        Text(
            text = filter.label,
            modifier = Modifier.padding(
                horizontal = 14.dp,
                vertical = 8.dp
            ),
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyFilterResultsCard(
    filter: HistoryFilter
) {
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
                text = "No hay resultados",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "No se encontraron turnos con alertas de ${filter.label.lowercase()}.",
                color = Color(0xFF7D89A8),
                fontSize = 14.sp
            )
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

    val averageScore = calculateWeightedAverageScore(
        sessions = sessions
    )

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
                    horizontal = 12.dp,
                    vertical = 20.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HistoryTotalItem(
                modifier = Modifier.weight(1f),
                value = formatTotalMonitored(totalDurationMs),
                label = "Total monitoreado",
                color = Color(0xFF00C8FF)
            )

            HistoryTotalItem(
                modifier = Modifier.weight(1f),
                value = totalAlerts.toString(),
                label = "Total alertas",
                color = Color(0xFFFFC107)
            )

            HistoryTotalItem(
                modifier = Modifier.weight(1f),
                value = "$averageScore%",
                label = "Puntaje medio",
                color = Color(0xFF00E676)
            )
        }
    }
}

@Composable
private fun HistoryTotalItem(
    modifier: Modifier,
    value: String,
    label: String,
    color: Color
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = color,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = label,
            color = Color(0xFF7D89A8),
            fontSize = 10.sp,
            lineHeight = 13.sp
        )
    }
}

@Composable
private fun HistorySessionCard(
    sessionWithEvents: SessionWithEvents,
    onDelete: () -> Unit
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
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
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

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    IconButton(
                        onClick = onDelete
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Eliminar monitoreo",
                            tint = Color(0xFFFF6675)
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "${session.safetyScore}%",
                        color = scoreColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
    val totalSeconds =
        (durationMs / 1_000L).coerceAtLeast(0L)

    val hours = totalSeconds / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L

    return when {
        hours > 0L -> "${hours}h ${minutes}m"
        minutes > 0L -> "${minutes}min"
        else -> "${seconds}s"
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

private fun SessionWithEvents.isWithinPeriod(
    period: HistoryPeriod,
    nowEpochMs: Long
): Boolean {
    val sessionEndedAt = session.endedAtEpochMs

    return when (period) {
        HistoryPeriod.TODAY -> {
            sessionEndedAt >= startOfDay(nowEpochMs)
        }

        HistoryPeriod.LAST_7_DAYS -> {
            sessionEndedAt >= startOfDaysAgo(
                nowEpochMs = nowEpochMs,
                daysAgo = 6
            )
        }

        HistoryPeriod.LAST_30_DAYS -> {
            sessionEndedAt >= startOfDaysAgo(
                nowEpochMs = nowEpochMs,
                daysAgo = 29
            )
        }

        HistoryPeriod.ALL -> true
    }
}

private fun SessionWithEvents.matchesFilter(
    filter: HistoryFilter
): Boolean {
    return when (filter) {
        HistoryFilter.ALL -> true

        HistoryFilter.FATIGUE -> {
            events.any { event ->
                event.status == DriverStatus.FATIGUE.name
            }
        }

        HistoryFilter.DISTRACTION -> {
            events.any { event ->
                event.status == DriverStatus.DISTRACTION.name
            }
        }

        HistoryFilter.YAWN -> {
            events.any { event ->
                event.status == DriverStatus.YAWN.name
            }
        }

        HistoryFilter.MICROSLEEP -> {
            events.any { event ->
                event.status == DriverStatus.MICROSLEEP.name
            }
        }
    }
}

private fun calculateWeightedAverageScore(
    sessions: List<SessionWithEvents>
): Int {
    if (sessions.isEmpty()) {
        return 0
    }

    val totalWeight = sessions.sumOf { session ->
        session.session.totalDurationMs.coerceAtLeast(1L)
    }

    val weightedSum = sessions.sumOf { session ->
        session.session.safetyScore.toDouble() *
                session.session.totalDurationMs
                    .coerceAtLeast(1L)
                    .toDouble()
    }

    return (weightedSum / totalWeight.toDouble())
        .roundToInt()
        .coerceIn(0, 100)
}

private fun startOfDay(
    epochMs: Long
): Long {
    return Calendar.getInstance().apply {
        timeInMillis = epochMs

        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun startOfDaysAgo(
    nowEpochMs: Long,
    daysAgo: Int
): Long {
    return Calendar.getInstance().apply {
        timeInMillis = nowEpochMs

        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)

        add(Calendar.DAY_OF_YEAR, -daysAgo)
    }.timeInMillis
}

private fun HistoryPeriod.description(): String {
    return when (this) {
        HistoryPeriod.TODAY -> "Hoy"
        HistoryPeriod.LAST_7_DAYS -> "Últimos 7 días"
        HistoryPeriod.LAST_30_DAYS -> "Últimos 30 días"
        HistoryPeriod.ALL -> "Historial completo"
    }
}

private fun HistoryFilter.color(): Color {
    return when (this) {
        HistoryFilter.ALL -> Color(0xFF00C8FF)
        HistoryFilter.FATIGUE -> Color(0xFFFF4D5E)
        HistoryFilter.DISTRACTION -> Color(0xFFFF9800)
        HistoryFilter.YAWN -> Color(0xFFFFC107)
        HistoryFilter.MICROSLEEP -> Color(0xFFFF1744)
    }
}

@Composable
private fun EmptyFilterResultsCard(
    period: HistoryPeriod,
    filter: HistoryFilter
) {
    val message = when (filter) {
        HistoryFilter.ALL ->
            "No hay turnos registrados para ${period.description().lowercase()}."

        else ->
            "No hay alertas de ${filter.label.lowercase()} en ${period.description().lowercase()}."
    }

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
                text = "No hay resultados",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = message,
                color = Color(0xFF7D89A8),
                fontSize = 14.sp
            )
        }
    }
}