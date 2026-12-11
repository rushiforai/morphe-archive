# Phase 4 Clean-Room Cross-App Architecture & Kernel Unification Checkpoint

- **Date:** 2026-12-10
- **Branch:** `dev` (built on top of Phase 3 commit `87d537c1`; `main` untouched per `AGENTS.md` Rules 25–26)
- **Scope:** Cross-app lock-free reflection & predictive-back runtime unification (`shared-ui`), clean-room ELF64 executable-segment scanner (`AArch64ElfScanner`), unified Zalo ACK protocol engine (`ZaloAckPacketPolicy`), declarative Locket DEX/HBC policy kernel (`LocketPolicyKernel`) with zero obfuscated `imagemarker` class hardcoding, and declarative DEX kernel unification across Google Photos and Netflix.

## 1. Architectural Upgrades Landed

### 1.1 Cross-App `shared-ui` Runtime Foundation
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraReflectCache.java`** (+ `AuroraReflectCacheTest.java`): Lock-free `ConcurrentHashMap` reflection handle cache with immutable negative-lookup sentinels (`ABSENT`) and private/package-private `setAccessible(true)` hardening across `findClass`, `findField`, `findPublicField`, `findMethod`, `findPublicMethod`, `findConstructor`, `readField`, `writeField`, `invoke`, `invokeStatic`, and `newInstance`.
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraBackGuard.java`** (+ `AuroraBackGuardTest.java`): Unified AndroidX `FragmentManager` / `OnBackPressedDispatcher` probe and Android 13+ (API 33+) `OnBackInvokedCallback` reflective proxy registration/unregistration.
- **Cross-App Adoption (4/4 Extensions):**
  - **Zalo:** Refactored `ZaloReflectCache` as a thin facade over `AuroraReflectCache` and wired `ZaloEnv.collectNativeFlow` onto cached lookups.
  - **Locket Widget:** Wired `LocketCameraHardwarePro` (eliminating 25 hot-path reflection calls in live sensor telemetry, zoom, torch, and AE/AF lock) and unified `LocketAppLock` + `LocketPanicShield` onto `AuroraBackGuard`.
  - **Netflix:** Unified `NetflixAppLock` + `NetflixDoubleBackExit` onto `AuroraBackGuard` and wired `NetflixRuntime` reflection helpers onto `AuroraReflectCache`.
  - **Google Photos:** Unified `PhotosWindowController` + `PhotosAppLock` onto `AuroraBackGuard` and `AuroraReflectCache`.

### 1.2 Zalo Clean-Room Kernel & Protocol Engine Upgrades
- **`patches/src/main/kotlin/app/zaxor/patches/shared/AArch64ElfScanner.kt`** (+ `AArch64ElfScannerTest.kt`): Clean-room ELF64 `PT_LOAD` (`PF_X`) executable-segment parser and AArch64 instruction decoder — restricts `NativeSignaturePatch` scanning strictly to executable code segments so `.rodata`/`.data` cannot false-match.
- **`extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloAckPacketPolicy.java`** (+ `ZaloAckPacketPolicyTest.java`) + **`ZaloSharedAnchors.ZaloAckPacketAnchor`**: Unified `HideReadReceiptsPatch` and `HideDeliveryReceiptsPatch` onto one canonical `RequestPacket` anchor and a unit-tested Java protocol classifier.
- **`ZaloSharedAnchors.ZaloMessagesBoxAnchor`**: Consolidated duplicated 6-param `BizBox`/`MediaBox` builder anchors across `HideBusinessBoxPatch` and `HideMediaBoxPatch` while preserving file-local `isParamRegisterClobbered` safety guards.
- **Expanded `ZaloPolicyKernel`** (`bindSingleIntFilter`, `bindFloatOverrideEntry`, `bindBooleanOverrideEntry`, `bindVoidEarlyReturnAt`, `redirectStaticObjectFieldReads`, `zeroStaticIntConfigReaders`) and migrated `RemoveBackupMediaLimitPatch` (fixing high-register `v16+` support), `EnableStrangerNotificationsPatch`, `FilterPromoNotificationsPatch` (unique indexed Smali labels), `KeepExpiredMediaPatch`, `DisableChatEffectsPatch`, `RestoreGoogleDriveBackupPatch`, `ForceHighestVideoQualityPatch`, and `ShareHiddenStickerPacksPatch`; cleaned legacy comment in `PasscodeRelockGracePatch`.

### 1.3 Locket Widget Clean-Room `LocketPolicyKernel`
- **`patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketPolicyKernel.kt`** (+ `LocketPolicyKernelTest.kt`): Centralized declarative Hermes HBC v96 + DEX policy bindings (`bindHermesPolicy`, `bindHermesOptionPolicy`, `bindHermesWithDexVoidGuard`, `bindViewfinderSurfacePolicy`, `bindZeroedBooleanParameterGuard`, `resolveSingleArrayGetterByAnchor`).
- Eliminated hardcoded obfuscated class `Lcom/jimmydaddy/imagemarker/a;` in `RemoveShareWatermarksPatch` via structural package-prefix + string anchor discovery.
- Migrated 11 Locket patches (`RemoveAdsPatch`, `BypassForcedUpdatesPatch`, `GhostModePatch`, `FasterCameraShutterPatch`, `CapCameraPhotoResolutionPatch`, `CameraBrightnessBoostPatch`, `ExtraCaptionPresetsPatch`, `UnlockQrCodePatch`, `UnsendDeletePatch`, `ForceSilentShutterPatch`, `RemoveShareWatermarksPatch`) onto `LocketPolicyKernel` and extended `ExtensionSyncTest` to validate both direct and kernel registrations 1-to-1 (`130` features / `161` options).

### 1.4 Google Photos & Netflix Declarative Kernel Unification
- **Google Photos:** Extended `PhotosPatchKernel` (`bindStaticCallFirstArgObserver`, `bindActivityBackPressGuard`) and migrated `PhotosPrivacyAndSecurityPatches` (`photosSanitizeSharedLinksPatch`, `photosDoubleBackExitPatch`).
- **Netflix:** Extended `NetflixPolicyBinder` (`bindInstanceVoidEntryGuard`, `bindStringReturnFilter`, `bindCalleeBooleanResultFilter`) and migrated `SanitizeShareLinksPatch`, `HideRatingPromptPatch`, and `BlockUmaPopupsPatch`. Preserved honest GPL-3.0 attribution for the prebuilt 16 KB ELF-aligned `libnfkill.so` binary (`Android NDK` not present locally; never replaced unverified).

## 2. Empirical Verification Matrix (Rule 17 Honest Statuses)

| Check / Gate | Status | Evidence |
| :--- | :---: | :--- |
| Fresh non-cached Gradle unit tests (`:patches:test` + all 4 `:extensions:*:testDebugUnitTest --rerun-tasks`) | **PASS** | `BUILD SUCCESSFUL in 1m 34s` (`203/203` executed, `0` failures, `0` main Kotlin compiler warnings) |
| Full Gradle build, Android extension packaging & `AnimalSniffer` API 26 (`:patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`) | **PASS** | `BUILD SUCCESSFUL` (`0` API 26 violations) |
| `scripts/portfolio_quality_gate.py --strict-warnings` | **PASS** | `prod_files=812 secret_files=1332 so_16kb=1/1 blockers=0 warnings=0` |
| `scripts/provenance_attribution_gate.py --strict` | **PASS** | `sources=808 modified_by=0 errors=0 warnings=0` |
| `scripts/verify_return_hooks_audit.py --strict` | **PASS** | `Scanned 402 Kotlin patch files: 0 unguarded HIGH-risk, 12 guarded SAFE` |
| `scripts/feature_gap_gate.py --strict` | **PASS** | `apps=4 candidates=244 blockers=0 warnings=0` |
| `scripts/localization_quality_gate.py --strict` & `translation_review_gate.py` | **PASS** | `248 offline locales (17 RTL) x 204 keys = 50,592 verified strings; errors=0 warnings=0` |
| `scripts/support_center_gate.py --strict` | **PASS** | `4/4 apps verified; errors=0 warnings=0` |
| `scripts/aurora_performance_gate.py` & `audit_overlays.py` | **PASS** | All budgets PASS; `zalo=True modules=4 risky=0` |
| Python script unit tests (`unittest discover -s scripts`) & `node --check` | **PASS** | `36/36` tests OK; `upstream_version_watch.mjs` exit 0 |
| Morphe CLI `list-versions` (`morphe-desktop-2.6.3-all.jar`) | **PASS** | Verified exact 4 packages (`com.zing.zalo`, `com.locket.Locket`, `com.netflix.mediaclient`, `com.google.android.apps.photos`), `0` leaked apps |
| Morphe CLI `patch --validate` against live stock APKs | **NOT_RUN** | Authorized stock APKs not stored on disk after workspace cleanup |
| Physical Android device smoke / ARM64 runtime verification | **REAL_DEVICE_TEST_REQUIRED** | No connected ADB test device in this session |
