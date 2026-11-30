package com.example.flashcards.data.repositories

import com.example.flashcards.data.data_sources.remote.ai.FlashcardAiDataSource
import com.example.flashcards.data.data_sources.remote.dto.AiQuestionDto
import com.example.flashcards.domain.models.AiQuestionDraft
import com.example.flashcards.domain.models.Difficulty
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AiFlashcardRepositoryImplTest {

    @Test
    fun mapsDtosToDrafts_andDropsBlankOrUnknownEntries() = runTest {
        val dataSource = FakeFlashcardAiDataSource(
            responses = listOf(
                AiQuestionDto("  What is Room?  ", "  A SQLite abstraction  ", "easy"),
                AiQuestionDto("What is Flow?", "A cold stream", "unknown"),
                AiQuestionDto("   ", "Missing question", "EASY"),
                AiQuestionDto("Missing answer", "   ", "HARD")
            )
        )
        val repository = AiFlashcardRepositoryImpl(dataSource)

        val result = repository.generateQuestions("Kotlin", 5)

        assertEquals(
            listOf(
                AiQuestionDraft("What is Room?", "A SQLite abstraction", Difficulty.EASY),
                AiQuestionDraft("What is Flow?", "A cold stream", Difficulty.MEDIUM)
            ),
            result
        )
        assertEquals("Kotlin", dataSource.requestedSubjectName)
        assertEquals(5, dataSource.requestedCount)
    }

    private class FakeFlashcardAiDataSource(
        private val responses: List<AiQuestionDto>
    ) : FlashcardAiDataSource {
        var requestedSubjectName: String? = null
        var requestedCount: Int? = null

        override suspend fun generateQuestions(
            subjectName: String,
            count: Int
        ): List<AiQuestionDto> {
            requestedSubjectName = subjectName
            requestedCount = count
            return responses
        }
    }
}