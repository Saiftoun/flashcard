package com.example.flashcards.ui.question_creation.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject
import com.example.flashcards.domain.use_cases.AddQuestionUseCase
import com.example.flashcards.domain.use_cases.AddSubjectUseCase
import com.example.flashcards.domain.use_cases.DeleteQuestionUseCase
import com.example.flashcards.domain.use_cases.DeleteSubjectUseCase
import com.example.flashcards.domain.use_cases.GenerateQuestionsUseCase
import com.example.flashcards.domain.use_cases.ObserveQuestionsUseCase
import com.example.flashcards.domain.use_cases.ObserveSubjectsUseCase
import com.example.flashcards.domain.validation.FlashcardValidator
import com.example.flashcards.domain.validation.ValidationError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Coordinates subject selection, question list observation, and question creation form state.
 */
@HiltViewModel
class QuestionCreationViewModel @Inject constructor(
    private val observeSubjectsUseCase: ObserveSubjectsUseCase,
    private val observeQuestionsUseCase: ObserveQuestionsUseCase,
    private val addSubjectUseCase: AddSubjectUseCase,
    private val addQuestionUseCase: AddQuestionUseCase,
    private val deleteSubjectUseCase: DeleteSubjectUseCase,
    private val deleteQuestionUseCase: DeleteQuestionUseCase,
    private val generateQuestionsUseCase: GenerateQuestionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionCreationState())
    val uiState: StateFlow<QuestionCreationState> = _uiState.asStateFlow()

    private val _effects = Channel<QuestionCreationEffect>(Channel.BUFFERED)
    val effects: Flow<QuestionCreationEffect> = _effects.receiveAsFlow()

    private var questionsJob: Job? = null

    init {
        observeSubjects()
    }

    /**
     * Dispatches a UI [event] to update state or trigger an action.
     */
    fun onEvent(event: QuestionCreationEvent) {
        when (event) {
            is QuestionCreationEvent.SelectSubject -> selectSubject(event.subject)
            is QuestionCreationEvent.UpdateFormField -> updateFormField(event.field, event.value)
            is QuestionCreationEvent.UpdateDifficulty -> {
                _uiState.update { it.copy(difficulty = event.difficulty, difficultyError = null) }
            }
            QuestionCreationEvent.AddSubject -> addSubject()
            QuestionCreationEvent.SaveQuestion -> saveQuestion()
            QuestionCreationEvent.GenerateQuestions -> generateQuestions()
            is QuestionCreationEvent.DeleteSubject -> deleteSubject(event.subject)
            is QuestionCreationEvent.DeleteQuestion -> deleteQuestion(event.question)
        }
    }

    private fun observeSubjects() {
        viewModelScope.launch {
            observeSubjectsUseCase().collect { subjects ->
                _uiState.update { it.copy(subjects = subjects) }
            }
        }
    }

    private fun selectSubject(subject: Subject) {
        if (_uiState.value.selectedSubject?.id == subject.id) {
            _uiState.update { it.copy(selectedSubject = subject, subjectError = null) }
            return
        }

        // Cancel the previous subject stream and clear stale questions before observing the new one.
        questionsJob?.cancel()
        _uiState.update {
            it.copy(
                selectedSubject = subject,
                questions = emptyList(),
                subjectError = null
            )
        }

        questionsJob = viewModelScope.launch {
            observeQuestionsUseCase(subject.id).collect { questions ->
                _uiState.update { state ->
                    if (state.selectedSubject?.id == subject.id) {
                        state.copy(questions = questions)
                    } else {
                        state
                    }
                }
            }
        }
    }

    private fun updateFormField(field: QuestionFormField, value: String) {
        _uiState.update { state ->
            when (field) {
                QuestionFormField.NEW_SUBJECT_NAME ->
                    state.copy(newSubjectName = value, newSubjectError = null)
                QuestionFormField.QUESTION_TEXT ->
                    state.copy(questionText = value, questionTextError = null)
                QuestionFormField.EXPECTED_ANSWER ->
                    state.copy(expectedAnswer = value, expectedAnswerError = null)
            }
        }
    }

    private fun addSubject() {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        val validation = FlashcardValidator.validateSubject(
            name = currentState.newSubjectName,
            existingSubjects = currentState.subjects
        )
        if (!validation.isValid) {
            _uiState.update { it.copy(newSubjectError = validation.errors.firstOrNull()) }
            return
        }

        _uiState.update { it.copy(newSubjectError = null) }
        submitAction(errorFallback = "Failed to add subject") {
            val created = addSubjectUseCase(validation.trimmedName)
            _uiState.update { it.copy(newSubjectName = "", newSubjectError = null) }
            _effects.send(QuestionCreationEffect.SubjectAdded(created.name))
        }
    }

    private fun deleteSubject(subject: Subject) {
        if (_uiState.value.isSubmitting) return

        submitAction(errorFallback = "Failed to delete subject") {
            deleteSubjectUseCase(subject.id)
            // If the deleted subject was selected, stop observing it and clear the selection.
            if (_uiState.value.selectedSubject?.id == subject.id) {
                questionsJob?.cancel()
                _uiState.update {
                    it.copy(selectedSubject = null, questions = emptyList())
                }
            }
            _effects.send(QuestionCreationEffect.SubjectDeleted(subject.name))
        }
    }

    private fun deleteQuestion(question: Question) {
        if (_uiState.value.isSubmitting) return

        submitAction(errorFallback = "Failed to delete question") {
            deleteQuestionUseCase(question.id)
            _effects.send(QuestionCreationEffect.QuestionDeleted)
        }
    }

    private fun saveQuestion() {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        val validation = FlashcardValidator.validateQuestion(
            selectedSubject = currentState.selectedSubject,
            text = currentState.questionText,
            expectedAnswer = currentState.expectedAnswer,
            difficulty = currentState.difficulty
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    subjectError = ValidationError.SUBJECT_REQUIRED.takeIf { err -> err in validation.errors },
                    questionTextError = ValidationError.QUESTION_TEXT_BLANK.takeIf { err -> err in validation.errors },
                    expectedAnswerError = ValidationError.EXPECTED_ANSWER_BLANK.takeIf { err -> err in validation.errors },
                    difficultyError = ValidationError.DIFFICULTY_REQUIRED.takeIf { err -> err in validation.errors }
                )
            }
            return
        }

        val selectedSubject = currentState.selectedSubject ?: return
        val difficulty = currentState.difficulty ?: return

        _uiState.update {
            it.copy(
                subjectError = null,
                questionTextError = null,
                expectedAnswerError = null,
                difficultyError = null
            )
        }
        submitAction(errorFallback = "Failed to save question") {
            addQuestionUseCase(
                subjectId = selectedSubject.id,
                text = validation.trimmedText,
                expectedAnswer = validation.trimmedExpectedAnswer,
                difficulty = difficulty
            )
            _uiState.update {
                it.copy(
                    questionText = "",
                    expectedAnswer = "",
                    difficulty = null,
                    questionTextError = null,
                    expectedAnswerError = null,
                    difficultyError = null
                )
            }
            _effects.send(QuestionCreationEffect.QuestionSaved)
        }
    }

    private fun generateQuestions() {
        val currentState = _uiState.value
        if (currentState.isGenerating) return
        val selectedSubject = currentState.selectedSubject ?: return

        // Set isGenerating synchronously, like isSubmitting, so repeat clicks are ignored.
        _uiState.update { it.copy(isGenerating = true) }

        viewModelScope.launch {
            try {
                val result = generateQuestionsUseCase(
                    subjectId = selectedSubject.id,
                    subjectName = selectedSubject.name
                )
                // The new questions arrive through the Room flow observing this subject.
                _effects.send(
                    QuestionCreationEffect.QuestionsGenerated(
                        saved = result.saved,
                        skipped = result.skipped
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _effects.send(
                    QuestionCreationEffect.Error(
                        e.message ?: "Failed to generate questions"
                    )
                )
            } finally {
                _uiState.update { it.copy(isGenerating = false) }
            }
        }
    }

    private fun submitAction(
        errorFallback: String,
        action: suspend () -> Unit
    ) {
        // Set isSubmitting synchronously before launching so rapid repeat clicks are ignored.
        _uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _effects.send(QuestionCreationEffect.Error(e.message ?: errorFallback))
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }
}
