package com.example.jatrenammapride.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jatrenammapride.ui.theme.FestivalRed
import com.example.jatrenammapride.ui.theme.FestivalRedDark
import com.example.jatrenammapride.ui.theme.FestivalYellow
import com.example.jatrenammapride.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel = viewModel(),
    onLoginSuccess: () -> Unit,
    onAdminLogin: () -> Unit
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }

    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "alpha"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        authViewModel.loadUser(context)
    }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            if (currentUser!!.isAdmin) {
                onAdminLogin()
            } else {
                onLoginSuccess()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(FestivalRedDark, FestivalRed)
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .alpha(alphaAnim.value),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "🎪", fontSize = 80.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ಜಾತ್ರೆ",
                fontSize = 52.sp,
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
                text = "Digital Guide for Village Fairs",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "🪔", fontSize = 20.sp)
                Text(text = "🌸", fontSize = 20.sp)
                Text(text = "🪔", fontSize = 20.sp)
                Text(text = "🌸", fontSize = 20.sp)
                Text(text = "🪔", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.height(40.dp))

            // Login Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Welcome! 🙏",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = FestivalRed
                    )
                    Text(
                        text = "Please enter your details to continue",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = false
                        },
                        label = { Text("Your Name") },
                        leadingIcon = { Text("👤", fontSize = 18.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        isError = nameError,
                        supportingText = {
                            if (nameError) Text(
                                "Please enter your name",
                                color = FestivalRed
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            if (it.length <= 10) {
                                phone = it
                                phoneError = false
                            }
                        },
                        label = { Text("Phone Number") },
                        leadingIcon = { Text("📞", fontSize = 18.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        ),
                        isError = phoneError,
                        supportingText = {
                            if (phoneError) Text(
                                "Please enter valid 10 digit number",
                                color = FestivalRed
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FestivalRed,
                            focusedLabelColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Button(
                        onClick = {
                            nameError = name.isEmpty()
                            phoneError = phone.length != 10
                            if (!nameError && !phoneError) {
                                authViewModel.signIn(context, name, phone)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FestivalRed
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Continue →",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    // Admin login button
                    TextButton(
                        onClick = { showAdminDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🔐 Admin Login",
                            color = FestivalRed,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }

    // Admin password dialog
    if (showAdminDialog) {
        AdminLoginDialog(
            onDismiss = { showAdminDialog = false },
            onLogin = { password ->
                val success = authViewModel.signInAsAdmin(context, password)
                if (success) {
                    showAdminDialog = false
                }
                success
            }
        )
    }
}

@Composable
fun AdminLoginDialog(
    onDismiss: () -> Unit,
    onLogin: (String) -> Boolean
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🔐 Admin Login",
                fontWeight = FontWeight.Bold,
                color = FestivalRed
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter admin password to continue",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = false
                    },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    isError = error,
                    supportingText = {
                        if (error) Text(
                            "Wrong password!",
                            color = FestivalRed
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FestivalRed,
                        focusedLabelColor = FestivalRed
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val success = onLogin(password)
                    if (!success) error = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = FestivalRed
                )
            ) {
                Text("Login", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = FestivalRed)
            }
        }
    )
}