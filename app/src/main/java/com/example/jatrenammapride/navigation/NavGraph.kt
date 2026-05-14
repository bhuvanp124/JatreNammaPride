package com.example.jatrenammapride.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.jatrenammapride.ui.screens.AdminScreen
import com.example.jatrenammapride.ui.screens.HomeScreen
import com.example.jatrenammapride.ui.screens.JatreDetailScreen
import com.example.jatrenammapride.ui.screens.LoginScreen
import com.example.jatrenammapride.ui.screens.ProfileScreen
import com.example.jatrenammapride.viewmodel.AuthViewModel
import com.example.jatrenammapride.viewmodel.JatreViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val jatreViewModel: JatreViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onAdminLogin = {
                    navController.navigate(Screen.Admin.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = jatreViewModel,
                authViewModel = authViewModel,
                onJatreClick = { jatre ->
                    navController.navigate(
                        Screen.JatreDetail.createRoute(jatre.id)
                    )
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }
        composable(Screen.JatreDetail.route) {
            JatreDetailScreen(
                viewModel = jatreViewModel,
                authViewModel = authViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel,
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Admin.route) {
            AdminScreen(
                jatreViewModel = jatreViewModel,
                authViewModel = authViewModel,
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Admin.route) { inclusive = true }
                    }
                }
            )
        }
    }
}