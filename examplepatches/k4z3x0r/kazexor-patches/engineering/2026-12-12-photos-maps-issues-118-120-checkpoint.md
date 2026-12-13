# Engineering Checkpoint — Wave 4 Issues #120 & #118 (Photos X0R MicroG-RE & Maps X0R Android 11)

- **Date (UTC):** 2026-12-12
- **Branch:** `dev` (based on `v1.119.0` / `0ee6aaa0`)
- **Target Issues:**
  - `#120` — Photos X0R (`8.4.0.1038368332`, `SM-S938B` Android 17): Google account not detected / falling back to stock GMS Core even with latest MicroG-RE (`7.6.1`) installed
  - `#118` — Google Maps X0R (`26.49.00.1032234246-1068916962_minAPI29`, Realme X2 Pro Android 11 / API 30): startup crash after update + Morphe Manager blocking Android 11 (`"Google Maps không hỗ trợ Android 11 (API 30)"`)
  - Bonus CI Stability Fix: Eliminated Robolectric uncached SDK 36/37 Maven Central flakes in `MapsNewProFeaturesTest` & `MapsTripSplitAndChecklistTest`
- **Device Tested:** Physical rooted Xiaomi `22081212G` (`49d8c506`), Android 15 (API 35), `arm64-v8a` (`1220x2712`), with MicroG-RE `7.6.1` (`app.revanced.android.gms`, `versionCode=255070337`)

## 1. Verified Root Causes & Implemented Fixes

### Issue #120 — Photos X0R MicroG-RE Account Detection & Stock GMS Fallback
- **Verified Root Causes:**
  1. `photosGmsCoreSupportPatch` (`GmsCore / MicroG-RE support`) previously had `default = false` (`[Opt-In]`) and `photosChangePackageNamePatch` (`Install beside stock Photos (Clone)`) did not declare `dependsOn(photosGmsCoreSupportPatch)`. Reporter `@Kurok00`'s diagnostic dump (`Applied: 38` out of 43 total `PhotosPatchFeature` entries = exact 38 features from the 32 `default = true` patches) confirmed that clicking **Recommended** in Morphe omitted `GmsCore / MicroG-RE support`, causing the re-signed non-root Photos build to bind stock `com.google.android.gms`, which rejects non-Google signing keys and hides all Google accounts.
  2. `PhotosPatchKernel.MicroGRouteTable` previously hardcoded `app.revanced` only (lacking `microgVariant` selection for `app.morphe.android.gms` / Original MicroG ROM) and omitted verified MicroG-RE `7.5.0`/`7.6.1` Account, Auth, Identity, GSF, AccountSettings, Sync, and `content://com.google.android.gms.` routes.
  3. Google Photos (`photos.apks`) also bundles `com.google.android.gms.googlecertificates` / `GoogleCertificatesImpl`, exposing Android 16–17 non-root MicroG builds to the same `DynamiteModule.instantiate` `IllegalStateException: Missing DynamiteApplicationContext` startup crash fixed in Maps `#112`.
- **Implemented Fixes:**
  - `patches/src/main/kotlin/app/zaxor/patches/photos/system/PhotosSystemAndCoexistPatches.kt` & `PhotosHookEngine.kt`:
    - Changed `photosGmsCoreSupportPatch` to **`default = true`** so non-root Recommended patching includes MicroG-RE account/auth/Phenotype/MDD routing out of the box (root/mount users can still opt out in Morphe).
    - Made `photosChangePackageNamePatch` depend on `photosGmsCoreSupportPatch` (`dependsOn(photosSettingsMenuPatch, photosGmsCoreSupportPatch)`) so Clone builds can never be created without GmsCore routing.
    - Added `photosMicrogVariantOption` (`microg_re` [default `app.revanced.android.gms`], `morphe_gms` [`app.morphe.android.gms`], `original_microg` [signature-spoofing ROM]), added `uses-permission-sdk-23` manifest rewriting, persisted `photos_microg_pkg` build default, and invoked `PhotosPatchKernel.ensurePhotosGoogleCertificatesDynamiteGuarded()`.
  - `patches/src/main/kotlin/app/zaxor/patches/photos/shared/PhotosPatchKernel.kt`:
    - Parameterized `MicroGRouteTable(vendorNamespace)` with complete verified MicroG-RE `7.5.0`/`7.6.1` Account/Auth/GSF/Sync routes (explicitly preserving `com.google.android.gms.auth.GetToken`, `phenotype.UPDATE`, and all AIDL descriptors).
    - Added `ensurePhotosGoogleCertificatesDynamiteGuarded()` extending `DynamiteModule.instantiate(String)`'s `ClassNotFoundException` catch block with `RuntimeException`.
  - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPatchFeature.java` & `PhotosMicroGNotice.java`:
    - Aligned `GMSCORE_SUPPORT` `defaultEnabled = true` and upgraded `PhotosMicroGNotice` to display the exact baked-in GmsCore package target, detect MicroG-RE vs Morphe GmsCore variant mismatches, and open the matching GmsCore app directly.
  - `patches/src/test/kotlin/app/zaxor/patches/photos/PhotosExtensionSyncTest.kt`:
    - Updated `optInPatches` (33 default ON + 3 opt-in OFF), verified `photosGmsCoreSupportPatch.default == true`, verified `photosChangePackageNamePatch` depends on `photosGmsCoreSupportPatch`, and tested all new MicroG-RE / Morphe GmsCore / GSF routes.

### Issue #118 — Google Maps X0R Android 11 (API 30) Compatibility & Startup Crash Guard
- **Verified Root Causes:**
  1. `MapsConstants.kt` declared `minSdk = 32` on `AppTarget(version = "26.49.00.1032234246", versionCode = 1068916962)`, whereas Google officially publishes `com.google.android.apps.maps_26.49.00.1032234246-1068916962_minAPI29` for Android 10–11 (API 29–30). Morphe Manager therefore blocked Android 11 devices with *"Google Maps không hỗ trợ Android 11 (API 30)"*.
  2. `MapsSettingsHubPatch.kt` (`mapsAuroraHubSuitePatch`) did not invoke `MapsDynamiteCertificatesFix.ensureGoogleCertificatesDynamiteCrashGuarded()` (it was only called in Clone & MicroG patches), leaving non-clone builds exposed to `IllegalStateException: Missing DynamiteApplicationContext` shortly after launch.
  3. Several API 33+ calls (`registerReceiver(..., flag)` in `MapsAndroid18CompatGuard` & `MapsThermalShield`, `setRecentsScreenshotEnabled` in `MapsAppLock`) were inline inside non-outlined methods rather than isolated in `@TargetApi(33)` helper classes.
- **Implemented Fixes:**
  - `patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsConstants.kt`: lowered `MAPS_LATEST_VERSION` `AppTarget` `minSdk` from `32` to **`29`** (matching `extensions/maps/build.gradle.kts` and official `minAPI29` stock APK).
  - `patches/src/main/kotlin/app/zaxor/patches/maps/settings/MapsSettingsHubPatch.kt`: invoked `MapsDynamiteCertificatesFix.ensureGoogleCertificatesDynamiteCrashGuarded()` unconditionally in `mapsAuroraHubSuitePatch` for both Clone and non-Clone installs.
  - `extensions/maps/.../MapsAndroid18CompatGuard.java`, `MapsThermalShield.java`, `MapsAppLock.java`, `MapsInstallerSpoof.java`: outlined all API 33+ calls into `@TargetApi(33)` helper classes and annotated API 30 `InstallSourceInfo` methods cleanly.
  - `extensions/maps/src/test/.../MapsNewProFeaturesTest.java`, `MapsTripSplitAndChecklistTest.java`, `MapsExtensionSyncTest.kt`: pinned Robolectric tests to `@Config(sdk = 32, manifest = Config.NONE)` (eliminating remote CI Maven flakes), added an explicit Android 10/11 (`@Config(sdk = 29)`) runtime compatibility test, and locked `minSdk <= 29` + base-hub Dynamite guard in `MapsExtensionSyncTest`.
  - Also integrated Round-2 Maps X-Ray verified improvements (`onNewIntent`, full `LocationManager` hooks, Clean Share `CharSequence`, `MapsShortLinkExpander`, Cronet telemetry blocker, `@xml/zaxor_automotive_app_desc` fallback).

## 2. Build, Gate, Signing & Device Verification Ledger

| Check | Status | Verified Details |
| :--- | :--- | :--- |
| `scripts/provenance_attribution_gate.py --strict` | `PASS` | `sources=985 modified_by=0 patches=280 errors=0 warnings=0` |
| `scripts/portfolio_quality_gate.py --strict-warnings` | `PASS` | `prod_files=990 secret_files=1584 so_16kb=1/1 blockers=0 warnings=0` |
| Gradle `:extensions:photos:testDebugUnitTest`, `:extensions:maps:testDebugUnitTest`, `:patches:test`, `:patches:checkAndroidApi`, `:patches:buildAndroid`, `:patches:generatePatchesList` | `PASS` | 100% unit tests + Android 10/11 Robolectric test + `144/144` `:patches:test` + AnimalSniffer API 26 + `.mpp` + `patches-list.json` |
| Patch, Sign & Verify — Photos X0R (`photos.apks` Recommended + Clone `com.google.android.apps.photos.wave4qa`) | `PASS` | 34 patches (auto-included `GmsCore / MicroG-RE support`); manifest verified (`app.revanced.android.gms.SPOOFED_PACKAGE_NAME`, SHA-1 `24bb24c0...`); `apksigner` v3 verified; SHA-256 `fe83a40c8a74b4f90724566bbd4afcb0a6a8825e6efa81913912e1de038bc898` |
| Patch, Sign & Verify — Maps X0R (`maps.apks` Recommended + MicroG-RE, plus Non-Clone check) | `PASS` | 45 patches (Clone+MicroG) & 43 patches (Non-Clone); `patches-list.json` verified `minSdk=29`; `apksigner` v3 verified; SHA-256 `ea48f0351a11b520288a070b0b28f33c0ecf19db59b5cb99348aa26a3c67751e` |
| Physical Device — Photos X0R (`wave4qa`) + MicroG-RE `7.6.1` on `49d8c506` (Android 15) | `PASS` | `applied=41`, `0` fatals/VerifyErrors; live `logcat` confirmed `ClearcutLoggerService`, `ChimeraServiceProvider`, `PhenotypeService`, and `inappreach` bound cleanly to `app.revanced.android.gms`; temporary QA package uninstalled cleanly after verification *(Limitation: Android 17 / `SM-S938B` physical device not locally attached — `MANUAL_TEST_REQUIRED` by reporter on Android 17)* |
| Physical Device — Maps X0R (`com.google.android.apps.maps.x0r`) on `49d8c506` (Android 15) | `PASS` | `0` fatals/VerifyErrors/Dynamite crashes on cold start *(Limitation: physical Android 11 API 30 Realme X2 Pro not locally attached; verified via Robolectric `@Config(sdk = 29)`, AnimalSniffer API 26, and Android 15 hardware — `MANUAL_TEST_REQUIRED` by reporter on Android 11)* |
