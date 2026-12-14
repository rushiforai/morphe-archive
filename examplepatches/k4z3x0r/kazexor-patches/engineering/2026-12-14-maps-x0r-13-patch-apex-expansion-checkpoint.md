# Engineering Checkpoint — Google Maps X0R 13-Patch Apex Expansion Suite (2026-12-14)

- **Scope:** Added 13 brand-new 100% clean-room KazeXor Google Maps patches (expanding Maps X0R from 49 to **62 total patches**) backed by 6 clean-room Java engines (`API 26`-clean, zero hardcoded obfuscated classes/hex IDs, zero root/Xposed dependencies, strictly `isApplied`-gated Hub UI).
- **Real Test Device:** Xiaomi `22081212G` (`49d8c506`, Android 15 / SDK 35, `arm64-v8a`, KernelSU root `uid=0 context=u:r:ksu:s0`).
  - *Note (Rule 15):* Root was used only to inject/restore `zaxor_maps_prefs.xml` during automated live overlay stress testing; all 62 patches operate 100% non-root on stock Android devices.
- **Installed Package Verified:** `com.google.android.apps.maps.x0r` (`v26.49.00.1032234246`, `versionCode=1068916962`, `minSdkVersion=28`, `targetSdkVersion=37`, `apksigner verify` v2 = `true`, 59 patches applied cleanly in `19.3s`).

## 13 New KazeXor Google Maps Patches Added (`MapsApexExpansionPatches.kt`)

1. `Collapsed Search Sheet & Elevated Nav Controls` (`default = true`)
2. `Full Map POI Icons, 3D Buildings & Search Review Badges` (`default = true`)
3. `Universal Nav Vehicle Avatar & Smooth Tunnel Arrow` (`default = true`)
4. `Hybrid Dark-Menu Light-Map Theme, Freeform & Status Strip` (`default = true`)
5. `Native Media Panel Unlocker & Morphe YTM Bridge` (`default = true`)
6. `Account Sheet Trimmer, Multi-Account & Map Data Vault` (`default = true`)
7. `Manifest Permission Trimmer & Background Position Priority` (`default = false`, opt-in static Manifest trim)
8. `Device Certification Bypass & Android 9/10 Legacy Backport` (`default = false`, opt-in `minSdk=28` backport)
9. `Live Online Speed & Red-Light Cameras (OSM & Blitzer)` (`default = true`)
10. `ElevenLabs AI Navigation Voice Synthesizer` (`default = true`, BYOK local key excluded from backups via `isSensitiveKey`)
11. `C5 External Display TBT Bridge & Auto-Catcher Telemetry` (`default = true`)
12. `Android Auto Two-Wheeler, Any Travel Mode & Car Library` (`default = true`)
13. `BYD DiLink EV Navigation Card, GPS Stability & Audio` (`default = true`)

## Verification Matrix (Honest Statuses — Rule 16)

- `:extensions:maps:testDebugUnitTest` (including new `MapsApexExpansionEnginesTest`) — **PASS**
- `:patches:checkAndroidApi` (AnimalSniffer API 26) — **PASS**
- `:patches:jar` (`patches-1.137.0-dev.16.mpp`, 62 Google Maps patches indexed) — **PASS**
- `python scripts/provenance_attribution_gate.py --strict` — **PASS**
- `python scripts/bytecode_safety_gate.py` — **PASS**
- Morphe CLI patch (`59/59` applied including all 13 new patches + MicroG-RE + Manifest Trimmer + Android 9/10 Backport) — **PASS** (`19.3s`, `apksigner verify` v2 = `true`, `minSdkVersion='28'`, zero `AD_ID`/`ACTIVITY_RECOGNITION` permissions)
- Real-device cold launch (`MAPS_PID=7633`) & Aurora Hub (`MapsX0RSettingsActivity`) — **PASS** (`FATAL_COUNT=0`)
- Real-device root-seeded all-13-modules stress test (`STRESS_MAPS_PID=17460`, `STRESS_FATAL_COUNT=0`) — **PASS** (`⚡100%`, `60`, `⚡EV 100% (~420 km)`, `⚡Catch:0 • Spin:0 (100%)`, `♪ Spotify`, `⏯`, `✕` verified live in `uiautomator dump`, clean user prefs restored, `FINAL_CLEAN_PID=18050`)
- Physical BYD DiLink head unit / Android Auto two-wheeler head unit / C5 BLE hardware / ElevenLabs live API key playback — **REAL_DEVICE_TEST_REQUIRED** (unit-tested **PASS**; fallback probes verified **PASS** on `49d8c506`).
- `:patches:test` full suite — **BLOCKED** by pre-existing unrelated dirty edits in `patches/src/test/kotlin/app/zaxor/patches/messenger/MessengerExtensionSyncTest.kt` (outside Maps scope).

## Round 2 Deep Native SDK Bytecode Hook Upgrade (`maps-x0r-62patches-native-signed.apk`)
- Added `MapsPatchKernel.ensureMapsTtsSpeechBridged()` redirecting Android SDK `TextToSpeech.speak(CharSequence, int, Bundle, String)` & legacy `speak(String, int, HashMap)` directly to `MapsOnlineCameraFeedAndVoiceEngine.interceptTtsSpeak*` (live ElevenLabs AI Voice + BYD nav voice volume + instant stock TTS fallback).
- Wired `MapsExternalDisplayAndAutoProEngine.observeNavigationNotification(Notification)` directly into `MapsLiveUpdateControl.interceptNotify*` for real-time C5 Turn-by-Turn extraction from live Google Maps notifications.
- Wired `MapsUniversalMediaAndAccountEngine` Position Priority intervals & `MapsBydAutomotiveEngine.wrapLocationListener` anti-flicker filter directly into `MapsX0RRuntime.interceptRequestLocationUpdates*`.
- Wired `MapsOnlineCameraFeedAndVoiceEngine` OSM Overpass / Blitzer live camera points directly into `MapsSpeedCameraRadar.onLocationFix(...)` (`CameraNode` fusion).
- Rebuilt `.mpp`, patched `59/59` in `17.3s`, `apksigner verify` = `0`, installed on `49d8c506` (`Success`, `FINAL_NATIVE_PID=19307`, `0` crashes/VerifyErrors; AdServices measurement service cleanly blocked by Manifest Permission Trimmer).
