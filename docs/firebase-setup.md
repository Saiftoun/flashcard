# Firebase AI Logic setup

Flashcard generation uses **Firebase AI Logic** with the **Gemini Developer API** provider.
That provider runs on Firebase's no-cost **Spark** plan; no billing account is ever needed.

## Why the Gemini Developer API and not "Agent Platform" (Vertex AI)

Firebase AI Logic can call models through two providers:

| Provider | Plan required |
| --- | --- |
| Gemini Developer API | Spark (no cost) **or** Blaze |
| Agent Platform Gemini API (formerly Vertex AI) | **Blaze only** |

Picking the Agent Platform provider forces the project onto pay-as-you-go billing.
This project must stay on Spark, so choose the Gemini Developer API in the console.

## One-time console steps

1. Create a Firebase project at <https://console.firebase.google.com> and keep it on the
   Spark plan. Do not upgrade the project or link a Cloud Billing account.
2. Add an **Android** app with package name `com.example.flashcards`.
3. Download the generated `google-services.json`.
4. In the console open **AI Services → AI Logic → Get started**:
   - choose **Gemini Developer API** as the provider;
   - finish the workflow, which enables the Gemini Developer API and the Firebase AI Logic API.
5. That workflow also turns on **App Check** for AI Logic. To test from this machine you need
   the debug token:
   - run the app once so the App Check debug provider prints a token to Logcat
     (`DebugAppCheckProvider` logs `Enter this debug secret into the allow list…`);
   - in the console go to **App Check → Apps → Manage debug tokens** and register it.

## Where the config file goes

Copy the downloaded file to:

```
app/google-services.json
```

It is **not committed** — `.gitignore` excludes `/app/google-services.json`, because it
contains the project's client API key and project identifiers. `app/google-services.json.example`
shows the structure with placeholder values.

The `google-services` Gradle plugin is applied only when that file exists
(see the conditional block at the top of `app/build.gradle.kts`), so the project builds
without it. With the file missing, the app still compiles but Firebase is not initialized
and AI requests fail at runtime.

## Libraries used

Versions come from the Firebase Android BoM:

- `com.google.firebase:firebase-ai` — Firebase AI Logic SDK (the successor to the
  deprecated Vertex AI in Firebase / `firebase-vertexai` SDK).
- `com.google.firebase:firebase-appcheck-playintegrity` — production App Check provider.
- `com.google.firebase:firebase-appcheck-debug` — debug-only provider for local testing.

The provider is installed in `FlashcardsApplication.onCreate()`, before any AI request, and is
chosen per build type (both variants expose the same `appCheckProviderFactory()` function):

- **debug** — `DebugAppCheckProviderFactory`, paired with the debug token step above.
- **release** — `PlayIntegrityAppCheckProviderFactory`, so shipped builds are attested by Google Play.

Without this step App Check has no provider and AI requests fail with
`No AppCheckProvider installed`. App Check enforcement itself stays enabled.

## Checking it works

With `google-services.json` in place and a debug token registered, build and run the app,
select a subject on the "Add Flashcard Questions" screen and use the AI generate action.
A quota or App Check failure surfaces as a snackbar message rather than a crash.