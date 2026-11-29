package com.example.flashcards.domain.validation

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Subject

/**
 * Pure Kotlin validation functions for flashcard subjects and questions.
 */
object FlashcardValidator {

    /**
     * Validates a new subject [name] against [existingSubjects] without throwing.
     */
    fun validateSubject(
        name: String,
        existingSubjects: List<Subject>
    ): SubjectValidationResult {
        val trimmedName = name.trim()
        val errors = buildList {
            if (trimmedName.isEmpty()) {
                add(ValidationError.SUBJECT_NAME_BLANK)
            } else if (
                existingSubjects.any { it.name.trim().equals(trimmedName, ignoreCase = true) }
            ) {
                add(ValidationError.SUBJECT_NAME_DUPLICATE)
            }
        }
        return SubjectValidationResult(
            trimmedName = trimmedName,
            errors = errors
        )
    }

    /**
     * Validates all question fields independently and returns every applicable error.
     */
    fun validateQuestion(
        selectedSubject: Subject?,
        text: String,
        expectedAnswer: String,
        difficulty: Difficulty?
    ): QuestionValidationResult {
        val trimmedText = text.trim()
        val trimmedAnswer = expectedAnswer.trim()
        val errors = buildList {
            if (selectedSubject == null) {
                add(ValidationError.SUBJECT_REQUIRED)
            }
            if (trimmedText.isEmpty()) {
                add(ValidationError.QUESTION_TEXT_BLANK)
            }
            if (trimmedAnswer.isEmpty()) {
                add(ValidationError.EXPECTED_ANSWER_BLANK)
            }
            if (difficulty == null) {
                add(ValidationError.DIFFICULTY_REQUIRED)
            }
        }
        return QuestionValidationResult(
            trimmedText = trimmedText,
            trimmedExpectedAnswer = trimmedAnswer,
            errors = errors
        )
    }
}
