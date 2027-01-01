## [1.2.1](https://github.com/ItsArhamRiaz/PatchCore-Patches/compare/v1.2.0...v1.2.1) (2026-12-31)

### 🚀 Updated App Support

* update Nusuk support to 17.8.2 ([ba79390](https://github.com/ItsArhamRiaz/PatchCore-Patches/commit/ba79390817c18faa550a20f049da391cb731451d))

## [1.2.0](https://github.com/ItsArhamRiaz/PatchCore-Patches/compare/v1.1.0...v1.2.0) (2026-12-29)

### ✨ New Features

* **Nusuk (`com.moh.nusukapp` v17.8.1)** — Combined patch bundle with all 7 patches ([0e3e854](https://github.com/ItsArhamRiaz/PatchCore-Patches/commit/0e3e8542973925f5833ba1728c7dde3d51fca53f))
  * **Disable analytics** — Stops analytics and telemetry collection from Firebase Analytics, Crashlytics, ContentSquare/Heap, Facebook AppEvents and Adjust while keeping the app and Facebook Login working.
  * **Google login via MicroG** — Routes Nusuk's Google sign-in through Morphe MicroG RE 8.0+ (`app.morphe.android.gms`) instead of Google Play Services.
  * **Disable root detection** — Forces Nusuk's root/device check to report an unrooted device and neutralizes the AppProtectionGuard block actions.
  * **Disable exact alarm prompt** — Prevents Nusuk from redirecting to Android exact alarm or app info settings on every launch.
  * **Disable notification permission prompt** — Prevents Nusuk from repeatedly prompting to enable notifications on launch.
  * **Disable calendar permission sheet** — Hides the in-app calendar permission bottom sheet prompt.
  * **Disable permission required sheet** — Hides the "Permission Required" bottom sheet prompting to open Settings.

## [1.1.0](https://github.com/ItsArhamRiaz/PatchCore-Patches/compare/v0.1.0...v1.1.0) (2026-12-24)

### ✨ Features

* **Nusuk (`com.moh.nusukapp` v17.8.1)** — Combined patches ([1907ed1](https://github.com/ItsArhamRiaz/PatchCore-Patches/commit/1907ed10e4cc41f733397aa89bb06bca27e830d7))
  * **Disable root detection** — Forces Nusuk's root/device check to report an unrooted device and neutralizes the AppProtectionGuard block actions.
  * **Disable exact alarm prompt** — Prevents Nusuk from redirecting to Android exact alarm or app info settings on every launch.
  * **Disable notification permission prompt** — Prevents Nusuk from repeatedly prompting to enable notifications on launch.
  * **Disable calendar permission sheet** — Hides the in-app calendar permission bottom sheet prompt.
  * **Disable permission required sheet** — Hides the "Permission Required" bottom sheet prompting to open Settings.

## [0.1.2](https://github.com/ItsArhamRiaz/PatchCore-Patches/compare/v0.1.1...v0.1.2) (2026-12-24)

### 🐛 Bug Fixes

* update patches-list.json for v0.1.0 ([4c6a82a](https://github.com/ItsArhamRiaz/PatchCore-Patches/commit/4c6a82aed3865b914ff38bbfc9642a61271a351a))

## [0.1.1](https://github.com/ItsArhamRiaz/PatchCore-Patches/compare/v0.1.0...v0.1.1) (2026-12-24)

### 🐛 Bug Fixes

* populate patches-bundle.json for v0.1.0 release ([bbef389](https://github.com/ItsArhamRiaz/PatchCore-Patches/commit/bbef389af1a42a2842034c61aea5466db2b3d7fc))
