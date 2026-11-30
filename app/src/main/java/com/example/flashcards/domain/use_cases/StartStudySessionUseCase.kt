package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Question
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Loads a fixed deck of [Question]s for one study session of [subjectId].
 *
 * A snapshot is taken instead of a live stream so the deck cannot change
 * underneath a running session and invalidate its index or score.
 */
class StartStudySessionUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(subjectId: Long): List<Question> =
        repository.observeQuestions(subjectId).first()
}
