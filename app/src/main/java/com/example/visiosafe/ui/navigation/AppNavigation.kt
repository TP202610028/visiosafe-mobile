package com.example.visiosafe.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.visiosafe.ui.screens.onboarding.OnboardingScreen
import com.example.visiosafe.ui.screens.permissions.PermissionsScreen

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
            PermissionsScreen()
        }
    }
}