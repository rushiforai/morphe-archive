# Engineering Checkpoint — Google Photos Zero-Bloat Curated Suite & 4K Upload / UI Smoothness

- **Date:** `2026-12-10`
- **Branch:** `dev` (based on `c9f10728`)
- **Scope:** Curate Google Photos X0R down to only genuinely high-value, zero-overlap clean-room patches (`55 -> 34` patches; portfolio `399 -> 378`) and engineer wait-free hot-path performance + hardware codec isolation so both photo/video uploads and gallery UI scrolling stay buttery smooth.

## 1. Zero-Bloat Curation (`55 -> 34` Patches · Net `-3,803` Lines Removed)

Removed **21** low-value, placebo, redundant, or risky blind-heuristic patches and deleted **7** dead source files:
- **Deleted Files:**
  - `patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosWaveRPatches.kt`
  - `patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosWaveVPatches.kt`
  - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosNotesVault.java`
  - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPhenotypeManager.java`
  - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosProxyRouter.java`
  - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSessionGuard.java`
  - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosToolkit.java`
- **Risky / Placebo Mechanisms Eliminated:**
  - Removed blind heuristics (`MobileDataDownload`, `OMX.Exynos.`, global `LoudnessEnhancer(0)` audio hooks, `LAYER_TYPE_HARDWARE` monochrome paint layer, deprecated `Resources.updateConfiguration`, recursive `ViewGroup` traversal hooks, and stub/placebo vaults/routers/flags).
- **Real Safety Utilities Consolidated into Canonical Owners:**
  - External cache `.nomedia` protection + `ComponentCallbacks2` low-RAM expired thumbnail trim → `Storage & cache cleaner` (`CACHE_DIAGNOSTICS_CLEANER`).
  - 30-second cached thermal & low-battery refresh-rate step-down → `120Hz high refresh rate` (`HIGH_REFRESH_RATE`).
  - Live JPEG EXIF/GPS privacy preview → `EXIF & GPS privacy scrubber` (`EXIF_PRIVACY_SCRUBBER`).
  - Relocated `Local duplicate photo size/hash inspector` into `PhotosMediaAndDcimPatches.kt`.
- **Viewer Defaults Hardened:**
  - `Viewer brightness boost` (`viewer_max_brightness`) and `OLED night comfort dimmer` (`oled_night_dimmer`) changed to clean opt-in (`default = false`) so out-of-the-box colors and display brightness match native expectations unless enabled by the user.

## 2. 4K Photo/Video Upload & 120Hz UI Smoothness Architecture

1. **Wait-Free `volatile` Hot-Path Cache (`PhotosDeviceProfileEngine.java`):**
   - Added `volatile ProfileSpec cachedActiveSpec` + `volatile boolean cacheValid` plus pre-computed `ProfileSpec.buildHitKey`, eliminating repeated `SharedPreferencesImpl` lock contention and per-call String allocation during rapid `PackageManager` / `android.os.Build` lookups.
   - Wired `PhotosDeviceProfileEngine.invalidateCache()` into every profile/toggle/reset/import mutator in `PhotosSettings.java` and `PhotosLogger.java`.
   - Retained **`Auto — Pixel XL 4K Unlimited Original`** (`PROFILE_AUTO` / `"auto"`) as canonical default paired with **`Lift 200 MiB local file cap`** (`10 GiB`, `default = true`) for seamless 4K/60fps video backup.
2. **Hardware Media Codec & Background Upload Isolation (`PhotosPatchKernel.kt` & `PhotosSystemAndCoexistPatches.kt`):**
   - Added `MEDIA_AND_RUNTIME_SAFE_PREFIXES` (`Landroidx/media3/`, `Lcom/google/android/exoplayer2/`, `Landroidx/camera/`, `Landroidx/work/`) and `isBuildSpoofExcludedClass(typeDesc)`.
   - Prevents 2016 `Pixel XL (marlin)` `Build` metadata from leaking into Media3/ExoPlayer hardware decoder quirk tables, CameraX pipelines, or WorkManager background upload schedulers while preserving full Pixel XL identity across Google Photos backup & capability checks.
3. **Backup-Scoped `Upload photos only` (`PhotosMediaAndDcimPatches.kt`):**
   - Anchored strictly on backup/upload queue classes (`BackupQueue`, `BackupUpload`, `backup_item`) instead of broad `"video/"` checks so local video playback and thumbnails are never disrupted.
4. **Zero-Stall Window & Refresh Controller (`PhotosWindowController.java`):**
   - Added `THERMAL_CACHE_TTL_MS = 30_000L` caching for `PowerManager` / `BATTERY_CHANGED` checks (eliminating per-resume main-thread Binder IPC latency).
   - Added `OWNED_AMOLED_WINDOWS` deduplication to prevent redundant `ColorDrawable` allocations and window redraws on every Activity resume.
   - Streamlined `PhotosSettingsDialog.java` into a clean 12-tile Quick Studios grid led by `Pixel Device Profile` (`Auto · Pixel XL 4K`).

## 3. Verification Matrix (Rule 17 Honest Statuses)

| Check | Status | Details |
| :--- | :---: | :--- |
| Fresh Non-Cached Full Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --rerun-tasks`) | `PASS` | `210/210` tasks executed (`1m 39s`), 0 Kotlin warnings, AnimalSniffer API 26 clean, bundle shrunk `11,495,663 B -> 11,391,525 B` (`378` total / `34` Google Photos patches) |
| `PhotosDeviceProfileEngineTest` (unit + 8-thread × 10,000-op concurrency stress) | `PASS` | `testVolatileCacheInvalidatesImmediatelyOnEveryStateTransition` + `testConcurrentHotPathStressWithLiveProfileSwitching` (80,000 concurrent ops, 0 races) |
| `PhotosExtensionLogicTest` + `PhotosExtensionSyncTest` + `ExtensionBridgeVerificationTest` | `PASS` | Verified exact `34` patch / `33` feature sync, Media3/ExoPlayer2/CameraX/WorkManager/Aurora Build-spoof exclusion, `BackupService`/`INTERNET` retention, and ban on all removed bloat/blind-heuristic tokens |
| CI Gates Batch 1 (`10/10`: `portfolio_quality_gate --strict-warnings`, `provenance_attribution_gate --strict`, `verify_return_hooks_audit --strict`, `feature_gap_gate --strict`, `localization_quality_gate --strict`, `translation_review_gate`, `portfolio_compatibility_report`, `patch_health_report`, `test_patch_health_report`, `support_center_gate --strict`) | `PASS` | `sources=801`, `modified_by=0`, `patches=378`, `blockers=0`, `warnings=0`, `errors=0`, `0` unguarded HIGH-risk return hooks |
| CI Gates Batch 2 (`8/8`: `test_provenance_attribution_gate`, `aurora_performance_gate`, `test_device_coordinator`, `test_crash_triage_engine`, `test_diagnostic_processor`, `test_apk_device_smoke`, `test_workflow_dispatch_security`, `node --check scripts/upstream_version_watch.mjs`) | `PASS` | `8/8` PASS (`355ms`); `releaseArtifact=11391525/83886080` bytes |
| `patches-list.json` CI metadata audit | `PASS` | `TOTAL: 378`, `MISSING_DESC: 0`, `DUPS: 0` (`Google Photos: 34`, `Locket Widget: 132`, `Netflix: 71`, `Zalo: 141`) |
| Morphe CLI `--validate` against live stock Google Photos 8.3.0.1035852144 APK | `NOT_RUN` | Stock Google Photos APK not present in local workspace |
| Physical Android device live 4K upload & 120Hz UI verification | `REAL_DEVICE_TEST_REQUIRED` | Requires patching stock APK and testing photo/4K video backup + gallery scroll on physical Android device |
