# Engineering Checkpoint — Netflix Wave X Non-Root Feature Expansion (2026-12-11)

- **Branch:** `dev`
- **Target Application:** Netflix (`com.netflix.mediaclient`, baseline `9.95.0 build 3 74836` / `9.95.0 build 3 74918`)
- **DRM & Security Compliance:** 100% Widevine L1 intact (read-only `MediaDrm.getPropertyString("securityLevel")` inspection only; zero `MediaDrm` mutations, zero `SurfaceView.setSecure` tampering, zero `FLAG_SECURE` removal, zero SSL pinning bypass, zero CLCS/Household entitlement bypass, zero root/Xposed dependencies).

## Implemented Enhancements (5 Clean-Room Wave X Engines)

1. **External `.srt`/`.vtt` Subtitle Loader & Dual/Bilingual Overlay + Cue Jump**
   - `extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixExternalSubtitles.java`
   - `extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSubtitlePickerActivity.java` (non-exported SAF `ACTION_OPEN_DOCUMENT` bridge registered in `NetflixSettingsMenuPatch.kt`, zero storage permissions required)
   - Features: Clean-room `.srt`/WebVTT parser (BOM/CRLF/UTF-16/HTML/ASS tag cleanup, 2 MB / 25k cue bounds), `O(log N)` binary-search cue lookup, live sync offset (`±30s`), Top (Dual/Bilingual) vs Bottom positioning, Clipboard paste loader, and Prev/Next cue seek jump wired into `NetflixPlayerToolbox` and `NetflixSettingsDialog`.
2. **Live "Stats for Nerds" Cinema Telemetry HUD & Voluntary Manual Bitrate Ceiling**
   - `extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixCinemaHud.java`
   - Enhanced `NetflixRuntime.filterCellularBitrateCap(int)` + `NetflixSettings` (`nf_show_cinema_stats_hud`, `nf_manual_bitrate_ceiling_kbps` supporting Unlimited or `1.5 / 3.0 / 6.0 / 10.0 Mbps` voluntary bandwidth budget).
   - Displays timecode, speed, `SurfaceView` dimensions, zoom mode, display Hz, thermal state (API 29+ outlined), read-only Widevine level (`L1`/`L3`), HW codec readiness (`AV1`/`HEVC`/`DV` + HDR), network transport, bitrate cap, audio route/DSP, external subtitle status, and heap MB.
3. **Granular Video Zoom (`100%–135%` + Fill), Dark-Scene Visibility Lift & Multi-Episode Sleep Timer**
   - Enhanced `NetflixRuntime.onVideoViewAdded` / `applyActiveVideoZoom()` / `computeVideoZoomScale(int)` for live scaling (`Fit 100%`, `105%–135%`, `Fill`) without restarting playback.
   - Enhanced `NetflixPlayerToolbox` with Dark-Scene Visibility Lift (`0% / +15% / +30% / +45%`, brightness floor saved & restored cleanly on toggle/blackout/destroy).
   - Upgraded Sleep Timer in `NetflixRuntime` to multi-episode countdown (`startSleepAfterEpisodes(1..5)`, `getSleepRemainingEpisodes()`) with smooth audio fade-out and post-stop volume restoration.
4. **Expanded Curated Hidden Genres Catalog (`382` Codes / `14` Groups) + Vietnamese Alias Search + 1-Tap IMDb/TMDB/RT/SubDL Lookup**
   - Expanded `patches/src/main/resources/netflix/kazexor_genre_catalog.json` (`263 -> 382` clean-room verified public Netflix genre codes across `14` groups).
   - Added diacritic-folded Vietnamese-to-English OR-group alias expansion in `NetflixGenreCatalog.java`.
   - Added `extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixMediaLookup.java` (zero-tracking 1-tap IMDb, TMDB, Rotten Tomatoes, SubDL, OpenSubtitles launcher wired into `NetflixPlayerToolbox`, `NetflixSettingsDialog`, `HiddenCategoriesActivity`, and `NetflixWatchlistNotes`).
5. **BLE/Bluetooth Scan Blocker & `ACCESS_BACKGROUND_LOCATION` Manifest Strip**
   - Enhanced `HideDeviceIdentifiersPatch.kt` + `NetflixRuntime.java` + `NetflixSettings.java` + `NetflixSettingsDialog.java` to block `BluetoothAdapter` / `BluetoothLeScanner` discovery & bonded-device queries (while keeping Bluetooth audio intact) and strip `android.permission.ACCESS_BACKGROUND_LOCATION` from `AndroidManifest.xml`.
6. **SSOT Documentation Hygiene**
   - Updated `docs/netflix/RESEARCH.md` (removed obsolete Wave 6 `AllowScreenshots`/`BypassSslPinning` references and aligned counts to `14` Flagship Suites / `71` modular patches / `70` synced IDs).

## Verification Evidence (Exact Recorded Results)

| Check | Status | Details |
| :--- | :---: | :--- |
| `:extensions:netflix:test` (incl. `NetflixWaveXTest`) | **PASS** | All JVM unit tests green (SRT/VTT, cue jump, HUD, bitrate ceiling, zoom, dark lift, multi-episode sleep, VI genre aliases, media lookup, BLE shield, typed JSON backup round-trip) |
| `:patches:test` (full 5-app suite + `NetflixExtensionSyncTest`) | **PASS** | 100% pass; forbidden policy token check clean |
| `:patches:checkAndroidApi` (`AnimalSniffer` API 26) | **PASS** | `0` API 26 violations |
| `clean_room_originality_gate.py --strict` | **PASS** | `0` errors, `0` warnings, `0` collisions |
| `portfolio_quality_gate.py` | **PASS** | `0` blockers, `0` warnings, `so_16kb=1/1` |
| `bytecode_safety_gate.py` + `verify_return_hooks_audit.py` | **PASS** | `HIGH=0` |
| `provenance_attribution_gate.py --strict` | **PASS** | `modified_by=0`, `0` errors |
| `aurora_performance_gate.py` + `localization_quality_gate.py` + `support_center_gate.py` | **PASS** | `0` errors, `0` warnings |
| Morphe CLI `--validate` (`patches-1.106.0.mpp` on stock `netflix.apks`) | **PASS** | `12/12` Recommended Flagship Suites applied (`15.4s`, `0` failed) |
| `zipalign -p 4` + `apksigner sign` + `apksigner verify` | **PASS** | Output `netflix-waveX-signed.apk` (`67,618,707` B), SHA-256 `D35A306BFEAD94518603B75BDA9074FA35BE782A98D0CCE13EC3DB50B8B083C1`, test cert `8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0` |
| `dexdump -c` | **PASS** | `8 / 8` DEX verified (`0` VerifyErrors) |
| Manifest verification (`aapt dump xmltree`) | **PASS** | `NetflixSubtitlePickerActivity` registered (`exported=false`), `ACCESS_BACKGROUND_LOCATION` absent |
| Physical Device Smoke (`49d8c506`, Xiaomi 12T Pro `22081212G`, Android 15 / API 35) | **PASS** | `scripts/apk_device_smoke.py` FIFO lease passed (`en-US`, `vi-VN`), `ART verify` `Success (2.33s)`, cold launch alive (`pid=26283`, `libkxguard.so` loaded), `NetflixSettingsActivity` & `HiddenCategoriesActivity` attached live, `TOTAL PSS=206,222 KB`, `0` fatal crashes in logcat. *(Interactive in-player playback UI verification requires unlocking the device screen & logging into a paid account: `MANUAL_TEST_REQUIRED`.)* |
