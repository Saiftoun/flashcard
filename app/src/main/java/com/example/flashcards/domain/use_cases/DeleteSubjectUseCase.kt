package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import javax.inject.Inject

/**
 * Deletes the subject with [id]; the database removes its questions too.
 */
class DeleteSubjectUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(id: Long) = repository.deleteSubject(id)
}
