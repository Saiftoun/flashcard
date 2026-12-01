package com.example.flashcards.ui.community_decks.state_holder

import com.example.flashcards.domain.models.SharedDeck

/**
 * User events handled by [CommunityDecksViewModel].
 */
sealed interface CommunityDecksEvent {
    /** Loads (or reloads) the shared decks from Firestore. */
    data object LoadDecks : CommunityDecksEvent

    /** Imports the tapped deck into the local Room database. */
    data class ImportDeck(val deck: SharedDeck) : CommunityDecksEvent
}
