package com.example.jatrenammapride.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jatrenammapride.model.Event
import com.example.jatrenammapride.model.Jatre
import com.example.jatrenammapride.model.LostItem
import com.example.jatrenammapride.ui.theme.FestivalRed
import com.example.jatrenammapride.ui.theme.FestivalRedDark
import com.example.jatrenammapride.ui.theme.FestivalYellow
import com.example.jatrenammapride.ui.theme.FestivalWhite
import com.example.jatrenammapride.viewmodel.AuthViewModel
import com.example.jatrenammapride.viewmodel.JatreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JatreDetailScreen(
    viewModel: JatreViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val jatre by viewModel.selectedJatre.collectAsState()
    val events by viewModel.events.collectAsState()
    val lostItems by viewModel.lostItems.collectAsState()
    val isUploading by viewModel.isUploading.collectAsState()
    val isAdmin by authViewModel.isAdmin.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf("ℹ️ Info", "🗓️ Schedule", "🔍 Lost & Found", "🗺️ Map")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FestivalWhite)
    ) {
        // Header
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = jatre?.name ?: "",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FestivalYellow
                    )
                    Text(
                        text = "📍 ${jatre?.location ?: ""}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = FestivalRed,
            contentColor = Color.White,
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = if (selectedTab == index)
                                FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    selectedContentColor = FestivalYellow,
                    unselectedContentColor = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> InfoTab(jatre = jatre)
            1 -> ScheduleTab(events = events, viewModel = viewModel)
            2 -> LostFoundTab(
                lostItems = lostItems,
                isUploading = isUploading,
                onSubmit = { title, desc, contact ->
                    viewModel.uploadLostItem(title, desc, contact)
                },
                onResolve = { itemId ->
                    viewModel.markAsResolved(itemId)
                }
            )
            3 -> MapTab(
                viewModel = viewModel,
                isAdmin = isAdmin
            )
        }
    }
}

@Composable
fun InfoTab(jatre: Jatre?) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            InfoCard(
                emoji = "📖",
                title = "About",
                content = jatre?.description ?: ""
            )
        }
        item {
            InfoCard(
                emoji = "📅",
                title = "Dates",
                content = "${formatDate(jatre?.startDate ?: 0L)} - ${
                    formatDate(jatre?.endDate ?: 0L)
                }"
            )
        }
        item {
            InfoCard(
                emoji = "📍",
                title = "Location",
                content = "${jatre?.location ?: ""}, ${jatre?.district ?: ""}"
            )
        }
        item {
            InfoCard(
                emoji = "🚗",
                title = "How to Reach",
                content = jatre?.howToReach ?: ""
            )
        }
        if (jatre?.importantNotice?.isNotEmpty() == true) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "⚠️", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Important Notice",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFFE65100)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = jatre.importantNotice,
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(emoji: String, title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = FestivalRed
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = content,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}

@Composable
fun ScheduleTab(
    events: List<Event>,
    viewModel: JatreViewModel
) {
    if (events.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🗓️", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No events scheduled yet",
                    color = FestivalRed,
                    fontSize = 16.sp
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(events) { event ->
                EventCard(
                    event = event,
                    isOngoing = viewModel.isEventOngoing(event)
                )
            }
        }
    }
}

@Composable
fun LostFoundTab(
    lostItems: List<LostItem>,
    isUploading: Boolean,
    onSubmit: (String, String, String) -> Unit,
    onResolve: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lost Items (${lostItems.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = FestivalRed
            )
            Button(
                onClick = { showDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = FestivalRed
                )
            ) {
                Text("+ Report", color = Color.White)
            }
        }

        if (lostItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🔍", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No lost items reported",
                        color = FestivalRed,
                        fontSize = 16.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lostItems) { item ->
                    LostItemCard(
                        item = item,
                        onResolve = { onResolve(item.id) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        ReportLostItemDialog(
            isUploading = isUploading,
            onDismiss = { showDialog = false },
            onSubmit = { title, desc, contact ->
                onSubmit(title, desc, contact)
                showDialog = false
            }
        )
    }
}