package com.example.flashcards.data.repositories

import com.example.flashcards.domain.models.AiQuestionDraft

/**
 * Data access contract for AI-generated flashcard questions.
 *
 * Kept separate from [FlashcardRepository] so the Room-backed storage and the
 * AI-backed generation each stay small and independently fakeable in tests.
 */
interface AiFlashcardRepository {

    /**
     * Asks the AI for up to [count] question drafts about the subject named [subjectName].
     *
     * Drafts are cleaned up here: blank questions/answers are dropped and an unknown
     * difficulty falls back to [com.example.flashcards.domain.models.Difficulty.MEDIUM].
     */
    suspend fun generateQuestions(subjectName: String, count: Int): List<AiQuestionDraft>
}