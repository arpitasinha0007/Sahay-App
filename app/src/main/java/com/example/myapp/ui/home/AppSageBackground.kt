package com.example.myapp.ui.home
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
// UI & Graphics
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Foundation & Layouts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState

// Material Design 3
// If you use Videocam from the previous snippet:
// import androidx.compose.material.icons.rounded.Videocam

// Animation
import androidx.compose.animation.*
import androidx.compose.animation.core.*

// Runtime & Coroutines
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.EaseInOutQuart
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.myapp.R // Ensure this matches your package
import androidx.compose.foundation.lazy.grid.GridCells
// Material 3 Components
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text

// Animations and State
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutBack
import androidx.compose.runtime.getValue
import com.example.myapp.ui.views.QuestionnaireResponse

// --- SHARED DATA & COLORS ---
val AppSageBackground = Color(0xFFA6BC9E)
val CardCream = Color(0xFFFEFDF7)
val InputGreen = Color(0xFFE9F2E8)
val ButtonNextGreen = Color(0xFFC4D5C0)
val TextDark = Color(0xFF4A4A4A)
val TextWhite = Color(0xFFFFFFFF)

//val Gad7Options = listOf(
//    "Not at all" to 0,
//    "Several days" to 1,
//    "More than half the days" to 2,
//    "Nearly every day" to 3
//)

val Gad7Options = listOf(
    Triple("Not at all", 0, R.drawable.clip1),
    Triple("Several days", 1, R.drawable.clip2),
    Triple("More than half the days", 2, R.drawable.clip3),
    Triple("Nearly every day", 3, R.drawable.clip4)
)

data class QuestionnaireQuestion(
    val id: Int,
    val text: String,
    val options: List<String>
)

data class GadQuestion(val text: String)

val gad7Questions = listOf(
    GadQuestion("Feeling nervous, anxious, or on edge"),
    GadQuestion("Not being able to stop or control worrying"),
    GadQuestion("Worrying too much about different things"),
    GadQuestion("Trouble relaxing"),
    GadQuestion("Being so restless that it is hard to sit still"),
    GadQuestion("Becoming easily annoyed or irritable"),
    GadQuestion("Feeling afraid as if something awful might happen")
)

@Composable
fun EncouragementScreen(
    message: String,
    subMessage: String,
    onContinue: () -> Unit
) {
    // Animation state for the bouncing icon
    val infiniteTransition = rememberInfiniteTransition(label = "bounce")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ButtonNextGreen) // Full screen Green background
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Bouncing Icon/Mascot
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale) // Apply the bounce
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {


            Image(
                painter = painterResource(R.drawable.female1),
                contentDescription = null,
                modifier = Modifier.size(114.dp)
            )
//            Icon(
//                imageVector = Icons.Rounded.Star, // Replace with a cute Mascot/Lottie
//                contentDescription = null,
//                tint = Color(0xFFFFC107), // Gold star
//                modifier = Modifier.size(64.dp)
//            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Encouraging Text
        Text(
            text = message, // e.g., "Hurray!"
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = subMessage, // e.g., "We are here to help you."
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.9f),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Continue Button
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = ButtonNextGreen
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Text(
                text = "CONTINUE",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextDark,
                letterSpacing = 1.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MoodCheckInFlow(onFlowComplete: (Int, Map<Int, QuestionnaireResponse>) -> Unit, onExit: () -> Unit) {
    val totalPages = gad7Questions.size + 1
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val scope = rememberCoroutineScope()
    val answers = remember { mutableStateMapOf<Int, Int>() }



    var currentQuestionIndex by remember { mutableStateOf(0) }
    val responses = remember { mutableStateMapOf<Int, QuestionnaireResponse>() }



    val gad7QuestionsWithID = remember {
        listOf(
            QuestionnaireQuestion(
                id = 1,
                text = "Feeling nervous, anxious, or on edge",
                options = listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
            ),
            QuestionnaireQuestion(
                id = 2,
                text = "Not being able to stop or control worrying",
                options = listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
            ),
            QuestionnaireQuestion(
                id = 3,
                text = "Worrying too much about different things",
                options = listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
            ),
            QuestionnaireQuestion(
                id = 4,
                text = "Trouble relaxing",
                options = listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
            ),
            QuestionnaireQuestion(
                id = 5,
                text = "Being so restless that it's hard to sit still",
                options = listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
            ),
            QuestionnaireQuestion(
                id = 6,
                text = "Becoming easily annoyed or irritable",
                options = listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
            ),
            QuestionnaireQuestion(
                id = 7,
                text = "Feeling afraid as if something awful might happen",
                options = listOf("Not at all", "Several days", "More than half the days", "Nearly every day")
            )
        )
    }



    // --- INTERMISSION STATE ---
    var showIntermission by remember { mutableStateOf(false) }
    var intermissionData by remember { mutableStateOf("Great Job!" to "Keep going!") }

    // Define where you want the "Jolly" screens to appear (after Question Index X)
    // 2 = after 3rd question, 5 = after 6th question
    val milestones = mapOf(
        2 to ("Doing Great!" to "We are here to support you."),
        5 to ("Almost There!" to "You're taking great care of yourself.")
    )

    // Helper to handle navigation logic
    fun advancePage(currentPage: Int) {
        val questionIndex = currentPage - 1 // Because page 0 is Intro

        // 1. Check if we hit a milestone
        if (milestones.containsKey(questionIndex)) {
            intermissionData = milestones[questionIndex]!!
            showIntermission = true
            // We do NOT scroll yet. We wait for the user to click "Continue" on the Jolly screen.
        }
        // 2. Normal Navigation
        else {
            scope.launch {
                pagerState.animateScrollToPage(
                    currentPage + 1,
                    animationSpec = tween(durationMillis = 500, easing = EaseInOutQuart)
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. THE MAIN PAGER (Background Layer)
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = false // Prevent manual swiping
        ) { page ->
            if (page == 0) {
                MoodCheckInScreen(
                    onMoveToQuestions = {
                        scope.launch { pagerState.animateScrollToPage(1) }
                    },
                    onSkip = onExit
                )
            } else {
                val questionIndex = page - 1

                val currentQuestion = gad7QuestionsWithID[questionIndex]

                GadQuestionScreen(
                    question = gad7Questions[questionIndex].text,
                    currentSelection = answers[questionIndex],
                    isLast = page == totalPages - 1,
                    onOptionSelected = { score ->
                        answers[questionIndex] = score
                        responses[currentQuestion.id] = QuestionnaireResponse(
                            selectedOption = score,  // The score is the option index (0-3)
                            score = score,
                            timestamp = System.currentTimeMillis()
                        )

                        Log.d("MoodCheckIn", "Question ${currentQuestion.id}: option=$score, timestamp=${System.currentTimeMillis()}")


                        // Wait a tiny bit so the user sees their selection, then process
                        scope.launch {
                            delay(250) // Optional short delay for UX
                            if (page == totalPages - 1) {
                                val totalScore = answers.values.sum()
                                // In MoodCheckInFlow, before onFlowComplete:
                                Log.d("SCORE_DEBUG", "answers map: $answers")
                                Log.d("SCORE_DEBUG", "totalScore: $totalScore")
                                Log.d("SCORE_DEBUG", "responses size: ${responses.size}")
                                onFlowComplete(totalScore,responses.toMap())
                            } else {

                                advancePage(page)
                            }
                        }
                    },
                    // Manual "Next" button click (if optional button is used)
                    onNext = {
                        if (page == totalPages - 1) {
                            val totalScore = answers.values.sum()
                            onFlowComplete(totalScore,responses.toMap())
                        } else {
                            advancePage(page)
                        }
                    },
                    onBack = {
                        scope.launch { pagerState.animateScrollToPage(page - 1) }
                    }
                )
            }
        }

        // 2. THE JOLLY INTERMISSION LAYER (Overlay)
        // This slides up over the pager when triggered
        AnimatedVisibility(
            visible = showIntermission,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(), // Slide up from bottom
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(), // Slide down
            modifier = Modifier.align(Alignment.Center)
        ) {
            EncouragementScreen(
                message = intermissionData.first,
                subMessage = intermissionData.second,
                onContinue = {
                    // Hide the overlay
                    showIntermission = false
                    // Resume scrolling the pager behind the scenes
                    scope.launch {
                        pagerState.animateScrollToPage(
                            pagerState.currentPage + 1,
                            animationSpec = tween(durationMillis = 600, easing = EaseInOutBack)
                        )
                    }
                }
            )
        }
    }
}

// --- SCREEN 1: EMOJI INTRO ---
@Composable
fun MoodCheckInScreen(onMoveToQuestions: () -> Unit, onSkip: () -> Unit) {
    var selectedMood by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppSageBackground)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Text("How are you feeling\nright now?", color = TextWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardCream),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Select the emoji that best describes your mood:", color = TextDark)
                Spacer(modifier = Modifier.height(20.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MoodEmojiItem("😊", "Happy", selectedMood == "Happy") { selectedMood = "Happy" }
                    MoodEmojiItem("🧘", "Calm", selectedMood == "Calm") { selectedMood = "Calm" }
                    MoodEmojiItem("😟", "Anxious", selectedMood == "Anxious") { selectedMood = "Anxious" }
                    MoodEmojiItem("😰", "Stressed", selectedMood == "Stressed") { selectedMood = "Stressed" }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = note,
            onValueChange = { note = it },
            placeholder = { Text("Add a note...") },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = InputGreen,
                unfocusedContainerColor = InputGreen,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onSkip,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Skip", color = TextDark)
            }
            Button(
                onClick = onMoveToQuestions,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonNextGreen),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Start", color = TextDark)
            }
        }
        Spacer(modifier = Modifier.weight(1f))

        // Placeholder Illustration
        Box(
            modifier = Modifier.fillMaxWidth().height(290.dp).clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Replace with Image(painterResource(R.drawable.your_image)...)
            Image(
                painter = painterResource(R.drawable.female),
                contentDescription = null,
                modifier = Modifier.size(280.dp)
            )
        }
    }
}

// --- SCREEN 2: GAD QUESTIONS ---
@Composable
fun GadQuestionScreen(
    question: String,
    currentSelection: Int?,
    isLast: Boolean,
    onOptionSelected: (Int) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(AppSageBackground).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
//
//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp, horizontal = 16.dp),
//            colors = CardDefaults.cardColors(
//                // A beautiful, soft Sage Green
//                containerColor = Color(0xFF9CAF88)
//            ),
//            shape = RoundedCornerShape(24.dp), // Extra rounded for the aesthetic look
//            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
//        ) {
//            Row(
//                modifier = Modifier
//                    .padding(20.dp)
//                    .fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Camera Icon Container
//                Box(
//                    modifier = Modifier
//                        .size(48.dp)
//                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        imageVector = Icons.Rounded.Videocam,
//                        contentDescription = "Camera",
//                        tint = Color.White,
//                        modifier = Modifier.size(26.dp)
//                    )
//                }
//
//                Spacer(modifier = Modifier.width(16.dp))
//
//                // Text Information
//                Column(modifier = Modifier.weight(1f)) {
//                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        // Small Red Pulse Dot
//                        Box(
//                            modifier = Modifier
//                                .size(8.dp)
//                                .background(Color(0xFFE57373), CircleShape)
//                        )
//                        Spacer(modifier = Modifier.width(6.dp))
//                        Text(
//                            text = "RECORDING",
//                            color = Color.White.copy(alpha = 0.9f),
//                            fontSize = 10.sp,
//                            fontWeight = FontWeight.ExtraBold,
//                            letterSpacing = 1.2.sp
//                        )
//                    }
//                    Text(
//                        text = "00:12:45",
//                        color = Color.White,
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                }
//
//                // High-end "Glass" Badge
//                Surface(
//                    color = Color.White.copy(alpha = 0.15f),
//                    shape = RoundedCornerShape(12.dp)
//                ) {
//                    Text(
//                        text = "4K",
//                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
//                        color = Color.White,
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//        }



//        Card(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 6.dp)
//                .clickable { /* Handle click later */ },
//            colors = CardDefaults.cardColors(
//                // Hardcoded to your "Green" recording state for now
//                containerColor = Color(0xFF2E7D32) // Replace with ButtonNextGreen
//            ),
//            shape = RoundedCornerShape(16.dp)
//        ) {
//            Row(
//                modifier = Modifier
//                    .padding(16.dp)
//                    .fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                // Red Recording Dot
//                Box(
//                    modifier = Modifier
//                        .size(10.dp)
//                        .background(Color.Red, shape = CircleShape)
//                )
//
//                Spacer(modifier = Modifier.width(12.dp))
//
//                // Recording Text
//                Text(
//                    text = "Recording in Progress",
//                    color = Color.White,
//                    fontWeight = FontWeight.Bold
//                )
//            }
//        }

        Text("Over the last 2 weeks...", color = TextWhite.copy(alpha = 0.8f), fontSize = 14.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.height(80.dp), contentAlignment = Alignment.Center) {
            Text(question, color = TextWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        Spacer(modifier = Modifier.height(24.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(Gad7Options) { (label, value, iconRes) ->
                val isSelected = currentSelection == value

                // Dynamic styling
                val backgroundColor by animateColorAsState(if (isSelected) ButtonNextGreen else CardCream)
                val textColor = if (isSelected) Color.White else TextDark
                val borderColor = if (isSelected) ButtonNextGreen.copy(alpha = 0.5f) else Color.Transparent

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f) // Makes them perfectly square
                        .clickable { onOptionSelected(value) }
                        .border(2.dp, borderColor, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = backgroundColor),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(56.dp) // Slightly smaller for better balance
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = label,
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onBack,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text("Back", color = TextDark)
            }

            if (isLast) {
                Button(
                    onClick = onNext,
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonNextGreen),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("See Results", color = TextDark)
                }
            }else{
                Button(
                    onClick = onNext,
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonNextGreen),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Next", color = TextDark)
                }

            }
        }

    }
}

// --- HELPERS ---
@Composable
fun MoodEmojiItem(emoji: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(modifier = Modifier.size(50.dp).background(if (isSelected) Color.White.copy(alpha = 0.4f) else Color.Transparent, CircleShape), contentAlignment = Alignment.Center) {
            Text(text = emoji, fontSize = 24.sp)
        }
        Text(text = label, fontSize = 12.sp, color = TextDark)
    }
}