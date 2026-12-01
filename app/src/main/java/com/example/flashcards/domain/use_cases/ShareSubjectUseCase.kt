package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.DeckRepository
import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.SharedQuestion
import com.example.flashcards.domain.models.Subject
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Uploads a local subject and all of its questions to Cloud Firestore,
 * making it available to the community as a shared deck.
 *
 * Returns the id of the created Firestore document.
 */
class ShareSubjectUseCase @Inject constructor(
    private val flashcardRepository: FlashcardRepository,
    private val deckRepository: DeckRepository
) {
    suspend operator fun invoke(subject: Subject): String {
        val questions = flashcardRepository.observeQuestions(subject.id).first()
            .map { question ->
                SharedQuestion(
                    text = question.text,
                    expectedAnswer = question.expectedAnswer,
                    difficulty = question.difficulty
                )
            }
        require(questions.isNotEmpty()) { "Subject \"${subject.name}\" has no questions to share" }

        return deckRepository.shareDeck(subject.name, questions)
    }
}
