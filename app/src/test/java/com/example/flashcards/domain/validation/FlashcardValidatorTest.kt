package com.example.flashcards.domain.validation

import com.example.flashcards.domain.models.Difficulty
import com.example.flashcards.domain.models.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashcardValidatorTest {

    @Test
    fun validateSubject_blankOrWhitespace_returnsBlankError() {
        val emptyResult = FlashcardValidator.validateSubject("", emptyList())
        val whitespaceResult = FlashcardValidator.validateSubject("   \t\n  ", emptyList())

        assertFalse(emptyResult.isValid)
        assertEquals(listOf(ValidationError.SUBJECT_NAME_BLANK), emptyResult.errors)

        assertFalse(whitespaceResult.isValid)
        assertEquals(listOf(ValidationError.SUBJECT_NAME_BLANK), whitespaceResult.errors)
    }

    @Test
    fun validateSubject_duplicateIgnoringCaseAndWhitespace_returnsDuplicateError() {
        val existing = listOf(Subject(id = 1L, name = "  Kotlin "))

        val result = FlashcardValidator.validateSubject("  kOtLiN  ", existing)

        assertFalse(result.isValid)
        assertEquals(listOf(ValidationError.SUBJECT_NAME_DUPLICATE), result.errors)
    }

    @Test
    fun validateSubject_validName_returnsTrimmedNameAndNoErrors() {
        val existing = listOf(Subject(id = 1L, name = "Math"))

        val result = FlashcardValidator.validateSubject("  Biology  ", existing)

        assertTrue(result.isValid)
        assertEquals(emptyList<ValidationError>(), result.errors)
        assertEquals("Biology", result.trimmedName)
    }

    @Test
    fun validateQuestion_allFieldsInvalid_returnsEveryErrorTogether() {
        val result = FlashcardValidator.validateQuestion(
            selectedSubject = null,
            text = "   ",
            expectedAnswer = "\n\t",
            difficulty = null
        )

        assertFalse(result.isValid)
        assertEquals(
            setOf(
                ValidationError.SUBJECT_REQUIRED,
                ValidationError.QUESTION_TEXT_BLANK,
                ValidationError.EXPECTED_ANSWER_BLANK,
                ValidationError.DIFFICULTY_REQUIRED
            ),
            result.errors.toSet()
        )
    }

    @Test
    fun validateQuestion_missingDifficulty_returnsDifficultyRequired() {
        val subject = Subject(id = 1L, name = "History")

        val result = FlashcardValidator.validateQuestion(
            selectedSubject = subject,
            text = "When did WW2 end?",
            expectedAnswer = "1945",
            difficulty = null
        )

        assertFalse(result.isValid)
        assertEquals(listOf(ValidationError.DIFFICULTY_REQUIRED), result.errors)
    }

    @Test
    fun validateQuestion_validInput_returnsTrimmedValuesAndNoErrors() {
        val subject = Subject(id = 1L, name = "Kotlin")

        val result = FlashcardValidator.validateQuestion(
            selectedSubject = subject,
            text = "  What is val?  ",
            expectedAnswer = "  Read-only reference  ",
            difficulty = Difficulty.EASY
        )

        assertTrue(result.isValid)
        assertEquals(emptyList<ValidationError>(), result.errors)
        assertEquals("What is val?", result.trimmedText)
        assertEquals("Read-only reference", result.trimmedExpectedAnswer)
    }
}
