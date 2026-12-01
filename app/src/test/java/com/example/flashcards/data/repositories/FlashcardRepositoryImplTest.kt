package com.example.flashcards.data.repositories

import com.example.flashcards.data.data_sources.local.InMemoryQuestionDao
import com.example.flashcards.data.data_sources.local.InMemorySubjectDao
import com.example.flashcards.domain.models.Difficulty
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FlashcardRepositoryImplTest {

    private fun createRepository(): FlashcardRepositoryImpl =
        FlashcardRepositoryImpl(InMemorySubjectDao(), InMemoryQuestionDao())

    @Test
    fun initialState_hasEmptySubjectsAndQuestions() = runBlocking {
        val repository = createRepository()

        assertEquals(emptyList<Any>(), repository.observeSubjects().first())
        assertEquals(emptyList<Any>(), repository.observeQuestions(1L).first())
    }

    @Test
    fun addSubject_emitsUpdatedSubjectsWithUniqueIds() = runBlocking {
        val repository = createRepository()

        val first = repository.addSubject("Kotlin")
        val second = repository.addSubject("Android")
        val third = repository.addSubject("Databases")

        val emitted = repository.observeSubjects().first()
        assertEquals(listOf(first, second, third), emitted)

        val uniqueIds = emitted.map { it.id }.toSet()
        assertEquals(3, uniqueIds.size)
    }

    @Test
    fun addQuestion_filtersBySubjectAndGeneratesUniqueIds() = runBlocking {
        val repository = createRepository()
        val kotlinSubject = repository.addSubject("Kotlin")
        val mathSubject = repository.addSubject("Math")

        val q1 = repository.addQuestion(
            subjectId = kotlinSubject.id,
            text = "What is val?",
            expectedAnswer = "A read-only reference.",
            difficulty = Difficulty.EASY
        )
        assertEquals(listOf(q1), repository.observeQuestions(kotlinSubject.id).first())
        assertEquals(emptyList<Any>(), repository.observeQuestions(mathSubject.id).first())

        val q2 = repository.addQuestion(
            subjectId = kotlinSubject.id,
            text = "What is Flow?",
            expectedAnswer = "An asynchronous cold data stream.",
            difficulty = Difficulty.MEDIUM
        )
        val q3 = repository.addQuestion(
            subjectId = mathSubject.id,
            text = "What is 2 + 2?",
            expectedAnswer = "4",
            difficulty = Difficulty.HARD
        )

        val kotlinQuestions = repository.observeQuestions(kotlinSubject.id).first()
        val mathQuestions = repository.observeQuestions(mathSubject.id).first()

        assertEquals(listOf(q1, q2), kotlinQuestions)
        assertEquals(listOf(q3), mathQuestions)

        val allQuestionIds = (kotlinQuestions + mathQuestions).map { it.id }.toSet()
        assertEquals(3, allQuestionIds.size)
    }

    @Test
    fun observeQuestions_emitsUpdatesToActiveCollector() = runBlocking {
        val repository = createRepository()
        val subject = repository.addSubject("Science")

        val emissionsDeferred = async(start = CoroutineStart.UNDISPATCHED) {
            repository.observeQuestions(subject.id).take(2).toList()
        }

        val added = repository.addQuestion(
            subjectId = subject.id,
            text = "What is H2O?",
            expectedAnswer = "Water",
            difficulty = Difficulty.EASY
        )

        assertEquals(listOf(emptyList(), listOf(added)), emissionsDeferred.await())
    }

    @Test
    fun deleteSubject_removesItFromObservations() = runBlocking {
        val repository = createRepository()
        val kotlin = repository.addSubject("Kotlin")
        val math = repository.addSubject("Math")

        repository.deleteSubject(kotlin.id)

        assertEquals(listOf(math), repository.observeSubjects().first())
    }

    @Test
    fun deleteQuestion_removesOnlyThatQuestion() = runBlocking {
        val repository = createRepository()
        val subject = repository.addSubject("Kotlin")
        val keep = repository.addQuestion(
            subjectId = subject.id,
            text = "What is val?",
            expectedAnswer = "Read-only",
            difficulty = Difficulty.EASY
        )
        val remove = repository.addQuestion(
            subjectId = subject.id,
            text = "What is var?",
            expectedAnswer = "Mutable",
            difficulty = Difficulty.MEDIUM
        )

        repository.deleteQuestion(remove.id)

        assertEquals(listOf(keep), repository.observeQuestions(subject.id).first())
    }
}
