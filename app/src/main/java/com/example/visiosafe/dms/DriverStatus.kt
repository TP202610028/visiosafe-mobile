package com.example.visiosafe.dms

enum class DriverStatus {
    ATTENTIVE,
    YAWN,
    DISTRACTION,
    OUT_OF_FRAME,
    FACE_MISSING,
    FATIGUE,
    MICROSLEEP
}

enum class AlertSeverity(
    val priority: Int
) {
    INFO(0),
    WARNING(1),
    HIGH(2),
    CRITICAL(3)
}

fun DriverStatus.severity(): AlertSeverity {
    return when (this) {
        DriverStatus.ATTENTIVE -> AlertSeverity.INFO
        DriverStatus.YAWN -> AlertSeverity.WARNING
        DriverStatus.DISTRACTION -> AlertSeverity.WARNING
        DriverStatus.OUT_OF_FRAME -> AlertSeverity.WARNING
        DriverStatus.FACE_MISSING -> AlertSeverity.HIGH
        DriverStatus.FATIGUE -> AlertSeverity.HIGH
        DriverStatus.MICROSLEEP -> AlertSeverity.CRITICAL
    }
}

fun DriverStatus.isMoreSevereThan(
    other: DriverStatus
): Boolean {
    return severity().priority > other.severity().priority
}