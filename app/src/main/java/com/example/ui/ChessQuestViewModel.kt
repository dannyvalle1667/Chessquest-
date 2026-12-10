package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessBot
import com.example.chess.PieceColor
import com.example.data.firebase.BoardThemeOption
import com.example.data.firebase.ChessRepository
import com.example.data.firebase.DailyCompletion
import com.example.data.firebase.GateProgress
import com.example.data.firebase.LessonProgress
import com.example.data.firebase.MatchOutcome
import com.example.data.firebase.MatchRecord
import com.example.data.firebase.PuzzleProgress
import com.example.data.firebase.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class ChessQuestViewModel(
    private val repository: ChessRepository,
    private val currentUserId: String,
    initialDisplayName: String?
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile(initialDisplayName)
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not sync profile."
            }
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val lessonProgressState: StateFlow<UiState<Map<String, LessonProgress>>> =
        repository.observeLessonProgress(currentUserId)
            .map<List<LessonProgress>, UiState<Map<String, LessonProgress>>> { list ->
                UiState.Success(list.associateBy { it.lessonId })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing lesson progress", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load lessons"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val puzzleProgressState: StateFlow<UiState<Map<String, PuzzleProgress>>> =
        repository.observePuzzleProgress(currentUserId)
            .map<List<PuzzleProgress>, UiState<Map<String, PuzzleProgress>>> { list ->
                UiState.Success(list.associateBy { it.puzzleId })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing puzzle progress", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load puzzles"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val matchHistoryState: StateFlow<UiState<List<MatchRecord>>> =
        repository.observeMatchHistory(currentUserId)
            .map<List<MatchRecord>, UiState<List<MatchRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing match history", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load match history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val dailyCompletionsState: StateFlow<UiState<Map<String, DailyCompletion>>> =
        repository.observeDailyCompletions(currentUserId)
            .map<List<DailyCompletion>, UiState<Map<String, DailyCompletion>>> { list ->
                UiState.Success(list.associateBy { it.dateKey })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing daily completions", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load daily challenges"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val gateProgressState: StateFlow<UiState<Map<String, GateProgress>>> =
        repository.observeGateProgress(currentUserId)
            .map<List<GateProgress>, UiState<Map<String, GateProgress>>> { list ->
                UiState.Success(list.associateBy { it.gateId })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing gate progress", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load level gates"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    fun saveLessonCompletion(lessonId: String, stars: Int, attempts: Int, xpReward: Int) {
        viewModelScope.launch {
            repository.saveLessonCompletion(lessonId, stars, attempts, xpReward)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to save lesson progress"
                }
        }
    }

    fun savePuzzleCompletion(puzzleId: String, stars: Int, attempts: Int, xpReward: Int) {
        viewModelScope.launch {
            repository.savePuzzleCompletion(puzzleId, stars, attempts, xpReward)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to save puzzle progress"
                }
        }
    }

    fun recordMatchResult(
        bot: ChessBot,
        playerColor: PieceColor,
        outcome: MatchOutcome,
        moveCount: Int,
        xpReward: Int
    ) {
        viewModelScope.launch {
            repository.recordMatchResult(bot, playerColor, outcome, moveCount, xpReward)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to save match record"
                }
        }
    }

    fun updateBoardTheme(theme: BoardThemeOption) {
        viewModelScope.launch {
            repository.updateBoardTheme(theme)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not update board theme"
                }
        }
    }

    fun updateSoundHints(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSoundHints(enabled)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not update hints setting"
                }
        }
    }

    fun saveDailyCompletion(
        dateKey: String,
        scenarioId: String,
        level: Int,
        movesRequired: Int,
        stars: Int,
        xpReward: Int
    ) {
        viewModelScope.launch {
            repository.saveDailyCompletion(dateKey, scenarioId, level, movesRequired, stars, xpReward)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to save daily challenge"
                }
        }
    }

    fun saveGatePass(gateId: String, level: Int, botId: String, xpReward: Int) {
        viewModelScope.launch {
            repository.saveGatePass(gateId, level, botId, xpReward)
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Failed to unlock next level"
                }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private companion object {
        const val TAG = "ChessQuestVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
