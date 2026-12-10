package com.example.data

enum class PuzzleDifficulty(val label: String) {
    BEGINNER("Beginner"),
    EXPLORER("Explorer"),
    TACTICIAN("Tactician"),
    MASTER("Master")
}

data class ChessPuzzle(
    val id: String,
    val number: Int,
    val title: String,
    val theme: String,
    val difficulty: PuzzleDifficulty,
    val prompt: String,
    val hintText: String,
    val fen: String,
    /**
     * Alternating player and opponent forced moves in UCI notation (e.g., ["d1d5", "d8d5", "e2e8"]).
     */
    val solutionMovesUci: List<String>,
    val xpReward: Int
)

object ChessPuzzles {
    val puzzles: List<ChessPuzzle> = listOf(
        // --- BEGINNER ---
        ChessPuzzle(
            id = "puz_01",
            number = 1,
            title = "Castle Slam",
            theme = "Back-Rank Mate",
            difficulty = PuzzleDifficulty.BEGINNER,
            prompt = "Black's pawns trapped their own King! Deliver Checkmate in 1 move.",
            hintText = "Look at the top row (rank 8). Which piece can zoom all the way up?",
            fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            solutionMovesUci = listOf("a1a8"),
            xpReward = 25
        ),
        ChessPuzzle(
            id = "puz_02",
            number = 2,
            title = "Royal Helper",
            theme = "Mate in 1",
            difficulty = PuzzleDifficulty.BEGINNER,
            prompt = "Your King guards the f7 & g7 squares. Find the Checkmate in 1 move!",
            hintText = "Slide your Queen onto the back rank where Black's King can't escape.",
            fen = "6k1/1p3p1p/5K2/3Q4/8/8/8/8 w - - 0 1",
            solutionMovesUci = listOf("d5d8"),
            xpReward = 25
        ),
        ChessPuzzle(
            id = "puz_03",
            number = 3,
            title = "Boxed in the Corner",
            theme = "Smothered Mate",
            difficulty = PuzzleDifficulty.BEGINNER,
            prompt = "Black's King is surrounded by its own pieces! Jump with your Knight for Checkmate.",
            hintText = "Knights can jump right over! Look at the f7 square.",
            fen = "6rk/6pp/8/6N1/8/8/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("g5f7"),
            xpReward = 30
        ),
        ChessPuzzle(
            id = "puz_04",
            number = 4,
            title = "Diagonal Powerhouse",
            theme = "Mate in 1",
            difficulty = PuzzleDifficulty.BEGINNER,
            prompt = "Black's Rook sits on f8. Capture it for an instant Checkmate!",
            hintText = "Your Queen on f3 sees straight up the f-file!",
            fen = "5r1k/6pp/8/8/2B5/5Q2/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("f3f8"),
            xpReward = 30
        ),

        // --- EXPLORER ---
        ChessPuzzle(
            id = "puz_05",
            number = 5,
            title = "Knight Double Strike",
            theme = "Royal Fork",
            difficulty = PuzzleDifficulty.EXPLORER,
            prompt = "Attack both Black's King and Rook at the exact same time!",
            hintText = "Move your Knight to c7 to give Check and threaten a8!",
            fen = "r3k3/8/8/3N4/8/8/8/4K3 w - - 0 1",
            solutionMovesUci = listOf("d5c7"),
            xpReward = 35
        ),
        ChessPuzzle(
            id = "puz_06",
            number = 6,
            title = "Queen Across the Board",
            theme = "Queen Fork",
            difficulty = PuzzleDifficulty.EXPLORER,
            prompt = "Check the Black King AND attack the Rook on a4 in a single Queen move!",
            hintText = "Look all the way at the top of the e-file (e8).",
            fen = "6k1/5ppp/8/8/r7/8/4Q3/6K1 w - - 0 1",
            solutionMovesUci = listOf("e2e8"),
            xpReward = 40
        ),
        ChessPuzzle(
            id = "puz_07",
            number = 7,
            title = "Tiny Giant",
            theme = "Pawn Fork",
            difficulty = PuzzleDifficulty.EXPLORER,
            prompt = "Win a 3-point piece using only your 1-point Pawn!",
            hintText = "Push your c4 pawn forward 1 square to attack both pieces at once.",
            fen = "4k3/8/1n1b4/8/2P5/8/8/4K3 w - - 0 1",
            solutionMovesUci = listOf("c4c5"),
            xpReward = 35
        ),
        ChessPuzzle(
            id = "puz_08",
            number = 8,
            title = "Piercing Diagonal",
            theme = "Skewer",
            difficulty = PuzzleDifficulty.EXPLORER,
            prompt = "Check the King so he has to step aside and leave his Queen behind!",
            hintText = "Slide your Bishop diagonally down-left to a4.",
            fen = "4q3/8/2k5/8/8/1B6/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("b3a4"),
            xpReward = 40
        ),

        // --- TACTICIAN ---
        ChessPuzzle(
            id = "puz_09",
            number = 9,
            title = "Frozen Majesty",
            theme = "Absolute Pin",
            difficulty = PuzzleDifficulty.TACTICIAN,
            prompt = "Pin Black's Queen directly to her King so she cannot escape!",
            hintText = "Line up your Rook on the e-file at e2.",
            fen = "4k3/4q3/8/8/8/8/1R6/6K1 w - - 0 1",
            solutionMovesUci = listOf("b2e2"),
            xpReward = 45
        ),
        ChessPuzzle(
            id = "puz_10",
            number = 10,
            title = "Hidden Sniper",
            theme = "Discovered Check",
            difficulty = PuzzleDifficulty.TACTICIAN,
            prompt = "Move your Bishop with Check to uncover your Rook's attack on Black's Rook!",
            hintText = "Move your Bishop from e4 to c6—Check on e8 while your e1 Rook aims at e7!",
            fen = "4k3/4r3/8/8/4B3/8/8/4R1K1 w - - 0 1",
            solutionMovesUci = listOf("e4c6"),
            xpReward = 50
        ),
        ChessPuzzle(
            id = "puz_11",
            number = 11,
            title = "Lure the Guard",
            theme = "Deflection (2 Moves)",
            difficulty = PuzzleDifficulty.TACTICIAN,
            prompt = "Pull Black's back-rank Rook away, then deliver Checkmate! (2 moves)",
            hintText = "First capture the Queen on d5 with your Rook! When Black takes back, sneak to e8.",
            fen = "3r2k1/5ppp/8/3q4/8/8/4QPPP/3R2K1 w - - 0 1",
            solutionMovesUci = listOf("d1d5", "d8d5", "e2e8"),
            xpReward = 60
        ),
        ChessPuzzle(
            id = "puz_12",
            number = 12,
            title = "Royal Promotion!",
            theme = "Promotion Check",
            difficulty = PuzzleDifficulty.TACTICIAN,
            prompt = "Crown your Pawn into a Queen with Check!",
            hintText = "Push e7 to e8 and choose Queen.",
            fen = "8/4P1k1/8/8/8/8/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("e7e8q"),
            xpReward = 45
        ),

        // --- MASTER ---
        ChessPuzzle(
            id = "puz_13",
            number = 13,
            title = "Double-Team Back Rank",
            theme = "Mate in 2",
            difficulty = PuzzleDifficulty.MASTER,
            prompt = "Sacrifice your Rook to clear the way for your Queen's Checkmate! (2 moves)",
            hintText = "Play Re8+ first! After Black's Rook takes on e8, your Queen captures on e8!",
            fen = "3r2k1/5ppp/8/8/Q7/8/4R3/6K1 w - - 0 1",
            solutionMovesUci = listOf("e2e8", "d8e8", "a4e8"),
            xpReward = 70
        ),
        ChessPuzzle(
            id = "puz_14",
            number = 14,
            title = "Philidor's Legacy",
            theme = "Smothered Mate in 2",
            difficulty = PuzzleDifficulty.MASTER,
            prompt = "Sacrifice your Queen so Black's own Rook traps their King, then finish with your Knight!",
            hintText = "Move Queen to g8 along the diagonal (guarded by your Knight!). Then jump Knight to f7!",
            fen = "5r1k/6pp/7N/8/8/8/Q7/6K1 w - - 0 1",
            solutionMovesUci = listOf("a2g8", "f8g8", "h6f7"),
            xpReward = 80
        ),
        ChessPuzzle(
            id = "puz_15",
            number = 15,
            title = "Castle Ambush",
            theme = "Mate in 2",
            difficulty = PuzzleDifficulty.MASTER,
            prompt = "Force the defender out of position and deliver Checkmate in 2 moves!",
            hintText = "Send your Rook to e8 first; once Black captures, your Queen flies to e8!",
            fen = "2r3k1/5ppp/8/1Q6/8/8/4R3/6K1 w - - 0 1",
            solutionMovesUci = listOf("e2e8", "c8e8", "b5e8"),
            xpReward = 75
        ),
        ChessPuzzle(
            id = "puz_16",
            number = 16,
            title = "Endgame Race",
            theme = "Promotion Mate in 2",
            difficulty = PuzzleDifficulty.MASTER,
            prompt = "Cut off the Black King's escape and promote to Checkmate in 2 moves!",
            hintText = "Push your Pawn to e7 first! After Black steps to g8, promote to a Queen.",
            fen = "7k/8/4P1K1/8/8/8/8/8 w - - 0 1",
            solutionMovesUci = listOf("e6e7", "h8g8", "e7e8q"),
            xpReward = 75
        )
    )
}
