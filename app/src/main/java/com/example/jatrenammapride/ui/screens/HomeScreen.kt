package com.example.jatrenammapride.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.valentinilk.shimmer.shimmer
import com.example.jatrenammapride.model.Jatre
import com.example.jatrenammapride.ui.theme.*
import com.example.jatrenammapride.viewmodel.AuthViewModel
import com.example.jatrenammapride.viewmodel.JatreViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: JatreViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    onJatreClick: (Jatre) -> Unit,
    onProfileClick: () -> Unit
) {
    val jatres by viewModel.jatres.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FestivalWhite)
    ) {
        // Fancy Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(FestivalRedDark, FestivalRed)
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🎪 ಜಾತ್ರೆ",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = FestivalYellow
                        )
                        Text(
                            text = "Namma Pride",
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    // Profile button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(FestivalYellow)
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser?.name
                                ?.firstOrNull()?.uppercase() ?: "U",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FestivalRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Greeting
                Text(
                    text = "Welcome, ${currentUser?.name ?: "Guest"}! 🙏",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Decorative banner
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("🪔", "🌸", "🎊", "🌸", "🪔", "🌸", "🎊", "🌸", "🪔")
                        .forEach { emoji ->
                            Text(text = emoji, fontSize = 16.sp)
                        }
                }
            }
        }

        if (isLoading) {
            // Shimmer loading effect
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(3) {
                    ShimmerJatreCard()
                }
            }
        } else if (jatres.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🎪", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Jatres found",
                        fontSize = 18.sp,
                        color = FestivalRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Check back soon!",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Upcoming Jatres",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = FestivalRed
                        )
                        Text(
                            text = "${jatres.size} fairs",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
                items(
                    items = jatres,
                    key = { it.id }
                ) { jatre ->
                    AnimatedJatreCard(
                        jatre = jatre,
                        onClick = {
                            viewModel.selectJatre(jatre)
                            onJatreClick(jatre)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedJatreCard(jatre: Jatre, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    // Animate card entering
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            initialOffsetY = { it / 2 }
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .clickable {
                    isPressed = true
                    onClick()
                },
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 6.dp,
                pressedElevation = 2.dp
            ),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column {
                // Colored top banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    FestivalRed,
                                    FestivalRedDark
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Festival icon circle
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(FestivalYellow),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🎪", fontSize = 28.sp)
                        }
                        Column {
                            Text(
                                text = jatre.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = FestivalYellow
                            )
                            Text(
                                text = jatre.district,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Card body
                Column(modifier = Modifier.padding(16.dp)) {
                    // Info chips row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoChip(
                            emoji = "📍",
                            text = jatre.location
                        )
                        InfoChip(
                            emoji = "📅",
                            text = formatDate(jatre.startDate)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Description
                    Text(
                        text = jatre.description,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // View Details Button
                    Button(
                        onClick = onClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(10.dp),
                        elevation = ButtonDefaults.buttonElevation(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Explore Jatre",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "→", color = FestivalYellow, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoChip(emoji: String, text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFFFF3E0))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = emoji, fontSize = 12.sp)
            Text(
                text = text,
                fontSize = 12.sp,
                color = FestivalRed,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ShimmerJatreCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shimmer(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(Color(0xFFEEEEEE))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEEEEEE))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEEEEEE))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEEEEEE))
                )
            }
        }
    }
}

fun formatDate(timestamp: Long): String {
    if (timestamp == 0L) return "Coming Soon"
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}