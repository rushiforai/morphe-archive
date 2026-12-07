# Netflix X0R — Real-Device & Non-Root Verification Report (60 Patches)

## Build & Static Verification

| Metric | Value |
| :--- | :--- |
| Target App | `com.netflix.mediaclient` |
| Stock APKS Version | `9.95.0 build 3 74918` (`netflix-9.95.0-74918.apks`) |
| Stock APKS Size / SHA-256 | `63,593,567` B / `CFF08A3063AE3D018F3E393B7EE6A8D44F0BA38B5960C6BFCE6B8FFA9023B362` |
| Patched Output APK | `netflix-9.95.0-74918-x0r-all60.apk` (`65,980,169` B) |
| Patched Output SHA-256 | `0AB5669B95C09E9E19C01B9660965780E3454E22687A036D8F7193CB7F5EAC9F` |
| Applied Patches | **`60 / 60`** (`0` failures, `0` warnings) |
| APK Signature Verification (`apksigner verify`) | **PASS (`RC=0`)** |
| DEX Verification (`dexdump -c`) | **8 / 8 DEX PASS (`0` VerifyErrors)** |
| JVM Unit & Sync Tests (`:extensions:netflix:test`, `:patches:test`) | **100% PASS** (`NetflixExtensionSyncTest`: 60 patches / 59 IDs + Wave E5 AppLock backup security tests) |

## Dual-Device End-to-End Verification Matrix

Both devices were acquired and released cleanly under Dual-FIFO coordination (`scripts/device_coordinator.py` + `tools/device-coordinator/zaxor_device_coordinator.py`).

| Verification Check | Physical Android 15 `arm64-v8a` (`49d8c506`, Rooted Dev) | Clean Non-Root Android 12 (`127.0.0.1:16544`, Production) |
| :--- | :---: | :---: |
| `adb install -r` (non-root user install) | **PASS (`8.22s`)** | **PASS (`3.38s`)** |
| ART Verification (`cmd package compile -m verify -f`) | **PASS** | **PASS** |
| Cold Launch Alive (`libnfkill.so` + Widevine L1 intact) | **PASS** | **PASS** |
| Dynamic Launcher Shortcuts (`NF-BUG-01` `onCreate` ordering fix) | **PASS** | **PASS** |
| `Netflix X0R` Settings Hub (`59/59` applied + styled Switches) | **PASS** | **PASS** |
| Category Filter (`Privacy`) + Live Search (`App Lock` & `Touch Lock`) | HyperOS blocks `adb input text` (Hub UI PASS) | **PASS (`AppLock=True`, `TouchLock=True`)** |
| `HiddenCategoriesActivity` (`★ Favorites` + Popular Genre chips) | **PASS** | **PASS** |
| Timestamp-scoped Logcat Audit (`FATAL` / `VerifyError` / `LinkageError` / `ANR`) | **0 fatals** | **0 fatals** |
| Measured Memory Footprint (`TOTAL PSS`) | `229,588 KB` | `246,100 KB` |

## Defects Resolved in Wave A

All 10 audited defects (`NF-BUG-01` through `NF-BUG-10`) plus Visual QA `Switch` contrast fix (`makeStyledSwitch` Netflix Red `#E50914` / Dark Slate `#3D3D44` track + white thumb) were fixed, unit-tested, rebuilt, and verified on real Android hardware and genuine Non-Root Android 12. See [`BUG_TRACKER.md`](BUG_TRACKER.md).
