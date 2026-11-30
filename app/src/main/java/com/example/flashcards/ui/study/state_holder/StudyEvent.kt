package com.example.flashcards.ui.study.state_holder

/**
 * User actions and session triggers handled by the study ViewModel.
 */
sealed interface StudyEvent {

    /**
     * Loads the questions of [subjectId] and starts a fresh session for that subject.
     */
    data class StartSession(val subjectId: Long) : StudyEvent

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
