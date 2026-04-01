package com.example.myapp.ui.theme // Ensure this matches your package name

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.* // Using Material 3
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- 1. Color Palette ---
val SoftSageGreen = Color(0xFFB2CDB6)
val MutedBlue = Color(0xFF9FB6C3)
val WarmCream = Color(0xFFF7F2E8)

val TextPrimary = Color(0xFF4A4A4A)
val TextSecondary = Color(0xFF7A7A7A)
val ButtonColor = Color(0xFF89A691)

// --- 2. Typography (Material 3 Mapping) ---
val CalmTypography = androidx.compose.material3.Typography(
    headlineSmall = TextStyle( // Was h5
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle( // Was h6
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle( // Was body1
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle( // Was body2
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = TextSecondary
    ),
    labelLarge = TextStyle( // Was button
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = Color.White
    )
)

// --- 3. Theme ---
@Composable
fun CalmCheckTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = SoftSageGreen,
        onPrimary = Color.White,
        background = WarmCream,
        surface = Color.White,
        onBackground = TextPrimary,
        onSurface = TextPrimary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CalmTypography,
        content = content
    )
}

// --- 4. Main Home Screen ---
@Composable
fun HomeScreen() {
    CalmCheckTheme {
        Scaffold(
            bottomBar = { CalmCheckBottomNavigation() },
            containerColor = WarmCream // M3 uses containerColor
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                HeaderSection()
                Spacer(modifier = Modifier.height(24.dp))
                WelcomeCard()
                Spacer(modifier = Modifier.height(24.dp))
                JourneyCard()
                Spacer(modifier = Modifier.height(24.dp))
                SelfCareToolsCard()
            }
        }
    }
}

// --- 5. Component Sections ---

@Composable
fun HeaderSection() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "CalmCheck",
            style = MaterialTheme.typography.titleLarge,
            color = TextSecondary
        )
        Text(
            text = "Friday, January 30",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
    }
}

@Composable
fun WelcomeCard() {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SoftPeach.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Welcome back!", style = MaterialTheme.typography.headlineSmall)
                Text(text = "Ready for your daily check-in?", style = MaterialTheme.typography.bodyLarge)
            }
            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Spa, contentDescription = null, tint = SoftSageGreen, modifier = Modifier.size(48.dp))
            }
        }
    }
}

@Composable
fun JourneyCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(text = "Your Journey", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = 0.4f,
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = SoftSageGreen,
                trackColor = MutedBlue.copy(alpha = 0.2f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(containerColor = ButtonColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue your check-in")
            }
        }
    }
}

@Composable
fun SelfCareToolsCard() {
    Column {
        Text(text = "Self-Care Tools", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ToolItem(Icons.Outlined.SelfImprovement, "Grounding")
            ToolItem(Icons.Outlined.Spa, "Mindful")
            ToolItem(Icons.Outlined.ChatBubbleOutline, "Talk")
        }
    }
}

@Composable
fun ToolItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SoftSageGreen.copy(alpha = 0.2f),
            modifier = Modifier.size(60.dp)
        ) {
            Icon(icon, contentDescription = null, tint = SoftSageGreen, modifier = Modifier.padding(16.dp))
        }
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun CalmCheckBottomNavigation() {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, "Home") },
            label = { Text("Home") },
            selected = true,
            onClick = {}
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.BarChart, "Progress") },
            label = { Text("Progress") },
            selected = false,
            onClick = {}
        )
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Person, "Profile") },
            label = { Text("Profile") },
            selected = false,
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun Preview() {
    HomeScreen()
}