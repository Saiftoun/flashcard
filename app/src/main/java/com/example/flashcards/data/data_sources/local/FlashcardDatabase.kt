package com.example.flashcards.data.data_sources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.flashcards.data.data_sources.local.dao.QuestionDao
import com.example.flashcards.data.data_sources.local.dao.SubjectDao
import com.example.flashcards.data.data_sources.local.entity.QuestionEntity
import com.example.flashcards.data.data_sources.local.entity.SubjectEntity

/**
 * Local SQLite database that stores flashcard subjects and questions.
 *
 * Room generates the implementation; Hilt builds the single instance in `AppModule`.
 */
@Database(
    entities = [SubjectEntity::class, QuestionEntity::class],
    version = 1
)
abstract class FlashcardDatabase : RoomDatabase() {

    abstract fun subjectDao(): SubjectDao

    abstract fun questionDao(): QuestionDao
}