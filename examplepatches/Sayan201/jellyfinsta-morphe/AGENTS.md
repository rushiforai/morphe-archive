# AGENTS.md — jellyfinsta-morphe

Morphe bytecode patches + injected Android extension for Instagram (`com.instagram.android`), featuring the Liquid Glass navigation dock, refresh pull guard, chat preview, forced video seekbar, ad hiding, and clone/signature utilities.

- **Repo**: `Sayan201/jellyfinsta-morphe` · **Default branch**: `main` (stable `3.17.1`) · **Active dev branch**: `dev` (primary prerelease channel, currently `3.17.2-dev.1` in `gradle.properties`; `main` backmerges to `dev`)
- **Group / extension namespace**: `app.jellyfinsta` / `app.jellyfinsta.extension.instagram` · **License**: GPLv3 + §7(b) (`NOTICE`)
- **Target app**: Instagram `458.0.0.58.163` (`arm64-v8a` versionCode `386421780`, `minSdk 28`, `APKM`) — `patches/src/main/kotlin/app/jellyfinsta/patches/instagram/utils/Constants.kt`
- **Stack**: Gradle + Morphe plugin `app.morphe.patches:1.3.4` · `morphe-patcher:2.8.2` · `morphe-patches-library:2.3.3` · `smali:a68ae1212f` · JDK 17 · Extension `minSdk 26` · Robolectric `4.17` + JUnit `4.13.2` (`gradle/libs.versions.toml`)

## Layout

| Path | Purpose |
| --- | --- |
| `patches/src/main/kotlin/app/jellyfinsta/patches/instagram/` | Kotlin Morphe patches |
| `…/ads/HideAdsPatch.kt` | Hide ads |
| `…/direct/preview/` | `PreviewChatsPatch.kt`, `ChatMenuShows.kt` |
| `…/distractionFree/` | `HideInstantsPatch.kt`, `HideThreadsProfileButtonPatch.kt` |
| `…/misc/navigation/LiquidGlassNavigationDockPatch.kt` | Liquid glass bottom nav dock |
| `…/misc/reels/ForceVideoSeekbarPatch.kt` | Interactive seekbar on all Reels/videos |
| `…/misc/refresh/RefreshPullGuardPatch.kt` | Home undo refresh timer (1–10s, default 3s) + Reels swipe-refresh confirm popup |
| `…/misc/settings/` | `SettingsPatch.kt`, `SettingsResourcePatch.kt`, `Fingerprint.kt` |
| `…/misc/clone/ClonePatch.kt`, `…/misc/signatures/BypassSignatureCheckPatch.kt`, `…/misc/originalsigners/OriginalSignersPatch.kt`, `…/misc/notification/FixNotificationRegistrationCrashPatch.kt`, `…/misc/mobileconfig/OverrideMobileConfigBooleanFlagPatch.kt`, `…/misc/userProfile/UserProfileButtonPatch.kt` | Supporting misc patches |
| `…/misc/extension/` | `SharedExtensionPatch.kt`, `hooks/ApplicationInitHook.kt` |
| `…/entity/`, `…/utils/` | Entity fingerprints, `Constants.kt`, `Utils.kt` |
| `patches/src/main/resources/` | Added Instagram/shared `strings.xml` + settings shortcut drawables/color |
| `patches/src/test/kotlin/app/jellyfinsta/patches/instagram/` | Patch unit tests (`RefreshPullGuardPatchTest.kt`, `LiquidGlassDock` / `ForceVideoSeekbar` / `PreviewChats` / etc.) |
| `extensions/instagram/src/main/java/app/jellyfinsta/extension/instagram/` | Runtime Java extension (`patches/navigation/LiquidGlassDock.java`, `patches/refresh/RefreshPullGuard.java`, `patches/direct/`, `patches/reels/ForceVideoSeekbar.java`, `patches/userprofile/`, `patches/mobileconfig/`, `settings/`, `constants/`, `entity/`, `utils/`) |
| `extensions/instagram/src/test/java/app/jellyfinsta/extension/instagram/` | Robolectric extension tests (`RefreshPullGuardTest.java`, `LiquidGlassDockTest.java`, `ChatPreviewTest.java`, etc.) |
| `extensions/instagram/stub/` | Compile-time Instagram class stubs (do not package at runtime; `compileOnly` in main, `testRuntimeOnly` in tests) |
| `extensions/shared/` | Shared extension config (`extensions/proguard-rules.pro` keeps `app.jellyfinsta.**`, `app.morphe.**`, `com.google.**`; no obfuscation) |
| `.github/scripts/generate_patches_readme.py` | Updates `<!-- PATCHES_START -->` block in `README.md` during release |

## Critical Gotchas

- **R8-obfuscated Instagram classes in extension code**: Do NOT directly reference package-private or R8-obfuscated AndroidX/Fragment internals (e.g., `Fragment.isInBackStack`, `FragmentManager`, `DialogFragment`) — use reflection safely (see `LiquidGlassDock` fixes `5047eeb0`, `ee047900`).
- **Pushed Reels dock visibility & lift**: `LiquidGlassDock` captures `PRE_PUSHED_REEL_TAB_BAR_VISIBILITY` on entry so Story-opened Reels (pre-entry `GONE`, where Instagram places an inline `"Add comment..."` footer) keep the dock hidden (`isPushedReelHiddenFor` → `GONE`, stock seekbar/overlay/inset) and restore `GONE` on back, while Home-feed pushed Reels (pre-entry `VISIBLE`) keep the dock visible and lift overlay/scrubber/inset using the active pushed Reel's own `root_clips_layout` bottom padding. Settings screens always hide the dock.
- **Premium Glass (opt-in, default off)**: `Settings.LIQUID_GLASS_DOCK_PREMIUM_GLASS` (API 33+ only, live toggle under Navigation bar) lazily compiles `LIQUID_GLASS_PREMIUM_REFRACTION_AGSL` (ported from YouPlay: 7-tap rainbow prism dispersion, circular lens refraction, `1.55x` vibrancy, clearer wash, top gloss sheen) for both `LiquidGlassDock` (dock + droplet) and `RefreshPullGuard` (Reels confirm popup keeping `uRim = 0` + Home undo droplet).
- **TextureView enforcement (prevents black dock over video)**: `LiquidGlassNavigationDockPatch` forces `IgGrootPlayer`'s `shouldUseSurfaceView()` (matched via `IgGrootPlayer.createTextureViewSurfaceController` + `getEnforceTextureView`) to return `false` and `getEnforceTextureView()` on `SimpleVideoLayout`, `MediaFrameLayout`, and `RoundedCornerFrameLayout` to return `true` whenever `LiquidGlassDock.shouldEnforceTextureView()` (`Pref.liquidGlassDock()`) is active, so `RenderNode` captures live video frames instead of a black `SurfaceView` hole after MobileConfig resets.
- **RefreshPullGuard invariants**: Reuse `Handler` per `Looper` (`da9645c3`), keep `ClassDef` receiver matching in `findSwipeRefreshField` (`63f4c8c1`), intercept Reels swipe refresh + full refresh on tab re-tap (`5ecc0d67`), keep Reels popup rim at `0`, use `elevation = 0` + `getOutline` + `setClipToOutline(true)` (no inside-bounds `setShadowLayer`) to prevent square artifacts, and drive both Reels popup & Home Undo droplet via unified metaball `LiquidBlobMorphView` starting on the first pre-draw with pre-seeded dimensions (works in both capsule & edge-to-edge dock modes).
- **Seekbar ↔ dock touch boundary**: `LiquidGlassDock.isTouchInsideDockSurface` and `RefreshPullGuard.onTabChildTouch` ignore touches in the dock's top guard margin (`4dp` capsule / `2dp` edge-to-edge) so seeking right above the capsule never hits the dock; conversely `ForceVideoSeekbar.shouldIgnoreDockTouch` (hooked via `VideoScrubberSeekBar.dispatchTouchEvent`) rejects `ACTION_DOWN` inside the visible dock bounds (below that guard line) or while the Reels popup is open without interrupting active seek drags.
- **Android API 29 limit for patch code**: `patches/build.gradle.kts` runs `animalsnifferMain` (`gummy-bears-api-29:0.15.0`) on `check`, `buildAndroid`, and `jar`. Patch code executes inside Morphe Manager on Android 29+.
- **Smali pinning**: `patches/build.gradle.kts` forces `com.github.MorpheApp.smali` to `libs.versions.smali` because Gradle orders commit hashes poorly.
- **GitHub Packages auth**: Local Gradle builds need `GITHUB_ACTOR`/`GITHUB_TOKEN` (or `gpr.user`/`gpr.key`) with `read:packages` for `https://maven.pkg.github.com/MorpheApp/registry`.
- **Auto-generated files**: Do not manually edit `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`, or the `<!-- PATCHES_START -->` section of `README.md`; semantic-release updates them on push.
- **Package manager**: Root has `package-lock.json` (`npm install`, used only for semantic-release in CI).

## Conventions & Release Flow

- **Code style**: `kotlin.code.style=official`; GPLv3 copyright header matching existing files (see `NOTICE`).
- **Conventional commits drive semantic-release (`.releaserc`)**:
  - `fix:` / `bump:` / `perf:` / `build(Needs bump):` → patch release
  - `feat:` → minor release
  - `improve:` → listed in notes, no bump
  - `docs:` / `chore:` → no release; add `[skip ci]` for docs-only commits on `main`/`dev`
  - Scope convention: `fix(LiquidGlassDock): ...`, `fix(ForceVideoSeekbar): ...`, `feat(RefreshPullGuard): ...`, `feat(PreviewChats): ...`
- **Tests**: Add patch tests under `patches/src/test/kotlin/` and Robolectric extension tests under `extensions/instagram/src/test/java/`. `extensions/instagram/build.gradle.kts` logs full stacktraces on failure.

## Build, Test & CI

```sh
export GITHUB_ACTOR=<user> GITHUB_TOKEN=<token-with-read:packages>
./gradlew checkStringResources :patches:test :extensions:instagram:testDebugUnitTest
./gradlew buildAndroid generatePatchesList
```

- **CI**:
  - `.github/workflows/build_pull_request.yml`: PRs to `main`/`dev` (+ `workflow_dispatch`) — runs `clean`, `checkStringResources`, unit tests, `buildAndroid`, `generatePatchesList`, uploads `.mpp` + `patches-list.json`.
  - `.github/workflows/release.yml`: pushes to `main` (+ `workflow_dispatch`) — runs `semantic-release`, imports the GPG key only when the `GPG_PRIVATE_KEY` secret is set (otherwise publishes an unsigned `.mpp`), attests provenance, commits metadata back with `[skip ci]`, and backmerges `main` → `dev`.

## Maintenance Rule (Required)

- **Always keep `AGENTS.md` up to date**: Any modification to this repo — including `dev` branch changes and `-dev` prereleases, target Instagram version bumps, patch/extension additions, dependency changes, or CI/release edits — MUST update this file in the same commit with the latest verified info. Keep it compact and token-efficient.
