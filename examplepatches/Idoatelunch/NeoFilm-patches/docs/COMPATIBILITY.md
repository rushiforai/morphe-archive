# Craft compatibility

## Unified v1.5.0 target matrix

| Patch family | Package | Exact version | Build | Input | Minimum Android | Status |
|---|---|---|---|---|---|---|
| FilmCraft | `com.zerodev.neofilm` | 1.6.5 | 52 | XAPK | 8.0 / API 26 | Supported, non-experimental |
| FilmCraft | `com.zerodev.neofilm` | 1.6.6 | 53 | XAPK | 8.0 / API 26 | Supported, non-experimental |
| FilmCraft | `com.zerodev.neofilm` | 1.7.1 | 55 | XAPK | 8.0 / API 26 | Supported, non-experimental |
| SongCraft | `com.spotify.music` | 9.2.4.2644 | 148916300 | APK (ARM64-v8a) | 7.0 / API 24 | Supported, non-experimental |

The SongCraft native engine is ARM64-only. A universal APK must contain the supported ARM64 target. The Spotify reference APK SHA-256 is `997b1abe9c5f47df677d3d2d8ec05d5333e968fa89f51cc1cddfc03aad7ec82c`. The version code and input type are part of the target definition; no other Spotify version is claimed compatible. Android API 24 is a declared minimum, not a tested OS matrix. The optional clone changes the output package, not the required input package. See [SongCraft technical notes](../spotify/README.md).

The [integration CI run](https://github.com/Idoatelunch/Craft/actions/runs/50514552177) passed, and the maintainer reports prior Galaxy A35 and Android 15 ARM64 emulator testing for SongCraft. The exact final unified Spotify APK launch and fresh NeoFilm patching regression were not recorded at the preparation checkpoint. Historical FilmCraft results below remain separate from the v1.5.0 integration verification.

## Historical FilmCraft released targets

FilmCraft **v1.4.0 was released December 6, 2026**, with the stable `patches-1.4.0.mpp` asset. It targets NeoFilm — Vintage Film Camera (`com.zerodev.neofilm`) on Android 8.0 (API 26) or newer.

| FilmCraft | NeoFilm | Target build | Support and device evidence |
|---|---|---:|---|
| v1.3.0 (historical) | 1.6.5 | 52 | Supported; exercised features reported passing on Samsung Galaxy A35 5G. |
| v1.4.0 | 1.6.5 | 52 | Supported; maintainer reported personal-device testing succeeded. |
| v1.4.0 | 1.6.6 | 53 | Supported; maintainer reported personal-device testing succeeded. |
| v1.4.0 | 1.7.1 | 55 | Supported; maintainer reported the updated implementation working after UI compatibility fixes. |

All eight user-facing photography patches in the [released v1.4.0 catalog](https://github.com/Idoatelunch/Craft/blob/v1.4.0/patches-list.json) declare these three exact targets, non-experimental, with minimum API 26. Other NeoFilm versions/builds are unsupported, including 1.7.0. The catalog declares version codes for its four architecture identifiers; this is not evidence of physical-device coverage on all architectures.

The runtime **Updates & Compatibility** panel reports Supported when the package, version name and build match an entry. An unmatched combination is Unverified. It does not certify APK integrity, licensing, feature behavior or device performance.

## Evidence and verification limits

| Evidence | What it establishes | What it does not establish |
|---|---|---|
| [Published v1.4.0 release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0), Dec 6 | Released stable bundle and announced 1.6.6/1.7.1 compatibility | Every runtime path tested |
| [Release catalog](https://github.com/Idoatelunch/Craft/blob/v1.4.0/patches-list.json) and [tagged source](https://github.com/Idoatelunch/Craft/tree/v1.4.0) | Declared targets, options, runtime defaults and version-specific hooks | OEM/Android-specific UI behavior, performance, purchase success |
| [Dec 6 CI](https://github.com/Idoatelunch/Craft/actions/runs/47631088971) and [release workflow](https://github.com/Idoatelunch/Craft/actions/runs/47631155842) | Successful workflow runs on the compatibility-change commit `01d2d2c` | Physical-device execution of every feature or independent audit of the binary asset |
| [Testing record](https://github.com/Idoatelunch/Craft/blob/v1.4.0/docs/TESTING.md) | Maintainer-reported personal-device results for all three v1.4.0 targets; historical v1.3.0 baseline checks | Individually logged v1.4.0 feature-by-feature or installation/purchase matrix |

The project documents host Color Lab/Analog tests, stable/candidate compilation and Android API 26 checks, and local stock-XAPK patch validation/dex audits. Host tests and synthetic render illustrations are not real-camera tests. The v1.4.0 source and catalog were reviewed for this documentation; the released binary was not independently rebuilt or run on a device during this review.

The following remain **not separately verified/documented for every v1.4.0 target**:

- Clean installation and same-signing-key upgrades from earlier FilmCraft versions, including photos, settings and recipe preservation (v1.3.0 had reported passing baseline tests).
- Every export path (Camera/Pro, RAW DNG, Darkroom, Studio, Collage), filename/sequence/album/extension behavior, compression and EXIF/GPS preservation.
- All sound/haptic variants, remembered zoom/flash, reset behavior and version-specific hardware shortcut/copy actions on every supported device.
- All Analog GPU/CPU render paths, native Color Lab selectors/exports and three recipe slots; all Free-only mode UI gates across screens and real entitlement states.
- Timed update-reminder dismissal, new-version keys, manual checks and immediate/in-progress update behavior.
- Purchases/Restore Purchases, additional devices, CPU architectures, Android versions and measured performance.

These are gaps in granular evidence, not known failures. See the [testing checklist](TESTING.md) for regression steps. Its legacy VERSION-row hardware check applies to 1.6.5/1.6.6; on 1.7.1 use the Settings footer instead.

## Version-specific behavior and navigation

| Area | NeoFilm 1.6.5 (52) | NeoFilm 1.6.6 (53) | NeoFilm 1.7.1 (55) |
|---|---|---|---|
| FilmCraft settings | FILMCRAFT → ◈ FilmCraft / ✦ OPEN | Same older layout | FILMCRAFT → FilmCraft / OPEN |
| Hardware diagnostics | FilmCraft → Camera hardware, or About & Support → VERSION | Same | FilmCraft → Camera hardware, or tap NEOFILM version footer at bottom of Settings |
| Photo export | Legacy gallery exporter | Modular gallery, album, RAW and Studio paths | Modular paths; RAW coroutine delegates to modular exporter |
| Analog imperfections | Pre-border hook after dust/scratches | Same structural family | Pre-border hook after optical post-pass merge |
| Free-only mode | Older split style carousels | Older split style carousels | Adapted to unified style carousels and updated Compose helpers |
| Color Lab, feedback and remembered preferences | Same documented user controls | Same documented user controls | Same documented user controls, adapted hooks where required |

These are source-confirmed routes and implementation differences, not claims that every screen was individually exercised. See the [user guide](USER_GUIDE.md) for all controls and reset behavior.

## Multi-version photography patch architecture

The following refers to the released source at tag `v1.4.0` (not current development work). Source paths are relative to `patches/src/main/kotlin/dev/filmcraft/patches/neofilm/` unless noted.

1. **Custom export filenames** (`export/CustomExportFilenamesPatch.kt`): Detects the legacy gallery exporter or modular exporter structurally, allowing one bundle for all three targets. The legacy path hooks the central gallery exporter; modular targets use shared album handling and file stems for gallery JPEG, RAW DNG and Studio. The 1.7.1 `launchDngGalleryExport` coroutine is checked for delegation to the modular RAW exporter. Direct Camera JPEG and Collage have separate naming/album hooks. JPEG compression is adjusted on the hooked gallery encoder, not guaranteed on the direct paths or RAW. Relative MediaStore album paths apply on Android 10+.
2. **Analog imperfections** (`shared/RenderEffectsPatch.kt`): 1.6.5/1.6.6 use the three post-dust/scratches render branches; 1.7.1 uses the corresponding optical-post-pass merge labels. The aging pass remains before the frame border. Authentic/50% is the recommended default; individual levels default to 100%.
3. **Customize camera feedback** (`feedback/CustomizeCameraFeedbackPatch.kt`): Hooks shutter/preview/reload sound and adapts the mechanical haptic helper across all three versions. The replacement uses a clean method body to avoid stale exception-region metadata; Android/OEM haptic constants determine the actual response.
4. **FilmCraft settings and Camera hardware info** (`settings/FilmCraftSettingsPatch.kt`, `shared/SettingsActionDispatcherPatch.kt`, `camerainfo/CameraHardwareInfoPatch.kt`): Resolves the different Compose clickable/group-card/badge signatures and Modifier companion structurally. Hardware diagnostics use the legacy About VERSION row when available, or the 1.7.1 footer fallback. Both open the same read-only Camera2 report. The settings panel conditionally displays installed feature sections and always includes Updates & Compatibility and About FilmCraft.
5. **Free-only mode** (`freeonly/FreeOnlyModePatch.kt`): Resolves Compose image/spacer/divider/premium pill hooks structurally and deduplicates hooks for split and unified style carousels. The runtime reads the actual Pro state and pauses UI filtering when a legitimate entitlement is observed; it does not grant one.
6. **FilmCraft Color Lab** (`colorlab/ColorLabPatch.kt`, `colorlab/NativeColorLab.kt`): Integrates five original stock IDs and generated LUTs with the native Camera and Darkroom film selectors. It is optional in Morphe and depends on FilmCraft settings. Render-path parity and every UI interaction remain subject to device testing.
7. **Remember camera preferences** (`preferences/RememberCameraPreferencesPatch.kt`): Hooks camera state and the native Reset All Settings action; remembered zoom/flash restore on cold launch within lens capabilities. Saving toggles apply immediately.
8. **Update reminder control**, part of FilmCraft settings (`settings/UpdateReminder.kt`, runtime `UpdateReminder.java`): **Remind once per version** defaults off. It skips repeat automatic optional reminders only when enabled, the dismissal key matches, and no Play update information exists (optional remote notice) or the Play information describes an idle, available, not-started flexible update with an intent present. Unknown reflection state does not suppress a reminder. Immediate/required, download and installation flows are intended to remain available. NeoFilm provides no security-release classification; this limitation is explicitly disclosed in the UI. This is not a ninth selectable patch.

## Internal startup dependency and signing

The released stable and isolated candidate builds target all three supported NeoFilm versions. FilmCraft contains an unnamed Morphe internal PairIP startup compatibility dependency (`PairIpCompatibilityPatch.kt`), shared by all eight public photography patches and the NeoFilm extension. It executes automatically when a FilmCraft feature is applied and is not a ninth checkbox or catalog entry. The release README reports that a re-signed test installation stopped at a Google Play licensing prompt without that component. The underlying implementation is not a user-facing feature or a guarantee of licensing success.

This dependency is disclosed here and in the [README](../README.md) and [installation guide](INSTALLATION.md). Re-signing changes the signing identity relative to the original app and may affect Google Play licensing and purchases, including Restore Purchases. FilmCraft's photography features do not unlock Pro or VIP entitlements. Purchase behavior remains incompletely verified. Use authorized installations and review [installation/data protection](INSTALLATION.md) before switching signing identities or uninstalling.

The public catalog contains exactly eight photography patches: Analog imperfections, Camera hardware info, Custom export filenames, Customize camera feedback, FilmCraft Color Lab, FilmCraft settings, Free-only mode and Remember camera preferences. Stable and candidate output isolation is a developer/build concern; the December 6 release asset is the stable distribution, not an upcoming candidate. See [testing](TESTING.md) for build and validation procedures. Do not manually edit the generated catalog.

## Sources and related documentation

- [v1.4.0 release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0) and [release comparison](https://github.com/Idoatelunch/Craft/compare/v1.3.0...v1.4.0)
- [v1.4.0 patch source](https://github.com/Idoatelunch/Craft/tree/v1.4.0/patches/src/main/kotlin/dev/filmcraft/patches/neofilm) and [runtime extension source](https://github.com/Idoatelunch/Craft/tree/v1.4.0/extensions/extension/src/main/java/dev/filmcraft/extension/neofilm)
- [User guide](USER_GUIDE.md), [installation](INSTALLATION.md), [testing](TESTING.md), [changelog](../CHANGELOG.md)
