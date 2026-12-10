package com.example.chess

import kotlin.math.abs

object ChessEngine {

    private val knightOffsets = listOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1
    )
    private val bishopDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
    private val rookDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val kingDirs = bishopDirs + rookDirs

    fun findKing(position: ChessPosition, color: PieceColor): Square? {
        for (i in 0 until 64) {
            val piece = position.board[i]
            if (piece != null && piece.color == color && piece.type == PieceType.KING) {
                return Square.fromIndex(i)
            }
        }
        return null
    }

    fun isSquareAttacked(position: ChessPosition, target: Square, byColor: PieceColor): Boolean {
        // 1. Pawns
        val pawnSourceRow = if (byColor == PieceColor.WHITE) target.row + 1 else target.row - 1
        for (dc in listOf(-1, 1)) {
            val sq = Square(pawnSourceRow, target.col + dc)
            val p = position.pieceAt(sq)
            if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
        }

        // 2. Knights
        for ((dr, dc) in knightOffsets) {
            val sq = Square(target.row + dr, target.col + dc)
            val p = position.pieceAt(sq)
            if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
        }

        // 3. King
        for ((dr, dc) in kingDirs) {
            val sq = Square(target.row + dr, target.col + dc)
            val p = position.pieceAt(sq)
            if (p != null && p.color == byColor && p.type == PieceType.KING) return true
        }

        // 4. Bishops / Queens (diagonals)
        for ((dr, dc) in bishopDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = position.pieceAt(r, c)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        // 5. Rooks / Queens (orthogonals)
        for ((dr, dc) in rookDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = position.pieceAt(r, c)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    fun isKingInCheck(position: ChessPosition, color: PieceColor): Boolean {
        val kingSquare = findKing(position, color) ?: return false
        return isSquareAttacked(position, kingSquare, color.opposite())
    }

    fun legalMovesFrom(position: ChessPosition, from: Square): List<ChessMove> {
        val piece = position.pieceAt(from) ?: return emptyList()
        if (piece.color != position.sideToMove) return emptyList()
        val pseudo = generatePseudoMovesForPiece(position, from, piece)
        return pseudo.filter { move ->
            val next = applyMoveUnchecked(position, move)
            val king = findKing(next, piece.color)
            king == null || !isSquareAttacked(next, king, piece.color.opposite())
        }
    }

    fun allLegalMoves(position: ChessPosition): List<ChessMove> {
        val result = ArrayList<ChessMove>(40)
        for (i in 0 until 64) {
            val piece = position.board[i]
            if (piece != null && piece.color == position.sideToMove) {
                val from = Square.fromIndex(i)
                val pseudo = generatePseudoMovesForPiece(position, from, piece)
                for (move in pseudo) {
                    val next = applyMoveUnchecked(position, move)
                    val king = findKing(next, piece.color)
                    if (king == null || !isSquareAttacked(next, king, piece.color.opposite())) {
                        result.add(move)
                    }
                }
            }
        }
        return result
    }

    /**
     * Generates raw geometric movement squares for a piece ignoring sideToMove/king safety,
     * useful for Sandbox "Piece Playground" lessons that don't have Kings on the board.
     */
    fun sandboxMovesFrom(position: ChessPosition, from: Square): List<ChessMove> {
        val piece = position.pieceAt(from) ?: return emptyList()
        val hasKing = findKing(position, piece.color) != null
        val pseudo = generatePseudoMovesForPiece(position, from, piece)
        if (!hasKing) return pseudo
        return pseudo.filter { move ->
            val next = applyMoveUnchecked(position, move)
            val king = findKing(next, piece.color)
            king == null || !isSquareAttacked(next, king, piece.color.opposite())
        }
    }

    private fun generatePseudoMovesForPiece(
        position: ChessPosition,
        from: Square,
        piece: ChessPiece
    ): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        val color = piece.color
        val enemy = color.opposite()

        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (color == PieceColor.WHITE) -1 else 1
                val startRow = if (color == PieceColor.WHITE) 6 else 1
                val promoRow = if (color == PieceColor.WHITE) 0 else 7

                val oneStep = Square(from.row + dir, from.col)
                if (oneStep.isValid && position.pieceAt(oneStep) == null) {
                    if (oneStep.row == promoRow) {
                        for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                            moves.add(ChessMove(from, oneStep, promotion = promo))
                        }
                    } else {
                        moves.add(ChessMove(from, oneStep))
                        val twoStep = Square(from.row + dir * 2, from.col)
                        if (from.row == startRow && twoStep.isValid && position.pieceAt(twoStep) == null) {
                            moves.add(ChessMove(from, twoStep))
                        }
                    }
                }

                // Captures + En Passant
                for (dc in listOf(-1, 1)) {
                    val capSq = Square(from.row + dir, from.col + dc)
                    if (!capSq.isValid) continue
                    val targetPiece = position.pieceAt(capSq)
                    if (targetPiece != null && targetPiece.color == enemy) {
                        if (capSq.row == promoRow) {
                            for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
                                moves.add(ChessMove(from, capSq, promotion = promo, isCapture = true))
                            }
                        } else {
                            moves.add(ChessMove(from, capSq, isCapture = true))
                        }
                    } else if (position.enPassantTarget == capSq) {
                        val epVictimSq = Square(from.row, capSq.col)
                        val epVictim = position.pieceAt(epVictimSq)
                        if (epVictim != null && epVictim.color == enemy && epVictim.type == PieceType.PAWN) {
                            moves.add(ChessMove(from, capSq, isEnPassant = true, isCapture = true))
                        }
                    }
                }
            }

            PieceType.KNIGHT -> {
                for ((dr, dc) in knightOffsets) {
                    val to = Square(from.row + dr, from.col + dc)
                    if (!to.isValid) continue
                    val target = position.pieceAt(to)
                    if (target == null) {
                        moves.add(ChessMove(from, to))
                    } else if (target.color == enemy) {
                        moves.add(ChessMove(from, to, isCapture = true))
                    }
                }
            }

            PieceType.BISHOP -> addSlidingMoves(position, from, color, bishopDirs, moves)
            PieceType.ROOK -> addSlidingMoves(position, from, color, rookDirs, moves)
            PieceType.QUEEN -> addSlidingMoves(position, from, color, kingDirs, moves)

            PieceType.KING -> {
                for ((dr, dc) in kingDirs) {
                    val to = Square(from.row + dr, from.col + dc)
                    if (!to.isValid) continue
                    val target = position.pieceAt(to)
                    if (target == null) {
                        moves.add(ChessMove(from, to))
                    } else if (target.color == enemy) {
                        moves.add(ChessMove(from, to, isCapture = true))
                    }
                }

                // Castling
                val homeRow = if (color == PieceColor.WHITE) 7 else 0
                if (from.row == homeRow && from.col == 4 && !isSquareAttacked(position, from, enemy)) {
                    val canKingSide = if (color == PieceColor.WHITE) position.castlingRights.whiteKingSide else position.castlingRights.blackKingSide
                    if (canKingSide) {
                        val rookSq = Square(homeRow, 7)
                        val rook = position.pieceAt(rookSq)
                        val fSq = Square(homeRow, 5)
                        val gSq = Square(homeRow, 6)
                        if (rook?.type == PieceType.ROOK && rook.color == color &&
                            position.pieceAt(fSq) == null && position.pieceAt(gSq) == null &&
                            !isSquareAttacked(position, fSq, enemy) &&
                            !isSquareAttacked(position, gSq, enemy)
                        ) {
                            moves.add(ChessMove(from, gSq, isCastling = true))
                        }
                    }
                    val canQueenSide = if (color == PieceColor.WHITE) position.castlingRights.whiteQueenSide else position.castlingRights.blackQueenSide
                    if (canQueenSide) {
                        val rookSq = Square(homeRow, 0)
                        val rook = position.pieceAt(rookSq)
                        val dSq = Square(homeRow, 3)
                        val cSq = Square(homeRow, 2)
                        val bSq = Square(homeRow, 1)
                        if (rook?.type == PieceType.ROOK && rook.color == color &&
                            position.pieceAt(dSq) == null && position.pieceAt(cSq) == null && position.pieceAt(bSq) == null &&
                            !isSquareAttacked(position, dSq, enemy) &&
                            !isSquareAttacked(position, cSq, enemy)
                        ) {
                            moves.add(ChessMove(from, cSq, isCastling = true))
                        }
                    }
                }
            }
        }

        return moves
    }

    private fun addSlidingMoves(
        position: ChessPosition,
        from: Square,
        color: PieceColor,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        val enemy = color.opposite()
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val to = Square(r, c)
                val target = position.pieceAt(to)
                if (target == null) {
                    out.add(ChessMove(from, to))
                } else {
                    if (target.color == enemy) {
                        out.add(ChessMove(from, to, isCapture = true))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    fun applyMove(position: ChessPosition, move: ChessMove): ChessPosition =
        applyMoveUnchecked(position, move)

    private fun applyMoveUnchecked(position: ChessPosition, move: ChessMove): ChessPosition {
        val movingPiece = position.pieceAt(move.from) ?: return position
        val newBoard = position.board.toMutableList()
        val capturedPiece = position.pieceAt(move.to)

        // Move piece (or promote)
        newBoard[move.from.index] = null
        newBoard[move.to.index] = if (move.promotion != null) {
            ChessPiece(move.promotion, movingPiece.color)
        } else {
            movingPiece
        }

        // En passant capture removal
        if (move.isEnPassant) {
            val capturedPawnSq = Square(move.from.row, move.to.col)
            newBoard[capturedPawnSq.index] = null
        }

        // Castling rook shift
        if (move.isCastling) {
            val row = move.from.row
            if (move.to.col == 6) {
                val rook = newBoard[Square(row, 7).index]
                newBoard[Square(row, 7).index] = null
                newBoard[Square(row, 5).index] = rook
            } else if (move.to.col == 2) {
                val rook = newBoard[Square(row, 0).index]
                newBoard[Square(row, 0).index] = null
                newBoard[Square(row, 3).index] = rook
            }
        }

        // Update castling rights
        var rights = position.castlingRights
        if (movingPiece.type == PieceType.KING) {
            rights = if (movingPiece.color == PieceColor.WHITE) {
                rights.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                rights.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        if (movingPiece.type == PieceType.ROOK) {
            rights = updateCastlingForRookSquare(rights, move.from)
        }
        if (capturedPiece?.type == PieceType.ROOK) {
            rights = updateCastlingForRookSquare(rights, move.to)
        }

        // Update en passant square
        val newEp = if (movingPiece.type == PieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val newHalfMove = if (movingPiece.type == PieceType.PAWN || move.isCapture || capturedPiece != null) {
            0
        } else {
            position.halfMoveClock + 1
        }
        val newFullMove = if (position.sideToMove == PieceColor.BLACK) {
            position.fullMoveNumber + 1
        } else {
            position.fullMoveNumber
        }

        return ChessPosition(
            board = newBoard,
            sideToMove = position.sideToMove.opposite(),
            castlingRights = rights,
            enPassantTarget = newEp,
            halfMoveClock = newHalfMove,
            fullMoveNumber = newFullMove
        )
    }

    private fun updateCastlingForRookSquare(rights: CastlingRights, sq: Square): CastlingRights =
        when (sq) {
            Square(7, 7) -> rights.copy(whiteKingSide = false)
            Square(7, 0) -> rights.copy(whiteQueenSide = false)
            Square(0, 7) -> rights.copy(blackKingSide = false)
            Square(0, 0) -> rights.copy(blackQueenSide = false)
            else -> rights
        }

    fun evaluateStatus(position: ChessPosition): GameStatus {
        val legalMoves = allLegalMoves(position)
        val inCheck = isKingInCheck(position, position.sideToMove)
        if (legalMoves.isEmpty()) {
            return if (inCheck) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (position.halfMoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE
        if (isInsufficientMaterial(position)) return GameStatus.DRAW_INSUFFICIENT_MATERIAL
        return if (inCheck) GameStatus.CHECK else GameStatus.IN_PROGRESS
    }

    fun isInsufficientMaterial(position: ChessPosition): Boolean {
        val pieces = position.board.filterNotNull()
        val nonKings = pieces.filter { it.type != PieceType.KING }
        if (nonKings.isEmpty()) return true
        if (nonKings.size == 1 && (nonKings[0].type == PieceType.BISHOP || nonKings[0].type == PieceType.KNIGHT)) {
            return true
        }
        if (nonKings.size == 2 && nonKings.all { it.type == PieceType.BISHOP }) {
            // Two bishops on same color squares
            val bishopSquares = position.board.mapIndexedNotNull { idx, p ->
                if (p?.type == PieceType.BISHOP) Square.fromIndex(idx).isLightSquare else null
            }
            if (bishopSquares.size == 2 && bishopSquares[0] == bishopSquares[1]) return true
        }
        return false
    }

    fun findMoveByUci(position: ChessPosition, uci: String): ChessMove? {
        val normalized = uci.trim().lowercase()
        return allLegalMoves(position).firstOrNull { it.toUci() == normalized }
            ?: sandboxMovesForUci(position, normalized)
    }

    private fun sandboxMovesForUci(position: ChessPosition, uci: String): ChessMove? {
        if (uci.length < 4) return null
        val from = Square.fromAlgebraic(uci.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(uci.substring(2, 4)) ?: return null
        val promo = uci.getOrNull(4)?.let { ch ->
            PieceType.entries.firstOrNull { it.fenChar == ch }
        }
        return sandboxMovesFrom(position, from).firstOrNull {
            it.to == to && (promo == null || it.promotion == promo)
        }
    }

    fun toSan(position: ChessPosition, move: ChessMove): String {
        if (move.isCastling) {
            val base = if (move.to.col == 6) "O-O" else "O-O-O"
            val after = applyMove(position, move)
            val status = evaluateStatus(after)
            return base + when (status) {
                GameStatus.CHECKMATE -> "#"
                GameStatus.CHECK -> "+"
                else -> ""
            }
        }
        val piece = position.pieceAt(move.from) ?: return move.toUci()
        val sb = StringBuilder()
        if (piece.type == PieceType.PAWN) {
            if (move.isCapture) {
                sb.append('a' + move.from.col)
                sb.append('x')
            }
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) {
                sb.append('=').append(move.promotion.sanLetter)
            }
        } else {
            sb.append(piece.type.sanLetter)
            // Disambiguation if another identical piece can reach move.to
            val others = allLegalMoves(position).filter {
                it.to == move.to && it.from != move.from && position.pieceAt(it.from)?.type == piece.type
            }
            if (others.isNotEmpty()) {
                val sameCol = others.any { it.from.col == move.from.col }
                val sameRow = others.any { it.from.row == move.from.row }
                if (!sameCol) {
                    sb.append('a' + move.from.col)
                } else if (!sameRow) {
                    sb.append(8 - move.from.row)
                } else {
                    sb.append(move.from.toAlgebraic())
                }
            }
            if (move.isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }

        val after = applyMove(position, move)
        when (evaluateStatus(after)) {
            GameStatus.CHECKMATE -> sb.append('#')
            GameStatus.CHECK -> sb.append('+')
            else -> Unit
        }
        return sb.toString()
    }

    fun capturedMaterial(position: ChessPosition): Pair<List<PieceType>, List<PieceType>> {
        val startingCounts = mapOf(
            PieceType.QUEEN to 1,
            PieceType.ROOK to 2,
            PieceType.BISHOP to 2,
            PieceType.KNIGHT to 2,
            PieceType.PAWN to 8
        )
        val whiteCurrent = mutableMapOf<PieceType, Int>()
        val blackCurrent = mutableMapOf<PieceType, Int>()
        for (p in position.board.filterNotNull()) {
            if (p.type == PieceType.KING) continue
            if (p.color == PieceColor.WHITE) {
                whiteCurrent[p.type] = (whiteCurrent[p.type] ?: 0) + 1
            } else {
                blackCurrent[p.type] = (blackCurrent[p.type] ?: 0) + 1
            }
        }
        val capturedWhite = mutableListOf<PieceType>()
        val capturedBlack = mutableListOf<PieceType>()
        for ((type, maxCount) in startingCounts) {
            val missingWhite = (maxCount - (whiteCurrent[type] ?: 0)).coerceAtLeast(0)
            repeat(missingWhite) { capturedWhite.add(type) }
            val missingBlack = (maxCount - (blackCurrent[type] ?: 0)).coerceAtLeast(0)
            repeat(missingBlack) { capturedBlack.add(type) }
        }
        return capturedWhite to capturedBlack
    }

    fun materialAdvantageWhite(position: ChessPosition): Int {
        var score = 0
        for (p in position.board.filterNotNull()) {
            val v = p.type.pointValue
            score += if (p.color == PieceColor.WHITE) v else -v
        }
        return score
    }
}
