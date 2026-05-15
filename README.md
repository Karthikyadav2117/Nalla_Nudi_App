# Nalla-Nudi

Nalla-Nudi is an offline Android educational English-to-Kannada technical learning app built for Kannada-medium students who are moving into English-medium higher education. The app focuses on technical vocabulary used in subjects such as Science, Mathematics, Commerce, and Computer Science.

Unlike a general translator, Nalla-Nudi is designed as a domain-specific learning assistant. It helps students search technical English words, understand Kannada meanings, read simple explanations, practice pronunciation, save difficult words, and revise through flashcards without requiring internet access.

## Project Overview

| Item | Details |
| --- | --- |
| Project Name | Nalla-Nudi |
| Repository | `Nalla_Nudi_App` |
| Platform | Android |
| Language | Kotlin |
| UI Approach | XML layouts with ViewBinding |
| Architecture | MVVM with Repository pattern |
| Database | Room Database |
| Offline Support | Yes, fully offline |
| Authentication | SharedPreferences-based local authentication |
| Minimum SDK | 24 |
| Target SDK | 36 |
| Application ID | `com.example.nalla_nudi` |
| Kotlin Namespace | `com.example.nallanudi` |

## Purpose

Many Kannada-medium students face difficulty when technical subjects are introduced in English during higher education. Nalla-Nudi reduces this gap by providing a focused glossary of technical terms with Kannada meanings and explanations.

The main goals of the app are:

- Help students understand technical English terms in Kannada.
- Support subject-wise learning.
- Improve confidence in STEM and commerce-related learning.
- Provide pronunciation support through Android Text-to-Speech.
- Work completely offline for students with limited internet access.

## Features

### 1. Splash Screen

- Shows app name, logo, and educational branding.
- Uses smooth entry animation.
- Checks local login session.
- Redirects logged-in users to Home.
- Redirects new users to Landing.

### 2. Landing Page

- Introduces the purpose of the app.
- Provides Login and Register actions.
- Uses a clean educational UI with Material components.

### 3. Offline Registration

- Accepts full name, email, password, and confirm password.
- Validates email format.
- Validates minimum password length.
- Checks password confirmation.
- Stores user details locally using SharedPreferences.
- Does not require internet.

### 4. Offline Login

- Authenticates using locally stored credentials.
- Maintains login session through SharedPreferences.
- Supports automatic login after app restart.
- Supports logout from Settings.

### 5. Home Screen

- Search bar for technical English terms.
- Subject filter chips:
  - Science
  - Mathematics
  - Commerce
  - Computer Science
- Word of the Day card.
- RecyclerView for word results.
- Bottom navigation for Home, Saved Words, Flashcards, and Settings.
- Shows random words under each section when search is empty.
- Limits random section results to 10 words.
- Limits search results for performance and readability.

### 6. Live Search

- Searches Room Database locally.
- Uses debounced search input.
- Requires minimum query length before full search.
- Displays English word, Kannada meaning, and subject.
- Uses indexed Room columns for faster lookup.

### 7. Word Detail Screen

- Shows the selected technical word.
- Displays Kannada translation.
- Displays Kannada explanation.
- Displays subject.
- Provides pronunciation button.
- Provides save/remove button.

### 8. Text-to-Speech

- Uses Android Text-To-Speech.
- Pronounces English technical words.
- Works offline if the device has the required TTS voice installed.

### 9. My List

- Allows users to save difficult words.
- Saved words are stored in Room Database.
- Users can remove saved words.
- Saved words are available offline.

### 10. Flashcards

- Uses saved words when available.
- Falls back to available glossary words if no words are saved.
- Supports swipe navigation.
- Supports tap-to-flip card animation.
- Shows English word on the front.
- Shows Kannada meaning and explanation on the back.

### 11. Word of the Day

- Shows a daily technical word on the Home screen.
- Uses local Room data.
- Does not require an API or network call.

### 12. Dark Mode

- User can enable or disable dark mode from Settings.
- Preference is stored locally.
- Uses Material DayNight theme support.

### 13. UI Animations

- Splash logo entry animation.
- Home screen staggered entry animations.
- RecyclerView item pop-in animation.
- Activity open/close transitions.
- Flashcard flip animation.
- Subtle Word of the Day pulse animation.

## Tech Stack

- Kotlin
- XML Layouts
- MVVM Architecture
- Room Database
- Repository Pattern
- RecyclerView
- ViewBinding
- Material Design Components
- SharedPreferences
- Android Text-to-Speech
- Coroutines
- Flow
- LiveData
- Gson
- KSP
- Gradle Kotlin DSL

## Dependencies

Important dependencies are managed in `gradle/libs.versions.toml`.

| Library | Purpose |
| --- | --- |
| AndroidX Core KTX | Kotlin Android extensions |
| AppCompat | Backward-compatible Android components |
| Material Components | Material Design UI components |
| ConstraintLayout | Flexible XML layouts |
| RecyclerView | Word list rendering |
| CardView | Card-based UI elements |
| Lifecycle ViewModel | MVVM state management |
| Lifecycle LiveData | UI observation |
| Room Runtime | Local database |
| Room KTX | Coroutine and Flow support for Room |
| Room Compiler | Room annotation processing through KSP |
| Kotlin Coroutines | Background operations |
| Gson | JSON parsing |

## Architecture

Nalla-Nudi follows a clean MVVM-style architecture:

```text
UI Layer
Activities, XML layouts, RecyclerView adapters

ViewModel Layer
HomeViewModel manages UI state and search flow

Repository Layer
WordRepository provides a clean API for UI/ViewModel code

Data Layer
Room Entity, DAO, Database, JSON parser, asset dataset

Utility Layer
SharedPreferences, theme handling, Text-to-Speech, constants
```

### Data Flow

```text
User action
    -> Activity
    -> ViewModel
    -> Repository
    -> Room DAO
    -> Room Database
    -> Flow/LiveData result
    -> UI update
```

## Room Database Usage

Room is used to store and query the technical glossary and saved words.

Main Room files:

- `WordEntity.kt`: Defines the database table.
- `WordDao.kt`: Defines SQL queries.
- `AppDatabase.kt`: Creates the Room database instance.
- `WordRepository.kt`: Provides database operations to the app.

Stored fields:

- `id`
- `englishWord`
- `kannadaWord`
- `explanation`
- `subject`
- `isSaved`

DAO operations include:

- Search words by query and subject.
- Get random words by subject.
- Get saved words.
- Save or unsave words.
- Get word by ID.
- Get Word of the Day.

## Offline Dataset

The glossary dataset is stored locally in:

```text
app/src/main/assets/words.json
```

Current dataset size:

```text
1103 words
```

Expected JSON format:

```json
{
  "englishWord": "Algorithm",
  "kannadaWord": "Algorithm in Kannada",
  "explanation": "Simple Kannada explanation",
  "subject": "Computer Science"
}
```

On first launch:

1. The app checks whether Room already contains words.
2. If the database is empty, it reads `words.json`.
3. The JSON data is parsed using Gson.
4. Words are inserted into Room.
5. A SharedPreferences flag prevents duplicate seeding.

## Search Behavior

The Home screen behaves differently depending on the search input:

- Empty search: shows up to 10 random words for the selected subject.
- Short query: asks the user to type more characters.
- Valid query: searches Room Database and shows limited results.
- No match: shows an empty state message.

This keeps the UI clean and avoids showing a very large word list at once.

## Project Structure

```text
NallaNudi/
|-- app/
|   |-- build.gradle.kts
|   |-- proguard-rules.pro
|   |-- src/
|       |-- main/
|           |-- AndroidManifest.xml
|           |-- assets/
|           |   |-- words.json
|           |-- java/com/example/nallanudi/
|           |   |-- MainActivity.kt
|           |   |-- NallaNudiApp.kt
|           |   |-- data/
|           |   |   |-- local/
|           |   |   |   |-- AppDatabase.kt
|           |   |   |   |-- JsonParser.kt
|           |   |   |   |-- WordDao.kt
|           |   |   |   |-- WordEntity.kt
|           |   |   |-- model/
|           |   |   |   |-- Word.kt
|           |   |   |-- repository/
|           |   |       |-- WordRepository.kt
|           |   |-- ui/
|           |   |   |-- auth/
|           |   |   |   |-- LoginActivity.kt
|           |   |   |   |-- RegisterActivity.kt
|           |   |   |-- detail/
|           |   |   |   |-- DetailActivity.kt
|           |   |   |-- flashcards/
|           |   |   |   |-- FlashcardActivity.kt
|           |   |   |   |-- FlashcardAdapter.kt
|           |   |   |-- home/
|           |   |   |   |-- HomeActivity.kt
|           |   |   |   |-- HomeViewModel.kt
|           |   |   |   |-- WordAdapter.kt
|           |   |   |-- landing/
|           |   |   |   |-- LandingActivity.kt
|           |   |   |-- saved/
|           |   |   |   |-- SavedWordAdapter.kt
|           |   |   |   |-- SavedWordsActivity.kt
|           |   |   |-- settings/
|           |   |   |   |-- SettingsActivity.kt
|           |   |   |-- splash/
|           |   |       |-- SplashActivity.kt
|           |   |-- utils/
|           |       |-- Constants.kt
|           |       |-- SharedPrefManager.kt
|           |       |-- ThemeUtils.kt
|           |       |-- TTSHelper.kt
|           |-- res/
|               |-- anim/
|               |-- animator/
|               |-- drawable/
|               |-- layout/
|               |-- menu/
|               |-- mipmap-*/
|               |-- values/
|               |-- values-kn/
|               |-- values-night/
|               |-- xml/
|-- gradle/
|   |-- libs.versions.toml
|   |-- wrapper/
|-- build.gradle.kts
|-- settings.gradle.kts
|-- gradle.properties
|-- gradlew
|-- gradlew.bat
|-- README.md
```

## Important Screens and Files

| Screen/Feature | Kotlin File | Layout File |
| --- | --- | --- |
| Splash | `SplashActivity.kt` | `activity_splash.xml` |
| Landing | `LandingActivity.kt` | `activity_landing.xml` |
| Login | `LoginActivity.kt` | `activity_login.xml` |
| Register | `RegisterActivity.kt` | `activity_register.xml` |
| Home | `HomeActivity.kt`, `HomeViewModel.kt` | `activity_home.xml` |
| Word List Item | `WordAdapter.kt` | `item_word.xml` |
| Detail | `DetailActivity.kt` | `activity_detail.xml` |
| Saved Words | `SavedWordsActivity.kt`, `SavedWordAdapter.kt` | `activity_saved_words.xml`, `item_saved_word.xml` |
| Flashcards | `FlashcardActivity.kt`, `FlashcardAdapter.kt` | `activity_flashcard.xml`, `item_flashcard.xml` |
| Settings | `SettingsActivity.kt` | `activity_settings.xml` |

## Setup Instructions

### Prerequisites

- Android Studio latest stable version
- JDK 17 or Android Studio embedded JDK
- Android SDK Platform 36
- Android device or emulator with API 24 or above
- Git, if you want to clone or push the project

### Open in Android Studio

1. Open Android Studio.
2. Select `Open`.
3. Choose the project folder:

```text
C:\Users\mkart\AndroidStudioProjects\NallaNudi
```

4. Let Gradle sync complete.
5. Select an emulator or physical Android device.
6. Run the `app` configuration.

## Command-Line Build

From PowerShell:

```powershell
cd C:\Users\mkart\AndroidStudioProjects\NallaNudi
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:GRADLE_USER_HOME='C:\Users\mkart\AndroidStudioProjects\NallaNudi\.gradle'
.\gradlew.bat :app:assembleDebug
```

Debug APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Push Commands

If the repository is already created on GitHub:

```powershell
cd C:\Users\mkart\AndroidStudioProjects\NallaNudi
git init
git add .
git commit -m "Initial commit for Nalla-Nudi Android app"
git branch -M main
git remote add origin https://github.com/Karthikyadav2117/Nalla_Nudi_App.git
git push -u origin main
```

If the remote already exists:

```powershell
git remote set-url origin https://github.com/Karthikyadav2117/Nalla_Nudi_App.git
git push -u origin main
```

## Files That Should Be Pushed

Push these project files and folders:

```text
app/
gradle/
build.gradle.kts
settings.gradle.kts
gradle.properties
gradlew
gradlew.bat
README.md
.gitignore
```

The following generated or machine-specific files should not be pushed:

```text
.gradle/
build/
app/build/
local.properties
.idea/workspace.xml
```

These are already handled by `.gitignore`.

## Testing Checklist

Use this checklist before submitting or demonstrating the project:

- App launches from Splash screen.
- New user can register offline.
- Registered user can log in offline.
- Session persists after closing and reopening the app.
- Home screen shows Word of the Day.
- Subject chips show random words, maximum 10 per section.
- Search bar returns technical words.
- Word detail screen opens correctly.
- Pronunciation button speaks the English word.
- Save word and remove word work correctly.
- Saved words appear in My List.
- Flashcards can be swiped and flipped.
- Dark mode toggle works.
- Logout returns user to login.

## Performance Notes

- Room indexes are added on `englishWord` and `subject`.
- Search results are limited to avoid rendering a very large list.
- Random section preview is limited to 10 words.
- RecyclerView uses ListAdapter and DiffUtil for efficient updates.
- Database and JSON seeding run off the main thread.
- The app is offline-first and does not depend on network requests.

## Security Notes

This app uses SharedPreferences for offline authentication because the project requirement is local-only authentication without a backend. Passwords are hashed before storage.

For a production app with real users, recommended improvements include:

- Use EncryptedSharedPreferences.
- Add biometric or device credential protection.
- Use a backend authentication system if online accounts are required.
- Add stronger password rules and account recovery.

## Future Enhancements

- Add quiz mode for saved words.
- Add spaced repetition for flashcards.
- Add pronunciation phonetics.
- Add import/export support for glossary data.
- Add more curated subject categories.
- Add unit tests for DAO, repository, and ViewModel logic.
- Add UI tests for login, search, save, and flashcard workflows.

## Summary

Nalla-Nudi is a complete offline Android learning app that combines local authentication, Room Database, subject-wise technical glossary search, Kannada explanations, pronunciation support, saved words, flashcards, animations, and dark mode. It is designed to be practical for Kannada-medium students and structured using modern Android development practices.
