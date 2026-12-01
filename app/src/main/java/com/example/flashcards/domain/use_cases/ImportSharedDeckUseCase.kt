package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.SharedDeck
import com.example.flashcards.domain.models.Subject
import javax.inject.Inject

/**
 * Imports a community deck into the local Room database.
 *
 * Creates a new [Subject] with the deck's name and persists each question with
 * its original difficulty. Blank questions are skipped as a safety net against
 * malformed shared content.
 */
class ImportSharedDeckUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(deck: SharedDeck): Subject {
        require(deck.subjectName.isNotBlank()) { "Shared deck has no subject name" }

        val subject = repository.addSubject(deck.subjectName)
        deck.questions
            .filter { it.text.isNotBlank() && it.expectedAnswer.isNotBlank() }
            .forEach { question ->
                repository.addQuestion(
                    subjectId = subject.id,
                    text = question.text.trim(),
                    expectedAnswer = question.expectedAnswer.trim(),
                    difficulty = question.difficulty
                )
            }
        return subject
    }
}
