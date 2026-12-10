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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ChessLesson
import com.example.data.ChessPuzzle
import com.example.data.DailyScenario
import com.example.data.LevelGateMatch
import com.example.data.firebase.BoardThemeOption
import com.example.data.firebase.ChessRepository
import com.example.ui.ChessQuestViewModel
import com.example.ui.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.learn.LearnScreen
import com.example.ui.learn.LessonPlayerScreen
import com.example.ui.learn.PieceGuideScreen
import com.example.ui.play.GateAiMatchScreen
import com.example.ui.play.PlayAiScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.puzzles.DailyChallengeScreen
import com.example.ui.puzzles.PuzzleSolveScreen
import com.example.ui.puzzles.PuzzlesScreen
import com.example.ui.theme.ChessQuestTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChessQuestTheme {
                AppContent()
            }
        }
    }
}

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LEARN("Learn", Icons.Rounded.School, Icons.Outlined.School),
    PUZZLES("Puzzles", Icons.Rounded.Extension, Icons.Outlined.Extension),
    PLAY("Play AI", Icons.Rounded.SmartToy, Icons.Outlined.SmartToy),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            ChessQuestShell(
                currentUserId = user.uid,
                displayName = user.displayName
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChessQuestShell(
    currentUserId: String,
    displayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ChessQuestViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ChessQuestViewModel(
                    repository = ChessRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val lessonProgressState by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val puzzleProgressState by viewModel.puzzleProgressState.collectAsStateWithLifecycle()
    val matchHistoryState by viewModel.matchHistoryState.collectAsStateWithLifecycle()
    val dailyCompletionsState by viewModel.dailyCompletionsState.collectAsStateWithLifecycle()
    val gateProgressState by viewModel.gateProgressState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val lessonProgress = (lessonProgressState as? UiState.Success)?.data ?: emptyMap()
    val puzzleProgress = (puzzleProgressState as? UiState.Success)?.data ?: emptyMap()
    val matchHistory = (matchHistoryState as? UiState.Success)?.data ?: emptyList()
    val dailyCompletions = (dailyCompletionsState as? UiState.Success)?.data ?: emptyMap()
    val gateProgress = (gateProgressState as? UiState.Success)?.data ?: emptyMap()

    val boardTheme = profile?.resolvedBoardTheme() ?: BoardThemeOption.WOOD
    val showHints = profile?.soundHintsEnabled ?: true

    var currentTab by remember { mutableStateOf(MainTab.LEARN) }
    var activeLesson by remember { mutableStateOf<ChessLesson?>(null) }
    var activePuzzle by remember { mutableStateOf<ChessPuzzle?>(null) }
    var activeDaily by remember { mutableStateOf<Pair<DailyScenario, String>?>(null) }
    var activeGateMatch by remember { mutableStateOf<LevelGateMatch?>(null) }
    var showPieceGuide by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    // Full-screen interactive sub-flows (all implement BackHandler internally)
    when {
        showPieceGuide -> {
            PieceGuideScreen(
                boardTheme = boardTheme,
                onBack = { showPieceGuide = false }
            )
            return
        }
        activeDaily != null -> {
            val (scenario, dateKey) = activeDaily!!
            DailyChallengeScreen(
                scenario = scenario,
                dateKey = dateKey,
                boardTheme = boardTheme,
                showLegalMoveHints = showHints,
                onDailySolved = { stars ->
                    viewModel.saveDailyCompletion(
                        dateKey = dateKey,
                        scenarioId = scenario.id,
                        level = scenario.level,
                        movesRequired = scenario.movesRequired,
                        stars = stars,
                        xpReward = scenario.xpReward
                    )
                },
                onBack = { activeDaily = null }
            )
            return
        }
        activeGateMatch != null -> {
            val gate = activeGateMatch!!
            GateAiMatchScreen(
                gateMatch = gate,
                boardTheme = boardTheme,
                showLegalMoveHints = showHints,
                onGatePassed = { passedGate ->
                    viewModel.saveGatePass(
                        gateId = passedGate.gateId,
                        level = passedGate.level,
                        botId = passedGate.botId,
                        xpReward = passedGate.xpReward
                    )
                },
                onMatchFinished = { bot, color, outcome, moves, xp ->
                    viewModel.recordMatchResult(bot, color, outcome, moves, xp)
                },
                onBack = { activeGateMatch = null }
            )
            return
        }
        activeLesson != null -> {
            val lesson = activeLesson!!
            LessonPlayerScreen(
                lesson = lesson,
                boardTheme = boardTheme,
                showLegalMoveHints = showHints,
                onLessonCompleted = { stars, attempts ->
                    viewModel.saveLessonCompletion(lesson.id, stars, attempts, lesson.xpReward)
                },
                onBack = { activeLesson = null }
            )
            return
        }
        activePuzzle != null -> {
            val puzzle = activePuzzle!!
            PuzzleSolveScreen(
                puzzle = puzzle,
                boardTheme = boardTheme,
                showLegalMoveHints = showHints,
                onPuzzleSolved = { pId, stars, attempts, xp ->
                    viewModel.savePuzzleCompletion(pId, stars, attempts, xp)
                },
                onSelectPuzzle = { next -> activePuzzle = next },
                onBack = { activePuzzle = null }
            )
            return
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (currentTab) {
                                MainTab.LEARN -> "ChessQuest Academy"
                                MainTab.PUZZLES -> "Tactical Puzzles"
                                MainTab.PLAY -> "Play vs. AI"
                                MainTab.PROFILE -> "Player Profile"
                            },
                            style = MaterialTheme.typography.headlineSmall
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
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
                if (useRail) {
                    NavigationRail {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        MainTab.LEARN -> LearnScreen(
                            profile = profile,
                            lessonProgress = lessonProgress,
                            dailyCompletions = dailyCompletions,
                            gateProgress = gateProgress,
                            onOpenPieceGuide = { showPieceGuide = true },
                            onOpenLesson = { lesson -> activeLesson = lesson },
                            onOpenDailyChallenge = { scenario, dateKey -> activeDaily = scenario to dateKey },
                            onOpenGateMatch = { gate -> activeGateMatch = gate },
                            onShowLockedMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        MainTab.PUZZLES -> PuzzlesScreen(
                            puzzleProgress = puzzleProgress,
                            lessonProgress = lessonProgress,
                            gateProgress = gateProgress,
                            dailyCompletions = dailyCompletions,
                            onOpenPuzzle = { puzzle -> activePuzzle = puzzle },
                            onOpenDailyChallenge = { scenario, dateKey -> activeDaily = scenario to dateKey },
                            onShowLockedMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        MainTab.PLAY -> PlayAiScreen(
                            boardTheme = boardTheme,
                            showLegalMoveHints = showHints,
                            onMatchFinished = { bot, color, outcome, moves, xp ->
                                viewModel.recordMatchResult(bot, color, outcome, moves, xp)
                            }
                        )
                        MainTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            lessonProgress = lessonProgress,
                            puzzleProgress = puzzleProgress,
                            matchHistory = matchHistory,
                            onSelectBoardTheme = { viewModel.updateBoardTheme(it) },
                            onToggleHints = { viewModel.updateSoundHints(it) },
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
