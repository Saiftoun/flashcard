package com.example.flashcards.ui.coin_detail.state_holder

import com.example.flashcards.domain.models.CoinDetail

data class CoinDetailState(
    val coinDetail:CoinDetail ?= null,
    val isLoading:Boolean = false,
    val error:String = ""
)