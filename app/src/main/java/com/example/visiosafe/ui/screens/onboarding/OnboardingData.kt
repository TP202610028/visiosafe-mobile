package com.example.visiosafe.ui.screens.onboarding

import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.ui.graphics.vector.ImageVector

data class OnboardingData(
    val titleSmall:String,
    val title:String,
    val description:String,
    val badge:String,
    val color:Color,
    val icon:ImageVector
)

val slides = listOf(

    OnboardingData(
        titleSmall="¿QUÉ ES VISIOSAFE?",
        title="Tu copiloto de seguridad",
        description="VisioSafe monitorea tu estado mientras conduces usando la cámara frontal de tu teléfono, sin almacenar ningún dato personal.",
        badge="Todo el procesamiento ocurre en tu dispositivo",
        color=Color(0xFF00C8FF),
        icon=Icons.Default.Security
    ),

    OnboardingData(
        titleSmall="¿CÓMO FUNCIONA?",
        title="Detección en tiempo real",
        description="Analiza el movimiento de tus ojos y la posición de tu cabeza para identificar signos de fatiga o distracción al volante.",
        badge="Precisión ≥90% con latencia <150 ms",
        color=Color(0xFF00E676),
        icon=Icons.Default.RemoveRedEye
    ),

    OnboardingData(
        titleSmall="ALERTAS INMEDIATAS",
        title="Listo para protegerte",
        description="Cuando detecta riesgo, emite alertas sonoras y visuales de inmediato.",
        badge="Funciona 100% offline",
        color=Color(0xFFFFD54F),
        icon=Icons.Default.Notifications
    )
)