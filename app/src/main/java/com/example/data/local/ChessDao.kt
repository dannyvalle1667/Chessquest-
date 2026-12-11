package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChessDao {

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)

    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgress>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(lessonId: String): LessonProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgress)

    @Query("SELECT * FROM puzzle_progress")
    fun observePuzzleProgress(): Flow<List<PuzzleProgress>>

    @Query("SELECT * FROM puzzle_progress WHERE puzzleId = :puzzleId LIMIT 1")
    suspend fun getPuzzleProgress(puzzleId: String): PuzzleProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPuzzleProgress(progress: PuzzleProgress)

    @Query("SELECT * FROM match_history ORDER BY createdAtMillis DESC, id DESC LIMIT 20")
    fun observeMatchHistory(): Flow<List<MatchRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatchRecord(record: MatchRecord)

    @Query("SELECT * FROM daily_completions")
    fun observeDailyCompletions(): Flow<List<DailyCompletion>>

    @Query("SELECT * FROM daily_completions WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyCompletion(dateKey: String): DailyCompletion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCompletion(completion: DailyCompletion)

    @Query("SELECT * FROM gate_progress")
    fun observeGateProgress(): Flow<List<GateProgress>>

    @Query("SELECT * FROM gate_progress WHERE gateId = :gateId LIMIT 1")
    suspend fun getGateProgress(gateId: String): GateProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGateProgress(progress: GateProgress)
}
