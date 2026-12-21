# Security Policy

## Reporting a Vulnerability
If you discover a security vulnerability in **ORIA** (for example involving local encryption, Firestore rules, authentication, deep links, or AI Logic integration), please **do not** disclose it publicly in an open issue.

Instead, report it privately to the maintainer:
- **Maintainer:** Praise Masunga
- **WhatsApp:** [+263786223289](https://wa.me/263786223289)

Please include:
1. A clear description of the issue and potential impact
2. Steps to reproduce (or proof of concept)
3. Affected app version / Android version

We aim to acknowledge reports promptly and coordinate a safe fix before public disclosure.

## Security Practices
- Prayer journals are encrypted locally with AES-256-GCM (Android Keystore where available).
- No API keys or private secrets are hardcoded in source control.
- All network calls require HTTPS TLS and Firebase App Check protects AI endpoints.
- Please never commit `.env`, keystores, or service account credentials.
