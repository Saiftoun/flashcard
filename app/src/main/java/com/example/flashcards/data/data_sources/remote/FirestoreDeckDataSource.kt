package com.example.flashcards.data.data_sources.remote

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.SharedDeck
import com.example.flashcards.domain.models.SharedQuestion
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Reads and writes shared flashcard decks in the Cloud Firestore "decks" collection.
 *
 * Documents have the shape:
 * { "subjectName": String, "questions": [ { "text": String, "expectedAnswer": String, "difficulty": String } ] }
 *
 * Difficulty is stored as its enum name (EASY / MEDIUM / HARD) because Firestore
 * has no native enum support; parsing happens here so the domain layer only ever
 * sees [Difficulty] values.
 */
class FirestoreDeckDataSource @Inject constructor() {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val decksCollection get() = firestore.collection(COLLECTION_DECKS)

    /**
     * Returns every shared deck, sorted by subject name.
     *
     * Malformed documents are skipped instead of failing the whole list, so one
     * bad entry cannot hide the rest of the community decks.
     */
    suspend fun fetchSharedDecks(): List<SharedDeck> {
        val snapshot = decksCollection.get().await()
        return snapshot.documents
            .mapNotNull { document ->
                val subjectName = document.getString(FIELD_SUBJECT_NAME)?.trim().orEmpty()
                if (subjectName.isEmpty()) return@mapNotNull null

                SharedDeck(
                    id = document.id,
                    subjectName = subjectName,
                    questions = parseQuestions(document.get(FIELD_QUESTIONS))
                )
            }
            .sortedBy { it.subjectName.lowercase() }
    }

    /**
     * Uploads a new deck and returns the id of the created Firestore document.
     */
    suspend fun uploadDeck(subjectName: String, questions: List<SharedQuestion>): String {
        val payload = mapOf(
            FIELD_SUBJECT_NAME to subjectName,
            FIELD_QUESTIONS to questions.map { question ->
                mapOf(
                    FIELD_TEXT to question.text,
                    FIELD_EXPECTED_ANSWER to question.expectedAnswer,
                    FIELD_DIFFICULTY to question.difficulty.name
                )
            }
        )
        val created = decksCollection.add(payload).await()
        return created.id
    }

    private fun parseQuestions(raw: Any?): List<SharedQuestion> {
        if (raw !is List<*>) return emptyList()
        return raw.filterIsInstance<Map<*, *>>().mapNotNull { entry ->
            val text = entry[FIELD_TEXT] as? String ?: return@mapNotNull null
            val expectedAnswer = entry[FIELD_EXPECTED_ANSWER] as? String ?: return@mapNotNull null
            if (text.isBlank() || expectedAnswer.isBlank()) return@mapNotNull null

            SharedQuestion(
                text = text.trim(),
                expectedAnswer = expectedAnswer.trim(),
                difficulty = (entry[FIELD_DIFFICULTY] as? String).toDifficulty()
            )
        }
    }

    private fun String?.toDifficulty(): Difficulty =
        when (this?.trim()?.uppercase()) {
            "EASY" -> Difficulty.EASY
            "HARD" -> Difficulty.HARD
            else -> Difficulty.MEDIUM
        }

    private companion object {
        const val COLLECTION_DECKS = "decks"
        const val FIELD_SUBJECT_NAME = "subjectName"
        const val FIELD_QUESTIONS = "questions"
        const val FIELD_TEXT = "text"
        const val FIELD_EXPECTED_ANSWER = "expectedAnswer"
        const val FIELD_DIFFICULTY = "difficulty"
    }
}
