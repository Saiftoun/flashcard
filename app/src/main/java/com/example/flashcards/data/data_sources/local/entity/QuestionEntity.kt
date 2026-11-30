package com.example.flashcards.data.data_sources.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * SQLite representation of a [com.example.flashcards.domain.models.Question].
 *
 * Questions belong to a subject; deleting the subject also deletes its questions.
 * [difficulty] is stored as text ("EASY", "MEDIUM", "HARD") and converted in the mappers.
 */
@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subject_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subject_id")]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "subject_id") val subjectId: Long,
    val text: String,
    @ColumnInfo(name = "expected_answer") val expectedAnswer: String,
    val difficulty: String
)