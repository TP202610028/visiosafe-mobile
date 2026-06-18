package com.example.visiosafe.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.visiosafe.ui.screens.onboarding.OnboardingScreen
import com.example.visiosafe.ui.screens.permissions.PermissionsScreen
import com.example.visiosafe.ui.screens.privacy.PrivacyScreen
import com.example.visiosafe.ui.screens.calibration.CalibrationScreen
import com.example.visiosafe.ui.screens.main.MainScreen

@Composable
fun AppNavigation(){
    val navController=
        rememberNavController()

    NavHost(
        navController=navController,
        startDestination="onboarding"
    ){
        composable("onboarding"){
            OnboardingScreen(
                onFinish={
                    navController.navigate(
                        "permissions"
                    ){
                        popUpTo("onboarding"){
                            inclusive=true
                        }
                    }

                }
            )

        }

        composable("permissions"){
            PermissionsScreen(
                onContinue = {
                    navController.navigate(
                        "privacy"
                    ) {
                        popUpTo("permissions") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable("privacy"){
            PrivacyScreen(
                onContinue={
                    navController.navigate(
                        "calibration"
                    ){
                        popUpTo("permissions"){
                            inclusive=true
                        }
                    }
                }
            )
        }

        composable("calibration"){
            CalibrationScreen(
                onCalibrationFinished = {
                    navController.navigate("main") {
                        popUpTo("calibration") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable("main") {
            MainScreen()
        }
    }
}