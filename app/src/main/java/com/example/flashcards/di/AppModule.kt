package com.example.flashcards.di

import android.content.Context
import androidx.room.Room
import com.example.flashcards.data.data_sources.local.FlashcardDatabase
import com.example.flashcards.data.data_sources.local.dao.QuestionDao
import com.example.flashcards.data.data_sources.local.dao.SubjectDao
import com.example.flashcards.data.repositories.AiFlashcardRepository
import com.example.flashcards.data.repositories.AiFlashcardRepositoryImpl
import com.example.flashcards.data.repositories.DeckRepository
import com.example.flashcards.data.repositories.DeckRepositoryImpl
import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.data.repositories.FlashcardRepositoryImpl
import com.example.flashcards.data.data_sources.remote.FirestoreDeckDataSource
import com.example.flashcards.data.data_sources.remote.ai.FirebaseAiFlashcardDataSource
import com.example.flashcards.data.data_sources.remote.ai.FlashcardAiDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFlashcardDatabase(@ApplicationContext context: Context): FlashcardDatabase {
        return Room.databaseBuilder(
            context,
            FlashcardDatabase::class.java,
            "flashcards.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideSubjectDao(database: FlashcardDatabase): SubjectDao {
        return database.subjectDao()
    }

    @Provides
    @Singleton
    fun provideQuestionDao(database: FlashcardDatabase): QuestionDao {
        return database.questionDao()
    }

    @Provides
    @Singleton
    fun provideFlashcardRepository(
        subjectDao: SubjectDao,
        questionDao: QuestionDao
    ): FlashcardRepository {
        return FlashcardRepositoryImpl(subjectDao, questionDao)
    }

    @Provides
    @Singleton
    fun provideFlashcardAiDataSource(): FlashcardAiDataSource {
        return FirebaseAiFlashcardDataSource()
    }

    @Provides
    @Singleton
    fun provideAiFlashcardRepository(
        dataSource: FlashcardAiDataSource
    ): AiFlashcardRepository {
        return AiFlashcardRepositoryImpl(dataSource)
    }

    @Provides
    @Singleton
    fun provideDeckRepository(): DeckRepository {
        return DeckRepositoryImpl(FirestoreDeckDataSource())
    }
}