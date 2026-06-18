package com.example.visiosafe.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val title: String,
    val icon: ImageVector
)

val bottomItems = listOf(
    BottomNavItem("Inicio", Icons.Outlined.GridView),
    BottomNavItem("Monitor", Icons.Outlined.Visibility),
    BottomNavItem("Historial", Icons.Outlined.History),
    BottomNavItem("Config", Icons.Outlined.Settings)
)