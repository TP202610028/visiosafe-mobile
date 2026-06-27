package com.example.visiosafe.data.remote.sync

import com.google.gson.annotations.SerializedName

data class SyncDriverEventRequestDto(
    @SerializedName("client_event_id")
    val clientEventId: String,

    val status: String,
    val severity: String,

    @SerializedName("started_at_epoch_ms")
    val startedAtEpochMs: Long,

    @SerializedName("ended_at_epoch_ms")
    val endedAtEpochMs: Long?,

    @SerializedName("duration_ms")
    val durationMs: Long?,

    @SerializedName("acknowledged_at_epoch_ms")
    val acknowledgedAtEpochMs: Long?
)

data class SyncDrivingSessionRequestDto(
    @SerializedName("client_session_id")
    val clientSessionId: String,

    @SerializedName("started_at_epoch_ms")
    val startedAtEpochMs: Long,

    @SerializedName("ended_at_epoch_ms")
    val endedAtEpochMs: Long,

    @SerializedName("total_duration_ms")
    val totalDurationMs: Long,

    @SerializedName("total_events")
    val totalEvents: Int,

    @SerializedName("total_risk_duration_ms")
    val totalRiskDurationMs: Long,

    @SerializedName("safety_score")
    val safetyScore: Int,

    @SerializedName("safety_level")
    val safetyLevel: String,

    @SerializedName("dominant_event_status")
    val dominantEventStatus: String?,

    val events: List<SyncDriverEventRequestDto>
)

data class SyncSessionsRequestDto(
    val sessions: List<SyncDrivingSessionRequestDto>
)

data class SyncSessionsResponseDto(
    @SerializedName("created_session_ids")
    val createdSessionIds: List<String>,

    @SerializedName("already_synced_session_ids")
    val alreadySyncedSessionIds: List<String>
)