package com.example.flashcards.di

import com.example.flashcards.common.Constants
import com.example.flashcards.data.repositories.CoinRepository
import com.example.flashcards.data.repositories.CoinRepositoryImpl
import com.example.flashcards.data.repositories.FlashcardRepository
import com.example.flashcards.data.repositories.FlashcardRepositoryImpl
import com.example.flashcards.data.data_sources.remote.CoinPaprikaApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePaprikaApi():CoinPaprikaApi {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoinPaprikaApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCoinRepository(api:CoinPaprikaApi):CoinRepository {
        return CoinRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideFlashcardRepository(): FlashcardRepository {
        return FlashcardRepositoryImpl()
    }
}