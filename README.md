# Nalla-Nudi

Nalla-Nudi is an offline English-to-Kannada technical learning translator for Kannada-medium students.

## Tech stack
- Kotlin + XML
- MVVM
- Room Database
- RecyclerView
- Material Design 3
- SharedPreferences (offline auth/session)
- Android Text-to-Speech
- Coroutines + Flow/LiveData

## Implemented flow
Splash -> Landing -> Register/Login -> Home -> Detail/Saved/Flashcards/Settings

## Features
- Offline register/login and session persistence
- Room-backed technical glossary and saved words
- Asset JSON seeding on first launch (`app/src/main/assets/words.json`)
- Instant search with subject filters
- Word-of-the-day card
- Word detail with pronunciation + save toggle
- My List for saved words
- Flashcards with swipe and flip animation
- Dark mode toggle

## Project setup
1. Open the project in Android Studio (latest stable).
2. Let Gradle sync finish.
3. Ensure SDK Platform 36 is installed (Android Studio will prompt if needed).
4. Build and run the `app` module on an emulator/device (API 24+).

## Command-line build (Windows PowerShell)
```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:GRADLE_USER_HOME='C:\Users\mkart\AndroidStudioProjects\NallaNudi\.gradle'
.\gradlew.bat :app:assembleDebug
```

## Dataset note
- The app reads `app/src/main/assets/words.json` and seeds only when DB is empty.
- Replace `words.json` with your full ~1500-word dataset using fields:
  - `englishWord`
  - `kannadaWord`
  - `explanation`
  - `subject` (`Science`, `Mathematics`, `Commerce`, `Computer Science`)
