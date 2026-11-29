package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Subject
import javax.inject.Inject

/**
 * Creates and persists a new [Subject].
 */
class AddSubjectUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(name: String): Subject = repository.addSubject(name)
}
