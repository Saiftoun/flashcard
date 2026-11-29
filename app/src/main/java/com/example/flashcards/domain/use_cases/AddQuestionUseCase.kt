package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import javax.inject.Inject

/**
 * Creates and persists a new [Question] under a given subject.
 */
class AddQuestionUseCase @Inject constructor(
    private val repository: FlashcardRepository
) {
    suspend operator fun invoke(
        subjectId: Long,
        text: String,
        expectedAnswer: String,
        difficulty: Difficulty
    ): Question = repository.addQuestion(
        subjectId = subjectId,
        text = text,
        expectedAnswer = expectedAnswer,
        difficulty = difficulty
    )
}
