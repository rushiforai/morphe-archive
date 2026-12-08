# Facebook X0R (`com.facebook.katana`, `589.0.0.103.55`) — Real-Device & Static Verification Results

## 1. Static & Build Gates (100% PASS)

| Gate | Command / Tool | Outcome |
| :--- | :--- | :--- |
| Extension JUnit Suite | `.\gradlew.bat :extensions:facebook:test` | **PASS** (`8/8` tests: 23 zero-stub feature registry, feed filter exact category matching, shared Meta permission rename, link sanitizer, logger redaction for EAA/JSON/Basic/URL/Cookie, PBKDF2-100k PIN crypto, `AllowScreenshots` yielding to Recents Shield, own-UID `isOwnPackage` isolation) |
| R8 Minification & Sync | `:extensions:facebook:minifyReleaseWithR8 :syncExtension` | **PASS** (`extensions/facebook.mpe`) |
| Patch Contract & Bridge Sync | `.\gradlew.bat :patches:test` (`FacebookExtensionSyncTest` + `ExtensionBridgeVerificationTest`) | **PASS** (`24` patches = `1` base + `23` zero-stub features, zero root/overlay/Redex `LX/*`, 100% compiled `.mpe` bridge parity) |
| Android API & Bundle Build | `:patches:checkAndroidApi :patches:buildAndroid` | **PASS** (`0` API 26 violations, `patches-1.60.0.mpp`) |
| Live Patch Config A (Default-17) | `morphe-desktop-2.6.3-all.jar patch --validate` | **PASS** (`applied=16` features + base Hub, `apksigner verify` PASS, `dexdump -c` `36/36` DEX clean) |
| Live Patch Config C (All-24 Clone) | `morphe-desktop-2.6.3-all.jar patch --exclusive --validate` (all 24 patches) | **PASS** (`applied=23` features + base Hub, `com.facebook.katana.x0r`, `apksigner verify` PASS, `dexdump -c` `36/36` DEX clean) |

- **Official Source XAPK SHA-256 (`589.0.0.103.55`, `vc 707827228`, `135,270,177 B`):** `d590e91d8abf4a41f7fe5d3331f6d3eadb5757ce6b44e81187cf182c1402e200`
- **Patched Config A Default-17 APK SHA-256:** `fe670f37d4c967790ba183a024086af42330b27ce6bcc8a090a03a384eb6b205`
- **Patched Config C All-24 Clone APK SHA-256:** `767c5626ac79740de5aa77cb5508713aebe87a1fe94bad0f090cc4a3ecd4e5a6`

## 2. Real Hardware E2E Results (FIFO-Locked, 0 Fatals / 0 VerifyErrors / 0 ANRs)

| Check | Device 2: `49d8c506` Physical ARM64 Config C Clone (`com.facebook.katana.x0r`) | Device 1: `127.0.0.1:16544` Non-Root Android 12 (`x86_64`, `NO_SU`) |
| :--- | :--- | :--- |
| **Device / OS / ABI** | Physical Xiaomi 12T Pro (`22081212G`), Android 15 (SDK 35), `arm64-v8a` | `ASUS_AI2205_A`, Android 12 (SDK 32), `x86_64` (`libhoudini`), `SU=NO_SU` |
| **Stock Facebook Preserved** | **`589.0.0.100.55` 100% Untouched (Before & After)** | Clean standalone non-root install |
| **ART `cmd package compile -m verify`** | **Success** | **Success** |
| **`FacebookSettingsActivity` `exported=false`** | **Blocked (`SecurityException`)** | **Blocked (`SecurityException`)** |
| **Cold Launch (`am start -S -W`)** | **662 ms** (`WaitTime: 666 ms`, PID `6881`) | Launched via `LoginActivity` (`WaitTime: 691 ms`) |
| **Runtime Init (`FacebookX0R`)** | `applied=23, safeMode=false, pkg=com.facebook.katana.x0r` | `Translated x86+arm host detected -> skipping [MprotectCode, MprotectCodeLaterInit, InitCrashLoopMitigation]` + `applied=16, safeMode=false` |
| **Deep-Link Aurora Hub (`zaxor-facebook://settings`)** | **Direct 153 ms launch (0 ResolverActivity)** | — (ARM64-only `libdexload.so` requires real `arm64-v8a` silicon; 0 Java exceptions) |
| **Memory PSS / Frame Timing** | `271.6 MB` (`540` frames, `2.59%` jank, **p90 `6ms`**, p99 `40ms`) | — |
| **Warm Restart Stability** | **PASS** (PID `9116`) | — |
| **Java Fatals / VerifyErrors / ANRs** | **0** | **0** |

## 3. Independent Audit Sign-Off

- **Independent `security-auditor` (`0b95ba0b`):** All `0C / 5H / 4M / 2L` findings resolved and unit/E2E verified (fail-closed UID-scoped `isOwnPackage`, non-`BROWSABLE` single-target deep link, `Settings.Global.BOOT_COUNT` cross-reboot lockout + `1000dp` opaque cover + Back trap + A11y sibling hide + async PBKDF2 + `char[]` zeroing + API 30+ `BIOMETRIC_STRONG` + `onStop()` dismissal, `FacebookLogger` `Authorization:`/`Cookie:`/`EAA*`/JSON/URL redaction, `EXTRA_IS_SENSITIVE` clipboard, 64 KB / 128-key JSON backup cap, `SecureDirectoryStream` cache cleaner, root-only empty-backstack `interceptBackPress`).
- **Independent `code-reviewer` (`912fad8c`):** All `5C / 5H / 3M / 5L` findings resolved and verified (honest narrowing from 40 to **24 100%-real zero-stub fail-fast patches**, full `Lapp/zaxor/` exclusion, 1-for-1 `setLayoutParamsFlags` `IPUT` replacement, branch-safe `replaceInstruction`+`addInstruction` on `SanitizeSharingLinks` & `TranslatedStart`, register-liveness-checked `invoke-static/range` `BrowserLite` hooks, real `Window.setColorMode`/`setDesiredHdrHeadroom` HDR rewrite, FBNS `fbnsSignersOf`, relative component expansion + `clone_package` build default in `Clone`, cached `getTypeName()` reflection & lazy `needsFeedUnitInspection()`).
