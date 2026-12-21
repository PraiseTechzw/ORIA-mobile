# Privacy Policy — ORIA

**Effective Date:** December 21, 2026  
**Developer:** Praise Masunga  
**WhatsApp Support:** [+263786223289](https://wa.me/263786223289)

ORIA ("the App") is built as an offline-first Bible reading and study companion. This Privacy Policy explains what information is stored locally, what optional features communicate over the network, and how you control your data.

## 1. Zero Ads & No Data Selling
ORIA does **not** sell personal information, show third-party advertisements, or embed advertising tracking SDKs.

## 2. Information Stored Locally on Your Device
All core Bible reading and study features work completely offline. The following records are stored in an on-device SQLite (Room) database:
- Reading history, reading sessions, and active reading plans
- Bookmarks, bookmark folders, favourites, highlights, and custom ink colors
- Study notes, sermon outlines, lesson plans, and memory verses
- Reader appearance preferences, translation selections, and Audio Bible voice/pitch settings
- AI conversation history saved locally for your review
- **Prayer journals**, encrypted with **AES-256-GCM** using Android Keystore where hardware support is available

Unencrypted Android cloud auto-backup excludes the private local database.

## 3. Optional Cloud Sync & Authentication
If you choose to sign in using **Google Sign-In (Android Credential Manager)** to enable optional Cloud Sync:
- Your authenticated account identifier is used to store and synchronize selected study records in **Firebase Firestore** under strict per-user security rules.
- Private prayer journals remain encrypted on your device and are excluded from plain JSON exports.
- You may disable sync or sign out at any time from Settings.

## 4. AI Study Companion
When you actively submit a prompt in the AI Study Companion or tap "Ask AI" on a verse:
- Only your prompt and the relevant selected passage context are transmitted over **HTTPS TLS** via **Firebase AI Logic** protected by **Firebase App Check**.
- Please avoid entering sensitive personal secrets or financial/medical information into AI prompts.

## 5. Audio Bible & Speech Features
- Read-along Audio Bible playback uses your device's installed **Text-to-Speech** engine and supports local audio file import via Android's document picker (no broad storage permission requested).
- Voice Command launches the device's system speech recognizer only when you explicitly tap it.

## 6. Permissions Used
- `INTERNET` / `ACCESS_NETWORK_STATE` — Optional online translation downloads, AI Study Companion requests, and optional Cloud Sync.
- `WAKE_LOCK` — Keeps local Audio Bible narration steady when the screen dims.
- `POST_NOTIFICATIONS` (Android 13+) — Optional daily reading reminders and media playback controls.

ORIA does **not** request contacts, location, camera, SMS, call logs, background microphone access, or broad media/storage permissions.

## 7. Data Retention & Deletion
You are always in control of your data. In **Settings → Storage & Data**, you can:
- Export a local JSON backup or restore from one
- Clear search history or reset reading history
- Delete AI conversation history
- Permanently delete all personal study data on the device

Uninstalling ORIA deletes all local app data. To request removal of optional cloud-synced records, contact the developer on WhatsApp at **+263786223289**.

## 8. Children's Privacy
ORIA is suitable for general audiences and does not knowingly collect personal data from children under 13.

## 9. Changes to This Policy
Updates will be published in this file and inside the app under **Settings → About ORIA → Privacy Policy**.

## 10. Contact
**Praise Masunga**  
WhatsApp: [+263786223289](https://wa.me/263786223289)
