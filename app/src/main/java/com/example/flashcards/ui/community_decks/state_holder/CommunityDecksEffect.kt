package com.example.flashcards.ui.community_decks.state_holder

/**
 * Non-sticky one-shot UI effects emitted by [CommunityDecksViewModel].
 */
sealed interface CommunityDecksEffect {
    /** A deck was imported; show a confirmation snackbar. */
    data class DeckImported(val subjectName: String) : CommunityDecksEffect

    /** The deck was already imported before; nothing was written. */
    data class DeckAlreadyImported(val subjectName: String) : CommunityDecksEffect

    /** Something failed; show the message in a snackbar. */
    data class Error(val message: String) : CommunityDecksEffect
}
