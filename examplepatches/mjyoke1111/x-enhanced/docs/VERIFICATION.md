# Verification

## v4.2.0 — Master Auto-translate everywhere switch, fullscreen photo gallery & bio caption translation (2026-12-17)

- **Summary of changes**:
  - **Master translation switch (`PostTranslator`, `QuotedPostTranslator`, `VideoCaptionTranslator`, `ArticleTranslator`, `DmTranslator`, `TranslatorPatch`, `strings.xml`)**: Added `Auto-translate everywhere` (`newx.translation.auto_all`, `order = 340`, default `false`) via `PostTranslator.autoTranslateAllEnabled()`, OR'd across timeline, quoted/nested posts, photo/video captions, bios, notifications, DMs, Community Notes, and X Articles while preserving per-article `Original` overrides, plus `AutoTranslateEverywhereTest`.
  - **Fullscreen photo gallery & Compose bio card hooks (`VideoCaptionTranslationHooks`, `VideoCaptionTranslator`, `strings.xml`)**: Extended flat-entity text hooks to `com.x.media` fullscreen photo captions (`translateVideoCaption`, `1` site) alongside `com.x.video.tab` (`4` sites) and hooked Compose bio cards across `com.x.profile.miniprofile`, `com.x.profile`, and `com.x.article.content` (`translateBioCaption`, `4` sites) using `expandRegistersOnOwner(..., numberOfParameterRegisters + 3)` and `ifEqz` range guards. Updated caption setting copy to **Auto-translate photo & video captions**.
- **Verification (Colab `xe-media-all`, stopped cleanly after verification; `BUILD SUCCESSFUL in 2m 3s`)**:
  - `:extensions:newx:testDebugUnitTest`: **661 / 661 passed** (`80` classes, incl. `AutoTranslateEverywhereTest` `4/4`, `0` failures, `0` errors, `0` skipped).
  - `:extensions:shared:library:testDebugUnitTest`: **0 / 0** (`0` failures, `0` errors, `0` skipped).
  - `:patches:test`: **152 / 152 passed** (`18` classes, `0` failures, `0` errors, `0` skipped).
  - `:patches:checkStringResources`: **Verified `13,510` strings**, no issues found (`1,096` `values/newx/strings.xml`).
  - `:extensions:newx:lintRelease`, `:patches:animalsnifferMain`, `:patches:checkExtensionDescriptors` (**166** references validated against **5,286** classes / **33,665** methods), `:patches:lintNewxResolvers`, `:patches:generatePatchesList`: **all passed** (`79 / 79` NewX patches; `patches-4.2.0.mpp` = `6,987,076` bytes).
  - **Real Morphe Patcher (`validate = true`) against stock X `12.51.0-prod.01` (`stock-base.apk`) across all 4 modes (`VERIFY_4_MODES_ALL_GREEN`)**:
    - `main`: **73 / 73 applied**, `failed = 0`, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096`** ARSC strings, `mediaCaptionCalls = 1`, `videoTabCalls = 4`, `bioCaptionCalls = 4`, `wvBound = 1`, `wvState = 1`, `wvRelease = 1`, `wvPageFinished = 1`.
    - `clone-xenhanced`: **75 / 75 applied**, `failed = 0`, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096`** ARSC strings, `mediaCaptionCalls = 1`, `videoTabCalls = 4`, `bioCaptionCalls = 4`, `wvBound = 1`, `wvState = 1`, `wvRelease = 1`, `wvPageFinished = 1`.
    - `alt` (`NewX: Restore Twitter branding` + `NewX: Clone`): **2 / 2 applied**, `failed = 0`, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096`** ARSC strings.
    - `mount`: **72 / 72 applied**, `failed = 0`, `regErrors = 0`, `reachableUnpatched = 0`, **`1,096 / 1,096`** ARSC strings, `mediaCaptionCalls = 1`, `videoTabCalls = 4`, `bioCaptionCalls = 4`, `wvBound = 1`, `wvState = 1`, `wvRelease = 1`, `wvPageFinished = 1`.

## v4.0.0 — Clean X Enhanced-only bundle (79 patches, Instagram & legacy Twitter removed — 2026-12-17)

- **Summary of changes**:
  - Removed leftover upstream **Instagram (`73` patches)** and **legacy pre-NewX Twitter (`77` patches)** patches, extensions, tests, resources, MobileConfig mappings, and issue templates while retaining `twitter/bringbacktwitter` and `values*/twitter-bring-back` for **NewX: Restore Twitter branding**.
  - Updated `DisablePlayStoreUpdates.kt`, `CheckString.kt`, `patches/build.gradle.kts`, `crowdin.yml`, `crowdin_pull.yml`, `NOTICE`, `CREDITS.md`, `CONTRIBUTING.md`, `docs/BUILDING.md`, `docs/INSTALL.md`, and `.github/workflows/release.yml` for clean X Enhanced-only builds (`-50.0%` `.mpp` reduction from `13,905,663` bytes to **`6,955,874` bytes**).
- **Verification (Colab `xe-strip-v4`, stopped cleanly after verification)**:
  - `:extensions:newx:testDebugUnitTest`: **649 / 649 passed** (`78` classes, `0` failures, `0` errors, `0` skipped).
  - `:extensions:shared:library:testDebugUnitTest`: **0 / 0** (`0` failures, `0` errors, `0` skipped).
  - `:patches:test`: **152 / 152 passed** (`18` classes, `0` failures, `0` errors, `0` skipped).
  - `:patches:checkStringResources`: **Verified `13,506` strings**, no issues found (`values/newx/strings.xml` = `1,094`, `shared` = `3`, `twitter-bring-back` = `782`).
  - `:extensions:newx:lintRelease`, `:patches:animalsnifferMain`, `:patches:checkExtensionDescriptors` (**165** references validated against **5,256** classes / **33,539** methods in `3` `.mpe` files), `:patches:lintNewxResolvers`, `:patches:build`, `:patches:buildAndroid`, `:patches:generatePatchesList`: **BUILD SUCCESSFUL in 46s** (`79 / 79` NewX patches, `0` Twitter, `0` Instagram; `.mpp` = `6,955,874` bytes; `1,342` zip entries, `forbidden = []`).
  - **Real Morphe Patcher (`validate = true`) against stock X `12.51.0-prod.01` (`stock-base.apk`) across all 4 modes**:
    - `main`: **73 / 73 applied**, `failed = 0`, `21` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,094 / 1,094`** ARSC strings, `updatePatchEnabled = true`, `translatorPatchEnabled = true`, `bakedUrl = false`, `readAllEntities = true`, `videoCalls = 4`, `nestedCalls = 1`, `nestedGet = true`, `appInit = 1`, `detailInitial = 2`, `detailLabel = 1` (`26s`).
    - `clone-xenhanced`: **75 / 75 applied**, `failed = 0`, `21` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,094 / 1,094`** ARSC strings, `updatePatchEnabled = true`, `translatorPatchEnabled = true`, `bakedUrl = true`, `readAllEntities = true`, `videoCalls = 4`, `nestedCalls = 1`, `nestedGet = true`, `appInit = 1`, `detailInitial = 2`, `detailLabel = 1` (`20s`).
    - `alt` (`NewX: Restore Twitter branding` + `NewX: Clone`): **2 / 2 applied**, `failed = 0`, `5` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,094 / 1,094`** ARSC strings (`7s`).
    - `mount`: **72 / 72 applied**, `failed = 0`, `20` DEX files, `regErrors = 0`, `reachableUnpatched = 0`, **`1,094 / 1,094`** ARSC strings, `updatePatchEnabled = true`, `translatorPatchEnabled = true`, `bakedUrl = false`, `readAllEntities = true`, `videoCalls = 4`, `nestedCalls = 1`, `nestedGet = true`, `appInit = 1`, `detailInitial = 2`, `detailLabel = 1` (`18s`).

## v3.18.0 (synced from X Enhanced v4.1.0 — 2026-12-17)

- **Bundle**: `patches-3.18.0.mpp` (`13,905,663` bytes), **227 patches total** (**79** NewX for `12.48.1–12.51.0-prod.01`, **77** legacy Twitter, **73** Instagram).
- **Synced NewX unit & lint verification (Colab)**:
  - `:extensions:newx:testDebugUnitTest`: **649 / 649 passed** (`78` classes, `0` failures, `0` errors, `0` skipped).
  - `:patches:test`: **154 / 154 passed** (in unified source prior to sync).
  - `:extensions:newx:lintRelease`, `:patches:animalsnifferMain`, `:patches:checkExtensionDescriptors` (`235` refs / `6,813` classes / `39,803` methods), and `:patches:lintNewxResolvers`: all passed.
- **Real Morphe Patcher (`validate = true`) against stock X `12.51.0-prod.01`**:
  - `main`: **73 / 73 applied**, `failed = 0`, 21 DEX files, `regErrors = 0`, `reachableUnpatched = 0`, `1,094 / 1,094` ARSC strings (`appInit = 1`, `detailInitial = 2`, `detailLabel = 1`, `videoCalls = 4`, `nestedCalls = 1`, `nestedGet = true`, `readAllEntities = true`).
  - `clone-xenhanced`: **75 / 75 applied**, `failed = 0`, 21 DEX files, `regErrors = 0`, `reachableUnpatched = 0`, `1,094 / 1,094` ARSC strings (`bakedUrl = true`).
  - `alt` (`NewX: Restore Twitter branding` + `NewX: Clone`): **2 / 2 applied**, `failed = 0`, 5 DEX files, `regErrors = 0`, `reachableUnpatched = 0`, `1,094 / 1,094` ARSC strings.
  - `mount`: **72 / 72 applied**, `failed = 0`, 20 DEX files, `regErrors = 0`, `reachableUnpatched = 0`, `1,094 / 1,094` ARSC strings.

## Historical record — v3.13.0-dev.3

This page records how the `v3.13.0-dev.3` release was verified against stock X `12.51.0-prod.01`.

## Build

- Command: `./gradlew buildAndroid generatePatchesList`
- Result: `BUILD SUCCESSFUL`
- Bundle: `patches-3.13.0-dev.3.mpp`
- Manifest: `Version: 3.13.0-dev.3`, `Patcher-Version: 2.8.2`

## Patch application

- Target: stock X `12.51.0-prod.01` (`versionCode 312510001`)
- Command: `morphe-cli patch --patches patches-3.13.0-dev.3.mpp X-12.51.0-prod.01.apk`
- Result: **55 / 55 NewX patches applied**, 0 failures, 84.2 seconds
- Patched APK: `X-12.51.0-prod.01-patched.apk`

## APK signature

```
apksigner verify --print-certs X-12.51.0-prod.01-patched.apk
Signer #1 certificate DN: CN=Morphe
Signer #1 certificate SHA-256 digest: 9c5a0219a3379de6081b1d2a68aee0bc517134f47dd81465041c182d5b1de929
```

## Bundle resolution

```
morphe-cli list-patches --patches https://github.com/mjyoke1111/x-enhanced
→ bundle (main) → v3.13.0-dev.3
→ Resolved patches (v3.13.0-dev.3)
```

## Checksums

See `SHA256SUMS` in the release assets.
