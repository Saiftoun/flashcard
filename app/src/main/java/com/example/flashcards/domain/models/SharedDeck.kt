package com.example.flashcards.domain.models

/**
 * A flashcard deck shared by the community through Cloud Firestore.
 *
 * Unlike [Subject], a shared deck is remote content: its id is the Firestore
 * document id and it is not linked to any local database row until it is imported.
 */
data class SharedDeck(
    val id: String,
    val subjectName: String,
    val questions: List<SharedQuestion>
)

/**
 * A single question inside a [SharedDeck], as stored in Cloud Firestore.
 *
 * The difficulty is a plain domain enum here; the data layer converts it to and
 * from a string when reading from / writing to Firestore documents.
 */
data class SharedQuestion(
    val text: String,
    val expectedAnswer: String,
    val difficulty: Difficulty
)
