# Kids Learning Android App

A modern, kid-friendly bilingual (Bangla & English) Android learning application originally created in 2016 and fully refactored for modern Android devices (Android 5.0 Lollipop through Android 15+).

## Features
- **Alphabet Learning**: English (`A–Z`), Bangla Vowels (`স্বরবর্ণ`, 11 letters), and complete Bangla Consonants (`ব্যঞ্জনবর্ণ`, 39 letters) with interactive flashcards and built-in Text-to-Speech pronunciation.
- **Number Counting (`1–10`)**: Bilingual counting cards (`1 • ১` to `10 • ১০`) with illustrations and audio pronunciation.
- **Bangla Short Stories**: 5 illustrated moral stories with part-by-part audio narration and interactive playback controls.
- **Word Catcher Quiz**: Smooth English and Bangla spelling games with separate persistent high scores and sound effects.

## Project Structure
```text
app/src/main/java/cse/sust/kidslearning/
├── data/
│   └── LearningRepository.java      # Centralized data for alphabets, numbers, stories, quizzes & scores
├── model/
│   ├── LearningItem.java            # Immutable flashcard item model
│   ├── Story.java                   # Story metadata & page list model
│   └── StoryPage.java               # Illustrated audio page model
├── ui/
│   ├── MainActivity.java            # Home dashboard (2x2 gradient cards)
│   ├── AlphabetMenuActivity.java    # Bangla & English alphabet hub
│   ├── LearningPagerActivity.java   # Unified ViewPager2 flashcard learner
│   ├── LearningCardAdapter.java     # RecyclerView adapter for flashcards
│   ├── StoryListActivity.java       # Story selection list
│   ├── StoryListAdapter.java        # RecyclerView adapter for story cards
│   ├── StoryReaderActivity.java     # Unified illustrated audio storybook reader
│   ├── StoryPageAdapter.java        # RecyclerView adapter for story pages
│   ├── QuizMenuActivity.java        # Quiz selection with saved high scores
│   ├── WordCatchGameActivity.java   # Unified English & Bangla word-catching game
│   └── GameResultActivity.java      # Celebratory score & high-score screen
└── util/
    ├── FontHelper.java              # Cached NikoshLight Bangla typeface loader
    ├── SoundPlayer.java             # Lifecycle-safe SoundPool audio wrapper
    ├── SpeechHelper.java            # Android TextToSpeech pronunciation helper
    └── WindowInsetsHelper.java      # Edge-to-edge & display-cutout inset helper
```

## Requirements & Build
- **Android Studio**: Ladybug / Meerkat (or newer)
- **JDK**: 17
- **Gradle**: 8.11.1 / **AGP**: 8.9.1
- **SDK**: `minSdk 21`, `compileSdk 35`, `targetSdk 35`

Open the project in Android Studio, allow Gradle Sync to finish, and run on any Android device or emulator.
