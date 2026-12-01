package com.example.flashcards.ui.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.ui.theme.EasyBadgeContainer
import com.example.flashcards.ui.theme.EasyBadgeContainerDark
import com.example.flashcards.ui.theme.EasyBadgeContent
import com.example.flashcards.ui.theme.EasyBadgeContentDark
import com.example.flashcards.ui.theme.HardBadgeContainer
import com.example.flashcards.ui.theme.HardBadgeContainerDark
import com.example.flashcards.ui.theme.HardBadgeContent
import com.example.flashcards.ui.theme.HardBadgeContentDark
import com.example.flashcards.ui.theme.MediumBadgeContainer
import com.example.flashcards.ui.theme.MediumBadgeContainerDark
import com.example.flashcards.ui.theme.MediumBadgeContent
import com.example.flashcards.ui.theme.MediumBadgeContentDark

/**
 * Small pill that labels a question's [difficulty] with its conventional color:
 * Easy = green, Medium = amber, Hard = red (separate palettes for light/dark mode).
 */
@Composable
fun DifficultyBadge(
    difficulty: Difficulty,
    modifier: Modifier = Modifier
) {
    val darkTheme = isSystemInDarkTheme()
    val (containerColor, contentColor) = when (difficulty) {
        Difficulty.EASY ->
            if (darkTheme) EasyBadgeContainerDark to EasyBadgeContentDark
            else EasyBadgeContainer to EasyBadgeContent
        Difficulty.MEDIUM ->
            if (darkTheme) MediumBadgeContainerDark to MediumBadgeContentDark
            else MediumBadgeContainer to MediumBadgeContent
        Difficulty.HARD ->
            if (darkTheme) HardBadgeContainerDark to HardBadgeContentDark
            else HardBadgeContainer to HardBadgeContent
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = difficulty.name.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
