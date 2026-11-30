package com.example.flashcards.ui.study.state_holder

/**
 * Non-sticky one-shot UI effects emitted by the study ViewModel.
 */
sealed interface StudyEffect {

    /**
     * The last card has been answered: show the session summary.
     */
    data class SessionFinished(
        val correctCount: Int,
        val totalCount: Int
    ) : StudyEffect

    /**
     * A session action failed, for example while loading the subject's questions.
     */
    data class Error(val message: String) : StudyEffect
}
