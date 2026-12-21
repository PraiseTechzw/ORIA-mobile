# ORIA — Offline Bible Sanctuary

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Material 3](https://img.shields.io/badge/UI-Material%20Design%203-6750A4)](https://m3.material.io/)
[![Release](https://img.shields.io/badge/Release-v1.0.0-orange)](RELEASE_NOTES_v1.0.0.md)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Offline First](https://img.shields.io/badge/Storage-Offline%20SQLite%20(Room)-0061A4)](#offline-bible--storage)

**ORIA** is a tactile, offline-first Android Bible reading, study, and devotional companion crafted with warm neumorphism, local SQLite Scripture architecture, adaptive tablet & phone layouts, synchronized ebook-style Audio Bible narration, visual Bible maps & diagrams, and an AI Study Companion.

---

## Downloads & Releases (APK / AAB / Source)

Official tagged releases are built automatically via GitHub Actions (`.github/workflows/android-release.yml`) when a version tag like `v1.0.0` is pushed:

- **Direct Install (Phones/Tablets):** `ORIA-v1.0.0-release.apk` (or `ORIA-v1.0.0-debug.apk`)
- **Google Play Console Upload:** `ORIA-v1.0.0-release.aab` *(requires release signing secrets in GitHub Actions)*
- **Integrity Checksums:** `SHA256SUMS.txt`
- **Source Code:** GitHub auto-generated `.zip` and `.tar.gz` archives for each tag

See [RELEASING.md](RELEASING.md) for signing secrets, tagging, and local APK/AAB build instructions, and [RELEASE_NOTES_v1.0.0.md](RELEASE_NOTES_v1.0.0.md) for the latest release notes.

---

## Features

### Reading & Sanctuary Experience
- **Offline-first 66-book Protestant canon** stored locally in Room (SQLite) with fast full-text search (FTS4).
- **Multi-translation library & comparison** supporting public domain editions (KJV 1769, ASV 1901, WEB) and CC BY-SA 4.0 open editions (Shona & Ndebele Contemporary Bibles).
- **Four serene themes**: Light, Sepia, Dark, and AMOLED with customizable reader fonts, font scaling, line spacing, paragraph spacing, margins, and distraction-free full-screen reading.
- **Floating frosted-glass pill navigation** with haptic re-tap scroll-to-top, focus-mode auto-hiding, and adaptive Navigation Rail on tablets/foldables.
- **Live time-of-day greeting & daily devotional** synced automatically with the device local clock (`Good morning`, `Good afternoon`, `Good evening`, `Good night`).

### Synchronized Audio Bible & Voice Studio
- **Narrator Personas**: Warm Storyteller, Calm Meditative, Classic Scholar, Crisp Study, and Bright Devotional—each tuning pitch, pace, and pause cadence.
- **Dedicated Voice Selector Modal** with precision pitch slider (`0.70×`–`1.35×`), quick tone pills, fine `±0.02` steppers, live preview, and searchable/filterable device TTS voices.
- **Immersive Read-Along Highlight Tracker**: Real-time word-level highlighting on Android 8+ (`UtteranceProgressListener.onRangeStart`), pulsing active-verse bar, subtle focus dimming of surrounding verses, animated progress bar, auto-scroll, sleep timer, and auto-advance chapters.
- **Audio Import & Voice Commands**: Play local MP3/M4A/OGG files or jump to passages with speech commands.

### Deep Study & Visualizations
- **Highlights, custom ink colors, bookmarks & folders, favourites, study notes, and multi-verse selection** with rich verse action sheets and shareable image cards.
- **Cross-References & Side-by-Side Translation Comparison**.
- **Interactive World Explorer**: Biblical maps, historical journeys, timeline views, and advanced Bible diagrams.
- **Reading Plans & Spaced-Repetition Memory Verses** with optional daily reminders.

### AI Study Companion
- **Chat, Verse/Chapter/Book/Character/Topic/Comparative Study Modes**, interactive quizzes, sermon studio, lesson creator, and prayer assistant powered by Firebase AI Logic with App Check protection.
- **Scripture Verification Badges** cross-checking AI citations against local SQLite passages.

### Privacy, Security & Legal Center
- **Encrypted prayer journals** using AES-256-GCM backed by Android Keystore where available.
- **Optional Device Privacy Lock** (PIN/pattern/biometric + screenshot protection).
- **JSON Export & Restore** via Android's document picker and optional Google Sign-In cloud sync (Firestore).
- **Complete in-app Legal Center**: Privacy Policy, Terms of Service, Scripture & Open-Source Licenses, Data Safety & Permissions, AI Notice, and About/Developer Support.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language & UI | Kotlin, Jetpack Compose, Material Design 3 |
| Architecture | MVVM + Repository + Kotlin Coroutines & StateFlow |
| Navigation | Navigation Compose + adaptive Window Size Classes |
| Local Persistence | Room (SQLite + FTS4), SharedPreferences/DataStore |
| Security | Android Keystore (AES-256-GCM), Credential Manager, App Lock |
| Audio | Android `TextToSpeech` (word-level range tracking) + `MediaPlayer` |
| Cloud & AI | Firebase AI Logic (Gemini), App Check, optional Auth & Firestore |
| Testing | JUnit, Robolectric, Compose UI Tests |

---

## Project Structure

```text
app/src/main/java/com/example/
├── core/
│   ├── components/     # Neumorphic controls, Scripture cards, VerseTile, floating pill nav
│   ├── designsystem/   # Theme, color palettes, typography, elevation & neumorphic modifiers
│   └── security/       # App Lock & local encryption helpers
├── data/
│   ├── local/          # Room entities, DAOs, database & seeding
│   └── repository/     # OriaRepository, preferences, sync orchestration
├── domain/
│   ├── ai/             # AI models, prompts, JSON parsers & verification
│   ├── audio/          # ScriptureAudioService, narrator personas & notifications
│   ├── bible/          # BibleEngine, search engine, time-of-day greetings
│   ├── navigation/     # Deep links
│   ├── plans/          # Reading plans & daily reminder scheduler
│   └── reference/      # Book introductions & visual study data
└── ui/
    ├── home/           # Home dashboard, live greeting, search, devotional, progress
    ├── bible/          # Reader, AudioPlayerSheet, VoiceSelectorModal, share/action sheets
    ├── study/          # Search, Plans, Bookmarks, Notes, Memory, World Explorer & Diagrams
    ├── ai/             # Chat, Study Modes, Quiz Arena, Sermon Studio, Lessons, Prayer
    └── profile/        # Profile, Settings, Legal Center & Developer Support
```

---

## Getting Started

### Prerequisites
- **Android Studio** (latest stable supporting AGP & Kotlin Compose in `gradle/libs.versions.toml`)
- **JDK 11+**
- **Android SDK** (`minSdk 24`, `targetSdk 37`)

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/<your-repo>.git
   cd <your-repo>
   ```
2. (Optional) Configure Firebase/App Check secrets via `.env` (see `.env.example`). Never commit `.env` or real API keys.
3. Open the project in Android Studio and sync Gradle, or build from the terminal:
   ```bash
   ./gradlew assembleDebug
   ```
4. Run unit & Robolectric tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

---

## Scripture Licensing & Attribution

| Translation | License |
| --- | --- |
| King James Version (KJV 1769) | Public Domain |
| American Standard Version (ASV 1901) | Public Domain |
| World English Bible (WEB) | Public Domain |
| Shona Contemporary Bible (Biblica Open) | CC BY-SA 4.0 (attribution required) |
| Ndebele Contemporary Bible (Biblica Open) | CC BY-SA 4.0 (attribution required) |

---

## Documentation & Policies

- [Privacy Policy](PRIVACY.md)
- [Terms of Service](TERMS.md)
- [Data Safety Summary](DATA_SAFETY.md)
- [Security Policy](SECURITY.md)
- [Contributing Guide](CONTRIBUTING.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Changelog](CHANGELOG.md)
- [Release & Tagging Guide](RELEASING.md)
- [v1.0.0 Release Notes](RELEASE_NOTES_v1.0.0.md)
- [MIT License](LICENSE)

---

## Developer & Support

- **Developer:** Praise Masunga
- **WhatsApp:** [+263786223289](https://wa.me/263786223289)

For bug reports, feature requests, or support inquiries, please open a [GitHub Issue](../../issues) or message **Praise Masunga** directly on WhatsApp.

---

## License

This project's original source code is licensed under the [MIT License](LICENSE) — Copyright © 2026 **Praise Masunga**.
Scripture translations and third-party libraries remain subject to their respective licenses.
