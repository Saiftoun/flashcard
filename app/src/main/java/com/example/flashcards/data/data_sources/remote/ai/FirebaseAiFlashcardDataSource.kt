package com.example.flashcards.data.data_sources.remote.ai

import com.example.flashcards.data.data_sources.remote.dto.AiQuestionDto
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.GenerativeBackend
import javax.inject.Inject

/**
 * [FlashcardAiDataSource] backed by Firebase AI Logic.
 *
 * The Gemini Developer API backend is used on purpose: it is the only provider that works
 * on the Firebase Spark (no-cost) plan. See docs/firebase-setup.md.
 */
class FirebaseAiFlashcardDataSource @Inject constructor() : FlashcardAiDataSource {

    override suspend fun generateQuestions(subjectName: String, count: Int): List<AiQuestionDto> {
        val generationConfig = GenerationConfig.Builder()
            // Ask the model for JSON so the parser gets a predictable shape.
            .setResponseMimeType("application/json")
            .build()
        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(MODEL_NAME, generationConfig)

        val response = model.generateContent(buildPrompt(subjectName, count))
        val rawResponse = response.text
            ?: throw IllegalStateException("The AI returned an empty response.")

        return AiQuestionJsonParser.parse(rawResponse).take(count)
    }

    private fun buildPrompt(subjectName: String, count: Int): String = """
        Create exactly $count flashcard questions for the study subject "$subjectName".
        Reply with only a JSON object in this exact shape:
        {"questions":[{"question":"...","expectedAnswer":"...","difficulty":"EASY"}]}
        Rules:
        - "difficulty" must be one of EASY, MEDIUM, HARD.
        - "expectedAnswer" must be a short answer of at most 20 words.
        - Use a mix of difficulties.
        - Do not add markdown, comments or explanations.
    """.trimIndent()

    private companion object {
        // Fast, low-cost Gemini model available on the Firebase AI Logic free tier.
        const val MODEL_NAME = "gemini-3.8-flash"
    }
}