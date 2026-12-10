package com.example.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessEngine
import com.example.chess.ChessPiece
import com.example.chess.ChessPosition
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.firebase.BoardThemeOption
import com.example.ui.components.ChessBoardView
import com.example.ui.components.ChessPieceGraphic

private data class PieceGuideDetails(
    val moveRule: String,
    val captureRule: String,
    val limitTip: String,
    val sandboxFen: String
)

private fun PieceType.guideDetails(): PieceGuideDetails = when (this) {
    PieceType.PAWN -> PieceGuideDetails(
        moveRule = "Moves 1 square straight forward (or 2 squares on its very first move).",
        captureRule = "Captures 1 square diagonally forward! Never captures straight ahead.",
        limitTip = "Cannot walk backward. If it reaches row 8, it promotes into a Queen!",
        sandboxFen = "8/8/8/3p1p2/8/8/4P3/8 w - - 0 1"
    )
    PieceType.ROOK -> PieceGuideDetails(
        moveRule = "Slides straight up, down, left, or right as many empty squares as you want.",
        captureRule = "Lands on an enemy piece along a straight line to capture it.",
        limitTip = "Cannot jump over friends or enemies. Worth 5 points!",
        sandboxFen = "8/3p4/8/8/3R2p1/8/8/8 w - - 0 1"
    )
    PieceType.BISHOP -> PieceGuideDetails(
        moveRule = "Slides diagonally across the board in any diagonal direction.",
        captureRule = "Captures an enemy sitting anywhere along its diagonal line.",
        limitTip = "Always stays on its starting square color! Cannot jump over pieces.",
        sandboxFen = "8/6p1/8/8/3B4/8/1p6/8 w - - 0 1"
    )
    PieceType.KNIGHT -> PieceGuideDetails(
        moveRule = "Jumps in an L-shape: 2 squares one way + 1 square sideways.",
        captureRule = "Captures whatever enemy piece sits on the landing square of its 'L'.",
        limitTip = "The ONLY piece that can jump right over friendly and enemy pieces!",
        sandboxFen = "8/8/2ppp3/2pNp3/2ppp3/8/8/8 w - - 0 1"
    )
    PieceType.QUEEN -> PieceGuideDetails(
        moveRule = "Slides straight OR diagonally as far as the path is clear!",
        captureRule = "Captures the first enemy in her straight or diagonal path.",
        limitTip = "Worth 9 points—your strongest attacker! Keep her safe from sneaky traps.",
        sandboxFen = "8/3p2p1/8/8/3Q4/8/8/8 w - - 0 1"
    )
    PieceType.KING -> PieceGuideDetails(
        moveRule = "Steps 1 square in any direction (up, down, sideways, or diagonal).",
        captureRule = "Can capture an adjacent enemy piece—if that square is safe!",
        limitTip = "Can NEVER step onto a square attacked by an enemy piece.",
        sandboxFen = "8/8/8/3p4/3K4/8/8/8 w - - 0 1"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PieceGuideScreen(
    boardTheme: BoardThemeOption,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedPiece by remember { mutableStateOf(PieceType.PAWN) }
    val details = remember(selectedPiece) { selectedPiece.guideDetails() }
    var position by remember(selectedPiece) { mutableStateOf(ChessPosition.fromFen(details.sandboxFen)) }
    var selectedSquare by remember(selectedPiece) {
        mutableStateOf(findFirstWhitePieceSquare(ChessPosition.fromFen(details.sandboxFen)))
    }

    val legalMoves = remember(position, selectedSquare) {
        val sq = selectedSquare ?: return@remember emptyList()
        ChessEngine.sandboxMovesFrom(position, sq)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meet All 6 Chess Pieces") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("piece_guide_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Piece selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PieceType.entries.forEach { pieceType ->
                    val isCurrent = pieceType == selectedPiece
                    Card(
                        onClick = { selectedPiece = pieceType },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("guide_piece_${pieceType.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ChessPieceGraphic(
                                piece = ChessPiece(pieceType, PieceColor.WHITE),
                                size = 34.dp
                            )
                            Text(
                                text = pieceType.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Piece info card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "${selectedPiece.displayName} • ${selectedPiece.nickname}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (selectedPiece == PieceType.KING) "Priceless (Game Leader)" else "Worth ${selectedPiece.pointValue} point${if (selectedPiece.pointValue == 1) "" else "s"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            ChessPieceGraphic(
                                piece = ChessPiece(selectedPiece, PieceColor.WHITE),
                                size = 44.dp,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }

                    Text("How it moves: ${details.moveRule}", style = MaterialTheme.typography.bodyMedium)
                    Text("How it captures: ${details.captureRule}", style = MaterialTheme.typography.bodyMedium)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Rule & Limit: ${details.limitTip}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Interactive sandbox board
            Text(
                text = "Tap any green dot below to test moving & capturing!",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            ChessBoardView(
                position = position,
                selectedSquare = selectedSquare,
                legalMoves = legalMoves,
                boardTheme = boardTheme,
                showHints = true,
                onSquareTapped = { tapped ->
                    val move = legalMoves.firstOrNull { it.to == tapped }
                    if (move != null) {
                        val applied = ChessEngine.applyMove(position, move.copy(promotion = PieceType.QUEEN))
                        // Keep White's turn in sandbox so the user can keep testing moves!
                        position = applied.copy(sideToMove = PieceColor.WHITE)
                        selectedSquare = move.to
                    } else {
                        val p = position.pieceAt(tapped)
                        if (p != null && p.color == PieceColor.WHITE) {
                            selectedSquare = tapped
                        } else {
                            selectedSquare = null
                        }
                    }
                },
                modifier = Modifier.widthIn(max = 420.dp)
            )

            Button(
                onClick = {
                    val resetPos = ChessPosition.fromFen(details.sandboxFen)
                    position = resetPos
                    selectedSquare = findFirstWhitePieceSquare(resetPos)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("piece_guide_reset")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Reset Playground")
            }
        }
    }
}

private fun findFirstWhitePieceSquare(position: ChessPosition): Square? {
    for (i in 0 until 64) {
        if (position.board[i]?.color == PieceColor.WHITE) return Square.fromIndex(i)
    }
    return null
}
