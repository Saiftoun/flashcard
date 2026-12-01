package com.example.flashcards.data.repositories

import com.example.flashcards.domain.models.SharedDeck
import com.example.flashcards.domain.models.SharedQuestion

/**
 * Data access contract for community decks stored in Cloud Firestore.
 *
 * Kept separate from [FlashcardRepository] (which is Room-backed) so local
 * storage and remote sharing each stay small and independently fakeable.
 */
interface DeckRepository {

    /**
     * Returns all shared decks from the "decks" Firestore collection.
     */
    suspend fun fetchSharedDecks(): List<SharedDeck>

    /**
     * Uploads a deck and returns the id of the created Firestore document.
     */
    suspend fun shareDeck(subjectName: String, questions: List<SharedQuestion>): String
}
