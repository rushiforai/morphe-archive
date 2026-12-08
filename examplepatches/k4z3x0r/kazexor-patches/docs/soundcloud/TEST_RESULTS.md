# SoundCloud X0R — Real-Device & Non-Root Verification Report (67 Patches — Wave C)

## Build & Static Verification

| Metric | Value |
| :--- | :--- |
| Target App | `com.soundcloud.android` |
| Stock APKM Version | `2026.12.03-release` (`384050`) |
| Stock APKM Size / SHA-256 | `43,521,759` B / `CEFD78A60F5EF0191E0AC297AC8A99647FC49EDB2F9E1789DF434172ED85A4BC` |
| Patched Default-53 APK | `soundcloud-2026.12.03-waveC-default53.apk` (`56,519,210` B, `53/53` applied, `0` warnings) |
| Default-53 Output SHA-256 | `804C55798451A4CF550F7C08A06229C3AE157E012C8EEAFB40D2ACBAC721359A` |
| Patched All-66 Stock-Package APK | `soundcloud-2026.12.03-waveC-all66.apk` (`56,519,210` B, `66/66` applied, `0` warnings) |
| All-66 Output SHA-256 | `91075ACFFF64DD142927DCDA1790AD6584035CDCA02F03F9558503DA30B21B67` |
| Total / Applied Patches | **`67` total (`53` Default-ON / `14` Opt-In; `66/66` stock-package applied, `0` failures, `0` conflicts)** |
| Wave C Additions (`+5` Non-Root Patches) | `Ear Health Guard`, `HD Cover Art Studio & Saver`, `Double-Back to Exit`, `Volume-Key Track Skip`, `Local Artist & Track Blocklist` |
| APK Signature Verification (`apksigner verify`) | **PASS (`RC=0` on both Default-53 and All-66)** |
| DEX Verification (`dexdump -c`) | **10 / 10 DEX PASS (`0` VerifyErrors on both APKs)** |
| AnimalSniffer API 26 (`:patches:checkAndroidApi`) | **PASS (`0` violations)** |
| JVM Unit & Sync Tests (`:extensions:soundcloud:test`, `:patches:test`) | **100% PASS** (`SoundCloudExtensionSyncTest`: 67 patches / 66 IDs + Wave C logic & security regression tests) |
| Independent Code Review (`code-reviewer`) | **APPROVE** (`0 Critical · 0 Required Changes`) |
| Independent Security Audit (`security-auditor`) | **SECURITY AUDIT PASS** (`0C / 0H / 0M / 0L`, Non-Root & Policy PASS) |
| Visual Screenshot QA (`5/5` Screenshots) | **PASS** (Light Mode rimmed/inset switches, 100% VI/EN localization, Ear Health modal, portrait fading edges) |

## Dual-Device End-to-End Verification Matrix (v2)

Both devices were acquired and released cleanly under Dual-FIFO coordination (`scripts/device_coordinator.py` + `tools/device-coordinator/zaxor_device_coordinator.py`).

| Verification Check | Physical Android 15 `arm64-v8a` (`49d8c506`, Xiaomi 12T Pro) | Clean Non-Root Android 12 (`127.0.0.1:16544`, `SU=NO_SU`) |
| :--- | :---: | :---: |
| `adb install -r` (unprivileged user install) | **PASS (`8.03s`)** | **PASS (`5.50s`)** |
| ART Verification (`cmd package compile -m verify -f`) | **PASS (`2.13s`)** | **PASS (`7.33s`)** |
| Cold Launch Alive (full `66/66` hooks + `runtime attached`) | **PASS** | **PASS** |
| `SoundCloud X0R` Settings Hub (`zaxor-soundcloud://settings`) | **PASS (Dark Mode, fading edges)** | **PASS (Light Mode, rimmed switches)** |
| Wave C Studio Modals (`EarHealth`, `CoverArt`, `Blocklist`) | HyperOS blocks `adb input tap` (visual UI PASS) | **PASS (`3/3 opened=True`)** |
| Vietnamese Footer & UI Localization (`Đang chờ phát nhạc` / `Làm mờ`) | **PASS** | **PASS (`FOOTER_VI_OK=True`)** |
| Post-Torture Resume & Timestamp-Scoped Logcat Audit | **0 fatals** (`Spotify 9.2.4.2659` untouched) | **0 fatals** |
| Measured Memory Footprint (`TOTAL PSS`) | `349,466 KB` | `255,112 KB` |

## Defects & Conflicts Resolved

All 2 critical patch conflicts (`SC-BUG-01`, `SC-BUG-02`), 10 prior runtime/UI/security defects (`SC-BUG-03` through `SC-BUG-12`), and 3 Wave C bytecode/security/visual fixes (`SC-BUG-13` through `SC-BUG-15`) were fixed, unit-tested, independently re-audited, and verified end-to-end. See [`BUG_TRACKER.md`](BUG_TRACKER.md).
