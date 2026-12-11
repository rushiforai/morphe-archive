# Engineering Checkpoint — Aurora X0R v4.0 Settings Redesign, Unified Single-Slot Language & Guided GitHub/Telegram Support Center (All 4 Apps)

- **Date:** 2026-12-11
- **Branch:** `dev`
- **Scope:** Shared `Aurora X0R v4.0` design system (`shared-ui/`) + all 4 portfolio applications (`Zalo`, `Locket Widget`, `Netflix`, `Google Photos`).

## 1. Delivered Upgrades

### A. Aurora X0R v4.0 Settings Hero Redesign (`AuroraHubChrome.java`)
- Replaced the cluttered 3-row Hero Dashboard (which previously had a duplicate Palette icon right next to the Theme Studio chip and two giant stacked `Tiếng Việt`/`English` buttons above a third Language button) with a clean, balanced **2-Row Bento Command Dock** separated from the title/status header by a luminous hairline divider:
  - **Row 1:** `Theme Studio` vector pill (Palette icon + active preset name) + `Surface Mode` toggle (Sun/Moon) + `About` info button.
  - **Row 2:** Two equal glass Bento action tiles (`makeBentoActionTile`):
    - **Left Tile — Unified Single-Slot Language Control:** Auto-detects Vietnamese vs Foreign/International device language (`Tự động · Tiếng Việt` / `Auto · English` / `Auto · 日本語` in `auto` mode; `<Native> · <CODE>` in manual mode) with localized subtitle (`222+ ngôn ngữ · Chạm để đổi` / `222+ languages · Tap to change`), opening the searchable 222-language / 248-locale picker on tap.
    - **Right Tile — Support & Feedback Center:** `Hỗ trợ & Gửi Log` (`GitHub · Telegram · Log`), launching the overhauled Support Center with real per-app redacted diagnostics.

### B. Unified Auto-Detect Language & Zero-Leak Foreign Language Sync (All 4 Apps)
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraI18n.java`**: Added `formatUnifiedLanguageBadge(String)` and `formatUnifiedLanguageHint(String)` with clean VI/EN/TR/Global hints.
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraLanguagePickerDialog.java`**: Featured **Auto (Follow Device)** as the highlighted #1 top card showing live auto-detected Vietnamese (`VN`) or International (`INTL`) language, above 1-tap `Tiếng Việt` / `English` cards and instant offline search across all 222 languages / 248 locales.
- **Removed ALL duplicate per-app language buttons/rows across all 4 apps** (`0` duplicate `AuroraLanguagePickerDialog.show(...)` calls remaining in `extensions/`):
  - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettingsDialog.java`: Removed duplicate `langChip` next to search bar (now sleek 100% full width) + synced legacy app language into `AuroraConfig`.
  - `extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettingsDialog.java`: Removed duplicate `langBtn` next to search bar (now sleek 100% full width) + synced legacy app language into `AuroraConfig`.
  - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesDialog.java`: Removed duplicate `"Ngôn ngữ giao diện"` row inside `masterCard` + wired `LocketI18n.Language.fromGlobalMode(globalLang)` and shortcut refresh.
  - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettingsPage.java`: Removed duplicate `langRow` in `addGeneralRows` + synced legacy `ZaxorPrefs.LANGUAGE_OVERRIDE` into `AuroraConfig`.
- **Fixed foreign-language leak bugs:**
  - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketI18n.java`: Added `Language.fromGlobalMode(...)` and `resolvedModeForLocket()` so selecting explicit foreign languages (`ja`, `ko`, `ar`, `fr`, etc.) on a Vietnamese device never falls back to Vietnamese and never clobbers `AuroraI18n`'s active global locale.
  - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/shared/ZaloEnv.java`: Fixed `isVietnamese(...)` and `isTurkish(...)` to honor ANY explicit non-empty foreign override via `AuroraI18n.isVietnamese(override)` / `AuroraI18n.isTurkish(override)` instead of falling through to Zalo's `x8s.b` or system locale.

### C. Guided Support Center & GitHub/Telegram Log Feedback Workflow (All 4 Apps)
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraDiagnosticReport.java`**:
  - Added localized `buildTroubleshootingChecklist(String uiLang)` (VI/TR/EN).
  - Added `buildFeedbackGuideText(String uiLang, String packageName)` providing a step-by-step 3-step export & submit guide (`Export .ZIP` → `GitHub Issues` → `Telegram App Share`) with exact `Android/data/<pkg>/files/Documents/KazeXorDiagnostics/` path and zero fabricated URLs.
  - Added `formatExportLocationHint(Context, File)` and `shareToTelegramOrChooser(Activity, String, String, String)` (PII-redacted via `AuroraRedactor.redactSecrets`, `IS_SENSITIVE` clipboard backup, direct `Intent.ACTION_SEND` to installed Telegram client with graceful fallback to standard Android Share Sheet; zero fabricated `t.me/...` URLs and zero `QUERY_ALL_PACKAGES`).
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraSupportCenterDialog.java`**:
  - Added **3-Step Quick Feedback Guide Card + 1-Tap Quick Action Bar** (`[Export .ZIP]`, `[Copy Log]`, `[Telegram]`) + `"View Full Step-by-Step Guide"` modal at the top of the Support Hub.
  - Upgraded the Telegram card from a disabled gray row to an interactive guided modal preserving the truthful `K_SUPPORT_TELEGRAM_UNCONFIGURED` status while offering 1-tap redacted log sharing to Telegram (`shareToTelegramOrChooser`) and direct link to official GitHub Issues.
  - Replaced fleeting export toasts with a persistent **Post-Export Guided Modal** displaying the exact saved file location + 1-tap `Open GitHub Issue` and `Send to Telegram` actions.
- **Registered Real Per-App `SupportDiagnosticsProvider` Across ALL 4 Apps (Zero Disk I/O on UI Thread):**
  - **Google Photos** (`PhotosSettingsDialog.java`): profile, paused, safeMode, active/applied count, hook hits, and redacted `PhotosLogger.dumpDiagnostics()`.
  - **Netflix** (`NetflixSettingsDialog.java`): paused, active/applied count, playback speed, audioBoostDb, refresh mode, and `NetflixLogger.dump()`.
  - **Locket Widget** (`LocketPatchesDialog.java` + `LocketPatchesLogger.getRecentRedactedExcerpt(3000)`): paused, active/applied count, log mode, viewfinder icons, and in-memory redacted log tail.
  - **Zalo** (`ZaxorSettingsPage.java` + `RingBuffer.snapshot()` + `ZaxorLog.recentRedactedExcerpt(3000)`): paused, active/applied count, feature bitmasks (`mask1/2/3`), bugLog mode, and non-destructive in-memory redacted error/warning tail.

## 2. Verification Matrix (Rule 17 Honest Statuses)

| Check / Gate | Status | Verified Result |
| :--- | :---: | :--- |
| `.\gradlew.bat test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon --console=plain` | **PASS** | `BUILD SUCCESSFUL in 53s` (all 5 modules' JUnit tests including new `AuroraDesignSystemTest` & `LocketWave12EnginesTest` assertions, R8 release builds, AnimalSniffer API 26, `patches-1.99.1.mpp` `11,508,925` B) |
| `scripts/portfolio_quality_gate.py --root . --strict-warnings` | **PASS** | `prod_files=818`, `blockers=0`, `warnings=0` |
| `scripts/localization_quality_gate.py --root . --strict` | **PASS** | `222 distinct languages + 26 regional variants = 248 offline locales (17 RTL) x 204 keys = 50,592 verified strings`, `errors=0`, `warnings=0` |
| `scripts/support_center_gate.py --root . --strict` | **PASS** | `4/4 apps verified` (Support Center + 200+-Language Center + RTL + Redaction + Truthful Telegram), `errors=0`, `warnings=0` |
| `scripts/provenance_attribution_gate.py --root . --strict` | **PASS** | `sources=814`, `patches=363`, `errors=0`, `warnings=0` |
| `scripts/aurora_performance_gate.py --root .` | **PASS** | `releaseArtifact=11508925/83886080 bytes` |
| `scripts/feature_gap_gate.py --root . --strict` | **PASS** | `apps=4`, `live_patches=363`, `blockers=0`, `warnings=0` |
| `scripts/verify_return_hooks_audit.py --root . --strict` | **PASS** | `0` unguarded return-void hooks |
| `scripts/audit_overlays.py` | **PASS** | `modules=4`, `risky=0` |
| Remaining 10 CI gates (`translation_review_gate`, `portfolio_compatibility_report`, `patch_health_report`, 7 `scripts/test_*.py`, `node --check scripts/upstream_version_watch.mjs`) | **PASS** | `10/10 PASS` (19/19 total CI gates green) |
| Physical-device patching, `zipalign -p 4`, `apksigner sign` (`kazexor-local-test`) & `apksigner verify` across all 4 stock APKs (`photos.apks`, `zalo.apks`, `locket.apks`, `netflix.apks`) | **PASS** | All 4 APKs patched (`0` failed patches) and verified (`v3 scheme: true`) under `C:\Users\KazeLAB\.kazexor\patched-test\v1.99.1-aurora-v4\` |
| Live isolated clone install, launch & interactive UI verification on physical **Xiaomi `22081212G` (`49d8c506`, Android 15 / API 35, `arm64-v8a`)** | **PASS** | `com.google.android.apps.photos.x0r` (18/18 patches, PID `18780`, live tap into Aurora v4.0 Bento Settings, Support Center 3-step GitHub/Telegram Hub, and Unified 222+ Language Picker — `0` fatals) & `com.zing.zalo.clone` (131/131 patches, PID `15414`, focus `com.zing.zalo.zaxor.icon.Original` — `0` fatals). Screenshots captured (`settings_live.png`, `support_live.png`, `lang_live.png`). |
| Live install of `locket-signed.apk` (`129/129` patches) & `netflix-signed.apk` (`11/11` default patches) on `49d8c506` | **MANUAL_TEST_REQUIRED** | Both APKs are patched, aligned, signed, and verified locally, but NOT installed over stock publisher-signed `com.locket.Locket` and `com.netflix.mediaclient` on `49d8c506` per `AGENTS.md` Rule 21 (never uninstall/overwrite user production apps). |

## 3. Signed Local Test APK Manifest (`C:\Users\KazeLAB\.kazexor\patched-test\v1.99.1-aurora-v4\`)

| App | Package | Patches Applied | Signed Size | SHA-256 | Device Status (`Xiaomi 22081212G`, API 35) |
| :--- | :--- | :---: | ---: | :--- | :--- |
| **Google Photos X0R (Clone)** | `com.google.android.apps.photos.x0r` | `18 / 18` (`0` failed) | `74,845,795 B` | `D5CAFBAC2E6930341A6C1CBF11CC1D145E84245D26413F04928E71B41537B6A7` | **INSTALLED & LIVE VERIFIED** (PID `18780`, `0` fatals; Settings + Support + Language UI tree & screenshots verified) |
| **Zalo X0R (Clone)** | `com.zing.zalo.clone` | `131 / 131` (`0` failed) | `128,854,519 B` | `E1E05C240535DFFAC4718C65EFB6CB5FE1E0F17ABDB70E3E2CB96F0A45AE1330` | **INSTALLED & LIVE VERIFIED** (PID `15414`, `0` fatals) |
| **Locket Widget X0R** | `com.locket.Locket` | `129 / 129` (`0` failed) | `87,947,419 B` | `87D62CF55035C2CB6F9DE0D2F318D614F2028DE2D86FFA467EA0ED0D65FE9C3A` | **BUILT & VERIFIED** (not overwritten over stock prod app per Rule 21) |
| **Netflix X0R** | `com.netflix.mediaclient` | `11 / 11` default (`0` failed) | `66,451,347 B` | `6062BE024604A929735CD33C17E63BB0013CBEFC94973AE24B15139FF7A18A26` | **BUILT & VERIFIED** (not overwritten over stock prod app per Rule 21) |
