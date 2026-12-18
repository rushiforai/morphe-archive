# KazeXor Patches — User Reports & Regression Backlog Checkpoint (2026-12-17)

## Summary of Investigations & Verified Changes

### 1. Spotify (`com.spotify.music` — Reports 04 & 07 + Cross-Report)
- **Root Cause (Master Pause / Safe Mode Leakage & Unconditional Startup Init):**
  1. `SpotifyRuntime.onApplicationCreate()` unconditionally initialized `SpotifyAudioGuard.init()` (`AudioDeviceCallback`, `Equalizer`/`LoudnessEnhancer`, 15s heartbeat), `SpotifyAudiophileApexSuite.init()` (`BassBoost`, accelerometer `SensorEventListener`), `SpotifyProxyRouter.applyFromSettings()`, and `SpotifyRuntime.onActivityResumed()` unconditionally wrapped `Window.Callback` and applied window/theme hooks even when `SpotifySettings.isMasterPaused()` was `true`.
  2. `SpotifyHooks.hit(...)` recorded counters before/during Master Pause without distinguishing active executions from checks suppressed while paused.
- **Fixes Applied:**
  - `SpotifyRuntime.java`: Gated `PodcastSponsors.sync()`, `SpotifyProAudioSuite`, `SpotifyAudioGuard.init()`, `SpotifyAudiophileApexSuite.init()`, `SpotifyProxyRouter.applyFromSettings()`, `attachWindowCallback`, `applyWindowEnhancements`, and `installSettingsFragmentWatcher` behind `!SpotifySettings.isMasterPaused()`.
  - `SpotifySettings.java`: `setMasterPaused(true)` now calls `SpotifyHooks.onMasterPauseChanged(true)`, `SpotifyAudioGuard.applyEqFromSettings()`, `SpotifyAudiophileApexSuite.releaseBassBoost()`, and `SpotifyProxyRouter.applyFromSettings()`.
  - `SpotifyHooks.java`: Added `checkActiveAndRecord(...)` and `PAUSED_SUPPRESSED_COUNTERS` so `formatHitSummary()` separates active hits from `suppressed_while_paused=[...]`.
  - `SpotifySuiteEngineTest.java`: Added `masterPauseSuppressesAllRuntimeHooksAndSeparatesDiagnostics()`.
- **Remaining / Unconfirmed:** `v1.134.1` content-loading failures (`Something went wrong`) predated `SpoofSpotifySignaturePatch` (`v1.152.0+` / Issue #176/#179). No crash stack trace was supplied by the OPPO CPH2373 / Samsung SM-G975F reporters; physical-device reproduction on those OEMs remains `REAL_DEVICE_TEST_REQUIRED`.

### 2. Locket (`com.locket.Locket` — Reports 02 & 03)
- **Report 03 (`lp_gallery_photo_upload` on 2.5.1 / `v1.153.0`):**
  - Confirmed `6ab30550` (`<900KB` upload cap) and `6cc56ee4` (`lastStagedGalleryDeliveredMs` 30s skip-regrade window, Issue #274) were already merged after `v1.153.0`.
  - Fixed stale `"Native 2.4.1"` log label in `LocketPhotoProcessor.java` -> `"Native atomically graded draft image.jpg"`.
  - Added diagnostic logging in `LocketGalleryPhotoUploader.java` when auto-shutter times out waiting for viewfinder/JS module or when image bounds decode fails.
- **Report 02 (Camera Color Controls & 4 Viewfinder Elements):**
  - Verified `LocketGridDrawable.shouldShowColorControlButton(...)` requires `isViewfinderIconsVisible()` and any of `LIVE_CAMERA_FILTERS && FILTER_QUICK_TOGGLE`, `PRO_COLOR_TONE_STUDIO`, or `CUSTOM_LUT_3D_STUDIO`.
  - **Blocker:** Gmail attachments (`41979.jpg`, `Screenshot_2026-12-17-19-06-26-036_com.locket.Locket.png`) are not accessible in this workspace, so the exact 4 UI elements cannot be identified without guessing (`MANUAL_TEST_REQUIRED`).

### 3. Messenger (`com.facebook.orca` `590.0.0.61.199`, Android 17 — Report 06)
- **Audit:** Commit `1529071d` (#262) already added `claimInboxFallbackForThread(...)` for unclaimed notification/snapshot recalls.
- **Fix Applied:** Added diagnostic logging in `MessengerRecalledMessageKeeper.handleTombstoneVsb(...)` when `liveVsb == null && stored == null` (`msgId`, `offlineId`, `isSelf`, `thread`, `vaultCount`) so missed recalls no longer report `"No in-app error recorded during this session."`.
- **Remaining:** Physical-device verification on Android 17 (`590.0.0.61.199`) with synthetic conversations remains `REAL_DEVICE_TEST_REQUIRED`.

### 4. Instagram (`com.instagram.android` — Reports 01 & 05)
- **Report 05 (Custom Font Support):**
  - Implemented `InstagramFontManager.java` (local `.ttf`/`.otf` picker via `ACTION_OPEN_DOCUMENT`, SFNT magic-byte validation, `Typeface` caching, weight `400..700`, scale `75%..140%`, built-in presets, preview, 1-tap reset to default, Vietnamese/Unicode/emoji system fallback).
  - Wired into `InstagramSettingsActivity.java`, `InstagramRuntime.java`, `InstagramSettingsDialog.java`, `InstagramSettings.java`, `InstagramPatchFeature.java`, `InstagramAppearancePatches.kt`, and `InstagramWave4SystemAndApkPatches.kt`.
  - Added `customFontValidationWeightAndResetWorkSafely()` in `InstagramSuiteTest.java`.
- **Report 01 (Intermittent Reels Video Freeze / Audio Desync on `457.0.0.55.73`, `v1.82.1`, OPPO PKW110):**
  - Current baseline is `459.0.0.47.68`; `v1.82.1` had no active `MediaCodec` / `Surface` hook in `extensions/instagram/`. Without a stack trace or OPPO PKW110 device reproduction, root cause on `457.0.0.55.73` remains unconfirmed (`REAL_DEVICE_TEST_REQUIRED`).

## Verification Results
- `.\gradlew.bat :extensions:spotify:testDebugUnitTest :extensions:locket:testDebugUnitTest :extensions:messenger:testDebugUnitTest :extensions:instagram:testDebugUnitTest :patches:test :patches:checkAndroidApi :patches:generatePatchesList` — **PASS** (`BUILD SUCCESSFUL in 54s`)
- `python scripts/provenance_attribution_gate.py --strict` — **PASS** (`errors=0, warnings=0`)
- `python scripts/localization_quality_gate.py` — **PASS** (`errors=0, warnings=0`)
