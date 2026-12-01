package com.example.flashcards.ui.question_creation.state_holder

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject

/**
 * Editable text fields in the question creation form.
 */
enum class QuestionFormField {
    NEW_SUBJECT_NAME,
    QUESTION_TEXT,
    EXPECTED_ANSWER
}

/**
 * User events handled by [QuestionCreationViewModel].
 */
sealed interface QuestionCreationEvent {
    data class SelectSubject(val subject: Subject) : QuestionCreationEvent
    data class UpdateFormField(val field: QuestionFormField, val value: String) : QuestionCreationEvent
    data class UpdateDifficulty(val difficulty: Difficulty) : QuestionCreationEvent
    data class DeleteSubject(val subject: Subject) : QuestionCreationEvent
    data class DeleteQuestion(val question: Question) : QuestionCreationEvent
    data object AddSubject : QuestionCreationEvent
    data object SaveQuestion : QuestionCreationEvent
    data object GenerateQuestions : QuestionCreationEvent
}
