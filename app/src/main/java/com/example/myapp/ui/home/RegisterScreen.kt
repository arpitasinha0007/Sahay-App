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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapp.ui.views.AuthViewModel
import com.example.myapp.ui.views.RegisterState
import kotlinx.coroutines.launch
import android.widget.Toast
import com.example.myapp.ui.views.UserPreferences
import com.example.myapp.ui.views.generateAnonymousId
import com.example.myapp.ui.theme.*


/*
// --- Reusing the Palette ---
val SageLight = Color(0xFFF1F7F3)
val SageMedium = Color(0xFFD3E4D6)
val SageAccent = Color(0xFF6B9071)
val Charcoal = Color(0xFF3E4E42)
val WhiteSoft = Color(0xFFFAFAFA)

val SageGreenGradient = Brush.verticalGradient(
    colors = listOf(SageLight, SageMedium)
)

 */

@Composable
fun RegisterScreen(
    userPreferences: UserPreferences,
    onSuccess: () -> Unit,  // This will navigate back to previous screen (assessment)
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit // Optional: if you want to navigate to login instead
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var age by remember { mutableStateOf<Int?>(null) }
    var parentName by remember { mutableStateOf("") }
    var parentEmail by remember { mutableStateOf("") }
    var ageError by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }


    val genderOptions = listOf("Male", "Female", "Other")
    var isGenderError by remember { mutableStateOf(false) }
    var isPasswordError by remember { mutableStateOf(false) }
    var isNameError by remember { mutableStateOf(false) }
    var isEmailError by remember { mutableStateOf(false) }
    var isIdError by remember { mutableStateOf(false) }
    var isAdultConfirmed by remember { mutableStateOf(false) }
    var isConfirmPasswordError by remember { mutableStateOf(false) }


    // Collect registration state from ViewModel
    val registerState by viewModel.registerState.collectAsStateWithLifecycle()

    // Handle registration state changes
    LaunchedEffect(registerState) {
        when (registerState) {
            is RegisterState.Success -> {
                val success = registerState as RegisterState.Success
                Toast.makeText(context, success.message, Toast.LENGTH_SHORT).show()

                // Clear any pending state
                viewModel.clearRegisterState()

                // Navigate back to previous screen (assessment)
                onSuccess()
            }
            is RegisterState.Error -> {
                val error = registerState as RegisterState.Error
                Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                viewModel.clearRegisterState()
            }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SageGreenGradient)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Show loading overlay if registering
        if (registerState is RegisterState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            ) {
                CircularProgressIndicator(
                    color = SageAccent,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = WhiteSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                Icon(
                    imageVector = Icons.Default.Spa,
                    contentDescription = null,
                    tint = SageAccent,
                    modifier = Modifier.size(56.dp)
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Create Account",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Charcoal,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Enter your details to continue",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Charcoal.copy(alpha = 0.6f)
                )

                Spacer(Modifier.height(32.dp))

                // Inputs with Icons
                PeacefulInput(
                    value = name,
                    onValueChange = { name = it },
                    label = "Full Name",
                    icon = Icons.Default.Person,
                    isRequired = true,
                    enabled = registerState !is RegisterState.Loading
                )

                Spacer(Modifier.height(16.dp))

                PeacefulInput(
                    value = id,
                    onValueChange = { id = it },
                    label = "Registration Id",
                    icon = Icons.Default.Badge,
                    isRequired = true,
                    enabled = registerState !is RegisterState.Loading
                )

                Spacer(Modifier.height(16.dp))

                PeacefulIntInput(
                    value = age,

                    onValueChange = {
                        age = it
                        ageError = false
                    },

                    label = "Age",
                    icon = Icons.Default.Info,
                    isError = ageError,
                    errorMessage = "Enter valid age",
                    enabled = registerState !is RegisterState.Loading
                )
                // 👇 If age < 18
                if (age != null && age!! < 18) {

                    Text("Under 18 - Enter parent details", color = Color.Red)

                    PeacefulInput(
                        value = parentName,
                        onValueChange = { parentName = it },
                        label = "Parent Name",
                        icon = Icons.Default.Person
                    )

                    PeacefulInput(
                        value = parentEmail,
                        onValueChange = { parentEmail = it },
                        label = "Parent Email",
                        icon = Icons.Default.Email
                    )
                }

// 👇 If age ≥ 18
                if (age != null && age!! >= 18) {

                    Row(verticalAlignment = Alignment.CenterVertically) {

                        Checkbox(
                            checked = isAdultConfirmed,
                            onCheckedChange = { isAdultConfirmed = it }
                        )

                        Text("I am above 18")
                    }
                }


                Spacer(Modifier.height(16.dp))

                PeacefulInput(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email Address",
                    icon = Icons.Default.Email,
                    isRequired = true,
                    enabled = registerState !is RegisterState.Loading
                )

                Spacer(Modifier.height(16.dp))

                PeacefulInput(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    icon = Icons.Default.Lock,
                    isRequired = true,
                    isPassword = true,
                    enabled = registerState !is RegisterState.Loading
                )

                Spacer(Modifier.height(16.dp))

                PeacefulInput(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        isConfirmPasswordError = false
                    },
                    label = "Confirm Password",
                    icon = Icons.Default.Lock,
                    isRequired = true,
                    isPassword = true,
                    isError = isConfirmPasswordError || (confirmPassword.isNotEmpty() && password != confirmPassword),
                    errorMessage = if (password != confirmPassword) "Passwords don't match" else null,
                    enabled = registerState !is RegisterState.Loading
                )

                Spacer(Modifier.height(16.dp))

                PeacefulDropdown(
                    value = gender,
                    onValueChange = { gender = it },
                    label = "Gender",
                    icon = Icons.Default.Face,
                    options = genderOptions,
                    enabled = registerState !is RegisterState.Loading
                )

                Spacer(Modifier.height(40.dp))

                // Register Button
                Button(
                    onClick = {
                        // Validate all fields
                        val isNameValid = name.isNotBlank()
                        val isEmailValid = email.isNotBlank()
                        val isGenderValid = gender.isNotBlank()
                        val isIdValid = id.isNotBlank()
                        val isAgeValid = (age != null && age in 1..120)
                        val currentAge = age
                        val isPasswordValid = password.isNotBlank() && password.length >= 6
                        val doPasswordsMatch = password == confirmPassword

                        val roll_no = generateAnonymousId(name, id)

                        val isParentValid = if (age != null && age!! < 18) {
                            parentName.isNotBlank() && parentEmail.isNotBlank()
                        } else true

                        val isAdultValid = if (age != null && age!! >= 18) {
                            isAdultConfirmed
                        } else true

                        // Update error states
                        isNameError = !isNameValid
                        isEmailError = !isEmailValid
                        isGenderError = !isGenderValid
                        isIdError = !isIdValid
                        ageError = !isAgeValid
                        isPasswordError = !isPasswordValid
                        isConfirmPasswordError = !doPasswordsMatch

                        if (isNameValid && isEmailValid && isGenderValid && isIdValid && isAgeValid &&
                            isPasswordValid && doPasswordsMatch && isParentValid && isAdultValid){

                            // Call register API
                            viewModel.register(id, password, name, gender, email, currentAge!!, roll_no)

                        } else {
                            // Show error toast
                            val errorMsg = when {
                                !isParentValid -> "Fill parent details (age < 18)"
                                !isAdultValid -> "Please confirm you are above 18"
                                !isNameValid -> "Name is required"
                                !isIdValid -> "Registration ID is required"
                                !isAgeValid -> "Please enter a valid age"
                                !isEmailValid -> "Email is required"
                                !isPasswordValid -> "Password must be at least 6 characters"
                                !doPasswordsMatch -> "Passwords don't match"
                                !isGenderValid -> "Please select a gender"
                                else -> "Please fill all fields correctly"
                            }
                            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = registerState !is RegisterState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SageAccent,
                        contentColor = Color.White,
                        disabledContainerColor = SageAccent.copy(alpha = 0.5f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    if (registerState is RegisterState.Loading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "Create Account",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Option to go to login instead
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Already have an account? ",
                        color = Charcoal.copy(alpha = 0.6f)
                    )
                    TextButton(
                        onClick = onNavigateToLogin,
                        enabled = registerState !is RegisterState.Loading
                    ) {
                        Text(
                            "Sign In",
                            color = SageAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Update PeacefulInput to accept enabled, isPassword, and error parameters
@Composable
fun PeacefulInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    isRequired: Boolean = false,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val localIsError = if (isRequired && !isError) value.isBlank() else isError

    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, color = Charcoal.copy(alpha = 0.5f)) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SageAccent.copy(alpha = 0.8f)
                )
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Charcoal.copy(alpha = 0.4f)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible)
                androidx.compose.ui.text.input.PasswordVisualTransformation()
            else
                androidx.compose.ui.text.input.VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            isError = localIsError,
            enabled = enabled,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (localIsError) Color.Red else SageAccent,
                unfocusedBorderColor = if (localIsError) Color.Red.copy(alpha = 0.5f) else Color.Transparent,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = SageLight,
                cursorColor = SageAccent,
                focusedTextColor = Charcoal,
                unfocusedTextColor = Charcoal,
                disabledContainerColor = SageLight.copy(alpha = 0.5f),
                disabledTextColor = Charcoal.copy(alpha = 0.5f)
            ),
            singleLine = true
        )

        if (localIsError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        } else if (isRequired && value.isBlank() && !isError) {
            Text(
                text = "$label is required",
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

// Update PeacefulIntInput to accept enabled parameter
@Composable
fun PeacefulIntInput(
    value: Int?,
    onValueChange: (Int?) -> Unit,
    label: String,
    icon: ImageVector,
    isError: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    var text by remember(value) {
        mutableStateOf(value?.toString() ?: "")
    }

    Column {
        OutlinedTextField(
            value = text,
            onValueChange = { newText ->
                if (newText.all { it.isDigit() }) {
                    text = newText
                    onValueChange(newText.toIntOrNull())
                }
            },
            label = { Text(label) },
            leadingIcon = {
                Icon(icon, contentDescription = null)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = isError,
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else SageAccent,
                unfocusedBorderColor = if (isError) Color.Red.copy(alpha = 0.5f) else Color.Transparent,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = SageLight,
                cursorColor = SageAccent,
                disabledContainerColor = SageLight.copy(alpha = 0.5f)
            )
        )

        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// Update PeacefulDropdown to accept enabled parameter
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeacefulDropdown(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    options: List<String>,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = if (value.isEmpty()) "" else value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, color = Charcoal.copy(alpha = 0.5f)) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SageAccent.copy(alpha = 0.8f)
                )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = isError,
            enabled = enabled,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else SageAccent,
                unfocusedBorderColor = if (isError) Color.Red.copy(alpha = 0.5f) else Color.Transparent,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = SageLight,
                cursorColor = SageAccent,
                focusedTextColor = Charcoal,
                unfocusedTextColor = Charcoal,
                disabledContainerColor = SageLight.copy(alpha = 0.5f),
                disabledTextColor = Charcoal.copy(alpha = 0.5f)
            ),
            singleLine = true
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}