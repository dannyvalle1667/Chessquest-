package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.SkillTier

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

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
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
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    fun resolvedTier(): SkillTier =
        SkillTier.entries.firstOrNull { it.name == currentTier } ?: SkillTier.NOVICE

    fun resolvedBoardTheme(): BoardThemeOption =
        BoardThemeOption.fromRaw(boardTheme)
}

@Entity(tableName = "lesson_progress")
data class LessonProgress(
    @PrimaryKey val lessonId: String,
    val stars: Long = 0L,
    val completed: Boolean = false,
    val bestAttempts: Long = 1L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "puzzle_progress")
data class PuzzleProgress(
    @PrimaryKey val puzzleId: String,
    val solved: Boolean = false,
    val stars: Long = 0L,
    val attempts: Long = 1L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "match_history")
data class MatchRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val botId: String,
    val botName: String,
    val botRating: Long = 400L,
    val playerColor: String = "WHITE",
    val outcome: String = MatchOutcome.DRAW.name,
    val moveCount: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun resolvedOutcome(): MatchOutcome = MatchOutcome.fromRaw(outcome)
}

@Entity(tableName = "daily_completions")
data class DailyCompletion(
    @PrimaryKey val dateKey: String,
    val scenarioId: String,
    val level: Long = 1L,
    val movesRequired: Long = 1L,
    val stars: Long = 3L,
    val solved: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "gate_progress")
data class GateProgress(
    @PrimaryKey val gateId: String,
    val level: Long = 1L,
    val passed: Boolean = false,
    val botId: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)
