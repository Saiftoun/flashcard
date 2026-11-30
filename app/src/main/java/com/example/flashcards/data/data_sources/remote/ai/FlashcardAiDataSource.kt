package com.example.flashcards.data.data_sources.remote.ai

import com.example.flashcards.data.data_sources.remote.dto.AiQuestionDto

/**
 * Network source that asks an AI model for flashcard questions about a subject.
 *
 * Implementations may throw when the request fails (no network, no Firebase config,
 * App Check rejection, quota). The use case and ViewModel surface that as an error.
 */
interface FlashcardAiDataSource {

    /**
     * Returns up to [count] AI-suggested questions for the subject named [subjectName].
     *
     * Parsed but not yet validated: blanks and unknown difficulties are handled above this layer.
     */
    suspend fun generateQuestions(subjectName: String, count: Int): List<AiQuestionDto>
}