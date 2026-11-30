package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.data_sources.local.InMemoryQuestionDao
import com.example.flashcards.data.data_sources.local.InMemorySubjectDao
import com.example.flashcards.data.repositories.AiFlashcardRepository
import com.example.flashcards.data.repositories.FlashcardRepositoryImpl
import com.example.flashcards.domain.models.AiQuestionDraft
import com.example.flashcards.domain.models.Difficulty
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GenerateQuestionsUseCaseTest {

    @Test
    fun savesValidDraftsAndSkipsUnusableOnes() = runTest {
        val flashcardRepository = FlashcardRepositoryImpl(
            InMemorySubjectDao(),
            InMemoryQuestionDao()
        )
        val subject = flashcardRepository.addSubject("Kotlin")
        val aiRepository = FakeAiFlashcardRepository(
            drafts = listOf(
                AiQuestionDraft("What is val?", "Read-only variable", Difficulty.EASY),
                AiQuestionDraft("   ", "Blank question text", Difficulty.MEDIUM),
                AiQuestionDraft("What is suspend?", "Marks a suspending function", Difficulty.HARD)
            )
        )
        val useCase = GenerateQuestionsUseCase(aiRepository, flashcardRepository)

        val result = useCase(subjectId = subject.id, subjectName = subject.name, count = 3)

        assertEquals(GenerateQuestionsResult(saved = 2, skipped = 1), result)
        assertEquals("Kotlin", aiRepository.requestedSubjectName)
        assertEquals(3, aiRepository.requestedCount)

        val savedQuestions = flashcardRepository.observeQuestions(subject.id).first()
        assertEquals(
            listOf("What is val?", "What is suspend?"),
            savedQuestions.map { it.text }
        )
    }

    @Test
    fun usesFiveQuestionsByDefault() = runTest {
        val flashcardRepository = FlashcardRepositoryImpl(
            InMemorySubjectDao(),
            InMemoryQuestionDao()
        )
        val subject = flashcardRepository.addSubject("Math")
        val aiRepository = FakeAiFlashcardRepository(drafts = emptyList())

        GenerateQuestionsUseCase(aiRepository, flashcardRepository)(
            subjectId = subject.id,
            subjectName = subject.name
        )

        assertEquals(GenerateQuestionsUseCase.DEFAULT_QUESTION_COUNT, aiRepository.requestedCount)
    }

    private class FakeAiFlashcardRepository(
        private val drafts: List<AiQuestionDraft>
    ) : AiFlashcardRepository {
        var requestedSubjectName: String? = null
        var requestedCount: Int? = null

        override suspend fun generateQuestions(
            subjectName: String,
            count: Int
        ): List<AiQuestionDraft> {
            requestedSubjectName = subjectName
            requestedCount = count
            return drafts
        }
    }
}