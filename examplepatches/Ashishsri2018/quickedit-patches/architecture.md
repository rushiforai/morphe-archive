# Architecture

QuickEdit Morphe patch bundle (`com.rhmsoft.edit`, version 1.12.13 / versionCode 286). Single Gradle subproject `patches`; patch discovery and bundle packaging are handled by the `software.morphe.patches` plugin (`settings.gradle.kts`, version 2.3.1).

## Components

- `patches/src/main/kotlin/app/quickedit/patches/shared/Constants.kt` — single `Compatibility` (app/version/signature/icon color) referenced by every patch.
- `patches/src/main/kotlin/app/quickedit/patches/ads/RemoveAdsPatch.kt` — top-level `removeAdsPatch`: fingerprints Google Mobile Ads initialization, UMP consent construction, and app-open/interstitial/native/banner ad loading/selection methods; inserts early returns (`returnEarly`) while preserving the exit-confirmation and save-success dialogs; edits `AndroidManifest.xml` via `resourceXml` (removes ad permissions/meta-data and disables ad activities/provider).
- `patches/src/main/kotlin/app/quickedit/patches/telemetry/RemoveTelemetryPatch.kt` — top-level `removeTelemetryPatch`: fingerprints Firebase provider initialization, Firebase Analytics initialization/event logging, and Audience Network provider initialization; inserts early returns, removes the install-referrer permission, and disables telemetry manifest components.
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
