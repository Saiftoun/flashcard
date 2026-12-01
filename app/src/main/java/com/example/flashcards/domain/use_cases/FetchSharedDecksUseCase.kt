package com.example.flashcards.domain.use_cases

import com.example.flashcards.data.repositories.DeckRepository
import com.example.flashcards.domain.models.SharedDeck
import javax.inject.Inject

/**
 * Loads the community decks shared in Cloud Firestore.
 */
class FetchSharedDecksUseCase @Inject constructor(
    private val deckRepository: DeckRepository
) {
    suspend operator fun invoke(): List<SharedDeck> = deckRepository.fetchSharedDecks()
}
