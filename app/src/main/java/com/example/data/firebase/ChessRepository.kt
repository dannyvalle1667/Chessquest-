package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.chess.ChessBot
import com.example.chess.PieceColor
import com.example.data.SkillTier
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max

class ChessRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun tierForXp(xp: Long): SkillTier = when {
        xp >= 900 -> SkillTier.MASTER
        xp >= 550 -> SkillTier.STRATEGIST
        xp >= 300 -> SkillTier.TACTICIAN
        xp >= 120 -> SkillTier.EXPLORER
        else -> SkillTier.NOVICE
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/lessonProgress"
        emitAll(
            db.collection("users").document(userId).collection("lessonProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePuzzleProgress(userId: String): Flow<List<PuzzleProgress>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/puzzleProgress"
        emitAll(
            db.collection("users").document(userId).collection("puzzleProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PuzzleProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMatchHistory(userId: String): Flow<List<MatchRecord>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/matchHistory"
        emitAll(
            db.collection("users").document(userId).collection("matchHistory")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MatchRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(rawDisplayName: String?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = rawDisplayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() } ?: "Chess Explorer"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "xp" to 0L,
                    "streakDays" to 1L,
                    "puzzlesSolved" to 0L,
                    "lessonsCompleted" to 0L,
                    "aiWins" to 0L,
                    "aiGamesPlayed" to 0L,
                    "currentTier" to SkillTier.NOVICE.name,
                    "boardTheme" to BoardThemeOption.WOOD.name,
                    "soundHintsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveLessonCompletion(
        lessonId: String,
        stars: Int,
        attempts: Int,
        xpReward: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lessonProgress/$lessonId"
        return try {
            val uid = requireUserId()
            require(lessonId.isNotBlank() && lessonId.length <= 128) { "Invalid lessonId" }
            val safeStars = stars.coerceIn(1, 3).toLong()
            val safeAttempts = attempts.coerceIn(1, 1000).toLong()

            val lessonRef = db.collection("users").document(uid)
                .collection("lessonProgress").document(lessonId)
            docPath = lessonRef.path
            val existingLesson = lessonRef.get().await()
            val wasAlreadyCompleted = existingLesson.exists() && (existingLesson.getBoolean("completed") == true)

            if (!existingLesson.exists()) {
                lessonRef.set(
                    mapOf(
                        "userId" to uid,
                        "lessonId" to lessonId,
                        "stars" to safeStars,
                        "completed" to true,
                        "bestAttempts" to safeAttempts,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevStars = existingLesson.getLong("stars") ?: 0L
                val prevBest = existingLesson.getLong("bestAttempts") ?: safeAttempts
                lessonRef.update(
                    mapOf(
                        "stars" to max(prevStars, safeStars),
                        "completed" to true,
                        "bestAttempts" to minOf(prevBest, safeAttempts),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Update profile summary XP and completed lessons count
            val profileRef = db.collection("users").document(uid)
            val profileSnap = profileRef.get().await()
            if (profileSnap.exists()) {
                val curXp = profileSnap.getLong("xp") ?: 0L
                val curLessons = profileSnap.getLong("lessonsCompleted") ?: 0L
                val earnedXp = if (wasAlreadyCompleted) (xpReward / 4).coerceAtLeast(10).toLong() else xpReward.toLong()
                val nextXp = (curXp + earnedXp).coerceAtMost(1_000_000L)
                val nextLessons = if (wasAlreadyCompleted) curLessons else (curLessons + 1L).coerceAtMost(1000L)
                profileRef.update(
                    mapOf(
                        "xp" to nextXp,
                        "lessonsCompleted" to nextLessons,
                        "currentTier" to tierForXp(nextXp).name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePuzzleCompletion(
        puzzleId: String,
        stars: Int,
        attempts: Int,
        xpReward: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/puzzleProgress/$puzzleId"
        return try {
            val uid = requireUserId()
            require(puzzleId.isNotBlank() && puzzleId.length <= 128) { "Invalid puzzleId" }
            val safeStars = stars.coerceIn(1, 3).toLong()
            val safeAttempts = attempts.coerceIn(1, 10000).toLong()

            val puzzleRef = db.collection("users").document(uid)
                .collection("puzzleProgress").document(puzzleId)
            docPath = puzzleRef.path
            val existingPuzzle = puzzleRef.get().await()
            val wasSolved = existingPuzzle.exists() && (existingPuzzle.getBoolean("solved") == true)

            if (!existingPuzzle.exists()) {
                puzzleRef.set(
                    mapOf(
                        "userId" to uid,
                        "puzzleId" to puzzleId,
                        "solved" to true,
                        "stars" to safeStars,
                        "attempts" to safeAttempts,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevStars = existingPuzzle.getLong("stars") ?: 0L
                val prevAttempts = existingPuzzle.getLong("attempts") ?: 0L
                puzzleRef.update(
                    mapOf(
                        "solved" to true,
                        "stars" to max(prevStars, safeStars),
                        "attempts" to (prevAttempts + safeAttempts).coerceAtMost(10000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val profileRef = db.collection("users").document(uid)
            val profileSnap = profileRef.get().await()
            if (profileSnap.exists()) {
                val curXp = profileSnap.getLong("xp") ?: 0L
                val curSolved = profileSnap.getLong("puzzlesSolved") ?: 0L
                val earnedXp = if (wasSolved) 10L else xpReward.toLong()
                val nextXp = (curXp + earnedXp).coerceAtMost(1_000_000L)
                val nextSolved = if (wasSolved) curSolved else (curSolved + 1L).coerceAtMost(100_000L)
                profileRef.update(
                    mapOf(
                        "xp" to nextXp,
                        "puzzlesSolved" to nextSolved,
                        "currentTier" to tierForXp(nextXp).name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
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
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/matchHistory"
        return try {
            val uid = requireUserId()
            val matchRef = db.collection("users").document(uid)
                .collection("matchHistory").document()
            docPath = matchRef.path
            matchRef.set(
                mapOf(
                    "userId" to uid,
                    "botId" to bot.id,
                    "botName" to bot.name.take(60),
                    "botRating" to bot.rating.coerceIn(100, 3000).toLong(),
                    "playerColor" to playerColor.name,
                    "outcome" to outcome.name,
                    "moveCount" to moveCount.coerceIn(0, 500).toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val profileRef = db.collection("users").document(uid)
            val profileSnap = profileRef.get().await()
            if (profileSnap.exists()) {
                val curXp = profileSnap.getLong("xp") ?: 0L
                val curWins = profileSnap.getLong("aiWins") ?: 0L
                val curGames = profileSnap.getLong("aiGamesPlayed") ?: 0L
                val nextXp = (curXp + xpReward.toLong()).coerceAtMost(1_000_000L)
                val nextWins = if (outcome == MatchOutcome.WIN) (curWins + 1L).coerceAtMost(100_000L) else curWins
                val nextGames = (curGames + 1L).coerceAtMost(100_000L)
                profileRef.update(
                    mapOf(
                        "xp" to nextXp,
                        "aiWins" to nextWins,
                        "aiGamesPlayed" to nextGames,
                        "currentTier" to tierForXp(nextXp).name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBoardTheme(theme: BoardThemeOption): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            profileRef.update(
                mapOf(
                    "boardTheme" to theme.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSoundHints(enabled: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val profileRef = db.collection("users").document(uid)
            docPath = profileRef.path
            profileRef.update(
                mapOf(
                    "soundHintsEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeDailyCompletions(userId: String): Flow<List<DailyCompletion>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/dailyCompletions"
        emitAll(
            db.collection("users").document(userId).collection("dailyCompletions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DailyCompletion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGateProgress(userId: String): Flow<List<GateProgress>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/gateProgress"
        emitAll(
            db.collection("users").document(userId).collection("gateProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(GateProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveDailyCompletion(
        dateKey: String,
        scenarioId: String,
        level: Int,
        movesRequired: Int,
        stars: Int,
        xpReward: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dailyCompletions/$dateKey"
        return try {
            val uid = requireUserId()
            require(dateKey.isNotBlank() && dateKey.length <= 128) { "Invalid dateKey" }
            require(scenarioId.isNotBlank() && scenarioId.length <= 128) { "Invalid scenarioId" }
            val safeLevel = level.coerceIn(1, 5).toLong()
            val safeMoves = movesRequired.coerceIn(1, 5).toLong()
            val safeStars = stars.coerceIn(1, 3).toLong()

            val dailyRef = db.collection("users").document(uid)
                .collection("dailyCompletions").document(dateKey)
            docPath = dailyRef.path
            val existingDaily = dailyRef.get().await()
            val wasSolved = existingDaily.exists() && (existingDaily.getBoolean("solved") == true)

            if (!existingDaily.exists()) {
                dailyRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "scenarioId" to scenarioId,
                        "level" to safeLevel,
                        "movesRequired" to safeMoves,
                        "stars" to safeStars,
                        "solved" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevStars = existingDaily.getLong("stars") ?: 1L
                dailyRef.update(
                    mapOf(
                        "scenarioId" to scenarioId,
                        "level" to safeLevel,
                        "movesRequired" to safeMoves,
                        "stars" to max(prevStars, safeStars),
                        "solved" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (!wasSolved) {
                val profileRef = db.collection("users").document(uid)
                val profileSnap = profileRef.get().await()
                if (profileSnap.exists()) {
                    val curXp = profileSnap.getLong("xp") ?: 0L
                    val curStreak = profileSnap.getLong("streakDays") ?: 1L
                    val nextXp = (curXp + xpReward.toLong()).coerceAtMost(1_000_000L)
                    val nextStreak = (curStreak + 1L).coerceAtMost(10000L)
                    profileRef.update(
                        mapOf(
                            "xp" to nextXp,
                            "streakDays" to nextStreak,
                            "currentTier" to tierForXp(nextXp).name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveGatePass(
        gateId: String,
        level: Int,
        botId: String,
        xpReward: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gateProgress/$gateId"
        return try {
            val uid = requireUserId()
            require(gateId.isNotBlank() && gateId.length <= 128) { "Invalid gateId" }
            require(botId.isNotBlank() && botId.length <= 128) { "Invalid botId" }
            val safeLevel = level.coerceIn(1, 5).toLong()

            val gateRef = db.collection("users").document(uid)
                .collection("gateProgress").document(gateId)
            docPath = gateRef.path
            val existingGate = gateRef.get().await()
            val wasAlreadyPassed = existingGate.exists() && (existingGate.getBoolean("passed") == true)

            if (!existingGate.exists()) {
                gateRef.set(
                    mapOf(
                        "userId" to uid,
                        "gateId" to gateId,
                        "level" to safeLevel,
                        "passed" to true,
                        "botId" to botId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                gateRef.update(
                    mapOf(
                        "passed" to true,
                        "botId" to botId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (!wasAlreadyPassed) {
                val profileRef = db.collection("users").document(uid)
                val profileSnap = profileRef.get().await()
                if (profileSnap.exists()) {
                    val curXp = profileSnap.getLong("xp") ?: 0L
                    val nextXp = (curXp + xpReward.toLong()).coerceAtMost(1_000_000L)
                    val targetTierOrdinal = level.coerceIn(1, 4) // Passing level N promotes to tier index N (level N+1)
                    val xpTier = tierForXp(nextXp)
                    val promotedTier = SkillTier.entries[maxOf(xpTier.ordinal, targetTierOrdinal).coerceAtMost(SkillTier.entries.lastIndex)]
                    profileRef.update(
                        mapOf(
                            "xp" to nextXp,
                            "currentTier" to promotedTier.name,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
