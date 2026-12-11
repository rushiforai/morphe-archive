# Engineering Checkpoint — Phase 2 Deep Clean-Room Modernization & Strength Hardening

- **Date:** 2026-12-10
- **Branch:** `dev` (following Phase 1 commit `cffadd13`)
- **Portfolio Totals:** 4 apps / 398 patches (`Google Photos=54`, `Locket Widget=132`, `Netflix=71`, `Zalo=141`) / 800 verified main source files (`modified_by=0`)
- **Deprecated Patch DSL Usage:** `bytecodePatch=0`, `resourcePatch=0` across the entire repository
- **Kotlin Compiler Warnings (`:patches:compileKotlin`):** `0`

## Architectural Upgrades Completed

### 1. Locket Widget — Dynamic Structural HBC v96 Rewriters & Reflection Caching
- **`patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/CommunityEnhancementsRewriter.kt`**:
  - Eliminated all three version-pinned raw byte arrays (`USERNAME_GUARD`, `OVERLAY_ITEMS_GETTER`, `EMOJI_TIMING_CONFIG`), `findUniqueBytePattern`, and `hexToBytes`.
  - `applyShowUsernamesInFriendLists`: replaced raw byte-scan with a dynamic 8-instruction Hermes v96 CFG diamond analyzer (`StrictNeq -> Mov -> JmpFalse -> LessEq -> JmpFalse -> Not -> Not -> JmpFalse`) supporting arbitrary register allocations, short/long `JmpFalse`, and symbolic disambiguation.
  - `applyInjectExtraCaptionPresets`: replaced hardcoded 35-byte getter scan with symbolic `overlayItems` function lookup (`RNFBConfigGuardRewriter.findUniqueTarget`) plus relocation fallback, preserving seamless forward/reverse composition with `InjectVietnameseCaptionPresets`.
  - `applyKeepReactionAnimations`: replaced pinned 1.247.3 string-ID hex blob with a dynamic 7-instruction dataflow matcher (`LoadFromEnvironment -> GetById("Easing") -> GetById(<wrapper>) -> GetById("Easing") -> GetById("quad") -> Call2 -> PutNewOwnById("easing")`) synthesizing `{ easing: Easing.quad, reduceMotion: true }` using the function's own discovered registers and read-cache indices.
- **`patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/HbcOpcodes.kt`**: added `OP_NOT` (`0x0b`), `OP_STRICT_NEQ` (`0x11`), and `OP_LESS_EQ` (`0x13`).
- **`patches/src/test/kotlin/app/zaxor/patches/locket/shared/HbcTestFixtures.kt`** & **`CommunityIntegratedPatchesTest.kt`**:
  - Upgraded `HbcTestFixtures.buildBundle` to emit spec-compliant UTF-16LE and overflow string-table entries (`len == 0xff`).
  - Added 3 synthetic HBC v96 unit tests proving all 3 dynamic structural rewriters pass on arbitrary registers, env slots, cache slots, and string IDs.
- **`extensions/locket/.../LocketWidgetController.java`** & **`LocketBackdropTheme.java`**: cached reflected `Constructor<?>` / `Method` handles (`ConcurrentHashMap<Class<?>, ColorSetterEntry>` for view color updates).

### 2. Netflix — Unified Morphe 2.7 `patch(...)` DSL, Direct Transport Hook & PolicyBinder Consolidation
- Migrated all **57** Netflix `.kt` patch files from deprecated `bytecodePatch(...)` / `resourcePatch(...)` to Morphe 2.7's unified `patch(...)` DSL (`BypassTamperProtectionPatch`, `NetflixSettingsMenuPatch`, and `NetflixAppLockPatch` merged cleanly into single atomic `patch(...)` definitions without auxiliary `resourcePatch` sub-patches).
- **`HideDeviceIdentifiersPatch.kt`** + **`NetflixRuntime.java`**:
  - Replaced the 62-line literal-scanning `NetworkCapabilities.hasTransport(I)Z` branch-splicing logic (which skipped `resultReg >= 16` and missed dynamic transport variables) with 1-instruction `replaceVirtualWithStatic` -> `NetflixRuntime.hasNetworkTransport(Landroid/net/NetworkCapabilities;I)Z` backed by pure JVM-tested `evaluateNetworkTransport(...)`.
- **`NetflixPolicyBinder.kt`**:
  - Added `bindListFieldStores` (powering `SkipAdsPatch.kt`), `bindTaggedBooleanReturns` (powering `RemoveNavTabsPatch.kt`), and `bindPrimitiveFieldReaderReturns` (powering `BypassForcedUpdatePatch.kt` via `invoke-static/range`, fixing `reg >= 16` and `registerCount == 1` skips).
- **`NetflixRuntime.java`**: added `REFLECT_METHOD_CACHE` (`ConcurrentHashMap<String, Method>`) across playback speed and fragment back-stack hot paths, plus `filterForcedUpdateInt`, `filterMaxAppLifeDays`, and `filterForcedUpdateBool`.
- **`NetflixCleanRoomTest.java`**: added unit tests covering `evaluateNetworkTransport(...)` and all three forced-update filter methods.

### 3. Zalo — Clean-Room `ZaloPolicyKernel.kt` & Lock-Free `ZaloReflectCache.java`
- **`patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloPolicyKernel.kt`**:
  - Created centralized `ZALO_COMPATIBILITY`, `ZALO_EXTENSION_FILE`, high-register-safe Smali emitters (`emitZeroIntRegister` using `const/16` for `v16+`, `bindSingleObjectFilter` using `invoke-static/range`, `bindContextBooleanSkipGate`), declarative manifest privacy policy helper, sink neutralizer, structural Room analytics DAO `@Insert` neutralizer, and feed/message ad-row matchers.
  - Refactored 7 core external-counterpart Zalo patches (`HideFeedAdsPatch`, `HideMessageAdsPatch`, `DisableTelemetryPatch`, `DisableSponsoredAdsPatch`, `HideReadReceiptsPatch`, `HideMediaBoxPatch`, `HideBusinessBoxPatch`) onto `ZaloPolicyKernel`, removing `< 16` register failures.
- **`extensions/zalo/.../shared/ZaloReflectCache.java`** & **`ZaloReflectCacheTest.java`**:
  - Created lock-free `ConcurrentHashMap`-backed class/field/method/constructor cache with negative-lookup sentinels (`MISSING`) to eliminate repeated reflection walks and exception storms.
  - Wired into `ZaloEnv.java`, `MessageMenuRegistry.java`, `ConversationMenuRegistry.java`, and `ChatTextColor.java`; verified single-thread & 6-thread concurrent tests.

### 4. Google Photos & `shared-ui` — Zero Deprecated Patch APIs & Animator Concurrency Fix
- **`PhotosCleanAndAiPatches.kt`** & **`PhotosViewerAndDisplayPatches.kt`**:
  - Eliminated the final two deprecated `resourcePatch` helpers in the repository, migrating directly to Morphe 2.7's `deleteResource(...)`, `decode(...)`, and `resourceFile(...)` inside unified `patch(...)` blocks.
  - Resolved the last 2 redundant `.toString()` Kotlin warnings -> **0 compiler warnings** in `:patches:compileKotlin`.
- **`shared-ui/src/main/java/app/zaxor/aurora/AuroraMotion.java`**:
  - Synchronized all `ACTIVE_VIEW_ANIMS` mutations and guarded `onAnimationEnd` removals with identity checks (`ACTIVE_VIEW_ANIMS.get(view) == va`) so cancelling an older animation never evicts a newly started replacement animator.

## Verification Matrix (Honest Statuses per AGENTS.md Rule 17)

| Check | Status | Notes |
| :--- | :--- | :--- |
| Full Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`) | **PASS** | All subprojects, Android API 26 AnimalSniffer, R8 extension sync, `.mpp` build, and `patches-list.json` verified (0 Kotlin warnings) |
| 18 Python & Node CI Gates (`portfolio_quality_gate --strict-warnings`, `provenance_attribution_gate --strict`, `verify_return_hooks_audit --strict`, `feature_gap_gate --strict`, `localization_quality_gate --strict`, `support_center_gate --strict`, `aurora_performance_gate`, and all script unit tests) | **PASS** | `sources=800`, `modified_by=0`, `patches=398`, `errors=0`, `warnings=0` |
| Physical-device runtime verification on stock APKM/APKS builds | **REAL_DEVICE_TEST_REQUIRED** | Local host lacks stock APKM bundles & connected physical Android device |
| Rebuilding prebuilt `libnfkill.so` from scratch | **BLOCKED (No Android NDK on host)** | Existing 16 KB-aligned GPL-3.0 `libnfkill.so` preserved honestly with attribution |
