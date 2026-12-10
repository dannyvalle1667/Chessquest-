package com.example.data.firebase

import androidx.annotation.Keep
import com.example.data.SkillTier
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BoardThemeOption(val displayName: String) {
    WOOD("Classic Wood"),
    EMERALD("Forest Meadow"),
    SKY("Ocean Sky"),
    ROYAL("Royal Velvet");

    companion object {
        fun fromRaw(raw: String?): BoardThemeOption =
            entries.firstOrNull { it.name == raw } ?: WOOD
    }
}

enum class MatchOutcome(val label: String) {
    WIN("Victory"),
    LOSS("Good Try"),
    DRAW("Draw");

    companion object {
        fun fromRaw(raw: String?): MatchOutcome =
            entries.firstOrNull { it.name == raw } ?: DRAW
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Chess Explorer",
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val puzzlesSolved: Long = 0L,
    val lessonsCompleted: Long = 0L,
    val aiWins: Long = 0L,
    val aiGamesPlayed: Long = 0L,
    val currentTier: String = SkillTier.NOVICE.name,
    val boardTheme: String = BoardThemeOption.WOOD.name,
    val soundHintsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedTier(): SkillTier =
        SkillTier.entries.firstOrNull { it.name == currentTier } ?: SkillTier.NOVICE

    fun resolvedBoardTheme(): BoardThemeOption =
        BoardThemeOption.fromRaw(boardTheme)
}

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val stars: Long = 0L,
    val completed: Boolean = false,
    val bestAttempts: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PuzzleProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val puzzleId: String = "",
    val solved: Boolean = false,
    val stars: Long = 0L,
    val attempts: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val botId: String = "",
    val botName: String = "",
    val botRating: Long = 400L,
    val playerColor: String = "WHITE",
    val outcome: String = MatchOutcome.DRAW.name,
    val moveCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun resolvedOutcome(): MatchOutcome = MatchOutcome.fromRaw(outcome)
}

@Keep
@IgnoreExtraProperties
data class DailyCompletion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val scenarioId: String = "",
    val level: Long = 1L,
    val movesRequired: Long = 1L,
    val stars: Long = 3L,
    val solved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GateProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gateId: String = "",
    val level: Long = 1L,
    val passed: Boolean = false,
    val botId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

