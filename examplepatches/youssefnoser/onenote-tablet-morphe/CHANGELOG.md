# Changelog

## [1.3.2](https://github.com/youssefnoser/onenote-tablet-morphe/compare/v1.3.1...v1.3.2) (2026-12-01)

### Features

* **Single Tablet Workspace patch:** Merged the 13 feature patches back into one default-on **OneNote Tablet Workspace** patch: adaptive sidebar, floating ribbon and ink tools, sync status, themed notebook and section dialogs, inline sidebar delete, shared page rename fix, lasso and stylus input, sharper PDF printouts, fullscreen, and navigation styling. **OneNote Non-Root Native** stays a separate patch and is pulled in automatically.
* Stylus-only drawing, fullscreen, sharper PDF printouts, and canvas keyboard suppression are now switches in the floating ribbon's Settings menu, all on by default.

### Bug Fixes

* Fixed builds patched without the adaptive sidebar losing the floating ribbon and any way back to the notebook list from the canvas.

## [1.3.1](https://github.com/youssefnoser/onenote-tablet-morphe/compare/v1.3.0...v1.3.1) (2026-12-01)

### Bug Fixes

* Fixed a startup crash (`VerifyError` in `ONMApplication.attachBaseContext`) caused by injecting the tablet runtime hook after the method had reused its `this` register; the hook now runs immediately after `super.attachBaseContext`.
* Fixed adaptive-sidebar hooks that read overwritten parameter registers before returning, which could fail verification or deliver the wrong activity/fragment.

## [1.3.0](https://github.com/youssefnoser/onenote-tablet-morphe/compare/v1.0.0...v1.3.0) (2026-12-01)

### Features

* **Modular feature patches:** Split the tablet workspace into 13 individually selectable patches (adaptive sidebar, notebook navigation styling, floating ribbon and ink tools, sync status indicators, notebook/section dialogs, shared page menu cleanup, single-confirmation sidebar delete, enhanced lasso gestures, stylus-only drawing, suppress canvas keyboard, sharper PDF printouts, and fullscreen workspace).
* **Multi-ABI non-root support:** Reimplemented **OneNote Non-Root Native** using symbol-based ELF scanning across `arm64-v8a`, `armeabi-v7a`, and `x86_64` for Microsoft OneNote `16.0.20625.20070` (with experimental support for newer versions).

### Bug Fixes & Improvements

* Cached reflective method lookups to eliminate per-touch reflection overhead during lasso and stylus input.
* Fixed silent failure when creating a notebook under an account without a unique ID.
* Tightened patch-time symbol fingerprinting to fail explicitly instead of falling back to heuristics, and pruned unused symbols and dead runtime fallbacks.

## [1.0.0](https://github.com/youssefnoser/onenote-tablet-morphe/releases/tag/v1.0.0) (2026-11-30)

### Features

* **OneNote Tablet Workspace:** Adaptive sidebar, floating ribbon, ink tools, stylus and canvas controls, notebook and section dialogs, sync indicators, and sharper PDF printouts.
* **OneNote Non-Root Native:** Non-root compatibility patches for Microsoft OneNote `16.0.20625.20070` (`1807431211`).
