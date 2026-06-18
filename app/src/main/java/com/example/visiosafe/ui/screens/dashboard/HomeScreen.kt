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

@Composable
fun HomeScreen(
    onStartTurn: () -> Unit
) {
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
                value = "0",
                unit = "h",
                label = "Horas monitoreadas",
                color = Color(0xFF00C8FF)
            )

            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.WarningAmber,
                value = "0",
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
                value = "100",
                unit = "%",
                label = "Puntaje de seguridad",
                color = Color(0xFF00E676),
                highlighted = true
            )

            MetricCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Shield,
                value = "0",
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

        LastAlertCard()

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
    onStartTurn: () -> Unit
) {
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
                    text = "SISTEMA LISTO",
                    color = Color(0xFF00C8FF),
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
                        text = "INACTIVO",
                        color = Color(0xFF7F8AA8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

            Spacer(
                Modifier.height(18.dp)
            )

            Text(
                text = "Todos los sistemas operativos. Inicie el monitoreo para comenzar su turno.",
                color = Color(0xFFB6BDD2),
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

            Spacer(
                Modifier.height(20.dp)
            )

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00C8FF),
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
                    text = "Iniciar Turno",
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
fun LastAlertCard() {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFFFF4D5E).copy(alpha = 0.35f),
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
                color = Color(0xFFFF4D5E).copy(alpha = 0.15f),
                modifier = Modifier.size(48.dp)
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFFF4D5E)
                    )
                }
            }

            Spacer(
                Modifier.width(14.dp)
            )

            Column {

                Text(
                    text = "Sin alertas recientes",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Inicie un turno para comenzar el monitoreo",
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