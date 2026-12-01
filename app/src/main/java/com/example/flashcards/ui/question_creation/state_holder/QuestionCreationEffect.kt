package com.example.flashcards.ui.question_creation.state_holder

/**
 * Non-sticky one-shot UI effects emitted by [QuestionCreationViewModel].
 */
sealed interface QuestionCreationEffect {
    data object QuestionSaved : QuestionCreationEffect
    data class SubjectAdded(val name: String) : QuestionCreationEffect
    data class QuestionsGenerated(val saved: Int, val skipped: Int) : QuestionCreationEffect
    data object QuestionDeleted : QuestionCreationEffect
    data class SubjectDeleted(val name: String) : QuestionCreationEffect
    data class Error(val message: String) : QuestionCreationEffect
}
