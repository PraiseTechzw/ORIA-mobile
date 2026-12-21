# Changelog

All notable changes to **ORIA** are documented here.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [Unreleased]
### Planned
- Signed Play Store AAB release pipeline & store listing screenshots
- Additional offline regional translations & curated reading plans

## [1.0.0] — 2026-12-21
### Added
- Offline-first 66-book Bible reader (SQLite + FTS4 search) supporting KJV, ASV (1901), WEB, and open Shona/Ndebele editions.
- Warm neumorphic Material 3 design system with Light, Sepia, Dark, and AMOLED themes plus floating frosted-glass pill navigation and adaptive tablet rail.
- **Narrator & Voice Studio (`VoiceSelectorModal`)**: 5 narrator personas, precision pitch slider (`0.70×`–`1.35×`), tone presets, fine steppers, live preview, and searchable/filterable device voices.
- **Synchronized Read-Along Highlight Tracker**: word-level highlighting on Android 8+, pulsing active-verse bar, subtle focus dimming, progress bar, auto-scroll, sleep timer, and auto-advance chapters.
- World Explorer maps, historical journeys, timelines, and visual Bible diagrams.
- Reading plans, spaced-repetition memory verses, bookmarks/folders, highlights with custom ink colors, notes, cross-references, and shareable verse image cards.
- AI Study Companion with chat, 6 structured study modes, interactive quiz arena, sermon studio, lesson creator, prayer assistant, and Scripture verification badges.
- Encrypted local prayer journals (AES-256-GCM), optional Device Privacy Lock, JSON export/restore, and optional Google Sign-In Cloud Sync.
- Complete in-app **Legal Center** (Privacy Policy, Terms of Service, Scripture & Open-Source Licenses, Data Safety, AI Notice, About & Developer Support) and GitHub repository documentation.

### Fixed
- Time-of-day Home greeting now updates live on resume and overnight (`Good night` from 9:00 PM – 4:59 AM instead of stale morning greeting).
- Voice preview now pauses active chapter narration cleanly without leaving playback state stuck.
- Word-level read-along highlight mapping now aligns accurately with original verse text even when whitespace or punctuation spacing is normalized for TTS.
- Default audio settings now align with the Warm Storyteller persona (`0.94×` pitch & pace) with verse-by-verse tracking enabled by default.
- Topic chips inside AI Contextual Verse Analysis now launch a Topic Study directly.
