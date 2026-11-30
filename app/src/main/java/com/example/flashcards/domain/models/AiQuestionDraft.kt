package com.example.flashcards.domain.models

/**
 * A flashcard suggested by AI, before it is validated and saved to a subject.
 *
 * It has no id or subjectId yet: those only exist once the draft is persisted as a [Question].
 */
data class AiQuestionDraft(
    val text: String,
    val expectedAnswer: String,
    val difficulty: Difficulty
)