# Flashcard app

- Kotlin and Jetpack Compose.
- Follow the existing Crypto template architecture where useful; target MVVM with clear UI, data and model responsibilities.
- Use Room for local app data and Firebase AI Logic for AI features.
- One app module; no custom backend and no login.
- Screens never call Room or AI directly.
- ViewModels call use cases. Use cases call repositories. ViewModels never call repositories directly.
- Free services only. Never enable billing.
- Never put secrets in code, diagrams, Jira or Git.
- I am learning: plan first, make small changes, explain them.
- Ask before changing Jira, adding libraries or committing.

## Where things live in this template

The teacher-provided Crypto template is the starting point. Its real structure is:

- `ui/<feature>/ui_elements/` — Composable screens and UI elements.
- `ui/<feature>/state_holder/` — ViewModel and UI state classes.
- `ui/Screen.kt` and `ui/MainActivity.kt` — navigation routes and the `NavHost`.
- `domain/models/` — plain data models.
- `domain/use_cases/` — use cases between ViewModels and repositories (keep this layer).
- `data/repositories/` — repository interfaces and implementations.
- `data/data_sources/local/` — local storage (currently a stub).
- `data/data_sources/remote/` — network sources and DTOs.
- `di/AppModule.kt` — Hilt dependency injection.
- `common/` — shared helpers such as `Resource` and `Constants`.

Target data flow:

```
Compose screen -> ViewModel -> UseCase -> Repository -> Room (saved app data)
                                                    \-> Firebase AI Logic (AI features)
```

Results and state return to the screen through the ViewModel.

Keep UI, data access and AI integration separated. Do not force a new folder structure before understanding the existing code.