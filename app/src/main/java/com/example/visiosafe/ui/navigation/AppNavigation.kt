package com.example.visiosafe.ui.navigation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.visiosafe.camera.CalibrationManager
import com.example.visiosafe.camera.UserSession
import com.example.visiosafe.data.preferences.AppPreferencesRepository
import com.example.visiosafe.data.preferences.AppStartupState
import com.example.visiosafe.ui.screens.calibration.CalibrationScreen
import com.example.visiosafe.ui.screens.main.MainScreen
import com.example.visiosafe.ui.screens.onboarding.OnboardingScreen
import com.example.visiosafe.ui.screens.permissions.PermissionsScreen
import com.example.visiosafe.ui.screens.privacy.PrivacyScreen
import kotlinx.coroutines.launch
import com.example.visiosafe.ui.screens.dashboard.HelpFaqScreen
import androidx.compose.foundation.Image
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.delay
import com.example.visiosafe.R
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private object AppRoute {
    const val BOOTSTRAP = "bootstrap"
    const val ONBOARDING = "onboarding"
    const val PERMISSIONS = "permissions"
    const val PRIVACY = "privacy"
    const val CALIBRATION = "calibration"
    const val MAIN = "main"
    const val RECALIBRATION = "recalibration"
    const val HELP_FAQ = "help_faq"
}

@Composable
fun AppNavigation() {
    val appContext = LocalContext.current.applicationContext

    val appPreferences = remember(appContext) {
        AppPreferencesRepository(appContext)
    }

    val startupState by appPreferences
        .startupState
        .collectAsState(initial = null)

    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = AppRoute.BOOTSTRAP
    ) {
        composable(AppRoute.BOOTSTRAP) {
            StartupGate(
                startupState = startupState,
                appContext = appContext,
                onDestinationResolved = { destination ->
                    navController.navigate(destination) {
                        popUpTo(AppRoute.BOOTSTRAP) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoute.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    scope.launch {
                        appPreferences.markOnboardingCompleted()

                        navController.navigate(AppRoute.PERMISSIONS) {
                            popUpTo(AppRoute.ONBOARDING) {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        composable(AppRoute.PERMISSIONS) {
            PermissionsScreen(
                onContinue = {
                    if (!hasCameraPermission(appContext)) {
                        return@PermissionsScreen
                    }

                    val state = startupState ?: return@PermissionsScreen

                    val destination = when {
                        !state.privacyAccepted ->
                            AppRoute.PRIVACY

                        !state.hasValidCalibration ->
                            AppRoute.CALIBRATION

                        else ->
                            AppRoute.MAIN
                    }

                    navController.navigate(destination) {
                        popUpTo(AppRoute.PERMISSIONS) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoute.PRIVACY) {
            PrivacyScreen(
                onContinue = {
                    scope.launch {
                        appPreferences.acceptPrivacy()

                        navController.navigate(AppRoute.CALIBRATION) {
                            popUpTo(AppRoute.PRIVACY) {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        composable(AppRoute.CALIBRATION) {
            CalibrationScreen(
                onCalibrationFinished = {
                    navController.navigate(AppRoute.MAIN) {
                        popUpTo(AppRoute.CALIBRATION) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(AppRoute.RECALIBRATION) {
            CalibrationScreen(
                onCalibrationFinished = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoute.MAIN) {
            MainScreen(
                onRecalibrate = {
                    navController.navigate(
                        AppRoute.RECALIBRATION
                    )
                },
                onOpenHelp = {
                    navController.navigate(
                        AppRoute.HELP_FAQ
                    )
                }
            )
        }

        composable(AppRoute.HELP_FAQ) {
            HelpFaqScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun StartupGate(
    startupState: AppStartupState?,
    appContext: Context,
    onDestinationResolved: (String) -> Unit
) {
    var minimumDisplayFinished by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        delay(700L)
        minimumDisplayFinished = true
    }

    LaunchedEffect(
        startupState,
        minimumDisplayFinished
    ) {
        val state = startupState ?: return@LaunchedEffect

        if (!minimumDisplayFinished) {
            return@LaunchedEffect
        }

        CalibrationManager.calibration = state.calibration
        UserSession.calibrationCompleted =
            state.hasValidCalibration

        onDestinationResolved(
            resolveStartDestination(
                context = appContext,
                state = state
            )
        )
    }

    VisioSafeLoadingScreen()
}

@Composable
private fun VisioSafeLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF020817),
                        Color(0xFF010B1F),
                        Color(0xFF00040C)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(
                    id = R.drawable.visiosafe_logo
                ),
                contentDescription = "VisioSafe",
                modifier = Modifier.size(172.dp)
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = Color.White
                        )
                    ) {
                        append("Visio")
                    }

                    withStyle(
                        SpanStyle(
                            color = Color(0xFF00C8FF)
                        )
                    ) {
                        append("Safe")
                    }
                },
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Protección inteligente para\nconductores peruanos",
                color = Color(0xFF8A9AB9),
                fontSize = 17.sp,
                lineHeight = 24.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun resolveStartDestination(
    context: Context,
    state: AppStartupState
): String {
    return when {
        !state.onboardingCompleted ->
            AppRoute.ONBOARDING

        !hasCameraPermission(context) ->
            AppRoute.PERMISSIONS

        !state.privacyAccepted ->
            AppRoute.PRIVACY

        !state.hasValidCalibration ->
            AppRoute.CALIBRATION

        else ->
            AppRoute.MAIN
    }
}

private fun hasCameraPermission(
    context: Context
): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}