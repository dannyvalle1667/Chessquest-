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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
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
import com.example.data.ChessPuzzle
import com.example.data.ChessPuzzles
import com.example.data.firebase.BoardThemeOption
import com.example.ui.components.ChessBoardView
import com.example.ui.components.PromotionPickerDialog
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuzzleSolveScreen(
    puzzle: ChessPuzzle,
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    onPuzzleSolved: (puzzleId: String, stars: Int, attempts: Int, xpReward: Int) -> Unit,
    onSelectPuzzle: (ChessPuzzle) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var position by remember(puzzle.id) { mutableStateOf(ChessPosition.fromFen(puzzle.fen)) }
    var plyIndex by remember(puzzle.id) { mutableIntStateOf(0) }
    var selectedSquare by remember(puzzle.id) { mutableStateOf<Square?>(null) }
    var lastMove by remember(puzzle.id) { mutableStateOf<ChessMove?>(null) }
    var mistakes by remember(puzzle.id) { mutableIntStateOf(0) }
    var hintStage by remember(puzzle.id) { mutableIntStateOf(0) } // 0=none, 1=piece, 2=piece+target
    var solved by remember(puzzle.id) { mutableStateOf(false) }
    var waitingOpponent by remember(puzzle.id) { mutableStateOf(false) }
    var feedback by remember(puzzle.id) { mutableStateOf<String?>(null) }
    var feedbackIsError by remember(puzzle.id) { mutableStateOf(false) }
    var pendingPromo by remember(puzzle.id) { mutableStateOf<ChessMove?>(null) }

    // Trigger opponent reply automatically when plyIndex lands on an odd index
    LaunchedEffect(puzzle.id, waitingOpponent, plyIndex) {
        if (waitingOpponent && plyIndex < puzzle.solutionMovesUci.size) {
            delay(420)
            val replyUci = puzzle.solutionMovesUci[plyIndex]
            val replyMove = ChessEngine.findMoveByUci(position, replyUci)
            if (replyMove != null) {
                position = ChessEngine.applyMove(position, replyMove)
                lastMove = replyMove
                plyIndex++
                hintStage = 0
                feedback = "Nice! Now find the finishing move!"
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

    val hintSquares = remember(puzzle.id, plyIndex, hintStage) {
        if (hintStage == 0 || plyIndex >= puzzle.solutionMovesUci.size) emptySet()
        else {
            val expected = puzzle.solutionMovesUci[plyIndex]
            val from = Square.fromAlgebraic(expected.take(2))
            val to = Square.fromAlgebraic(expected.substring(2, 4))
            when (hintStage) {
                1 -> setOfNotNull(from)
                else -> setOfNotNull(from, to)
            }
        }
    }

    val nextPuzzle = remember(puzzle.id) {
        val idx = ChessPuzzles.puzzles.indexOfFirst { it.id == puzzle.id }
        if (idx >= 0 && idx < ChessPuzzles.puzzles.lastIndex) ChessPuzzles.puzzles[idx + 1] else null
    }

    fun submitPlayerMove(move: ChessMove) {
        val expected = puzzle.solutionMovesUci.getOrNull(plyIndex) ?: return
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
            if (plyIndex >= puzzle.solutionMovesUci.size || status == GameStatus.CHECKMATE) {
                solved = true
                val stars = when {
                    mistakes == 0 && hintStage == 0 -> 3
                    mistakes <= 1 -> 2
                    else -> 1
                }
                feedback = "Brilliant! Puzzle solved (+${puzzle.xpReward} XP)!"
                feedbackIsError = false
                onPuzzleSolved(puzzle.id, stars, mistakes + 1, puzzle.xpReward)
            } else {
                waitingOpponent = true
                feedback = "Great move! Waiting for opponent's reply..."
                feedbackIsError = false
            }
        } else {
            mistakes++
            selectedSquare = null
            feedback = "Not quite! That isn't the strongest move here. Try again or tap Hint!"
            feedbackIsError = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("#${puzzle.number} • ${puzzle.title}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${puzzle.difficulty.label} • ${puzzle.theme}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("puzzle_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to puzzles")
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
            // Prompt card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "White to move",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = puzzle.prompt, style = MaterialTheme.typography.bodyLarge)
                }
            }

            // Feedback or Hint banner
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
                            text = feedback ?: puzzle.hintText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Board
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
                    mistakes == 0 -> 3
                    mistakes == 1 -> 2
                    else -> 1
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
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
                            contentDescription = "Puzzle Trophy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Puzzle Complete!", style = MaterialTheme.typography.titleLarge)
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
                        if (nextPuzzle != null) {
                            Button(
                                onClick = { onSelectPuzzle(nextPuzzle) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("next_puzzle_button")
                            ) {
                                Text("Next")
                                Spacer(modifier = Modifier.size(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        } else {
                            Button(
                                onClick = onBack,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("puzzle_done_button")
                            ) {
                                Text("Done")
                            }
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
                            hintStage = (hintStage + 1).coerceAtMost(2)
                            feedback = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("puzzle_hint_button")
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (hintStage == 0) "Hint" else "Show Move")
                    }

                    OutlinedButton(
                        onClick = {
                            position = ChessPosition.fromFen(puzzle.fen)
                            plyIndex = 0
                            selectedSquare = null
                            lastMove = null
                            waitingOpponent = false
                            feedback = null
                            feedbackIsError = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("puzzle_reset_button")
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
