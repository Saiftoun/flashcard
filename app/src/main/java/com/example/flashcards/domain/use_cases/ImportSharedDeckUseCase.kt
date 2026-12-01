package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.SharedDeck
import com.example.flashcards.domain.models.Subject
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Imports a community deck into the local Room database.
 *
 * Idempotent: if a subject with the same name (trimmed, ignoring case) already
 * exists, nothing is written and [ImportDeckResult.AlreadyImported] is returned,
 * so tapping Import twice never duplicates a deck.
 *
 * Blank questions are skipped as a safety net against malformed shared content.
 */
class ImportSharedDeckUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(deck: SharedDeck): ImportDeckResult {
        require(deck.subjectName.isNotBlank()) { "Shared deck has no subject name" }

        val existing = repository.observeSubjects().first()
            .find { it.name.trim().equals(deck.subjectName.trim(), ignoreCase = true) }
        if (existing != null) {
            return ImportDeckResult.AlreadyImported(existing)
        }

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
        return ImportDeckResult.Imported(subject)
    }
}

/**
 * Outcome of importing a shared deck.
 */
sealed interface ImportDeckResult {
    /** The deck was written to Room as a new subject with its questions. */
    data class Imported(val subject: Subject) : ImportDeckResult

    /** A subject with the same name already existed; nothing was written. */
    data class AlreadyImported(val subject: Subject) : ImportDeckResult
}
