package com.example.myapp.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.delay
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.ui.remote.SimpleServerClient
import com.example.myapp.ui.views.AssessmentData
import com.example.myapp.ui.views.EmailStatus
import com.example.myapp.ui.views.QuizResultViewModel
import com.example.myapp.ui.views.UserData
import com.example.myapp.ui.views.UserPreferences
import com.example.myapp.ui.repository.EmailRepository
import com.example.myapp.vision.ReportDownloadHelper
import android.util.Log
import androidx.compose.material.icons.filled.Download
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import android.widget.Toast


// Define colors that might be missing
val SageGreen = Color(0xFF9CAF88)
/*
val CardCream = Color(0xFFF5F0E6)
val TextDark = Color(0xFF2E3B4E)

*/

fun getResultSummary(score: Int): String {
    return when {
        score <= 5 -> "You may be feeling overwhelmed. Take things slow and be kind to yourself."
        score <= 10 -> "You're managing, but some rest and reflection could help."
        score <= 15 -> "You're doing fairly well. Keep maintaining balance."
        else -> "You seem to be in a good mental space. Keep nurturing it 💚"
    }
}

fun gadSeverity(score: Int): String =
    when (score) {
        in 0..4 -> "Minimal Anxiety"
        in 5..9 -> "Mild Anxiety"
        in 10..14 -> "Moderate Anxiety"
        else -> "Severe Anxiety"
    }

class QuizResultViewModelFactory(
    private val context: Context,
    private val repository: EmailRepository = EmailRepository()
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizResultViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return QuizResultViewModel(context, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@Composable
fun ResultsScreen(
    score: Int,
    gad7Score: Int,
    assessmentData: AssessmentData?,
    onFinish: () -> Unit,
    userPreferences: UserPreferences
) {
    val context = LocalContext.current

    val viewModel: QuizResultViewModel = viewModel(
        factory = QuizResultViewModelFactory(context)
    )
    val state by viewModel.uiState.collectAsState()
    val emailStatus by viewModel.status.collectAsState()

    var isUploading by remember { mutableStateOf(false) }
    var uploadComplete by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    val resultState = remember(score) {
        when {
            score <= 4 -> ResultState.Celebration
            score <= 9 -> ResultState.Calm
            score <= 14 -> ResultState.Comfort
            else -> ResultState.Support
        }
    }

    val scope = rememberCoroutineScope()

    val userData by userPreferences.userData.collectAsState(
        initial = UserData(false, "", "", "", age = 0, id = "", "")
    )

    var triggerAnimation by remember { mutableStateOf(false) }
    val animatedScore by animateIntAsState(
        targetValue = if (triggerAnimation) score else 0,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "ScoreCounter"
    )

    LaunchedEffect(Unit) {
        delay(300)
        triggerAnimation = true
    }

    Scaffold(
        containerColor = CardCream,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE8F0E6), CardCream)
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Check-in Complete",
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            when (emailStatus) {
                EmailStatus.Sending -> {
                    Text("Sending email...", color = Color.Gray)
                }
                EmailStatus.Success -> {
                    Text("✅ Email sent successfully", color = Color.Green)
                }
                EmailStatus.Error -> {
                    Text("❌ Failed to send email", color = Color.Red)
                }
                else -> {}
            }

            Spacer(modifier = Modifier.height(32.dp))

            Box(contentAlignment = Alignment.Center) {
                PulsingBackground(resultState.color)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedCharacter(state = resultState, isVisible = triggerAnimation)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedVisibility(
                visible = triggerAnimation,
                enter = slideInVertically(initialOffsetY = { 100 }) + fadeIn(tween(800))
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = resultState.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = resultState.color
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = resultState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextDark,
                            lineHeight = 24.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "GAD-7 Score:",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${gadSeverity(gad7Score)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            UploadToServerButton(
                assessmentData = assessmentData,
                isUploading = isUploading,
                uploadComplete = uploadComplete,
                uploadError = uploadError,
                onUploadStart = { isUploading = true },
                onUploadComplete = { success, errorMessage ->
                    isUploading = false
                    if (success) {
                        uploadComplete = true
                        uploadError = null
                        Toast.makeText(context, "✅ Assessment uploaded successfully", Toast.LENGTH_LONG).show()
                    } else {
                        uploadComplete = false
                        uploadError = errorMessage
                        Toast.makeText(context, "❌ Upload failed: $errorMessage", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            var isDownloading by remember { mutableStateOf(false) }

            DownloadReportButton(
                score = score,
                resultState = resultState,
                aiData = if (state.anxietyPrediction.isNotBlank()) {
                    ReportDownloadHelper.AiPredictionData(
                        anxietyPrediction = state.anxietyPrediction,
                        anxietyScore = state.anxietyScore.toFloat(),
                        anxietyConfidence = state.anxietyConfidence.toFloat()
                    )
                } else null,
                isDownloading = isDownloading,
                onDownloadStart = { isDownloading = true },
                onDownloadComplete = { success ->
                    isDownloading = false
                    if (success) {
                        Toast.makeText(context, "Report downloaded successfully", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Failed to download report", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(24.dp)) {
                    Text("AI Prediction", style = MaterialTheme.typography.labelLarge)
                    Text(
                        state.anxietyPrediction.ifEmpty { "Processing..." },
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }

            Spacer(Modifier.weight(1f))

            ResultActionRow(
                title = "Limit Caffeine Today",
                icon = Icons.Outlined.LocalCafe,
                containerColor = Color(0xFFFFF3E0)
            )

            Spacer(modifier = Modifier.height(12.dp))

            ResultActionRow(
                title = "Take a 10-Minute Walk",
                icon = Icons.AutoMirrored.Outlined.DirectionsWalk,
                containerColor = Color(0xFFE3F2FD)
            )

            Spacer(modifier = Modifier.weight(1f))

            AnimatedVisibility(
                visible = triggerAnimation,
                enter = scaleIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) + fadeIn()
            ) {
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = resultState.color),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Return Home",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ResultActionRow(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, containerColor: Color) {
    Surface(
        onClick = { /* Navigate to tool */ },
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = TextDark)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, fontWeight = FontWeight.Medium, color = TextDark)
        }
    }
}

@Composable
fun UploadToServerButton(
    assessmentData: AssessmentData?,
    isUploading: Boolean,
    uploadComplete: Boolean,
    uploadError: String?,
    onUploadStart: () -> Unit,
    onUploadComplete: (Boolean, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Card(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SageGreen.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (uploadComplete) Icons.Default.CheckCircle else Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = SageGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        if (uploadComplete) "Upload Complete" else "Upload to Server",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        if (uploadComplete) "Your data has been uploaded" else "Manually upload assessment data",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }

            if (uploadError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Error: $uploadError",
                    fontSize = 12.sp,
                    color = Color.Red,
                    modifier = Modifier.padding(start = 64.dp)
                )
            }

            if (assessmentData == null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No assessment data available to upload",
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF),
                    modifier = Modifier.padding(start = 64.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.padding(start = 64.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    FileStatusIndicator(
                        label = "Video",
                        exists = assessmentData.videoFile?.exists() == true
                    )
                    FileStatusIndicator(
                        label = "AU Data",
                        exists = assessmentData.auCsvFile?.exists() == true
                    )
                    FileStatusIndicator(
                        label = "GAD-7",
                        exists = assessmentData.gad7CsvFile?.exists() == true
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    onUploadStart()
                    scope.launch {
                        try {
                            val data = assessmentData
                            if (data == null) {
                                onUploadComplete(false, "No assessment data found")
                                return@launch
                            }

                            val videoExists = data.videoFile?.exists() == true
                            val auExists = data.auCsvFile?.exists() == true
                            val gad7Exists = data.gad7CsvFile?.exists() == true

                            Log.d("UploadButton", "Assessment data verification:")
                            Log.d("UploadButton", "  Video: ${data.videoFile?.absolutePath}, exists: $videoExists")
                            Log.d("UploadButton", "  AU CSV: ${data.auCsvFile?.absolutePath}, exists: $auExists")
                            Log.d("UploadButton", "  GAD7 CSV: ${data.gad7CsvFile?.absolutePath}, exists: $gad7Exists")

                            if (!videoExists || !auExists || !gad7Exists) {
                                onUploadComplete(false, "Some files are missing")
                                return@launch
                            }

                            val serverClient = SimpleServerClient(context)

                            serverClient.uploadAnonymousAssessment(data, object : SimpleServerClient.UploadCallback {
                                override fun onProgress(progress: Int, message: String) {
                                    Log.d("UploadButton", "📤 Upload progress: $progress% - $message")
                                }

                                override fun onSuccess(message: String) {
                                    Log.d("UploadButton", "✅ Upload SUCCESS: $message")
                                    onUploadComplete(true, null)
                                }

                                override fun onError(error: String) {
                                    Log.e("UploadButton", "❌ Upload ERROR: $error")
                                    onUploadComplete(false, error)
                                }
                            })
                        } catch (e: Exception) {
                            Log.e("UploadButton", "Upload exception: ${e.message}")
                            e.printStackTrace()
                            onUploadComplete(false, e.message ?: "Unknown error")
                        }
                    }
                },
                enabled = !isUploading && assessmentData != null && !uploadComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SageGreen,
                    disabledContainerColor = SageGreen.copy(alpha = 0.5f)
                )
            ) {
                if (isUploading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Uploading...", color = Color.White)
                    }
                } else if (uploadComplete) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Uploaded", color = Color.White)
                    }
                } else {
                    Text("Upload to Server", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Your data is stored locally. Click to upload securely.",
                fontSize = 10.sp,
                color = Color(0xFF9CA3AF),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun FileStatusIndicator(label: String, exists: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (exists) Color.Green else Color.Red)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color(0xFF6B7280)
        )
    }
}

enum class ResultState(
    val title: String,
    val message: String,
    val emoji: String,
    val color: Color
) {
    Celebration(
        "Doing Great!",
        "Your anxiety levels are minimal. Keep focusing on what makes you feel good!",
        "🎉",
        Color(0xFF88C057)
    ),
    Calm(
        "Feeling Okay",
        "You have mild anxiety. It's a normal response to stress. A quick walk might help.",
        "🧘",
        Color(0xFF58CC02)
    ),
    Comfort(
        "Here for You",
        "You're dealing with moderate anxiety. Be gentle with yourself today.",
        "🫂",
        Color(0xFFFF9600)
    ),
    Support(
        "Deep Breaths",
        "You're dealing with severe anxiety right now. We recommend speaking to a professional.",
        "❤️",
        Color(0xFFFF4B4B)
    )
}

@Composable
fun AnimatedCharacter(state: ResultState, isVisible: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "CharacterScale"
    )

    val rotation by animateFloatAsState(
        targetValue = if (isVisible) 0f else -20f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "CharacterRotation"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .size(140.dp)
            .background(state.color.copy(alpha = 0.2f), CircleShape)
            .padding(10.dp)
            .background(Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = state.emoji,
            fontSize = 80.sp,
            modifier = Modifier.graphicsLayer(rotationZ = rotation)
        )
    }
}

@Composable
fun PulsingBackground(color: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseAlpha"
    )

    Box(
        modifier = Modifier
            .size(300.dp)
            .scale(scale)
            .background(color.copy(alpha = alpha), CircleShape)
    )
}

@Composable
fun DownloadReportButton(
    score: Int,
    resultState: ResultState,
    aiData: ReportDownloadHelper.AiPredictionData?,
    isDownloading: Boolean,
    onDownloadStart: () -> Unit,
    onDownloadComplete: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else true
    fun startDownload() {
        onDownloadStart()
        coroutineScope.launch {
            try {
                val resultStateData = ReportDownloadHelper.ResultStateData(
                    title = resultState.title,
                    message = resultState.message,
                    emoji = resultState.emoji,
                    color = resultState.color.hashCode()
                )

                val filePath = ReportDownloadHelper.generateReport(
                    context = context,
                    score = score,
                    resultState = resultStateData,
                    aiData = aiData,
                    anonymousId = "user"
                )

                if (filePath != null) {
                    Toast.makeText(
                        context,
                        "✅ Report saved to Downloads/Sahay/Reports/",
                        Toast.LENGTH_LONG
                    ).show()
                }

                onDownloadComplete(filePath != null)
            } catch (e: Exception) {
                Log.e("DownloadReport", "Error: ${e.message}")
                e.printStackTrace()
                Toast.makeText(
                    context,
                    "❌ Failed to generate report: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
                onDownloadComplete(false)
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startDownload()
        } else {
            Toast.makeText(
                context,
                "Notifications disabled. You can still download the report.",
                Toast.LENGTH_LONG
            ).show()
            startDownload()
        }
    }



    Card(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(resultState.color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Download,
                        contentDescription = null,
                        tint = resultState.color,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        "Download PDF Report",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        "Your personalized anxiety report",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Download a PDF containing your assessment results, personalized recommendations, and wellness tips.",
                fontSize = 12.sp,
                color = Color(0xFF6B7280),
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        startDownload()
                    }
                },
                enabled = !isDownloading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = resultState.color
                )
            ) {
                if (isDownloading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generating PDF...", color = Color.White)
                    }
                } else {
                    Text("Download Report", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "PDF will be saved to Downloads/Sahay/Reports/",
                fontSize = 10.sp,
                color = Color(0xFF9CA3AF),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}