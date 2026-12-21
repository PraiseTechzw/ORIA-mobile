# Google Play Data Safety Summary — ORIA

This reference summarizes ORIA's data handling to help maintain accurate store disclosures.

- **Ads:** No ads.
- **Advertising ID / Trackers:** None.
- **Data Sold to Third Parties:** None.

## Data Storage & Transmission Matrix

| Category | Collected? | Shared? | Purpose | Security |
| --- | --- | --- | --- | --- |
| Reading history, bookmarks, highlights, notes, plans, memory verses | Local on device (optional Cloud Sync if user signs in) | No | Core app functionality & optional backup/sync | SQLite on device; optional Firestore scoped per user |
| Prayer journals | Local on device only | No | Private journaling | AES-256-GCM (Android Keystore where available); excluded from plain JSON exports |
| AI study prompts & selected passage context | Sent only when user taps send/ask | Processed by Gemini via Firebase AI Logic | AI Study Companion responses | HTTPS TLS + Firebase App Check |
| Google Account ID (optional) | Only if user chooses Cloud Sync | No | Authentication for optional sync | Android Credential Manager |
| Audio / Speech | Device TTS only; system speech recognizer on tap | No | Read-along narration & voice commands | No continuous microphone recording |

## Data Deletion
Users can delete search history, reading history, AI history, or **all personal study data** directly inside **Settings → Storage & Data**, or by uninstalling the app.

## Contact
**Praise Masunga** — WhatsApp: [+263786223289](https://wa.me/263786223289)
