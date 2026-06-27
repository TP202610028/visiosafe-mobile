package com.example.visiosafe.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.visiosafe.data.preferences.DriverMonitoringSettings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Logout

@Composable
fun SettingsScreen(
    accountEmail: String,
    settings: DriverMonitoringSettings,
    calibrationSavedAtEpochMs: Long?,
    isMonitoring: Boolean,
    onSoundEnabledChanged: (Boolean) -> Unit,
    onVibrationEnabledChanged: (Boolean) -> Unit,
    onRecalibrate: () -> Unit,
    onOpenHelp: () -> Unit,
    onClearHistory: () -> Unit,
    onLogout: () -> Unit
) {
    var showClearHistoryDialog by remember {
        mutableStateOf(false)
    }
    var showLogoutDialog by remember {
        mutableStateOf(false)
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
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 20.dp,
                vertical = 22.dp
            )
    ) {
        Text(
            text = "Configuración",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(26.dp))

        SettingsSectionTitle("CUENTA")

        Spacer(Modifier.height(12.dp))

        AccountCard(
            accountEmail = accountEmail,
            isMonitoring = isMonitoring,
            onLogout = {
                showLogoutDialog = true
            }
        )

        Spacer(Modifier.height(24.dp))

        SettingsSectionTitle("CALIBRACIÓN Y MONTAJE")

        Spacer(Modifier.height(12.dp))

        CalibrationCard(
            calibrationSavedAtEpochMs = calibrationSavedAtEpochMs,
            isMonitoring = isMonitoring,
            onRecalibrate = onRecalibrate
        )

        Spacer(Modifier.height(24.dp))

        SettingsSectionTitle("ALERTAS")

        Spacer(Modifier.height(12.dp))

        AlertSettingsCard(
            soundEnabled = settings.soundEnabled,
            vibrationEnabled = settings.vibrationEnabled,
            onSoundEnabledChanged = onSoundEnabledChanged,
            onVibrationEnabledChanged = onVibrationEnabledChanged
        )

        Spacer(Modifier.height(24.dp))

        SettingsSectionTitle("INFORMACIÓN")

        Spacer(Modifier.height(12.dp))

        InformationCard(
            onOpenHelp = onOpenHelp
        )

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                width = 1.dp,
                color = Color(0xFFFF4D5E).copy(alpha = 0.45f)
            ),
            onClick = {
                showClearHistoryDialog = true
            }
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = Color(0xFFFF4D5E)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = "Borrar todo el historial",
                color = Color(0xFFFF4D5E),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(28.dp))
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = {
                showClearHistoryDialog = false
            },
            containerColor = Color(0xFF11192B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFB6BDD2),
            title = {
                Text("¿Borrar historial?")
            },
            text = {
                Text(
                    "Se eliminarán todos los turnos y alertas guardados en este dispositivo. Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF4D5E),
                        contentColor = Color.Black
                    ),
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    }
                ) {
                    Text(
                        text = "Borrar",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showClearHistoryDialog = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            containerColor = Color(0xFF11192B),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFB6BDD2),
            title = {
                Text("¿Cerrar sesión?")
            },
            text = {
                Text(
                    "Se eliminará la sesión guardada en este dispositivo. " +
                            "Podrás volver a iniciar sesión cuando lo necesites."
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF4D5E),
                        contentColor = Color.Black
                    ),
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Cerrar sesión",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun AccountCard(
    accountEmail: String,
    isMonitoring: Boolean,
    onLogout: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsIcon(
                    icon = Icons.Outlined.AccountCircle,
                    color = Color(0xFF00C8FF)
                )

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Sesión activa",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = accountEmail.ifBlank {
                            "Cuenta de VisioSafe"
                        },
                        color = Color(0xFF7F8AA8),
                        fontSize = 14.sp
                    )
                }
            }

            if (isMonitoring) {
                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Finaliza el turno antes de cerrar sesión.",
                    color = Color(0xFFFFC107),
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isMonitoring,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = Color(0xFFFF4D5E).copy(alpha = 0.45f)
                ),
                onClick = onLogout
            ) {
                Icon(
                    imageVector = Icons.Outlined.Logout,
                    contentDescription = null,
                    tint = Color(0xFFFF4D5E)
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Cerrar sesión",
                    color = Color(0xFFFF4D5E),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CalibrationCard(
    calibrationSavedAtEpochMs: Long?,
    isMonitoring: Boolean,
    onRecalibrate: () -> Unit
) {
    val hasCalibration = calibrationSavedAtEpochMs != null

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFF00E676).copy(alpha = 0.20f),
                shape = RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = Color(0xFF00E676)
                )

                Spacer(Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (hasCalibration) {
                            "Calibración activa"
                        } else {
                            "Sin calibración guardada"
                        },
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = when {
                            isMonitoring ->
                                "Finalice el turno antes de recalibrar."

                            calibrationSavedAtEpochMs != null ->
                                "Última calibración: ${
                                    formatCalibrationDate(
                                        calibrationSavedAtEpochMs
                                    )
                                }"

                            else ->
                                "Configure la posición del dispositivo."
                        },
                        color = Color(0xFF7F8AA8),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isMonitoring,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00E676),
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF253557),
                    disabledContentColor = Color(0xFF7F8AA8)
                ),
                onClick = onRecalibrate
            ) {
                Text(
                    text = "Recalibrar posición del dispositivo",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AlertSettingsCard(
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    onSoundEnabledChanged: (Boolean) -> Unit,
    onVibrationEnabledChanged: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column {
            SettingsSwitchRow(
                icon = Icons.Outlined.VolumeUp,
                iconColor = Color(0xFFFFC107),
                title = "Sonido",
                description = "Alertas de audio al detectar riesgo",
                checked = soundEnabled,
                onCheckedChange = onSoundEnabledChanged
            )

            HorizontalDivider(
                color = Color(0xFF253557)
            )

            SettingsSwitchRow(
                icon = Icons.Outlined.Vibration,
                iconColor = Color(0xFF00E676),
                title = "Vibración",
                description = "Vibración háptica al alertar",
                checked = vibrationEnabled,
                onCheckedChange = onVibrationEnabledChanged
            )

            HorizontalDivider(
                color = Color(0xFF253557)
            )

            SettingsInfoRow(
                icon = Icons.Outlined.NotificationsNone,
                iconColor = Color(0xFF00C8FF),
                title = "Notificaciones",
                description = "Disponible en una próxima versión"
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(
            icon = icon,
            color = iconColor
        )

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                color = Color(0xFF7F8AA8),
                fontSize = 13.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF00E676),
                checkedTrackColor = Color(0xFF00C8FF).copy(alpha = 0.65f),
                uncheckedThumbColor = Color(0xFF7F8AA8),
                uncheckedTrackColor = Color(0xFF26344E)
            )
        )
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    description: String,
    onClick: (() -> Unit)? = null,
    showArrow: Boolean = false
) {
    val rowModifier =
        if (onClick != null) {
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
        } else {
            Modifier.fillMaxWidth()
        }

    Row(
        modifier = rowModifier.padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(
            icon = icon,
            color = iconColor
        )

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = Color(0xFFB6BDD2),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                color = Color(0xFF7F8AA8),
                fontSize = 13.sp
            )
        }

        if (showArrow) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF7F8AA8)
            )
        }
    }
}

@Composable
private fun InformationCard(
    onOpenHelp: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF11192B)
        )
    ) {
        Column {
            SettingsInfoRow(
                icon = Icons.Outlined.HelpOutline,
                iconColor = Color(0xFF00C8FF),
                title = "Ayuda y FAQ",
                description = "Preguntas frecuentes y uso de la app",
                onClick = onOpenHelp,
                showArrow = true
            )

            HorizontalDivider(
                color = Color(0xFF253557)
            )

            SettingsInfoRow(
                icon = Icons.Outlined.Info,
                iconColor = Color(0xFF7F8AA8),
                title = "Acerca de VisioSafe",
                description = "Versión 1.0"
            )
        }
    }
}

@Composable
private fun SettingsIcon(
    icon: ImageVector,
    color: Color
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(
                color = color.copy(alpha = 0.14f),
                shape = RoundedCornerShape(13.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color
        )
    }
}

@Composable
private fun SettingsSectionTitle(
    text: String
) {
    Text(
        text = text,
        color = Color(0xFF7F8AA8),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp
    )
}

private fun formatCalibrationDate(
    epochMs: Long
): String {
    return SimpleDateFormat(
        "dd MMM · HH:mm",
        Locale("es", "ES")
    ).format(Date(epochMs))
}