package com.example.data

import com.example.chess.ChessBot
import com.example.chess.ChessBots
import com.example.data.firebase.GateProgress
import com.example.data.firebase.LessonProgress
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyScenario(
    val id: String,
    val level: Int,
    val movesRequired: Int,
    val title: String,
    val theme: String,
    val prompt: String,
    val hintText: String,
    val fen: String,
    /**
     * Alternating player & forced opponent moves in UCI.
     * For N required player moves, size is (2 * N) - 1.
     */
    val solutionMovesUci: List<String>,
    val xpReward: Int
)

data class LevelGateMatch(
    val gateId: String,
    val level: Int,
    val targetNextLevel: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val botId: String,
    val startingFen: String,
    val coachReminders: List<String>,
    val xpReward: Int
) {
    fun resolveBot(): ChessBot =
        ChessBots.allBots.firstOrNull { it.id == botId } ?: ChessBots.allBots.first()
}

object DailyScenarios {

    val scenarios: List<DailyScenario> = listOf(
        // --- LEVEL 1 (1 move = 1 ply) ---
        DailyScenario(
            id = "daily_l1_a",
            level = 1,
            movesRequired = 1,
            title = "Castle Slam Daily",
            theme = "1-Move Back-Rank Mate",
            prompt = "Black's pawns trap their own King! Slide your Rook to deliver Checkmate in 1 move.",
            hintText = "Zoom your a1 Rook straight up to the top row (a8).",
            fen = "6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1",
            solutionMovesUci = listOf("a1a8"),
            xpReward = 35
        ),
        DailyScenario(
            id = "daily_l1_b",
            level = 1,
            movesRequired = 1,
            title = "Royal Guard Daily",
            theme = "1-Move Queen Mate",
            prompt = "Your Bishop guards f7 while your Queen eyes the Rook! Capture for Checkmate in 1 move.",
            hintText = "Move your Queen from f3 straight up to capture the Rook on f8.",
            fen = "5r1k/6pp/8/8/2B5/5Q2/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("f3f8"),
            xpReward = 35
        ),

        // --- LEVEL 2 (2 moves = 3 plies) ---
        DailyScenario(
            id = "daily_l2_a",
            level = 2,
            movesRequired = 2,
            title = "Rook + Queen Combo",
            theme = "2-Move Back-Rank Mate",
            prompt = "Sacrifice your Rook to pull Black's defender away, then mate with your Queen! (2 moves)",
            hintText = "Send your e2 Rook to e8 first; once Black captures, fly your Queen to e8!",
            fen = "3r2k1/5ppp/8/8/Q7/8/4R3/6K1 w - - 0 1",
            solutionMovesUci = listOf("e2e8", "d8e8", "a4e8"),
            xpReward = 55
        ),
        DailyScenario(
            id = "daily_l2_b",
            level = 2,
            movesRequired = 2,
            title = "Corner Trap Daily",
            theme = "2-Move Smothered Mate",
            prompt = "Force Black's Rook onto g8 so their own army traps the King, then leap in! (2 moves)",
            hintText = "Slide your Queen diagonally to g8 (guarded by your Knight), then jump Knight to f7!",
            fen = "5r1k/6pp/7N/8/8/8/Q7/6K1 w - - 0 1",
            solutionMovesUci = listOf("a2g8", "f8g8", "h6f7"),
            xpReward = 55
        ),

        // --- LEVEL 3 (3 moves = 5 plies) ---
        DailyScenario(
            id = "daily_l3_a",
            level = 3,
            movesRequired = 3,
            title = "Triple Battery Siege",
            theme = "3-Move Back-Rank Mate",
            prompt = "Line up all three attackers on e8 to break through Black's fortress! (3 moves)",
            hintText = "Keep checking on e8: first e2 Rook, then e1 Rook, then finish with your b5 Queen!",
            fen = "2rq2k1/5ppp/8/1Q6/8/8/4R3/4R1K1 w - - 0 1",
            solutionMovesUci = listOf("e2e8", "d8e8", "e1e8", "c8e8", "b5e8"),
            xpReward = 75
        ),
        DailyScenario(
            id = "daily_l3_b",
            level = 3,
            movesRequired = 3,
            title = "Double-Check Squeeze",
            theme = "3-Move Smothered Finish",
            prompt = "Use a Knight check, a Double Check, and a guarded Queen finish! (3 moves)",
            hintText = "Jump Knight to f7, swing back to h6 for Double Check, then finish with Queen to g8!",
            fen = "5b1k/6pp/8/6N1/8/1Q6/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("g5f7", "h8g8", "f7h6", "g8h8", "b3g8"),
            xpReward = 75
        ),

        // --- LEVEL 4 (4 moves = 7 plies) ---
        DailyScenario(
            id = "daily_l4_a",
            level = 4,
            movesRequired = 4,
            title = "Philidor's Legacy",
            theme = "4-Move Smothered Mate",
            prompt = "Your Bishop locks the f8 escape! Execute the full 4-move Philidor Checkmate!",
            hintText = "Start with Nf7+, then Nh6+ (double check!), then Qg8+, and finish with Nf7#!",
            fen = "4r2k/6pp/8/6N1/8/BQ6/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("g5f7", "h8g8", "f7h6", "g8h8", "b3g8", "e8g8", "h6f7"),
            xpReward = 95
        ),
        DailyScenario(
            id = "daily_l4_b",
            level = 4,
            movesRequired = 4,
            title = "Back-Rank Promotion",
            theme = "4-Move Sac & Promote",
            prompt = "Break through three defenders on e8 using both Rooks, a Pawn promotion, and your Queen! (4 moves)",
            hintText = "Keep hammering e8: e2->e8, e1->e8, promote Pawn d7->e8=Q, then finish with Queen a4->e8!",
            fen = "r1rq2k1/3P1ppp/8/8/Q7/8/4R3/4R1K1 w - - 0 1",
            solutionMovesUci = listOf("e2e8", "d8e8", "e1e8", "c8e8", "d7e8q", "a8e8", "a4e8"),
            xpReward = 95
        ),

        // --- LEVEL 5 (5 moves = 9 plies) ---
        DailyScenario(
            id = "daily_l5_a",
            level = 5,
            movesRequired = 5,
            title = "Discovered Check Finale",
            theme = "5-Move Master Legacy",
            prompt = "Uncover a Queen check with your Knight, then weave a 5-move smothered checkmate!",
            hintText = "Step 1: Jump e6->g5 for a Discovered Check! Then Nf7+, Nh6++, Qg8+, and Nf7#.",
            fen = "1r4k1/1p4pp/4N3/8/8/BQ6/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("e6g5", "g8h8", "g5f7", "h8g8", "f7h6", "g8h8", "b3g8", "b8g8", "h6f7"),
            xpReward = 120
        ),
        DailyScenario(
            id = "daily_l5_b",
            level = 5,
            movesRequired = 5,
            title = "Grandmaster Windmill",
            theme = "5-Move Royal Legacy",
            prompt = "Launch a Discovered Check from your Queen and drive all the way to a 5-move Checkmate!",
            hintText = "Start by jumping e6->g5 to unleash your b3 Queen, then follow the Philidor dance!",
            fen = "r5k1/6pp/4N3/8/8/BQ6/8/6K1 w - - 0 1",
            solutionMovesUci = listOf("e6g5", "g8h8", "g5f7", "h8g8", "f7h6", "g8h8", "b3g8", "a8g8", "h6f7"),
            xpReward = 120
        )
    )

    fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Calendar.getInstance().time)
    }

    fun forLevelAndDate(level: Int, dateKey: String = todayDateKey()): DailyScenario {
        val safeLevel = level.coerceIn(1, 5)
        val pool = scenarios.filter { it.level == safeLevel }
        if (pool.isEmpty()) return scenarios.first()
        val daySeed = dateKey.filter { it.isDigit() }.toLongOrNull() ?: 0L
        val idx = ((daySeed % pool.size).toInt()).coerceIn(0, pool.lastIndex)
        return pool[idx]
    }
}

object LevelGateMatches {
    val gates: List<LevelGateMatch> = listOf(
        LevelGateMatch(
            gateId = "gate_level_1",
            level = 1,
            targetNextLevel = 2,
            title = "Level 1 Graduation AI Match",
            subtitle = "Unlock Level 2: Royal Learner",
            description = "Defeat Pip the Pawn using Level 1 skills: Pawn steps, Rook lines, Bishop diagonals, Knight leaps, and Queen power!",
            botId = "bot_pip",
            startingFen = "rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2",
            coachReminders = listOf(
                "Control the center squares (d4, d5, e4, e5) with your Pawns and Knights.",
                "Remember: Pawns capture diagonally, and Knights jump over walls!",
                "Keep your 9-point Queen safe from smaller defenders."
            ),
            xpReward = 100
        ),
        LevelGateMatch(
            gateId = "gate_level_2",
            level = 2,
            targetNextLevel = 3,
            title = "Level 2 Graduation AI Match",
            subtitle = "Unlock Level 3: Smart Tactician",
            description = "Defeat Barnaby the Knight using Level 2 skills: Castling, Check CPR defense, Pawn Promotion, and clean Checkmate!",
            botId = "bot_barnaby",
            startingFen = "r3k2r/pppq1ppp/2n1bn2/3pP3/3P4/2NBBN2/PPPQ1PPP/R3K2R w KQkq - 4 8",
            coachReminders = listOf(
                "Castle (`e1g1` or `e1c1`) right away to tuck your King behind a safe pawn wall!",
                "If Barnaby checks you, remember CPR: Capture, Protect, or Run.",
                "Watch out for Stalemate when you're winning—make sure your final move gives Check!"
            ),
            xpReward = 140
        ),
        LevelGateMatch(
            gateId = "gate_level_3",
            level = 3,
            targetNextLevel = 4,
            title = "Level 3 Graduation AI Match",
            subtitle = "Unlock Level 4: Endgame Hero",
            description = "Defeat Clara the Bishop using Level 3 skills: Piece values, Golden Opening rules, and Double Forks!",
            botId = "bot_clara",
            startingFen = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2NP1N2/PPP2PPP/R1BQK2R w KQkq - 0 5",
            coachReminders = listOf(
                "Count points (P=1, N/B=3, R=5, Q=9) so every trade wins you material.",
                "Castle and wake up all your pieces before launching attacks.",
                "Watch for Knight or Pawn forks that attack two pieces at once!"
            ),
            xpReward = 180
        ),
        LevelGateMatch(
            gateId = "gate_level_4",
            level = 4,
            targetNextLevel = 5,
            title = "Level 4 Graduation AI Match",
            subtitle = "Unlock Level 5: Grand Champion",
            description = "Defeat Captain Rook using Level 4 tactics: Pins, Skewers, and converting an Endgame victory!",
            botId = "bot_captain",
            startingFen = "2rq1rk1/pp2bppp/2n1pn2/3p4/3P4/2NBPN2/PPQ2PPP/R2R2K1 w - - 4 12",
            coachReminders = listOf(
                "Line up your Rooks and Bishops against the enemy King or Queen for Pins and Skewers!",
                "Trade down when ahead in points and march into a clean Checkmate."
            ),
            xpReward = 220
        )
    )

    fun gateForLevel(level: Int): LevelGateMatch? = gates.firstOrNull { it.level == level }
}

object ProgressionRules {
    const val REQUIRED_LEVEL_1_CHAPTERS_FOR_DAILY = 3

    fun levelNumberForTier(tier: SkillTier): Int = when (tier) {
        SkillTier.NOVICE -> 1
        SkillTier.EXPLORER -> 2
        SkillTier.TACTICIAN -> 3
        SkillTier.STRATEGIST -> 4
        SkillTier.MASTER -> 5
    }

    fun tierForLevelNumber(level: Int): SkillTier = when (level.coerceIn(1, 5)) {
        1 -> SkillTier.NOVICE
        2 -> SkillTier.EXPLORER
        3 -> SkillTier.TACTICIAN
        4 -> SkillTier.STRATEGIST
        else -> SkillTier.MASTER
    }

    fun levelOneCompletedCount(lessonProgress: Map<String, LessonProgress>): Int {
        return ChessCurriculum.lessons
            .filter { it.tier == SkillTier.NOVICE }
            .count { lessonProgress[it.id]?.completed == true }
    }

    fun isDailyChallengeUnlocked(lessonProgress: Map<String, LessonProgress>): Boolean {
        return levelOneCompletedCount(lessonProgress) >= REQUIRED_LEVEL_1_CHAPTERS_FOR_DAILY
    }

    fun areTierLessonsCompleted(
        tier: SkillTier,
        lessonProgress: Map<String, LessonProgress>
    ): Boolean {
        val tierLessons = ChessCurriculum.lessons.filter { it.tier == tier }
        return tierLessons.isNotEmpty() && tierLessons.all { lessonProgress[it.id]?.completed == true }
    }

    fun isLevelUnlocked(
        level: Int,
        lessonProgress: Map<String, LessonProgress>,
        gateProgress: Map<String, GateProgress>
    ): Boolean {
        if (level <= 1) return true
        val prevLevel = level - 1
        if (!isLevelUnlocked(prevLevel, lessonProgress, gateProgress)) return false
        val prevTier = tierForLevelNumber(prevLevel)
        val prevLessonsDone = areTierLessonsCompleted(prevTier, lessonProgress)
        val prevGate = LevelGateMatches.gateForLevel(prevLevel)
        val prevGatePassed = prevGate == null || (gateProgress[prevGate.gateId]?.passed == true)
        return prevLessonsDone && prevGatePassed
    }

    fun currentUnlockedLevel(
        lessonProgress: Map<String, LessonProgress>,
        gateProgress: Map<String, GateProgress>
    ): Int {
        var highest = 1
        for (lvl in 2..5) {
            if (isLevelUnlocked(lvl, lessonProgress, gateProgress)) highest = lvl
            else break
        }
        return highest
    }
}
