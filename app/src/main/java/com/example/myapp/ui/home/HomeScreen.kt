package com.example.myapp.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.myapp.R
import java.time.format.TextStyle.FULL
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale

// Logo-based Color Palette - Harmonized with Sage Green
val LogoOrange = Color(0xFFE8894A)
val LogoOrangeSoft = Color(0xFFF0A36B)   // Softer orange that complements sage
val LogoOrangeMuted = Color(0xFFD4945A)  // Muted orange for better harmony
val LogoDarkBrown = Color(0xFF3B2E2A)
val LogoSoftGreen = Color(0xFFE8F0E8)
val LogoAccentGreen = Color(0xFF7FAF7A)  // Keep this for leaves

// New Sage Green Gradient Colors
val SageLightest = Color(0xFFA9C8A7)    // Lightest sage
val SageLight = Color(0xFF8FB4A3)       // Light sage
val SagePrimary = Color(0xFF6F9E97)     // Primary sage (your #6F9E97)
val SageDark = Color(0xFF5F8E8D)        // Dark sage with blue undertone

val CardWhite = Color(0xFFFFFFFF)
val InactiveGrey = Color(0xFFB8B8B8)
val SoftGreyText = Color(0xFF6B6B6B)    // Softer grey for text

// Get the current day as an Int (1 = Monday, 7 = Sunday)
@RequiresApi(Build.VERSION_CODES.O)
val currentDayInt = LocalDate.now().dayOfWeek.value

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Assessment : Screen("assessment")
    object Results : Screen("results")
    object Relax : Screen("relax")
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    navController: NavHostController,
    onToQuestion:()->Unit,
    onStartCheckIn: () -> Unit,
    onNavigateToGround:()->Unit,
    onNavigateToRelax: () -> Unit,
    onNavigateToWater:()->Unit,
    onProfileClick:()->Unit,
    onNavigateToMenu:()->Unit
) {
    var showSheet by remember { mutableStateOf(false) }

    if (showSheet) {
        GroundingScreen(
            onBack = { showSheet = false }
        )
    }

    val current = LocalDateTime.now()
    val day = current.dayOfWeek.getDisplayName(FULL, Locale.ENGLISH)
    val month = current.month.getDisplayName(FULL, Locale.ENGLISH)
    val dayOfMonth = current.dayOfMonth

    Scaffold(
        bottomBar = {
            EnhancedBottomBar(
                navController,
                onNavigateToRelax,
                onProfileClick,
                onNavigateToMenu
            )
        },
        containerColor = LogoSoftGreen
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LogoSoftGreen)
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // 1️⃣ Header Section with Muted Orange Underline
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Image(
                    painter = painterResource(id = R.drawable.sahay_logo),
                    contentDescription = "Sahay Logo",
                    modifier = Modifier.size(60.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Sahay in Dark Brown
                Text(
                    text = "Sahay",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LogoDarkBrown,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                // Date in Soft Grey
                Text(
                    text = "$day, $month $dayOfMonth",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftGreyText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                // Muted Orange Underline - more subtle
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(3.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    LogoOrangeMuted,
                                    LogoOrangeSoft
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 3️⃣ Illustration with Soft Background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                // Soft circular gradient background using new sage colors
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    SageLightest.copy(alpha = 0.3f),
                                    LogoSoftGreen
                                )
                            )
                        )
                )

                // Illustration
                Image(
                    painter = painterResource(R.drawable.veena),
                    contentDescription = null,
                    modifier = Modifier
                        .size(300.dp)
                        .graphicsLayer {
                            translationY = -10f
                        },
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4️⃣ Welcome Section with Muted Orange
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "WELCOME BACK",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = LogoOrangeMuted  // Using muted orange instead of bright orange
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Ready for your daily check-in?",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    color = LogoDarkBrown,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 7️⃣ Daily Check-in Button - Balanced Sage Gradient
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(50.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    SageLightest,  // #A9C8A7 - Lightest (more presence)
                                    SageLight,     // #8FB4A3 - Light
                                    SageLight,     // Duplicate to emphasize the lighter greens
                                    SagePrimary,   // #6F9E97 - Primary (used sparingly)
                                    SageDark       // #5F8E8D - Dark (used sparingly)
                                )
                            )
                        )
                        .clickable { onStartCheckIn() }
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(30.dp),
                            spotColor = SagePrimary.copy(alpha = 0.3f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Start Check-in",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 5️⃣ Journey Card - Now clickable to navigate to Wealth screen
            Text(
                text = "Your Journey",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LogoDarkBrown
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Modern Card Design - Made clickable
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = CardWhite
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(20.dp),
                        spotColor = LogoDarkBrown.copy(alpha = 0.1f)
                    )
                    .clickable { onNavigateToMenu() }  // Navigate to Wealth screen when clicked
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // Leaf icons - KEEPING ORIGINAL COLORS (LogoAccentGreen)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(7) { index ->
                            val dayNumber = index + 1
                            val isActive = dayNumber <= currentDayInt

                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = if (isActive) LogoAccentGreen else InactiveGrey,  // Keeping original
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Personal Wellness",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = LogoDarkBrown
                            )

                            Text(
                                text = "Day ${currentDayInt} of 7",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftGreyText
                            )
                        }

                        // Arrow icon with SagePrimary
                        Icon(
                            imageVector = Icons.Outlined.ArrowCircleRight,
                            contentDescription = "Continue to Wealth",
                            tint = SagePrimary,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    // Subtle hint that it's clickable
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap to view your wealth journey",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGreyText.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6️⃣ Daily Tools Section
            Text(
                text = "Daily Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LogoDarkBrown
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Simple tool cards with improved colors
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Grounding Card - Blue tint
                SimpleToolCard(
                    label = "Grounding",
                    icon = Icons.Outlined.Air,
                    bgColor = Color(0xFFE3F2FD),  // Softer blue
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToGround
                )

                // Relax Card - Soft purple
                SimpleToolCard(
                    label = "Relax",
                    icon = Icons.Outlined.Spa,
                    bgColor = Color(0xFFF3E8FF),  // Softer purple
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRelax
                )

                // Questions Card - Soft peach
                SimpleToolCard(
                    label = "Questions",
                    icon = Icons.Outlined.AddReaction,
                    bgColor = Color(0xFFFFF1E0),  // Soft peach
                    modifier = Modifier.weight(1f),
                    onClick = onToQuestion
                )

                // Help Card - Soft pink
                SimpleToolCard(
                    label = "Help",
                    icon = Icons.Outlined.FavoriteBorder,
                    bgColor = Color(0xFFFEE4E4),  // Soft pink
                    modifier = Modifier.weight(1f),
                    onClick = { }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Simple tool card with improved styling
@Composable
fun SimpleToolCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(100.dp),
        onClick = onClick,
        shadowElevation = 2.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LogoDarkBrown.copy(alpha = 0.7f),  // Softer dark brown for icons
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = LogoDarkBrown
            )
        }
    }
}

// Bottom Navigation with LogoAccentGreen active state (keeping original)
@Composable
fun EnhancedBottomBar(
    navController: NavHostController,
    onNavigateToRelax: () -> Unit,
    onProfileClick:()->Unit,
    onNavigateToMenu:()->Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.shadow(
            elevation = 8.dp,
            spotColor = LogoDarkBrown.copy(alpha = 0.1f)
        )
    ) {
        // Home - Active with LogoAccentGreen (keeping original)
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Default.Home,
                    contentDescription = "Home",
                    tint = LogoAccentGreen  // Keeping original
                )
            },
            label = {
                Text(
                    "Home",
                    color = LogoAccentGreen  // Keeping original
                )
            },
            selected = true,
            onClick = { }
        )

        // Wealth - Inactive
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Outlined.AutoGraph,
                    contentDescription = "Wealth",
                    tint = InactiveGrey
                )
            },
            label = {
                Text(
                    "Wealth",
                    color = InactiveGrey
                )
            },
            selected = false,
            onClick = onNavigateToMenu
        )

        // Relax - Inactive
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Outlined.Spa,
                    contentDescription = "Relax",
                    tint = InactiveGrey
                )
            },
            label = {
                Text(
                    "Relax",
                    color = InactiveGrey
                )
            },
            selected = false,
            onClick = onNavigateToRelax
        )

        // Me - Inactive
        NavigationBarItem(
            icon = {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = "Profile",
                    tint = InactiveGrey
                )
            },
            label = {
                Text(
                    "Me",
                    color = InactiveGrey
                )
            },
            selected = false,
            onClick = onProfileClick
        )
    }
}