package com.example.chess

import kotlin.random.Random

data class ChessBot(
    val id: String,
    val name: String,
    val title: String,
    val rating: Int,
    val searchDepth: Int,
    val mistakeChance: Float,
    val greeting: String,
    val pieceBadge: PieceType
)

object ChessBots {
    val allBots = listOf(
        ChessBot(
            id = "bot_pip",
            name = "Pip the Pawn",
            title = "Friendly Beginner",
            rating = 400,
            searchDepth = 1,
            mistakeChance = 0.45f,
            greeting = "Hi! I'm still practicing too. Let's have fun and watch out for my pawns!",
            pieceBadge = PieceType.PAWN
        ),
        ChessBot(
            id = "bot_barnaby",
            name = "Barnaby the Knight",
            title = "L-Jump Trickster",
            rating = 750,
            searchDepth = 2,
            mistakeChance = 0.22f,
            greeting = "Boing! I love hopping over pieces and setting up Knight forks!",
            pieceBadge = PieceType.KNIGHT
        ),
        ChessBot(
            id = "bot_clara",
            name = "Clara the Bishop",
            title = "Diagonal Explorer",
            rating = 1050,
            searchDepth = 2,
            mistakeChance = 0.06f,
            greeting = "I watch long diagonals closely. Keep your pieces protected!",
            pieceBadge = PieceType.BISHOP
        ),
        ChessBot(
            id = "bot_captain",
            name = "Captain Rook",
            title = "Castle Tactician",
            rating = 1350,
            searchDepth = 3,
            mistakeChance = 0.02f,
            greeting = "My towers control open files. Show me your sharpest tactics!",
            pieceBadge = PieceType.ROOK
        ),
        ChessBot(
            id = "bot_aurelia",
            name = "Queen Aurelia",
            title = "Grand Champion",
            rating = 1650,
            searchDepth = 3,
            mistakeChance = 0.0f,
            greeting = "Welcome, challenger! Bring your best strategy to the royal board.",
            pieceBadge = PieceType.QUEEN
        )
    )
}

object ChessAi {

    private val pawnTable = intArrayOf(
         0,  0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        10, 10, 20, 30, 30, 20, 10, 10,
         5,  5, 10, 27, 27, 10,  5,  5,
         0,  0,  0, 24, 24,  0,  0,  0,
         5, -5,-10,  0,  0,-10, -5,  5,
         5, 10, 10,-22,-22, 10, 10,  5,
         0,  0,  0,  0,  0,  0,  0,  0
    )

    private val knightTable = intArrayOf(
        -50,-40,-30,-30,-30,-30,-40,-50,
        -40,-20,  0,  0,  0,  0,-20,-40,
        -30,  0, 10, 15, 15, 10,  0,-30,
        -30,  5, 15, 20, 20, 15,  5,-30,
        -30,  0, 15, 20, 20, 15,  0,-30,
        -30,  5, 10, 15, 15, 10,  5,-30,
        -40,-20,  0,  5,  5,  0,-20,-40,
        -50,-40,-30,-30,-30,-30,-40,-50
    )

    private val bishopTable = intArrayOf(
        -20,-10,-10,-10,-10,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  8, 12, 12,  8,  0,-10,
        -10,  5,  8, 12, 12,  8,  5,-10,
        -10,  0, 12, 12, 12, 12,  0,-10,
        -10, 10, 10, 10, 10, 10, 10,-10,
        -10,  5,  0,  0,  0,  0,  5,-10,
        -20,-10,-10,-10,-10,-10,-10,-20
    )

    private val rookTable = intArrayOf(
         0,  0,  0,  0,  0,  0,  0,  0,
         5, 12, 12, 12, 12, 12, 12,  5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
        -5,  0,  0,  0,  0,  0,  0, -5,
         0,  0,  0,  6,  6,  0,  0,  0
    )

    private val queenTable = intArrayOf(
        -20,-10,-10, -5, -5,-10,-10,-20,
        -10,  0,  0,  0,  0,  0,  0,-10,
        -10,  0,  5,  5,  5,  5,  0,-10,
         -5,  0,  5,  5,  5,  5,  0, -5,
          0,  0,  5,  5,  5,  5,  0, -5,
        -10,  5,  5,  5,  5,  5,  0,-10,
        -10,  0,  5,  0,  0,  0,  0,-10,
        -20,-10,-10, -5, -5,-10,-10,-20
    )

    private val kingMiddleTable = intArrayOf(
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -30,-40,-40,-50,-50,-40,-40,-30,
        -20,-30,-30,-40,-40,-30,-30,-20,
        -10,-20,-20,-20,-20,-20,-20,-10,
         20, 20,  0,  0,  0,  0, 20, 20,
         20, 30, 10,  0,  0, 10, 30, 20
    )

    fun chooseBotMove(position: ChessPosition, bot: ChessBot): ChessMove? {
        val legal = ChessEngine.allLegalMoves(position)
        if (legal.isEmpty()) return null
        if (legal.size == 1) return legal[0]

        // Playful novice mistakes for beginner bots
        if (bot.mistakeChance > 0f && Random.nextFloat() < bot.mistakeChance) {
            val topSubset = scoreAndSortMoves(position, legal)
            val pickPool = topSubset.take(minOf(4, topSubset.size))
            return pickPool.random().first
        }

        return findBestMove(position, depth = bot.searchDepth)
    }

    fun findBestMove(position: ChessPosition, depth: Int = 3): ChessMove? {
        val legal = orderMoves(position, ChessEngine.allLegalMoves(position))
        if (legal.isEmpty()) return null

        val maximizing = position.sideToMove == PieceColor.WHITE
        var bestMove = legal.first()
        var bestScore = if (maximizing) Int.MIN_VALUE / 2 else Int.MAX_VALUE / 2
        var alpha = Int.MIN_VALUE / 2
        var beta = Int.MAX_VALUE / 2

        for (move in legal) {
            val next = ChessEngine.applyMove(position, move)
            val score = alphaBeta(next, depth - 1, alpha, beta, !maximizing)
            if (maximizing) {
                if (score > bestScore) {
                    bestScore = score
                    bestMove = move
                }
                if (score > alpha) alpha = score
            } else {
                if (score < bestScore) {
                    bestScore = score
                    bestMove = move
                }
                if (score < beta) beta = score
            }
        }
        return bestMove
    }

    private fun scoreAndSortMoves(position: ChessPosition, moves: List<ChessMove>): List<Pair<ChessMove, Int>> {
        val maximizing = position.sideToMove == PieceColor.WHITE
        val scored = moves.map { move ->
            val next = ChessEngine.applyMove(position, move)
            move to evaluatePosition(next)
        }
        return if (maximizing) scored.sortedByDescending { it.second } else scored.sortedBy { it.second }
    }

    private fun alphaBeta(
        position: ChessPosition,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        maximizing: Boolean
    ): Int {
        val legal = ChessEngine.allLegalMoves(position)
        if (legal.isEmpty()) {
            return if (ChessEngine.isKingInCheck(position, position.sideToMove)) {
                // Prefer faster checkmates
                if (position.sideToMove == PieceColor.WHITE) -90000 - depth * 100 else 90000 + depth * 100
            } else {
                0 // Stalemate
            }
        }
        if (depth <= 0) {
            return quiescenceCaptures(position, alphaInit, betaInit, maximizing, 2)
        }

        var alpha = alphaInit
        var beta = betaInit
        val ordered = orderMoves(position, legal)

        if (maximizing) {
            var value = Int.MIN_VALUE / 2
            for (move in ordered) {
                val next = ChessEngine.applyMove(position, move)
                val child = alphaBeta(next, depth - 1, alpha, beta, false)
                if (child > value) value = child
                if (value > alpha) alpha = value
                if (alpha >= beta) break
            }
            return value
        } else {
            var value = Int.MAX_VALUE / 2
            for (move in ordered) {
                val next = ChessEngine.applyMove(position, move)
                val child = alphaBeta(next, depth - 1, alpha, beta, true)
                if (child < value) value = child
                if (value < beta) beta = value
                if (alpha >= beta) break
            }
            return value
        }
    }

    private fun quiescenceCaptures(
        position: ChessPosition,
        alphaInit: Int,
        betaInit: Int,
        maximizing: Boolean,
        capDepth: Int
    ): Int {
        val standPat = evaluatePosition(position)
        if (capDepth <= 0) return standPat

        var alpha = alphaInit
        var beta = betaInit
        if (maximizing) {
            if (standPat >= beta) return beta
            if (standPat > alpha) alpha = standPat
            val captures = orderMoves(position, ChessEngine.allLegalMoves(position).filter { it.isCapture || it.promotion != null })
            for (move in captures) {
                val score = quiescenceCaptures(ChessEngine.applyMove(position, move), alpha, beta, false, capDepth - 1)
                if (score >= beta) return beta
                if (score > alpha) alpha = score
            }
            return alpha
        } else {
            if (standPat <= alpha) return alpha
            if (standPat < beta) beta = standPat
            val captures = orderMoves(position, ChessEngine.allLegalMoves(position).filter { it.isCapture || it.promotion != null })
            for (move in captures) {
                val score = quiescenceCaptures(ChessEngine.applyMove(position, move), alpha, beta, true, capDepth - 1)
                if (score <= alpha) return alpha
                if (score < beta) beta = score
            }
            return beta
        }
    }

    private fun orderMoves(position: ChessPosition, moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { move ->
            var score = 0
            val mover = position.pieceAt(move.from)
            val victim = position.pieceAt(move.to)
            if (victim != null) {
                score += 1000 + victim.type.pointValue * 100 - (mover?.type?.pointValue ?: 0)
            }
            if (move.promotion != null) {
                score += 900 + move.promotion.pointValue * 80
            }
            if (move.isCastling) score += 120
            score
        }
    }

    fun evaluatePosition(position: ChessPosition): Int {
        var score = 0
        for (i in 0 until 64) {
            val piece = position.board[i] ?: continue
            val baseValue = when (piece.type) {
                PieceType.PAWN -> 100
                PieceType.KNIGHT -> 320
                PieceType.BISHOP -> 335
                PieceType.ROOK -> 500
                PieceType.QUEEN -> 900
                PieceType.KING -> 0
            }
            val row = i / 8
            val col = i % 8
            val tableIdx = if (piece.color == PieceColor.WHITE) row * 8 + col else (7 - row) * 8 + col
            val positional = when (piece.type) {
                PieceType.PAWN -> pawnTable[tableIdx]
                PieceType.KNIGHT -> knightTable[tableIdx]
                PieceType.BISHOP -> bishopTable[tableIdx]
                PieceType.ROOK -> rookTable[tableIdx]
                PieceType.QUEEN -> queenTable[tableIdx]
                PieceType.KING -> kingMiddleTable[tableIdx]
            }
            val total = baseValue + positional
            score += if (piece.color == PieceColor.WHITE) total else -total
        }
        return score
    }

    /**
     * Helpful beginner coach tip during AI matches!
     */
    fun generateCoachFeedback(position: ChessPosition, playerColor: PieceColor): String {
        val status = ChessEngine.evaluateStatus(position)
        if (status == GameStatus.CHECK && position.sideToMove == playerColor) {
            return "Watch out — your King is in Check! Capture the attacker, block the path, or move your King to safety."
        }
        val playerMoves = ChessEngine.allLegalMoves(position)
        if (position.sideToMove == playerColor) {
            val mateMove = playerMoves.firstOrNull {
                ChessEngine.evaluateStatus(ChessEngine.applyMove(position, it)) == GameStatus.CHECKMATE
            }
            if (mateMove != null) {
                return "Psst! There is a Checkmate move right now! Look closely at the enemy King."
            }
            // Warn if player's valuable piece is currently hanging
            val enemy = playerColor.opposite()
            for (i in 0 until 64) {
                val p = position.board[i] ?: continue
                if (p.color == playerColor && p.type.pointValue >= 3) {
                    val sq = Square.fromIndex(i)
                    if (ChessEngine.isSquareAttacked(position, sq, enemy) &&
                        !ChessEngine.isSquareAttacked(position, sq, playerColor)
                    ) {
                        return "Heads up! Your ${p.type.displayName} on ${sq.toAlgebraic()} is undefended and under attack!"
                    }
                }
            }
        }
        return "Look for undefended pieces, control the center squares, and keep your King tucked safely away!"
    }
}
