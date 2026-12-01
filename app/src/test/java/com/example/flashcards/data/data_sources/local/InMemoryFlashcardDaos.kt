package com.example.flashcards.data.data_sources.local

import com.example.flashcards.data.data_sources.local.dao.QuestionDao
import com.example.flashcards.data.data_sources.local.dao.SubjectDao
import com.example.flashcards.data.data_sources.local.entity.QuestionEntity
import com.example.flashcards.data.data_sources.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

/**
 * Stand-in for [SubjectDao] that keeps rows in memory. Room itself is only
 * available on a device, so unit tests use this to exercise the repository.
 */
class InMemorySubjectDao : SubjectDao {

    private val nextId = AtomicLong(1L)
    private val subjects = MutableStateFlow<List<SubjectEntity>>(emptyList())

    override fun observeAll(): Flow<List<SubjectEntity>> = subjects

    override suspend fun insert(subject: SubjectEntity): Long {
        val id = nextId.getAndIncrement()
        subjects.update { current -> current + subject.copy(id = id) }
        return id
    }

    override suspend fun deleteById(id: Long) {
        subjects.update { current -> current.filterNot { it.id == id } }
    }
}

/**
 * Stand-in for [QuestionDao] that keeps rows in memory.
 */
class InMemoryQuestionDao : QuestionDao {

    private val nextId = AtomicLong(1L)
    private val questions = MutableStateFlow<List<QuestionEntity>>(emptyList())

    override fun observeBySubject(subjectId: Long): Flow<List<QuestionEntity>> =
        questions.map { entities -> entities.filter { it.subjectId == subjectId } }

    override suspend fun insert(question: QuestionEntity): Long {
        val id = nextId.getAndIncrement()
        questions.update { current -> current + question.copy(id = id) }
        return id
    }

    override suspend fun deleteById(id: Long) {
        questions.update { current -> current.filterNot { it.id == id } }
    }
}