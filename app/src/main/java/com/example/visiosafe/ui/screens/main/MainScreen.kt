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

@Composable
fun MainScreen() {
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

    fun startTurn() {
        isMonitoring = true
        turnStartedAtMillis = SystemClock.elapsedRealtime()
    }
    fun endTurn() {
        isMonitoring = false
        turnStartedAtMillis = null
        startVerificationRequested = false
    }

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
    ) { innerPadding ->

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
                        onStartMonitoring = {
                            startTurn()
                        },
                        onEndMonitoring = {
                            endTurn()
                        }
                    )
                    2 -> HistoryScreen()
                    3 -> SettingsScreen()
                }

            }
        }
    }
}