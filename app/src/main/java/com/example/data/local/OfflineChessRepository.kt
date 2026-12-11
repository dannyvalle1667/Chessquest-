package com.example.data.local

import com.example.chess.ChessBot
import com.example.chess.PieceColor
import com.example.data.SkillTier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlin.math.max

class OfflineChessRepository(
    private val dao: ChessDao
) {

    private fun tierForXp(xp: Long): SkillTier = when {
        xp >= 900 -> SkillTier.MASTER
        xp >= 550 -> SkillTier.STRATEGIST
        xp >= 300 -> SkillTier.TACTICIAN
        xp >= 120 -> SkillTier.EXPLORER
        else -> SkillTier.NOVICE
    }

    fun observeProfile(): Flow<UserProfile?> = dao.observeProfile()

    fun observeLessonProgress(): Flow<List<LessonProgress>> = dao.observeLessonProgress()

    fun observePuzzleProgress(): Flow<List<PuzzleProgress>> = dao.observePuzzleProgress()

    fun observeMatchHistory(): Flow<List<MatchRecord>> = dao.observeMatchHistory()

    fun observeDailyCompletions(): Flow<List<DailyCompletion>> = dao.observeDailyCompletions()

    fun observeGateProgress(): Flow<List<GateProgress>> = dao.observeGateProgress()

    suspend fun ensureUserProfile(defaultName: String = "Chess Explorer"): Result<Unit> {
        return try {
            val existing = dao.getProfileOnce()
            if (existing == null) {
                val safeName = defaultName.trim().take(60).ifEmpty { "Chess Explorer" }
                dao.upsertProfile(
                    UserProfile(
                        id = 1,
                        displayName = safeName,
                        xp = 0L,
                        streakDays = 1L,
                        puzzlesSolved = 0L,
                        lessonsCompleted = 0L,
                        aiWins = 0L,
                        aiGamesPlayed = 0L,
                        currentTier = SkillTier.NOVICE.name,
                        boardTheme = BoardThemeOption.WOOD.name,
                        soundHintsEnabled = true,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun getOrCreateProfile(): UserProfile {
        val existing = dao.getProfileOnce()
        if (existing != null) return existing
        val created = UserProfile(id = 1)
        dao.upsertProfile(created)
        return created
    }

    suspend fun updateDisplayName(rawName: String): Result<Unit> {
        return try {
            val safeName = rawName.trim().take(40).ifEmpty { "Chess Explorer" }
            val current = getOrCreateProfile()
            dao.upsertProfile(
                current.copy(
                    displayName = safeName,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveLessonCompletion(
        lessonId: String,
        stars: Int,
        attempts: Int,
        xpReward: Int
    ): Result<Unit> {
        return try {
            require(lessonId.isNotBlank() && lessonId.length <= 128) { "Invalid lessonId" }
            val safeStars = stars.coerceIn(1, 3).toLong()
            val safeAttempts = attempts.coerceIn(1, 1000).toLong()
            val now = System.currentTimeMillis()

            val existing = dao.getLessonProgress(lessonId)
            val wasAlreadyCompleted = existing?.completed == true

            val nextLesson = if (existing == null) {
                LessonProgress(
                    lessonId = lessonId,
                    stars = safeStars,
                    completed = true,
                    bestAttempts = safeAttempts,
                    updatedAtMillis = now
                )
            } else {
                existing.copy(
                    stars = max(existing.stars, safeStars),
                    completed = true,
                    bestAttempts = minOf(existing.bestAttempts, safeAttempts),
                    updatedAtMillis = now
                )
            }
            dao.upsertLessonProgress(nextLesson)

            val profile = getOrCreateProfile()
            val earnedXp = if (wasAlreadyCompleted) (xpReward / 4).coerceAtLeast(10).toLong() else xpReward.toLong()
            val nextXp = (profile.xp + earnedXp).coerceAtMost(1_000_000L)
            val nextLessons = if (wasAlreadyCompleted) profile.lessonsCompleted else (profile.lessonsCompleted + 1L).coerceAtMost(1000L)
            val xpTier = tierForXp(nextXp)
            val currentTier = profile.resolvedTier()
            val nextTier = SkillTier.entries[maxOf(currentTier.ordinal, xpTier.ordinal).coerceAtMost(SkillTier.entries.lastIndex)]

            dao.upsertProfile(
                profile.copy(
                    xp = nextXp,
                    lessonsCompleted = nextLessons,
                    currentTier = nextTier.name,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun savePuzzleCompletion(
        puzzleId: String,
        stars: Int,
        attempts: Int,
        xpReward: Int
    ): Result<Unit> {
        return try {
            require(puzzleId.isNotBlank() && puzzleId.length <= 128) { "Invalid puzzleId" }
            val safeStars = stars.coerceIn(1, 3).toLong()
            val safeAttempts = attempts.coerceIn(1, 10000).toLong()
            val now = System.currentTimeMillis()

            val existing = dao.getPuzzleProgress(puzzleId)
            val wasSolved = existing?.solved == true

            val nextPuzzle = if (existing == null) {
                PuzzleProgress(
                    puzzleId = puzzleId,
                    solved = true,
                    stars = safeStars,
                    attempts = safeAttempts,
                    updatedAtMillis = now
                )
            } else {
                existing.copy(
                    solved = true,
                    stars = max(existing.stars, safeStars),
                    attempts = (existing.attempts + safeAttempts).coerceAtMost(10000L),
                    updatedAtMillis = now
                )
            }
            dao.upsertPuzzleProgress(nextPuzzle)

            val profile = getOrCreateProfile()
            val earnedXp = if (wasSolved) 10L else xpReward.toLong()
            val nextXp = (profile.xp + earnedXp).coerceAtMost(1_000_000L)
            val nextSolved = if (wasSolved) profile.puzzlesSolved else (profile.puzzlesSolved + 1L).coerceAtMost(100_000L)
            val xpTier = tierForXp(nextXp)
            val currentTier = profile.resolvedTier()
            val nextTier = SkillTier.entries[maxOf(currentTier.ordinal, xpTier.ordinal).coerceAtMost(SkillTier.entries.lastIndex)]

            dao.upsertProfile(
                profile.copy(
                    xp = nextXp,
                    puzzlesSolved = nextSolved,
                    currentTier = nextTier.name,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        bot: ChessBot,
        playerColor: PieceColor,
        outcome: MatchOutcome,
        moveCount: Int,
        xpReward: Int
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            dao.insertMatchRecord(
                MatchRecord(
                    botId = bot.id,
                    botName = bot.name.take(60),
                    botRating = bot.rating.coerceIn(100, 3000).toLong(),
                    playerColor = playerColor.name,
                    outcome = outcome.name,
                    moveCount = moveCount.coerceIn(0, 500).toLong(),
                    createdAtMillis = now
                )
            )

            val profile = getOrCreateProfile()
            val nextXp = (profile.xp + xpReward.toLong()).coerceAtMost(1_000_000L)
            val nextWins = if (outcome == MatchOutcome.WIN) (profile.aiWins + 1L).coerceAtMost(100_000L) else profile.aiWins
            val nextGames = (profile.aiGamesPlayed + 1L).coerceAtMost(100_000L)
            val xpTier = tierForXp(nextXp)
            val currentTier = profile.resolvedTier()
            val nextTier = SkillTier.entries[maxOf(currentTier.ordinal, xpTier.ordinal).coerceAtMost(SkillTier.entries.lastIndex)]

            dao.upsertProfile(
                profile.copy(
                    xp = nextXp,
                    aiWins = nextWins,
                    aiGamesPlayed = nextGames,
                    currentTier = nextTier.name,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateBoardTheme(theme: BoardThemeOption): Result<Unit> {
        return try {
            val profile = getOrCreateProfile()
            dao.upsertProfile(
                profile.copy(
                    boardTheme = theme.name,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSoundHints(enabled: Boolean): Result<Unit> {
        return try {
            val profile = getOrCreateProfile()
            dao.upsertProfile(
                profile.copy(
                    soundHintsEnabled = enabled,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveDailyCompletion(
        dateKey: String,
        scenarioId: String,
        level: Int,
        movesRequired: Int,
        stars: Int,
        xpReward: Int
    ): Result<Unit> {
        return try {
            require(dateKey.isNotBlank() && dateKey.length <= 128) { "Invalid dateKey" }
            require(scenarioId.isNotBlank() && scenarioId.length <= 128) { "Invalid scenarioId" }
            val safeLevel = level.coerceIn(1, 5).toLong()
            val safeMoves = movesRequired.coerceIn(1, 5).toLong()
            val safeStars = stars.coerceIn(1, 3).toLong()
            val now = System.currentTimeMillis()

            val existing = dao.getDailyCompletion(dateKey)
            val wasSolved = existing?.solved == true

            val nextDaily = if (existing == null) {
                DailyCompletion(
                    dateKey = dateKey,
                    scenarioId = scenarioId,
                    level = safeLevel,
                    movesRequired = safeMoves,
                    stars = safeStars,
                    solved = true,
                    updatedAtMillis = now
                )
            } else {
                existing.copy(
                    scenarioId = scenarioId,
                    level = safeLevel,
                    movesRequired = safeMoves,
                    stars = max(existing.stars, safeStars),
                    solved = true,
                    updatedAtMillis = now
                )
            }
            dao.upsertDailyCompletion(nextDaily)

            if (!wasSolved) {
                val profile = getOrCreateProfile()
                val nextXp = (profile.xp + xpReward.toLong()).coerceAtMost(1_000_000L)
                val nextStreak = (profile.streakDays + 1L).coerceAtMost(10000L)
                val xpTier = tierForXp(nextXp)
                val currentTier = profile.resolvedTier()
                val nextTier = SkillTier.entries[maxOf(currentTier.ordinal, xpTier.ordinal).coerceAtMost(SkillTier.entries.lastIndex)]
                dao.upsertProfile(
                    profile.copy(
                        xp = nextXp,
                        streakDays = nextStreak,
                        currentTier = nextTier.name,
                        updatedAtMillis = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveGatePass(
        gateId: String,
        level: Int,
        botId: String,
        xpReward: Int
    ): Result<Unit> {
        return try {
            require(gateId.isNotBlank() && gateId.length <= 128) { "Invalid gateId" }
            require(botId.isNotBlank() && botId.length <= 128) { "Invalid botId" }
            val safeLevel = level.coerceIn(1, 5).toLong()
            val now = System.currentTimeMillis()

            val existing = dao.getGateProgress(gateId)
            val wasAlreadyPassed = existing?.passed == true

            dao.upsertGateProgress(
                GateProgress(
                    gateId = gateId,
                    level = safeLevel,
                    passed = true,
                    botId = botId,
                    updatedAtMillis = now
                )
            )

            if (!wasAlreadyPassed) {
                val profile = getOrCreateProfile()
                val nextXp = (profile.xp + xpReward.toLong()).coerceAtMost(1_000_000L)
                val targetTierOrdinal = level.coerceIn(1, 4)
                val xpTier = tierForXp(nextXp)
                val currentTier = profile.resolvedTier()
                val promotedTier = SkillTier.entries[
                    maxOf(currentTier.ordinal, maxOf(xpTier.ordinal, targetTierOrdinal))
                        .coerceAtMost(SkillTier.entries.lastIndex)
                ]
                dao.upsertProfile(
                    profile.copy(
                        xp = nextXp,
                        currentTier = promotedTier.name,
                        updatedAtMillis = now
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
