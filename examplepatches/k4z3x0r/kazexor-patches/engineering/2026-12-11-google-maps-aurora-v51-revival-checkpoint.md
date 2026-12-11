# Engineering Checkpoint — 5-App Clean-Room Distilled Essence (`90` Flagship Suites · `modified_by = 0` · Zero Dead Markers)

- **Date:** `2026-12-11`
- **Branch:** `dev`
- **Portfolio Shape (`5` Apps · `90` Curated Clean-Room Flagship Suites):** `Zalo 20 · Google Photos 19 · Google Maps 19 · Locket Widget 18 · Netflix 14` (`0 / 90` external patch-name collisions, **`modified_by = 0` across all `920` source files**, **`0` dead `ZaxorMapsPrefs` markers**).

## 1. Phase 0 — Zero `modified_by` & Zero Dead Leftovers Lock
1. **Clean-Room VietMap Widget Rewrite:** Rewrote [`MapsVietmapWidget.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsVietmapWidget.java) and [`MapsVietmapWidgetReader.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsVietmapWidgetReader.java) cleanly against Android's public `AppWidgetHost` SDK — bringing `provenance_attribution_gate.py --strict` to **`modified_by = 0`** across the entire 5-app repository.
2. **Dead Flag & Legacy Reference Purge:** Removed all **23 dead `*Patched()` markers** and orphaned `KEY_*` constants from [`ZaxorMapsPrefs.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/ZaxorMapsPrefs.java), pruned unused legacy methods in [`MapsMapUiTweaks.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsMapUiTweaks.java), removed stale `Lorg/ungoogled/...` reference in [`ExtensionBridgeVerificationTest.kt`](../patches/src/test/kotlin/app/zaxor/patches/ExtensionBridgeVerificationTest.kt), and locked a permanent `deadMarkers.isEmpty()` regression guard in [`MapsExtensionSyncTest.kt`](../patches/src/test/kotlin/app/zaxor/patches/maps/MapsExtensionSyncTest.kt).
3. **Maps Documentation Sync:** Synchronized all 8 files in `docs/maps/` and [`docs/FEATURE_GAP_MATRIX.json`](../docs/FEATURE_GAP_MATRIX.json) with the exact 19 Clean-Room Google Maps Flagship Suites.

## 2. Phase 1 — Distilled Google Maps Tier-1 Clean-Room Essence (`16 -> 19` Suites)
1. **Suite #17 — `Local Saved Places Vault, Home/Work & Diacritic Search` ([`MapsLocalPlacesVault.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsLocalPlacesVault.java)):** On-device private JSON Saved Places store (`Home`/`Work`/`Favorites`/`WantToGo`/`Custom`, strictly PII-excluded from backups), 1-tap Home & Work instant `geo:` route launch, Vietnamese diacritic-insensitive instant search (`Normalizer.Form.NFD` + `đ/Đ -> d`), XXE-free bounded KML/GPX/GeoJSON/Google Takeout importer + KML export, and opt-in Local Visit Timeline with GPX export.
2. **Suite #18 — `Offline Speed Camera Radar, ALPR & Multi-Alert Chime` ([`MapsSpeedCameraRadar.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsSpeedCameraRadar.java)):** Offline OSM/CSV/GPX camera dataset engine (up to 10,000 nodes), spherical forward azimuth + `±45°` travel-cone filtering preventing opposite-lane false triggers, Waze-style speeding & camera approach chime with cooldown hysteresis, and opt-in `app.zaxor.maps.ROAD_ALERT` companion broadcast receiver.
3. **Suite #19 — `OLED Driving Power-Saver, Media Strip & Region/Proxy Lab` ([`MapsOledPowerSaverActivity.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsOledPowerSaverActivity.java), [`MapsFloatingMediaStrip.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsFloatingMediaStrip.java), [`MapsRegionAndProxy.java`](../extensions/maps/src/main/java/app/zaxor/extension/maps/MapsRegionAndProxy.java)):** 1-tap minimal `#000000` true-black OLED driving cockpit, zero-permission Now-Playing media strip, live ISO-2 Map Region/Locale override, per-app Java HTTP/SOCKS5 `ProxySelector` with loopback bypass, and optional Android Auto template-only head-unit mode.
4. **In-Suite Option Upgrades (Zero Extra Bloat Suites):** Added `Original MicroG ROM` variant option to `Maps X0R GmsCore / MicroG-RE Compatibility Bridge`, `Strict Non-Account Permission Strip` option to `Update Prompt Guard, Play Installer Spoof & Telemetry Hygiene`, and `System TTS Engine` toggle to `Navigation Window, PiP, Live-Update & Audio/TTS Pro`.

## 3. Phase 2 — Distilled Google Photos Tier-1 Essence (`19` Suites, Zero Extra Bloat)
- Verified that **Zalo** (Persistent Voice Speed + Clean-Room Recalled Message Vault), **Locket Widget** (`LocketNowPlayingSync`), and **Netflix** (`NetflixAudioDsp` Night-Mode DRC + Binge Guard + Watchlist Notes) ALREADY carry 100% of their valid non-Rule-35 essence.
- Upgraded **Google Photos** existing suites with 4 distilled Clean-Room everyday gems (all `isApplied`-gated, default OFF):
  1. **Headphone Disconnect Auto-Pause** (`ACTION_AUDIO_BECOMING_NOISY`, API 33+ `RECEIVER_NOT_EXPORTED`) in [`PhotosVideoPlaybackController.java`](../extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosVideoPlaybackController.java).
  2. **Session-Local Video Loudness Normalizer** (`LoudnessEnhancer`, `+0..+800 mB`) in [`PhotosVideoPlaybackController.java`](../extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosVideoPlaybackController.java).
  3. **Viewer Orientation Lock** (`Auto / Portrait / Landscape / Sensor Landscape`, auto-restore on exit) in [`PhotosWindowController.java`](../extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWindowController.java).
  4. **Hardware Grayscale Monochrome Viewing Mode** (`ColorMatrix` saturation=0 layer) in [`PhotosWindowController.java`](../extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWindowController.java).

## 4. Empirical Verification Matrix (Rule 17 Honest Statuses)
| Check / Gate | Status | Observed Evidence |
| :--- | :---: | :--- |
| Full 5-App Gradle Build, Unit Tests, `AnimalSniffer` API 26 & `:patches:generatePatchesList` | **PASS** | `BUILD SUCCESSFUL in 35s` (`264` tasks, `139/139` `:patches:test`, `MapsDistilledEssenceTest` + `PhotosDistilledEssenceTest` green, `0` API 26 violations) |
| `provenance_attribution_gate.py --root . --strict` | **PASS** | `status=PASS sources=920 modified_by=0 patches=90 errors=0 warnings=0` |
| `portfolio_quality_gate.py --root . --strict-warnings` | **PASS** | `status=PASS prod_files=925 secret_files=1485 so_16kb=1/1 blockers=0 warnings=0` |
| `feature_gap_gate.py --root . --strict` + all other Python CI gates & unit tests | **PASS** | `11/11` gates green (`0` blockers, `0` warnings) |
| Morphe CLI `--validate` & Physical Device Smoke (`com.google.android.apps.maps` / `com.google.android.apps.photos`) | **NOT_RUN** | No stock APKs on workspace disk and no ADB device attached in this session |
