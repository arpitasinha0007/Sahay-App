package com.example.myapp.ui.home


// Compose core
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material.icons.filled.Eco
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Layouts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
// Material 3
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem

// Icons (optional)
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapp.ui.views.UserData
import com.example.myapp.ui.views.UserPreferences

// Coroutines
import kotlinx.coroutines.launch



//val SageGreenGradient = Brush.verticalGradient(
//    colors = listOf(
//        Color(0xFFE6EFE9), // very light sage
//        Color(0xFFCFE3D8), // soft sage
//        Color(0xFFB7D3C6)  // muted sage
//    )

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import com.example.myapp.ui.theme.*
import com.example.myapp.ui.views.AuthViewModel
import com.example.myapp.ui.views.DeleteState
import kotlinx.coroutines.flow.Flow

// --- 1. The Peaceful Color Palette ---
// Soft, nature-inspired tones
val SageMedium = Color(0xFFD3E4D6)
val SageAccent = Color(0xFF6B9071)
val Charcoal = Color(0xFF3E4E42)
val WhiteSoft = Color(0xFFFAFAFA)


// The Requested Gradient
val SageGreenGradient = Brush.verticalGradient(
    colors = listOf(
        SageLight,      // Starts very light/airy at the top
        SageMedium      // Fades into a soothing sage at the bottom
    )
)

@Composable
fun ProfileScreen(
    userPreferences: UserPreferences,
    viewModel: AuthViewModel,           // ← NEW
    navController: NavController,       // ← NEW
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showConfirmDialog by remember { mutableStateOf(false) }

    // Collecting state (assuming userPreferences matches your logic)
    val userData by userPreferences.userData.collectAsState(
        initial = UserData(
            false, "", "", "", age = 0,
            id = "", TOKEN = ""
        )
    )
    // ── Observe delete-all outcome ────────────────────────────────────────────
    val deleteAllState by viewModel.deleteAllState.collectAsStateWithLifecycle()

    LaunchedEffect(deleteAllState) {
        when (deleteAllState) {
            is DeleteState.Success -> {
                viewModel.resetDeleteAllState()
                // Full wipe → go to login, clear entire back stack
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            }
            is DeleteState.Error -> {
                snackbarHostState.showSnackbar(
                    (deleteAllState as DeleteState.Error).message
                )
                viewModel.resetDeleteAllState()
            }
            else -> Unit
        }
    }


    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent // Important to let the box gradient show
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SageGreenGradient) // Applying the gradient
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp), // Generous padding for a minimal look
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.6f), CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Charcoal
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "Profile",
                        style = MaterialTheme.typography.titleMedium,
                        color = Charcoal.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    // Empty box for balance
                    Box(modifier = Modifier.size(40.dp))
                }

                Spacer(Modifier.height(40.dp))

                // Content
                if (!userData.isLoggedIn) {
                    LoginRequiredCard(onLoginClick,onRegisterClick)
                } else {
                    ProfileForm(
                        userData = userData,
                        onSave = { name, email, gender,id,age ,token->
                            scope.launch {
                                userPreferences.login(
                                    name, email, gender,
                                    id = id,age =age ,token)
                                snackbarHostState.showSnackbar("Profile saved successfully 🌿")
                            }
                        },
                        onLogout = {
                            scope.launch {
                                userPreferences.logout()
                                snackbarHostState.showSnackbar("Logged out")
                            }
                        }
                    )
                }
            }


            // ── Confirm delete dialog ─────────────────────────────────────────
            if (showConfirmDialog) {
                AlertDialog(
                    onDismissRequest = { showConfirmDialog = false },
                    title = { Text("⚠️ Delete All My Data") },
                    text = {
                        Text(
                            "This will permanently delete your account, all assessments, " +
                                    "videos and files.\n\nThis cannot be undone."
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showConfirmDialog = false
                            viewModel.deleteAllUserData()
                        }) {
                            Text("Delete Everything", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showConfirmDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // NEW: Circular Mobile Dial Menu
            // ── Circular dial menu ────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                var isMenuExpanded by remember { mutableStateOf(false) }
                val transition = updateTransition(targetState = isMenuExpanded, label = "MenuTransition")

                val radius by transition.animateDp(
                    transitionSpec = { spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow) },
                    label = "radius"
                ) { expanded -> if (expanded) 85.dp else 0.dp }

                val rotation by transition.animateFloat(
                    transitionSpec = { tween(durationMillis = 350, easing = FastOutSlowInEasing) },
                    label = "rotation"
                ) { expanded -> if (expanded) 180f else 0f }

                val alpha by transition.animateFloat(
                    transitionSpec = { tween(durationMillis = 250) },
                    label = "alpha"
                ) { expanded -> if (expanded) 1f else 0f }

                // ── Privacy / Assessment list button ──────────────────────────
                val infoAngle = Math.PI
                Box(
                    modifier = Modifier
                        .offset(
                            x = (radius.value * cos(infoAngle)).dp,
                            y = (radius.value * sin(infoAngle)).dp
                        )
                        .alpha(alpha)
                        .size(48.dp)
                        .shadow(if (isMenuExpanded) 4.dp else 0.dp, CircleShape)
                        .clip(CircleShape)
                        .background(SageGreenLight)
                        .border(1.dp, SageGreenMain, CircleShape)
                        .clickable {
                            isMenuExpanded = false
                            navController.navigate("assessment_list")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = "My Assessments",
                        tint = SageGreenDeep,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // ── Delete all data button ────────────────────────────────────
                val deleteAngle = 3 * Math.PI / 4
                Box(
                    modifier = Modifier
                        .offset(
                            x = (radius.value * cos(deleteAngle)).dp,
                            y = (radius.value * sin(deleteAngle)).dp
                        )
                        .alpha(alpha)
                        .size(48.dp)
                        .shadow(if (isMenuExpanded) 4.dp else 0.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, SoftDangerRed.copy(alpha = 0.5f), CircleShape)
                        .clickable {
                            isMenuExpanded = false
                            showConfirmDialog = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (deleteAllState is DeleteState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = SoftDangerRed
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete Personal Data",
                            tint = SoftDangerRed,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // ── Main settings FAB ─────────────────────────────────────────
                FloatingActionButton(
                    onClick = { isMenuExpanded = !isMenuExpanded },
                    modifier = Modifier.rotate(rotation),
                    containerColor = SageAccent,
                    contentColor = SageGreenLight,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 2.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings"
                    )
                }
            }
        }
    }
}
// --- 2. Minimal Components ---

@Composable
fun LoginRequiredCard(onLoginClick: () -> Unit,onRegisterClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Flat for minimal look
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = SageAccent,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Account Required",
                style = MaterialTheme.typography.headlineSmall,
                color = Charcoal,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Please log in to manage your preferences and view your profile data.",
                style = MaterialTheme.typography.bodyMedium,
                color = Charcoal.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            SageButton(text = "Log In", onClick = onLoginClick)

            Spacer(Modifier.height(24.dp))
            SageButton(text = "Register", onClick = onRegisterClick)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileForm(
    userData: UserData,
    onSave: (String, String, String, String, Int,String) -> Unit,
    onLogout: () -> Unit
) {
    var name by remember(userData) { mutableStateOf(userData.name) }
    var email by remember(userData) { mutableStateOf(userData.email) }
    var age by remember(userData) { mutableStateOf(userData.age) }
    // Actual Int value
    var ageText by remember(userData) {
        mutableStateOf(if (userData.age > 0) userData.age.toString() else "")
    }
    var gender by remember(userData) { mutableStateOf(userData.gender) }
    var id by remember(userData) { mutableStateOf(userData.id) }

    var password by remember { mutableStateOf("") }


    var isNameError by remember { mutableStateOf(false) }
    var isEmailError by remember { mutableStateOf(false) }
    var isIdError by remember { mutableStateOf(false) }
    var isAgeError by remember { mutableStateOf(false) }
    var isGenderError by remember { mutableStateOf(false) }

    var genderExpanded by remember { mutableStateOf(false) }
    val genderOptions = listOf("Male", "Female", "Other")
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Avatar
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(WhiteSoft, CircleShape)
                .border(2.dp, SageMedium, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = SageAccent,
                modifier = Modifier.size(50.dp)
            )
        }

        // Text Fields
        MinimalTextField(
            value = name,
            onValueChange = { name = it },
            label = "Display Name *",
            isError = name.isBlank()
        )

        MinimalTextField(
            value = id,
            onValueChange = { id = it },
            label = "Registration ID *",
            isError = id.isBlank()
        )

        MinimalTextField(
            value = ageText,
            onValueChange = { text ->
                // Allow only digits
                ageText = text.filter { it.isDigit() }
                // Update the Int value
                age = ageText.toIntOrNull() ?: 0
                isAgeError=age == 0
            },
            label = "Age *",
            isError = isAgeError
        )

        MinimalTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email Address *",
            isError = email.isBlank()
        )

        // --- Gender Dropdown ---
        ExposedDropdownMenuBox(
            expanded = genderExpanded,
            onExpandedChange = { genderExpanded = !genderExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = if (gender.isEmpty()) "" else gender,
                onValueChange = {},
                readOnly = true,
                label = { Text("Gender *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                modifier = Modifier.menuAnchor(),
                isError = gender.isBlank()
            )

            ExposedDropdownMenu(
                expanded = genderExpanded,
                onDismissRequest = { genderExpanded = false }
            ) {
                genderOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            gender = option
                            genderExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Buttons
        SageButton(text = "Save Changes") {
            // Reset errors
            isNameError = false
            isEmailError = false
            isIdError = false
            isGenderError = false
            isAgeError=false


            // Validate each field
            val nameValid = name.isNotBlank()
            val emailValid = email.isNotBlank()
            val idValid = id.isNotBlank()
            val genderValid = gender.isNotBlank()
            val ageValid = age > 0 && age < 120


            if(!ageValid) isAgeError=true

            // Show errors if invalid
            if (!nameValid) isNameError = true
            if (!emailValid) isEmailError = true
            if (!idValid) isIdError = true
            if (!genderValid) isGenderError = true

            // Only save if all valid
            if (nameValid && emailValid && idValid && genderValid) {
                onSave(name, email, gender, id,age,password)
            }
        }

        TextButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Log Out", color = Charcoal.copy(alpha = 0.6f))
        }

        Spacer(Modifier.height(32.dp)) // Extra space to ensure scrolling
    }
}
// --- 3. Custom UI Elements for "Minimal" Vibe ---




@Composable
fun SageButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SageAccent,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp,
            pressedElevation = 2.dp
        )
    ) {
        Icon(Icons.Default.Eco, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}





@Composable
fun GenderDropdown(
    selectedGender: String,
    onGenderSelected: (String) -> Unit
) {
    val options = listOf("Male", "Female", "Other")
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedTextField(
            value = selectedGender,
            onValueChange = {},
            readOnly = true,
            label = { Text("Gender") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach {
                DropdownMenuItem(
                    text = { Text(it) },
                    onClick = {
                        onGenderSelected(it)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {

    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete All Data") },
        text = {

            Column {

                Text("Type CONFIRM to permanently delete your data.")

                Spacer(modifier = Modifier.height(10.dp))

                TextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Type CONFIRM") }
                )
            }
        },

        confirmButton = {

            Button(
                enabled = text == "CONFIRM",
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                onClick = { onConfirm() }
            ) {
                Text("Delete")
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun MinimalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean = false,
    modifier: Modifier = Modifier  // ADD THIS PARAMETER
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                color = if (isError)
                    MaterialTheme.colorScheme.error
                else
                    Charcoal.copy(alpha = 0.5f)
            )
        },
        isError = isError,
        modifier = modifier,  // USE IT HERE (remove the Modifier.fillMaxWidth() from here)
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isError)
                MaterialTheme.colorScheme.error
            else
                SageAccent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = WhiteSoft,
            unfocusedContainerColor = WhiteSoft.copy(alpha = 0.5f),
            cursorColor = if (isError)
                MaterialTheme.colorScheme.error
            else
                SageAccent,
            focusedTextColor = Charcoal,
            unfocusedTextColor = Charcoal
        ),
        singleLine = true
    )
}