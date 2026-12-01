package com.example.flashcards.data.repositories

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject
import kotlinx.coroutines.flow.Flow

/**
 * Data access contract for managing flashcard subjects and questions.
 */
interface FlashcardRepository {

    /**
     * Emits the current list of subjects whenever it changes.
     */
    fun observeSubjects(): Flow<List<Subject>>

    /**
     * Emits the list of questions belonging to [subjectId] whenever it changes.
     */
    fun observeQuestions(subjectId: Long): Flow<List<Question>>

    /**
     * Creates and stores a new [Subject] with the given [name].
     */
    suspend fun addSubject(name: String): Subject

    /**
     * Creates and stores a new [Question] linked to [subjectId].
     */
    suspend fun addQuestion(
        subjectId: Long,
        text: String,
        expectedAnswer: String,
        difficulty: Difficulty
    ): Question

    /**
     * Deletes the subject with [id] (and, through the database cascade, its questions).
     */
    suspend fun deleteSubject(id: Long)

    /**
     * Deletes the question with [id].
     */
    suspend fun deleteQuestion(id: Long)
}
