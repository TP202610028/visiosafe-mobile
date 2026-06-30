package com.example.visiosafe.dms.session

import java.util.UUID

data class DrivingSession(
    val id: String = UUID.randomUUID().toString(),
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long? = null,

    /*
     * Tiempo efectivo en el que el monitoreo estuvo activo.
     * Es null solo para mantener compatibilidad con sesiones
     * creadas antes de implementar pausas.
     */
    val effectiveDurationMs: Long? = null,

    val events: List<DriverEvent> = emptyList(),
    val activeEvent: DriverEvent? = null
)