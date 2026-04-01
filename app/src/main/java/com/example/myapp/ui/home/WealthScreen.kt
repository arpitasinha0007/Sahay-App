package com.example.myapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.shadow
import com.example.myapp.ui.theme.*

data class WealthCategory(
    val title: String,
    val icon: ImageVector,
    val accentColor: Color,
    val darkAccentColor: Color,
    val lightColor: Color,
    val items: List<WealthMenuItem>
)

data class WealthMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val lightColor: Color,
    val route: String
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WealthMenuScreen(
    onClose: () -> Unit,
    onNavigateToWater: () -> Unit,
    onNavigateToSleep: () -> Unit,
    onNavigateToMood: () -> Unit,
    onNavigateToAssessment: () -> Unit,
    onNavigateToBreathing: () -> Unit,
    onNavigateToSounds: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToGrounding: () -> Unit
) {
    // Organize wellness tools by category with softer colors
    val categories = listOf(
        // MINDFULNESS CATEGORY - Soft Pink theme
        WealthCategory(
            title = "Mindfulness",
            icon = Icons.Outlined.SelfImprovement,
            accentColor = SoftPink,
            darkAccentColor = SoftPinkDark,
            lightColor = PinkLight,
            items = listOf(
                WealthMenuItem(
                    id = "breathing",
                    title = "4-7-8 Breathing",
                    subtitle = "Calming technique",
                    icon = Icons.Outlined.SelfImprovement,
                    accentColor = SoftPinkDark,
                    lightColor = PinkLight,
                    route = "breathing"
                ),
                WealthMenuItem(
                    id = "sounds",
                    title = "Calming Sounds",
                    subtitle = "Nature & ambient",
                    icon = Icons.Outlined.MusicNote,
                    accentColor = SoftPinkDark,
                    lightColor = PinkLight,
                    route = "sounds"
                ),
                WealthMenuItem(
                    id = "grounding",
                    title = "Grounding",
                    subtitle = "5-4-3-2-1 technique",
                    icon = Icons.Outlined.Spa,
                    accentColor = SoftPinkDark,
                    lightColor = PinkLight,
                    route = "grounding"
                )
            )
        ),

        // TRACKING CATEGORY - Soft Sky Blue theme
        WealthCategory(
            title = "Tracking",
            icon = Icons.Outlined.Timeline,
            accentColor = SkyBlue,
            darkAccentColor = SkyBlueDark,
            lightColor = BlueLight,
            items = listOf(
                WealthMenuItem(
                    id = "mood",
                    title = "Mood Tracker",
                    subtitle = "Daily check-in",
                    icon = Icons.Outlined.SentimentSatisfiedAlt,
                    accentColor = SkyBlueDark,
                    lightColor = BlueLight,
                    route = "mood_flow"
                ),
                WealthMenuItem(
                    id = "journal",
                    title = "Journal",
                    subtitle = "Write thoughts",
                    icon = Icons.Outlined.Book,
                    accentColor = SkyBlueDark,
                    lightColor = BlueLight,
                    route = "journal"
                ),
                WealthMenuItem(
                    id = "assessment",
                    title = "Assessment",
                    subtitle = "Wellness check",
                    icon = Icons.Outlined.Assessment,
                    accentColor = SkyBlueDark,
                    lightColor = BlueLight,
                    route = "assessment"
                )
            )
        ),

        // HEALTH CATEGORY - Soft Purple theme
        WealthCategory(
            title = "Health",
            icon = Icons.Outlined.FavoriteBorder,
            accentColor = SoftPurple,
            darkAccentColor = SoftPurpleDark,
            lightColor = PurpleLight,
            items = listOf(
                WealthMenuItem(
                    id = "water",
                    title = "Water Intake",
                    subtitle = "Stay hydrated",
                    icon = Icons.Outlined.WaterDrop,
                    accentColor = SoftPurpleDark,
                    lightColor = PurpleLight,
                    route = "water_intake_screen"
                ),
                WealthMenuItem(
                    id = "sleep",
                    title = "Sleep Quality",
                    subtitle = "Track your rest",
                    icon = Icons.Outlined.Bed,
                    accentColor = SoftPurpleDark,
                    lightColor = PurpleLight,
                    route = "sleep_quality_screen"
                )

            )
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header
            Text(
                text = "Wellness Hub",
                style = MaterialTheme.typography.headlineMedium,
                color = TextDark,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Your gentle journey to calm",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                items(categories.size) { categoryIndex ->
                    val category = categories[categoryIndex]

                    // Category Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category icon with soft color
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(category.accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = category.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                    }

                    // Display items in rows of 3
                    val itemsChunked = category.items.chunked(3)

                    itemsChunked.forEachIndexed { chunkIndex, rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { item ->
                                EnhancedWellnessCard(
                                    item = item,
                                    onClick = {
                                        when (item.id) {
                                            "water" -> onNavigateToWater()
                                            "sleep" -> onNavigateToSleep()
                                            "mood" -> onNavigateToMood()
                                            "assessment" -> onNavigateToAssessment()
                                            "wellness" -> onNavigateToAssessment()
                                            "breathing" -> onNavigateToBreathing()
                                            "sounds" -> onNavigateToSounds()
                                            "journal" -> onNavigateToJournal()
                                            "grounding" -> onNavigateToGrounding()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // Very subtle separator between categories
                    if (categoryIndex < categories.size - 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(
                            color = TextLight.copy(alpha = 0.2f),
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simple X close button - no hexagonal glitch
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White, CircleShape)
                    .shadow(
                        elevation = 2.dp,
                        shape = CircleShape,
                        spotColor = Color(0xFF7FAF7A).copy(alpha = 0.2f)  // Subtle sage shadow
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClose
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = TextMedium,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// Softer card design
@Composable
fun EnhancedWellnessCard(
    item: WealthMenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(160.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = item.lightColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp,
            pressedElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon with soft color - no harsh shadows
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(item.accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = item.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Subtitle
            Text(
                text = item.subtitle,
                fontSize = 11.sp,
                color = TextMedium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 14.sp
            )
        }
    }
}

// ==========================================
// WRAPPER FUNCTION
// ==========================================
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MenuScreen(
    onClose: () -> Unit,
    onNavigateToWater: () -> Unit,
    onNavigateToSleep: () -> Unit,
    onNavigateToMood: () -> Unit,
    onAccept: () -> Unit,
    onNavigateToBreathing: () -> Unit,
    onNavigateToSounds: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToGrounding: () -> Unit
) {
    WealthMenuScreen(
        onClose = onClose,
        onNavigateToWater = onNavigateToWater,
        onNavigateToSleep = onNavigateToSleep,
        onNavigateToMood = onNavigateToMood,
        onNavigateToAssessment = onAccept,
        onNavigateToBreathing = onNavigateToBreathing,
        onNavigateToSounds = onNavigateToSounds,
        onNavigateToJournal = onNavigateToJournal,
        onNavigateToGrounding = onNavigateToGrounding
    )
}