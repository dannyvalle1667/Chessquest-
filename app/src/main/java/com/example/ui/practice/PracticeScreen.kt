package com.example.ui.practice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBot
import com.example.chess.ChessBots
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.ChessCurriculum
import com.example.data.ChessLesson
import com.example.data.ChessPuzzle
import com.example.data.ChessPuzzles
import com.example.data.DailyScenario
import com.example.data.DailyScenarios
import com.example.data.ProgressionRules
import com.example.data.local.BoardThemeOption
import com.example.data.local.DailyCompletion
import com.example.data.local.GateProgress
import com.example.data.local.LessonProgress
import com.example.data.local.PuzzleProgress
import com.example.ui.components.ChessBoardView
import com.example.ui.components.PromotionPickerDialog
import com.example.ui.theme.toPalette
import kotlin.random.Random

sealed interface QuickGameLaunch {
    val boardTheme: BoardThemeOption

    data class VsAi(
        val bot: ChessBot,
        val playerColor: PieceColor,
        override val boardTheme: BoardThemeOption
    ) : QuickGameLaunch

    data class VsFriend(
        val bottomColor: PieceColor,
        override val boardTheme: BoardThemeOption
    ) : QuickGameLaunch
}

private enum class QuickColorChoice(val label: String) {
    WHITE("White"),
    RANDOM("Random"),
    BLACK("Black");

    fun resolve(): PieceColor = when (this) {
        WHITE -> PieceColor.WHITE
        BLACK -> PieceColor.BLACK
        RANDOM -> if (Random.nextBoolean()) PieceColor.WHITE else PieceColor.BLACK
    }
}

private fun difficultyLabelForBot(bot: ChessBot): String = when (bot.id) {
    "bot_pip" -> "Easy"
    "bot_barnaby" -> "Casual"
    "bot_clara" -> "Medium"
    "bot_captain" -> "Hard"
    "bot_aurelia" -> "Master"
    else -> "AI"
}

data class SandboxPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val fen: String
)

object PracticePresets {
    val all: List<SandboxPreset> = listOf(
        SandboxPreset(
            id = "standard",
            title = "Free Play Board",
            subtitle = "Try any opening or move ideas for both sides",
            fen = ChessPosition.starting().toFen()
        ),
        SandboxPreset(
            id = "queen_mate",
            title = "Queen + King Checkmate",
            subtitle = "Practice boxing in the Black King with your Queen and King",
            fen = "4k3/8/8/8/8/4K3/Q7/8 w - - 0 1"
        ),
        SandboxPreset(
            id = "rook_mate",
            title = "Rook + King Checkmate",
            subtitle = "Cut off ranks and push the enemy King to the edge",
            fen = "4k3/8/8/8/8/4K3/8/R7 w - - 0 1"
        ),
        SandboxPreset(
            id = "pawn_race",
            title = "Pawn Promotion Race",
            subtitle = "Push a Pawn to the far edge and promote it to a Queen",
            fen = "4k3/8/8/P6P/1p4p1/8/8/4K3 w - - 0 1"
        ),
        SandboxPreset(
            id = "castling_lab",
            title = "Castling Sandbox",
            subtitle = "Test both Kingside and Queenside castling",
            fen = "r3k2r/pppppppp/8/8/8/8/PPPPPPPP/R3K2R w KQkq - 0 1"
        )
    )
}

@Composable
fun PracticeScreen(
    boardTheme: BoardThemeOption,
    lessonProgress: Map<String, LessonProgress>,
    puzzleProgress: Map<String, PuzzleProgress>,
    gateProgress: Map<String, GateProgress>,
    dailyCompletions: Map<String, DailyCompletion>,
    onStartQuickGame: (QuickGameLaunch) -> Unit,
    onOpenPieceGuide: () -> Unit,
    onOpenSandbox: (SandboxPreset) -> Unit,
    onOpenLesson: (ChessLesson) -> Unit,
    onOpenPuzzle: (ChessPuzzle) -> Unit,
    onOpenDailyChallenge: (DailyScenario, String) -> Unit,
    onShowLockedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showQuickGameDialog by remember { mutableStateOf(false) }

    val dailyUnlocked = ProgressionRules.isDailyChallengeUnlocked(lessonProgress)
    val level1Done = ProgressionRules.levelOneCompletedCount(lessonProgress)
    val unlockedLevel = ProgressionRules.currentUnlockedLevel(lessonProgress, gateProgress)
    val dateKey = DailyScenarios.todayDateKey()
    val todayScenario = DailyScenarios.forLevelAndDate(unlockedLevel, dateKey)
    val todaySolved = dailyCompletions[dateKey]?.solved == true

    val checkmateDrill = remember(puzzleProgress) {
        ChessPuzzles.puzzles.firstOrNull {
            it.theme.contains("Mate", ignoreCase = true) && puzzleProgress[it.id]?.solved != true
        } ?: ChessPuzzles.puzzles.first()
    }
    val tacticDrill = remember(puzzleProgress) {
        ChessPuzzles.puzzles.firstOrNull {
            !it.theme.contains("Mate", ignoreCase = true) && puzzleProgress[it.id]?.solved != true
        } ?: ChessPuzzles.puzzles.last()
    }
    val specialRulesLesson = remember(lessonProgress) {
        ChessCurriculum.lessons.firstOrNull { it.id == "l6_castling" } ?: ChessCurriculum.lessons.first()
    }

    if (showQuickGameDialog) {
        QuickGameSetupDialog(
            initialBoardTheme = boardTheme,
            onDismiss = { showQuickGameDialog = false },
            onStartGame = { launch ->
                showQuickGameDialog = false
                onStartQuickGame(launch)
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.TrackChanges,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Practice Arena", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Try free-play boards, piece movement drills, and tactical warm-ups offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Quick Game Selection Card
        item {
            PracticeActionCard(
                icon = Icons.Rounded.SportsEsports,
                tint = MaterialTheme.colorScheme.primary,
                title = "Quick Game Setup",
                subtitle = "Choose your color, AI difficulty, board style, or play vs. a friend",
                buttonLabel = "Setup",
                testTag = "practice_quick_game_button",
                onClick = { showQuickGameDialog = true }
            )
        }

        item {
            Text(
                text = "Guided Drills",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            )
        }

        item {
            PracticeActionCard(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                tint = MaterialTheme.colorScheme.secondary,
                title = "Piece Movement Lab",
                subtitle = "Test every chess piece's movement limits and captures",
                buttonLabel = "Open",
                testTag = "practice_piece_lab_button",
                onClick = onOpenPieceGuide
            )
        }

        item {
            PracticeActionCard(
                icon = Icons.Rounded.CalendarToday,
                tint = MaterialTheme.colorScheme.tertiary,
                title = if (todaySolved) "Replay Today's Daily (${todayScenario.movesRequired}-Move)" else "Today's Daily Drill (${todayScenario.movesRequired}-Move)",
                subtitle = if (dailyUnlocked) todayScenario.title else "Complete $level1Done/${ProgressionRules.REQUIRED_LEVEL_1_CHAPTERS_FOR_DAILY} Level 1 chapters to unlock",
                buttonLabel = if (dailyUnlocked) (if (todaySolved) "Replay" else "Play") else "Locked",
                testTag = "practice_daily_button",
                onClick = {
                    if (dailyUnlocked) {
                        onOpenDailyChallenge(todayScenario, dateKey)
                    } else {
                        val remaining = (ProgressionRules.REQUIRED_LEVEL_1_CHAPTERS_FOR_DAILY - level1Done).coerceAtLeast(1)
                        onShowLockedMessage("Complete $remaining more Level 1 chapter${if (remaining == 1) "" else "s"} to unlock Daily Challenges!")
                    }
                }
            )
        }

        item {
            PracticeActionCard(
                icon = Icons.Rounded.FitnessCenter,
                tint = MaterialTheme.colorScheme.primary,
                title = "Checkmate Drill: ${checkmateDrill.title}",
                subtitle = "${checkmateDrill.difficulty.label} • ${checkmateDrill.theme}",
                buttonLabel = "Drill",
                testTag = "practice_checkmate_drill_button",
                onClick = { onOpenPuzzle(checkmateDrill) }
            )
        }

        item {
            PracticeActionCard(
                icon = Icons.Rounded.TrackChanges,
                tint = MaterialTheme.colorScheme.secondary,
                title = "Tactic Drill: ${tacticDrill.title}",
                subtitle = "${tacticDrill.difficulty.label} • ${tacticDrill.theme}",
                buttonLabel = "Drill",
                testTag = "practice_tactic_drill_button",
                onClick = { onOpenPuzzle(tacticDrill) }
            )
        }

        item {
            PracticeActionCard(
                icon = Icons.Rounded.PlayArrow,
                tint = MaterialTheme.colorScheme.tertiary,
                title = "Special Rules: ${specialRulesLesson.title}",
                subtitle = specialRulesLesson.subtitle,
                buttonLabel = "Review",
                testTag = "practice_special_rules_button",
                onClick = { onOpenLesson(specialRulesLesson) }
            )
        }

        item {
            Text(
                text = "Interactive Practice Boards",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(top = 4.dp)
            )
        }

        PracticePresets.all.forEach { preset ->
            item(key = preset.id) {
                Card(
                    onClick = { onOpenSandbox(preset) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .testTag("practice_preset_${preset.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(preset.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = preset.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenSandbox(preset) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Practice")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickGameSetupDialog(
    initialBoardTheme: BoardThemeOption,
    onDismiss: () -> Unit,
    onStartGame: (QuickGameLaunch) -> Unit
) {
    var playVsFriend by remember { mutableStateOf(false) }
    var colorChoice by remember { mutableStateOf(QuickColorChoice.WHITE) }
    var selectedBot by remember { mutableStateOf(ChessBots.allBots.first()) }
    var selectedTheme by remember(initialBoardTheme) { mutableStateOf(initialBoardTheme) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Quick Game Setup", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mode Selection: vs AI or vs Friend
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Game Mode", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !playVsFriend,
                            onClick = { playVsFriend = false },
                            leadingIcon = {
                                Icon(Icons.Rounded.SmartToy, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("vs. Chess AI") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_mode_ai")
                        )
                        FilterChip(
                            selected = playVsFriend,
                            onClick = { playVsFriend = true },
                            leadingIcon = {
                                Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("vs. Friend") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_mode_friend")
                        )
                    }
                }

                // Your Color Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (playVsFriend) "Bottom Side Color" else "Your Color",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickColorChoice.entries.forEach { choice ->
                            FilterChip(
                                selected = colorChoice == choice,
                                onClick = { colorChoice = choice },
                                label = { Text(choice.label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_color_${choice.name.lowercase()}")
                            )
                        }
                    }
                }

                // AI Difficulty Selection (only when playing vs AI)
                if (!playVsFriend) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("AI Difficulty", style = MaterialTheme.typography.titleSmall)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChessBots.allBots.forEach { bot ->
                                val isSelected = selectedBot.id == bot.id
                                Card(
                                    onClick = { selectedBot = bot },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        }
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quick_ai_${bot.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "${difficultyLabelForBot(bot)} • ${bot.name}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Text(
                                                text = bot.title,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${bot.rating}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Pass & Play on this device! Take turns making moves for White and Black.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Board Color Selection
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Board Color", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BoardThemeOption.entries.forEach { option ->
                            val palette = option.toPalette()
                            val isSelected = option == selectedTheme
                            Card(
                                onClick = { selectedTheme = option },
                                border = BorderStroke(
                                    if (isSelected) 2.5.dp else 1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_board_${option.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row {
                                        Box(Modifier.size(14.dp).background(palette.lightSquare))
                                        Box(Modifier.size(14.dp).background(palette.darkSquare))
                                    }
                                    Text(
                                        text = option.displayName.split(" ").last(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val resolvedColor = colorChoice.resolve()
                    val launch = if (playVsFriend) {
                        QuickGameLaunch.VsFriend(
                            bottomColor = resolvedColor,
                            boardTheme = selectedTheme
                        )
                    } else {
                        QuickGameLaunch.VsAi(
                            bot = selectedBot,
                            playerColor = resolvedColor,
                            boardTheme = selectedTheme
                        )
                    }
                    onStartGame(launch)
                },
                modifier = Modifier.testTag("quick_game_start_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Start Game")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("quick_game_cancel_button")
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PracticeActionCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = tint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(buttonLabel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeSandboxScreen(
    initialPreset: SandboxPreset,
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    initialFlipped: Boolean = false,
    isFriendMatch: Boolean = false,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var activePreset by remember(initialPreset.id) { mutableStateOf(initialPreset) }
    var history by remember(initialPreset.id) {
        mutableStateOf(listOf(ChessPosition.fromFen(initialPreset.fen)))
    }
    var lastMoves by remember(initialPreset.id) { mutableStateOf<List<ChessMove?>>(listOf(null)) }
    var selectedSquare by remember { mutableStateOf<Square?>(null) }
    var pendingPromotion by remember { mutableStateOf<Pair<Square, Square>?>(null) }
    var flipped by remember(initialPreset.id, initialFlipped) { mutableStateOf(initialFlipped) }

    val position = history.last()
    val lastMove = lastMoves.lastOrNull()
    val status = ChessEngine.evaluateStatus(position)
    val legalMovesForSelection = selectedSquare?.let { ChessEngine.legalMovesFrom(position, it) } ?: emptyList()

    fun commitMove(move: ChessMove) {
        history = history + ChessEngine.applyMove(position, move)
        lastMoves = lastMoves + move
        selectedSquare = null
    }

    pendingPromotion?.let { (from, to) ->
        PromotionPickerDialog(
            color = position.sideToMove,
            onSelectPiece = { pieceType: PieceType ->
                val move = ChessEngine.legalMovesFrom(position, from)
                    .firstOrNull { it.to == to && it.promotion == pieceType }
                pendingPromotion = null
                if (move != null) commitMove(move)
            },
            onDismiss = { pendingPromotion = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isFriendMatch) "Play vs. Friend" else activePreset.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (isFriendMatch) "Pass & Play • White & Black" else "Free Practice • Play both sides",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("practice_sandbox_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { flipped = !flipped },
                        modifier = Modifier.testTag("practice_flip_board_button")
                    ) {
                        Icon(Icons.Rounded.SwapVert, contentDescription = "Flip board")
                    }
                    IconButton(
                        onClick = {
                            history = listOf(ChessPosition.fromFen(activePreset.fen))
                            lastMoves = listOf(null)
                            selectedSquare = null
                        },
                        modifier = Modifier.testTag("practice_reset_board_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset board")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isFriendMatch) {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PracticePresets.all.take(3).forEach { preset ->
                        FilterChip(
                            selected = activePreset.id == preset.id,
                            onClick = {
                                activePreset = preset
                                history = listOf(ChessPosition.fromFen(preset.fen))
                                lastMoves = listOf(null)
                                selectedSquare = null
                            },
                            label = { Text(preset.title.split(" ").first()) }
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
            ) {
                val turn = if (position.sideToMove == PieceColor.WHITE) "White" else "Black"
                val statusText = when (status) {
                    GameStatus.CHECKMATE -> {
                        val winner = if (position.sideToMove == PieceColor.WHITE) "Black" else "White"
                        "Checkmate! $winner wins."
                    }
                    GameStatus.STALEMATE -> "Stalemate! Draw."
                    GameStatus.DRAW_FIFTY_MOVE -> "Draw by 50-move rule."
                    GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Draw by insufficient material."
                    GameStatus.CHECK -> "$turn is in Check!"
                    GameStatus.IN_PROGRESS -> "$turn to move • Tap any ${turn.lowercase()} piece"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(14.dp)
                )
            }

            ChessBoardView(
                position = position,
                selectedSquare = selectedSquare,
                legalMoves = legalMovesForSelection,
                boardTheme = boardTheme,
                flipped = flipped,
                showHints = showLegalMoveHints,
                lastMove = lastMove,
                onSquareTapped = { square ->
                    if (status != GameStatus.IN_PROGRESS && status != GameStatus.CHECK) return@ChessBoardView
                    val sel = selectedSquare
                    if (sel != null) {
                        val matching = legalMovesForSelection.filter { it.to == square }
                        if (matching.isNotEmpty()) {
                            if (matching.any { it.promotion != null }) {
                                pendingPromotion = sel to square
                            } else {
                                commitMove(matching.first())
                            }
                            return@ChessBoardView
                        }
                    }
                    val tappedPiece = position.pieceAt(square)
                    selectedSquare = if (tappedPiece?.color == position.sideToMove) {
                        if (sel == square) null else square
                    } else null
                },
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (history.size > 1) {
                            history = history.dropLast(1)
                            lastMoves = lastMoves.dropLast(1)
                            selectedSquare = null
                        }
                    },
                    enabled = history.size > 1,
                    modifier = Modifier.weight(1f).testTag("practice_undo_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Undo Move")
                }
                Button(
                    onClick = {
                        history = listOf(ChessPosition.fromFen(activePreset.fen))
                        lastMoves = listOf(null)
                        selectedSquare = null
                    },
                    modifier = Modifier.weight(1f).testTag("practice_restart_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Start Over")
                }
            }
        }
    }
}
