package com.example.visiosafe.ui.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(

    val title:String,
    val icon:ImageVector

){

    object Home:BottomNavItem(
        "Inicio",
        Icons.Outlined.GridView
    )

    object Monitor:BottomNavItem(
        "Monitor",
        Icons.Outlined.Visibility
    )

    object History:BottomNavItem(
        "Historial",
        Icons.Outlined.History
    )

    object Settings:BottomNavItem(
        "Config",
        Icons.Outlined.Settings
    )

}