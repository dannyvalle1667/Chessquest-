package com.example

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.chess.ChessBots
import com.example.chess.PieceColor
import com.example.data.SkillTier
import com.example.data.local.BoardThemeOption
import com.example.data.local.ChessDatabase
import com.example.data.local.MatchOutcome
import com.example.data.local.OfflineChessRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OfflineRepositoryTest {

    private lateinit var db: ChessDatabase
    private lateinit var repo: OfflineChessRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ChessDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        repo = OfflineChessRepository(db.chessDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun offlineRepositoryPersistsLessonsPuzzlesDailyGatesAndMatches() = runTest {
        assertTrue(repo.ensureUserProfile().isSuccess)
        val initialProfile = repo.observeProfile().first()
        assertNotNull(initialProfile)
        assertEquals("Chess Explorer", initialProfile!!.displayName)

        assertTrue(repo.updateDisplayName("Grandmaster Kid").isSuccess)
        assertTrue(repo.updateBoardTheme(BoardThemeOption.EMERALD).isSuccess)
        assertTrue(repo.updateSoundHints(false).isSuccess)

        assertTrue(repo.saveLessonCompletion("l1_pawn", stars = 3, attempts = 1, xpReward = 50).isSuccess)
        assertTrue(repo.savePuzzleCompletion("puz_1", stars = 3, attempts = 1, xpReward = 30).isSuccess)
        assertTrue(
            repo.saveDailyCompletion(
                dateKey = "2026-12-10",
                scenarioId = "daily_l1_a",
                level = 1,
                movesRequired = 1,
                stars = 3,
                xpReward = 35
            ).isSuccess
        )
        assertTrue(
            repo.saveGatePass(
                gateId = "gate_level_1",
                level = 1,
                botId = "bot_pip",
                xpReward = 100
            ).isSuccess
        )
        assertTrue(
            repo.recordMatchResult(
                bot = ChessBots.allBots.first(),
                playerColor = PieceColor.WHITE,
                outcome = MatchOutcome.WIN,
                moveCount = 18,
                xpReward = 40
            ).isSuccess
        )

        val updatedProfile = repo.observeProfile().first()!!
        assertEquals("Grandmaster Kid", updatedProfile.displayName)
        assertEquals(BoardThemeOption.EMERALD, updatedProfile.resolvedBoardTheme())
        assertEquals(false, updatedProfile.soundHintsEnabled)
        assertEquals(1L, updatedProfile.lessonsCompleted)
        assertEquals(1L, updatedProfile.puzzlesSolved)
        assertEquals(1L, updatedProfile.aiWins)
        assertEquals(1L, updatedProfile.aiGamesPlayed)
        assertEquals(255L, updatedProfile.xp)
        assertEquals(SkillTier.EXPLORER, updatedProfile.resolvedTier())

        assertEquals(1, repo.observeLessonProgress().first().size)
        assertEquals(1, repo.observePuzzleProgress().first().size)
        assertEquals(1, repo.observeDailyCompletions().first().size)
        assertEquals(1, repo.observeGateProgress().first().size)
        assertEquals(1, repo.observeMatchHistory().first().size)
    }
}
