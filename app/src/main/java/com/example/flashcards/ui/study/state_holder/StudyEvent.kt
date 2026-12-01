package com.example.flashcards.ui.study.state_holder

import com.example.flashcards.domain.models.Difficulty

/**
 * User actions and session triggers handled by the study ViewModel.
 */
sealed interface StudyEvent {

    /**
     * Loads the questions of [subjectId] and starts a fresh session for that subject.
     *
     * @param difficulty optional difficulty filter for the deck (null = all cards).
     * @param shuffle whether the deck is shuffled (on by default).
     */
    data class StartSession(
        val subjectId: Long,
        val difficulty: Difficulty? = null,
        val shuffle: Boolean = true
    ) : StudyEvent

    /**
     * Restarts the current subject's session with a new difficulty filter
     * ([null] means all difficulties).
     */
    data class SetDifficultyFilter(val difficulty: Difficulty?) : StudyEvent

    /**
     * Restarts the current subject's session with shuffling turned on or off.
     */
    data class SetShuffle(val enabled: Boolean) : StudyEvent

    /**
     * Turns the current card over to show its expected answer.
     */
    data object FlipCard : StudyEvent

    /**
     * Records the current card as answered correctly. The card stays on screen
     * until the user moves on with [NextQuestion].
     */
    data object MarkCorrect : StudyEvent

    /**
     * Records the current card as answered incorrectly. The card stays on screen
     * until the user moves on with [NextQuestion].
     */
    data object MarkWrong : StudyEvent

    /**
     * Shows the next card, or finishes the session when the current card is the last one.
     */
    data object NextQuestion : StudyEvent

    /**
     * Starts the same session again from the first card with the score cleared.
     */
    data object Restart : StudyEvent
}
