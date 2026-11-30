package com.example.flashcards.data.data_sources.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * SQLite representation of a [com.example.flashcards.domain.models.Subject].
 *
 * The database generates the id, so a new entity is created with `id = 0`.
 */
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)