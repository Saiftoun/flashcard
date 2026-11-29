package com.example.flashcards.ui.coin_list.state_holder

import com.example.flashcards.domain.models.Coin

data class CoinListState(
    val coins: List<Coin> = emptyList(),
    val isLoading: Boolean = false,
    val error: String = ""
)