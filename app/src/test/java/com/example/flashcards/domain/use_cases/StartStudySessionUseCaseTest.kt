package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.data_sources.local.InMemoryQuestionDao
import com.example.flashcards.data.data_sources.local.InMemorySubjectDao
import com.example.flashcards.data.repositories.FlashcardRepositoryImpl
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StartStudySessionUseCaseTest {

    private suspend fun createDeck(): Pair<FlashcardRepositoryImpl, List<Question>> {
        val repository = FlashcardRepositoryImpl(InMemorySubjectDao(), InMemoryQuestionDao())
        val subject = repository.addSubject("Kotlin")
        repository.addQuestion(subject.id, "What is val?", "Read-only", Difficulty.EASY)
        repository.addQuestion(subject.id, "What is var?", "Mutable", Difficulty.EASY)
        repository.addQuestion(subject.id, "What is Flow?", "Cold stream", Difficulty.MEDIUM)
        repository.addQuestion(subject.id, "What is suspend?", "Async marker", Difficulty.MEDIUM)
        repository.addQuestion(subject.id, "What is sealed?", "Restricted hierarchy", Difficulty.HARD)
        val questions = repository.observeQuestions(subject.id).first()
        return repository to questions
    }

    @Test
    fun withoutFilterAndShuffle_returnsEveryCardInOrder() = runTest {
        val (repository, questions) = createDeck()
        val useCase = StartStudySessionUseCase(repository)
        val subjectId = questions.first().subjectId

        val deck = useCase(subjectId = subjectId, difficulty = null, shuffle = false)

        assertEquals(questions, deck)
    }

    @Test
    fun withDifficultyFilter_returnsOnlyMatchingCards() = runTest {
        val (repository, questions) = createDeck()
        val useCase = StartStudySessionUseCase(repository)
        val subjectId = questions.first().subjectId

        val deck = useCase(subjectId = subjectId, difficulty = Difficulty.MEDIUM, shuffle = false)

        assertEquals(
            questions.filter { it.difficulty == Difficulty.MEDIUM },
            deck
        )
    }

    @Test
    fun difficultyFilter_withNoMatches_returnsEmptyDeck() = runTest {
        val repository = FlashcardRepositoryImpl(InMemorySubjectDao(), InMemoryQuestionDao())
        val subject = repository.addSubject("Empty")
        repository.addQuestion(subject.id, "Q", "A", Difficulty.EASY)
        val useCase = StartStudySessionUseCase(repository)

        val deck = useCase(subjectId = subject.id, difficulty = Difficulty.HARD, shuffle = false)

        assertEquals(emptyList<Question>(), deck)
    }

    @Test
    fun shuffleByDefault_keepsEveryCardButChangesOrder() = runTest {
        val (repository, questions) = createDeck()
        val useCase = StartStudySessionUseCase(repository)
        val subjectId = questions.first().subjectId

        // Default invocation shuffles: content is preserved as a permutation...
        repeat(10) {
            val deck = useCase(subjectId)
            assertEquals(questions.sortedBy { it.id }, deck.sortedBy { it.id })
        }

        // ...and across several draws at least one order differs from insertion order.
        val anyShuffled = (1..10).any { useCase(subjectId) != questions }
        assertTrue("Expected at least one shuffled order across 10 draws", anyShuffled)
    }
}
