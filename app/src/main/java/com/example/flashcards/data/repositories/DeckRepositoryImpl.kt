package com.example.flashcards.data.repositories

import com.example.flashcards.data.data_sources.remote.FirestoreDeckDataSource
import com.example.flashcards.domain.models.SharedDeck
import com.example.flashcards.domain.models.SharedQuestion
import javax.inject.Inject

/**
 * [DeckRepository] backed by the Cloud Firestore data source.
 *
 * The data source already returns domain objects, so this implementation is a
 * thin pass-through kept as a seam for tests and future caching.
 */
class DeckRepositoryImpl @Inject constructor(
    private val dataSource: FirestoreDeckDataSource
) : DeckRepository {

    override suspend fun fetchSharedDecks(): List<SharedDeck> =
        dataSource.fetchSharedDecks()

    override suspend fun shareDeck(subjectName: String, questions: List<SharedQuestion>): String =
        dataSource.uploadDeck(subjectName, questions)
}
