package com.example.jatrenammapride.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object Admin : Screen("admin")
    object JatreDetail : Screen("jatre_detail/{jatreId}") {
        fun createRoute(jatreId: String) = "jatre_detail/$jatreId"
    }
}