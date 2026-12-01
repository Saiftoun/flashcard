package com.example.flashcards.ui

sealed class Screen(val route: String) {
    data object QuestionCreationScreen : Screen("question_creation_screen")
    data object StudyScreen : Screen("study_screen")
    data object CommunityDecksScreen : Screen("community_decks_screen")
}
