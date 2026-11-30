package com.example.flashcards.data.data_sources.remote.dto

/**
 * Shape of a single question inside the JSON returned by the AI model.
 *
 * Fields are nullable because the model's output cannot be trusted: a missing or blank
 * value is dropped later instead of failing the whole response.
 */
data class AiQuestionDto(
    val question: String? = null,
    val expectedAnswer: String? = null,
    val difficulty: String? = null
)

/**
 * Envelope that wraps the model's generated questions.
 */
data class AiQuestionResponse(
    val questions: List<AiQuestionDto>? = null
)