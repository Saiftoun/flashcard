package com.example.flashcards.ui.question_creation.ui_elements

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.flashcards.R
import com.example.flashcards.domain.validation.ValidationError

/**
 * Maps a [ValidationError] to a user-facing string resource.
 * Keeps Android Context and R.string references out of the ViewModel.
 */
@Composable
fun validationErrorMessage(error: ValidationError?): String? = when (error) {
    ValidationError.SUBJECT_NAME_BLANK -> stringResource(R.string.error_subject_name_blank)
    ValidationError.SUBJECT_NAME_DUPLICATE -> stringResource(R.string.error_subject_name_duplicate)
    ValidationError.SUBJECT_REQUIRED -> stringResource(R.string.error_subject_required)
    ValidationError.QUESTION_TEXT_BLANK -> stringResource(R.string.error_question_text_blank)
    ValidationError.EXPECTED_ANSWER_BLANK -> stringResource(R.string.error_expected_answer_blank)
    ValidationError.DIFFICULTY_REQUIRED -> stringResource(R.string.error_difficulty_required)
    null -> null
}
