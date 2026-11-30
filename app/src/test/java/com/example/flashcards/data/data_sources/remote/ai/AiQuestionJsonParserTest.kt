package com.example.flashcards.data.data_sources.remote.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiQuestionJsonParserTest {

    @Test
    fun parsesPlainJsonObject() {
        val raw = """
            {"questions":[
              {"question":"What is val?","expectedAnswer":"Read-only","difficulty":"EASY"},
              {"question":"What is var?","expectedAnswer":"Mutable","difficulty":"MEDIUM"}
            ]}
        """.trimIndent()

        val result = AiQuestionJsonParser.parse(raw)

        assertEquals(2, result.size)
        assertEquals("What is val?", result.first().question)
        assertEquals("EASY", result.first().difficulty)
    }

    @Test
    fun stripsMarkdownFenceAndSurroundingText() {
        val raw = """
            Here are your flashcards:
            ```json
            {"questions":[{"question":"Q1","expectedAnswer":"A1","difficulty":"HARD"}]}
            ```
        """.trimIndent()

        val result = AiQuestionJsonParser.parse(raw)

        assertEquals(1, result.size)
        assertEquals("A1", result.first().expectedAnswer)
    }

    @Test
    fun keepsNullFieldsForTheRepositoryToDrop() {
        val result = AiQuestionJsonParser.parse("""{"questions":[{"question":"Q1"}]}""")

        assertEquals(1, result.size)
        assertEquals(null, result.first().expectedAnswer)
    }

    @Test
    fun unreadableOutputYieldsEmptyListInsteadOfThrowing() {
        assertTrue(AiQuestionJsonParser.parse("I cannot help with that.").isEmpty())
        assertTrue(AiQuestionJsonParser.parse("").isEmpty())
        assertTrue(AiQuestionJsonParser.parse("{\"questions\": [oops}").isEmpty())
    }
}