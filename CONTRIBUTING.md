# Contributing to ORIA

Thank you for your interest in improving **ORIA**! Contributions that make Scripture reading, offline study, accessibility, and multi-language support better are warmly welcome.

## Ways to Contribute
- **Report bugs** using the [Bug Report template](.github/ISSUE_TEMPLATE/bug_report.md).
- **Suggest features** using the [Feature Request template](.github/ISSUE_TEMPLATE/feature_request.md).
- **Improve code, accessibility, translations, or documentation** via pull requests.

## Development Workflow
1. Fork the repository and create a branch from `main`:
   ```bash
   git checkout -b feature/my-improvement
   ```
2. Keep changes focused, clean, and consistent with the project architecture (MVVM + Kotlin Coroutines/Flow + Jetpack Compose + Material 3 neumorphic tokens).
3. **Accessibility & Quality Checklist**:
   - Minimum `48.dp` touch targets on all interactive controls
   - Meaningful `contentDescription` for icons/images
   - `Modifier.testTag(...)` on primary actions
   - No hardcoded API keys or secrets (use `.env.example` / Secrets panel)
   - Never commit `debug.keystore` or `.env`
4. Verify before submitting:
   ```bash
   ./gradlew assembleDebug
   ./gradlew :app:testDebugUnitTest
   ```
5. Open a Pull Request describing the problem, solution, and screenshots for UI changes.

## Questions?
Contact **Praise Masunga** on WhatsApp: [+263786223289](https://wa.me/263786223289).
