package com.example.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.ChessLesson
import com.example.data.StepChallengeType
import com.example.data.local.BoardThemeOption
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.ChessBoardView
import com.example.ui.components.PromotionPickerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonPlayerScreen(
    lesson: ChessLesson,
    boardTheme: BoardThemeOption,
    showLegalMoveHints: Boolean,
    onLessonCompleted: (stars: Int, attempts: Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var stepIndex by remember(lesson.id) { mutableIntStateOf(0) }
    val step = lesson.steps[stepIndex]

    var position by remember(step.id) { mutableStateOf(ChessPosition.fromFen(step.fen)) }
    var selectedSquare by remember(step.id) { mutableStateOf<Square?>(null) }
    var lastMove by remember(step.id) { mutableStateOf<ChessMove?>(null) }
    var stepSolved by remember(step.id) { mutableStateOf(false) }
    var showHint by remember(step.id) { mutableStateOf(false) }
    var feedbackMessage by remember(step.id) { mutableStateOf<String?>(null) }
    var feedbackIsError by remember(step.id) { mutableStateOf(false) }
    var pendingPromotionMove by remember(step.id) { mutableStateOf<ChessMove?>(null) }

    var mistakesTotal by remember(lesson.id) { mutableIntStateOf(0) }
    var lessonFinished by remember(lesson.id) { mutableStateOf(false) }
    var earnedStars by remember(lesson.id) { mutableIntStateOf(3) }

    val legalMoves = remember(position, selectedSquare, stepSolved, step.challengeType) {
        if (stepSolved || step.challengeType == StepChallengeType.TAP_SQUARE) {
            emptyList()
        } else {
            val sq = selectedSquare ?: return@remember emptyList()
            ChessEngine.sandboxMovesFrom(position, sq)
        }
    }

    val guideHighlights = remember(step, showHint) {
        val base = step.highlightSquares.mapNotNull { Square.fromAlgebraic(it) }.toSet()
        if (showHint) {
            val hintTargets = (step.acceptedSquares + step.acceptedMovesUci.map { it.take(2) } + step.acceptedMovesUci.map { it.substring(2, 4) })
                .mapNotNull { Square.fromAlgebraic(it) }
                .toSet()
            base + hintTargets
        } else {
            base
        }
    }

    fun applyAttemptMove(move: ChessMove) {
        val uci = move.toUci()
        val isMatch = step.acceptedMovesUci.any { accepted ->
            accepted == uci || (accepted.length == 4 && uci.startsWith(accepted))
        }
        if (isMatch) {
            position = ChessEngine.applyMove(position, move)
            lastMove = move
            selectedSquare = null
            stepSolved = true
            feedbackMessage = step.successFeedback
            feedbackIsError = false
        } else {
            mistakesTotal++
            selectedSquare = null
            feedbackMessage = "Almost! That move doesn't solve this step. Try another square or tap Hint!"
            feedbackIsError = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Step ${stepIndex + 1} of ${lesson.steps.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to lessons")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (lessonFinished) {
            LessonCelebrationView(
                lesson = lesson,
                stars = earnedStars,
                onDone = onBack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
            )
        } else {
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
                LinearProgressIndicator(
                    progress = { (stepIndex + if (stepSolved) 1 else 0).toFloat() / lesson.steps.size.coerceAtLeast(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                // Coach Knight speech bubble
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncDrawableImage(
                            resId = R.drawable.img_coach_knight,
                            contentDescription = "Coach Knight",
                            contentScale = ContentScale.Crop,
                            placeholderColor = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiaryContainer)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = step.coachTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = step.coachSpeech,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Feedback / Hint banner
                AnimatedVisibility(visible = feedbackMessage != null || showHint) {
                    val isOk = !feedbackIsError && feedbackMessage != null
                    Surface(
                        color = when {
                            isOk -> MaterialTheme.colorScheme.secondaryContainer
                            feedbackIsError -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.tertiaryContainer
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
                                imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = when {
                                    isOk -> MaterialTheme.colorScheme.secondary
                                    feedbackIsError -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.onTertiaryContainer
                                }
                            )
                            Text(
                                text = feedbackMessage ?: step.hintText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Chessboard
                ChessBoardView(
                    position = position,
                    selectedSquare = selectedSquare,
                    legalMoves = legalMoves,
                    boardTheme = boardTheme,
                    showHints = showLegalMoveHints,
                    lastMove = lastMove,
                    highlightSquares = if (showHint) emptySet() else guideHighlights,
                    hintSquares = if (showHint) guideHighlights else emptySet(),
                    onSquareTapped = { tapped ->
                        if (stepSolved) return@ChessBoardView
                        if (step.challengeType == StepChallengeType.TAP_SQUARE) {
                            val alg = tapped.toAlgebraic()
                            if (alg in step.acceptedSquares) {
                                stepSolved = true
                                selectedSquare = tapped
                                feedbackMessage = step.successFeedback
                                feedbackIsError = false
                            } else {
                                mistakesTotal++
                                feedbackMessage = "That square is $alg. Try again or tap Hint!"
                                feedbackIsError = true
                            }
                        } else {
                            val matchingMoves = legalMoves.filter { it.to == tapped }
                            if (matchingMoves.isNotEmpty()) {
                                val promoMoves = matchingMoves.filter { it.promotion != null }
                                if (promoMoves.isNotEmpty()) {
                                    pendingPromotionMove = promoMoves.first()
                                } else {
                                    applyAttemptMove(matchingMoves.first())
                                }
                            } else {
                                val p = position.pieceAt(tapped)
                                if (p != null && p.color == position.sideToMove) {
                                    selectedSquare = tapped
                                    feedbackMessage = null
                                } else {
                                    selectedSquare = null
                                }
                            }
                        }
                    },
                    modifier = Modifier.widthIn(max = 440.dp)
                )

                // Action Controls
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showHint = true
                            feedbackMessage = null
                        },
                        enabled = !stepSolved,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("lesson_hint_button")
                    ) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Hint")
                    }

                    OutlinedButton(
                        onClick = {
                            position = ChessPosition.fromFen(step.fen)
                            selectedSquare = null
                            lastMove = null
                            stepSolved = false
                            feedbackMessage = null
                            feedbackIsError = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).testTag("lesson_reset_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Reset")
                    }
                }

                if (stepSolved) {
                    Button(
                        onClick = {
                            if (stepIndex < lesson.steps.lastIndex) {
                                stepIndex++
                            } else {
                                val stars = when {
                                    mistakesTotal == 0 && !showHint -> 3
                                    mistakesTotal <= 2 -> 2
                                    else -> 1
                                }
                                earnedStars = stars
                                lessonFinished = true
                                onLessonCompleted(stars, mistakesTotal + 1)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .height(52.dp)
                            .testTag("lesson_next_step_button")
                    ) {
                        Text(
                            text = if (stepIndex < lesson.steps.lastIndex) "Next Step" else "Finish Lesson!",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }

    val promoMove = pendingPromotionMove
    if (promoMove != null) {
        PromotionPickerDialog(
            color = PieceColor.WHITE,
            onSelectPiece = { chosen ->
                pendingPromotionMove = null
                applyAttemptMove(promoMove.copy(promotion = chosen))
            },
            onDismiss = { pendingPromotionMove = null }
        )
    }
}

@Composable
private fun LessonCelebrationView(
    lesson: ChessLesson,
    stars: Int,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncDrawableImage(
            resId = R.drawable.img_victory_trophy,
            contentDescription = "Victory trophy",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(170.dp)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Lesson Mastered!",
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { idx ->
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (idx < stars) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "+${lesson.xpReward} XP Earned!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onDone,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .height(54.dp)
                .testTag("lesson_complete_done_button")
        ) {
            Text("Back to Kingdom", style = MaterialTheme.typography.titleMedium)
        }
    }
}
