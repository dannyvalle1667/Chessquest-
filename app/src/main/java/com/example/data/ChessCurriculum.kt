package com.example.data

import com.example.chess.PieceType

enum class SkillTier(
    val label: String,
    val badgeTitle: String,
    val description: String
) {
    NOVICE("Level 1", "Pawn Explorer", "Meet the board and learn every piece"),
    EXPLORER("Level 2", "Royal Learner", "Check, checkmate, castling, and special moves"),
    TACTICIAN("Level 3", "Smart Tactician", "Piece points, openings, forks, and pins"),
    STRATEGIST("Level 4", "Endgame Hero", "Master checkmate patterns and endgame wins"),
    MASTER("Level 5", "Grand Champion", "Combine tactics to outsmart tough opponents")
}

enum class StepChallengeType {
    TAP_SQUARE,
    MAKE_MOVE
}

data class LessonStep(
    val id: String,
    val coachTitle: String,
    val coachSpeech: String,
    val fen: String,
    val challengeType: StepChallengeType,
    val acceptedSquares: List<String> = emptyList(),
    val acceptedMovesUci: List<String> = emptyList(),
    val highlightSquares: List<String> = emptyList(),
    val hintText: String,
    val successFeedback: String
)

data class ChessLesson(
    val id: String,
    val chapterNumber: Int,
    val title: String,
    val subtitle: String,
    val tier: SkillTier,
    val featuredPiece: PieceType,
    val xpReward: Int,
    val steps: List<LessonStep>
)

object ChessCurriculum {

    val lessons: List<ChessLesson> = listOf(
        // 1. Board & Setup
        ChessLesson(
            id = "lesson_01_board",
            chapterNumber = 1,
            title = "The Chess Kingdom",
            subtitle = "Squares, files, ranks & starting setup",
            tier = SkillTier.NOVICE,
            featuredPiece = PieceType.KING,
            xpReward = 40,
            steps = listOf(
                LessonStep(
                    id = "l1_s1",
                    coachTitle = "White on the Right!",
                    coachSpeech = "Welcome to ChessQuest! A chessboard has 64 squares with letter columns (a–h) and number rows (1–8). Always check that the bottom-right corner h1 is a LIGHT square. Tap h1!",
                    fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                    challengeType = StepChallengeType.TAP_SQUARE,
                    acceptedSquares = listOf("h1"),
                    highlightSquares = listOf("h1"),
                    hintText = "Look at the very bottom-right corner square (column h, row 1).",
                    successFeedback = "Nice! 'White on right' helps you set up any real chessboard properly."
                ),
                LessonStep(
                    id = "l1_s2",
                    coachTitle = "The Center of the Board",
                    coachSpeech = "The four middle squares (d4, e4, d5, e5) are like the hilltop of the kingdom—pieces standing there reach everywhere! Tap e4 in the center.",
                    fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                    challengeType = StepChallengeType.TAP_SQUARE,
                    acceptedSquares = listOf("e4"),
                    highlightSquares = listOf("d4", "e4", "d5", "e5"),
                    hintText = "Find column 'e' at the bottom, then go up to row 4.",
                    successFeedback = "Awesome! Controlling the center is one of the biggest secrets in chess."
                ),
                LessonStep(
                    id = "l1_s3",
                    coachTitle = "Queen Gets Her Color",
                    coachSpeech = "White always moves first! When setting up, the White Queen stands on a light square (d1), and the Black Queen on a dark square (d8). Tap the White Queen!",
                    fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                    challengeType = StepChallengeType.TAP_SQUARE,
                    acceptedSquares = listOf("d1"),
                    highlightSquares = listOf("d1"),
                    hintText = "Look at the bottom row between the Bishop (c1) and King (e1).",
                    successFeedback = "Spot on! Remember: 'Queen on her own color'!"
                )
            )
        ),

        // 2. The Pawn
        ChessLesson(
            id = "lesson_02_pawn",
            chapterNumber = 2,
            title = "The Brave Pawn",
            subtitle = "Forward steps & diagonal captures (1 pt)",
            tier = SkillTier.NOVICE,
            featuredPiece = PieceType.PAWN,
            xpReward = 50,
            steps = listOf(
                LessonStep(
                    id = "l2_s1",
                    coachTitle = "First-Move Dash",
                    coachSpeech = "Pawns are brave foot soldiers worth 1 point. Normally a Pawn steps 1 square forward, NEVER backward. On its very first move, it can leap 2 squares! Move the Pawn from e2 to e4.",
                    fen = "8/8/8/8/8/8/4P3/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e2e4"),
                    highlightSquares = listOf("e2", "e4"),
                    hintText = "Tap the Pawn on e2, then tap the highlighted e4 square.",
                    successFeedback = "Zoom! That 2-square dash only works on a Pawn's very first move."
                ),
                LessonStep(
                    id = "l2_s2",
                    coachTitle = "Diagonal Capture!",
                    coachSpeech = "Here is the Pawn's funny rule: it walks straight ahead, but it CAPTURES 1 square diagonally forward! Capture the Black Pawn on d5.",
                    fen = "8/8/8/3p4/4P3/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e4d5"),
                    highlightSquares = listOf("e4", "d5"),
                    hintText = "Tap your Pawn on e4 and capture diagonally up-left on d5.",
                    successFeedback = "Gotcha! Pawns can only attack diagonally forward."
                ),
                LessonStep(
                    id = "l2_s3",
                    coachTitle = "Blocked Straight Ahead",
                    coachSpeech = "If an enemy stands right in front of your Pawn (e5), your Pawn is blocked and cannot push through! Capture the Pawn on d5 instead to break free.",
                    fen = "8/8/8/3pp3/4P3/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e4d5"),
                    highlightSquares = listOf("e5", "d5"),
                    hintText = "e5 blocks your forward path, so capture diagonally on d5!",
                    successFeedback = "Great job! You escaped the traffic jam."
                )
            )
        ),

        // 3. The Rook
        ChessLesson(
            id = "lesson_03_rook",
            chapterNumber = 3,
            title = "The Castle Rook",
            subtitle = "Straight lines & movement limits (5 pts)",
            tier = SkillTier.NOVICE,
            featuredPiece = PieceType.ROOK,
            xpReward = 50,
            steps = listOf(
                LessonStep(
                    id = "l3_s1",
                    coachTitle = "Straight Line Power",
                    coachSpeech = "The Rook looks like a castle tower and is worth 5 points! It zooms straight up, down, left, or right as far as the road is clear. Slide your Rook from d4 all the way to d8!",
                    fen = "8/8/8/8/3R4/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d4d8"),
                    highlightSquares = listOf("d4", "d8"),
                    hintText = "Tap the Rook on d4, then tap d8 at the top of the column.",
                    successFeedback = "Whoosh! Rooks control whole rows and columns at once."
                ),
                LessonStep(
                    id = "l3_s2",
                    coachTitle = "No Jumping Allowed!",
                    coachSpeech = "Rooks cannot jump over pieces! Notice the Black Pawn on d5 blocks your path to d8. Capture the Pawn on d5 to clear the road.",
                    fen = "8/8/8/3p4/3R4/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d4d5"),
                    highlightSquares = listOf("d4", "d5"),
                    hintText = "Tap the Rook on d4 and land directly on the Black Pawn at d5.",
                    successFeedback = "Boom! The Rook takes the enemy's square when capturing."
                ),
                LessonStep(
                    id = "l3_s3",
                    coachTitle = "Blocked by a Friend",
                    coachSpeech = "Your own Pawn on e4 blocks your Rook from moving up! Look sideways along row 1 instead—capture the Black Knight waiting on h1.",
                    fen = "8/8/4n3/8/4P3/8/8/4R2n w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e1h1"),
                    highlightSquares = listOf("e1", "h1"),
                    hintText = "Slide right along the bottom row from e1 to h1.",
                    successFeedback = "Awesome! Always check every straight line for captures."
                )
            )
        ),

        // 4. The Bishop
        ChessLesson(
            id = "lesson_04_bishop",
            chapterNumber = 4,
            title = "The Diagonal Bishop",
            subtitle = "Long-range diagonal snipers (3 pts)",
            tier = SkillTier.NOVICE,
            featuredPiece = PieceType.BISHOP,
            xpReward = 50,
            steps = listOf(
                LessonStep(
                    id = "l4_s1",
                    coachTitle = "Diagonal Slider",
                    coachSpeech = "The Bishop is worth 3 points and slides ONLY diagonally! A Bishop on a light square stays on light squares for the entire game. Zoom from c4 to g8!",
                    fen = "8/8/8/8/2B5/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("c4g8"),
                    highlightSquares = listOf("c4", "g8"),
                    hintText = "Follow the light diagonal up-right from c4 all the way to g8.",
                    successFeedback = "Zoom! Long diagonals make Bishops super sneaky."
                ),
                LessonStep(
                    id = "l4_s2",
                    coachTitle = "Long-Distance Snipe",
                    coachSpeech = "Even from across the board, a Bishop can surprise unprotected pieces! Capture the Black Pawn on b7.",
                    fen = "8/1p6/8/8/4B3/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e4b7"),
                    highlightSquares = listOf("e4", "b7"),
                    hintText = "Tap your Bishop on e4 and slide diagonally up-left to b7.",
                    successFeedback = "Bullseye! Always scan diagonals before moving!"
                ),
                LessonStep(
                    id = "l4_s3",
                    coachTitle = "Stops at Capture",
                    coachSpeech = "Like the Rook, a Bishop cannot jump over pieces. Tap c6—the square where your Bishop must stop to capture the blocking Pawn.",
                    fen = "8/8/2p5/8/4B3/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.TAP_SQUARE,
                    acceptedSquares = listOf("c6"),
                    highlightSquares = listOf("e4", "c6"),
                    hintText = "Tap the Black Pawn on c6 blocking your Bishop's path.",
                    successFeedback = "Right! Bishops stop on the square of the piece they capture."
                )
            )
        ),

        // 5. The Queen
        ChessLesson(
            id = "lesson_05_queen",
            chapterNumber = 5,
            title = "The Mighty Queen",
            subtitle = "Rook + Bishop powers combined (9 pts)",
            tier = SkillTier.NOVICE,
            featuredPiece = PieceType.QUEEN,
            xpReward = 55,
            steps = listOf(
                LessonStep(
                    id = "l5_s1",
                    coachTitle = "The Chess Superhero",
                    coachSpeech = "The Queen is worth 9 points—more than any other piece! She combines the Rook and Bishop, gliding straight OR diagonally. Glide from d4 to h8!",
                    fen = "8/8/8/8/3Q4/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d4h8"),
                    highlightSquares = listOf("d4", "h8"),
                    hintText = "Tap your Queen on d4, then tap the top-right corner h8.",
                    successFeedback = "Supercharged! The Queen covers huge parts of the board."
                ),
                LessonStep(
                    id = "l5_s2",
                    coachTitle = "Queen Grab",
                    coachSpeech = "Your Queen can switch between straight and diagonal directions every turn. Capture the undefended Black Rook on b5!",
                    fen = "8/8/8/1r6/8/8/4Q3/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e2b5"),
                    highlightSquares = listOf("e2", "b5"),
                    hintText = "Follow the diagonal from e2 up-left to b5.",
                    successFeedback = "Free Rook! +5 points for your army."
                ),
                LessonStep(
                    id = "l5_s3",
                    coachTitle = "Protect Your Queen!",
                    coachSpeech = "Because the Queen is worth 9 points, never let a smaller piece capture her for free! Here Black left their Queen unprotected—capture Black's Queen with your Rook!",
                    fen = "4k3/8/8/3q4/8/8/3R4/4K3 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d2d5"),
                    highlightSquares = listOf("d2", "d5"),
                    hintText = "Slide your Rook straight up from d2 to d5.",
                    successFeedback = "Huge win! Never leave your Queen hanging like that."
                )
            )
        ),

        // 6. The Knight
        ChessLesson(
            id = "lesson_06_knight",
            chapterNumber = 6,
            title = "The Jumping Knight",
            subtitle = "L-shaped leaps over any piece (3 pts)",
            tier = SkillTier.NOVICE,
            featuredPiece = PieceType.KNIGHT,
            xpReward = 60,
            steps = listOf(
                LessonStep(
                    id = "l6_s1",
                    coachTitle = "The L-Shape Leap",
                    coachSpeech = "The Knight (3 points) moves in an L-shape: 2 squares one way, then 1 square sideways! Notice it always switches square color. Jump from d4 to e6!",
                    fen = "8/8/8/8/3N4/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d4e6"),
                    highlightSquares = listOf("d4", "e6"),
                    hintText = "Go 2 squares up from d4 to d6, then 1 square right to e6.",
                    successFeedback = "Boing! Once you spot the L-shape, Knights become super fun."
                ),
                LessonStep(
                    id = "l6_s2",
                    coachTitle = "Hurdle Jumper!",
                    coachSpeech = "Knights are the ONLY piece in chess that can JUMP over other pieces—friendly or enemy! Leap straight over the pawn wall and capture the Rook on e7!",
                    fen = "8/4r3/2ppp3/2pNp3/2ppp3/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d5e7"),
                    highlightSquares = listOf("d5", "e7"),
                    hintText = "Tap the Knight on d5 and jump over the pawns to e7.",
                    successFeedback = "Swoosh! Not even a wall of pawns can stop a Knight."
                ),
                LessonStep(
                    id = "l6_s3",
                    coachTitle = "Knight on the Rim is Dim",
                    coachSpeech = "A Knight in the center reaches 8 squares, while a Knight trapped in the corner (a1) reaches only 2! Tap either square this corner Knight can jump to.",
                    fen = "8/8/8/8/8/8/8/N7 w - - 0 1",
                    challengeType = StepChallengeType.TAP_SQUARE,
                    acceptedSquares = listOf("b3", "c2"),
                    highlightSquares = listOf("a1"),
                    hintText = "Count 2 up + 1 right (b3) or 2 right + 1 up (c2).",
                    successFeedback = "Smart! Keep your Knights near the center whenever you can."
                )
            )
        ),

        // 7. King & Escaping Check
        ChessLesson(
            id = "lesson_07_king_check",
            chapterNumber = 7,
            title = "The King & Check",
            subtitle = "Royal steps & CPR check defense",
            tier = SkillTier.EXPLORER,
            featuredPiece = PieceType.KING,
            xpReward = 65,
            steps = listOf(
                LessonStep(
                    id = "l7_s1",
                    coachTitle = "One Careful Step",
                    coachSpeech = "The King is the most important piece—if your King is trapped, the game ends! Kings move 1 square in any direction, but can NEVER step into danger. Walk to e5.",
                    fen = "8/8/8/8/4K3/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e4e5"),
                    highlightSquares = listOf("e4", "e5"),
                    hintText = "Move your King 1 square straight up from e4 to e5.",
                    successFeedback = "Royal step! One square at a time keeps the King steady."
                ),
                LessonStep(
                    id = "l7_s2",
                    coachTitle = "Alert: You Are in Check!",
                    coachSpeech = "The Black Rook on e8 is attacking your King—that's CHECK! When in check, remember CPR: Capture, Protect, or Run. Run your King off the e-file to safety!",
                    fen = "4r3/8/8/8/8/8/8/4K3 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e1d1", "e1f1", "e1d2", "e1f2"),
                    highlightSquares = listOf("e8", "e1"),
                    hintText = "Step left or right onto the d-file or f-file (like d1 or f1).",
                    successFeedback = "Phew! Always get out of Check immediately—the rules require it!"
                ),
                LessonStep(
                    id = "l7_s3",
                    coachTitle = "Protect with a Blocker",
                    coachSpeech = "Here your King is boxed in and cannot run! Use the 'P' in CPR (Protect): slide your Bishop onto the e-file to block the Rook's attack.",
                    fen = "4r3/8/8/8/2B5/8/3P1P2/3QK1N1 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("c4e6", "c4e2"),
                    highlightSquares = listOf("c4", "e6", "e2"),
                    hintText = "Move your Bishop from c4 to e6 or e2 to step in front of the Rook.",
                    successFeedback = "Heroic block! CPR (Capture, Protect, Run) solves every check."
                )
            )
        ),

        // 8. Checkmate vs Stalemate
        ChessLesson(
            id = "lesson_08_checkmate",
            chapterNumber = 8,
            title = "Checkmate vs. Stalemate",
            subtitle = "How to win cleanly without a tie!",
            tier = SkillTier.EXPLORER,
            featuredPiece = PieceType.ROOK,
            xpReward = 70,
            steps = listOf(
                LessonStep(
                    id = "l8_s1",
                    coachTitle = "Back-Rank Checkmate!",
                    coachSpeech = "CHECKMATE happens when the enemy King is in check AND has zero legal moves—instant victory! Black's pawns trap their own King on g8. Slide your Rook to a8!",
                    fen = "6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("a1a8"),
                    highlightSquares = listOf("a1", "a8", "g8"),
                    hintText = "Move your Rook from a1 all the way up to a8.",
                    successFeedback = "CHECKMATE! The Black King has nowhere to run and no blocker!"
                ),
                LessonStep(
                    id = "l8_s2",
                    coachTitle = "Beware of Stalemate!",
                    coachSpeech = "STALEMATE happens if the enemy is NOT in check, yet has zero legal moves—it ends in a TIE! Moving Queen to g6 would stalemate. Instead, move Queen to g7 for Checkmate!",
                    fen = "7k/5Q2/5K2/8/8/8/8/8 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("f7g7"),
                    highlightSquares = listOf("f7", "g7", "f6"),
                    hintText = "Move your Queen 1 square right to g7, guarded by your King on f6.",
                    successFeedback = "Victory! Always make sure your final move puts the enemy King in CHECK."
                )
            )
        ),

        // 9. Castling
        ChessLesson(
            id = "lesson_09_castling",
            chapterNumber = 9,
            title = "Castling: King's Secret Move",
            subtitle = "Tuck your King safely in a castle",
            tier = SkillTier.EXPLORER,
            featuredPiece = PieceType.ROOK,
            xpReward = 65,
            steps = listOf(
                LessonStep(
                    id = "l9_s1",
                    coachTitle = "Kingside Castle (O-O)",
                    coachSpeech = "Castling moves BOTH your King and Rook in one turn! Your King hops 2 squares toward the Rook, and the Rook hops over to guard it. Move King from e1 to g1!",
                    fen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e1g1"),
                    highlightSquares = listOf("e1", "g1", "h1"),
                    hintText = "Tap your King on e1, then tap g1 (2 squares right).",
                    successFeedback = "Castle complete! Your King is safe and your Rook joined the action."
                ),
                LessonStep(
                    id = "l9_s2",
                    coachTitle = "Queenside Castle (O-O-O)",
                    coachSpeech = "You can also castle left! Remember: neither King nor Rook can have moved yet, and all squares between them must be empty. Move King from e1 to c1!",
                    fen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e1c1"),
                    highlightSquares = listOf("e1", "c1", "a1"),
                    hintText = "Tap your King on e1, then tap c1 (2 squares left).",
                    successFeedback = "Awesome! Queenside castling brings your a1 Rook right to the center d1."
                ),
                LessonStep(
                    id = "l9_s3",
                    coachTitle = "Never Castle Through Danger",
                    coachSpeech = "You CANNOT castle while in check, OR if your King has to cross an attacked square! Here the Black Bishop on c4 blocks castling. Tap the attacked square f1!",
                    fen = "4k3/8/8/8/2b5/8/8/4K2R w K - 0 1",
                    challengeType = StepChallengeType.TAP_SQUARE,
                    acceptedSquares = listOf("f1"),
                    highlightSquares = listOf("c4", "f1"),
                    hintText = "Follow the Bishop's diagonal from c4 down-right to the bottom row.",
                    successFeedback = "Sharp eyes! Because f1 is attacked, castling must wait."
                )
            )
        ),

        // 10. En Passant & Promotion
        ChessLesson(
            id = "lesson_10_special_pawn",
            chapterNumber = 10,
            title = "En Passant & Promotion",
            subtitle = "Two awesome Pawn superpowers!",
            tier = SkillTier.EXPLORER,
            featuredPiece = PieceType.PAWN,
            xpReward = 70,
            steps = listOf(
                LessonStep(
                    id = "l10_s1",
                    coachTitle = "En Passant ('In Passing')",
                    coachSpeech = "Black's d-pawn just leaped 2 squares past your e5 pawn! On this very next turn ONLY, you can capture it 'in passing' by stepping behind it onto d6. Try e5 to d6!",
                    fen = "8/8/8/3pP3/8/8/8/4K2k w - d6 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e5d6"),
                    highlightSquares = listOf("e5", "d6", "d5"),
                    hintText = "Tap your Pawn on e5 and move diagonally onto the empty d6 square.",
                    successFeedback = "Whoa! En Passant is one of the coolest secret rules in chess."
                ),
                LessonStep(
                    id = "l10_s2",
                    coachTitle = "Pawn Promotion!",
                    coachSpeech = "When a humble 1-point Pawn marches all the way to the last row, it promotes into a brand-new Queen (or Rook, Bishop, or Knight)! Push e7 to e8 and choose Queen!",
                    fen = "8/4P3/8/8/8/8/8/4K2k w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e7e8q", "e7e8r", "e7e8b", "e7e8n"),
                    highlightSquares = listOf("e7", "e8"),
                    hintText = "Move your Pawn from e7 to e8 and tap Queen in the popup!",
                    successFeedback = "All hail the new Queen! Never underestimate a passed pawn."
                )
            )
        ),

        // 11. Piece Points & Smart Trades
        ChessLesson(
            id = "lesson_11_points",
            chapterNumber = 11,
            title = "Counting Points & Trades",
            subtitle = "Make smart captures that win material",
            tier = SkillTier.TACTICIAN,
            featuredPiece = PieceType.QUEEN,
            xpReward = 75,
            steps = listOf(
                LessonStep(
                    id = "l11_s1",
                    coachTitle = "Pick the Bigger Prize",
                    coachSpeech = "Remember the points: Pawn=1, Knight=3, Bishop=3, Rook=5, Queen=9! Your Knight can capture a Bishop (3) or a Rook (5). Always grab the bigger treasure—take the Rook!",
                    fen = "4k3/8/8/3r4/2b5/4N3/8/4K3 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e3d5"),
                    highlightSquares = listOf("e3", "d5"),
                    hintText = "Jump your Knight from e3 to capture the 5-point Rook on d5.",
                    successFeedback = "+5 points! Knowing piece values makes every decision easier."
                ),
                LessonStep(
                    id = "l11_s2",
                    coachTitle = "Trade Up, Not Down!",
                    coachSpeech = "Black's Queen (9) is defended by a Pawn, so whoever takes it will be captured back. Capture with your 3-point Bishop instead of your 5-point Rook to win +6 points!",
                    fen = "4k3/8/4p3/3q4/8/1B6/8/3RK3 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("b3d5"),
                    highlightSquares = listOf("b3", "d5"),
                    hintText = "Use your 3-point Bishop on b3 to capture the 9-point Queen on d5.",
                    successFeedback = "Genius trade! Giving up 3 points to win 9 points is a massive advantage."
                )
            )
        ),

        // 12. Golden Opening Rules
        ChessLesson(
            id = "lesson_12_openings",
            chapterNumber = 12,
            title = "Golden Opening Rules",
            subtitle = "How to start every game like a pro",
            tier = SkillTier.TACTICIAN,
            featuredPiece = PieceType.KNIGHT,
            xpReward = 75,
            steps = listOf(
                LessonStep(
                    id = "l12_s1",
                    coachTitle = "Rule 1: Control the Center",
                    coachSpeech = "Don't push edge pawns on turn 1! Start by putting a Pawn right into the center (e4 or d4) so your Bishops and Queen have open roads.",
                    fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e2e4", "d2d4"),
                    highlightSquares = listOf("e4", "d4"),
                    hintText = "Move either your e2 Pawn to e4 or your d2 Pawn to d4.",
                    successFeedback = "Classic opening! You claimed center space and opened diagonals."
                ),
                LessonStep(
                    id = "l12_s2",
                    coachTitle = "Rule 2: Wake Up Your Pieces",
                    coachSpeech = "Bring your Knights and Bishops out early toward the center! Jump your Knight from g1 to f3 to attack Black's e5 pawn.",
                    fen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("g1f3"),
                    highlightSquares = listOf("g1", "f3", "e5"),
                    hintText = "Leap your g1 Knight to f3.",
                    successFeedback = "Awesome! Developing pieces with an attack saves time."
                ),
                LessonStep(
                    id = "l12_s3",
                    coachTitle = "Rule 3: Castle Early!",
                    coachSpeech = "Now your Bishop and Knight are developed, so the road between your King and Rook is clear! Castle Kingside (e1 to g1) to keep your King cozy.",
                    fen = "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("e1g1"),
                    highlightSquares = listOf("e1", "g1"),
                    hintText = "Tap your King on e1, then tap g1 to Castle.",
                    successFeedback = "Textbook chess! Center, Develop, Castle—the 3 Golden Rules!"
                )
            )
        ),

        // 13. The Fork
        ChessLesson(
            id = "lesson_13_fork",
            chapterNumber = 13,
            title = "Tactic: The Double Fork!",
            subtitle = "Attack two targets with one move",
            tier = SkillTier.TACTICIAN,
            featuredPiece = PieceType.KNIGHT,
            xpReward = 80,
            steps = listOf(
                LessonStep(
                    id = "l13_s1",
                    coachTitle = "The Royal Knight Fork!",
                    coachSpeech = "A FORK is when one piece attacks TWO enemies at once—they can only save one! Leap your Knight from d5 to c7 to attack BOTH the King and the Rook!",
                    fen = "r3k3/8/8/3N4/8/8/8/4K3 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d5c7"),
                    highlightSquares = listOf("d5", "c7", "a8", "e8"),
                    hintText = "Jump your Knight to c7—Check on the King AND attack on the Rook!",
                    successFeedback = "BOOM! A Royal Fork! The King must run, and you win the Rook."
                ),
                LessonStep(
                    id = "l13_s2",
                    coachTitle = "Even Pawns Can Fork!",
                    coachSpeech = "Pawns are amazing at forking! Push your d4 Pawn 1 step forward to d5 to attack BOTH Black's Knight and Bishop at the same time.",
                    fen = "4k3/8/2n1b3/8/3P4/8/8/4K3 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("d4d5"),
                    highlightSquares = listOf("d4", "d5", "c6", "e6"),
                    hintText = "Push the Pawn from d4 to d5.",
                    successFeedback = "A 1-point Pawn winning a 3-point piece! Forks happen in almost every game."
                )
            )
        ),

        // 14. Pins & Skewers
        ChessLesson(
            id = "lesson_14_pins_skewers",
            chapterNumber = 14,
            title = "Tactics: Pins & Skewers",
            subtitle = "Freeze defenders or pierce through lines",
            tier = SkillTier.STRATEGIST,
            featuredPiece = PieceType.BISHOP,
            xpReward = 85,
            steps = listOf(
                LessonStep(
                    id = "l14_s1",
                    coachTitle = "Freeze! You're Pinned!",
                    coachSpeech = "A PIN traps a piece in front of the King—it legally CANNOT move out of the line! Slide your Rook from b2 to e2 to pin the Black Queen right onto her King!",
                    fen = "4k3/4q3/8/8/8/8/1R6/6K1 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("b2e2"),
                    highlightSquares = listOf("b2", "e2", "e7", "e8"),
                    hintText = "Move your Rook right to e2 on the same file as Black's Queen and King.",
                    successFeedback = "Frozen! The Queen cannot dodge—your 5-pt Rook wins a 9-pt Queen!"
                ),
                LessonStep(
                    id = "l14_s2",
                    coachTitle = "The Skewer!",
                    coachSpeech = "A SKEWER is a reverse pin: attack a King in front so when it runs away, you capture the Queen behind it! Move your Bishop from b3 to a4!",
                    fen = "4q3/8/2k5/8/8/1B6/8/6K1 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("b3a4"),
                    highlightSquares = listOf("b3", "a4", "c6", "e8"),
                    hintText = "Step your Bishop diagonally down-left from b3 to a4 to give Check!",
                    successFeedback = "Skewer! Once the Black King steps aside, the Queen on e8 is yours!"
                )
            )
        ),

        // 15. Endgame Checkmates
        ChessLesson(
            id = "lesson_15_endgames",
            chapterNumber = 15,
            title = "Endgame Checkmate Patterns",
            subtitle = "Queen+King box & Two-Rook Ladder!",
            tier = SkillTier.MASTER,
            featuredPiece = PieceType.QUEEN,
            xpReward = 100,
            steps = listOf(
                LessonStep(
                    id = "l15_s1",
                    coachTitle = "Teamwork: King + Queen",
                    coachSpeech = "In the endgame, your King becomes a fighter! Your King on b6 guards a7 while backing up your Queen. Deliver Checkmate by moving your Queen straight up to a7!",
                    fen = "k7/8/1K6/8/8/8/8/Q7 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("a1a7"),
                    highlightSquares = listOf("b6", "a1", "a7"),
                    hintText = "Slide your Queen from a1 up to a7 right in front of the King (your King guards it!).",
                    successFeedback = "Checkmate! King + Queen teamwork always finishes the job."
                ),
                LessonStep(
                    id = "l15_s2",
                    coachTitle = "The Two-Rook Ladder!",
                    coachSpeech = "With two Rooks, roll them up the board like a ladder! Your a7 Rook already traps the Black King on the top row. Slide your b2 Rook up to b8 for Checkmate!",
                    fen = "3k4/R7/8/8/8/8/1R6/6K1 w - - 0 1",
                    challengeType = StepChallengeType.MAKE_MOVE,
                    acceptedMovesUci = listOf("b2b8"),
                    highlightSquares = listOf("a7", "b2", "b8"),
                    hintText = "Zoom your Rook from b2 all the way to the top row at b8!",
                    successFeedback = "Ladder Checkmate complete! You're ready for tactical puzzles and AI matches!"
                )
            )
        )
    )
}
