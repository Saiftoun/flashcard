package com.example.flashcards.ui.study.state_holder

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question

/**
 * UI state for one flashcard study session: the ordered cards, which card is
 * showing, whether its answer is revealed and already marked, and the running score.
 */
data class StudyState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val isAnswerRevealed: Boolean = false,
    val isCurrentAnswered: Boolean = false,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val isFinished: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    /** Active difficulty filter for the deck; null means all difficulties. */
    val difficultyFilter: Difficulty? = null,
    /** Whether the deck was shuffled when the session started. */
    val shuffle: Boolean = true
) {

    /**
     * The card currently on screen, or null while loading or once the session is finished.
     */
    val currentQuestion: Question?
        get() = questions.getOrNull(currentIndex)

    /**
     * How many cards the user has already marked correct or wrong.
     */
    val answeredCount: Int
        get() = correctCount + wrongCount

    /**
     * Completed fraction of the session in the 0f..1f range, safe for an empty list.
     */
    val progress: Float
        get() = if (questions.isEmpty()) 0f else answeredCount.toFloat() / questions.size
}
