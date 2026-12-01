package com.example.flashcards.ui.study.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.use_cases.StartStudySessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Runs one flashcard study session: loads a subject's deck, tracks the current
 * card, its revealed/marked state, and the running score.
 */
@HiltViewModel
class StudyViewModel @Inject constructor(
    private val startStudySessionUseCase: StartStudySessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyState())
    val uiState: StateFlow<StudyState> = _uiState.asStateFlow()

    private val _effects = Channel<StudyEffect>(Channel.BUFFERED)
    val effects: Flow<StudyEffect> = _effects.receiveAsFlow()

    private var sessionJob: Job? = null
    private var currentSubjectId: Long? = null

    /**
     * Dispatches a UI [event] to update state or trigger an action.
     */
    fun onEvent(event: StudyEvent) {
        when (event) {
            is StudyEvent.StartSession ->
                startSession(event.subjectId, event.difficulty, event.shuffle)
            is StudyEvent.SetDifficultyFilter -> applyDifficultyFilter(event.difficulty)
            is StudyEvent.SetShuffle -> applyShuffle(event.enabled)
            StudyEvent.FlipCard -> revealAnswer()
            StudyEvent.MarkCorrect -> markAnswer(isCorrect = true)
            StudyEvent.MarkWrong -> markAnswer(isCorrect = false)
            StudyEvent.NextQuestion -> nextQuestion()
            StudyEvent.Restart -> restartSession()
        }
    }

    private fun startSession(
        subjectId: Long,
        difficulty: Difficulty?,
        shuffle: Boolean
    ) {
        currentSubjectId = subjectId

        // Cancel any in-flight load so an old subject can never overwrite the new session.
        sessionJob?.cancel()

        // A fresh session starts from zero, even when restarting or switching subject.
        _uiState.value = StudyState(
            questions = emptyList(),
            isLoading = true,
            difficultyFilter = difficulty,
            shuffle = shuffle
        )

        sessionJob = viewModelScope.launch {
            val deck = try {
                startStudySessionUseCase(subjectId, difficulty, shuffle)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = StudyState(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load questions",
                    difficultyFilter = difficulty,
                    shuffle = shuffle
                )
                return@launch
            }
            _uiState.value = StudyState(
                questions = deck,
                isLoading = false,
                difficultyFilter = difficulty,
                shuffle = shuffle
            )
        }
    }

    /**
     * Restarts the session with [difficulty] applied (null keeps every card).
     * No-op while a deck is still loading or when the filter did not change.
     */
    private fun applyDifficultyFilter(difficulty: Difficulty?) {
        val subjectId = currentSubjectId ?: return
        val state = _uiState.value
        if (state.isLoading || state.difficultyFilter == difficulty) return
        startSession(subjectId, difficulty, state.shuffle)
    }

    /**
     * Restarts the session with shuffling turned on or off.
     * No-op while a deck is still loading or when the flag did not change.
     */
    private fun applyShuffle(enabled: Boolean) {
        val subjectId = currentSubjectId ?: return
        val state = _uiState.value
        if (state.isLoading || state.shuffle == enabled) return
        startSession(subjectId, state.difficultyFilter, enabled)
    }

    private fun revealAnswer() {
        _uiState.update { state ->
            if (state.isFinished || state.currentQuestion == null) {
                state
            } else {
                state.copy(isAnswerRevealed = true)
            }
        }
    }

    private fun markAnswer(isCorrect: Boolean) {
        _uiState.update { state ->
            val question = state.currentQuestion
            // Ignore repeat taps and taps after the session ended: one mark per card.
            if (state.isFinished || question == null || state.isCurrentAnswered) {
                state
            } else {
                state.copy(
                    correctCount = state.correctCount + if (isCorrect) 1 else 0,
                    wrongCount = state.wrongCount + if (isCorrect) 0 else 1,
                    isCurrentAnswered = true
                )
            }
        }
    }

    private fun nextQuestion() {
        val state = _uiState.value
        if (state.isFinished || state.currentQuestion == null) return

        if (state.currentIndex < state.questions.lastIndex) {
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    isAnswerRevealed = false,
                    isCurrentAnswered = false
                )
            }
        } else {
            _uiState.update { it.copy(isFinished = true, isAnswerRevealed = false) }
            viewModelScope.launch {
                _effects.send(
                    StudyEffect.SessionFinished(
                        correctCount = _uiState.value.correctCount,
                        totalCount = _uiState.value.questions.size
                    )
                )
            }
        }
    }

    private fun restartSession() {
        // Restart reloads the same subject through the use case with the active
        // filter and shuffle settings, so index and score reset.
        val subjectId = currentSubjectId ?: return
        val state = _uiState.value
        startSession(subjectId, state.difficultyFilter, state.shuffle)
    }
}
