package com.example.flashcards.ui

sealed class Screen(val route: String) {
    data object CoinListScreen : Screen("coin_list_screen")
    data object CoinDetailScreen : Screen("coin_detail_screen")
    data object QuestionCreationScreen : Screen("question_creation_screen")
    data object StudyScreen : Screen("study_screen")
}
