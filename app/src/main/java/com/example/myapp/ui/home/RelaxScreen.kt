package com.example.myapp.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.ui.theme.DesignCream
import com.example.myapp.ui.theme.DesignSage

// Color Palette
private val DeepText = Color(0xFF4A4A4A)

/**
 * Data class to hold the synchronized state of the breathing UI.
 */


@Composable
fun RelaxScreen(onBack: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathing_cycle")

    // The single source of truth for the 19-second cycle (4-7-8)
    val totalCycleTime = 19000
    val millis by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = totalCycleTime.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(totalCycleTime, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time_millis"
    )

    // Calculate the UI state based on the current millisecond of the cycle
    val state = remember(millis) {
        when {
            // Inhale phase: 4 seconds
            millis < 4000 -> {
                val progress = millis / 4000
                BreathState(
                    instruction = "Inhale",
                    scale = 0.8f + (0.4f * progress), // Grow from 0.8 to 1.2
                    opacity = 0.1f + (0.1f * progress)
                )
            }
            // Hold phase: 7 seconds
            millis < 11000 -> {
                BreathState(
                    instruction = "Hold",
                    scale = 1.2f,
                    opacity = 0.2f
                )
            }
            // Exhale phase: 8 seconds
            else -> {
                val progress = (millis - 11000) / 8000
                BreathState(
                    instruction = "Exhale",
                    scale = 1.2f - (0.4f * progress), // Shrink from 1.2 to 0.8
                    opacity = 0.2f - (0.1f * progress)
                )
            }
        }
    }

    Scaffold(containerColor = Color.Transparent) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(DesignSage, DesignCream)))
                .padding(padding)
        ) {
            // Minimal Exit Option
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White.copy(alpha = 0.6f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(60.dp))

                Text(
                    text = "Mindful Moments",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = 3.sp
                )

                Text(
                    text = "Relax your body and follow the rhythm",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))

                // The Breathing Guide Visualizer
                Box(contentAlignment = Alignment.Center) {
                    // Outer atmospheric glow
                    Box(
                        modifier = Modifier
                            .size(300.dp)
                            .scale(state.scale * 1.1f)
                            .background(Color.White.copy(alpha = 0.05f), CircleShape)
                    )

                    // Main breathing circle
                    Surface(
                        modifier = Modifier
                            .size(200.dp)
                            .scale(state.scale),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = state.opacity),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = state.instruction,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Light,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Supportive Text
                Text(
                    text = "This technique helps lower cortisol levels\nand centers your mind.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp,
                    color = DeepText.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Completion Button
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = DesignCream
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        "I FEEL BETTER",
                        style = MaterialTheme.typography.labelLarge,
                        color = DesignSage,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}