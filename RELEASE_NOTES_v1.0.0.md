# ORIA v1.0.0 — Offline Bible Sanctuary

**Release Tag:** `v1.0.0`  
**Release Date:** December 21, 2026  
**Developer:** Praise Masunga · WhatsApp: [+263786223289](https://wa.me/263786223289)

---

## Downloads & Artifacts

When published via GitHub Releases, the following assets are attached to tag `v1.0.0`:

- **`ORIA-v1.0.0-release.apk`** — Signed Android installer for direct installation (requires release signing secrets in GitHub Actions)
- **`ORIA-v1.0.0-release.aab`** — Signed Android App Bundle for Google Play Console submission
- **`ORIA-v1.0.0-debug.apk`** — Installable test build (Android 7.0 / API 24+)
- **`SHA256SUMS.txt`** — SHA-256 checksums to verify download integrity
- **Source code (`.zip` / `.tar.gz`)** — Generated automatically by GitHub for tag `v1.0.0`

### Installing the APK on Android
1. Download `ORIA-v1.0.0-release.apk` (or `ORIA-v1.0.0-debug.apk`) from the GitHub Releases page.
2. (Optional) Verify its integrity with `sha256sum -c SHA256SUMS.txt`.
3. Tap the downloaded APK on your phone and allow installation from your browser/file manager if prompted.

---

## Highlights

- **Offline-First 66-Book Bible Reader**: Local SQLite + FTS4 instant search with KJV (1769), ASV (1901), WEB, and CC BY-SA 4.0 Shona & Ndebele editions.
- **Warm Neumorphic UI & Adaptive Navigation**: Light, Sepia, Dark, and AMOLED themes, floating frosted-glass pill bottom navigation, haptic re-tap scroll-to-top, focus-mode auto-hide, and tablet Navigation Rail.
- **Narrator & Voice Studio**: 5 curated narrator personas, precision pitch slider (`0.70×`–`1.35×`), tone presets, fine `±0.02` steppers, live preview, and searchable device voices.
- **Synchronized Read-Along Highlight Tracker**: Real-time word-level highlighting on Android 8+, pulsing active-verse bar, subtle focus dimming, auto-scroll, progress rail, sleep timer, and auto-advance chapters.
- **Study, Maps & Visualizations**: Cross-references, side-by-side translation comparison, highlights with custom ink colors, bookmarks & folders, study notes, reading plans, memory verses, World Explorer maps, timelines, and visual Bible diagrams.
- **AI Study Companion**: Chat, 6 structured study modes, quiz arena, sermon studio, lesson creator, and prayer assistant with local Scripture verification badges.
- **Privacy, Legal & Support Center**: Encrypted local prayer journals (AES-256-GCM), Device Privacy Lock, JSON backup/restore, optional Google Sign-In Cloud Sync, Privacy Policy, Terms of Service, Licenses, Data Safety, AI Notice, and direct WhatsApp support.

---

## Key Fixes Included in v1.0.0
- Fixed Home greeting to update live on resume and overnight (`Good night` from 9:00 PM – 4:59 AM).
- Fixed voice preview state when previewing voices during active chapter playback.
- Improved word-level highlight range mapping across normalized whitespace and punctuation.
- Aligned default audio settings to **Warm Storyteller** (`0.94×` pitch & pace) with verse-by-verse tracking enabled by default.
- Connected theme chips inside AI Contextual Verse Analysis to launch a full Topic Study.

---

## Support
Questions, bugs, or feedback? Open an issue on GitHub or contact **Praise Masunga** on WhatsApp: [+263786223289](https://wa.me/263786223289).
