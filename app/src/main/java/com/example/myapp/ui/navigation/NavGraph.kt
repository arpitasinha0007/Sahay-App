package com.example.myapp.ui.navigation

import com.example.myapp.ui.home.RegisterScreen
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapp.ui.home.*
import com.example.myapp.ui.views.*

// ✅ Routes defined in a single place
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Assessment : Screen("assessment")
    object Results : Screen("results/{score}/{anxietyScore}")
    object SimpleResults : Screen("results_simple/{score}")
    object Consent : Screen("consent")
    object Login : Screen("login")
    object Register : Screen("register")
    object AssessmentList : Screen("assessment_list")
    object Relax : Screen("relax")
    object Profile : Screen("profile")
    object Grounding : Screen("grounding")
    object MoodFlow : Screen("mood_flow")
    object Mood : Screen("mood")
    object Menu : Screen("menu_screen")
    object Water : Screen("water_intake_screen")
    object Sleep : Screen("sleep_quality_screen")
    // NEW ROUTES
    object Breathing : Screen("breathing")
    object Sounds : Screen("sounds")
    object Journal : Screen("journal")
    object JournalEntry : Screen("journal_entry/{entryId?}") {
        fun withEntryId(entryId: String = "new") = "journal_entry/$entryId"
    }

    fun withArgs(vararg args: Any): String {
        return when (this) {
            Results -> "results/${args[0]}/${args[1]}"
            SimpleResults -> "results_simple/${args[0]}"
            JournalEntry -> if (args.isNotEmpty()) "journal_entry/${args[0]}" else "journal_entry/new"
            else -> route
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalmNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val userPreferences = UserPreferences(LocalContext.current)
    val userData by userPreferences.userData.collectAsState(
        initial = UserData(false, "", "", "", age = 0, id = "", TOKEN = "")
    )

    // Store assessment data to pass between screens
    val assessmentDataState = remember { mutableStateOf<AssessmentData?>(null) }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        /* ---------------- HOME ---------------- */
        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                onToQuestion = {
                    if (userData.isLoggedIn) {
                        navController.navigate(Screen.Consent.route)
                    } else {
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "redirect_after_login",
                            Screen.Consent.route
                        )
                        navController.navigate(Screen.Login.route)
                    }
                },
                onStartCheckIn = {
                    if (userData.isLoggedIn) {
                        navController.navigate(Screen.Consent.route)
                    } else {
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "redirect_after_login",
                            Screen.Consent.route
                        )
                        navController.navigate(Screen.Login.route)
                    }
                },
                onNavigateToGround = { navController.navigate(Screen.Grounding.route) },
                onNavigateToRelax = { navController.navigate(Screen.Relax.route) },
                onNavigateToWater = { navController.navigate(Screen.Water.route) },
                onProfileClick = {
                    if (userData.isLoggedIn) {
                        navController.navigate(Screen.Profile.route)
                    } else {
                        navController.navigate(Screen.Login.route)
                    }
                },
                onNavigateToMenu = { navController.navigate(Screen.Menu.route) }
            )
        }

        /* ---------------- CONSENT ---------------- */
        composable(Screen.Consent.route) {
            ConsentScreen(
                onAccept = {
                    navController.navigate(Screen.Assessment.route) {
                        popUpTo(Screen.Consent.route) { inclusive = true }
                    }
                },
                onDecline = {
                    navController.popBackStack()
                }
            )
        }

        /* ---------------- ASSESSMENT (PROCTORED) ---------------- */
        composable(Screen.Assessment.route) {
            val viewModel: AssessmentViewModel = viewModel()
            ProctoredAssessmentScreen(
                onAssessmentComplete = { score, anxietyScore, assessmentData ->  // 👈 FIXED: Added 3rd parameter
                    // Store assessment data
                    assessmentDataState.value = assessmentData
                    // Navigate to results with scores
                    navController.navigate(Screen.Results.withArgs(score, anxietyScore)) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                },
                onExit = { navController.popBackStack() },
                viewModel = viewModel,
            )
        }

        /* ---------------- RESULTS (with assessment data) ---------------- */
        composable(
            route = Screen.Results.route,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType },
                navArgument("anxietyScore") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val anxietyScore = backStackEntry.arguments?.getInt("anxietyScore") ?: 0

            val context = LocalContext.current
            val resultViewModel: QuizResultViewModel = viewModel(
                factory = QuizResultViewModelFactory(context.applicationContext)
            )

            LaunchedEffect(score, anxietyScore) {
                resultViewModel.setResults(
                    prediction = when {
                        anxietyScore >= 15 -> "High Anxiety"
                        anxietyScore >= 10 -> "Moderate Anxiety"
                        anxietyScore >= 5 -> "Mild Anxiety"
                        else -> "Minimal Anxiety"
                    },
                    score = score,
                    confidence = (anxietyScore * 100 / 21).coerceIn(0, 100)
                )
            }

            ResultsScreen(
                score = score,
                gad7Score = anxietyScore,
                assessmentData = assessmentDataState.value,
                onFinish = {
                    assessmentDataState.value = null
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                userPreferences = UserPreferences(LocalContext.current)
            )
        }

        /* ---------------- LOGIN ---------------- */
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    val redirectTo = navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("redirect_after_login")

                    if (redirectTo != null) {
                        navController.previousBackStackEntry?.savedStateHandle?.remove<String>("redirect_after_login")
                        navController.navigate(redirectTo) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Profile.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    val redirectTo = navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("redirect_after_login")
                    if (redirectTo != null) {
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "redirect_after_register",
                            redirectTo
                        )
                    }
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        /* ---------------- REGISTER ---------------- */
        composable(Screen.Register.route) {
            RegisterScreen(
                userPreferences = UserPreferences(LocalContext.current),
                onSuccess = {
                    val redirectTo = navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("redirect_after_register")

                    if (redirectTo != null) {
                        navController.previousBackStackEntry?.savedStateHandle?.remove<String>("redirect_after_register")
                        navController.navigate(redirectTo) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Profile.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                },
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        /* ---------------- PROFILE ---------------- */
        composable(Screen.Profile.route) {
            ProfileScreen(
                userPreferences = UserPreferences(LocalContext.current),
                viewModel = authViewModel,
                navController = navController,
                onLoginClick = {
                    navController.navigate(Screen.Login.route)
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                },
                onBack = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        /* ---------------- ASSESSMENT LIST ---------------- */
        composable(Screen.AssessmentList.route) {
            if (userData.isLoggedIn) {
                AssessmentListScreen(
                    viewModel = authViewModel,
                    navController = navController
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.AssessmentList.route) { inclusive = true }
                    }
                }
            }
        }

        /* ---------------- MOOD CHECK-IN FLOW (GAD-7) ---------------- */
        composable(Screen.MoodFlow.route) {
            MoodCheckInFlow(
                onFlowComplete = { score, responses ->
                    navController.navigate(Screen.SimpleResults.withArgs(score)) {
                        popUpTo(Screen.MoodFlow.route) { inclusive = true }
                    }
                },
                onExit = {
                    navController.popBackStack()
                }
            )
        }

        /* ---------------- SIMPLE RESULTS (mood-only) ---------------- */
        composable(
            route = Screen.SimpleResults.route,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0

            ResultsScreen(
                score = score,
                gad7Score = score,
                assessmentData = null,
                onFinish = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                userPreferences = UserPreferences(LocalContext.current)
            )
        }

        /* ---------------- GROUNDING ---------------- */
        composable(Screen.Grounding.route) {
            GroundingScreen(
                onBack = { navController.popBackStack() }
            )
        }

        /* ---------------- RELAX ---------------- */
        composable(Screen.Relax.route) {
            RelaxScreen(
                onBack = { navController.popBackStack() }
            )
        }

        /* ---------------- BREATHING EXERCISES ---------------- */
        composable(Screen.Breathing.route) {
            // You need to create these screens or comment them out if they don't exist yet
            // For now, let's navigate back to menu
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }

        /* ---------------- CALMING SOUNDS ---------------- */
        composable(Screen.Sounds.route) {
            // You need to create these screens or comment them out if they don't exist yet
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }

        /* ---------------- JOURNAL LIST ---------------- */
        composable(Screen.Journal.route) {
            // You need to create these screens or comment them out if they don't exist yet
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }

        /* ---------------- JOURNAL ENTRY (CREATE/EDIT) ---------------- */
        composable(
            route = Screen.JournalEntry.route,
            arguments = listOf(
                navArgument("entryId") {
                    type = NavType.StringType
                    defaultValue = "new"
                }
            )
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getString("entryId") ?: "new"
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }

        /* ---------------- MENU (Wellness Hub) - FIXED with updated callbacks ---------------- */
        composable(Screen.Menu.route) {
            MenuScreen(
                onClose = { navController.popBackStack() },
                onNavigateToWater = {
                    navController.navigate(Screen.Water.route)
                },
                onNavigateToSleep = {
                    navController.navigate(Screen.Sleep.route)
                },
                onNavigateToMood = {
                    navController.navigate(Screen.Mood.route)
                },
                onAccept = {
                    if (userData.isLoggedIn) {
                        navController.navigate(Screen.Assessment.route)
                    } else {
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "redirect_after_login",
                            Screen.Assessment.route
                        )
                        navController.navigate(Screen.Login.route)
                    }
                },
                onNavigateToBreathing = {
                    navController.navigate(Screen.Breathing.route)
                },
                onNavigateToSounds = {
                    navController.navigate(Screen.Sounds.route)
                },
                onNavigateToJournal = {
                    navController.navigate(Screen.Journal.route)
                },
                onNavigateToGrounding = {
                    navController.navigate(Screen.Grounding.route)
                }
                // REMOVED onNavigateToHistory parameter
            )
        }

        /* ---------------- WATER INTAKE ---------------- */
        composable(Screen.Water.route) {
            WaterIntakeScreen(
                onClose = { navController.popBackStack() }
            )
        }

        /* ---------------- SLEEP QUALITY ---------------- */
        composable(Screen.Sleep.route) {
            SleepQualityScreen(
                onClose = { navController.popBackStack() }
            )
        }

        /* ---------------- QUICK MOOD (Single mood selection) ---------------- */
        composable(Screen.Mood.route) {
            MoodScreen(
                onBack = { navController.popBackStack() },
                onMoodSelected = { mood ->
                    println("Selected mood: $mood")
                    navController.popBackStack()
                }
            )
        }
    }
}