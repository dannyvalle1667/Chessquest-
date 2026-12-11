package com.example.ui.play

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.ChessAi
import com.example.chess.ChessBot
import com.example.chess.ChessBots
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.ChessPosition
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.LevelGateMatch
import com.example.data.local.BoardThemeOption
import com.example.data.local.MatchOutcome
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.ChessBoardView
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.components.PromotionPickerDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class MatchSnapshot(
    val position: ChessPosition,
    val lastMove: ChessMove?,
    val sanHistory: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GateAiMatchScreen(
    gateMatch: LevelGateMatch,
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    onGatePassed: (LevelGateMatch) -> Unit,
    onMatchFinished: (bot: ChessBot, playerColor: PieceColor, outcome: MatchOutcome, moveCount: Int, xpReward: Int) -> Unit,
    onBack: () -> Unit
) {
    val bot = remember(gateMatch.gateId) { gateMatch.resolveBot() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(gateMatch.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = gateMatch.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("gate_match_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        ActiveAiMatchView(
            bot = bot,
            playerColor = PieceColor.WHITE,
            boardTheme = boardTheme,
            showLegalMoveHints = showLegalMoveHints,
            gateMatch = gateMatch,
            onMatchFinished = { finishedBot, color, outcome, moveCount, xp ->
                if (outcome == MatchOutcome.WIN) {
                    onGatePassed(gateMatch)
                }
                onMatchFinished(finishedBot, color, outcome, moveCount, xp)
            },
            onExitMatch = onBack,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAiMatchScreen(
    bot: ChessBot,
    playerColor: PieceColor,
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    onMatchFinished: (bot: ChessBot, playerColor: PieceColor, outcome: MatchOutcome, moveCount: Int, xpReward: Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Quick Game vs. ${bot.name}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Rating ${bot.rating} • Playing as ${playerColor.name.lowercase().replaceFirstChar { it.uppercase() }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quick_ai_match_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        ActiveAiMatchView(
            bot = bot,
            playerColor = playerColor,
            boardTheme = boardTheme,
            showLegalMoveHints = showLegalMoveHints,
            gateMatch = null,
            onMatchFinished = onMatchFinished,
            onExitMatch = onBack,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun PlayAiScreen(
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    onMatchFinished: (bot: ChessBot, playerColor: PieceColor, outcome: MatchOutcome, moveCount: Int, xpReward: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeBot by remember { mutableStateOf<ChessBot?>(null) }
    var chosenColor by remember { mutableStateOf(PieceColor.WHITE) }

    val bot = activeBot
    if (bot == null) {
        BotSelectionLobby(
            selectedColor = chosenColor,
            onSelectColor = { chosenColor = it },
            onStartMatch = { selectedBot -> activeBot = selectedBot },
            modifier = modifier
        )
    } else {
        ActiveAiMatchView(
            bot = bot,
            playerColor = chosenColor,
            boardTheme = boardTheme,
            showLegalMoveHints = showLegalMoveHints,
            gateMatch = null,
            onMatchFinished = onMatchFinished,
            onExitMatch = { activeBot = null },
            modifier = modifier
        )
    }
}

@Composable
private fun BotSelectionLobby(
    selectedColor: PieceColor,
    onSelectColor: (PieceColor) -> Unit,
    onStartMatch: (ChessBot) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Play Against Chess AI", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Pick a friendly AI opponent and test your skills! Coach Knight will give you live tips during the game.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Play as:", style = MaterialTheme.typography.titleSmall)
                        FilterChip(
                            selected = selectedColor == PieceColor.WHITE,
                            onClick = { onSelectColor(PieceColor.WHITE) },
                            label = { Text("White (First)") },
                            modifier = Modifier.testTag("choose_color_white")
                        )
                        FilterChip(
                            selected = selectedColor == PieceColor.BLACK,
                            onClick = { onSelectColor(PieceColor.BLACK) },
                            label = { Text("Black (Second)") },
                            modifier = Modifier.testTag("choose_color_black")
                        )
                    }
                }
            }
        }

        items(ChessBots.allBots, key = { it.id }) { bot ->
            Card(
                onClick = { onStartMatch(bot) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .testTag("bot_card_${bot.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ChessPieceGraphic(
                                piece = ChessPiece(bot.pieceBadge, PieceColor.BLACK),
                                size = 38.dp
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(bot.name, style = MaterialTheme.typography.titleMedium)
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${bot.rating}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = bot.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = bot.greeting,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { onStartMatch(bot) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("play_bot_${bot.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveAiMatchView(
    bot: ChessBot,
    playerColor: PieceColor,
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    gateMatch: LevelGateMatch?,
    onMatchFinished: (bot: ChessBot, playerColor: PieceColor, outcome: MatchOutcome, moveCount: Int, xpReward: Int) -> Unit,
    onExitMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExitMatch)

    val initialPosition = remember(gateMatch?.gateId) {
        if (gateMatch != null) ChessPosition.fromFen(gateMatch.startingFen)
        else ChessPosition.starting()
    }
    val matchKey = gateMatch?.gateId ?: bot.id

    val scope = rememberCoroutineScope()
    var position by remember(matchKey, playerColor) { mutableStateOf(initialPosition) }
    var history by remember(matchKey, playerColor) { mutableStateOf(listOf(MatchSnapshot(initialPosition, null, emptyList()))) }
    var sanHistory by remember(matchKey, playerColor) { mutableStateOf<List<String>>(emptyList()) }
    var lastMove by remember(matchKey, playerColor) { mutableStateOf<ChessMove?>(null) }
    var selectedSquare by remember(matchKey, playerColor) { mutableStateOf<Square?>(null) }
    var hintMove by remember(matchKey, playerColor) { mutableStateOf<ChessMove?>(null) }
    var botThinking by remember(matchKey, playerColor) { mutableStateOf(false) }
    var pendingPromo by remember(matchKey, playerColor) { mutableStateOf<ChessMove?>(null) }
    var matchOutcome by remember(matchKey, playerColor) { mutableStateOf<MatchOutcome?>(null) }
    var matchEndReason by remember(matchKey, playerColor) { mutableStateOf<String?>(null) }
    var recordedResult by remember(matchKey, playerColor) { mutableStateOf(false) }

    val status = remember(position) { ChessEngine.evaluateStatus(position) }
    val isGameOver = matchOutcome != null ||
        status == GameStatus.CHECKMATE ||
        status == GameStatus.STALEMATE ||
        status == GameStatus.DRAW_FIFTY_MOVE ||
        status == GameStatus.DRAW_INSUFFICIENT_MATERIAL

    fun finalizeOutcomeIfNeeded(finalStatus: GameStatus) {
        if (recordedResult) return
        val outcome: MatchOutcome
        val reason: String
        when (finalStatus) {
            GameStatus.CHECKMATE -> {
                val winner = position.sideToMove.opposite()
                if (winner == playerColor) {
                    outcome = MatchOutcome.WIN
                    reason = if (gateMatch != null) {
                        "Graduation Victory! You beat ${bot.name} and unlocked Level ${gateMatch.targetNextLevel}!"
                    } else {
                        "Checkmate! You defeated ${bot.name}!"
                    }
                } else {
                    outcome = MatchOutcome.LOSS
                    reason = if (gateMatch != null) {
                        "${bot.name} won this round! Review the Level ${gateMatch.level} tips and try again."
                    } else {
                        "Checkmate! ${bot.name} won this round."
                    }
                }
            }
            GameStatus.STALEMATE -> {
                outcome = MatchOutcome.DRAW
                reason = if (gateMatch != null) {
                    "Stalemate! Win by Checkmate to unlock Level ${gateMatch.targetNextLevel}—try again!"
                } else {
                    "Stalemate! Neither King can move, so it's a draw."
                }
            }
            GameStatus.DRAW_FIFTY_MOVE -> {
                outcome = MatchOutcome.DRAW
                reason = "Draw by the 50-move rule."
            }
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> {
                outcome = MatchOutcome.DRAW
                reason = "Draw — not enough pieces left to checkmate."
            }
            else -> return
        }
        matchOutcome = outcome
        matchEndReason = reason
        recordedResult = true
        val xp = when (outcome) {
            MatchOutcome.WIN -> 60 + (bot.rating / 25)
            MatchOutcome.DRAW -> 30
            MatchOutcome.LOSS -> 15
        }
        onMatchFinished(bot, playerColor, outcome, sanHistory.size, xp)
    }

    // Trigger AI move whenever it's the bot's turn
    LaunchedEffect(position, isGameOver) {
        if (isGameOver) {
            finalizeOutcomeIfNeeded(status)
            return@LaunchedEffect
        }
        if (position.sideToMove != playerColor) {
            botThinking = true
            delay(360)
            val aiMove = withContext(Dispatchers.Default) {
                ChessAi.chooseBotMove(position, bot)
            }
            if (aiMove != null) {
                val san = ChessEngine.toSan(position, aiMove)
                val nextPos = ChessEngine.applyMove(position, aiMove)
                val nextSan = sanHistory + san
                position = nextPos
                lastMove = aiMove
                sanHistory = nextSan
                history = history + MatchSnapshot(nextPos, aiMove, nextSan)
                hintMove = null
            }
            botThinking = false
        }
    }

    val legalMoves = remember(position, selectedSquare, botThinking, isGameOver) {
        if (botThinking || isGameOver || position.sideToMove != playerColor) emptyList()
        else selectedSquare?.let { ChessEngine.legalMovesFrom(position, it) } ?: emptyList()
    }

    val checkedKingSquare = remember(position) {
        if (ChessEngine.isKingInCheck(position, position.sideToMove)) {
            ChessEngine.findKing(position, position.sideToMove)
        } else null
    }

    val coachTip = remember(position, isGameOver, botThinking) {
        when {
            isGameOver -> matchEndReason ?: "Game complete!"
            botThinking -> "${bot.name} is thinking..."
            else -> ChessAi.generateCoachFeedback(position, playerColor)
        }
    }

    val (capturedWhite, capturedBlack) = remember(position) { ChessEngine.capturedMaterial(position) }
    val materialWhiteAdv = remember(position) { ChessEngine.materialAdvantageWhite(position) }
    val playerAdv = if (playerColor == PieceColor.WHITE) materialWhiteAdv else -materialWhiteAdv

    fun playHumanMove(move: ChessMove) {
        val san = ChessEngine.toSan(position, move)
        val nextPos = ChessEngine.applyMove(position, move)
        val nextSan = sanHistory + san
        position = nextPos
        lastMove = move
        selectedSquare = null
        hintMove = null
        sanHistory = nextSan
        history = history + MatchSnapshot(nextPos, move, nextSan)
    }

    fun resetMatch() {
        val start = initialPosition
        position = start
        history = listOf(MatchSnapshot(start, null, emptyList()))
        sanHistory = emptyList()
        lastMove = null
        selectedSquare = null
        hintMove = null
        botThinking = false
        matchOutcome = null
        matchEndReason = null
        recordedResult = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Opponent Header Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        ChessPieceGraphic(
                            piece = ChessPiece(bot.pieceBadge, playerColor.opposite()),
                            size = 28.dp
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("${bot.name} (${bot.rating})", style = MaterialTheme.typography.titleMedium)
                    val oppCaptured = if (playerColor == PieceColor.WHITE) capturedWhite else capturedBlack
                    Text(
                        text = if (oppCaptured.isEmpty()) bot.title else "Captured: ${oppCaptured.joinToString(" ") { it.displayName.take(1) }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (botThinking) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                } else if (playerAdv != 0) {
                    Surface(
                        color = if (playerAdv > 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (playerAdv > 0) "+$playerAdv" else "$playerAdv",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Gate match lesson focus reminder
        if (gateMatch != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Level ${gateMatch.level} Skills Check",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    gateMatch.coachReminders.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Coach Knight live tip bar
        Surface(
            color = if (status == GameStatus.CHECK) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncDrawableImage(
                    resId = R.drawable.img_coach_knight,
                    contentDescription = "Coach Knight",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(34.dp).clip(CircleShape)
                )
                Text(
                    text = coachTip,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Interactive Board
        ChessBoardView(
            position = position,
            selectedSquare = selectedSquare,
            legalMoves = legalMoves,
            boardTheme = boardTheme,
            flipped = playerColor == PieceColor.BLACK,
            showHints = showLegalMoveHints,
            lastMove = lastMove,
            hintSquares = hintMove?.let { setOf(it.from, it.to) } ?: emptySet(),
            checkedKingSquare = checkedKingSquare,
            onSquareTapped = { tapped ->
                if (botThinking || isGameOver || position.sideToMove != playerColor) return@ChessBoardView
                val matching = legalMoves.filter { it.to == tapped }
                if (matching.isNotEmpty()) {
                    val promo = matching.filter { it.promotion != null }
                    if (promo.isNotEmpty()) {
                        pendingPromo = promo.first()
                    } else {
                        playHumanMove(matching.first())
                    }
                } else {
                    val p = position.pieceAt(tapped)
                    selectedSquare = if (p != null && p.color == playerColor) tapped else null
                }
            },
            modifier = Modifier.widthIn(max = 440.dp)
        )

        // Move History Strip
        if (sanHistory.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val pairs = sanHistory.chunked(2)
                    pairs.forEachIndexed { idx, pair ->
                        val moveText = if (pair.size == 2) "${idx + 1}. ${pair[0]} ${pair[1]}" else "${idx + 1}. ${pair[0]}"
                        Text(
                            text = moveText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Match Controls
        Row(
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    if (history.size >= 3 && !botThinking && !isGameOver) {
                        val targetIndex = (history.size - 3).coerceAtLeast(0)
                        val prev = history[targetIndex]
                        history = history.take(targetIndex + 1)
                        position = prev.position
                        lastMove = prev.lastMove
                        sanHistory = prev.sanHistory
                        selectedSquare = null
                        hintMove = null
                    }
                },
                enabled = history.size >= 3 && !botThinking && !isGameOver,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("ai_undo_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Undo")
            }

            OutlinedButton(
                onClick = {
                    if (!botThinking && !isGameOver && position.sideToMove == playerColor) {
                        scope.launch {
                            val best = withContext(Dispatchers.Default) {
                                ChessAi.findBestMove(position, depth = 2)
                            }
                            hintMove = best
                        }
                    }
                },
                enabled = !botThinking && !isGameOver && position.sideToMove == playerColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("ai_hint_button")
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Hint")
            }

            OutlinedButton(
                onClick = {
                    if (!isGameOver && !recordedResult) {
                        matchOutcome = MatchOutcome.LOSS
                        matchEndReason = "You resigned. Great practice—try again anytime!"
                        recordedResult = true
                        onMatchFinished(bot, playerColor, MatchOutcome.LOSS, sanHistory.size, 10)
                    } else {
                        onExitMatch()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("ai_resign_or_bots_button")
            ) {
                Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    when {
                        !isGameOver -> "Resign"
                        gateMatch != null -> "Academy"
                        else -> "Bots"
                    }
                )
            }
        }
    }

    val promo = pendingPromo
    if (promo != null) {
        PromotionPickerDialog(
            color = playerColor,
            onSelectPiece = { chosen ->
                pendingPromo = null
                playHumanMove(promo.copy(promotion = chosen))
            },
            onDismiss = { pendingPromo = null }
        )
    }

    val finalOutcome = matchOutcome
    if (finalOutcome != null) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    text = when (finalOutcome) {
                        MatchOutcome.WIN -> if (gateMatch != null) "Level ${gateMatch.targetNextLevel} Unlocked!" else "Victory!"
                        MatchOutcome.DRAW -> "Draw Game!"
                        MatchOutcome.LOSS -> "Good Effort!"
                    },
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(matchEndReason ?: "", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Moves played: ${sanHistory.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                if (gateMatch != null && finalOutcome == MatchOutcome.WIN) {
                    Button(
                        onClick = onExitMatch,
                        modifier = Modifier.testTag("gate_continue_button")
                    ) {
                        Text("Continue Academy")
                    }
                } else {
                    Button(
                        onClick = { resetMatch() },
                        modifier = Modifier.testTag("ai_rematch_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Play Again")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = if (gateMatch != null && finalOutcome == MatchOutcome.WIN) { { resetMatch() } } else onExitMatch,
                    modifier = Modifier.testTag("ai_back_to_bots_button")
                ) {
                    Text(
                        when {
                            gateMatch == null -> "Change Bot"
                            finalOutcome == MatchOutcome.WIN -> "Rematch"
                            else -> "Back to Academy"
                        }
                    )
                }
            }
        )
    }
}
