package com.example.flashcards

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class FlashcardsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // App Check must have a provider before any Firebase AI Logic request, otherwise the SDK
        // fails with "No AppCheckProvider installed". The provider differs per build type; see
        // AppCheckProvider.kt. Skipped when google-services.json is missing (Firebase not initialised).
        if (FirebaseApp.getApps(this).isNotEmpty()) {
            FirebaseAppCheck.getInstance()
                .installAppCheckProviderFactory(appCheckProviderFactory())
        }
    }
}