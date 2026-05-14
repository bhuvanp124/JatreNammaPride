package com.example.jatrenammapride

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.example.jatrenammapride.navigation.NavGraph
import com.example.jatrenammapride.ui.screens.SplashScreen
import com.example.jatrenammapride.ui.theme.JatreNammaPrideTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent {
            JatreNammaPrideTheme {
                AppEntry()
            }
        }
    }
}

@Composable
fun AppEntry() {
    var showSplash by remember { mutableStateOf(true) }
    val navController = rememberNavController()

    if (showSplash) {
        SplashScreen(
            onSplashFinished = { showSplash = false }
        )
    } else {
        NavGraph(navController = navController)
    }
}