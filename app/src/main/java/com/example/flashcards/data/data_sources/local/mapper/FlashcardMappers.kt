package com.example.flashcards.data.data_sources.local.mapper

import com.example.flashcards.data.data_sources.local.entity.QuestionEntity
import com.example.flashcards.data.data_sources.local.entity.SubjectEntity
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject

/**
 * Translation between database entities and plain domain models, so Room types
 * never leak into the domain or UI layers.
 */

fun SubjectEntity.toDomain(): Subject = Subject(
    id = id,
    name = name
)

fun Subject.toEntity(): SubjectEntity = SubjectEntity(
    id = id,
    name = name
)

fun QuestionEntity.toDomain(): Question = Question(
    id = id,
    subjectId = subjectId,
    text = text,
    expectedAnswer = expectedAnswer,
    difficulty = Difficulty.valueOf(difficulty)
)

fun Question.toEntity(): QuestionEntity = QuestionEntity(
    id = id,
    subjectId = subjectId,
    text = text,
    expectedAnswer = expectedAnswer,
    difficulty = difficulty.name
)