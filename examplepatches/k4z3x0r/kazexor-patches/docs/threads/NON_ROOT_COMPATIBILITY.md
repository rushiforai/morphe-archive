# Non-Root Production Compatibility Guarantee — Threads X0R (`com.instagram.barcelona`)

Every single one of the **69** patches in **Threads X0R** is engineered from the ground up to run **100% inside the standard Android application sandbox** with **zero root dependency**.

## 1. Strict Non-Root Runtime Invariants

| Requirement | Enforcement Mechanism | Status |
| :--- | :--- | :---: |
| Zero `su` / Magisk / KernelSU / Zygisk / Xposed / LSPosed calls | Static extension audit (`ThreadsExtensionSyncTest` + `portfolio_quality_gate.py`) across `extensions/threads/src/main/java` — zero root binaries or Xposed hooks | Verified |
| Zero ADB-only runtime commands | All 69 patches run solely via Android public SDK / bytecode hooks inside the APK process | Verified |
| Standard Android API Compatibility | Compiled with `minSdk 28` and verified by Gradle `:patches:checkAndroidApi` (AnimalSniffer API 26, `0` violations) | Verified |
| Non-Root Storage & Downloads | Uses scoped storage (`MediaStore` / `Download` / SAF `ACTION_CREATE_DOCUMENT` & `ACTION_OPEN_DOCUMENT`) for photo/video saves, `.ttf`/`.otf` fonts, JSON backups, and diagnostics | Verified |
| Non-Root Biometric & PIN Security | Uses Android's standard `BiometricPrompt` (API 28+) and local salted SHA-256 PIN stored in app-private `SharedPreferences` (excluded from backups/exports) | Verified |
| Non-Root Re-Signed APK Stability | `Restore screens on re-signed builds` fixes Meta signature-checked screens on user-signed APKs without root signature spoofing | Verified |
| Side-by-Side Coexistence Without Root | `Change package name` rewrites package ID, authorities, and Meta shared permissions so `com.instagram.barcelona.zaxor` installs cleanly alongside official Meta-signed `com.instagram.barcelona` on stock Android 12–17 | Verified |
| Safe Media Cache Cleanup | `MediaCacheCleaner` deletes only app-owned `Context.getCacheDir()` / `getExternalCacheDir()` files — never touches user login sessions, databases, or preferences | Verified |

## 2. Genuine Non-Root Device Verification Policy
- Primary validation runs on genuine unrooted devices (`which su` absent, `uid=2000(shell)`, standard `adb install -r -g`).
- On physical phones where the user already has `com.instagram.barcelona` installed, testing uses strictly the side-by-side package `com.instagram.barcelona.zaxor` and asserts `dumpsys package com.instagram.barcelona` is byte-for-byte identical before and after testing.
- See [TEST_RESULTS.md](TEST_RESULTS.md) for exact SHA-256 checksums, `dexdump`/`d8`/`dex2oat` results, UI hierarchy assertions, and Logcat zero-crash records.
