package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Subject
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * Exposes a reactive stream of all available [Subject]s.
 */
class ObserveSubjectsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    operator fun invoke(): StateFlow<List<Subject>> = repository.observeSubjects()
}
