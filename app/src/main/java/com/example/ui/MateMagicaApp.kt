package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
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
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.auth.signOutUser
import com.example.data.LOCAL_OFFLINE_USER_ID
import com.example.data.MateMagicaRepository
import com.example.data.local.MateMagicaDatabase
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesManager
import com.example.model.ActivityType
import com.example.model.MathCurriculum
import com.example.model.MathTopicId
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.ColoredOuterBackground
import com.example.ui.components.KeycapOutlinedButton
import com.example.ui.components.WhitePageFrame
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MiniGamesScreen
import com.example.ui.screens.ParentReportScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.StudentOnboardingScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.screens.WorksheetsScreen
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MateMagicaTheme
import com.example.ui.viewmodel.MateMagicaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination("home", R.string.nav_home, Icons.Rounded.Explore),
    TopLevelDestination("games", R.string.nav_games, Icons.Rounded.SportsEsports),
    TopLevelDestination("dashboard", R.string.nav_dashboard, Icons.Rounded.BarChart),
    TopLevelDestination("parents", R.string.nav_parents, Icons.Rounded.FamilyRestroom)
)

@Composable
fun MateMagicaApp() {
    val context = LocalContext.current
    val prefsManager = remember(context) { UserPreferencesManager(context) }
    val appPrefs by prefsManager.preferencesFlow.collectAsStateWithLifecycle(initialValue = AppPreferences())

    MateMagicaTheme(
        themePreference = appPrefs.themePreference,
        largeText = appPrefs.largeText
    ) {
        var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

        DisposableEffect(Unit) {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            Firebase.auth.addAuthStateListener(listener)
            onDispose { Firebase.auth.removeAuthStateListener(listener) }
        }

        ColoredOuterBackground {
            val effectiveUserId = currentUser?.uid ?: LOCAL_OFFLINE_USER_ID
            val googleEmail = currentUser?.email
            androidx.compose.runtime.key(effectiveUserId) {
                AuthenticatedMateMagicaShell(
                    currentUserId = effectiveUserId,
                    googleAccountEmail = googleEmail,
                    onGoogleAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedMateMagicaShell(
    currentUserId: String,
    googleAccountEmail: String?,
    onGoogleAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: MateMagicaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val dao = MateMagicaDatabase.getInstance(app).dao()
                val prefs = UserPreferencesManager(app)
                val repo = MateMagicaRepository(app, dao, db, prefs)
                MateMagicaViewModel(repo, prefs, currentUserId, googleAccountEmail)
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    if (!uiState.isInitialReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            WhitePageFrame(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Preparazione di MateMagica...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        return
    }

    if (uiState.students.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            WhitePageFrame(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
            ) {
                StudentOnboardingScreen(
                    onCreateStudent = { name, grade, avatarId ->
                        viewModel.addStudent(name, grade, avatarId)
                    }
                )
            }
        }
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"
    val showNavigationChrome = topLevelDestinations.any { it.route == currentRoute }
    val isDark = LocalIsDarkTheme.current
    val chromeSurfaceColor = if (isDark) MaterialTheme.colorScheme.surface else Color.White

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp
        val gridColumns = when {
            maxWidth >= 900.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 1
        }

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (!isWideScreen && showNavigationChrome) {
                    NavigationBar(
                        containerColor = chromeSurfaceColor,
                        tonalElevation = 0.dp
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = currentRoute == dest.route,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (isWideScreen && showNavigationChrome) {
                    NavigationRail(
                        containerColor = chromeSurfaceColor,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        Spacer(Modifier.weight(0.2f))
                        topLevelDestinations.forEach { dest ->
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = currentRoute == dest.route,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = label) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .then(if (!showNavigationChrome) Modifier.navigationBarsPadding() else Modifier),
                    contentAlignment = Alignment.TopCenter
                ) {
                    WhitePageFrame(
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .fillMaxSize()
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.fillMaxSize()
                        ) {
                        composable("home") {
                            HomeScreen(
                                uiState = uiState,
                                columnsCount = gridColumns,
                                onTopicClick = { topicId ->
                                    navController.navigate("topic/${topicId.id}")
                                },
                                onOpenWorksheets = {
                                    navController.navigate("worksheets")
                                }
                            )
                        }

                        composable("worksheets") {
                            WorksheetsScreen(
                                studentName = uiState.activeStudent?.name,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("games") {
                            MiniGamesScreen(
                                onGameFinished = { topicId, title, correct, total, sec ->
                                    viewModel.recordActivity(
                                        topicId = topicId,
                                        activityType = ActivityType.GAME,
                                        title = title,
                                        correctCount = correct,
                                        totalCount = total,
                                        durationSeconds = sec
                                    )
                                }
                            )
                        }

                        composable("rewards") {
                            RewardsScreen(
                                uiState = uiState,
                                columnsCount = gridColumns,
                                onBack = { navController.popBackStack() },
                                onBuySticker = { stickerId, cost ->
                                    viewModel.buySticker(stickerId, cost)
                                }
                            )
                        }

                        composable("dashboard") {
                            DashboardScreen(
                                uiState = uiState,
                                onSelectStudent = { viewModel.selectStudent(it) },
                                onOpenRewards = { navController.navigate("rewards") }
                            )
                        }

                        composable("parents") {
                            ParentReportScreen(
                                uiState = uiState,
                                syncState = syncState,
                                buildReport = { days -> viewModel.buildParentReport(days) },
                                onSelectStudent = { viewModel.selectStudent(it) },
                                onAddStudent = { name, grade, avatarId ->
                                    viewModel.addStudent(name, grade, avatarId)
                                },
                                onUpdateStudent = { studentId, name, grade, avatarId ->
                                    viewModel.updateStudent(studentId, name, grade, avatarId)
                                },
                                onDeleteStudent = { studentId, studentName ->
                                    viewModel.deleteStudent(studentId, studentName)
                                },
                                onSyncNow = { viewModel.triggerCloudSync() },
                                onThemeChange = { viewModel.setThemePreference(it) },
                                onLargeTextChange = { viewModel.setLargeText(it) },
                                onGoogleBackupLinked = onGoogleAuthSuccess,
                                onSignOut = {
                                    viewModel.prepareSignOut {
                                        signOutUser(CredentialManager.create(context), scope)
                                    }
                                }
                            )
                        }

                        composable(
                            route = "topic/{topicId}",
                            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                        ) { entry ->
                            val raw = entry.arguments?.getString("topicId") ?: MathTopicId.ADDITION.id
                            val topicId = MathTopicId.fromId(raw)
                            val topic = MathCurriculum.topicById(topicId)
                            TopicDetailScreen(
                                topicId = topicId,
                                onBack = { navController.popBackStack() },
                                onLessonCompleted = {
                                    viewModel.recordActivity(
                                        topicId = topicId,
                                        activityType = ActivityType.LESSON,
                                        title = "Lezione: ${topic.title}",
                                        correctCount = 1,
                                        totalCount = 1,
                                        durationSeconds = 90
                                    )
                                },
                                onStartTest = { id ->
                                    navController.navigate("quiz/${id.id}")
                                },
                                onOpenGames = {
                                    navController.navigate("games") {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(
                            route = "quiz/{topicId}",
                            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                        ) { entry ->
                            val raw = entry.arguments?.getString("topicId") ?: MathTopicId.ADDITION.id
                            val topicId = MathTopicId.fromId(raw)
                            val topic = MathCurriculum.topicById(topicId)
                            QuizScreen(
                                topicId = topicId,
                                onBack = { navController.popBackStack() },
                                onQuizFinished = { correct, total, durationSec, onBadges ->
                                    viewModel.recordActivity(
                                        topicId = topicId,
                                        activityType = ActivityType.TEST,
                                        title = "Test: ${topic.title}",
                                        correctCount = correct,
                                        totalCount = total,
                                        durationSeconds = durationSec,
                                        onCompleted = onBadges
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
}
