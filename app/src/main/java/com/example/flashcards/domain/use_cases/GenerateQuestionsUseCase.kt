package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.AiFlashcardRepository
import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Subject
import com.example.flashcards.domain.validation.FlashcardValidator
import javax.inject.Inject

/**
 * Generates questions with AI and saves the valid ones to a subject in Room.
 *
 * This is the one place that touches both repositories, so the ViewModel can
 * trigger "generate and save" with a single call.
 */
class GenerateQuestionsUseCase @Inject constructor(
    private val aiRepository: AiFlashcardRepository,
    private val flashcardRepository: FlashcardRepository
) {

    suspend operator fun invoke(
        subjectId: Long,
        subjectName: String,
        count: Int = DEFAULT_QUESTION_COUNT
    ): GenerateQuestionsResult {
        val drafts = aiRepository.generateQuestions(subjectName = subjectName, count = count)

        // The validator only needs the subject to prove one is selected; the id/name are real.
        val subject = Subject(id = subjectId, name = subjectName)
        var saved = 0
        var skipped = 0

        drafts.forEach { draft ->
            val validation = FlashcardValidator.validateQuestion(
                selectedSubject = subject,
                text = draft.text,
                expectedAnswer = draft.expectedAnswer,
                difficulty = draft.difficulty
            )
            if (!validation.isValid) {
                skipped++
                return@forEach
            }

            flashcardRepository.addQuestion(
                subjectId = subjectId,
                text = validation.trimmedText,
                expectedAnswer = validation.trimmedExpectedAnswer,
                difficulty = draft.difficulty
            )
            saved++
        }

        return GenerateQuestionsResult(saved = saved, skipped = skipped)
    }

    companion object {
        const val DEFAULT_QUESTION_COUNT = 5
    }
}

/**
 * How many AI suggestions were persisted and how many were dropped as unusable.
 */
data class GenerateQuestionsResult(
    val saved: Int,
    val skipped: Int
)