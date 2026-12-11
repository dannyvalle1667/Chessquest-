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
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.TrackChanges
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.chess.PieceColor
import com.example.data.ChessLesson
import com.example.data.ChessPuzzle
import com.example.data.DailyScenario
import com.example.data.LevelGateMatch
import com.example.data.local.BoardThemeOption
import com.example.data.local.ChessDatabase
import com.example.data.local.OfflineChessRepository
import com.example.ui.ChessQuestViewModel
import com.example.ui.UiState
import com.example.ui.learn.LearnScreen
import com.example.ui.learn.LessonPlayerScreen
import com.example.ui.learn.PieceGuideScreen
import com.example.ui.play.GateAiMatchScreen
import com.example.ui.play.PlayAiScreen
import com.example.ui.play.QuickAiMatchScreen
import com.example.ui.practice.PracticePresets
import com.example.ui.practice.PracticeSandboxScreen
import com.example.ui.practice.PracticeScreen
import com.example.ui.practice.QuickGameLaunch
import com.example.ui.practice.SandboxPreset
import com.example.ui.profile.ProfileScreen
import com.example.ui.progress.ProgressScreen
import com.example.ui.puzzles.DailyChallengeScreen
import com.example.ui.puzzles.PuzzleSolveScreen
import com.example.ui.puzzles.PuzzlesScreen
import com.example.ui.theme.ChessQuestTheme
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
    PRACTICE("Practice", Icons.Rounded.TrackChanges, Icons.Outlined.TrackChanges),
    PROGRESS("Progress", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

@Composable
fun AppContent() {
    ChessQuestShell()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChessQuestShell() {
    val scope = rememberCoroutineScope()

    val viewModel: ChessQuestViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dao = ChessDatabase.getInstance(app).chessDao()
                ChessQuestViewModel(repository = OfflineChessRepository(dao))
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
    var activeSandbox by remember { mutableStateOf<SandboxPreset?>(null) }
    var activeQuickGame by remember { mutableStateOf<QuickGameLaunch?>(null) }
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
        activeQuickGame != null -> {
            when (val quick = activeQuickGame!!) {
                is QuickGameLaunch.VsAi -> {
                    QuickAiMatchScreen(
                        bot = quick.bot,
                        playerColor = quick.playerColor,
                        boardTheme = quick.boardTheme,
                        showLegalMoveHints = showHints,
                        onMatchFinished = { bot, color, outcome, moves, xp ->
                            viewModel.recordMatchResult(bot, color, outcome, moves, xp)
                        },
                        onBack = { activeQuickGame = null }
                    )
                }
                is QuickGameLaunch.VsFriend -> {
                    PracticeSandboxScreen(
                        initialPreset = PracticePresets.all.first(),
                        boardTheme = quick.boardTheme,
                        showLegalMoveHints = showHints,
                        initialFlipped = quick.bottomColor == PieceColor.BLACK,
                        isFriendMatch = true,
                        onBack = { activeQuickGame = null }
                    )
                }
            }
            return
        }
        activeSandbox != null -> {
            PracticeSandboxScreen(
                initialPreset = activeSandbox!!,
                boardTheme = boardTheme,
                showLegalMoveHints = showHints,
                onBack = { activeSandbox = null }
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
                                MainTab.PRACTICE -> "Practice Arena"
                                MainTab.PROGRESS -> "Your Progress"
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
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                    )
                                },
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
                        MainTab.PRACTICE -> PracticeScreen(
                            boardTheme = boardTheme,
                            lessonProgress = lessonProgress,
                            puzzleProgress = puzzleProgress,
                            gateProgress = gateProgress,
                            dailyCompletions = dailyCompletions,
                            onStartQuickGame = { launch -> activeQuickGame = launch },
                            onOpenPieceGuide = { showPieceGuide = true },
                            onOpenSandbox = { preset -> activeSandbox = preset },
                            onOpenLesson = { lesson -> activeLesson = lesson },
                            onOpenPuzzle = { puzzle -> activePuzzle = puzzle },
                            onOpenDailyChallenge = { scenario, dateKey -> activeDaily = scenario to dateKey },
                            onShowLockedMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        MainTab.PROGRESS -> ProgressScreen(
                            profile = profile,
                            lessonProgress = lessonProgress,
                            puzzleProgress = puzzleProgress,
                            dailyCompletions = dailyCompletions,
                            gateProgress = gateProgress,
                            matchHistory = matchHistory
                        )
                        MainTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            lessonProgress = lessonProgress,
                            puzzleProgress = puzzleProgress,
                            matchHistory = matchHistory,
                            onSelectBoardTheme = { viewModel.updateBoardTheme(it) },
                            onToggleHints = { viewModel.updateSoundHints(it) },
                            onUpdateDisplayName = { viewModel.updateDisplayName(it) }
                        )
                    }
                }
            }
        }
    }
}
