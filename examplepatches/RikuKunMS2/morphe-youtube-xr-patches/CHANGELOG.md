## [1.1.0](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/compare/v1.0.1...v1.1.0) (2026-12-29)

### 🐛 Bug Fixes

* grant the Accounts permission at install so auto sign-in works
    The patched app needs its OWN GET_ACCOUNTS (runtime) permission for microG's  
    auth-accounts provider gate to pass and enumerate the account. GET_ACCOUNTS is  
    dangerous/runtime, so a plain install never grants it and … ([5c66682](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/commit/5c66682eb03ec0a7cf54b2e02fc66689687c5fe7))

### ✨ New Features

* support YouTube XR 1.94.08
    The 2026-12 store update rotated every name-bound XR anchor. Each is now  
    carried in a per-version name table (a version without a table entry fails  
    the patch run loudly rather than half-applying): ([bbd9741](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/commit/bbd9741e3fa44c2c1ddda6d6e930ad2a93f8e345))


### 📱 Supported app versions

This release patches **YouTube XR 1.94.08** and **1.91.10** (Android XR). Any other app version is skipped by the patcher, not failed -- see docs/VERSIONING.md in the repository.

## [1.0.1](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/compare/v1.0.0...v1.0.1) (2026-12-10)

### 🐛 Bug Fixes

* release pipeline for a main-only repo
    .releaserc.js: branches = ['main'] (the develop prerelease entry is a ([df88ca6](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/commit/df88ca63ca069dcd8fab6a9605b99a519dac957e))


### 📱 Supported app versions

This release patches **YouTube XR 1.91.10** (Android XR). Any other app version is skipped by the patcher, not failed -- see docs/VERSIONING.md in the repository.

## 1.0.0 (2026-12-10)

### 🐛 Bug Fixes

* CI gates for a fresh repo
    audit-patched-apk self-test: the four XR default-on patches (microG ([405423a](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/commit/405423a55c797c91001ffe2caa97bebcf1ddb068))

### ✨ New Features

* YouTube XR patch bundle 1.0.0 for Morphe
    Patches for the Android XR build of YouTube  
    (com.google.android.apps.youtube.xr), pinned to 1.91.10 and verified on  
    an Android XR headset: sign-in, home/subscriptions feeds and playback. ([925ccf6](https://github.com/RikuKunMS2/morphe-youtube-xr-patches/commit/925ccf6218172a3d6e7aa056b925ac74892012f2))


### 📱 Supported app versions

This release patches **YouTube XR 1.91.10** (Android XR). Any other app version is skipped by the patcher, not failed -- see docs/VERSIONING.md in the repository.
