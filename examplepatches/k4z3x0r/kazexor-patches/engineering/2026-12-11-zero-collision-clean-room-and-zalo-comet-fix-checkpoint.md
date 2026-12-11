# Engineering Checkpoint — Zero Patch-Name Collision Clean-Room Upgrade & Zalo `ChatAvatarCometPatch` Fix

- **Date:** `2026-12-11`
- **Branch:** `dev` (based on `bc9b70e6`; `main` untouched per `AGENTS.md` Rules 25–26)
- **Scope:**
  1. Fix live Zalo `26.12.01` patching crash in `ChatAvatarCometPatch.kt` (`Unexpected Canvas.restore() register layout in ChatRow.onDraw (canvas=v2)`).
  2. Re-architect overlapping patches across **Locket Widget**, **Zalo**, **Netflix**, and **Google Photos** onto KazeXor's clean-room declarative kernels and lock-free `AuroraReflectCache`.
  3. Eliminate **100%** of exact patch-name collisions (`121` renames: `115` same-app + `6` cross-app generic names → **`0 / 378`** exact collisions against all 332 community repositories tracked in `docs/FEATURE_GAP_MATRIX.json`) with permanent CI regression testing.

## 1. Live Zalo `26.12.01` Bug Fix (`ChatAvatarCometPatch` + High-Register Hardening)

- **Root Cause:** In Zalo `26.12.01` (reported on Android 17 API 37, Samsung `SM-S916B`, 132 patches selected), `ChatAvatarCometPatch.kt` replaced `Canvas.restore()` with `invoke-static {p0, v$canvasReg}, ...` and enforced `registerCount <= 16 && !isParamRegisterClobbered(drawRow, 0)`, which fails whenever `ChatRow.onDraw(Canvas)` exceeds 16 registers or D8 reuses `p0` later in the method body.
- **Clean-Room Fix:**
  - [`patches/src/main/kotlin/app/zaxor/patches/zalo/ChatAvatarCometPatch.kt`](../patches/src/main/kotlin/app/zaxor/patches/zalo/ChatAvatarCometPatch.kt) & [`extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ChatAvatarComet.java`](../extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ChatAvatarComet.java):
    - Replaced `Canvas.restore()` (supporting both `FiveRegisterInstruction` and `RegisterRangeInstruction`) with 1-arg `invoke-static/range {v$canvasReg .. v$canvasReg}, ChatAvatarComet->drawActiveRowAvatarAndRestore(Canvas)V`, and captured `this` (`p0`) at entry index `0` via `invoke-static/range {p0 .. p0}, ChatAvatarComet->beginRowDraw(View)V` using a leak-free `ThreadLocal<WeakReference<View>>`. Removes `registerCount <= 16` and `p0`-clobber failures completely.
    - Upgraded `NormalMsgModuleView` (`setMAvatar`) hook to handle both `FiveRegisterInstruction` and `RegisterRangeInstruction`.
    - Upgraded `avatarModule.draw(Canvas)` hook to zero-scratch `invoke-static/range {p0 .. p1}` (with entry-capture fallback `beginListAvatarDraw`/`drawActiveListAvatar`) reading cached `l`/`m` bounds via `ZaloReflectCache.findField`.
  - Also hardened `VoiceNoteToolsPatch.kt` + `VoiceNoteTools.java` (`beginVoiceStart` + `onActiveVoicePlayerStart`), `InstantDeleteEffectPatch.kt` (`invoke-static/range {p2 .. p2}` up to `registerCount <= 255`), and `ConversationContextMenuHook.kt` (`invoke-static/range {p0 .. p0}` up to `registerCount in 2..255`).
  - Added [`extensions/zalo/src/test/java/app/zaxor/extension/zalo/ui/ChatAvatarCometTest.java`](../extensions/zalo/src/test/java/app/zaxor/extension/zalo/ui/ChatAvatarCometTest.java).

## 2. Clean-Room Architectural Upgrades (All 4 Portfolio Apps)

- **Locket Widget (`com.locket.Locket`, 132 patches):**
  - Expanded [`LocketPolicyKernel.kt`](../patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketPolicyKernel.kt) with `bindFeaturePolicy`, `bindFeatureOptionsPolicy`, and `bindHermesMultiOptionPolicy`; migrated all **55** remaining feature-bearing overlapping Locket `.kt` patches onto `LocketPolicyKernel` (`66/132` Locket patches unified onto `LocketPolicyKernel`, `100%` of overlapping feature patches).
  - Migrated all **10** Locket Java runtime classes (`LocketBackdropTheme`, `LocketCacheManager`, `LocketChatExporter`, `LocketJsChannel`, `LocketNotificationPrivacy`, `LocketOverlayFallback`, `LocketPhotoProcessor`, `LocketUsernameLookup`, `LocketVideoHelper`, `LocketWidgetController`) onto KazeXor's shared lock-free `AuroraReflectCache` → **`0` raw uncached reflection calls** across `extensions/locket`.
- **Netflix (`com.netflix.mediaclient`, 71 patches):**
  - Migrated all **4** remaining Netflix Java runtime classes (`NetflixAutoSkipper`, `NetflixPlayerToolbox`, `NetflixRuntime`, `NetflixSettings`) onto `AuroraReflectCache` → **`0` raw uncached reflection calls** across `extensions/netflix` (all overlapping `.kt` patches already on `NetflixPolicyBinder` + clean-room `libkxguard.so`).
- **Zalo (`com.zing.zalo`, 141 patches):**
  - Migrated **11** hot overlapping Zalo runtime classes (`ChatAvatarComet`, `VoiceNoteTools`, `ChatTextColor`, `RecordingSender`, `ZaloVideoSave`, `DriveTokenRecovery`, `ReactionControls`, `GroupCallRecorder`, `SearchRecentContactsGrid`, `ChatFocusReader`, `ChatExporter`, `BiometricLock`) onto `ZaloReflectCache` (`AuroraReflectCache`), eliminating **44** raw reflection sites (`103 -> 59`).
  - Upgraded [`PatchTest.java`](../extensions/zalo/src/test/java/app/zaxor/extension/zalo/buglog/PatchTest.java) to verify 1-to-1 sync across all 141 named patches, `BugLogRegistry.PatchId`, `registerApplied(PatchId.*)`, and `Patch.values()` while decoupling stable internal BugLog IDs from Morphe display names.
- **Google Photos (`com.google.android.apps.photos`, 34 patches):**
  - Verified **`0` raw reflection calls**, clean-room `PhotosPatchKernel` + `PhotosDeviceProfileEngine` + `PhotosTimelineSqlRewriter`.

## 3. Zero Exact Patch-Name Collisions (`121 -> 0` Global Collisions)

- Renamed all **115** same-app exact-name overlaps (`67` Locket, `40` Zalo, `5` Netflix, `3` Google Photos) plus **6** cross-app generic names (`Settings menu`, `Disable haptic feedback`, `AMOLED dark theme`, `Notification privacy shield`) to distinctive KazeXor names.
- Synchronized all 36 Locket Kotlin tests, `patches-list.json`, `PATCHES.md`, `README.md`, `docs/FEATURE_GAP_MATRIX.json`, `docs/FEATURE_GAP_REPORT.md`, and `docs/PROVENANCE.md`.
- Added permanent JUnit 5 regression guard [`patches/src/test/kotlin/app/zaxor/patches/PatchNameOriginalityTest.kt`](../patches/src/test/kotlin/app/zaxor/patches/PatchNameOriginalityTest.kt) asserting:
  - `0 / 378` exact patch-name collisions (case-insensitive) against all external candidate names in `docs/FEATURE_GAP_MATRIX.json`
  - `0` intra-app duplicate names
  - `0` raw uncached reflection calls across `extensions/locket`, `extensions/netflix`, and `extensions/photos`
  - High-register / D8-clobber safety in `ChatAvatarCometPatch.kt`

## 4. Empirical Verification Matrix (Rule 17 Honest Statuses)

| Check / Gate | Status | Evidence |
| :--- | :---: | :--- |
| Full Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`) | **PASS** | `BUILD SUCCESSFUL in 1m 9s` (`210` tasks), `0` main Kotlin compiler warnings, AnimalSniffer API 26 PASS, `ExtensionBridgeVerificationTest` PASS, `PatchNameOriginalityTest` PASS, `ChatAvatarCometTest` PASS, `PatchTest` PASS |
| `scripts/provenance_attribution_gate.py --strict` | **PASS** | `sources=801 modified_by=0 patches=378 errors=0 warnings=0` |
| `scripts/portfolio_quality_gate.py --strict-warnings` | **PASS** | `prod_files=805 secret_files=1331 so_16kb=1/1 blockers=0 warnings=0` |
| `scripts/feature_gap_gate.py --strict` | **PASS** | `apps=4 live_patches=378 candidates=244 blockers=0 warnings=0` |
| `scripts/verify_return_hooks_audit.py --strict` | **PASS** | All `RETURN_VOID` hooks guarded/safe |
| `scripts/localization_quality_gate.py --strict` & `support_center_gate.py --strict` | **PASS** | `248` locales / `50,592` strings, `4/4` apps, `errors=0 warnings=0` |
| `scripts/aurora_performance_gate.py`, `audit_overlays.py`, `unittest discover -s scripts` (`36/36`), `node --check` | **PASS** | All green |
| Morphe CLI `--validate` & physical Android 17 (`SM-S916B`) patching of live Zalo `26.12.01` APKM | **REAL_DEVICE_TEST_REQUIRED** | Stock Zalo `26.12.01` APKM and Samsung `SM-S916B` device not present in local workspace; static DEX/bytecode & R8 `.mpe` bridge checks PASS |
