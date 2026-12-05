package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.AuthScreen
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.StudyCatalog
import com.example.data.StudyRepository
import com.example.ui.BatchDetailScreen
import com.example.ui.BatchesScreen
import com.example.ui.HomeScreen
import com.example.ui.LecturePlayerScreen
import com.example.ui.NotesScreen
import com.example.ui.PlannerScreen
import com.example.ui.StudyViewModel
import com.example.ui.TestRunnerScreen
import com.example.ui.TestsScreen
import com.example.ui.UiState
import com.example.ui.theme.NextPrepTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_HOME = "home"
const val ROUTE_BATCHES = "batches"
const val ROUTE_TESTS = "tests"
const val ROUTE_NOTES = "notes"
const val ROUTE_PLANNER = "planner"
const val ROUTE_BATCH_DETAIL = "batch/{batchId}"
const val ROUTE_LECTURE_PLAYER = "lecture/{batchId}/{lectureId}"
const val ROUTE_TEST_RUNNER = "test/{testId}"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topDestinations = listOf(
    NavDestination(ROUTE_HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(ROUTE_BATCHES, R.string.nav_batches, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_batches"),
    NavDestination(ROUTE_TESTS, R.string.nav_tests, Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_tests"),
    NavDestination(ROUTE_NOTES, R.string.nav_notes, Icons.Filled.EditNote, Icons.Outlined.EditNote, "nav_notes"),
    NavDestination(ROUTE_PLANNER, R.string.nav_planner, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_planner")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NextPrepTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: "Scholar"
        key(uid) {
            MainStudyScaffold(
                currentUserId = uid,
                displayName = displayName,
                onSignOut = {
                    signOut(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
fun MainStudyScaffold(
    currentUserId: String,
    displayName: String,
    onSignOut: () -> Unit
) {
    val viewModel: StudyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudyViewModel(StudyRepository(db), currentUserId, displayName)
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val enrollmentsState by viewModel.enrollmentsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val plannerTasksState by viewModel.plannerTasksState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        val msg = feedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topDestinations.map { it.route }

    val batches = remember { viewModel.getCatalogBatches() }
    val tests = remember { viewModel.getCatalogTests() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                profileState = profileState,
                                enrollmentsState = enrollmentsState,
                                attemptsState = attemptsState,
                                batches = batches,
                                tests = tests,
                                onSelectExamGoal = viewModel::updateTargetExam,
                                onOpenBatch = { batchId -> navController.navigate("batch/$batchId") },
                                onOpenLecture = { batchId, lectureId ->
                                    navController.navigate("lecture/$batchId/$lectureId")
                                },
                                onOpenTest = { testId -> navController.navigate("test/$testId") },
                                onNavigateToTab = { route ->
                                    navController.navigate(route) {
                                        popUpTo(ROUTE_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onSignOutClick = onSignOut
                            )
                        }

                        composable(ROUTE_BATCHES) {
                            BatchesScreen(
                                batches = batches,
                                enrollmentsState = enrollmentsState,
                                onEnrollBatch = viewModel::enrollInBatch,
                                onOpenBatch = { batchId -> navController.navigate("batch/$batchId") }
                            )
                        }

                        composable(ROUTE_TESTS) {
                            TestsScreen(
                                tests = tests,
                                attemptsState = attemptsState,
                                onOpenTest = { testId -> navController.navigate("test/$testId") }
                            )
                        }

                        composable(ROUTE_NOTES) {
                            NotesScreen(
                                notesState = notesState,
                                onSaveNote = viewModel::saveStudyNote,
                                onToggleResolved = viewModel::toggleNoteResolved,
                                onDeleteNote = viewModel::deleteStudyNote
                            )
                        }

                        composable(ROUTE_PLANNER) {
                            PlannerScreen(
                                profileState = profileState,
                                tasksState = plannerTasksState,
                                onUpdateDailyGoal = viewModel::updateDailyGoal,
                                onAddTask = viewModel::addPlannerTask,
                                onToggleTask = viewModel::togglePlannerTask,
                                onDeleteTask = viewModel::deletePlannerTask
                            )
                        }

                        composable(
                            route = ROUTE_BATCH_DETAIL,
                            arguments = listOf(navArgument("batchId") { type = NavType.StringType })
                        ) { entry ->
                            val batchId = entry.arguments?.getString("batchId").orEmpty()
                            val batch = StudyCatalog.findBatch(batchId) ?: batches.first()
                            val enrollments = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
                            val enrollment = enrollments.firstOrNull { it.batchId == batch.id }
                            BatchDetailScreen(
                                batch = batch,
                                enrollment = enrollment,
                                onBack = { navController.popBackStack() },
                                onEnroll = { viewModel.enrollInBatch(batch) },
                                onOpenLecture = { lectureId ->
                                    navController.navigate("lecture/${batch.id}/$lectureId")
                                },
                                onToggleBookmark = { lectureId ->
                                    viewModel.toggleLectureBookmarked(batch, lectureId)
                                },
                                onToggleComplete = { lecture ->
                                    viewModel.toggleLectureCompleted(batch, lecture.id, lecture.durationMinutes)
                                }
                            )
                        }

                        composable(
                            route = ROUTE_LECTURE_PLAYER,
                            arguments = listOf(
                                navArgument("batchId") { type = NavType.StringType },
                                navArgument("lectureId") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val batchId = entry.arguments?.getString("batchId").orEmpty()
                            val lectureId = entry.arguments?.getString("lectureId").orEmpty()
                            val batch = StudyCatalog.findBatch(batchId) ?: batches.first()
                            val lecture = StudyCatalog.findLecture(batch.id, lectureId) ?: batch.lectures.first()
                            val enrollments = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
                            val enrollment = enrollments.firstOrNull { it.batchId == batch.id }
                            val isDone = enrollment?.completedLectureIds?.contains(lecture.id) == true
                            val isBookmarked = enrollment?.bookmarkedLectureIds?.contains(lecture.id) == true

                            LecturePlayerScreen(
                                batch = batch,
                                lecture = lecture,
                                isCompleted = isDone,
                                isBookmarked = isBookmarked,
                                onBack = { navController.popBackStack() },
                                onToggleComplete = {
                                    viewModel.toggleLectureCompleted(batch, lecture.id, lecture.durationMinutes)
                                },
                                onToggleBookmark = {
                                    viewModel.toggleLectureBookmarked(batch, lecture.id)
                                },
                                onSaveBoardNotes = {
                                    viewModel.saveLectureSummaryAsNote(
                                        batchId = batch.id,
                                        subject = lecture.subject,
                                        title = "${lecture.chapter}: Key Formulas",
                                        content = lecture.keyConcepts.joinToString("\n• ", prefix = "• ") +
                                            "\n\nTip: ${lecture.boardNotes}"
                                    )
                                },
                                onOpenRelatedTest = {
                                    val related = tests.firstOrNull { it.subject == lecture.subject } ?: tests.first()
                                    navController.navigate("test/${related.id}")
                                }
                            )
                        }

                        composable(
                            route = ROUTE_TEST_RUNNER,
                            arguments = listOf(navArgument("testId") { type = NavType.StringType })
                        ) { entry ->
                            val testId = entry.arguments?.getString("testId").orEmpty()
                            val test = StudyCatalog.findTest(testId) ?: tests.first()
                            TestRunnerScreen(
                                test = test,
                                onBack = { navController.popBackStack() },
                                onSubmitScore = { score, maxScore, correct, wrong, skipped, durationSec ->
                                    viewModel.submitTestAttempt(
                                        test = test,
                                        score = score,
                                        maxScore = maxScore,
                                        correctCount = correct,
                                        wrongCount = wrong,
                                        skippedCount = skipped,
                                        durationSeconds = durationSec
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
