# Architecture

Drik Panchang Morphe patch bundle (`com.drikp.core`, version 2.6.7 / versionCode 1419267, XAPK, minSdk 32). Single Gradle subproject `patches`; patch discovery and bundle packaging are handled by the `software.morphe.patches` plugin (`settings.gradle.kts`, version 2.3.1).

## Components

- `patches/src/main/kotlin/app/drikpanchang/patches/shared/Constants.kt` — single `Compatibility` (app/version/signature/icon color) referenced by every patch.
- `patches/src/main/kotlin/app/drikpanchang/patches/ads/RemoveAdsPatch.kt` — top-level `removeAdsPatch`: fingerprints the ads-SDK init spawner (`DpActivity.E`), the `DpActivity` banner/native loaders, the shared banner gate and interstitial load/show (`xp5.c/d/f`), and the core native loaders (`p51.d/e`); inserts early returns and edits `AndroidManifest.xml` via `resourceXml` (removes ad permissions, disables `AdActivity`; the `APPLICATION_ID` metadata and UMP consent gate are intentionally kept — see `known-issues.md`).
- `patches/src/main/kotlin/app/drikpanchang/patches/telemetry/RemoveTelemetryPatch.kt` — top-level `removeTelemetryPatch`: fingerprints Crashlytics reporting (`hg1.b/c`) and Analytics screen reporting; inserts early returns, removes the install-referrer permission, and disables measurement/sessions/data-transport manifest components. `FirebaseInitProvider` and `ComponentDiscoveryService` are deliberately kept (FCM + app Firebase component access).
- `patches/src/main/kotlin/app/drikpanchang/patches/pairip/DisablePairIpPatch.kt` — top-level `disablePairIpPatch`: fingerprints PairIP signature verification and the Play license check entry; inserts early returns so the re-signed patched app can start. The PairIP VM startup launcher is intentionally not patched (see `known-issues.md`).
- `patches/src/main/kotlin/util/PatchListGenerator.kt` — `generatePatchesList` codegen; loads the built `.mpp` via `loadPatchesFromJar` and writes root `patches-list.json`.
- `patches/build.gradle.kts` — module metadata (`about`), `generatePatchesList` task, and the `buildAndroid` verification chain.
- `extensions/proguard-rules.pro` — R8 keep rules referenced by `settings.gradle.kts` even though no extension module exists.
- `.github/scripts/generate_patches_readme.py` — injects generated patch list into `README.md` and writes `PATCHES.md` during release.
- `.github/workflows/release.yml` + `.releaserc` — semantic-release: conventional commits, `dev` prereleases, `main` stable, back-merge `main` → `dev`, publish `.mpp` assets and update `patches-list.json` / `patches-bundle.json` / `CHANGELOG.md`.

## Build and data flow

1. `./gradlew :patches:buildAndroid` compiles Kotlin, jars the patch classes, D8-desugars the jar for Android API 26 (`desugarPatchesClasses`), runs AnimalSniffer on the desugared classes (`checkAndroidApi`), and produces `patches/build/libs/patches-<version>.mpp` (`version` in `gradle.properties`).
2. `./gradlew :patches:generatePatchesList` runs `util.PatchListGeneratorKt` against the built `.mpp` and writes root `patches-list.json`.
3. Release runs `generatePatchesList`, updates versions and README via `.github/scripts/generate_patches_readme.py`, commits generated files, and publishes the `.mpp`.
4. At patch time, Morphe Patcher loads the `.mpp`, matches each patch's fingerprints against the target APK's smali, applies `returnEarly` bytecode edits and `resourceXml` manifest edits, and writes the patched APK.

## Conventions

- Patches are top-level `val ... = patch(...)`; the Morphe Gradle plugin discovers them automatically — no registration file.
- Generated files (`patches-list.json`, `patches-bundle.json`, README patch section between markers) are not hand-edited.

Record architectural changes in this file when made.
