package com.example.chess

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(
    val displayName: String,
    val nickname: String,
    val pointValue: Int,
    val fenChar: Char,
    val sanLetter: String,
    val shortSummary: String
) {
    PAWN(
        displayName = "Pawn",
        nickname = "Brave Foot Soldier",
        pointValue = 1,
        fenChar = 'p',
        sanLetter = "",
        shortSummary = "Moves 1 square forward (or 2 on its very first turn) and captures 1 square diagonally forward."
    ),
    KNIGHT(
        displayName = "Knight",
        nickname = "Jumping Hero",
        pointValue = 3,
        fenChar = 'n',
        sanLetter = "N",
        shortSummary = "Leaps in an L-shape (2 squares one way, 1 square sideways). The ONLY piece that jumps over others!"
    ),
    BISHOP(
        displayName = "Bishop",
        nickname = "Diagonal Sniper",
        pointValue = 3,
        fenChar = 'b',
        sanLetter = "B",
        shortSummary = "Slides diagonally as far as you want! One Bishop stays on light squares, the other on dark squares."
    ),
    ROOK(
        displayName = "Rook",
        nickname = "Castle Tower",
        pointValue = 5,
        fenChar = 'r',
        sanLetter = "R",
        shortSummary = "Zooms straight up, down, left, or right across the whole board until it hits a piece or the edge."
    ),
    QUEEN(
        displayName = "Queen",
        nickname = "Super Royal",
        pointValue = 9,
        fenChar = 'q',
        sanLetter = "Q",
        shortSummary = "The strongest piece! Combines the Rook and Bishop to glide straight OR diagonally any distance."
    ),
    KING(
        displayName = "King",
        nickname = "Royal Leader",
        pointValue = 0,
        fenChar = 'k',
        sanLetter = "K",
        shortSummary = "Moves 1 square in any direction, but can NEVER step into danger. Protect your King at all costs!"
    )
}

data class ChessPiece(
    val type: PieceType,
    val color: PieceColor
) {
    fun toFenChar(): Char = if (color == PieceColor.WHITE) type.fenChar.uppercaseChar() else type.fenChar

    companion object {
        fun fromFenChar(ch: Char): ChessPiece? {
            val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            val type = when (ch.lowercaseChar()) {
                'p' -> PieceType.PAWN
                'n' -> PieceType.KNIGHT
                'b' -> PieceType.BISHOP
                'r' -> PieceType.ROOK
                'q' -> PieceType.QUEEN
                'k' -> PieceType.KING
                else -> return null
            }
            return ChessPiece(type, color)
        }
    }
}

/**
 * Board square where row 0 = rank 8 (top), row 7 = rank 1 (bottom),
 * col 0 = file 'a' (left), col 7 = file 'h' (right).
 */
data class Square(val row: Int, val col: Int) {
    val isValid: Boolean get() = row in 0..7 && col in 0..7
    val index: Int get() = row * 8 + col
    val isLightSquare: Boolean get() = (row + col) % 2 == 0

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }

    companion object {
        fun fromIndex(index: Int): Square = Square(index / 8, index % 8)

        fun fromAlgebraic(notation: String): Square? {
            if (notation.length != 2) return null
            val file = notation[0].lowercaseChar()
            val rank = notation[1]
            if (file !in 'a'..'h' || rank !in '1'..'8') return null
            return Square(row = 8 - (rank - '0'), col = file - 'a')
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isEnPassant: Boolean = false,
    val isCastling: Boolean = false,
    val isCapture: Boolean = false
) {
    fun toUci(): String = buildString {
        append(from.toAlgebraic())
        append(to.toAlgebraic())
        if (promotion != null) append(promotion.fenChar)
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFenString(): String = buildString {
        if (whiteKingSide) append('K')
        if (whiteQueenSide) append('Q')
        if (blackKingSide) append('k')
        if (blackQueenSide) append('q')
        if (isEmpty()) append('-')
    }

    companion object {
        fun fromFenString(str: String): CastlingRights {
            if (str == "-") return CastlingRights(false, false, false, false)
            return CastlingRights(
                whiteKingSide = 'K' in str,
                whiteQueenSide = 'Q' in str,
                blackKingSide = 'k' in str,
                blackQueenSide = 'q' in str
            )
        }
    }
}

enum class GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_INSUFFICIENT_MATERIAL
}

data class ChessPosition(
    val board: List<ChessPiece?>,
    val sideToMove: PieceColor = PieceColor.WHITE,
    val castlingRights: CastlingRights = CastlingRights(),
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1
) {
    fun pieceAt(square: Square): ChessPiece? =
        if (square.isValid) board[square.index] else null

    fun pieceAt(row: Int, col: Int): ChessPiece? =
        if (row in 0..7 && col in 0..7) board[row * 8 + col] else null

    fun toFen(): String {
        val rows = (0..7).joinToString("/") { row ->
            buildString {
                var empty = 0
                for (col in 0..7) {
                    val p = pieceAt(row, col)
                    if (p == null) {
                        empty++
                    } else {
                        if (empty > 0) {
                            append(empty)
                            empty = 0
                        }
                        append(p.toFenChar())
                    }
                }
                if (empty > 0) append(empty)
            }
        }
        val turn = if (sideToMove == PieceColor.WHITE) "w" else "b"
        val castling = castlingRights.toFenString()
        val ep = enPassantTarget?.toAlgebraic() ?: "-"
        return "$rows $turn $castling $ep $halfMoveClock $fullMoveNumber"
    }

    companion object {
        const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        fun starting(): ChessPosition = fromFen(STARTING_FEN)

        fun fromFen(fen: String): ChessPosition {
            val parts = fen.trim().split(Regex("\\s+"))
            require(parts.isNotEmpty()) { "Invalid FEN: empty" }
            val cells = MutableList<ChessPiece?>(64) { null }
            val ranks = parts[0].split("/")
            require(ranks.size == 8) { "Invalid FEN board ranks: ${parts[0]}" }
            for (row in 0..7) {
                var col = 0
                for (ch in ranks[row]) {
                    if (ch.isDigit()) {
                        col += ch.digitToInt()
                    } else {
                        require(col in 0..7) { "Invalid FEN column overflow at row $row" }
                        cells[row * 8 + col] = ChessPiece.fromFenChar(ch)
                        col++
                    }
                }
                require(col == 8) { "Invalid FEN rank length at row $row" }
            }
            val side = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
            val castling = CastlingRights.fromFenString(parts.getOrNull(2) ?: "-")
            val ep = parts.getOrNull(3)?.let { if (it == "-") null else Square.fromAlgebraic(it) }
            val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1
            return ChessPosition(
                board = cells,
                sideToMove = side,
                castlingRights = castling,
                enPassantTarget = ep,
                halfMoveClock = halfMove,
                fullMoveNumber = fullMove
            )
        }
    }
}
