# Changelog

All notable changes to **Scrub** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-17

### Added
- Offline regex & literal artifact-cleaning engine (`ArtifactCleanerEngine`) supporting 4 toggleable built-in rule groups:
  - Grounding & Citations
  - HTML & Span Artifacts
  - Debug & Tool-Use Leaks
  - Markdown Glitches
- Custom literal/regex rule creation dialog with syntax validation and rules JSON backup export.
- Material 3 Expressive navigation shell with `ModalNavigationDrawer`, floating `SearchBar`, 3-tab bottom `NavigationBar`, and Squircle Speed Dial FAB.
- Modal **Diff Inspector** (`Clean` | `Diff` | `Raw`), **Blank Scratchpad**, and local **Account Switcher** preferences sheet.
- Tactile haptic feedback, spring-physics screen transitions, and shimmer loading states.
- Glassmorphic adaptive launcher icon (including Android 13+ monochrome icon) and Core SplashScreen API integration.
- Automated GitHub Actions CI and zero-secret GitHub Release APK publishing workflows.
