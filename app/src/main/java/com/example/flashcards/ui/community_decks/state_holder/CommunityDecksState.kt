package com.example.flashcards.ui.community_decks.state_holder

import com.example.flashcards.domain.models.SharedDeck

/**
 * UI state for browsing and importing community decks from Cloud Firestore.
 */
data class CommunityDecksState(
    val decks: List<SharedDeck> = emptyList(),
    val isLoading: Boolean = false,
    val isImporting: Boolean = false,
    val errorMessage: String? = null
)
