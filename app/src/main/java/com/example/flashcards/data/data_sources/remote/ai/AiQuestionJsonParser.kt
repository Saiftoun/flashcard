package com.example.flashcards.data.data_sources.remote.ai

import com.example.flashcards.data.data_sources.remote.dto.AiQuestionDto
import com.example.flashcards.data.data_sources.remote.dto.AiQuestionResponse
import com.google.gson.Gson

/**
 * Turns the model's raw text into [AiQuestionDto]s.
 *
 * Even with a JSON response type requested, models sometimes wrap JSON in a ``` fence
 * or add a sentence around it, so the parser strips that noise and never throws:
 * unreadable output simply yields an empty list.
 */
internal object AiQuestionJsonParser {

    private val gson = Gson()

    fun parse(rawResponse: String): List<AiQuestionDto> {
        val json = extractJsonObject(rawResponse)
        if (json.isEmpty()) return emptyList()

        return runCatching {
            gson.fromJson(json, AiQuestionResponse::class.java)?.questions
        }.getOrNull().orEmpty()
    }

    private fun extractJsonObject(rawResponse: String): String {
        var text = rawResponse.trim()
        if (text.startsWith("```")) {
            text = text
                .removePrefix("```json")
                .removePrefix("```JSON")
                .removePrefix("```")
                .substringBeforeLast("```")
                .trim()
        }

        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start in 0 until end) text.substring(start, end + 1) else ""
    }
}