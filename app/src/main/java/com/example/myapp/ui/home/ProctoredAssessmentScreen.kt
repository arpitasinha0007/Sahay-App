package com.example.myapp.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapp.ui.views.AssessmentData
import com.example.myapp.ui.views.AssessmentViewModel
import com.example.myapp.ui.vision.CameraPreview
import com.example.myapp.ui.vision.FaceLandmarkerHelper
import com.example.myapp.ui.vision.VideoRecorderHelper
import com.google.mediapipe.tasks.vision.core.RunningMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import com.example.myapp.ui.theme.*

@Composable
fun ProctoredAssessmentScreen(
    viewModel: AssessmentViewModel,
    onAssessmentComplete: (Int, Int, AssessmentData?) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    // State management
    var isCameraReady by remember { mutableStateOf(false) }
    var isAssessmentActive by remember { mutableStateOf(true) }
    var isAssessmentCompleted by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var isCleaningUp by remember { mutableStateOf(false) }

    // Timer state - 30 seconds total assessment
    val totalAssessmentTime = 30
    var timeRemaining by remember { mutableStateOf(totalAssessmentTime) }

    // Calculate progress percentage - FIXED: Added remember
    val progressPercentage by remember {
        derivedStateOf {
            ((totalAssessmentTime - timeRemaining).toFloat() / totalAssessmentTime.toFloat()) * 100
        }
    }

    // Rotating guidance messages
    val guidanceMessages = listOf(
        "Keep your face centered in the frame",
        "Maintain a neutral expression",
        "Look directly at the camera",
        "Ensure good lighting on your face",
        "Remove any sunglasses or heavy accessories",
        "Keep your head straight, don't tilt",
        "Stay relaxed and breathe naturally",
        "Position yourself in good light",
        "Keep your eyes open and visible",
        "Avoid covering your face with hands"
    )

    var currentMessageIndex by remember { mutableStateOf(0) }

    // Rotate messages every 5 seconds
    LaunchedEffect(isAssessmentActive) {
        while (isAssessmentActive) {
            delay(5000)
            currentMessageIndex = (currentMessageIndex + 1) % guidanceMessages.size
        }
    }

    // Assessment data
    val assessmentData by viewModel.assessmentResult.collectAsState()

    // Animations
    val pulseAnimation = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulseAnimation.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val timerColor by animateColorAsState(
        targetValue = when {
            timeRemaining <= 5 -> Color(0xFFFF6B6B)
            timeRemaining <= 10 -> Color(0xFFFFB347)
            else -> SagePrimary
        },
        label = "timerColor"
    )

    val videoHelper = remember(context, viewModel) {
        VideoRecorderHelper(context, viewModel).also {
            Log.d("Screen", "Created VideoRecorderHelper: $it")
        }
    }

    val faceHelper = remember(context) {
        FaceLandmarkerHelper(
            context = context,
            runningMode = RunningMode.LIVE_STREAM,
            faceLandmarkerHelperListener = viewModel
        )
    }

    LaunchedEffect(Unit) {
        setupCrashHandler(context)
    }

    // Setup camera
    LaunchedEffect(Unit) {
        viewModel.attachVideoHelper(videoHelper)

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProviderRef = cameraProvider
                videoHelper.buildVideoCapture()
                videoHelper.bind(cameraProvider, lifecycleOwner)
                isCameraReady = true
                Log.d("Screen", "✅ Camera ready!")
            } catch (e: Exception) {
                Log.e("Screen", "Camera setup failed", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // Timer coroutine
    LaunchedEffect(isAssessmentActive, isCameraReady) {
        if (isAssessmentActive && isCameraReady && !isAssessmentCompleted) {
            while (timeRemaining > 0 && isAssessmentActive) {
                delay(1000)
                timeRemaining--
            }

            if (timeRemaining == 0 && !isAssessmentCompleted) {
                isAssessmentActive = false
                isAssessmentCompleted = true
                isProcessing = true
                viewModel.stopFrameProcessing()
                viewModel.completeSessionWithoutQuiz()
            }
        }
    }

    // Permissions
    val requiredPermissions = remember {
        arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
    }

    var hasPermissions by remember {
        mutableStateOf(
            requiredPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermissions = permissions.values.all { it }
    }

    LaunchedEffect(Unit) {
        if (!hasPermissions) {
            launcher.launch(requiredPermissions)
        }
    }

    // Start assessment when ready
    LaunchedEffect(hasPermissions, isCameraReady) {
        if (hasPermissions && isCameraReady && !isAssessmentCompleted) {
            viewModel.setFaceHelper(faceHelper)
            viewModel.startAssessment(context)
            delay(500)
            viewModel.startSession("Student_22")
        }
    }

    // Navigate to results when assessment data is ready
    LaunchedEffect(assessmentData, isAssessmentCompleted) {
        if (assessmentData != null && isAssessmentCompleted) {
            val data = assessmentData!!
            val finalScore = data.questionnaireScore
            val gad7Score = data.gad7Score
            delay(500)
            onAssessmentComplete(finalScore, gad7Score, data)
        }
    }

    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            if (!isCleaningUp) {
                isCleaningUp = true
                viewModel.stopFrameProcessing()
                Thread.sleep(100)
                try { faceHelper.shutdown() } catch (e: Exception) { Log.e("Screen", "Error shutting down face helper: ${e.message}") }
                viewModel.emergencyStop()
                try { videoHelper.stopRecording() } catch (e: Exception) { Log.e("Screen", "Error stopping recording", e) }
                try { cameraProviderRef?.unbindAll() } catch (e: Exception) { Log.e("Screen", "Error unbinding camera: ${e.message}") }
            }
        }
    }

    val isSuspicious = state.anxietyScore >= 15 || state.anxietyPrediction.startsWith("High")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SageLight,
                        BackgroundSage
                    )
                )
            )
    ) {
        // Loading overlay
        if (isProcessing) {
            GlassMorphicLoadingOverlay()
        }

        // Main UI
        if (!isAssessmentCompleted && !isProcessing) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(top = 48.dp)
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar with timer
                EnhancedTopBar(
                    timeRemaining = timeRemaining,
                    timerColor = timerColor,
                    pulseScale = pulseScale,
                    isSuspicious = isSuspicious
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Progress Indicator
                ProgressIndicator(
                    progress = progressPercentage,
                    timeRemaining = timeRemaining,
                    totalTime = totalAssessmentTime
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Camera card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f/4f)
                        .clip(RoundedCornerShape(24.dp))
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                        .border(
                            2.dp,
                            Brush.horizontalGradient(
                                colors = listOf(SagePrimary, SageAccent)
                            ),
                            RoundedCornerShape(24.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = SageDark.copy(alpha = 0.1f)
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hasPermissions && isCameraReady && isAssessmentActive) {
                            CameraPreview(
                                modifier = Modifier.fillMaxSize(),
                                onFrame = { imageProxy ->
                                    if (isAssessmentActive) {
                                        viewModel.processImageFrame(imageProxy, isFrontCamera = true)
                                    } else {
                                        imageProxy.close()
                                    }
                                },
                                recorderHelper = videoHelper
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Face,
                                    contentDescription = null,
                                    tint = SagePrimary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Initializing camera...",
                                    color = SageDark,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // Camera overlay guide frame
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .aspectRatio(0.8f)
                                    .align(Alignment.Center)
                                    .border(
                                        2.dp,
                                        Color.White.copy(alpha = 0.5f),
                                        RoundedCornerShape(50)
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Rotating guidance message
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.SelfImprovement,
                            contentDescription = null,
                            tint = SagePrimary,
                            modifier = Modifier.size(24.dp)
                        )

                        AnimatedContent(
                            targetState = currentMessageIndex,
                            transitionSpec = {
                                fadeIn() + slideInVertically() togetherWith
                                        fadeOut() + slideOutVertically()
                            },
                            label = "message_animation"
                        ) { index ->
                            Text(
                                text = guidanceMessages[index],
                                color = SageDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))


                // Cancel button - moved up by reducing the weight above
                CancelAssessmentButton(onClick = {
                    isAssessmentActive = false
                    isAssessmentCompleted = true
                    viewModel.emergencyStop()
                    onExit()
                })

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// Progress Indicator Composable
@Composable
fun ProgressIndicator(
    progress: Float,
    timeRemaining: Int,
    totalTime: Int
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Assessment Progress",
                    color = SageDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${progress.toInt()}% Complete",
                    color = SagePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SagePrimary.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress / 100f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(SagePrimary, SageAccent)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$timeRemaining seconds remaining",
                color = SageDark.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun EnhancedTopBar(
    timeRemaining: Int,
    timerColor: Color,
    pulseScale: Float,
    isSuspicious: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Timer card
        Card(
            modifier = Modifier.scale(pulseScale),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.9f)
            ),
            shape = RoundedCornerShape(30.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    tint = timerColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = String.format("%02d", timeRemaining),
                    color = SageDark,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
                Text(
                    text = "sec",
                    color = SageDark.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.Bottom)
                )
            }
        }

        // Status indicator
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.9f)
            ),
            shape = RoundedCornerShape(30.dp),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isSuspicious) Color(0xFFFF6B6B) else Color(0xFF4CAF50))
                )
                Text(
                    text = if (isSuspicious) "Analyzing" else "Recording",
                    color = SageDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun AnalysisIndicator(
    prediction: String,
    confidence: Int
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = SagePrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = prediction,
                color = SageDark,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SagePrimary.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "$confidence%",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = SagePrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CancelAssessmentButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = SageDark
        ),
        border = BorderStroke(1.dp, SagePrimary.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth(0.7f)
            .height(52.dp)
    ) {
        Icon(
            Icons.Outlined.Cancel,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = SagePrimary
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            "Cancel Assessment",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = SagePrimary
        )
    }
}

@Composable
fun HighAnxietyAlert() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF0F0)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFFF6B6B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Outlined.Warning,
                contentDescription = null,
                tint = Color(0xFFFF6B6B),
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = "Take a moment",
                    color = Color(0xFFFF6B6B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Breathe slowly. You're doing great.",
                    color = SageDark,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun GlassMorphicLoadingOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Animated circles
            Box(contentAlignment = Alignment.Center) {
                repeat(3) { index ->
                    val infiniteTransition = rememberInfiniteTransition(label = "pulse_$index")
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.5f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, delayMillis = index * 200),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "scale_$index"
                    )

                    Box(
                        modifier = Modifier
                            .size(80.dp + (index * 30).dp)
                            .scale(scale)
                            .background(
                                SagePrimary.copy(alpha = 0.1f - (index * 0.03f)),
                                CircleShape
                            )
                    )
                }

                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape,
                    color = SagePrimary,
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Outlined.SelfImprovement,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Processing Analysis",
                color = SageDark,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Analyzing facial patterns",
                color = SageDark.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            CircularProgressIndicator(
                color = SagePrimary,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

fun setupCrashHandler(context: Context) {
    val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
        try {
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            throwable.printStackTrace(pw)
            val stackTrace = sw.toString()
            Log.e("CRASH", "=== CRASH DETECTED ===")
            Log.e("CRASH", stackTrace)
            val crashFile = File(context.filesDir, "crash_${System.currentTimeMillis()}.log")
            crashFile.writeText(stackTrace)
            defaultHandler?.uncaughtException(thread, throwable)
        } catch (e: Exception) {
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}