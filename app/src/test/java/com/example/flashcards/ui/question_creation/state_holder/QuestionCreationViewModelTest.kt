package com.example.flashcards.ui.question_creation.state_holder

import com.example.flashcards.data.data_sources.local.InMemoryQuestionDao
import com.example.flashcards.data.data_sources.local.InMemorySubjectDao
import com.example.flashcards.data.repositories.AiFlashcardRepository
import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.data.repositories.FlashcardRepositoryImpl
import com.example.flashcards.domain.models.AiQuestionDraft
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject
import com.example.flashcards.domain.use_cases.AddQuestionUseCase
import com.example.flashcards.domain.use_cases.AddSubjectUseCase
import com.example.flashcards.domain.use_cases.DeleteQuestionUseCase
import com.example.flashcards.domain.use_cases.DeleteSubjectUseCase
import com.example.flashcards.domain.use_cases.GenerateQuestionsUseCase
import com.example.flashcards.domain.use_cases.ObserveQuestionsUseCase
import com.example.flashcards.domain.use_cases.ObserveSubjectsUseCase
import com.example.flashcards.domain.validation.ValidationError
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class QuestionCreationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun invalidInput_isNotSavedAndSetsAllErrors() = runTest(mainDispatcherRule.testDispatcher) {
        val fakeRepo = FakeFlashcardRepository()
        val viewModel = createViewModel(fakeRepo)
        runCurrent()

        viewModel.onEvent(QuestionCreationEvent.SaveQuestion)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(ValidationError.SUBJECT_REQUIRED, state.subjectError)
        assertEquals(ValidationError.QUESTION_TEXT_BLANK, state.questionTextError)
        assertEquals(ValidationError.EXPECTED_ANSWER_BLANK, state.expectedAnswerError)
        assertEquals(ValidationError.DIFFICULTY_REQUIRED, state.difficultyError)
        assertEquals(0, fakeRepo.addQuestionCallCount)
        assertFalse(state.isSubmitting)

        // Also verify duplicate subject rejection never saves.
        fakeRepo.addSubject("Kotlin")
        runCurrent()
        viewModel.onEvent(
            QuestionCreationEvent.UpdateFormField(QuestionFormField.NEW_SUBJECT_NAME, "  kotlin ")
        )
        viewModel.onEvent(QuestionCreationEvent.AddSubject)
        advanceUntilIdle()

        assertEquals(ValidationError.SUBJECT_NAME_DUPLICATE, viewModel.uiState.value.newSubjectError)
        assertEquals(1, fakeRepo.addSubjectCallCount)
    }

    @Test
    fun saveQuestion_requiresSubjectAndDifficulty_andSelectingSubjectClearsSubjectError() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fakeRepo = FakeFlashcardRepository()
            val subject = fakeRepo.addSubject("Android")
            val viewModel = createViewModel(fakeRepo)
            runCurrent()

            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(
                    QuestionFormField.QUESTION_TEXT,
                    "What is Compose?"
                )
            )
            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(
                    QuestionFormField.EXPECTED_ANSWER,
                    "Declarative UI toolkit"
                )
            )
            viewModel.onEvent(QuestionCreationEvent.SaveQuestion)
            advanceUntilIdle()

            assertEquals(ValidationError.SUBJECT_REQUIRED, viewModel.uiState.value.subjectError)
            assertEquals(
                ValidationError.DIFFICULTY_REQUIRED,
                viewModel.uiState.value.difficultyError
            )
            assertEquals(0, fakeRepo.addQuestionCallCount)

            // Selecting a subject clears subjectError, while null difficulty still blocks saving.
            viewModel.onEvent(QuestionCreationEvent.SelectSubject(subject))
            runCurrent()
            assertNull(viewModel.uiState.value.subjectError)

            viewModel.onEvent(QuestionCreationEvent.SaveQuestion)
            advanceUntilIdle()
            assertEquals(
                ValidationError.DIFFICULTY_REQUIRED,
                viewModel.uiState.value.difficultyError
            )
            assertEquals(0, fakeRepo.addQuestionCallCount)
        }

    @Test
    fun successfulSave_updatesQuestionListClearsFormAndEmitsEffect() =
        runTest(mainDispatcherRule.testDispatcher) {
            val realRepo = createRepository()
            val viewModel = createViewModel(realRepo)
            runCurrent()

            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(
                    QuestionFormField.NEW_SUBJECT_NAME,
                    "  Kotlin  "
                )
            )
            viewModel.onEvent(QuestionCreationEvent.AddSubject)
            advanceUntilIdle()

            val subjectEffect = viewModel.effects.first()
            assertEquals(QuestionCreationEffect.SubjectAdded("Kotlin"), subjectEffect)
            val savedSubject = viewModel.uiState.value.subjects.single()
            assertEquals("Kotlin", savedSubject.name)

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(savedSubject))
            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(
                    QuestionFormField.QUESTION_TEXT,
                    "  What is StateFlow?  "
                )
            )
            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(
                    QuestionFormField.EXPECTED_ANSWER,
                    "  Observable state holder  "
                )
            )
            viewModel.onEvent(QuestionCreationEvent.UpdateDifficulty(Difficulty.MEDIUM))
            viewModel.onEvent(QuestionCreationEvent.SaveQuestion)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(1, state.questions.size)
            val savedQuestion = state.questions.single()
            assertEquals(savedSubject.id, savedQuestion.subjectId)
            assertEquals("What is StateFlow?", savedQuestion.text)
            assertEquals("Observable state holder", savedQuestion.expectedAnswer)
            assertEquals(Difficulty.MEDIUM, savedQuestion.difficulty)
            assertEquals("", state.questionText)
            assertEquals("", state.expectedAnswer)
            assertNull(state.difficulty)
            assertFalse(state.isSubmitting)
            assertEquals(QuestionCreationEffect.QuestionSaved, viewModel.effects.first())
        }

    @Test
    fun switchingSubjects_removesOldQuestionsAndIgnoresLaterOldSubjectUpdates() =
        runTest(mainDispatcherRule.testDispatcher) {
            val realRepo = createRepository()
            val kotlin = realRepo.addSubject("Kotlin")
            val math = realRepo.addSubject("Math")
            val kotlinQuestion1 = realRepo.addQuestion(
                subjectId = kotlin.id,
                text = "What is val?",
                expectedAnswer = "Read-only",
                difficulty = Difficulty.EASY
            )

            val viewModel = createViewModel(realRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(kotlin))
            runCurrent()
            assertEquals(listOf(kotlinQuestion1), viewModel.uiState.value.questions)

            // Switch to Math: old Kotlin questions must be cleared immediately.
            viewModel.onEvent(QuestionCreationEvent.SelectSubject(math))
            assertEquals(emptyList<Question>(), viewModel.uiState.value.questions)
            runCurrent()
            assertEquals(emptyList<Question>(), viewModel.uiState.value.questions)

            // Later updates to the old subject must not leak into the new subject's list.
            realRepo.addQuestion(
                subjectId = kotlin.id,
                text = "What is Flow?",
                expectedAnswer = "Cold stream",
                difficulty = Difficulty.MEDIUM
            )
            advanceUntilIdle()
            assertEquals(emptyList<Question>(), viewModel.uiState.value.questions)

            // Updates to the currently selected subject do appear.
            val mathQuestion = realRepo.addQuestion(
                subjectId = math.id,
                text = "What is 2 + 2?",
                expectedAnswer = "4",
                difficulty = Difficulty.EASY
            )
            advanceUntilIdle()
            assertEquals(listOf(mathQuestion), viewModel.uiState.value.questions)
        }

    @Test
    fun repeatedSaveWhileSubmitting_callsRepositoryOnlyOnce() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fakeRepo = FakeFlashcardRepository()
            val subject = fakeRepo.addSubject("Science")
            val viewModel = createViewModel(fakeRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(subject))
            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(QuestionFormField.QUESTION_TEXT, "H2O?")
            )
            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(QuestionFormField.EXPECTED_ANSWER, "Water")
            )
            viewModel.onEvent(QuestionCreationEvent.UpdateDifficulty(Difficulty.EASY))

            fakeRepo.pauseNextQuestionSave = true

            // First save starts and pauses inside addQuestion.
            viewModel.onEvent(QuestionCreationEvent.SaveQuestion)
            assertTrue(viewModel.uiState.value.isSubmitting)
            runCurrent()
            assertEquals(1, fakeRepo.addQuestionCallCount)

            // Second save arrives while the first save is still paused.
            viewModel.onEvent(QuestionCreationEvent.SaveQuestion)
            runCurrent()
            assertEquals(1, fakeRepo.addQuestionCallCount)

            // Let the paused first save finish.
            fakeRepo.releasePausedQuestionSave.complete(Unit)
            advanceUntilIdle()

            assertEquals(1, fakeRepo.addQuestionCallCount)
            assertFalse(viewModel.uiState.value.isSubmitting)
            assertEquals(1, viewModel.uiState.value.questions.size)
        }

    @Test
    fun failedSave_keepsFormValuesAndResetsIsSubmitting() =
        runTest(mainDispatcherRule.testDispatcher) {
            val fakeRepo = FakeFlashcardRepository()
            val subject = fakeRepo.addSubject("Databases")
            val viewModel = createViewModel(fakeRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(subject))
            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(
                    QuestionFormField.QUESTION_TEXT,
                    "What is Room?"
                )
            )
            viewModel.onEvent(
                QuestionCreationEvent.UpdateFormField(
                    QuestionFormField.EXPECTED_ANSWER,
                    "SQLite abstraction"
                )
            )
            viewModel.onEvent(QuestionCreationEvent.UpdateDifficulty(Difficulty.HARD))
            fakeRepo.addQuestionError = IllegalStateException("Save failed")

            viewModel.onEvent(QuestionCreationEvent.SaveQuestion)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("What is Room?", state.questionText)
            assertEquals("SQLite abstraction", state.expectedAnswer)
            assertEquals(Difficulty.HARD, state.difficulty)
            assertFalse(state.isSubmitting)
            assertEquals(emptyList<Question>(), state.questions)
            assertEquals(QuestionCreationEffect.Error("Save failed"), viewModel.effects.first())
        }

    private fun createRepository(): FlashcardRepositoryImpl =
        FlashcardRepositoryImpl(InMemorySubjectDao(), InMemoryQuestionDao())

    @Test
    fun deleteQuestion_removesQuestionAndEmitsEffect() =
        runTest(mainDispatcherRule.testDispatcher) {
            val realRepo = createRepository()
            val subject = realRepo.addSubject("Kotlin")
            val question = realRepo.addQuestion(
                subjectId = subject.id,
                text = "What is val?",
                expectedAnswer = "Read-only",
                difficulty = Difficulty.EASY
            )
            val viewModel = createViewModel(realRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(subject))
            runCurrent()
            assertEquals(listOf(question), viewModel.uiState.value.questions)

            viewModel.onEvent(QuestionCreationEvent.DeleteQuestion(question))
            advanceUntilIdle()

            assertEquals(emptyList<Question>(), viewModel.uiState.value.questions)
            assertEquals(QuestionCreationEffect.QuestionDeleted, viewModel.effects.first())
        }

    @Test
    fun deleteSubject_removesSubjectClearsSelectionAndEmitsEffect() =
        runTest(mainDispatcherRule.testDispatcher) {
            val realRepo = createRepository()
            val kotlin = realRepo.addSubject("Kotlin")
            val math = realRepo.addSubject("Math")
            realRepo.addQuestion(
                subjectId = kotlin.id,
                text = "What is Flow?",
                expectedAnswer = "Cold stream",
                difficulty = Difficulty.MEDIUM
            )
            val viewModel = createViewModel(realRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(kotlin))
            runCurrent()
            assertEquals(1, viewModel.uiState.value.questions.size)

            viewModel.onEvent(QuestionCreationEvent.DeleteSubject(kotlin))
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(listOf(math), state.subjects)
            assertNull(state.selectedSubject)
            assertEquals(emptyList<Question>(), state.questions)
            assertEquals(QuestionCreationEffect.SubjectDeleted("Kotlin"), viewModel.effects.first())
        }

    @Test
    fun generateQuestions_savesAiDraftsToSelectedSubjectAndEmitsEffect() =
        runTest(mainDispatcherRule.testDispatcher) {
            val realRepo = createRepository()
            val subject = realRepo.addSubject("Kotlin")
            val aiRepo = FakeAiFlashcardRepository().apply {
                drafts = listOf(
                    AiQuestionDraft("What is val?", "A read-only variable", Difficulty.EASY),
                    AiQuestionDraft("What is suspend?", "Marks a suspending function", Difficulty.HARD)
                )
            }
            val viewModel = createViewModel(realRepo, aiRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(subject))
            runCurrent()
            viewModel.onEvent(QuestionCreationEvent.GenerateQuestions)
            assertTrue(viewModel.uiState.value.isGenerating)

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isGenerating)
            assertEquals(2, state.questions.size)
            assertEquals(
                listOf("What is val?", "What is suspend?"),
                state.questions.map { it.text }
            )
            assertEquals(subject.id, state.questions.first().subjectId)
            assertEquals(Difficulty.HARD, state.questions.last().difficulty)
            assertEquals("Kotlin", aiRepo.requestedSubjectName)
            assertEquals(GenerateQuestionsUseCase.DEFAULT_QUESTION_COUNT, aiRepo.requestedCount)
            assertEquals(
                QuestionCreationEffect.QuestionsGenerated(saved = 2, skipped = 0),
                viewModel.effects.first()
            )
        }

    @Test
    fun generateQuestions_withoutSelectedSubject_doesNothing() =
        runTest(mainDispatcherRule.testDispatcher) {
            val realRepo = createRepository()
            val aiRepo = FakeAiFlashcardRepository()
            val viewModel = createViewModel(realRepo, aiRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.GenerateQuestions)
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isGenerating)
            assertEquals(emptyList<Question>(), viewModel.uiState.value.questions)
            assertNull(aiRepo.requestedSubjectName)
        }

    @Test
    fun generateQuestions_failure_emitsErrorAndStopsGenerating() =
        runTest(mainDispatcherRule.testDispatcher) {
            val realRepo = createRepository()
            val subject = realRepo.addSubject("Physics")
            val aiRepo = FakeAiFlashcardRepository().apply {
                error = IllegalStateException("Firebase is not configured")
            }
            val viewModel = createViewModel(realRepo, aiRepo)
            runCurrent()

            viewModel.onEvent(QuestionCreationEvent.SelectSubject(subject))
            runCurrent()
            viewModel.onEvent(QuestionCreationEvent.GenerateQuestions)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isGenerating)
            assertEquals(emptyList<Question>(), state.questions)
            assertEquals(
                QuestionCreationEffect.Error("Firebase is not configured"),
                viewModel.effects.first()
            )
        }

    private fun createViewModel(
        repository: FlashcardRepository,
        aiRepository: AiFlashcardRepository = FakeAiFlashcardRepository()
    ): QuestionCreationViewModel =
        QuestionCreationViewModel(
            observeSubjectsUseCase = ObserveSubjectsUseCase(repository),
            observeQuestionsUseCase = ObserveQuestionsUseCase(repository),
            addSubjectUseCase = AddSubjectUseCase(repository),
            addQuestionUseCase = AddQuestionUseCase(repository),
            deleteSubjectUseCase = DeleteSubjectUseCase(repository),
            deleteQuestionUseCase = DeleteQuestionUseCase(repository),
            generateQuestionsUseCase = GenerateQuestionsUseCase(aiRepository, repository)
        )

    private class FakeFlashcardRepository : FlashcardRepository {
        private val delegate = FlashcardRepositoryImpl(InMemorySubjectDao(), InMemoryQuestionDao())

        var addSubjectCallCount = 0
        var addQuestionCallCount = 0
        var pauseNextQuestionSave = false
        val releasePausedQuestionSave = CompletableDeferred<Unit>()
        var addQuestionError: Throwable? = null

        override fun observeSubjects(): Flow<List<Subject>> = delegate.observeSubjects()

        override fun observeQuestions(subjectId: Long): Flow<List<Question>> =
            delegate.observeQuestions(subjectId)

        override suspend fun addSubject(name: String): Subject {
            addSubjectCallCount++
            return delegate.addSubject(name)
        }

        override suspend fun addQuestion(
            subjectId: Long,
            text: String,
            expectedAnswer: String,
            difficulty: Difficulty
        ): Question {
            addQuestionCallCount++
            addQuestionError?.let { throw it }
            if (pauseNextQuestionSave) {
                pauseNextQuestionSave = false
                releasePausedQuestionSave.await()
            }
            return delegate.addQuestion(
                subjectId = subjectId,
                text = text,
                expectedAnswer = expectedAnswer,
                difficulty = difficulty
            )
        }

        override suspend fun deleteSubject(id: Long) {
            delegate.deleteSubject(id)
        }

        override suspend fun deleteQuestion(id: Long) {
            delegate.deleteQuestion(id)
        }
    }

    private class FakeAiFlashcardRepository : AiFlashcardRepository {
        var drafts: List<AiQuestionDraft> = emptyList()
        var error: Throwable? = null
        var requestedSubjectName: String? = null
        var requestedCount: Int? = null

        override suspend fun generateQuestions(
            subjectName: String,
            count: Int
        ): List<AiQuestionDraft> {
            requestedSubjectName = subjectName
            requestedCount = count
            error?.let { throw it }
            return drafts
        }
    }

    class MainDispatcherRule(
        val testDispatcher: TestDispatcher = StandardTestDispatcher()
    ) : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(testDispatcher)
        }

        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
