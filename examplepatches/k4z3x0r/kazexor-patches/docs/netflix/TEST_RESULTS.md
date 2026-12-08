# Netflix X0R — Real-Device & Non-Root Verification Report (65 Patches — Wave B + Wave G)

## Build & Static Verification

| Metric | Value |
| :--- | :--- |
| Target App | `com.netflix.mediaclient` |
| Stock APKS Version | `9.95.0 build 3 74918` (`netflix-9.95.0-74918.apks`) |
| Stock APKS Size / SHA-256 | `63,593,567` B / `CFF08A3063AE3D018F3E393B7EE6A8D44F0BA38B5960C6BFCE6B8FFA9023B362` |
| Patched Default-10 APK | `netflix-9.95.0-74918-waveB-default10.apk` (`64,980,745` B, `10/10` applied, `0` warnings) |
| Default-10 Output SHA-256 | `33B7510C11063685F1C0A25D9D4727F676CB29A33105A5CFE709D17E481C6835` |
| Patched All-65 APK | `netflix-9.95.0-74918-waveB-all65.apk` (`66,012,937` B, `65/65` applied, `0` warnings) |
| All-65 Output SHA-256 | `6F3108CD9EE30EC084BFEDB6D7647E819A8FAC4A099A5E74D076B71AFF59217A` |
| Total / Applied Patches | **`65` total (`10` Default-ON / `55` Opt-In; `65/65` applied, `0` failures, `0` warnings)** |
| Wave B Additions (`+5` Widevine/DRM-Safe Non-Root Patches) | `Double-Back to Exit`, `Ear Health & Safe Listening Guard`, `Per-Device Audio Profiles`, `Auto-Pause on Headphone Disconnect`, `Volume-Key Long-Press Seek` |
| APK Signature Verification (`apksigner verify`) | **PASS (`RC=0` on both Default-10 and All-65)** |
| DEX Verification (`dexdump -c`) | **8 / 8 DEX PASS (`0` VerifyErrors on both APKs)** |
| AnimalSniffer API 26 (`:patches:checkAndroidApi`) | **PASS (`0` violations)** |
| JVM Unit & Sync Tests (`:extensions:netflix:test`, `:patches:test`) | **100% PASS** (`NetflixExtensionSyncTest`: 65 patches / 64 IDs + Wave B/G state-machine, non-destructive DSP, unknown-pos seek & typed JSON backup regression tests) |
| Independent Code Review (`code-reviewer`) | **APPROVE** (`0 Critical · 0 Required Changes`) |
| Independent Security Audit (`security-auditor`) | **SECURITY AUDIT PASS** (`0C / 0H / 0M / 0L`, Non-Root & Widevine/DRM Policy PASS) |

## Dual-Device End-to-End Verification Matrix (Wave G+B Merged Build)

Both devices were acquired and released cleanly under Dual-FIFO coordination (`scripts/device_coordinator.py` + `tools/device-coordinator/device_coordinator.py`).

| Verification Check | Physical Android 15 `arm64-v8a` (`49d8c506`, Xiaomi 12T Pro) | Clean Non-Root Android 12 (`127.0.0.1:16544`, `SU=NO_SU`) |
| :--- | :---: | :---: |
| `adb install -r` (non-root user install) | **PASS (`12.45s`)** | **PASS (`5.36s`)** |
| ART Verification (`cmd package compile -m verify -f`) | **PASS (`1.64s`)** | **PASS (`5.22s`)** |
| Cold Launch Alive (`libnfkill.so` + Widevine L1 intact) | **PASS (`pid=30903`)** | **PASS (`pid=8415`)** |
| `Netflix X0R` Settings Hub (`64/64` applied + styled inset Switches) | **PASS (`HUB_OPEN=True, APPLIED_64=True`)** | **PASS (`HUB_OPEN=True, APPLIED_64=True`)** |
| Wave B Interactive Studio Modals (`EarHealth`, `DeviceAudio`) | HyperOS blocks `adb input tap` (Hub UI PASS) | **PASS (`2/2 opened=True`)** |
| Wave B Hub Feature Cards (`Playback` + `Look` filter tabs) | **PASS** | **PASS (`5/5 rows verified`)** |
| Post-Torture Resume & Timestamp-Scoped Logcat Audit | **0 fatals** (`Spotify 9.2.4.2659` untouched) | **0 fatals** |
| Measured Memory Footprint (`TOTAL PSS`) | `226,331 KB` | `225,771 KB` |

## Defects Resolved in Wave A & Wave B

All 12 prior audited defects (`NF-BUG-01` through `NF-BUG-12`) plus 2 Wave B Round 1 audit remediation items (`NF-BUG-13`, `NF-BUG-14`) were fixed, unit-tested, independently re-audited (`APPROVE` + `SECURITY AUDIT PASS`), and verified end-to-end on real Android hardware and genuine Non-Root Android 12. See [`BUG_TRACKER.md`](BUG_TRACKER.md).
