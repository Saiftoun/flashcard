package com.example.flashcards.domain.models

/**
 * A single flashcard question linked to a [Subject] by [subjectId].
 */
data class Question(
    val id: Long,
    val subjectId: Long,
    val text: String,
    val expectedAnswer: String,
    val difficulty: Difficulty
)
