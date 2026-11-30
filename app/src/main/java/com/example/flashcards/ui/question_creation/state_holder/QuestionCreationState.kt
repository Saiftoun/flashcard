package com.example.flashcards.ui.question_creation.state_holder

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject
import com.example.flashcards.domain.validation.ValidationError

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
    val difficulty: Difficulty? = null,
    val subjectError: ValidationError? = null,
    val newSubjectError: ValidationError? = null,
    val questionTextError: ValidationError? = null,
    val expectedAnswerError: ValidationError? = null,
    val difficultyError: ValidationError? = null,
    val isSubmitting: Boolean = false,
    val isGenerating: Boolean = false
)
