package com.example.flashcards.data.repositories

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

/**
 * In-memory [FlashcardRepository] backed by [MutableStateFlow].
 *
 * Data survives configuration changes while the Hilt singleton lives,
 * but is lost on process death (no local database persistence yet).
 */
class FlashcardRepositoryImpl @Inject constructor() : FlashcardRepository {

    private val nextSubjectId = AtomicLong(1L)
    private val nextQuestionId = AtomicLong(1L)

    private val subjects = MutableStateFlow<List<Subject>>(emptyList())
    private val questions = MutableStateFlow<List<Question>>(emptyList())

    override fun observeSubjects(): StateFlow<List<Subject>> = subjects.asStateFlow()

    override fun observeQuestions(subjectId: Long): Flow<List<Question>> =
        questions.map { list -> list.filter { it.subjectId == subjectId } }

    override suspend fun addSubject(name: String): Subject {
        val subject = Subject(
            id = nextSubjectId.getAndIncrement(),
            name = name
        )
        subjects.update { current -> current + subject }
        return subject
    }

    override suspend fun addQuestion(
        subjectId: Long,
        text: String,
        expectedAnswer: String,
        difficulty: Difficulty
    ): Question {
        val question = Question(
            id = nextQuestionId.getAndIncrement(),
            subjectId = subjectId,
            text = text,
            expectedAnswer = expectedAnswer,
            difficulty = difficulty
        )
        questions.update { current -> current + question }
        return question
    }
}
