# 2026-12-13 — Feedback & Diagnostic Log UI/UX Overhaul (All 7 Apps + GitHub Templates)

## Problem Statement
Real user bug reports (e.g. `#156`, `#155`, `#146`, `#118`) repeatedly arrived with empty logs or missing reproduction details because:
1. `AuroraSupportCenterDialog` defaulted `draft.includeCrashExcerpt = false` when entering Bug Report mode.
2. Exported `.zip`/`.txt`/`.json` diagnostic bundles were saved only inside app-private `Android/data/<pkg>/files/Documents/KazeXorDiagnostics/`, which Android 11–17 file pickers cannot browse when attaching files on GitHub/Chrome.
3. Neither Aurora Support Center nor Zalo's `FeedbackDialog` displayed a clear live log readiness indicator (`LOG_READY` vs `LOGGING_DISABLED` vs `NO_ERROR_YET`) or a 1-tap button to turn diagnostic logging ON.
4. When Zalo's 1-tap Worker gateway was unreachable (`showFallbackOptions`), tapping **Open GitHub Issues** did not copy or embed any redacted log excerpt.
5. Messenger was missing `AuroraSupportCenterDialog.registerDiagnosticsProvider(...)`, and `.github/ISSUE_TEMPLATE/bug_report.yml` only listed 4 of the 7 supported apps.

## Changes Implemented
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraDiagnosticReport.java`**:
  - Added `LogReadinessState`, `LogReadiness`, and `assessLogReadiness(ctx, supportCtx, providerLoggingDisabled)` to classify live log state (`LOG_READY`, `LOGGING_DISABLED`, `NO_ERROR_YET`).
  - Added `Api29PublicDownloads` (outlined for AnimalSniffer API 26 safety) mirroring every redacted `.txt`/`.json`/`.zip` export into public **`Downloads/KazeXorLogs/`** via `MediaStore.Downloads` (zero runtime permissions required on Android 10+).
  - Upgraded `formatExportLocationHint` and `buildFeedbackGuideText` (VI / EN / TR) with "Why attach logs?" + exact `Downloads/KazeXorLogs/` picker steps.
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraSupportCenterDialog.java`**:
  - Extended `SupportDiagnosticsProvider` with backward-compatible default methods `isLoggingDisabled()` and `enableLoggingNow(Activity)`.
  - Auto-enabled `draft.includeCrashExcerpt = true` in Bug Report mode (keeping `false` for Feature Requests).
  - Added `buildLogReadinessCard(...)` to BOTH the Support Center Hub and Bug Composer with 3 color-coded states + 1-tap **[Bật ghi nhật ký lỗi ngay / Enable Diagnostic Logging Now]** button when logging is OFF.
  - Added live explanatory subtitle to the `includeCrashExcerpt` switch, upgraded `showPostExportGuideModal` with 2-tap `Downloads/KazeXorLogs/` instructions, and added `showClipboardPasteBeforeGitHubModal` when long logs are auto-copied to Clipboard.
- **Per-App Wiring**:
  - **Zalo** (`ZaxorSettingsPage.java`, `FeedbackDialog.java`, `FeedbackReporter.java`): wired `isLoggingDisabled`/`enableLoggingNow`; added live Log Readiness Banner + 1-tap enable + 3-bullet bug description tip inside `FeedbackDialog`; upgraded `showFallbackOptions` to **[Chép Log + Mở GitHub]** (auto-copies redacted log + embeds snippet in fallback URL) & **[Lưu & Chia sẻ tệp log]** (`Download/Zaxor/zaxor-log-*.txt`); removed dead duplicate error check.
  - **Locket** (`LocketPatchesDialog.java`): wired `isLoggingDisabled()` and `enableLoggingNow(Activity)` (`LogMode.STANDARD`).
  - **Messenger** (`MessengerSettingsDialog.java`): registered `AuroraSupportCenterDialog.registerDiagnosticsProvider(...)` (completing 7/7 apps).
- **`.github/ISSUE_TEMPLATE/bug_report.yml`**: Added Google Maps, Spotify, and Messenger (all 7 apps), updated bundle version placeholder, and added bilingual VI/EN step-by-step log attachment instructions.
- **Tests**: Added `shared-ui/src/test/java/app/zaxor/aurora/AuroraFeedbackLogUxTest.java` and expanded `FeedbackReporterTest.java`.

## Verification
- `:extensions:zalo:test` (including `AuroraFeedbackLogUxTest` & `FeedbackReporterTest`), `:extensions:locket:test`, `:extensions:messenger:test` — **PASS**
- `:patches:checkAndroidApi` (AnimalSniffer API 26), `:patches:test`, `:patches:check`, `:patches:build` — **PASS**
- `python scripts/provenance_attribution_gate.py --strict` — **PASS** (`errors=0, warnings=0`)
- `python scripts/bytecode_safety_gate.py` — **PASS** (`HIGH=0, MEDIUM=0, LOW=0`)
