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

@Composable
fun MainScreen(
    onRecalibrate: () -> Unit = {},
    onOpenHelp: () -> Unit = {}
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
    var startVerificationRequested by remember {
        mutableStateOf(false)
    }
    var turnStartedAtMillis by remember {
        mutableStateOf<Long?>(null)
    }
    val pagerState = rememberPagerState(
        pageCount = { bottomItems.size }
    )
    val scope = rememberCoroutineScope()

    val appContext = LocalContext.current.applicationContext

    val sessionRepository = remember(appContext) {
        SessionRepository(
            dao = VisioSafeDatabase
                .getInstance(appContext)
                .drivingSessionDao()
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
    val savedSessions by sessionRepository
        .observeSessionsWithEvents()
        .collectAsState(
            initial = emptyList()
        )
    val homeDashboardData = remember(savedSessions) {
        HomeDashboardCalculator.calculate(
            sessions = savedSessions
        )
    }

    fun startTurn() {
        isMonitoring = true
        turnStartedAtMillis = SystemClock.elapsedRealtime()
        sessionManager.startSession()
        currentSession = sessionManager.snapshot()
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
                    session = completedSession,
                    metrics = completedMetrics
                )
            }
        }

        currentSession = null
        isMonitoring = false
        turnStartedAtMillis = null
        startVerificationRequested = false
        showTurnSummary = completedMetrics != null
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

                        val selected =
                            pagerState.currentPage == index

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            icon = {
                                Icon(
                                    item.icon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(item.title)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF00C8FF),
                                selectedTextColor = Color(0xFF00C8FF),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = Color.Transparent
                            )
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
                    modifier = Modifier.fillMaxSize()
                ) { page ->

                    when (page) {
                        0 -> HomeScreen(
                            isMonitoring = isMonitoring,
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
                            turnStartedAtMillis = turnStartedAtMillis,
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
                            onEndMonitoring = {
                                endTurn()
                            }
                        )
                        2 -> HistoryScreen(
                            sessions = savedSessions
                        )
                        3 -> SettingsScreen(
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
                            onClearHistory = {
                                scope.launch {
                                    sessionRepository.clearHistory()

                                    lastCompletedSession = null
                                    lastSessionMetrics = null
                                }
                            }
                        )
                    }

                }
            }
        }
    }
}