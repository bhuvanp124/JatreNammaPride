package com.example.jatrenammapride.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jatrenammapride.ui.theme.FestivalRed
import com.example.jatrenammapride.ui.theme.FestivalYellow
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {

    var startAnimation by remember { mutableStateOf(false) }

    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1500),
        label = "alpha"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(3000)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FestivalRed),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(alphaAnim.value)
        ) {
            // Festival emoji
            Text(
                text = "🎪",
                fontSize = 80.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // App name
            Text(
                text = "ಜಾತ್ರೆ",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = FestivalYellow
            )

            Text(
                text = "Namma Pride",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Digital Guide for Village Fair",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Decorative elements
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🪔", fontSize = 24.sp)
                Text(text = "🌸", fontSize = 24.sp)
                Text(text = "🪔", fontSize = 24.sp)
                Text(text = "🌸", fontSize = 24.sp)
                Text(text = "🪔", fontSize = 24.sp)
            }
        }
    }
}