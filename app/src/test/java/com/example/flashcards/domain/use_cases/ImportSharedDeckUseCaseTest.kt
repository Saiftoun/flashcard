package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.data_sources.local.InMemoryQuestionDao
import com.example.flashcards.data.data_sources.local.InMemorySubjectDao
import com.example.flashcards.data.repositories.FlashcardRepositoryImpl
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.SharedDeck
import com.example.flashcards.domain.models.SharedQuestion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportSharedDeckUseCaseTest {

    private fun createRepository(): FlashcardRepositoryImpl =
        FlashcardRepositoryImpl(InMemorySubjectDao(), InMemoryQuestionDao())

    private val ww2Deck = SharedDeck(
        id = "Aa6yjPQwS5fVNSzPtRCo",
        subjectName = "History",
        questions = listOf(
            SharedQuestion(
                text = "When did WW2 end?",
                expectedAnswer = "1945",
                difficulty = Difficulty.MEDIUM
            )
        )
    )

    @Test
    fun import_persistsSubjectAndItsQuestions() = runBlocking {
        val repository = createRepository()
        val useCase = ImportSharedDeckUseCase(repository)

        val result = useCase(ww2Deck)

        assertTrue(result is ImportDeckResult.Imported)
        val subject = (result as ImportDeckResult.Imported).subject

        // The subject shows up in the subject list (the chip on the main screen).
        assertEquals(listOf(subject), repository.observeSubjects().first())

        // The question is observable under that exact subject id.
        val questions = repository.observeQuestions(subject.id).first()
        assertEquals(1, questions.size)
        assertEquals("When did WW2 end?", questions[0].text)
        assertEquals("1945", questions[0].expectedAnswer)
        assertEquals(Difficulty.MEDIUM, questions[0].difficulty)
        assertEquals(subject.id, questions[0].subjectId)
    }

    @Test
    fun import_skipsBlankQuestionsButKeepsTheRest() = runBlocking {
        val repository = createRepository()
        val useCase = ImportSharedDeckUseCase(repository)

        val deck = ww2Deck.copy(
            questions = ww2Deck.questions + SharedQuestion("  ", "", Difficulty.EASY)
        )
        val result = useCase(deck)

        assertTrue(result is ImportDeckResult.Imported)
        val questions = repository.observeQuestions(
            (result as ImportDeckResult.Imported).subject.id
        ).first()
        assertEquals(1, questions.size)
    }

    @Test
    fun import_twice_returnsAlreadyImportedWithoutDuplicating() = runBlocking {
        val repository = createRepository()
        val useCase = ImportSharedDeckUseCase(repository)

        val first = useCase(ww2Deck)
        val second = useCase(ww2Deck)

        assertTrue(first is ImportDeckResult.Imported)
        assertTrue(second is ImportDeckResult.AlreadyImported)

        // No second subject, no duplicated questions.
        val subjects = repository.observeSubjects().first()
        assertEquals(1, subjects.size)
        assertEquals(1, repository.observeQuestions(subjects[0].id).first().size)
    }

    @Test
    fun import_existingNameMatchIsTrimAndCaseInsensitive() = runBlocking {
        val repository = createRepository()
        val useCase = ImportSharedDeckUseCase(repository)

        useCase(ww2Deck)
        val second = useCase(ww2Deck.copy(subjectName = "  history  "))

        assertTrue(second is ImportDeckResult.AlreadyImported)
        assertEquals(1, repository.observeSubjects().first().size)
    }

    @Test
    fun import_afterSubjectWasDeleted_importsAgain() = runBlocking {
        val repository = createRepository()
        val useCase = ImportSharedDeckUseCase(repository)

        val first = useCase(ww2Deck) as ImportDeckResult.Imported
        repository.deleteSubject(first.subject.id)

        val second = useCase(ww2Deck)

        assertTrue(second is ImportDeckResult.Imported)
        val subjects = repository.observeSubjects().first()
        assertEquals(1, subjects.size)
        assertEquals(1, repository.observeQuestions(subjects[0].id).first().size)
    }
}
