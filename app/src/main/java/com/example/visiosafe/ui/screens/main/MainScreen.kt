package com.example.visiosafe.ui.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.visiosafe.ui.navigation.bottomItems
import com.example.visiosafe.ui.screens.dashboard.HomeScreen
import com.example.visiosafe.ui.screens.dashboard.MonitorScreen
import com.example.visiosafe.ui.screens.dashboard.HistoryScreen
import com.example.visiosafe.ui.screens.dashboard.SettingsScreen
import kotlinx.coroutines.launch
import android.os.SystemClock
import com.example.visiosafe.dms.DriverStatus
import com.example.visiosafe.dms.session.DrivingSession
import com.example.visiosafe.dms.session.SessionManager
import com.example.visiosafe.dms.session.SessionMetrics
import com.example.visiosafe.dms.session.SessionMetricsCalculator
import com.example.visiosafe.ui.screens.summary.TurnSummaryScreen
import androidx.compose.ui.platform.LocalContext
import com.example.visiosafe.data.local.VisioSafeDatabase
import com.example.visiosafe.data.repository.SessionRepository
import androidx.compose.runtime.collectAsState
import com.example.visiosafe.ui.screens.dashboard.HomeDashboardCalculator
import androidx.compose.runtime.getValue
import com.example.visiosafe.data.preferences.AppPreferencesRepository
import com.example.visiosafe.data.preferences.DriverMonitoringSettings
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.visiosafe.data.repository.AuthSessionRepository
import com.example.visiosafe.data.repository.SessionSyncRepository
import kotlinx.coroutines.delay

private const val HOME_PAGE = 0
private const val MONITOR_PAGE = 1
private const val HISTORY_PAGE = 2
private const val SETTINGS_PAGE = 3

@Composable
fun MainScreen(
    accountUserId: Int,
    accountEmail: String,
    onRecalibrate: () -> Unit = {},
    onOpenHelp: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val sessionManager = remember {
        SessionManager()
    }
    var currentSession by remember {
        mutableStateOf<DrivingSession?>(null)
    }
    var lastCompletedSession by remember {
        mutableStateOf<DrivingSession?>(null)
    }
    var lastSessionMetrics by remember {
        mutableStateOf<SessionMetrics?>(null)
    }
    var showTurnSummary by remember {
        mutableStateOf(false)
    }
    var isMonitoring by remember {
        mutableStateOf(false)
    }
    var isPaused by remember {
        mutableStateOf(false)
    }
    var effectiveDurationMs by remember {
        mutableLongStateOf(0L)
    }
    var startVerificationRequested by remember {
        mutableStateOf(false)
    }
    var turnStartedAtMillis by remember {
        mutableStateOf<Long?>(null)
    }
    val pagerState = rememberPagerState(
        pageCount = { bottomItems.size }
    )
    var showFinishTurnDialog by rememberSaveable {
        mutableStateOf(false)
    }
    BackHandler(
        enabled = isMonitoring &&
                !isPaused &&
                !showFinishTurnDialog
    ) {
        showFinishTurnDialog = true
    }

    LaunchedEffect(
        isMonitoring,
        isPaused,
        pagerState.currentPage
    ) {
        if (
            isMonitoring &&
            !isPaused &&
            pagerState.currentPage != MONITOR_PAGE
        ) {
            pagerState.scrollToPage(MONITOR_PAGE)
        }
    }
    val scope = rememberCoroutineScope()

    LaunchedEffect(
        isMonitoring,
        isPaused
    ) {
        if (!isMonitoring) {
            effectiveDurationMs = 0L
            return@LaunchedEffect
        }

        effectiveDurationMs =
            sessionManager.currentEffectiveDurationMs()

        while (!isPaused) {
            delay(1_000L)

            effectiveDurationMs =
                sessionManager.currentEffectiveDurationMs()
        }
    }

    val appContext = LocalContext.current.applicationContext

    val sessionRepository = remember(appContext) {
        SessionRepository(
            dao = VisioSafeDatabase
                .getInstance(appContext)
                .drivingSessionDao()
        )
    }
    val authSessionRepository = remember(appContext) {
        AuthSessionRepository(appContext)
    }

    val sessionSyncRepository = remember(
        sessionRepository,
        authSessionRepository
    ) {
        SessionSyncRepository(
            sessionRepository = sessionRepository,
            authSessionRepository = authSessionRepository
        )
    }
    val appPreferences = remember(appContext) {
        AppPreferencesRepository(appContext)
    }
    val monitoringSettings by appPreferences
        .monitoringSettings
        .collectAsState(
            initial = DriverMonitoringSettings()
        )

    val startupState by appPreferences
        .startupState
        .collectAsState(
            initial = null
        )
    LaunchedEffect(accountUserId) {
        sessionRepository.claimLegacySessionsForUser(
            ownerUserId = accountUserId
        )
    }

    val savedSessionsFlow = remember(
        sessionRepository,
        accountUserId
    ) {
        sessionRepository.observeSessionsWithEvents(
            ownerUserId = accountUserId
        )
    }

    val savedSessions by savedSessionsFlow.collectAsState(
        initial = emptyList()
    )

    LaunchedEffect(accountUserId) {
        sessionSyncRepository.syncPendingSessions(
            ownerUserId = accountUserId
        )
    }

    val homeDashboardData = remember(savedSessions) {
        HomeDashboardCalculator.calculate(
            sessions = savedSessions
        )
    }

    fun startTurn() {
        sessionManager.startSession()

        currentSession = sessionManager.snapshot()
        effectiveDurationMs =
            sessionManager.currentEffectiveDurationMs()

        isPaused = false
        isMonitoring = true

        turnStartedAtMillis =
            SystemClock.elapsedRealtime()
    }

    fun pauseTurn() {
        val paused = sessionManager.pauseSession()

        if (!paused) {
            return
        }

        currentSession = sessionManager.snapshot()

        effectiveDurationMs =
            sessionManager.currentEffectiveDurationMs()

        isPaused = true
    }

    fun resumeTurn() {
        val resumed = sessionManager.resumeSession()

        if (!resumed) {
            return
        }

        currentSession = sessionManager.snapshot()

        effectiveDurationMs =
            sessionManager.currentEffectiveDurationMs()

        isPaused = false
    }

    fun endTurn() {
        val completedSession = sessionManager.endSession()

        val completedMetrics =
            completedSession?.let { session ->
                SessionMetricsCalculator.calculate(session)
            }

        lastCompletedSession = completedSession
        lastSessionMetrics = completedMetrics

        if (
            completedSession != null &&
            completedMetrics != null
        ) {
            scope.launch {
                sessionRepository.saveCompletedSession(
                    ownerUserId = accountUserId,
                    session = completedSession,
                    metrics = completedMetrics
                )

                sessionSyncRepository.syncPendingSessions(
                    ownerUserId = accountUserId
                )
            }
        }

        currentSession = null
        isMonitoring = false
        isPaused = false

        effectiveDurationMs = 0L
        turnStartedAtMillis = null
        startVerificationRequested = false

        showTurnSummary = completedMetrics != null
    }
    if (showFinishTurnDialog) {
        AlertDialog(
            onDismissRequest = {
                showFinishTurnDialog = false
            },
            title = {
                Text("Monitoreo activo")
            },
            text = {
                Text(
                    "Finaliza el turno antes de salir. " +
                            "Así VisioSafe podrá seguir analizando " +
                            "el rostro y registrando alertas."
                )
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFinishTurnDialog = false
                    }
                ) {
                    Text("Continuar monitoreando")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFinishTurnDialog = false
                        endTurn()
                    }
                ) {
                    Text("Finalizar turno")
                }
            }
        )
    }

    if (showTurnSummary && lastSessionMetrics != null && lastCompletedSession != null) {
        TurnSummaryScreen(
            session = lastCompletedSession!!,
            metrics = lastSessionMetrics!!,
            onViewHistory = {
                showTurnSummary = false

                scope.launch {
                    pagerState.animateScrollToPage(2)
                }
            },
            onGoHome = {
                showTurnSummary = false

                scope.launch {
                    pagerState.animateScrollToPage(0)
                }
            }
        )
    } else {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF050B18)
                ) {
                    bottomItems.forEachIndexed { index, item ->
                        val itemLabel = when (index) {
                            HOME_PAGE -> "Inicio"
                            MONITOR_PAGE -> "Monitor"
                            HISTORY_PAGE -> "Historial"
                            SETTINGS_PAGE -> "Configuración"
                            else -> ""
                        }
                        val navigationEnabled =
                            !isMonitoring ||
                                    index == MONITOR_PAGE ||
                                    (
                                            isPaused &&
                                                    index != SETTINGS_PAGE
                                            )

                        NavigationBarItem(
                            selected = pagerState.currentPage == index,
                            enabled = navigationEnabled,
                            onClick = {
                                if (navigationEnabled) {
                                    scope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = itemLabel
                                )
                            },
                            label = {
                                Text(itemLabel)
                            }
                        )
                    }
                }
            }
        )
        { innerPadding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF010B1F),
                                Color.Black
                            )
                        )
                    )
                    .padding(innerPadding)
            ) {

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = !isMonitoring || isPaused
                ) { page ->

                    when (page) {
                        0 -> HomeScreen(
                            isMonitoring = isMonitoring,
                            isPaused = isPaused,
                            turnStartedAtMillis = turnStartedAtMillis,
                            dashboardData = homeDashboardData,
                            onStartTurn = {
                                if (!isMonitoring) {
                                    startVerificationRequested = true
                                }

                                scope.launch {
                                    pagerState.animateScrollToPage(1)
                                }
                            }
                        )
                        1 -> MonitorScreen(
                            isMonitoring = isMonitoring,
                            isPaused = isPaused,
                            effectiveDurationMs = effectiveDurationMs,
                            startVerificationRequest = startVerificationRequested,
                            onVerificationRequestHandled = {
                                startVerificationRequested = false
                            },
                            soundEnabled = monitoringSettings.soundEnabled,
                            vibrationEnabled = monitoringSettings.vibrationEnabled,
                            onDriverStatusChanged = { status ->
                                val sessionChanged =
                                    sessionManager.updateDriverStatus(status)

                                if (sessionChanged) {
                                    currentSession = sessionManager.snapshot()
                                }
                            },
                            onAlertAcknowledged = { status ->
                                val sessionChanged =
                                    sessionManager.acknowledgeActiveEvent(status)

                                if (sessionChanged) {
                                    currentSession = sessionManager.snapshot()
                                }
                            },
                            onStartMonitoring = {
                                startTurn()
                            },
                            onPauseMonitoring = {
                                pauseTurn()
                            },
                            onResumeMonitoring = {
                                resumeTurn()
                            },
                            onEndMonitoring = {
                                endTurn()
                            }
                        )
                        2 -> HistoryScreen(
                            sessions = savedSessions,
                            onDeleteSession = { sessionId ->
                                scope.launch {
                                    val markedForDeletion =
                                        sessionRepository.markSessionForDeletion(
                                            ownerUserId = accountUserId,
                                            sessionId = sessionId
                                        )

                                    if (markedForDeletion) {
                                        sessionSyncRepository.syncPendingSessions(
                                            ownerUserId = accountUserId
                                        )
                                    }
                                }
                            }
                        )
                        3 -> SettingsScreen(
                            accountEmail = accountEmail,
                            settings = monitoringSettings,
                            calibrationSavedAtEpochMs =
                                startupState?.calibrationSavedAtEpochMs,
                            isMonitoring = isMonitoring,
                            onSoundEnabledChanged = { enabled ->
                                scope.launch {
                                    appPreferences.setSoundEnabled(enabled)
                                }
                            },
                            onVibrationEnabledChanged = { enabled ->
                                scope.launch {
                                    appPreferences.setVibrationEnabled(enabled)
                                }
                            },
                            onRecalibrate = onRecalibrate,
                            onOpenHelp = onOpenHelp,
                            onLogout = onLogout
                        )
                    }

                }
            }
        }
    }
}