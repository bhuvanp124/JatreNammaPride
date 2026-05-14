package com.example.jatrenammapride.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.jatrenammapride.model.FairLocation
import com.example.jatrenammapride.ui.theme.FestivalRed
import com.example.jatrenammapride.ui.theme.FestivalYellow
import com.example.jatrenammapride.viewmodel.JatreViewModel

@Composable
fun MapTab(
    viewModel: JatreViewModel,
    isAdmin: Boolean = false
) {
    val locations by viewModel.locations.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedLocation by remember { mutableStateOf<FairLocation?>(null) }
    var showDetailDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Fair Locations",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = FestivalRed
            )
            if (isAdmin) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FestivalRed
                    )
                ) {
                    Text("+ Add", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (locations.isEmpty()) {
            val defaultLocations = listOf(
                Triple("🛕", "Main Temple", "temple"),
                Triple("🅿️", "Parking Area", "parking"),
                Triple("🏥", "First Aid", "firstaid"),
                Triple("🍱", "Food Stalls", "food"),
                Triple("🚻", "Restrooms", "restroom")
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(defaultLocations) { (emoji, title, type) ->
                    DefaultLocationCard(
                        emoji = emoji,
                        title = title,
                        isAdmin = isAdmin,
                        onClick = {
                            if (isAdmin) {
                                selectedLocation = FairLocation(
                                    title = title,
                                    type = type
                                )
                                showAddDialog = true
                            }
                        }
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(locations) { location ->
                    SavedLocationCard(
                        location = location,
                        isAdmin = isAdmin,
                        onClick = {
                            selectedLocation = location
                            showDetailDialog = true
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddLocationDialog(
            existingLocation = selectedLocation,
            onDismiss = {
                showAddDialog = false
                selectedLocation = null
            },
            onSave = { location ->
                viewModel.saveLocation(location)
                showAddDialog = false
                selectedLocation = null
            }
        )
    }

    if (showDetailDialog && selectedLocation != null) {
        LocationDetailDialog(
            location = selectedLocation!!,
            isAdmin = isAdmin,
            onDismiss = {
                showDetailDialog = false
                selectedLocation = null
            },
            onEdit = {
                showDetailDialog = false
                showAddDialog = true
            }
        )
    }
}

@Composable
fun DefaultLocationCard(
    emoji: String,
    title: String,
    isAdmin: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1)
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = emoji, fontSize = 36.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                    Text(
                        text = if (isAdmin) "Tap to add details"
                        else "Details coming soon",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            if (isAdmin) {
                Text(text = "✏️", fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun SavedLocationCard(
    location: FairLocation,
    isAdmin: Boolean = false,
    onClick: () -> Unit
) {
    val emoji = when (location.type) {
        "temple" -> "🛕"
        "parking" -> "🅿️"
        "firstaid" -> "🏥"
        "food" -> "🍱"
        "restroom" -> "🚻"
        else -> "📍"
    }

    val cardColor = when (location.type) {
        "temple" -> Color(0xFFFFEBEE)
        "parking" -> Color(0xFFE3F2FD)
        "firstaid" -> Color(0xFFE8F5E9)
        "food" -> Color(0xFFFFF8E1)
        "restroom" -> Color(0xFFF3E5F5)
        else -> Color(0xFFF5F5F5)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = emoji, fontSize = 36.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = location.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                    if (location.description.isNotEmpty()) {
                        Text(
                            text = location.description,
                            fontSize = 13.sp,
                            color = Color.DarkGray,
                            maxLines = 1
                        )
                    }
                    if (location.latitude != 0.0 && location.longitude != 0.0) {
                        Text(
                            text = "📍 ${location.latitude}, ${location.longitude}",
                            fontSize = 11.sp,
                            color = FestivalRed
                        )
                    }
                }
            }
            Text(
                text = if (isAdmin) "✏️" else "👁️",
                fontSize = 20.sp
            )
        }
    }
}

@Composable
fun AddLocationDialog(
    existingLocation: FairLocation?,
    onDismiss: () -> Unit,
    onSave: (FairLocation) -> Unit
) {
    var title by remember {
        mutableStateOf(existingLocation?.title ?: "")
    }
    var description by remember {
        mutableStateOf(existingLocation?.description ?: "")
    }
    var latitude by remember {
        mutableStateOf(
            if (existingLocation?.latitude != 0.0)
                existingLocation?.latitude?.toString() ?: ""
            else ""
        )
    }
    var longitude by remember {
        mutableStateOf(
            if (existingLocation?.longitude != 0.0)
                existingLocation?.longitude?.toString() ?: ""
            else ""
        )
    }
    var selectedType by remember {
        mutableStateOf(existingLocation?.type ?: "other")
    }

    val locationTypes = listOf(
        "temple" to "🛕 Temple",
        "parking" to "🅿️ Parking",
        "firstaid" to "🏥 First Aid",
        "food" to "🍱 Food Stalls",
        "restroom" to "🚻 Restroom",
        "other" to "📍 Other"
    )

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
                        text = "📍 Add Location",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = FestivalRed
                    )
                }
                item {
                    Text(
                        text = "Location Type",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        locationTypes.chunked(3).forEach { chunk ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                chunk.forEach { (type, label) ->
                                    FilterChip(
                                        selected = selectedType == type,
                                        onClick = { selectedType = type },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = FestivalYellow,
                                            selectedLabelColor = Color.Black
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Location Name") },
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
                        placeholder = {
                            Text("e.g. Near 100ft road, beside temple")
                        },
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
                    Text(
                        text = "Google Coordinates (optional)",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = latitude,
                            onValueChange = { latitude = it },
                            label = { Text("Latitude") },
                            placeholder = { Text("15.3647") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FestivalRed,
                                focusedLabelColor = FestivalRed
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = longitude,
                            onValueChange = { longitude = it },
                            label = { Text("Longitude") },
                            placeholder = { Text("75.1240") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FestivalRed,
                                focusedLabelColor = FestivalRed
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF8E1)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "💡 To get coordinates: Open Google Maps → Long press location → Copy the numbers shown at top",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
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
                                    FairLocation(
                                        id = existingLocation?.id ?: "",
                                        title = title,
                                        description = description,
                                        latitude = latitude
                                            .toDoubleOrNull() ?: 0.0,
                                        longitude = longitude
                                            .toDoubleOrNull() ?: 0.0,
                                        type = selectedType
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

@Composable
fun LocationDetailDialog(
    location: FairLocation,
    isAdmin: Boolean = false,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    val emoji = when (location.type) {
        "temple" -> "🛕"
        "parking" -> "🅿️"
        "firstaid" -> "🏥"
        "food" -> "🍱"
        "restroom" -> "🚻"
        else -> "📍"
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = emoji, fontSize = 36.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = location.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = FestivalRed
                    )
                }

                if (location.description.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF5F5F5)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = location.description,
                            fontSize = 14.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (location.latitude != 0.0 && location.longitude != 0.0) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8F5E9)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "📍 Coordinates",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lat: ${location.latitude}",
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                            Text(
                                text = "Long: ${location.longitude}",
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Close", color = FestivalRed)
                    }
                    if (isAdmin) {
                        Button(
                            onClick = onEdit,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FestivalRed
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("✏️ Edit", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LocationCard(
    emoji: String,
    title: String,
    description: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 36.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}