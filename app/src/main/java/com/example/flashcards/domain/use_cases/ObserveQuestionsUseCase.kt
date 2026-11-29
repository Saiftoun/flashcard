package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Question
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Exposes a reactive stream of [Question]s belonging to a specific subject.
 */
class ObserveQuestionsUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    operator fun invoke(subjectId: Long): Flow<List<Question>> =
        repository.observeQuestions(subjectId)
}
