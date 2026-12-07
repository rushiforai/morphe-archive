# SoundCloud X0R — Real-Device & Non-Root Verification Report (62 Patches)

## Build & Static Verification

| Metric | Value |
| :--- | :--- |
| Target App | `com.soundcloud.android` |
| Stock APKM Version | `2026.12.03-release` (`384050`) |
| Stock APKM Size / SHA-256 | `43,521,759` B / `CEFD78A60F5EF0191E0AC297AC8A99647FC49EDB2F9E1789DF434172ED85A4BC` |
| Patched Output APK | `soundcloud-2026.12.03-x0r-all61.apk` (`56,486,442` B, all 61 stock-package patches applied) |
| Patched Output SHA-256 | `31B912061B209AB541E9781BC1EE525F43FCC5C1A11B4F6BCFA29E106C4ABA31` |
| Total / Applied Patches | **`62` total (`61/61` stock-package applied, `0` failures, `0` conflicts)** |
| Critical Conflict Proof | `PerformanceSmoothUiPatch` + `StopIdleDiscoverAnimationsPatch` AND `PlayModeNotificationPatch` + `AndroidAutoHomeQueuePatch` all applied together with **0 errors** |
| APK Signature Verification (`apksigner verify`) | **PASS (`RC=0`)** |
| DEX Verification (`dexdump -c`) | **10 / 10 DEX PASS (`0` VerifyErrors)** |
| JVM Unit & Sync Tests (`:extensions:soundcloud:test`, `:patches:test`) | **100% PASS** (`SoundCloudExtensionSyncTest`: 62 patches / 61 IDs + Wave E5 AppLock backup security tests) |

## Dual-Device End-to-End Verification Matrix

Both devices were acquired and released cleanly under Dual-FIFO coordination (`scripts/device_coordinator.py` + `tools/device-coordinator/zaxor_device_coordinator.py`).

| Verification Check | Physical Android 15 `arm64-v8a` (`49d8c506`, Rooted Dev) | Clean Non-Root Android 12 (`127.0.0.1:16544`, Production) |
| :--- | :---: | :---: |
| `adb install -r` (unprivileged user install) | **PASS (`8.35s`)** | **PASS (`7.72s`)** |
| ART Verification (`cmd package compile -m verify -f`) | **PASS** | **PASS** |
| Cold Launch Alive (Liquid Glass + full hooks active) | **PASS** | **PASS** |
| `SoundCloud X0R` Settings Hub (`51/61` active, styled Orange/Slate Switches) | **PASS** | **PASS** |
| Category Filter Strip (`All / Active / Audio / UI / Sys`) & 4 Studio Profiles | **PASS** | **PASS** |
| Live Search Focus Fix (`FLAG_ALT_FOCUSABLE_IM`) & Wave B Features (`Mix Resume`, `App Lock`) | HyperOS blocks `adb input text` (visual UI PASS) | **PASS (`mix=True`, `applock=True`)** |
| Timestamp-scoped Logcat Audit (`FATAL` / `VerifyError` / `LinkageError` / `ANR`) | **0 fatals** | **0 fatals** |
| Measured Memory Footprint (`TOTAL PSS`) | `305,881 KB` | `295,138 KB` |

## Defects & Conflicts Resolved

All 2 critical patch conflicts (`SC-BUG-01`, `SC-BUG-02`), 8 runtime/UI defects (`SC-BUG-03` through `SC-BUG-10`), plus the live `SoundCloudSettingsDialog` search `EditText` IME focus fix (`FLAG_ALT_FOCUSABLE_IM`) were fixed, unit-tested, and verified end-to-end. See [`BUG_TRACKER.md`](BUG_TRACKER.md).
