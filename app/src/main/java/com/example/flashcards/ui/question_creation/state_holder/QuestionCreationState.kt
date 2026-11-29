package com.example.flashcards.ui.question_creation.state_holder

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject

/**
 * UI state for selecting a subject, viewing its questions, and creating a new question.
 */
data class QuestionCreationState(
    val subjects: List<Subject> = emptyList(),
    val selectedSubject: Subject? = null,
    val questions: List<Question> = emptyList(),
    val newSubjectName: String = "",
    val questionText: String = "",
    val expectedAnswer: String = "",
    val difficulty: Difficulty = Difficulty.EASY,
    val subjectError: String? = null,
    val newSubjectError: String? = null,
    val questionTextError: String? = null,
    val expectedAnswerError: String? = null,
    val isSubmitting: Boolean = false
)
