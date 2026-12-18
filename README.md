<div align="center">

# Scrub

**Offline Android artifact cleaner for LLM responses.**  
Strip citation tags, stray HTML/XML spans, debug JSON payloads, and broken Markdown directly on-device with Material 3 Expressive craft.

[![Android CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)](.github/workflows/ci.yml)
[![Release Workflow](https://img.shields.io/badge/Release-Automated%20APK-26A69A?style=for-the-badge&logo=android&logoColor=white)](.github/workflows/release.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Min SDK](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?style=for-the-badge&logo=android&logoColor=black)](app/build.gradle.kts)
[![License](https://img.shields.io/badge/License-MIT-1557B0?style=for-the-badge)](LICENSE)

</div>

---

## Overview

Copying responses from AI chat interfaces, search summaries, or agent pipelines often leaves behind hidden clutter—citation markers (`[cite_start]`, `[1][2]`), stray HTML/XML tags (`<span>`, `<thought>`, `<FollowUp>`), leaked tool-call JSON payloads, and broken Markdown spacing.

**Scrub** cleans messy text **100% offline** in a single tap. Everything runs locally on your device through a deterministic Kotlin regex engine—no accounts, no cloud APIs, and no telemetry.

---

## Key Capabilities

- **One-Tap Clipboard Workflow** — Paste raw model output and immediately copy cleaned text back to your clipboard, or draft freely in the **Blank Scratchpad**.
- **Four Built-In Rule Groups** — Toggleable deterministic filters engineered for real-world model artifacts.
- **Custom Literal & Regex Rules** — Add domain-specific literal strings or validated regular expressions organized by category, with JSON rules backup export.
- **Clean / Diff / Raw Inspector** — Inspect every removed artifact side-by-side inside a modal bottom sheet before copying.
- **Searchable Local History & Favorites** — Filter previously scrubbed snippets, star frequent outputs, and browse by category.
- **Material 3 Expressive Interface** — Edge-to-edge layout, squircle Speed Dial FAB, tactile haptics, spring-physics transitions, and themed adaptive launcher icon.

---

## Built-In Cleaning Engine

| Rule Group | Target Artifacts | Example Clutter Stripped |
| :--- | :--- | :--- |
| **Grounding & Citations** | Inline markers & source metadata | `[cite_start]`, `[cite_end]`, `[1][2]`, `source_id`, `chunk_index` |
| **HTML & Span Artifacts** | Stray markup & unclosed agent tags | `<span>`, `<br>`, `&nbsp;`, `<thought>`, `<tool_call>`, `<FollowUp>`, `<Image ...>` |
| **Debug & Tool-Use Leaks** | Query payloads & internal monologues | `{"queries": [...]}`, lines starting with `"Wait, let me double-check"` |
| **Markdown Glitches** | Whitespace & punctuation breaks | Collapses 3+ blank lines, trims trailing spaces, fixes spacing before punctuation |

---

## Architecture & Tech Stack

Scrub follows a clean **MVVM** architecture powered by `StateFlow` / `SharedFlow` and Jetpack Compose:

```text
app/src/main/java/com/scrub/app/
├── domain/
│   └── ArtifactCleanerEngine.kt   # Pure Kotlin offline regex & literal cleaning engine
└── ui/
    ├── ScrubViewModel.kt          # Unidirectional state management & clipboard actions
    ├── state/ScrubUiState.kt      # Immutable UI state & snippet models
    ├── navigation/                # ModalNavigationDrawer, floating SearchBar & NavigationBar
    ├── screens/                   # CleanScreen, RulesScreen, HistoryScreen
    ├── components/                # SpeedDialFab, DiffPreviewSheet, AccountSwitcherSheet, AddRuleDialog
    └── theme/                     # Material 3 Expressive colors, shapes, Plus Jakarta Sans typography
```

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin `2.4.21` |
| **UI Toolkit** | Jetpack Compose (BOM `2024.09.00`) + Material 3 |
| **Architecture** | MVVM (`ViewModel`, `StateFlow`, `SharedFlow`) |
| **Startup & System UI** | Core SplashScreen API (`1.0.1`), Edge-to-Edge insets |
| **Build System** | Gradle `9.3.1` · Android Gradle Plugin `9.1.1` |
| **Testing** | JUnit 4, Kotlinx Coroutines Test, Robolectric `4.16.1` |
| **SDK Targets** | `minSdk = 24` · `targetSdk = 37` · `compileSdk = 37` |

---

## Building Locally

### Prerequisites

- **JDK 21** (Temurin or compatible)
- **Android SDK** with Platform `37` and Build-Tools `37.0.0`

### 1. Run Unit Tests

```bash
./gradlew :app:testDebugUnitTest
```

### 2. Build Debug APK

`app/build.gradle.kts` signs debug builds using `debug.keystore` at the repository root (if missing, decode `debug.keystore.base64` first):

```bash
if [ ! -f debug.keystore ] && [ -f debug.keystore.base64 ]; then
  base64 -d debug.keystore.base64 > debug.keystore
fi
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

### 3. Build Signed Release APK

Release signing reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables (with key alias `upload`):

```bash
# Example using a generated local keystore
keytool -genkeypair -noprompt \
  -keystore /tmp/scrub-release.jks \
  -storetype PKCS12 \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass "<store-password>" \
  -keypass "<key-password>" \
  -dname "CN=Scrub Release, O=Scrub, C=US"

KEYSTORE_PATH=/tmp/scrub-release.jks \
STORE_PASSWORD="<store-password>" \
KEY_PASSWORD="<key-password>" \
./gradlew :app:assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

---

## Automated GitHub Releases

The repository includes two GitHub Actions workflows:

1. **Continuous Integration** (`.github/workflows/ci.yml`) — Runs unit tests and verifies the debug APK build on pushes and pull requests.
2. **Release Publisher** (`.github/workflows/release.yml`) — Automatically tests, builds, signs, checksums, and publishes both release and debug APKs to the **GitHub Releases** page with generated release notes and `SHA256SUMS.txt`.

### Triggering a Release (Zero Secrets Required)

The release workflow works out of the box without configuring any GitHub Secrets:

- **Option A — Tag Push:**
  ```bash
  git tag v1.0.0
  git push origin v1.0.0
  ```
- **Option B — Manual Dispatch:**  
  Open **Actions → Release Scrub Android APKs → Run workflow**, enter a tag (e.g. `v1.0.0`), and start the run.

> [!NOTE]
> If `my-upload-key.jks` is not present in the repository root, the release workflow generates a predefined CI signing keystore automatically using `keytool` so builds succeed with zero secrets. To maintain identical signing certificates across app upgrades on devices, commit your dedicated upload keystore or wire your preferred keystore provider before public distribution.

---

## Contributing & Security

- Read [CONTRIBUTING.md](CONTRIBUTING.md) for development standards, commit conventions, and pull request checks.
- Read [SECURITY.md](SECURITY.md) for offline privacy guarantees, APK checksum verification, and vulnerability reporting.
- Read [CHANGELOG.md](CHANGELOG.md) for version history.

---

## License

Scrub is open-source software licensed under the [MIT License](LICENSE).
