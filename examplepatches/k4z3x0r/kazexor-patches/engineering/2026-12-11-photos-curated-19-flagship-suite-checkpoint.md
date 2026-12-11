# Engineering Checkpoint — Google Photos Curated 19-Patch Flagship Suite & 9 Clean-Room Engines

- **Date:** `2026-12-11`
- **Branch:** `dev` (base HEAD `bee82e81`, bundle version `1.99.1`)
- **Scope:** Consolidate Google Photos (`com.google.android.apps.photos`) from `34` cluttered/overlapping patches down to `19` zero-overlap flagship patches (`378 → 363` total portfolio patches across 4 apps) with **0 real features lost**, and build **ALL 9** original clean-room upgrades/engines (Group 1 `#1–#4` + Group 2 `#5–#9`) with `0` external patch-name collisions across 332 tracked external repos.

## 1. Curated 19-Patch Consolidation Summary (`34 → 19` Patches · `38` Live Controls)

- **Default ON (`11`):**
  1. `Photos X0R settings hub` (absorbs Floating X0R pill, CrashGuard & redacted logs, Safe Cache Cleaner, Interactive Storage Hygiene & System Trash)
  2. `Hide AI & Gemini tools`
  3. `Hide promos, upsells & nags` (unifies Google One/storage promos, Memories/Creations nags, and Print/Photo-Book offers as 3 live toggles)
  4. `Remove telemetry & analytics`
  5. `DCIM & camera backup control` (unifies `Only DCIM/Camera counts as Camera`, per-subfolder DCIM backup toggles, and accurate `LocalMedia` classification)
  6. `Independent local media scanner`
  7. `4K video upload cap & smart backup filter` (unifies 10 GiB 4K cap + Smart Video Backup Cap: Unlimited / `<50 MB` / `<200 MB` / `<500 MB` / Photos-Only)
  8. `AMOLED pure black dark theme`
  9. `Viewer controls, MX gestures & EXIF HUD` (unifies 120Hz High Refresh Rate, Keep Screen On, MX Edge Swipe Gestures, Live EXIF Camera HUD, Double-Back Exit, Brightness Boost, OLED Night Dimmer)
  10. `Clean share & EXIF privacy guard` (unifies Auto-Scrub EXIF/GPS on Share via `PhotosCleanShareProvider`, Share Link Sanitizer, and SAF EXIF Privacy Lab)
  11. `Spoof Pixel device profile` (wait-free `Auto 4K XL` with Media3/ExoPlayer/CameraX/WorkManager codec isolation)
- **Opt-In Default OFF (`8`):**
  12. `Customize bottom navigation tabs`
  13. `Timeline folder filter`
  14. `Video playback speed, loop & autoplay guard`
  15. `App lock & recents privacy shield` (unifies Biometric/PBKDF2-100k PIN App Lock + owned `FLAG_SECURE` Recents shield)
  16. `GmsCore / MicroG-RE support` (absorbs active MicroG account persistence across cold restarts)
  17. `Install beside stock Photos (Clone)` (updated to relocate `PhotosCleanShareProvider` authority & icon `<activity-alias>` targets cleanly)
  18. `Custom app name & launcher icons` (replaces dead `brandingStyle` option with 6 real clean-room Vector Adaptive Icons + Material You `<monochrome>`)
  19. `Disable Play Store auto-updates`
- **Pruned:** Heavy 9-DEX `Silence viewer haptic feedback` (`DISABLE_HAPTICS`) and unused `brandingStyle` / `KEY_BRANDING_STYLE` dead option.

## 2. All 9 Original Clean-Room Engines Implemented

| # | Engine / Upgrade | Key Source Files | Highlights |
| :-: | :--- | :--- | :--- |
| 1 | **Auto-Scrub EXIF/GPS on Share** | `PhotosCleanShareProvider.java`, `PhotosHooks.java`, `PhotosPrivacyAndSecurityPatches.kt` | Lossless ITU-T T.81 JPEG stripping on `ACTION_SEND`/`ACTION_SEND_MULTIPLE` via owned read-only `ContentProvider` (`FLAG_GRANT_READ_URI_PERMISSION`, TTL cache, strict hex token regex, Clone-safe authority) |
| 2 | **Timeline Folder Filter v2** | `PhotosTimelineSqlRewriter.java`, `PhotosTimelineFilter.java` | Full `MODE_BLOCKLIST` (`NOT IN`) + `MODE_ALLOWLIST` (`IN`) finite-state SQLite tokenizer rewriter + Scoped-Storage `MediaStore` real device folder auto-discovery |
| 3 | **Interactive Storage Hygiene & System Trash** | `PhotosStorageHygieneEngine.java`, `PhotosWaveVController.java`, `PhotosSettingsActivity.java` | Full-gallery up to 50k items 3-zone streaming SHA-256 Duplicates (head+mid+tail+size), Heavy Videos `>=100 MB`, Aging Screenshots `>30 days`, outlined `Api30MediaTrash` (`MediaStore.createTrashRequest()`) |
| 4 | **6 Real Adaptive Vector Launcher Icons** | `PhotosIconManager.java`, `PhotosSystemAndCoexistPatches.kt` | 5 original clean-room vector adaptive icons (`prism`, `amoled`, `emerald`, `indigo`, `stealth`) + `stock` with Material You `<monochrome>` layers & live `<activity-alias>` switching in Photos X0R |
| 5 | **MX-Style Viewer Edge Gestures + Video Playback Controls** | `PhotosViewerGesturesController.java`, `PhotosVideoPlaybackController.java`, `PhotosViewerAndDisplayPatches.kt` | Outer 22% vertical brightness/volume swipe (`Window.Callback` + horizontal swipe guard), 450ms hold-to-2× speed, persistent `0.5×–2.0×` speed, auto-loop, start-muted, compact mini-bar via structural Media3/ExoPlayer + `MediaPlayer` hooks (zero raw reflection) |
| 6 | **Live EXIF & Camera Metadata HUD** | `PhotosExifScrubber.java`, `PhotosExifHudController.java` | Bounded ITU-T T.81 SOF + TIFF IFD0/ExifIFD/GPS parser (resolution/MP, Make/Model, aperture, shutter, ISO, focal length, timestamp, GPS badge) + on-demand viewer `EXIF` chip + 1-tap Clean Share |
| 7 | **Customize Bottom Navigation Tabs** | `PhotosBottomNavController.java`, `PhotosCleanAndAiPatches.kt` | Debounced `HomeActivity` tab hiding (`Ask`/`Create`/`Updates`/`Collections`/`Search`) while strictly protecting `Photos` tab and keeping `>=2` visible tabs |
| 8 | **Disable Grid Video Autoplay** | `PhotosVideoPlaybackController.java`, `PhotosRuntime.java` | Uses `PhotosRuntime.isHomeGridForeground()` in `onExoSetPlayWhenReady` to suppress Home grid preview autoplay while preserving full-screen viewer playback |
| 9 | **Smart Video Backup Cap & 10 GiB Filter** | `PhotosHooks.java`, `PhotosSettings.java`, `PhotosMediaAndDcimPatches.kt` | Merged with 10 GiB 4K cap; supports Unlimited (`-1`), `<50 MB`, `<200 MB`, `<500 MB`, and Photos-Only (`0`), scoped strictly to backup queue predicates |
| 10 | **Motion Photo MP4 Extractor & Ultra HDR 10-bit Gainmap Lab** | `PhotosMotionPhotoEngine.java`, `PhotosExifHudController.java` | Zero-re-encode ISO BMFF `ftyp` MP4 extraction (Pixel + Samsung Motion Photos), secondary Ultra HDR Gainmap detection & optional preservation when scrubbing EXIF/GPS |
| 11 | **Offline Perceptual dHash Similar/Burst & Laplacian Blur Cleaner** | `PhotosPerceptualHygieneEngine.java`, `PhotosStorageHygieneEngine.java` | 64-bit Difference Hash (`9×8`) + Hamming clustering (keeps sharpest frame by Laplacian variance) + pocket-dark detection, wired into API 30+ System Trash |
| 12 | **Batch EXIF Timestamp Fixer & Camera Film Frame Studio** | `PhotosTimestampAndFrameEngine.java`, `PhotosSettingsActivity.java` | Parses IMG/PXL/VID/Screenshot/WhatsApp/Zalo-epoch filenames, losslessly injects ITU-T T.81 EXIF `DateTimeOriginal` + `DATE_TAKEN`, and renders Leica/AMOLED/Warm EXIF camera frames (GPS-stripped) |
| 13 | **Portable AES-256-GCM Encrypted Local Vault (`.kxv`)** | `PhotosLocalVaultEngine.java`, `PhotosSettingsActivity.java` | Independent of Google Locked Folder/MicroG; `KXV1` container with CSPRNG salt+IV, PBKDF2-HMAC-SHA256 100k, AAD-bound metadata JSON, local vault + portable `.kxv` export/import via SAF |
| 14 | **HEIC/AVIF→JPEG Converter & Lossless Hardware Video Trimmer** | `PhotosMediaConverterEngine.java`, `PhotosSettingsActivity.java` | Outlined API 28+ `ImageDecoder` HEIC/AVIF/WEBP/PNG→clean JPEG converter + zero-re-encode `MediaExtractor`/`MediaMuxer` hardware keyframe MP4 trimmer (zero FFmpeg bloat) |
| 15 | **Real-Time 4K Backup & MicroG Health Monitor** | `PhotosBackupHealthMonitor.java`, `PhotosSettingsDialog.java` | Live 0–100 score verifying Pixel XL Build/PackageManager isolation (`NEXUS_PRELOAD=GRANT`, `2017–2099=SUPPRESS`), 10 GiB cap, MicroG-RE + Doze battery optimization status, and 1-tap MediaStore rescan |

## 3. Verification Matrix (`AGENTS.md` Rule 17 Honest Statuses)

| Verification Gate | Status | Verified Result |
| :--- | :---: | :--- |
| `.\gradlew.bat test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon --console=plain` | **PASS** | `BUILD SUCCESSFUL` (`31s`, `210/210` tasks), AnimalSniffer API 26 `0` violations, `patches-1.99.1.mpp` (`11,477,648` B), `patches-list.json` (`363` patches / `19` Photos) |
| `:extensions:photos:test` | **PASS** | `35/35` JUnit tests PASS (`PhotosFlagshipStudiosTest`, `PhotosExtensionLogicTest`, `PhotosSqlTokenizerRewriterTest`, `PhotosDeviceProfileEngineTest`) |
| `:patches:test` | **PASS** | `PhotosExtensionSyncTest` (`19` patches / `38` features), `PatchNameOriginalityTest` (`0/363` external collisions, `0` raw reflection), `ExtensionBridgeVerificationTest` PASS |
| `portfolio_quality_gate.py --root . --strict-warnings` | **PASS** | `prod_files=818`, `secret_files=1357`, `so_16kb=1/1`, `blockers=0`, `warnings=0` |
| `provenance_attribution_gate.py --root . --strict` | **PASS** | `sources=814`, `modified_by=0`, `patches=363`, `errors=0`, `warnings=0` |
| `feature_gap_gate.py --root . --strict` | **PASS** | `apps=4`, `live_patches=363`, `candidates=244`, `blockers=0`, `warnings=0` |
| `localization_quality_gate.py --root . --strict` & `translation_review_gate.py` | **PASS** | `248` locales (`17` RTL), `50,592` strings, `errors=0`, `warnings=0`, `invalid_records=0` |
| `support_center_gate.py --strict`, `verify_return_hooks_audit.py --strict`, `aurora_performance_gate.py`, `audit_overlays.py`, `portfolio_compatibility_report.py`, `patch_health_report.py`, `upstream_version_watch.mjs` | **PASS** | All `0` errors / `0` warnings / `0` unguarded HIGH-risk return hooks / `0` risky overlays |
| 7 Python unit-test suites (`scripts/test_*.py`) | **PASS** | `36/36` tests OK |
| Morphe CLI `--validate` against stock Photos `8.3.0.1035852144` APK | **NOT_RUN** | Stock APK not staged in local workspace |
| Live Physical Android Device Runtime QA | **REAL_DEVICE_TEST_REQUIRED** | Patch stock APK and verify Clean Share, API 30+ System Trash, MX gestures, video controls, bottom nav, and 6 launcher icons on real hardware |
