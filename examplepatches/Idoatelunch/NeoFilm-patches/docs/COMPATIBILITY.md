# FilmCraft compatibility

| FilmCraft | NeoFilm | Target build | Ordinary photography patches |
|---|---|---|---|
| v1.3.0 | 1.6.5 | 52 | Supported (verified on Galaxy A35 5G) |
| v1.4.0 (upcoming) | 1.6.5 | 52 | Supported (maintainer reported passing device test) |
| v1.4.0 (upcoming) | 1.6.6 | 53 | Supported (maintainer reported passing device test) |
| v1.4.0 (upcoming) | 1.7.1 | 55 | Supported (maintainer reported updated implementation working after UI compatibility fixes) |

NeoFilm `1.6.5` (build `52`), `1.6.6` (build `53`), and `1.7.1` (build `55`) are the supported targets for FilmCraft `v1.4.0`. Other versions are not supported.

## Scope & internal PairIP compatibility across NeoFilm versions

- `pairIpCompatibilityPatch` (`PairIpCompatibilityPatch.kt`) is an unnamed Morphe **internal patch** (`name == null`) included in both the `stable` and `candidate` bundles across `1.6.5` (build `52`), `1.6.6` (build `53`), and `1.7.1` (build `55`).
- Every user-facing FilmCraft patch (and `neofilmExtensionPatch`) depends on `pairIpCompatibilityPatch`, so it executes automatically whenever any FilmCraft patch is applied to `com.zerodev.neofilm` without appearing as a separate `[REQUIRED]` checkbox in Morphe Manager/Desktop or in `patches-list.json` (which lists only the 8 user-facing photography patches).
- Both the `stable` build (`./gradlew :patches:buildAndroid :patches:checkAndroidApi --no-daemon`) and the isolated `candidate` build (`-PneoFilmCandidate=true`) wire all eight photography patches and the internal startup compatibility patch to `1.6.5` (build `52`), `1.6.6` (build `53`), and `1.7.1` (build `55`).
- Because re-signing changes the APK signature, Google Play licensing and purchases (including Restore Purchases) can be affected on re-signed installations. FilmCraft does not unlock NeoFilm Pro or VIP entitlements.

## Multi-version ordinary patch architecture (`1.6.5` + `1.6.6` + `1.7.1`)

1. **Custom export filenames (`CustomExportFilenamesPatch.kt`):**
   - Uses runtime fingerprint detection (`CentralGalleryExportFingerprint.matchOrNull()`) rather than a compile-time flag, so one `.mpp` handles all three versions.
   - On `1.6.5`, hooks the monolithic `CentralGalleryExportFingerprint` (`pa/a.u`).
   - On `1.6.6` and `1.7.1`, hooks `ModularGalleryExportFingerprint` (`pa/a.E`), resolves the shared `ContentValues` album helper (`pa/a.f`), and patches entry stems (`galleryStem`, `rawStem`, `studioStem`) across JPEG, DNG (`pa/a.k`), and Studio (`pa/a.l`) exporters. On `1.7.1`, where `CameraManagerImpl$saveDngToMediaStore$2` was replaced by `CameraManagerImpl$launchDngGalleryExport$1`, verifies delegation into the hooked modular RAW exporter.
2. **Analog imperfections (`RenderEffectsPatch.kt`):**
   - On `1.6.5`/`1.6.6`, hooks the 3 render branches after `FilmToneEngine.applyDustAndScratches`.
   - On `1.7.1`, hooks the 3 corresponding post-optical-pass merge labels after `FilmToneEngine.access$applyOpticalPostPasses` right before `CustomRecipe.getFrameBorder()`.
3. **Customize camera feedback (`CustomizeCameraFeedbackPatch.kt`):**
   - Replaces `MechanicalHapticHelperFingerprint` with a clean `MutableMethod` body (`MutableMethodImplementation(1)`) invoking `performLiveHaptic(Landroid/view/View;)V` + `return-void`, removing legacy `try/catch` regions cleanly on `1.6.5`, `1.6.6`, and `1.7.1`.
4. **FilmCraft settings & Camera hardware info (`SettingsActionDispatcherPatch.kt`, `FilmCraftSettingsPatch.kt`, `CameraHardwareInfoPatch.kt`):**
   - Supports both 5-arg (`1.6.5`/`1.6.6`) and 6-arg (`1.7.1`) Compose `clickable` helpers, 3-arg and 5-arg `SettingsGroupCard`, 9-arg and enum-styled 7-arg badge pills (selecting the case-storing constructor), and dynamic `Modifier.Companion` resolution without hardcoded package prefixes.
   - On `1.6.5`/`1.6.6`, `Camera hardware info` hooks the About card `VERSION` row; on `1.7.1`, where the version display moved to the Settings footer (`NEOFILM  v1.7.1`), hooks that footer text to show the subtitle and open `CameraInfoDialog` on tap.
5. **Free-only mode (`FreeOnlyModePatch.kt`):**
   - Resolves `Compose Image`, `Spacer`, `Modifier`/`Alignment`, top-bar divider, and `PRO` pill structurally without hardcoded obfuscated package names or stale Compose group hashes, and deduplicates `CameraBodyFinish`/`ShutterSoundStyle` `getEntries()` hooks across both split (`1.6.5`/`1.6.6`) and unified (`1.7.1`) style carousels.
6. **Optional update reminder control & compatibility reporting (`UpdateReminder.kt` / `UpdateReminder.java`):**
   - Adds **Remind once per version** in **NeoFilm → Settings → FilmCraft → Updates & Compatibility**.
   - Hooks `AppUpdateService$checkForUpdatesIfNeeded$1.invokeSuspend` after resolving obfuscated `PlayUpdateInfo` field names from the 9-parameter constructor.
   - Skips repeat automatic reminders only when `fc_remind_once` is enabled, `dismissedKey` matches `AvailableAppUpdate.getDismissKey()`, and either `playUpdateInfo == null` (optional remote notice) or Play info is idle (`status` `0`/`4`), `availability == 2`, `!started`, and a flexible `PendingIntent` is present. Immediate/required flows, downloads, and pending installs are preserved; NeoFilm provides no security-release classification metadata, which is disclosed in the UI.

## Internal patch visibility and dependency design (Morphe feedback)

Following the Morphe Patches maintainer's recommendation, `pairIpCompatibilityPatch` is implemented as a Morphe **internal patch**:

1. **Dependency wiring:** All eight user-facing patches (`Analog imperfections`, `Camera hardware info`, `Custom export filenames`, `Customize camera feedback`, `FilmCraft Color Lab`, `FilmCraft settings`, `Free-only mode`, `Remember camera preferences`) and `neofilmExtensionPatch` declare `dependsOn(pairIpCompatibilityPatch)` via `featureDependencies(...)`, matching `renderEffectsPatch` and `settingsActionDispatcherPatch`.
2. **Hidden from selection UI & catalogs:** Because `pairIpCompatibilityPatch` omits `name`, `morphe-patcher` `2.5.0` (`PatchLoader.kt` / `Patch.kt`) assigns `declaredAs` internally (`nameUnnamedPatches()`), filters `it.name == null` out of `loadPatchesFromJar`, and still binds the bundle and executes the dependency automatically. `PatchListGenerator.kt` and `.github/workflows/ci.yml` emit the eight user-facing photography patches in both `patches-list.json` and `patches-list-candidate.json`.
3. **Transparency:** Repository documentation (`README.md`, `docs/COMPATIBILITY.md`, `docs/INSTALLATION.md`, `docs/HOOK_MAP.md`, `docs/PAIRIP_VALIDATION.md`) discloses that FilmCraft applies this required internal startup compatibility dependency on NeoFilm and explains its impact on signing and Google Play / Restore Purchases behavior.

[FilmCraft releases](https://github.com/Idoatelunch/NeoFilm-patches/releases)
