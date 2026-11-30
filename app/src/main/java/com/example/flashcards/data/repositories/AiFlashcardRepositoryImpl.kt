package com.example.flashcards.data.repositories

import com.example.flashcards.data.data_sources.remote.ai.FlashcardAiDataSource
import com.example.flashcards.data.data_sources.remote.dto.AiQuestionDto
import com.example.flashcards.domain.models.AiQuestionDraft
import com.example.flashcards.domain.models.Difficulty
import javax.inject.Inject

/**
 * [AiFlashcardRepository] backed by the Firebase AI Logic data source.
 *
 * Maps the remote DTOs to domain drafts at this boundary, so the domain layer never
 * sees JSON shapes or raw difficulty strings.
 */
class AiFlashcardRepositoryImpl @Inject constructor(
    private val dataSource: FlashcardAiDataSource
) : AiFlashcardRepository {

    override suspend fun generateQuestions(subjectName: String, count: Int): List<AiQuestionDraft> =
        dataSource.generateQuestions(subjectName, count).mapNotNull { it.toDraft() }

    private fun AiQuestionDto.toDraft(): AiQuestionDraft? {
        val trimmedQuestion = question?.trim().orEmpty()
        val trimmedAnswer = expectedAnswer?.trim().orEmpty()
        if (trimmedQuestion.isEmpty() || trimmedAnswer.isEmpty()) return null

        return AiQuestionDraft(
            text = trimmedQuestion,
            expectedAnswer = trimmedAnswer,
            difficulty = difficulty.toDomainDifficulty()
        )
    }

    private fun String?.toDomainDifficulty(): Difficulty =
        when (this?.trim()?.uppercase()) {
            "EASY" -> Difficulty.EASY
            "HARD" -> Difficulty.HARD
            else -> Difficulty.MEDIUM
        }
}