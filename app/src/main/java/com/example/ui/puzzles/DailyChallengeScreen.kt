package com.example.ui.puzzles

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.data.DailyScenario
import com.example.data.firebase.BoardThemeOption
import com.example.ui.components.ChessBoardView
import com.example.ui.components.PromotionPickerDialog
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengeScreen(
    scenario: DailyScenario,
    dateKey: String,
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    onDailySolved: (stars: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var position by remember(scenario.id, dateKey) { mutableStateOf(ChessPosition.fromFen(scenario.fen)) }
    var plyIndex by remember(scenario.id, dateKey) { mutableIntStateOf(0) }
    var selectedSquare by remember(scenario.id, dateKey) { mutableStateOf<Square?>(null) }
    var lastMove by remember(scenario.id, dateKey) { mutableStateOf<ChessMove?>(null) }
    var mistakes by remember(scenario.id, dateKey) { mutableIntStateOf(0) }
    var usedHint by remember(scenario.id, dateKey) { mutableStateOf(false) }
    var hintStage by remember(scenario.id, dateKey) { mutableIntStateOf(0) }
    var solved by remember(scenario.id, dateKey) { mutableStateOf(false) }
    var waitingOpponent by remember(scenario.id, dateKey) { mutableStateOf(false) }
    var feedback by remember(scenario.id, dateKey) { mutableStateOf<String?>(null) }
    var feedbackIsError by remember(scenario.id, dateKey) { mutableStateOf(false) }
    var pendingPromo by remember(scenario.id, dateKey) { mutableStateOf<ChessMove?>(null) }

    val completedPlayerMoves = ((plyIndex + 1) / 2).coerceIn(0, scenario.movesRequired)
    val currentMoveNumber = (plyIndex / 2 + 1).coerceIn(1, scenario.movesRequired)

    // Auto-play forced opponent reply whenever plyIndex stops on an odd index
    LaunchedEffect(scenario.id, dateKey, waitingOpponent, plyIndex) {
        if (waitingOpponent && plyIndex < scenario.solutionMovesUci.size) {
            delay(430)
            val replyUci = scenario.solutionMovesUci[plyIndex]
            val replyMove = ChessEngine.findMoveByUci(position, replyUci)
            if (replyMove != null) {
                position = ChessEngine.applyMove(position, replyMove)
                lastMove = replyMove
                plyIndex++
                hintStage = 0
                val nextNum = (plyIndex / 2 + 1).coerceIn(1, scenario.movesRequired)
                feedback = if (nextNum == scenario.movesRequired) {
                    "Great! Now play your final Checkmate move ($nextNum/${scenario.movesRequired})!"
                } else {
                    "Awesome! Now find move $nextNum of ${scenario.movesRequired}!"
                }
                feedbackIsError = false
            }
            waitingOpponent = false
        }
    }

    val legalMoves = remember(position, selectedSquare, solved, waitingOpponent) {
        if (solved || waitingOpponent) emptyList()
        else selectedSquare?.let { ChessEngine.legalMovesFrom(position, it) } ?: emptyList()
    }

    val checkedKingSquare = remember(position) {
        if (ChessEngine.isKingInCheck(position, position.sideToMove)) {
            ChessEngine.findKing(position, position.sideToMove)
        } else null
    }

    val hintSquares = remember(scenario.id, plyIndex, hintStage) {
        if (hintStage == 0 || plyIndex >= scenario.solutionMovesUci.size) emptySet()
        else {
            val expected = scenario.solutionMovesUci[plyIndex]
            val from = Square.fromAlgebraic(expected.take(2))
            val to = Square.fromAlgebraic(expected.substring(2, 4))
            when (hintStage) {
                1 -> setOfNotNull(from)
                else -> setOfNotNull(from, to)
            }
        }
    }

    fun submitPlayerMove(move: ChessMove) {
        val expected = scenario.solutionMovesUci.getOrNull(plyIndex) ?: return
        val playedUci = move.toUci()
        val isCorrect = (playedUci == expected) ||
            (ChessEngine.evaluateStatus(ChessEngine.applyMove(position, move)) == GameStatus.CHECKMATE)

        if (isCorrect) {
            position = ChessEngine.applyMove(position, move)
            lastMove = move
            selectedSquare = null
            plyIndex++
            hintStage = 0

            val status = ChessEngine.evaluateStatus(position)
            if (plyIndex >= scenario.solutionMovesUci.size || status == GameStatus.CHECKMATE) {
                solved = true
                val stars = when {
                    mistakes == 0 && !usedHint -> 3
                    mistakes <= 1 -> 2
                    else -> 1
                }
                feedback = "Daily Challenge Complete! (+${scenario.xpReward} XP)"
                feedbackIsError = false
                onDailySolved(stars)
            } else {
                waitingOpponent = true
                feedback = "Move $currentMoveNumber/${scenario.movesRequired} correct! Opponent replying..."
                feedbackIsError = false
            }
        } else {
            mistakes++
            selectedSquare = null
            feedback = "Not quite! Try another move or tap Hint."
            feedbackIsError = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(scenario.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Daily • Level ${scenario.level} (${scenario.movesRequired}-Move Challenge)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("daily_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${scenario.theme} • Move ${if (solved) scenario.movesRequired else currentMoveNumber} of ${scenario.movesRequired}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (solved) 1f
                            else (completedPlayerMoves.toFloat() / scenario.movesRequired.coerceAtLeast(1)).coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Text(text = scenario.prompt, style = MaterialTheme.typography.bodyLarge)
                }
            }

            AnimatedVisibility(visible = feedback != null || hintStage > 0) {
                Surface(
                    color = when {
                        solved -> MaterialTheme.colorScheme.secondaryContainer
                        feedbackIsError -> MaterialTheme.colorScheme.errorContainer
                        hintStage > 0 -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (solved) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
                            contentDescription = null
                        )
                        Text(
                            text = feedback ?: scenario.hintText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            ChessBoardView(
                position = position,
                selectedSquare = selectedSquare,
                legalMoves = legalMoves,
                boardTheme = boardTheme,
                showHints = showLegalMoveHints,
                lastMove = lastMove,
                hintSquares = hintSquares,
                checkedKingSquare = checkedKingSquare,
                onSquareTapped = { tapped ->
                    if (solved || waitingOpponent) return@ChessBoardView
                    val matching = legalMoves.filter { it.to == tapped }
                    if (matching.isNotEmpty()) {
                        val promo = matching.filter { it.promotion != null }
                        if (promo.isNotEmpty()) {
                            pendingPromo = promo.first()
                        } else {
                            submitPlayerMove(matching.first())
                        }
                    } else {
                        val p = position.pieceAt(tapped)
                        if (p != null && p.color == position.sideToMove) {
                            selectedSquare = tapped
                            feedback = null
                        } else {
                            selectedSquare = null
                        }
                    }
                },
                modifier = Modifier.widthIn(max = 440.dp)
            )

            if (solved) {
                val earnedStars = when {
                    mistakes == 0 && !usedHint -> 3
                    mistakes <= 1 -> 2
                    else -> 1
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_victory_trophy),
                            contentDescription = "Daily Victory Trophy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Solved!", style = MaterialTheme.typography.titleLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                repeat(3) { idx ->
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < earnedStars) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("daily_done_button")
                        ) {
                            Text("Done")
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            usedHint = true
                            hintStage = (hintStage + 1).coerceAtMost(2)
                            feedback = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("daily_hint_button")
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (hintStage == 0) "Hint" else "Show Move")
                    }

                    OutlinedButton(
                        onClick = {
                            position = ChessPosition.fromFen(scenario.fen)
                            plyIndex = 0
                            selectedSquare = null
                            lastMove = null
                            waitingOpponent = false
                            hintStage = 0
                            feedback = null
                            feedbackIsError = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("daily_reset_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Reset")
                    }
                }
            }
        }
    }

    val promo = pendingPromo
    if (promo != null) {
        PromotionPickerDialog(
            color = PieceColor.WHITE,
            onSelectPiece = { chosen ->
                pendingPromo = null
                submitPlayerMove(promo.copy(promotion = chosen))
            },
            onDismiss = { pendingPromo = null }
        )
    }
}
