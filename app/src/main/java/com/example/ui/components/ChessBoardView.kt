package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.ChessPosition
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.firebase.BoardThemeOption
import com.example.ui.theme.toPalette

@Composable
fun ChessBoardView(
    position: ChessPosition,
    selectedSquare: Square?,
    legalMoves: List<ChessMove>,
    onSquareTapped: (Square) -> Unit,
    modifier: Modifier = Modifier,
    boardTheme: BoardThemeOption = BoardThemeOption.WOOD,
    flipped: Boolean = false,
    showHints: Boolean = true,
    lastMove: ChessMove? = null,
    highlightSquares: Set<Square> = emptySet(),
    hintSquares: Set<Square> = emptySet(),
    checkedKingSquare: Square? = null
) {
    val palette = boardTheme.toPalette()
    val legalTargets = legalMoves.associateBy { it.to }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .border(3.dp, palette.borderColor, RoundedCornerShape(14.dp))
            .background(palette.borderColor)
    ) {
        val boardSize = maxWidth
        val squareSize = boardSize / 8f
        val showCoords = boardSize >= 200.dp

        Column(modifier = Modifier.fillMaxSize()) {
            for (displayRow in 0..7) {
                val actualRow = if (flipped) 7 - displayRow else displayRow
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (displayCol in 0..7) {
                        val actualCol = if (flipped) 7 - displayCol else displayCol
                        val sq = Square(actualRow, actualCol)
                        val piece = position.pieceAt(sq)
                        val moveForSquare = legalTargets[sq]
                        val isSelected = selectedSquare == sq
                        val isLastMove = lastMove != null && (lastMove.from == sq || lastMove.to == sq)
                        val isGuideHighlight = sq in highlightSquares
                        val isHint = sq in hintSquares
                        val isCheckedKing = sq == checkedKingSquare

                        val baseColor = if (sq.isLightSquare) palette.lightSquare else palette.darkSquare
                        val labelColor = if (sq.isLightSquare) palette.labelOnLight else palette.labelOnDark

                        val targetTint = when {
                            isCheckedKing -> Color(0xFFE5534B)
                            isSelected -> Color(0xFFF6C244)
                            isHint -> Color(0xFF43B97F)
                            isLastMove -> baseColor.copy(
                                red = (baseColor.red * 0.85f + 0.15f).coerceAtMost(1f),
                                green = (baseColor.green * 0.90f + 0.10f).coerceAtMost(1f),
                                blue = (baseColor.blue * 0.65f).coerceAtLeast(0f)
                            )
                            isGuideHighlight -> Color(0xFFFFD873)
                            else -> baseColor
                        }
                        val animatedBg by animateColorAsState(targetValue = targetTint, label = "sqBg")

                        val pieceLabel = piece?.let { "${it.color.name.lowercase()} ${it.type.displayName}" } ?: "empty"

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(animatedBg)
                                .then(
                                    if (isHint) {
                                        Modifier.border(2.5.dp, Color(0xFF1B7A4B))
                                    } else if (isGuideHighlight && !isSelected) {
                                        Modifier.border(1.5.dp, Color(0xFFE09121))
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("board_sq_${sq.toAlgebraic()}")
                                .semantics {
                                    contentDescription = "Square ${sq.toAlgebraic()}, $pieceLabel"
                                }
                                .clickable { onSquareTapped(sq) },
                            contentAlignment = Alignment.Center
                        ) {
                            // Rank number on left edge
                            if (showCoords && displayCol == 0) {
                                Text(
                                    text = (8 - actualRow).toString(),
                                    fontSize = (squareSize.value * 0.20f).coerceIn(8f, 11f).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = labelColor.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 2.dp, top = 1.dp)
                                )
                            }
                            // File letter on bottom edge
                            if (showCoords && displayRow == 7) {
                                Text(
                                    text = ('a' + actualCol).toString(),
                                    fontSize = (squareSize.value * 0.20f).coerceIn(8f, 11f).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = labelColor.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp, bottom = 1.dp)
                                )
                            }

                            // Piece graphic
                            if (piece != null) {
                                ChessPieceGraphic(
                                    piece = piece,
                                    modifier = Modifier
                                        .fillMaxSize(0.84f)
                                )
                            }

                            // Legal move indicator dot or capture ring
                            if (showHints && moveForSquare != null) {
                                val isCaptureVisual = piece != null || moveForSquare.isEnPassant
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    if (isCaptureVisual) {
                                        drawCircle(
                                            color = Color(0xFF1E7E4E).copy(alpha = 0.72f),
                                            radius = size.minDimension * 0.43f,
                                            style = Stroke(width = (size.minDimension * 0.09f).coerceAtLeast(3f))
                                        )
                                    } else {
                                        drawCircle(
                                            color = Color(0xFF1B5E3A).copy(alpha = 0.45f),
                                            radius = size.minDimension * 0.165f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PromotionPickerDialog(
    color: PieceColor,
    onSelectPiece: (PieceType) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Promote Your Pawn!",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Your brave Pawn reached the end of the board! Pick which piece it transforms into:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    options.forEach { pieceType ->
                        Card(
                            onClick = { onSelectPiece(pieceType) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("promote_${pieceType.name.lowercase()}"),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ChessPieceGraphic(
                                    piece = ChessPiece(pieceType, color),
                                    size = 40.dp
                                )
                                Text(
                                    text = pieceType.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = "${pieceType.pointValue} pts",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}
