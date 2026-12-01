package com.example.flashcards.ui.question_creation.ui_elements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flashcards.R
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Question
import com.example.flashcards.domain.models.Subject
import com.example.flashcards.ui.common.DifficultyBadge
import com.example.flashcards.ui.question_creation.state_holder.QuestionCreationEffect
import com.example.flashcards.ui.question_creation.state_holder.QuestionCreationEvent
import com.example.flashcards.ui.question_creation.state_holder.QuestionCreationViewModel
import com.example.flashcards.ui.question_creation.state_holder.QuestionFormField

/**
 * Root screen for adding subjects and questions.
 * Collects [QuestionCreationViewModel.uiState] with lifecycle awareness
 * and [QuestionCreationViewModel.effects] for one-shot Snackbar messages.
 *
 * QuestionCreationScreen.kt:52 — Screen -> ViewModel event dispatch (onEvent)
 * QuestionCreationScreen.kt:62 — Screen collects uiState (collectAsStateWithLifecycle)
 * QuestionCreationScreen.kt:67 — Screen collects effects (LaunchedEffect)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionCreationScreen(
    onStudySubject: (Long) -> Unit,
    onBrowseSharedDecks: () -> Unit,
    viewModel: QuestionCreationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()          // L62
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {                                                   // L67
        viewModel.effects.collect { effect ->
            when (effect) {
                is QuestionCreationEffect.QuestionSaved ->
                    snackbarHostState.showSnackbar("Question saved!")
                is QuestionCreationEffect.SubjectAdded ->
                    snackbarHostState.showSnackbar("Subject \"${effect.name}\" added!")
                is QuestionCreationEffect.QuestionDeleted ->
                    snackbarHostState.showSnackbar("Question deleted")
                is QuestionCreationEffect.SubjectDeleted ->
                    snackbarHostState.showSnackbar("Subject \"${effect.name}\" deleted")
                is QuestionCreationEffect.QuestionsGenerated ->
                    snackbarHostState.showSnackbar(
                        if (effect.skipped > 0) {
                            "Added ${effect.saved} AI questions (${effect.skipped} skipped)"
                        } else {
                            "Added ${effect.saved} AI questions"
                        }
                    )
                is QuestionCreationEffect.Error ->
                    snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Add Flashcard Questions") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    SubjectSection(
                        subjects = uiState.subjects,
                        selectedSubject = uiState.selectedSubject,
                        newSubjectName = uiState.newSubjectName,
                        newSubjectError = validationErrorMessage(uiState.newSubjectError),
                        subjectError = validationErrorMessage(uiState.subjectError),
                        onSubjectSelected = { viewModel.onEvent(QuestionCreationEvent.SelectSubject(it)) }, // L52
                        onNewSubjectNameChange = {
                            viewModel.onEvent(                                    // L52
                                QuestionCreationEvent.UpdateFormField(
                                    QuestionFormField.NEW_SUBJECT_NAME, it
                                )
                            )
                        },
                        onAddSubject = { viewModel.onEvent(QuestionCreationEvent.AddSubject) }, // L52
                        onDeleteSubject = {
                            viewModel.onEvent(QuestionCreationEvent.DeleteSubject(it)) // L52
                        }
                    )
                }
            }

            item {
                Button(
                    onClick = { viewModel.onEvent(QuestionCreationEvent.GenerateQuestions) },
                    enabled = uiState.selectedSubject != null && !uiState.isGenerating && !uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generating questions…")
                    } else {
                        Text("Generate 5 with AI")
                    }
                }
            }

            item {
                FilledTonalButton(
                    onClick = { uiState.selectedSubject?.let { onStudySubject(it.id) } },
                    enabled = uiState.selectedSubject != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Study Selected Subject")
                }
            }

            item {
                OutlinedButton(
                    onClick = onBrowseSharedDecks,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Browse Shared Decks")
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    QuestionFormSection(
                    questionText = uiState.questionText,
                    expectedAnswer = uiState.expectedAnswer,
                    difficulty = uiState.difficulty,
                    isSubmitting = uiState.isSubmitting,
                    questionTextError = validationErrorMessage(uiState.questionTextError),
                    expectedAnswerError = validationErrorMessage(uiState.expectedAnswerError),
                    difficultyError = validationErrorMessage(uiState.difficultyError),
                    onQuestionTextChange = {
                        viewModel.onEvent(                                    // L52
                            QuestionCreationEvent.UpdateFormField(
                                QuestionFormField.QUESTION_TEXT, it
                            )
                        )
                    },
                    onExpectedAnswerChange = {
                        viewModel.onEvent(                                    // L52
                            QuestionCreationEvent.UpdateFormField(
                                QuestionFormField.EXPECTED_ANSWER, it
                            )
                        )
                    },
                    onDifficultySelected = {
                        viewModel.onEvent(QuestionCreationEvent.UpdateDifficulty(it)) // L52
                    },
                    onSave = { viewModel.onEvent(QuestionCreationEvent.SaveQuestion) } // L52
                    )
                }
            }

            if (uiState.questions.isNotEmpty()) {
                item {
                    Text(
                        text = "Questions for \"${uiState.selectedSubject?.name ?: ""}\"",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(uiState.questions) { question ->
                    QuestionCard(
                        question = question,
                        onDelete = {
                            viewModel.onEvent(QuestionCreationEvent.DeleteQuestion(question)) // L52
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubjectSection(
    subjects: List<Subject>,
    selectedSubject: Subject?,
    newSubjectName: String,
    newSubjectError: String?,
    subjectError: String?,
    onSubjectSelected: (Subject) -> Unit,
    onNewSubjectNameChange: (String) -> Unit,
    onAddSubject: () -> Unit,
    onDeleteSubject: (Subject) -> Unit
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Subjects", style = MaterialTheme.typography.titleMedium)

        if (subjects.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                subjects.forEach { subject ->
                    FilterChip(
                        selected = subject.id == selectedSubject?.id,
                        onClick = { onSubjectSelected(subject) },
                        label = { Text(subject.name) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete subject ${subject.name}",
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onDeleteSubject(subject) },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }
        }

        subjectError?.let {
            Text(it, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall)
        }

        OutlinedTextField(
            value = newSubjectName,
            onValueChange = onNewSubjectNameChange,
            label = { Text("New subject name") },
            isError = newSubjectError != null,
            supportingText = newSubjectError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        TextButton(onClick = onAddSubject) {
            Text("+ Add Subject")
        }
    }
}

@Composable
private fun QuestionFormSection(
    questionText: String,
    expectedAnswer: String,
    difficulty: Difficulty?,
    isSubmitting: Boolean,
    questionTextError: String?,
    expectedAnswerError: String?,
    difficultyError: String?,
    onQuestionTextChange: (String) -> Unit,
    onExpectedAnswerChange: (String) -> Unit,
    onDifficultySelected: (Difficulty) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("New Question", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = questionText,
            onValueChange = onQuestionTextChange,
            label = { Text("Question text") },
            isError = questionTextError != null,
            supportingText = questionTextError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        OutlinedTextField(
            value = expectedAnswer,
            onValueChange = onExpectedAnswerChange,
            label = { Text("Expected answer") },
            isError = expectedAnswerError != null,
            supportingText = expectedAnswerError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Text("Difficulty", style = MaterialTheme.typography.labelLarge)
        DifficultySelector(
            selected = difficulty,
            onSelected = onDifficultySelected
        )
        difficultyError?.let {
            Text(it, color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = onSave,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSubmitting) "Saving…" else "Save Question")
        }
    }
}

@Composable
private fun DifficultySelector(
    selected: Difficulty?,
    onSelected: (Difficulty) -> Unit
) {
    val difficulties = listOf(Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD)
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        difficulties.forEach { level ->
            FilterChip(
                selected = selected == level,
                onClick = { onSelected(level) },
                label = { Text(level.name.lowercase().replaceFirstChar { it.uppercase() }) },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected == level)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

@Composable
private fun QuestionCard(question: Question, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DifficultyBadge(difficulty = question.difficulty)
                Text(question.text, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Answer: ${question.expectedAnswer}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete question",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
