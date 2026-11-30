package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Subject
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Exposes a reactive stream of all available [Subject]s.
 */
class ObserveSubjectsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    operator fun invoke(): Flow<List<Subject>> = repository.observeSubjects()
}
