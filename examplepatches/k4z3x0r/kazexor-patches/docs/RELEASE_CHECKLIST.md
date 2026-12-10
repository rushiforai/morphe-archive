# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Focused 4-App Portfolio Consolidation (`v1.96.0`)** (`408` Patches across **4 Apps / 4 Package Channels / 4 Extension Modules + `shared-ui`**)  
> **Verification Date:** `2026-12-10 (UTC+7)`  
> **Retained Applications:** **Zalo** (`com.zing.zalo`, `142p`), **Locket Widget** (`com.locket.Locket`, `133p`), **Netflix** (`com.netflix.mediaclient`, `74p`), **Google Photos** (`com.google.android.apps.photos`, `59p`)  
> **Machine-Readable Ledgers:** [`patches-list.json`](../patches-list.json) · [`docs/FEATURE_GAP_MATRIX.json`](FEATURE_GAP_MATRIX.json) · [`docs/compatibility/version-sources.json`](compatibility/version-sources.json)

## 1. Automated Static, Build, Unit-Test & API Gates
- **Full Multi-Module Gradle Build & Tests:** Local `.\gradlew.bat test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon` **PASS** (`BUILD SUCCESSFUL`, **`0` AnimalSniffer API 26 violations**, `ExtensionBridgeVerificationTest` verified across all 4 `.mpe` modules).
- **Automated CI Gates:** `portfolio_quality_gate --strict-warnings`, `localization_quality_gate --strict` (`248` locales / `17` RTL / `50,592` strings), `translation_review_gate`, `portfolio_compatibility_report` (`4/4` channels), `patch_health_report`, `support_center_gate --strict` (`4/4`), `feature_gap_gate --strict` (`4` apps, `408` live tracked patches, `244` external candidates, `0` blockers), `verify_return_hooks_audit --strict`, `aurora_performance_gate`, `audit_overlays` (`4/4` modules, `0` risky), `upstream_version_watch.mjs`, and all 6 Python test suites **PASS**.
- **Portfolio Consolidation:** Permanently removed 15 overlapping third-party community suites (`CapCut`, `Chess.com`, `Discord`, `Duolingo`, `Facebook`, `Facebook Lite`, `Gmail`, `Google Maps`, `Instagram`, `Messenger`, `SoundCloud`, `Spotify`, `Threads`, `TikTok`, `Tinder` — `953` patches removed) plus 16 extension modules, 7 unused resource directories, and legacy registry dumps.
- **Compiled `.mpp` Integrity:** Verified `0` removed-app `.class`/resource/extension entries present in the freshly compiled `.mpp` artifact.
