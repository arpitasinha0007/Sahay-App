package com.example.myapp.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Enhanced Data Model
data class MoodOption(
    val emoji: String,
    val label: String,
    val color: Color,
    val lightColor: Color,
    val description: String,
    val gradientColors: List<Color>
)

data class MoodEntry(
    val moodLabel: String,
    val timestamp: Long = System.currentTimeMillis(),
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
)

@Composable
fun MoodScreen(
    onBack: () -> Unit,
    onMoodSelected: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // State management
    val moods = remember {
        listOf(
            MoodOption(
                "😔", "Sad",
                Color(0xFF90A4AE),
                Color(0xFFE3F2FD),
                "Quiet time",
                listOf(Color(0xFF90A4AE), Color(0xFFB0BEC5))
            ),
            MoodOption(
                "😐", "Neutral",
                Color(0xFFAED581),
                Color(0xFFF1F8E9),
                "Just being",
                listOf(Color(0xFFAED581), Color(0xFFC5E1A5))
            ),
            MoodOption(
                "😊", "Good",
                Color(0xFF81C784),
                Color(0xFFE8F5E8),
                "Feeling light",
                listOf(Color(0xFF81C784), Color(0xFFA5D6A7))
            ),
            MoodOption(
                "✨", "Amazing",
                Color(0xFFFFD54F),
                Color(0xFFFFF8E1),
                "On top of the world",
                listOf(Color(0xFFFFD54F), Color(0xFFFFE082))
            ),
            MoodOption(
                "🤯", "Stressed",
                Color(0xFFFFAB91),
                Color(0xFFFBE9E7),
                "Need a breath",
                listOf(Color(0xFFFFAB91), Color(0xFFFFCCBC))
            )
        )
    }

    // State variables
    var recentEntries by remember { mutableStateOf<List<MoodEntry>>(emptyList()) }
    var showTrends by remember { mutableStateOf(false) }
    var mostFrequentMood by remember { mutableStateOf<String?>(null) }
    var justLoggedMood by remember { mutableStateOf(false) }

    // Function to calculate most frequent mood
    fun calculateMostFrequentMood(entries: List<MoodEntry>): String? {
        if (entries.isEmpty()) return null

        val frequency = entries
            .groupBy { it.moodLabel }
            .mapValues { it.value.size }

        return frequency.maxByOrNull { it.value }?.key
    }

    // Function to save mood entry
    fun saveMoodEntry(moodLabel: String, moodEmoji: String) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val existingEntry = recentEntries.find { it.date == today }

        val updatedEntries = if (existingEntry != null) {
            // Replace today's entry if it exists
            recentEntries.map {
                if (it.date == today) it.copy(moodLabel = moodLabel, timestamp = System.currentTimeMillis())
                else it
            }
        } else {
            // Add new entry
            listOf(MoodEntry(moodLabel)) + recentEntries
        }

        // Keep only last 30 days
        recentEntries = updatedEntries
            .sortedByDescending { it.timestamp }
            .take(30)

        mostFrequentMood = calculateMostFrequentMood(recentEntries)

        // Show feedback and switch to trends
        scope.launch {
            val message = if (existingEntry != null) {
                "$moodEmoji Updated to $moodLabel"
            } else {
                "$moodEmoji $moodLabel logged"
            }
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )

            // Small delay then show trends
            delay(500)
            showTrends = true
            justLoggedMood = true
        }

        // Call the callback but don't let it navigate away
        // onMoodSelected(moodLabel) // Comment this out if it causes navigation
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF2F4F1))
                .padding(paddingValues)
        ) {
            // Decorative elements
            Box(
                modifier = Modifier
                    .offset(x = (-50).dp, y = (-50).dp)
                    .size(250.dp)
                    .background(Color(0xFFDDE6D5).copy(alpha = 0.5f), CircleShape)
                    .blur(60.dp)
            )
            Box(
                modifier = Modifier
                    .offset(x = 150.dp, y = 400.dp)
                    .size(200.dp)
                    .background(Color(0xFFFFD54F).copy(alpha = 0.3f), CircleShape)
                    .blur(60.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // App Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.5f), CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Back",
                            tint = Color(0xFF4A5D23),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "MOOD TRACKER",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4A5D23).copy(alpha = 0.6f)
                        )
                    )

                    IconButton(
                        onClick = { showTrends = !showTrends },
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.5f), CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            if (showTrends) Icons.Rounded.Info else Icons.Rounded.TrendingUp,
                            contentDescription = if (showTrends) "Mood picker" else "View trends",
                            tint = Color(0xFF4A5D23),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (showTrends) {
                    // TRENDS VIEW
                    TrendsSection(
                        entries = recentEntries,
                        moods = moods,
                        mostFrequentMood = mostFrequentMood,
                        justLogged = justLoggedMood,
                        onBackToPicker = { showTrends = false } // Pass this callback
                    )

                    // Reset the just logged flag after showing
                    LaunchedEffect(showTrends) {
                        if (showTrends) {
                            delay(2000)
                            justLoggedMood = false
                        }
                    }
                } else {
                    // MOOD PICKER VIEW
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "How's your soul\ntoday?",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Light,
                            color = Color(0xFF2D3436),
                            lineHeight = 44.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Take a moment to check in.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Mood Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        items(moods) { mood ->
                            EnhancedMoodCard(
                                mood = mood,
                                onClick = {
                                    saveMoodEntry(mood.label, mood.emoji)
                                    // Don't call onMoodSelected if it navigates away
                                    // onMoodSelected(mood.label)
                                }
                            )
                        }
                    }

                    // Today's status if already logged
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    val todayEntry = recentEntries.find { it.date == today }

                    if (todayEntry != null) {
                        val todayMood = moods.find { it.label == todayEntry.moodLabel }
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = todayMood?.lightColor ?: Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = todayMood?.color ?: Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Today: ${todayMood?.emoji} ${todayEntry.moodLabel}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF2D3436)
                                    )
                                )
                            }
                        }

                        // Show a button to view trends
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showTrends = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4A5D23)
                            )
                        ) {
                            Icon(
                                Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View Your Trends")
                        }
                    } else {
                        // Show a subtle hint that no mood logged yet today
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Tap a mood to log today's feeling",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrendsSection(
    entries: List<MoodEntry>,
    moods: List<MoodOption>,
    mostFrequentMood: String?,
    justLogged: Boolean = false,
    onBackToPicker: () -> Unit // Add this parameter
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Header with success message if just logged
        if (justLogged && entries.isNotEmpty()) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val todayEntry = entries.find { it.date == today }
            val todayMood = todayEntry?.let { moods.find { mood -> mood.label == it.moodLabel } }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = todayMood?.lightColor ?: Color(0xFFE8F5E8)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = todayMood?.color ?: Color(0xFF81C784),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Mood logged! Here's your trends",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF2D3436)
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = "Your Mood Trends",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2D3436)
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (entries.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "No entries yet. Start logging your mood!",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
            return
        }

        // Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Most frequent mood
                if (mostFrequentMood != null) {
                    val mood = moods.find { it.label == mostFrequentMood }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Most common:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mood?.emoji ?: "",
                                fontSize = 24.sp,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(
                                text = mostFrequentMood,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = mood?.color ?: Color.Gray
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Total entries
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total check-ins:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    Text(
                        text = "${entries.size} days",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Streak
                val streak = calculateStreak(entries)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Current streak:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    Text(
                        text = "$streak day${if (streak != 1) "s" else ""}",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (streak > 0) Color(0xFFFFD54F) else Color.Gray
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Last 7 days trend
        Text(
            text = "Last 7 days",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2D3436)
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Timeline of recent moods
        val last7Days = (0..6).map { daysAgo ->
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            entries.find { it.date == date }
        }.reversed()

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                last7Days.forEachIndexed { index, entry ->
                    val dayName = when (index) {
                        0 -> "Today"
                        1 -> "Yesterday"
                        else -> {
                            val calendar = Calendar.getInstance()
                            calendar.add(Calendar.DAY_OF_YEAR, -index)
                            SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time)
                        }
                    }

                    val mood = if (entry != null) {
                        moods.find { it.label == entry.moodLabel }
                    } else null

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (index == 0) Color(0xFF4A5D23) else Color.Gray
                        )

                        if (mood != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = mood.emoji,
                                    fontSize = 20.sp,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                Text(
                                    text = mood.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = mood.color
                                )
                            }
                        } else {
                            Text(
                                text = "—",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.LightGray
                            )
                        }
                    }

                    if (index < last7Days.size - 1) {
                        Divider(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            thickness = 1.dp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mood distribution
        Text(
            text = "Mood distribution",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2D3436)
            ),
            modifier = Modifier.padding(bottom = 12.dp, top = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                moods.forEach { mood ->
                    val count = entries.count { it.moodLabel == mood.label }
                    val percentage = if (entries.isNotEmpty()) {
                        (count * 100) / entries.size
                    } else 0

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mood.emoji,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = mood.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF2D3436)
                            )
                        }

                        Text(
                            text = "$count (${percentage}%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = mood.color,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(percentage / 100f)
                                .height(4.dp)
                                .background(mood.color, RoundedCornerShape(2.dp))
                        )
                    }
                }
            }
        }

        // Button to go back to mood picker
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
            onClick = onBackToPicker, // Use the callback here
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Rounded.Info,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Mood Picker")
        }
    }
}

fun calculateStreak(entries: List<MoodEntry>): Int {
    var streak = 0
    var currentDate = Date()
    val calendar = Calendar.getInstance()

    while (true) {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currentDate)
        if (entries.any { it.date == dateStr }) {
            streak++
            calendar.time = currentDate
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            currentDate = calendar.time
        } else {
            break
        }
    }

    return streak
}

@Composable
fun EnhancedMoodCard(mood: MoodOption, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    Card(
        modifier = Modifier
            .scale(scale)
            .height(180.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    isPressed = true
                    onClick()
                    isPressed = false
                }
            ),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            mood.lightColor,
                            Color.White
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Emoji Circle with gradient
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = mood.gradientColors
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mood.emoji,
                        fontSize = 28.sp,
                        modifier = Modifier.scale(1.2f)
                    )
                }

                Column {
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2D3436)
                        )
                    )
                    Text(
                        text = mood.description,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.Gray
                        )
                    )
                }
            }
        }
    }
}