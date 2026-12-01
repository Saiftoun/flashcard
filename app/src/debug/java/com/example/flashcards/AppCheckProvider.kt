package com.example.flashcards

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/**
 * Debug builds use the App Check debug provider.
 *
 * The SDK prints a local debug token to Logcat; it must be allow-listed under
 * Firebase console -> App Check -> Apps -> Manage debug tokens before AI requests succeed.
 */
internal fun appCheckProviderFactory(): AppCheckProviderFactory =
    DebugAppCheckProviderFactory.getInstance()
