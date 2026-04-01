package com.example.myapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapp.ui.views.AuthViewModel
import com.example.myapp.ui.views.UserPreferences
import kotlinx.coroutines.delay
import android.widget.Toast
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val context = LocalContext.current
    var registrationId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val loginState by viewModel.loginState.collectAsStateWithLifecycle()
    val userPreferences = UserPreferences(context)
    val userData by userPreferences.userData.collectAsStateWithLifecycle(
        initialValue = com.example.myapp.ui.views.UserData(
            isLoggedIn = false,
            name = "",
            email = "",
            gender = "",
            id = "",
            age = 0,
            TOKEN = ""
        ),
        lifecycle = lifecycleOwner.lifecycle
    )

    // Debug logging
    LaunchedEffect(Unit) {
        println("🔐 LoginScreen - Current loginState: $loginState")
        println("🔐 LoginScreen - User isLoggedIn: ${userData.isLoggedIn}")
    }

    // Navigate when login succeeds
    LaunchedEffect(loginState) {
        when (loginState) {
            is AuthViewModel.LoginState.Success -> {
                println("✅ Login Success detected in LoginScreen")
                Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()

                // Small delay to ensure state is updated
                delay(500)
                onLoginSuccess()
            }
            is AuthViewModel.LoginState.Error -> {
                val error = loginState as AuthViewModel.LoginState.Error
                println("❌ Login Error: ${error.message}")
                Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
            }
            else -> {}
        }
    }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SageGreenGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Surface(
                    modifier = Modifier.size(90.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = WhiteSoft,
                    shadowElevation = 12.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = "Logo",
                            tint = SageAccent,
                            modifier = Modifier.size(45.dp)
                        )
                    }
                }

                Spacer(Modifier.height(32.dp))

                Text(
                    "Welcome Back",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Charcoal,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    "Sign in to your account",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Charcoal.copy(alpha = 0.5f)
                )

                Spacer(Modifier.height(48.dp))

                PremiumInput(
                    value = registrationId,
                    onValueChange = { registrationId = it },
                    label = "Registration ID",
                    icon = Icons.Default.Badge
                )

                Spacer(Modifier.height(20.dp))

                PremiumInput(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    icon = Icons.Default.Lock,
                    isPasswordField = true,
                    passwordVisible = passwordVisible,
                    onPasswordToggle = { passwordVisible = !passwordVisible }
                )

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        println("🔑 Login button clicked - ID: $registrationId")
                        if (registrationId.isNotBlank() && password.isNotBlank()) {
                            viewModel.login(registrationId, password)
                        } else {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SageAccent)
                ) {
                    when (loginState) {
                        is AuthViewModel.LoginState.Loading -> {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        else -> {
                            Text(
                                "Sign In",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Error message display
                if (loginState is AuthViewModel.LoginState.Error) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = (loginState as AuthViewModel.LoginState.Error).message,
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.padding(16.dp),
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.height(30.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "New here?",
                        color = Charcoal.copy(alpha = 0.6f)
                    )
                    TextButton(onClick = onNavigateToRegister) {
                        Text(
                            "Create Account",
                            color = SageAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isPasswordField: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Charcoal.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = { Icon(icon, contentDescription = null, tint = SageAccent) },
            trailingIcon = {
                if (isPasswordField) {
                    IconButton(onClick = onPasswordToggle) {
                        val visibilityIcon = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        Icon(visibilityIcon, contentDescription = null, tint = Charcoal.copy(alpha = 0.4f))
                    }
                }
            },
            visualTransformation = if (isPasswordField && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SageAccent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = SageMedium.copy(alpha = 0.3f),
                cursorColor = SageAccent
            )
        )
    }
}