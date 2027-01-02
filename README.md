# ResumeAI

ResumeAI is an Android resume-building application built with Kotlin, Jetpack Compose, Material 3, and MVVM architecture, focused on guided content creation, ATS-friendly layouts, and offline writing assistance.

## Implemented features

- **Guided resume editor**: Contact details, target role, professional summary, skills, work experience, and education sections with `Sample` and `Clear` shortcuts.
- **Offline summary & skill assistant**: Deterministic, rule-based summary generator and role-aware skill suggestions (one-tap chips) with no API keys or network requests required.
- **ATS readiness checklist & score**: Real-time 5-point score (0–100%) covering contact details, targeted summary, core skills (4+), quantified experience, and education, with actionable next-step tips.
- **Live plain-text ATS preview**: Clean single-column preview tab with one-tap clipboard copy and snackbar confirmation.
- **Material 3 light & dark themes**: Defaults to the system theme with an in-app toggle.
- **MVVM state & unit tests**: `ResumeBuilderViewModel` with JUnit 4 tests for parsing, suggestions, scoring, formatting, and state transitions.

## Planned capabilities (not yet implemented)

- Room database persistence
- Multi-resume list and search
- Multiple visual templates and PDF export
- Cloud LLM integration

## Technology stack

- Kotlin
- Jetpack Compose
- Material 3
- MVVM architecture (`ViewModel` + `StateFlow`)
- Gradle (Kotlin DSL + version catalog)
- JUnit 4

## Project status

**Early vertical slice.** The core guided resume builder, offline writing helper, ATS readiness evaluator, and plain-text preview are implemented and buildable. Persistence, search, PDF export, and navigation across multiple screens are still planned.

## Getting started

```bash
git clone https://github.com/manav193/resume-ai.git
cd resume-ai
```

Run unit tests, Android Lint, and build the debug APK using the checked-in Gradle wrapper:

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

Requires JDK 17+ and Android SDK (`compileSdk = 35`).

## Screenshots

No verified product screenshots are currently included in the README.

## License

No license is declared in this README. All rights remain reserved unless a repository license states otherwise.
