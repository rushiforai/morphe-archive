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
