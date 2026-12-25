# Changelog

## [1.5.0](https://github.com/Idoatelunch/Craft/compare/v1.4.0...v1.5.0) (2026-12-19)

### ✨ New Features

* **craft:** unify FilmCraft and SongCraft into Craft release bundle ([ab27ecf](https://github.com/Idoatelunch/Craft/commit/ab27ecf4ec5bed184269bb603ac1b26f03b12b37))
* **spotify:** add SongCraft Mornye downloader for Spotify 9.2.4.2644 ([e90cfc9](https://github.com/Idoatelunch/Craft/commit/e90cfc9f6fafdba8ee96a243348ecdfa68f48109))

## [1.4.0](https://github.com/Idoatelunch/NeoFilm-patches/compare/v1.3.0...v1.4.0) (2026-12-06)

### ✨ New Features

* add NeoFilm 1.6.6 and 1.7.1 ordinary compatibility for v1.4.0 ([01d2d2c](https://github.com/Idoatelunch/NeoFilm-patches/commit/01d2d2c1ab6d0683c738818d1d595b2555f54809))
* prepare v1.3.5 dual NeoFilm 1.6.5/1.6.6 ordinary compatibility ([d29f259](https://github.com/Idoatelunch/NeoFilm-patches/commit/d29f2590df4f8fcbbf7f3e0a3be083bb9b750989))

### 🐛 Bug Fixes

* isolate stable and candidate mpp builds and harden export/mood hooks ([b294eca](https://github.com/Idoatelunch/NeoFilm-patches/commit/b294ecaabe1590c6f7e8a2148bc6eb26c1e51c20))

### FilmCraft v1.4.0 implementation notes

Adds multi-version NeoFilm `1.6.5` (build 52), `1.6.6` (build 53), and `1.7.1` (build 55) support for FilmCraft's eight ordinary photography and customization features:

- **Custom export filenames (`1.6.5` + `1.6.6` + `1.7.1`):** Auto-detects `1.6.5`'s monolithic `CentralGalleryExportFingerprint` (`pa.a.u`) vs. `1.6.6`/`1.7.1`'s modular `ModularGalleryExportFingerprint` (`pa.a.E`, shared album builder `pa.a.f`, RAW `pa.a.k`, and Studio `pa.a.l`) at patch time so one patch bundle supports all three app versions.
- **Analog imperfections & Color Lab (`1.6.5` + `1.6.6` + `1.7.1`):** Adapts render hooks for `1.7.1`'s post-optical-pass pipeline (`FilmToneEngine.access$applyOpticalPostPasses`) and hardens mood-selector hooks across versions.
- **Customize camera feedback:** Replaces `MechanicalHapticHelperFingerprint` method body cleanly via `MutableMethod` so legacy `try/catch` blocks cannot linger after the early return (`1.6.5`, `1.6.6`, and `1.7.1`).
- **Adaptive UI theming & `1.7.1` settings/footer hooks (`NeoFilmUiTheme`):** Matches NeoFilm's legacy (`1.6.5`/`1.6.6`) and modern (`1.7.1`) dialog styling, supports `1.7.1`'s Compose signatures and Settings footer hardware-info entry, and derives the in-app FilmCraft version directly from the Gradle build configuration.
- **Updates & Compatibility settings:** Adds runtime version/target status reporting (`Target`) and an opt-in **Remind once per version** toggle (`UpdateReminder`) that suppresses repeat optional reminders after tapping **Later** while preserving immediate/required Play Core flows, downloads, and pending installs.
- **Internal PairIP startup compatibility (all NeoFilm versions):** Converted `pairIpCompatibilityPatch` into an unnamed Morphe internal patch (`name == null`) wired as a dependency of every FilmCraft patch and `neofilmExtensionPatch` across `1.6.5` (52), `1.6.6` (53), and `1.7.1` (55) in both `stable` and `candidate` bundles, hiding it from Morphe's selection UI and `patches-list.json` while covering `1.7.1`'s `onLicenseCheckTimeout`, `startLicenseActivity`, `startErrorDialogActivity`, and `LicenseResponseHelper.validateResponse`.

## [FilmCraft 1.3.0](https://github.com/Idoatelunch/Craft/releases/tag/v1.3.0) (2026-11-28)

Initial public version, targeting NeoFilm 1.6.5 (build 52).

- **FilmCraft Color Lab:** Five original film looks in Camera and Darkroom, adjustable strength, warmth and fade, and three recipe slots.
- **Analog imperfections:** Subtle, Authentic and Expired profiles; adjustable color drift, dust and fibers, edge patina and vignette; 50% default master intensity.
- **FilmCraft settings:** In-app controls, saved preferences, reset and compatibility information.
- **Free-only mode:** Hide unavailable premium interface elements without unlocking paid features.
- **Camera feedback:** Adjustable shutter volume, pitch, reload sound and haptics.
- **Photo export:** Custom filename templates, gallery albums and JPEG quality.
- **Camera preferences:** Remember zoom and flash state.
- **Camera hardware info:** View and copy Camera2 diagnostics.

NeoFilm 1.6.6 was not supported in v1.3.0; support arrived in v1.4.0.

Earlier versions were private development builds. See the Git history for detailed development changes and [NOTICE](NOTICE) for upstream attribution.
