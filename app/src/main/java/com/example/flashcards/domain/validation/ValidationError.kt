package com.example.flashcards.domain.validation

/**
 * Pure validation error keys mapped to user-facing strings in the UI layer.
 */
enum class ValidationError {
    SUBJECT_NAME_BLANK,
    SUBJECT_NAME_DUPLICATE,
    SUBJECT_REQUIRED,
    QUESTION_TEXT_BLANK,
    EXPECTED_ANSWER_BLANK,
    DIFFICULTY_REQUIRED
}

/**
 * Result of validating a subject name before saving.
 */
data class SubjectValidationResult(
    val trimmedName: String,
    val errors: List<ValidationError>
) {
    val isValid: Boolean
        get() = errors.isEmpty()
}

/**
 * Result of validating question inputs before saving.
 */
data class QuestionValidationResult(
    val trimmedText: String,
    val trimmedExpectedAnswer: String,
    val errors: List<ValidationError>
) {
    val isValid: Boolean
        get() = errors.isEmpty()
}
