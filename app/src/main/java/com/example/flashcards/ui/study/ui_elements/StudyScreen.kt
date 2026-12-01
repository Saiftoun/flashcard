package com.example.flashcards.ui.study.ui_elements

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.ui.common.DifficultyBadge
import com.example.flashcards.ui.study.state_holder.StudyEffect
import com.example.flashcards.ui.study.state_holder.StudyEvent
import com.example.flashcards.ui.study.state_holder.StudyState
import com.example.flashcards.ui.study.state_holder.StudyViewModel

/**
 * Root screen for one study session of [subjectId].
 * Collects [StudyViewModel.uiState] with lifecycle awareness, starts the
 * session once per subject and shows one-shot [StudyViewModel.effects]
 * as Snackbar messages.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    subjectId: Long,
    onNavigateBack: () -> Unit,
    viewModel: StudyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Keyed on subjectId so the session restarts only when the subject changes.
    LaunchedEffect(subjectId) {
        viewModel.onEvent(StudyEvent.StartSession(subjectId))
    }

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is StudyEffect.SessionFinished ->
                    snackbarHostState.showSnackbar(
                        "Session finished: ${effect.correctCount}/${effect.totalCount} correct"
                    )
                is StudyEffect.Error ->
                    snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            DifficultyFilterRow(
                selected = uiState.difficultyFilter,
                shuffleEnabled = uiState.shuffle,
                onFilterSelected = {
                    viewModel.onEvent(StudyEvent.SetDifficultyFilter(it))
                },
                onShuffleToggled = {
                    viewModel.onEvent(StudyEvent.SetShuffle(it))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                val errorMessage = uiState.errorMessage
                when {
                    uiState.isLoading -> CircularProgressIndicator()

                    errorMessage != null -> ErrorContent(
                        message = errorMessage,
                        onRetry = {
                            viewModel.onEvent(
                                StudyEvent.StartSession(
                                    subjectId = subjectId,
                                    difficulty = uiState.difficultyFilter,
                                    shuffle = uiState.shuffle
                                )
                            )
                        },
                        onBack = onNavigateBack
                    )

                    uiState.questions.isEmpty() -> EmptyContent(
                        difficultyFilter = uiState.difficultyFilter,
                        onBack = onNavigateBack
                    )

                    uiState.isFinished -> FinishedContent(
                        correctCount = uiState.correctCount,
                        totalCount = uiState.questions.size,
                        onRestart = { viewModel.onEvent(StudyEvent.Restart) },
                        onBack = onNavigateBack
                    )

                    else -> StudyCardContent(
                        state = uiState,
                        onFlip = { viewModel.onEvent(StudyEvent.FlipCard) },
                        onCorrect = { viewModel.onEvent(StudyEvent.MarkCorrect) },
                        onWrong = { viewModel.onEvent(StudyEvent.MarkWrong) },
                        onNext = { viewModel.onEvent(StudyEvent.NextQuestion) }
                    )
                }
            }
        }
    }
}

/**
 * Difficulty filter (All / Easy / Medium / Hard) plus a shuffle toggle.
 * Changing either restarts the session with the new settings.
 */
@Composable
private fun DifficultyFilterRow(
    selected: Difficulty?,
    shuffleEnabled: Boolean,
    onFilterSelected: (Difficulty?) -> Unit,
    onShuffleToggled: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = listOf(
        "All" to null,
        "Easy" to Difficulty.EASY,
        "Medium" to Difficulty.MEDIUM,
        "Hard" to Difficulty.HARD
    )

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (label, level) ->
            FilterChip(
                selected = selected == level,
                onClick = { onFilterSelected(level) },
                label = { Text(label) }
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        FilterChip(
            selected = shuffleEnabled,
            onClick = { onShuffleToggled(!shuffleEnabled) },
            label = { Text("Shuffle") }
        )
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) { Text("Retry") }
        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}

@Composable
private fun EmptyContent(difficultyFilter: Difficulty?, onBack: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (difficultyFilter == null) {
            Text(
                text = "No questions to study yet",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Add a question to this subject, then come back here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        } else {
            val label = difficultyFilter.name.lowercase().replaceFirstChar { it.uppercase() }
            Text(
                text = "No $label questions to study",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Switch the filter to \"All\" to study every card in this subject.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}

@Composable
private fun FinishedContent(
    correctCount: Int,
    totalCount: Int,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Session complete", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "$correctCount / $totalCount",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "correct answers",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onRestart, modifier = Modifier.fillMaxWidth()) {
                Text("Restart")
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back")
            }
        }
    }
}

@Composable
private fun StudyCardContent(
    state: StudyState,
    onFlip: () -> Unit,
    onCorrect: () -> Unit,
    onWrong: () -> Unit,
    onNext: () -> Unit
) {
    val question = state.currentQuestion ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Card ${state.currentIndex + 1} of ${state.questions.size}",
            style = MaterialTheme.typography.titleMedium
        )
        LinearProgressIndicator(
            progress = { state.progress },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Score: ${state.correctCount}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DifficultyBadge(difficulty = question.difficulty)
                Text(
                    text = question.text,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                if (state.isAnswerRevealed) {
                    HorizontalDivider()
                    Text(
                        text = "Answer",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = question.expectedAnswer,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        when {
            !state.isAnswerRevealed -> {
                Button(onClick = onFlip, modifier = Modifier.fillMaxWidth()) {
                    Text("Show Answer")
                }
            }

            !state.isCurrentAnswered -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onWrong, modifier = Modifier.weight(1f)) {
                        Text("Got it wrong")
                    }
                    Button(onClick = onCorrect, modifier = Modifier.weight(1f)) {
                        Text("Got it right")
                    }
                }
            }

            else -> {
                val isLastCard = state.currentIndex == state.questions.lastIndex
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                    Text(if (isLastCard) "Finish Session" else "Next Question")
                }
            }
        }
    }
}
