package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Loads a fixed deck of [Question]s for one study session of [subjectId].
 *
 * A snapshot is taken instead of a live stream so the deck cannot change
 * underneath a running session and invalidate its index or score.
 *
 * @param difficulty optional difficulty filter; null (the default) keeps every card.
 * @param shuffle whether the deck is shuffled; on by default so each session
 *   presents the cards in a different order.
 */
class StartStudySessionUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(
        subjectId: Long,
        difficulty: Difficulty? = null,
        shuffle: Boolean = true
    ): List<Question> {
        val deck = repository.observeQuestions(subjectId)
            .first()
            .filter { question -> difficulty == null || question.difficulty == difficulty }

        return if (shuffle) deck.shuffled() else deck
    }
}
