package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import javax.inject.Inject

/**
 * Deletes the question with [id].
 */
class DeleteQuestionUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(id: Long) = repository.deleteQuestion(id)
}
