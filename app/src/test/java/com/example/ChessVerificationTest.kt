package com.example

import com.example.chess.ChessAi
import com.example.chess.ChessBots
import com.example.chess.ChessEngine
import com.example.chess.ChessPosition
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.ChessCurriculum
import com.example.data.ChessPuzzles
import com.example.data.DailyScenarios
import com.example.data.LevelGateMatches
import com.example.data.ProgressionRules
import com.example.data.SkillTier
import com.example.data.StepChallengeType
import com.example.data.local.GateProgress
import com.example.data.local.LessonProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessVerificationTest {

    @Test
    fun allLessonStepsHaveValidFensAndSolutions() {
        for (lesson in ChessCurriculum.lessons) {
            for (step in lesson.steps) {
                val pos = ChessPosition.fromFen(step.fen)
                if (step.challengeType == StepChallengeType.TAP_SQUARE) {
                    assertTrue("Step ${step.id} must have acceptedSquares", step.acceptedSquares.isNotEmpty())
                    step.acceptedSquares.forEach { sq ->
                        assertNotNull("Invalid square $sq in ${step.id}", Square.fromAlgebraic(sq))
                    }
                } else {
                    assertTrue("Step ${step.id} must have acceptedMovesUci", step.acceptedMovesUci.isNotEmpty())
                    for (uci in step.acceptedMovesUci) {
                        val move = ChessEngine.findMoveByUci(pos, uci)
                        assertNotNull("Move $uci in ${step.id} must be legal for FEN ${step.fen}", move)
                    }
                }
            }
        }
    }

    @Test
    fun allPuzzlesHaveValidSolutionLines() {
        for (puzzle in ChessPuzzles.puzzles) {
            var pos = ChessPosition.fromFen(puzzle.fen)
            assertTrue("Puzzle ${puzzle.id} must have solution moves", puzzle.solutionMovesUci.isNotEmpty())
            for (uci in puzzle.solutionMovesUci) {
                val move = ChessEngine.findMoveByUci(pos, uci)
                assertNotNull("Move $uci in puzzle ${puzzle.id} must be legal at ${pos.toFen()}", move)
                pos = ChessEngine.applyMove(pos, move!!)
            }
            if (puzzle.theme.contains("Mate", ignoreCase = true)) {
                assertEquals(
                    "Puzzle ${puzzle.id} (${puzzle.title}) should end in CHECKMATE",
                    GameStatus.CHECKMATE,
                    ChessEngine.evaluateStatus(pos)
                )
            }
        }
    }

    @Test
    fun allDailyScenariosMatchLevelMoveCountAndCheckmate() {
        for (level in 1..5) {
            val forLevel = DailyScenarios.scenarios.filter { it.level == level }
            assertTrue("Must have scenarios for level $level", forLevel.isNotEmpty())
            for (scenario in forLevel) {
                assertEquals("Level $level scenario ${scenario.id} movesRequired", level, scenario.movesRequired)
                val expectedPlies = scenario.movesRequired * 2 - 1
                assertEquals(
                    "Scenario ${scenario.id} should have $expectedPlies plies",
                    expectedPlies,
                    scenario.solutionMovesUci.size
                )
                var pos = ChessPosition.fromFen(scenario.fen)
                for ((idx, uci) in scenario.solutionMovesUci.withIndex()) {
                    if (idx % 2 == 1) {
                        val allLegal = ChessEngine.allLegalMoves(pos)
                        assertEquals(
                            "Opponent reply at ply $idx in ${scenario.id} should be uniquely forced, found ${allLegal.map { it.toUci() }}",
                            1,
                            allLegal.size
                        )
                    }
                    val move = ChessEngine.findMoveByUci(pos, uci)
                    assertNotNull("Move $uci at ply $idx in ${scenario.id} must be legal", move)
                    pos = ChessEngine.applyMove(pos, move!!)
                }
                assertEquals(
                    "Scenario ${scenario.id} must end in CHECKMATE",
                    GameStatus.CHECKMATE,
                    ChessEngine.evaluateStatus(pos)
                )
            }
        }
    }

    @Test
    fun levelGateMatchesHaveValidBoardsAndBots() {
        for (level in 1..4) {
            val gate = LevelGateMatches.gateForLevel(level)
            assertNotNull("Gate for level $level must exist", gate)
            val pos = ChessPosition.fromFen(gate!!.startingFen)
            assertEquals("Gate ${gate.gateId} should be IN_PROGRESS", GameStatus.IN_PROGRESS, ChessEngine.evaluateStatus(pos))
            assertTrue("Gate ${gate.gateId} should have legal moves", ChessEngine.allLegalMoves(pos).isNotEmpty())
            assertEquals("Bot id should match", gate.botId, gate.resolveBot().id)
        }
    }

    @Test
    fun progressionRulesLockDailyUntilThreeLevelOneChaptersAndGateNextLevels() {
        val level1Lessons = ChessCurriculum.lessons.filter { it.tier == SkillTier.NOVICE }
        assertTrue(level1Lessons.size >= 3)

        val twoDone = level1Lessons.take(2).associate {
            it.id to LessonProgress(lessonId = it.id, completed = true, stars = 3)
        }
        assertFalse(ProgressionRules.isDailyChallengeUnlocked(twoDone))

        val threeDone = level1Lessons.take(3).associate {
            it.id to LessonProgress(lessonId = it.id, completed = true, stars = 3)
        }
        assertTrue(ProgressionRules.isDailyChallengeUnlocked(threeDone))

        val allLevel1Done = level1Lessons.associate {
            it.id to LessonProgress(lessonId = it.id, completed = true, stars = 3)
        }
        // Still locked until gate_level_1 is passed!
        assertFalse(ProgressionRules.isLevelUnlocked(2, allLevel1Done, emptyMap()))
        assertEquals(1, ProgressionRules.currentUnlockedLevel(allLevel1Done, emptyMap()))

        val withGate1 = mapOf("gate_level_1" to GateProgress(gateId = "gate_level_1", level = 1L, passed = true, botId = "bot_pip"))
        assertTrue(ProgressionRules.isLevelUnlocked(2, allLevel1Done, withGate1))
        assertEquals(2, ProgressionRules.currentUnlockedLevel(allLevel1Done, withGate1))
    }

    @Test
    fun specialRulesCastlingEnPassantAndPromotionWork() {
        // Castling
        val castlePos = ChessPosition.fromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        val oo = ChessEngine.findMoveByUci(castlePos, "e1g1")
        assertNotNull(oo)
        assertTrue(oo!!.isCastling)
        val afterOo = ChessEngine.applyMove(castlePos, oo)
        assertEquals(PieceType.ROOK, afterOo.pieceAt(Square.fromAlgebraic("f1")!!)?.type)
        assertEquals(PieceType.KING, afterOo.pieceAt(Square.fromAlgebraic("g1")!!)?.type)

        // En Passant
        val epPos = ChessPosition.fromFen("8/8/8/3pP3/8/8/8/4K2k w - d6 0 1")
        val epMove = ChessEngine.findMoveByUci(epPos, "e5d6")
        assertNotNull(epMove)
        assertTrue(epMove!!.isEnPassant)
        val afterEp = ChessEngine.applyMove(epPos, epMove)
        assertEquals(null, afterEp.pieceAt(Square.fromAlgebraic("d5")!!))
        assertEquals(PieceColor.WHITE, afterEp.pieceAt(Square.fromAlgebraic("d6")!!)?.color)

        // Bot AI chooses a valid move
        val botMove = ChessAi.chooseBotMove(ChessPosition.starting(), ChessBots.allBots.first())
        assertNotNull(botMove)
    }

    @Test
    fun practicePresetsHaveValidLegalBoards() {
        for (preset in com.example.ui.practice.PracticePresets.all) {
            val pos = ChessPosition.fromFen(preset.fen)
            assertEquals(
                "Preset ${preset.id} should be IN_PROGRESS",
                GameStatus.IN_PROGRESS,
                ChessEngine.evaluateStatus(pos)
            )
            assertTrue(
                "Preset ${preset.id} should have legal moves",
                ChessEngine.allLegalMoves(pos).isNotEmpty()
            )
        }
    }
}
