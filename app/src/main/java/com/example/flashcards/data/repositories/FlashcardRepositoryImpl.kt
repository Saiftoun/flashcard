package com.example.flashcards.data.repositories

import com.example.flashcards.data.data_sources.local.dao.QuestionDao
import com.example.flashcards.data.data_sources.local.dao.SubjectDao
import com.example.flashcards.data.data_sources.local.mapper.toDomain
import com.example.flashcards.data.data_sources.local.mapper.toEntity
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * [FlashcardRepository] backed by the Room database.
 *
 * Entities are mapped to domain models at this boundary, so the rest of the app
 * keeps working with plain [Subject] and [Question] objects.
 */
class FlashcardRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val questionDao: QuestionDao
) : FlashcardRepository {

    override fun observeSubjects(): Flow<List<Subject>> =
        subjectDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeQuestions(subjectId: Long): Flow<List<Question>> =
        questionDao.observeBySubject(subjectId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun addSubject(name: String): Subject {
        val subject = Subject(id = 0L, name = name)
        val generatedId = subjectDao.insert(subject.toEntity())
        return subject.copy(id = generatedId)
    }

    override suspend fun addQuestion(
        subjectId: Long,
        text: String,
        expectedAnswer: String,
        difficulty: Difficulty
    ): Question {
        val question = Question(
            id = 0L,
            subjectId = subjectId,
            text = text,
            expectedAnswer = expectedAnswer,
            difficulty = difficulty
        )
        val generatedId = questionDao.insert(question.toEntity())
        return question.copy(id = generatedId)
    }

    override suspend fun deleteSubject(id: Long) {
        subjectDao.deleteById(id)
    }

    override suspend fun deleteQuestion(id: Long) {
        questionDao.deleteById(id)
    }
}