# Engineering Checkpoint — Smart Recommended Defaults & Zero Dead Hub Controls (All 4 Apps)

**Date:** `2026-12-11`  
**Branch:** `dev`  
**Bundle Artifact:** `patches/build/libs/patches-1.99.1.mpp` (`patches-list.json` regenerated)  
**Policy Codified In:** `AGENTS.md` (`Technical Safety Invariants`)

## 1. Objective & Permanent Standard

Applied the unified **Smart Recommended Defaults + Zero Dead Hub Controls** architecture across all **4** KazeXor applications (**363 total patches**) and codified it permanently in `AGENTS.md` for all future patches:

1. **Smart Recommended Defaults (`default = true` in Morphe):** Every runtime/live-toggleable feature patch MUST default to `default = true` in Morphe so selecting **Recommended** bundles its code into the APK, while its in-app switch defaults cleanly to `false` (or safe non-destructive privacy/UX behavior) so users can toggle it live inside the in-app X0R Settings Hub without re-patching.
2. **Strict Opt-In Defaults (`default = false` in Morphe):** Reserved exclusively for packaging, coexistence, static-irreversible resource rewrites, hardware-specific workarounds, external intent redirects, or explicitly experimental patches.
3. **Zero Dead Hub Controls (`isApplied` / Bitmask Gating):** Every Settings toggle, Quick Action button, Quick Studio tile, and sub-dialog control tied to a Morphe patch MUST be strictly gated by `isApplied(...)` (Photos, Locket, Netflix) or feature bitmasks (`ZaxorSettingsPage` for Zalo) so unchecked patches never render dead controls.

## 2. Portfolio Summary (`363` Total → `349` Recommended ON / `14` Opt-In OFF)

| App | Package | Total | Recommended (`default = true`) | Opt-In (`default = false`) | Promoted to Recommended | Kept Strictly Opt-In (`default = false`) |
| :--- | :--- | ---: | ---: | ---: | :--- | :--- |
| **Google Photos** | `com.google.android.apps.photos` | `19` | **`15`** *(was 11)* | `4` *(was 8)* | `Customize bottom navigation tabs`, `Timeline folder filter`, `Video playback speed, loop & autoplay guard`, `App lock & recents privacy shield` | `GmsCore / MicroG-RE support`, `Install beside stock Photos (Clone)`, `Custom app name & launcher icons`, `Disable Play Store auto-updates` |
| **Locket Widget** | `com.locket.Locket` | `132` | **`130`** *(was 129)* | `2` *(was 3)* | `Media upload size inspector HUD` *(with in-app `LocketPatchFeature.UPLOAD_SIZE_DEBUG` default flipped `true -> false`)* | `Custom app name`, `Disable Play Store auto-updates` |
| **Netflix** | `com.netflix.mediaclient` | `71` | **`69`** *(was 11)* | `2` *(was 60)* | All `58` live-toggleable playback/declutter/appearance/privacy patches *(in-app switches default `false`, except safe privacy `BLOCK_TELEMETRY`)* | `Custom app name`, `Disable Play Store auto-updates` |
| **Zalo** | `com.zing.zalo` | `141` | **`135`** *(was 130)* | `6` *(was 11)* | `Compact sticker picker bar`, `Call network quality HUD`, `High contrast chat timestamps`, `Dynamic chat & UI accent color`, `Configurable passcode relock delay` | `True-black OLED theme` (static XML), `Restore video call audio volume` (hardware-specific), `Local chat attachment keeper` (experimental S3), `Change app name`, `Change Photos picker package`, `Side-by-side app clone` |
| **Total** | **4 Apps** | **`363`** | **`349`** *(96.1%)* | **`14`** *(3.9%)* | **`+68` patches promoted** | **`14` packaging/static/hardware/experimental opt-ins** |

## 3. Hub Visibility Hardening (`Zero Dead Hub Controls`)

- **Google Photos (`PhotosSettingsDialog.java`):** Added `isQuickStudioVisible(String id)` gating all 10 patch-dependent Quick Studio tiles (`device_profile`, `timeline`, `viewer`, `bottom_nav`, `dcim_mode`, `icon_studio`, `applock`, `exif`, `hygiene`, `cache`) via `PhotosSettings.isApplied(...)`, balanced 2-column grid rows with `setWeightSum(2f)`, and gated sub-controls inside `showViewerAndDimmerDialog()` and `showDcimAndBackupCapDialog()`. Added regression unit test `testQuickStudioVisibilityHidesUnappliedPatchesAndShowsHubTools()` in `PhotosUltimateStudiosTest.java`.
- **Netflix (`NetflixSettingsDialog.java`):** Tightened `makeQuickActionsCard` wrapper guard so `HIDDEN_CATEGORIES` requires `isApplied && isActive` (preventing an empty card when toggled off); all other buttons and feature rows already strictly checked `NetflixSettings.isApplied(...)`.
- **Locket (`LocketPatchesDialog.java`) & Zalo (`ZaxorSettingsPage.java`):** Audited and confirmed 100% of feature rows and studio launchers are strictly gated by `LocketPatchesSettings.isApplied(...)` and `FEATURE` / `FEATURE2` / `FEATURE3` bitmasks respectively.

## 4. Verification Matrix (Honest Statuses per Rule 17)

| Verification Step | Result | Details |
| :--- | :---: | :--- |
| Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`) | **PASS** | `210` actionable tasks (`58s`), `0` failures, `0` AnimalSniffer API 26 violations, all 4 app sync tests + `PhotosUltimateStudiosTest` pass, `patches-list.json` regenerated (`349` ON / `14` OFF). |
| Static / Provenance / L10n / Bytecode / Perf CI Gates (`18` gates + `36` Python tests + `node --check`) | **PASS** | `portfolio_quality_gate --strict-warnings` (`blockers=0, warnings=0`), `provenance_attribution_gate --strict` (`errors=0, warnings=0`), `feature_gap_gate --strict`, `localization_quality_gate --strict`, `translation_review_gate`, `verify_return_hooks_audit --strict`, `support_center_gate --strict`, `aurora_performance_gate`, `portfolio_compatibility_report`, `patch_health_report`, all 7 `scripts/test_*.py` (`36/36`), `node --check scripts/upstream_version_watch.mjs`. |
| Morphe CLI `--validate` — **Locket `1.247.3`** (pure Recommended `130/132`) | **PASS** | `130` applied, `2` opt-in skipped (`Custom app name`, `Disable Play Store auto-updates`), `4.2s`, exit `0`. |
| Morphe CLI `--validate` — **Netflix `9.95.0`** (pure Recommended `69/71`) | **PASS** | `69` applied, `2` opt-in skipped (`Custom app name`, `Disable Play Store auto-updates`), `15.1s`, exit `0`. |
| Morphe CLI `--validate` — **Zalo `26.12.01`** (pure Recommended `135/141`) | **PASS** | `135` applied, `6` opt-in skipped, `20.9s`, exit `0`. |
| Morphe CLI `--validate` + Sign + `dexdump -c` — **Google Photos `8.3.0.1035852144` Clone** (`15` Recommended + Clone + MicroG = `17/19`; `Custom app name & launcher icons` intentionally UNCHECKED) | **PASS** | `17` applied, `2` skipped (`13.8s`), `zipalign -p 4`, `apksigner verify` v3 (`1` local test signer), `11/11` DEX verified, SHA-256 `AAC8E0123254DE2DA08529E2AD31DAF767E7C97D5BEFA4F9617EE14F9E87A5F8`. |
| Physical Device Live QA — **Xiaomi 12T Pro (`49d8c506`, `22081212G` / `diting`, Android 15 ARM64)** | **PASS** | Isolated Clone `com.google.android.apps.photos.x0r` installed + `cmd package compile -m verify -f` (`Success`); stock `com.google.android.apps.photos` untouched (`STOCK_PHOTOS_INTACT=True`). Aurora Hub verified `36` applied features, all 4 newly promoted Recommended studios present (`Timeline Filter`, `Bottom Nav Tabs`, `Viewer & Video`, `App Lock & PIN`) + 25 studios visible, **0 hits** for unchecked `Launcher Icons` / `Đổi biểu tượng` / `Disable Play Store auto-updates` (`Zero Dead Hub Controls` proven live), `PID 27424->27424`, `FATAL_COUNT=0`. |
| Physical Device Live QA — **Locket / Netflix / Zalo** | **NOT_RUN** | Morphe CLI `--validate` passed `100%` for all 3 Recommended builds; physical device install/QA was scoped to Google Photos Clone in this checkpoint. |
