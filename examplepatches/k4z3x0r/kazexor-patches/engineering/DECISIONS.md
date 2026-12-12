# KazeXor Sovereign — Engineering Decisions Log (`DECISIONS.md`)

## D01 — Focused 4-App Clean-Room Portfolio (Retained & Reinforced)
- **Decision:** Keep the focused 4-application portfolio (**Zalo** 141p, **Locket Widget** 132p, **Netflix** 71p, **Google Photos** 34p = **378 patches**) and do NOT restore any of the 45 previously retired/overlapping apps (including Gboard, CapCut, Chess.com, Discord, Facebook, Instagram, Messenger, Spotify, TikTok, etc.).
- **Rationale:** Satisfies Morphe administrator originality and anti-fragmentation requirements while concentrating deep clean-room engineering (`shared-ui/` Aurora X0R v4.0, per-app declarative policy kernels, `libkxguard.so`, zero R8 pins, 0/378 exact patch-name collisions).

## D02 — Eliminate Remaining Hardcoded R8 Class Pins (`SearchRecentContactsGridPatch`)
- **Decision:** Replace the repository's final 5 hardcoded R8 class pins (`Lecl;`, `Lun1;`, `Llvb;`, `Lwub;`, `Lytb;`) in `SearchRecentContactsGridPatch.kt` with 100% structural resolution anchored on resource names (`global_search_tab_contact_prestate_contact`, `layout_global_search_contact_horizontal_item`) and RecyclerView/adapter bytecode patterns, scoping `submitList` strictly to the matched section branch.
- **Rationale:** Eliminates fragile version-locked obfuscated class names and resolves the live Zalo `26.12.01` `Collection contains more than one matching element` crash.

## D03 — Fix All 5 Live Zalo `26.12.01` Real-APK Failures
- **Decision:** Constrain `ZaloMessagesBoxAnchor.BoxRowBuilderFingerprint` parameters (fixing `Hide Business inbox folder` & `Hide Media inbox folder`), disambiguate R8-merged `()Lorg/json/JSONObject;` and remove Smali descriptor commas in `UnlimitedQuickMessagesPatch.kt`, walk full superclass chain (`Lhx0;` -> `Lge1;` -> `Lddc;`) in `ChatAvatarCometPatch.kt`, and adopt zero-clobber `beginRowDraw`/`drawActiveRowAvatarAndRestore`.
- **Verification:** Zalo `26.12.01` real-APK `--validate` jumped from `136/141` (`5` failed) to **`141/141` (`0` failed)**, and 131-patch Clone passed Android 15 ART `art_verify_gate.py` + cold start with `0` fatal exceptions.

## D04 — Google Photos Issue #66: Fix Local MicroG-RE Phenotype/MDD Routing & Communicate Server-Side Boundary Honestly
- **Decision:**
  1. Route all 28 verified MicroG-RE `.service.START` / intent actions in `PhotosPatchKernel.MicroGRouteTable` (`phenotype.service.START`, `mdd.service.START`, `auth.service.START`, `ModuleInstallService.START`, etc.) while preserving AIDL interface descriptors (`IPhenotypeService`), broadcast action `com.google.android.gms.phenotype.UPDATE`, and registration prefixes.
  2. Strip stock GMS signature permission `com.google.android.gms.permission.PHENOTYPE_UPDATE_BROADCAST` on receivers under `photosGmsCoreSupportPatch` and preserve `"com.google.android.apps.photos"` in `PhenotypeFlagCommitter` + all 6 Persephone MDD populators under Clone.
  3. Add bounded once-per-boot `PhotosRuntime.scheduleMicroGPhenotypeBootstrap(app)` (2.5s delay) so both standard and Clone MicroG-RE installs auto-sync `com.google.android.apps.photos.phenotype.xml` (`218,169` bytes, `2,445` live Heterodyne flags verified on Android 15).
  4. Update `NOTICE` and `PhotosMicroGNotice.java` to accurately describe `PhotosDeviceProfileEngine` and MicroG-RE Phenotype/MDD boundaries.
  5. Do **NOT** fabricate `Portrait blur (0 MB)` download success or inject hardcoded/bypassed Google model URLs; transparently explain on Issue `#66` that Google's Heterodyne server still omits flags `3016` (`portrait_segmenter`) and `3019` (`portrait_preprocessed_image`) from flag `3015` under MicroG-RE `7.5.0`'s device profile.

## D05 — Dev Branch Governance & 24–48h Observation Period
- **Decision:** Keep all new commits strictly targeting `dev`. Do NOT force-push `main`, do NOT repeat the historical one-time `dev` reset (clean development has already resumed), and follow the Morphe-recommended 24–48h validation window except for documented urgent hotfixes.

## D06 — Restore Green CI on Locket 2.2.3 & Eliminate D8 `HIGH` Bytecode Risk (TITAN)
- **Decision:** Add missing Vietnamese titles/subtitles in `LocketI18n.java` for the 7 new `LocketPatchFeature` entries introduced in `912a5695` (`131 -> 138`), sync `LocketWave13EnginesTest.java`, and replace the unguarded `rcStringGetter` hook in `LocketSettingsMenuPatch.kt` with `!isParamRegisterClobbered(rcStringGetter, 1)` plus explicit `< 16` register-range guards.
- **Rationale:** `main CI #48896988915` and `dev CI #48896953160` were failing on `:extensions:locket:testDebugUnitTest`, and `bytecode_safety_gate.py --strict` caught a real `HIGH`-risk D8 parameter-register hook. Fix yields `HIGH=0, MEDIUM=0, LOW=0, GUARDED=12` and 100% green unit tests.

## D07 — Issue #84 Root-Cause Fix: Smart GMS Location Service Router for Maps X0R MicroG-RE Builds
- **Decision:** Root-caused Issue `#84` live on Android 15 (`49d8c506`): rerouting `GoogleLocationManagerService.START` to MicroG-RE (`app.revanced.android.gms`) triggers `E/ActivityTaskManager: Background activity launch blocked!` on MicroG-RE's `AskPermissionActivity` when MicroG-RE lacks Location permission and lacks Google's indoor Wi-Fi/Cell network location backend, leaving `Your location` unresolved and `Finding best route...` spinning indefinitely.
- **Solution:** Implemented `MapsApiIdentityBridge.interceptBindService` / `interceptBindServiceExecutor` + `<queries>` visibility for `com.google.android.gms` so FusedLocationProvider transparently routes to stock `com.google.android.gms` whenever stock GMS is present on the device (while Google Account OAuth/Sign-In/Phenotype stay on MicroG-RE), and falls back to MicroG-RE + foreground-activity `AskPermissionActivity` prompt on de-Googled/Huawei ROMs. Also eliminated Android 14+ hidden-API `InstallSourceInfo.<init>` warning spam in `MapsInstallerSpoof`.

## D08 — Issue #85 Clean-Room Upgrades: Material 3 AMOLED Dynamic Engine & Better Offline Maps (+10y)
- **Decision:** Replaced the destructive `decorView` hardware `ColorMatrix` filter in `MODE_AMOLED_BLACK` with a zero-hardcoded-ID runtime `Resources.getColor` / `Context.getColor` Material 3 dark surface remapper (`geo_sys_color_*`, `gm3_sys_color_dark_*`, `m3_sys_color_dark_*`) paired with Material You (`system_accent1_200`) tonal container blending, pure `#000000` system bars, and a `SurfaceView`/`TextureView`-safe runtime view pass. Upgraded `MapsCommunityAlertsAndOfflineEngine` to recursively refresh nested offline map caches and extend `OfflineManifest.expirationTime` by +10 years in `gmm_offline*.db`.

## D09 — Scope Integrity & Owner-Authorized Baseline Governance
- **Decision:** Preserve existing owner-authorized baseline modules (including the 5-app 280-patch portfolio restored after explicit owner decisions), update `docs/PROVENANCE.md`, `docs/UPSTREAM.md`, `NOTICE`, and `THIRD_PARTY_NOTICES.md` with accurate 5-app counts and honest historical research exposure, and restrict all new TITAN engineering strictly to legitimate UX, reliability, accessibility, localization, and bug-fix improvements.

## D10 — Urgent Hotfix Stable Promotion (`dev -> main` Reviewed PR)
- **Decision:** Because `origin/main` CI run `#48896988915` (`v1.111.0`) is currently RED (`:extensions:locket:testDebugUnitTest` failures) and Issue `#84` affects live Maps X0R usability, promote this verified TITAN hotfix through the authorized automatic `dev -> main` pull request once `dev CI`, `dev Release`, `CodeQL`, and all local 5-APK + Android 15 device checks are 100% GREEN (permitted under `AGENTS.md` Rule 27 & TITAN Section 27 for justified documented urgent hotfixes).

## D11 — Hardware-Verified Maps X0R ART/ANR/TLS & `shared-ui` Hardening (TITAN Wave 2)
- **Decision:** Layered five hardware-proven reliability, security, and performance fixes cleanly onto `dev` after reproducing two consecutive Android 15 `BOOT_COMPLETED` ANR traces (`anr_2026-12-12-06-41-25-083` & `anr_2026-12-12-06-49-03-905`) and auditing gRPC DEX verification on `49d8c506`:
  1. **ART-Verifier-Safe gRPC Header Bridge:** Added `MapsApiIdentityBridge.normalizeGenericHeaderString(Object, String)String` + conservative `isDefinitelyStringAt` / `isRegisterSafeToWidenAfter` register-type checks in `MapsPatchKernel.kt` so generic gRPC `Metadata$Key` instrumentation never widens a `String` register to `Object` (eliminating `bwie` `VerifyError`).
  2. **10s `BOOT_COMPLETED` Broadcast ANR Elimination:** Disabled `com.google.android.apps.gmm.geofence.RestartDetectionBroadcastReceiver` (`android:enabled="false"`, verified in binary manifest via `aapt2 dump xmltree`) under MicroG-RE bridge, and moved `MapsCarHostAndEvBridge.initialize`, `refreshOfflineCacheTimestamps`, and `AuroraHubRecovery.registerLauncherShortcut` onto daemon thread `zaxor-maps-bg-init` — cutting cold launch `TotalTime` on Android 15 from `1066 ms` to **`762 ms` (`-28.5%`)**.
  3. **1-Tap MicroG-RE GPS Fallback UX:** Added `resolveInstalledMicrogPackage` / `isMicrogMissingLocationPermission` / `openMicrogPermissionSettings` + 1-tap `MicroG-RE GPS Location Permission Check` row in `MapsX0RSettingsActivity` (gated by `microgCleanRoomPatched()`).
  4. **TLS Pinning Integrity:** Removed `overridePins="true"` from `MapsSystemAndCoexistPatches.kt` (`zaxor_maps_network_security_config.xml`) so user CA trust never overrides certificate pins.
  5. **`shared-ui` Hardening:** Cached `PowerManager.getCurrentThermalStatus` `Method` reflection in `AuroraPerformanceGovernor` and extended `AuroraRedactor` to redact `x-goog-spatula` & `x-firebase-appcheck` tokens (verified by `AuroraProWeaponsTest`).
- **Promotion Policy:** Publish to `dev` pre-release and observe the standard **24–48 hour** `dev` validation period before promoting to `main` (`AGENTS.md` Rule 27).
