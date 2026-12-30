# Security Policy

## Supported Versions

Only the current stable `v4.x` release line receives security fixes and verified patch-bundle releases.

| Version | Supported | Notes |
|---|---|---|
| `v4.x` (`main`) | Yes | Active fixes, Colab/CI test & lint gates, and GitHub SLSA provenance |
| `< 4.0.0` | No | Legacy bundle lines; upgrade to the latest `v4.x` release |

---

## Reporting a Vulnerability

Please **do not** open a public GitHub issue for security vulnerabilities.

Report vulnerabilities privately through **[GitHub Security Advisories](https://github.com/mjyoke1111/x-enhanced/security/advisories/new)**.

Include as much detail as possible:

- Affected X Enhanced bundle version (`patches-X.Y.Z.mpp`) and target X APKM version
- Install mode (Standard, `NewX: Clone`, or root `Mount`) and Android API level
- Reproduction steps or proof-of-concept
- Potential impact (credential exposure, IPC/WebView boundary, updater verification, supply-chain integrity)

We aim to acknowledge reports within **72 hours**, validate impact promptly, and coordinate public disclosure once a fix is released.

---

## Trust & Privacy Boundaries

### 1. Opt-in Network Features & Blank Relay Defaults
- **Withheld bypass & translation:** All network-modifying features remain **opt-in**. Self-hosted withheld relay URLs default to blank; no X session cookies or authorization headers are routed through third-party relays unless you explicitly configure your own relay URL.
- **Zero hidden analytics:** X Enhanced includes no third-party tracking SDKs, telemetry beacons, or remote ads. `NewX: Privacy & telemetry controls` exposes toggles to disable client telemetry and scribe uploads.

### 2. WebView & Bridge Safety
- **No `@JavascriptInterface` on article translation:** `ArticleWebViewTranslator` injects DOM text updates exclusively through `WebView.evaluateJavascript` on verified X/Twitter hosts, avoiding Java object exposure to arbitrary web pages.
- **Biometric App Lock:** `NewX: App lock` gates launcher/activity resume with Android biometric/device credentials and optional `FLAG_SECURE` recents protection.

### 3. In-App Updater & Diagnostic Redaction
- **Strict HTTPS & SHA-256 verification:** `ApkInstallerHelper` (`extensions/newx/src/main/java/app/morphe/extension/newx/updates/ApkInstallerHelper.java`) enforces HTTPS URLs/redirects, validates signing certificates, and verifies streaming SHA-256 checksums before `PackageInstaller.Session` installation.
- **Automated log redaction:** Crash and server log export helpers sanitize tokens, authorization headers, cookies, email addresses, and URLs before sharing. Always review exported logs before posting publicly.

### 4. Release Integrity & Provenance
Every release on `main` ships GitHub **SLSA Build Provenance** attestations (`actions/attest-build-provenance`). Verify any downloaded bundle locally:

```bash
gh attestation verify patches-4.2.0.mpp --repo mjyoke1111/x-enhanced
```

---

## Scope

- **In scope:** Kotlin bytecode patches (`patches/`), injected runtime extensions (`extensions/newx/`, `extensions/shared/`), serverless withheld relay templates (`scripts/withheld-relay/`), and release workflows (`.github/workflows/`).
- **Out of scope:** Vulnerabilities in unmodified stock X binaries, upstream Morphe Manager, or third-party translation/relay servers configured by the user.
