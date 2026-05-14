package com.example.jatrenammapride.ui.screens

import androidx.compose.foundation.background
import com.example.jatrenammapride.ui.screens.MapTab
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jatrenammapride.model.Event
import com.example.jatrenammapride.model.Jatre
import com.example.jatrenammapride.ui.theme.FestivalRed
import com.example.jatrenammapride.ui.theme.FestivalRedDark
import com.example.jatrenammapride.ui.theme.FestivalWhite
import com.example.jatrenammapride.ui.theme.FestivalYellow
import com.example.jatrenammapride.viewmodel.AuthViewModel
import com.example.jatrenammapride.viewmodel.JatreViewModel

@Composable
fun AdminScreen(
    jatreViewModel: JatreViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val jatres by jatreViewModel.jatres.collectAsState()
    val events by jatreViewModel.events.collectAsState()
    val selectedJatre by jatreViewModel.selectedJatre.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddJatreDialog by remember { mutableStateOf(false) }
    var showEditJatreDialog by remember { mutableStateOf(false) }
    var editingJatre by remember { mutableStateOf<Jatre?>(null) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deletingJatreId by remember { mutableStateOf("") }

    val tabs = listOf("🎪 Jatres", "🗓️ Events", "🗺️ Locations")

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "👑 Admin Panel",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FestivalYellow
                    )
                    Text(
                        text = "Manage Jatres and Events",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                TextButton(
                    onClick = {
                        authViewModel.signOut(context)
                        onSignOut()
                    }
                ) {
                    Text(
                        text = "Sign Out",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = FestivalRed,
            contentColor = Color.White
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index)
                                FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    selectedContentColor = FestivalYellow,
                    unselectedContentColor = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        when (selectedTab) {
            // Jatres Tab
            0 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Add button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "All Jatres (${jatres.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = FestivalRed
                        )
                        FloatingActionButton(
                            onClick = { showAddJatreDialog = true },
                            containerColor = FestivalRed,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add",
                                tint = Color.White
                            )
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(jatres) { jatre ->
                            AdminJatreCard(
                                jatre = jatre,
                                isSelected = selectedJatre?.id == jatre.id,
                                onEdit = {
                                    editingJatre = jatre
                                    showEditJatreDialog = true
                                },
                                onDelete = {
                                    deletingJatreId = jatre.id
                                    showDeleteConfirm = true
                                },
                                onSelect = {
                                    jatreViewModel.selectJatre(jatre)
                                    selectedTab = 1
                                }
                            )
                        }
                    }
                }
            }

            // Events Tab
            1 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (selectedJatre == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "👆", fontSize = 48.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Select a Jatre first",
                                    color = FestivalRed,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Go to Jatres tab and tap a Jatre",
                                    color = Color.Gray,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = selectedJatre!!.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = FestivalRed
                                )
                                Text(
                                    text = "${events.size} events",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            FloatingActionButton(
                                onClick = { showAddEventDialog = true },
                                containerColor = FestivalRed,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Add Event",
                                    tint = Color.White
                                )
                            }
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 16.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(events) { event ->
                                AdminEventCard(
                                    event = event,
                                    onDelete = {
                                        jatreViewModel.deleteEvent(event.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
            2 -> {
                if (selectedJatre == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "👆", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Select a Jatre first",
                                color = FestivalRed,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Go to Jatres tab and tap a Jatre",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = selectedJatre!!.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = FestivalRed
                                )
                                Text(
                                    text = "Manage Locations",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        MapTab(
                            viewModel = jatreViewModel,
                            isAdmin = true
                        )
                    }
                }
            }
        }
    }

    // Add Jatre Dialog
    if (showAddJatreDialog) {
        JatreFormDialog(
            title = "Add New Jatre",
            existingJatre = null,
            onDismiss = { showAddJatreDialog = false },
            onSave = { jatre ->
                jatreViewModel.addJatre(jatre)
                showAddJatreDialog = false
            }
        )
    }

    // Edit Jatre Dialog
    if (showEditJatreDialog && editingJatre != null) {
        JatreFormDialog(
            title = "Edit Jatre",
            existingJatre = editingJatre,
            onDismiss = {
                showEditJatreDialog = false
                editingJatre = null
            },
            onSave = { jatre ->
                jatreViewModel.updateJatre(jatre)
                showEditJatreDialog = false
                editingJatre = null
            }
        )
    }

    // Add Event Dialog
    if (showAddEventDialog) {
        EventFormDialog(
            onDismiss = { showAddEventDialog = false },
            onSave = { event ->
                jatreViewModel.addEvent(event)
                showAddEventDialog = false
            }
        )
    }

    // Delete Confirm Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    "Delete Jatre?",
                    color = FestivalRed,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("This will permanently delete this Jatre and all its data.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        jatreViewModel.deleteJatre(deletingJatreId)
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FestivalRed
                    )
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = FestivalRed)
                }
            }
        )
    }
}

@Composable
fun AdminJatreCard(
    jatre: Jatre,
    isSelected: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                Color(0xFFFFEBEE) else Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎪", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = jatre.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = FestivalRed
                        )
                        Text(
                            text = "📍 ${jatre.location}",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = FestivalRed
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) FestivalRed
                    else Color(0xFFEEEEEE)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isSelected) "✅ Selected — Manage Events"
                    else "Manage Events →",
                    color = if (isSelected) Color.White else FestivalRed,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun AdminEventCard(
    event: Event,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = "📍 ${event.location}",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                Text(
                    text = "⏰ ${formatTime(event.startTime)} - ${formatTime(event.endTime)}",
                    fontSize = 13.sp,
                    color = FestivalRed
                )
                if (event.category.isNotEmpty()) {
                    Text(
                        text = "🏷️ ${event.category}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red
                )
            }
        }
    }
}

@Composable
fun JatreFormDialog(
    title: String,
    existingJatre: Jatre?,
    onDismiss: () -> Unit,
    onSave: (Jatre) -> Unit
) {
    var name by remember { mutableStateOf(existingJatre?.name ?: "") }
    var description by remember { mutableStateOf(existingJatre?.description ?: "") }
    var location by remember { mutableStateOf(existingJatre?.location ?: "") }
    var district by remember { mutableStateOf(existingJatre?.district ?: "") }
    var howToReach by remember { mutableStateOf(existingJatre?.howToReach ?: "") }
    var importantNotice by remember { mutableStateOf(existingJatre?.importantNotice ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = FestivalRed
                    )
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Jatre Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("District") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = howToReach,
                        onValueChange = { howToReach = it },
                        label = { Text("How to Reach") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = importantNotice,
                        onValueChange = { importantNotice = it },
                        label = { Text("Important Notice (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cancel", color = FestivalRed)
                        }
                        Button(
                            onClick = {
                                onSave(
                                    Jatre(
                                        id = existingJatre?.id ?: "",
                                        name = name,
                                        description = description,
                                        location = location,
                                        district = district,
                                        howToReach = howToReach,
                                        importantNotice = importantNotice,
                                        startDate = existingJatre?.startDate ?: 0L,
                                        endDate = existingJatre?.endDate ?: 0L,
                                        imageUrl = ""
                                    )
                                )
                            },
                            enabled = name.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FestivalRed
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventFormDialog(
    onDismiss: () -> Unit,
    onSave: (Event) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "🗓️ Add Event",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = FestivalRed
                    )
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Event Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category (ceremony/performance/food)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF8E1)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "💡 For start/end time use Unix timestamp in milliseconds. Get it from: currentmillis.com",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time (milliseconds)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End Time (milliseconds)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cancel", color = FestivalRed)
                        }
                        Button(
                            onClick = {
                                onSave(
                                    Event(
                                        title = title,
                                        description = description,
                                        location = location,
                                        category = category,
                                        startTime = startTime.toLongOrNull() ?: 0L,
                                        endTime = endTime.toLongOrNull() ?: 0L
                                    )
                                )
                            },
                            enabled = title.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FestivalRed
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}