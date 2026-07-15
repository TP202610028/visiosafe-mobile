package com.example.visiosafe.ui.navigation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.visiosafe.R
import com.example.visiosafe.camera.CalibrationManager
import com.example.visiosafe.camera.UserSession
import com.example.visiosafe.data.auth.AuthSession
import com.example.visiosafe.data.preferences.AppPreferencesRepository
import com.example.visiosafe.data.preferences.AppStartupState
import com.example.visiosafe.data.repository.AuthResult
import com.example.visiosafe.data.repository.AuthSessionRepository
import com.example.visiosafe.ui.screens.auth.LoginScreen
import com.example.visiosafe.ui.screens.auth.RegisterScreen
import com.example.visiosafe.ui.screens.calibration.CalibrationScreen
import com.example.visiosafe.ui.screens.dashboard.HelpFaqScreen
import com.example.visiosafe.ui.screens.main.MainScreen
import com.example.visiosafe.ui.screens.onboarding.OnboardingScreen
import com.example.visiosafe.ui.screens.permissions.PermissionsScreen
import com.example.visiosafe.ui.screens.privacy.PrivacyScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.visiosafe.ui.screens.auth.ForgotPasswordScreen
import com.example.visiosafe.ui.screens.auth.ResetPasswordScreen
import com.example.visiosafe.ui.screens.auth.VerifyEmailScreen
import androidx.compose.runtime.saveable.rememberSaveable

private object AppRoute {
    const val BOOTSTRAP = "bootstrap"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val VERIFY_EMAIL = "verify_email"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_PASSWORD = "reset_password"

    const val EMAIL_ARGUMENT = "email"

    const val ONBOARDING = "onboarding"
    const val PERMISSIONS = "permissions"
    const val PRIVACY = "privacy"
    const val CALIBRATION = "calibration"
    const val MAIN = "main"
    const val RECALIBRATION = "recalibration"
    const val HELP_FAQ = "help_faq"

    fun verifyEmailRoute(
        email: String
    ): String {
        return "$VERIFY_EMAIL/${Uri.encode(email)}"
    }

    fun resetPasswordRoute(
        email: String
    ): String {
        return "$RESET_PASSWORD/${Uri.encode(email)}"
    }
}

private sealed interface AuthSessionLoadState {
    object Loading : AuthSessionLoadState

    data class Loaded(
        val session: AuthSession?
    ) : AuthSessionLoadState
}

private enum class AuthBootstrapDecision {
    CONTINUE,
    LOGIN_REQUIRED
}

@Composable
fun AppNavigation() {
    val appContext = LocalContext.current.applicationContext

    val appPreferences = remember(appContext) {
        AppPreferencesRepository(appContext)
    }

    val authSessionRepository = remember(appContext) {
        AuthSessionRepository(appContext)
    }

    val startupState by appPreferences
        .startupState
        .collectAsState(initial = null)

    val authSessionLoadFlow = remember(
        authSessionRepository
    ) {
        authSessionRepository
            .session
            .asLoadState()
    }

    val authSessionLoadState by authSessionLoadFlow
        .collectAsState(
            initial = AuthSessionLoadState.Loading
        )

    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    var forceInitialSetupAfterAuth by rememberSaveable {
        mutableStateOf(false)
    }

    fun navigateToBootstrapAfterAuth() {
        navController.navigate(AppRoute.BOOTSTRAP) {
            popUpTo(AppRoute.LOGIN) {
                inclusive = true
            }

            launchSingleTop = true
        }
    }

    fun navigateToInitialSetupAfterNewAccount() {
        forceInitialSetupAfterAuth = true

        navController.navigate(AppRoute.ONBOARDING) {
            popUpTo(AppRoute.LOGIN) {
                inclusive = true
            }

            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.BOOTSTRAP
    ) {
        composable(AppRoute.BOOTSTRAP) {
            StartupGate(
                startupState = startupState,
                authSessionLoadState = authSessionLoadState,
                authSessionRepository = authSessionRepository,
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

        composable(AppRoute.LOGIN) {
            LoginScreen(
                authSessionRepository = authSessionRepository,
                onAuthenticated = {
                    navigateToBootstrapAfterAuth()
                },
                onRegister = {
                    navController.navigate(
                        AppRoute.REGISTER
                    ) {
                        launchSingleTop = true
                    }
                },
                onForgotPassword = {
                    navController.navigate(
                        AppRoute.FORGOT_PASSWORD
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoute.REGISTER) {
            RegisterScreen(
                authSessionRepository = authSessionRepository,
                onVerificationRequired = { email ->
                    navController.navigate(
                        AppRoute.verifyEmailRoute(email)
                    ) {
                        launchSingleTop = true
                    }
                },
                onLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${AppRoute.VERIFY_EMAIL}/{${AppRoute.EMAIL_ARGUMENT}}",
            arguments = listOf(
                navArgument(AppRoute.EMAIL_ARGUMENT) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val email = Uri.decode(
                backStackEntry
                    .arguments
                    ?.getString(AppRoute.EMAIL_ARGUMENT)
                    .orEmpty()
            )

            VerifyEmailScreen(
                email = email,
                authSessionRepository = authSessionRepository,
                onAuthenticated = {
                    navigateToInitialSetupAfterNewAccount()
                },
                onUseAnotherEmail = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoute.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                authSessionRepository = authSessionRepository,
                onResetCodeRequested = { email ->
                    navController.navigate(
                        AppRoute.resetPasswordRoute(email)
                    ) {
                        launchSingleTop = true
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${AppRoute.RESET_PASSWORD}/{${AppRoute.EMAIL_ARGUMENT}}",
            arguments = listOf(
                navArgument(AppRoute.EMAIL_ARGUMENT) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val email = Uri.decode(
                backStackEntry
                    .arguments
                    ?.getString(AppRoute.EMAIL_ARGUMENT)
                    .orEmpty()
            )

            ResetPasswordScreen(
                email = email,
                authSessionRepository = authSessionRepository,
                onPasswordReset = {
                    navController.navigate(AppRoute.LOGIN) {
                        popUpTo(AppRoute.LOGIN) {
                            inclusive = false
                        }

                        launchSingleTop = true
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoute.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    scope.launch {
                        appPreferences.markOnboardingCompleted()

                        navController.navigate(
                            AppRoute.PERMISSIONS
                        ) {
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

                    val state = startupState
                        ?: return@PermissionsScreen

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

                        navController.navigate(
                            AppRoute.CALIBRATION
                        ) {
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
            val activeSession = (
                    authSessionLoadState
                            as? AuthSessionLoadState.Loaded
                    )?.session

            if (activeSession == null) {
                LaunchedEffect(Unit) {
                    navController.navigate(AppRoute.LOGIN) {
                        popUpTo(AppRoute.MAIN) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            } else {
                MainScreen(
                    accountUserId = activeSession.userId,
                    accountEmail = activeSession.email,
                    onRecalibrate = {
                        navController.navigate(
                            AppRoute.RECALIBRATION
                        )
                    },
                    onOpenHelp = {
                        navController.navigate(
                            AppRoute.HELP_FAQ
                        )
                    },
                    onLogout = {
                        scope.launch {
                            authSessionRepository.logout()
                        }

                        navController.navigate(AppRoute.LOGIN) {
                            popUpTo(AppRoute.MAIN) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }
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
    authSessionLoadState: AuthSessionLoadState,
    authSessionRepository: AuthSessionRepository,
    appContext: Context,
    onDestinationResolved: (String) -> Unit
) {
    var minimumDisplayFinished by remember {
        mutableStateOf(false)
    }

    var authDecision by remember {
        mutableStateOf<AuthBootstrapDecision?>(null)
    }

    LaunchedEffect(Unit) {
        delay(700L)
        minimumDisplayFinished = true
    }

    LaunchedEffect(authSessionLoadState) {
        val loadedState = authSessionLoadState
                as? AuthSessionLoadState.Loaded
            ?: return@LaunchedEffect

        authDecision = null

        val session = loadedState.session

        authDecision = when {
            session == null -> {
                AuthBootstrapDecision.LOGIN_REQUIRED
            }

            session.hasUsableAccessToken() -> {
                AuthBootstrapDecision.CONTINUE
            }

            session.hasUsableRefreshToken() -> {
                when (
                    val refreshResult =
                        authSessionRepository
                            .refreshCurrentSession()
                ) {
                    is AuthResult.Success -> {
                        AuthBootstrapDecision.CONTINUE
                    }

                    is AuthResult.Failure -> {
                        if (refreshResult.statusCode == 401) {
                            authSessionRepository
                                .clearLocalSession()

                            AuthBootstrapDecision.LOGIN_REQUIRED
                        } else {
                            /*
                             * El backend puede estar dormido o no
                             * haber internet. Se permite seguir usando
                             * el monitoreo local y sincronizar después.
                             */
                            AuthBootstrapDecision.CONTINUE
                        }
                    }
                }
            }

            else -> {
                authSessionRepository.clearLocalSession()

                AuthBootstrapDecision.LOGIN_REQUIRED
            }
        }
    }

    LaunchedEffect(
        startupState,
        authDecision,
        minimumDisplayFinished
    ) {
        val state = startupState
            ?: return@LaunchedEffect

        val decision = authDecision
            ?: return@LaunchedEffect

        if (!minimumDisplayFinished) {
            return@LaunchedEffect
        }

        if (decision == AuthBootstrapDecision.LOGIN_REQUIRED) {
            onDestinationResolved(AppRoute.LOGIN)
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

private fun Flow<AuthSession?>.asLoadState(): Flow<AuthSessionLoadState> {
    return map { session ->
        AuthSessionLoadState.Loaded(session)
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