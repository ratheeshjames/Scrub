# Contributing to Scrub

Thank you for helping improve **Scrub**. Contributions ranging from new artifact-cleaning patterns and unit tests to Material 3 UI refinements and documentation fixes are warmly welcome.

---

## Development Setup

1. **JDK 21** (Eclipse Temurin recommended)
2. **Android SDK** with:
   - `platforms;android-37.0`
   - `build-tools;37.0.0`
   - `platform-tools`
3. Clone the repository and prepare the debug keystore if it does not already exist:
   ```bash
   git clone <repository-url>
   cd <repo-folder>
   if [ ! -f debug.keystore ] && [ -f debug.keystore.base64 ]; then
     base64 -d debug.keystore.base64 > debug.keystore
   fi
   ```
4. Verify your environment before making changes:
   ```bash
   ./gradlew :app:testDebugUnitTest :app:assembleDebug
   ```

---

## Coding Standards

- **100% Kotlin & Jetpack Compose:** Keep UI strictly declarative using Material 3 components and existing design tokens in `com.scrub.app.ui.theme`.
- **Offline-First & Zero Clutter:** Never introduce unnecessary network permissions, telemetry SDKs, or trademarked third-party branding.
- **State Management:** Keep business logic inside `ArtifactCleanerEngine` or `ScrubViewModel` using immutable `StateFlow` UI state models.
- **Accessibility & Touch Targets:** Maintain ≥ `48.dp` interactive touch targets, meaningful `contentDescription` strings, and `Modifier.testTag(...)` on primary controls.
- **Tests for Cleaning Rules:** Every bug fix or new cleaning pattern in `ArtifactCleanerEngine` must include unit tests in `app/src/test/java/com/scrub/app/ArtifactCleanerEngineTest.kt`.

---

## Commit & Pull Request Guidelines

We encourage [Conventional Commits](https://www.conventionalcommits.org/):

- `feat: add support for stripping XML reasoning blocks`
- `fix: preserve code block indentation in markdown cleaner`
- `test: add regression case for nested citation arrays`
- `docs: clarify release keystore verification steps`
- `ci: update Android SDK setup step`

### Pull Request Checklist

- [ ] `./gradlew :app:testDebugUnitTest` passes with zero failures.
- [ ] `./gradlew :app:assembleDebug` compiles cleanly.
- [ ] New strings are placed in `app/src/main/res/values/strings.xml` rather than hardcoded in Composables.
- [ ] No API keys, private keystores, `local.properties`, or machine-specific paths are committed.
- [ ] PR description explains *why* the change is needed and includes screenshots/recordings for visual updates.
