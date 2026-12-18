# Security Policy

## Privacy & Offline Architecture

**Scrub** is designed from the ground up as a local-only utility:

- **Zero Network Calls:** Scrub performs all text inspection and regex/literal stripping strictly on-device inside `ArtifactCleanerEngine`.
- **No Telemetry or Tracking:** No analytics, crash reporters, or cloud sync backends are active in the application.
- **Clipboard Handling:** Clipboard reads occur only when explicitly triggered by the user (e.g., tapping **Paste & Clean** or **Paste Clipboard**).

---

## Supported Versions

| Version | Supported |
| :--- | :--- |
| `1.x` (latest release) | :white_check_mark: Supported |
| `< 1.0` | :x: Not supported |

---

## Verifying Release APKs

Every release published via GitHub Actions attaches:

- `Scrub-<tag>-release.apk`
- `Scrub-<tag>-debug.apk`
- `SHA256SUMS.txt`
- `signing-certificate.txt`

Verify the downloaded APK integrity and signing certificate locally before installing:

```bash
# 1. Verify file checksum
sha256sum -c SHA256SUMS.txt

# 2. Verify APK v2/v3 signature and compare certificate SHA-256 digest
apksigner verify --print-certs Scrub-<tag>-release.apk
```

> **Note on CI Keystore Signing:** By default, the GitHub Release workflow signs release builds with a predefined CI keystore configuration when no repository-specific `my-upload-key.jks` is provided so releases can be built without GitHub Secrets. Always compare the output of `apksigner verify --print-certs` against the `signing-certificate.txt` attached to that specific GitHub Release.

---

## Reporting a Vulnerability

If you discover a security vulnerability (such as a catastrophic backtracking/ReDoS pattern in default rules, intent/clipboard exposure, or build pipeline flaw):

1. **Do not open a public GitHub issue** with exploit details.
2. Use **GitHub Private Vulnerability Reporting** (`Security → Advisories → Report a vulnerability` on the repository) or contact the repository maintainers privately.
3. Include:
   - Affected app version or commit SHA
   - Reproduction steps or minimal proof-of-concept input
   - Expected vs. actual impact

### Response Timeline

- **Initial acknowledgment:** Within 72 hours
- **Triage & severity assessment:** Within 7 days
- **Fix & advisory coordination:** Targeted within 14–30 days depending on severity
