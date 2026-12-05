## [1.2.0](https://github.com/ShortEnigma0/expertraw-morphe-patches/compare/v1.1.1...v1.2.0) (2026-12-04)

### ✨ New Features

* **expertraw:** add "Enable Astro portrait" patch ([efd43ae](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/efd43ae9e0a93aa5031bd36e6351d4676f38bca5))

## [1.1.1](https://github.com/ShortEnigma0/expertraw-morphe-patches/compare/v1.1.0...v1.1.1) (2026-11-30)

### 🐛 Bug Fixes

* **expertraw:** exempt hidden APIs so re-signed app does not crash on start ([86e7bcd](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/86e7bcd442b6f22348d55f798222909af14a71f8))
* **standalone-patcher:** exempt hidden APIs at app start ([8d9f2cd](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/8d9f2cd7e4ba4169ad126e51cabfe97206aa519e))
* **standalone-patcher:** match isExternalStorageManager across .line directives ([e2b3d1d](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/e2b3d1d227e91d785561c2ceb3437d4468efd9e8))

## [1.1.0](https://github.com/ShortEnigma0/expertraw-morphe-patches/compare/v1.0.3...v1.1.0) (2026-11-11)

### ✨ New Features

* **expertraw:** auto-prompt for storage permission and confirm app restart on toggle ([99eb954](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/99eb95494fcefdcd5d6ffa1ca0cfc76ac34be344))
* Strip universal patches and bump version to 1.0.4 ([c906738](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/c9067386b27623f9167529e6189d2c29e56c6838))

# Changelog

All notable changes to this project will be documented in this file.

## [1.0.4](https://github.com/ShortEnigma0/expertraw-morphe-patches/compare/v1.0.3...v1.0.4) (2026-11-11)

### 🔧 Improvements

* Strip universal and unused patches and resources to minimize bundle size
* Add runtime "All files access" storage permission prompt without requiring manual ADB command
* Add One UI restart app confirmation dialog when toggling "Disable post-processing"
* Add comprehensive DMCA compliance policy, trademark notices, and legal disclaimers

## [1.0.3](https://github.com/ShortEnigma0/expertraw-morphe-patches/compare/v1.0.2...v1.0.3) (2026-11-10)

### 🐛 Bug Fixes

* Name the patch bundle Short Enigma Patches ([db39554](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/db3955414d5ffda7d0d7e3fe28b49ca26978799c))

## [1.0.2](https://github.com/ShortEnigma0/expertraw-morphe-patches/compare/v1.0.1...v1.0.2) (2026-11-10)

### 🐛 Bug Fixes

* Sign patch bundles with this repository's own key ([365d1d5](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/365d1d576975beb0b24492082b0113050e3824a5))

## [1.0.1](https://github.com/ShortEnigma0/expertraw-morphe-patches/compare/v1.0.0...v1.0.1) (2026-11-10)

### 🐛 Bug Fixes

* **Disable post-processing:** Mention restarting the app in the switch description ([986c6fc](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/986c6fce7d0bf482a18af9d1db6ca5b042dd0ba3))

## [1.0.0](https://github.com/ShortEnigma0/expertraw-morphe-patches/releases/tag/v1.0.0) (2026-11-10)

### ✨ Features

* **Expert RAW:** Add `Disable post-processing` patch to take single unmerged frames without computational delay ([2a4850c](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/2a4850c74cb82420958dbf436d538eec6bf130c0))
* **Expert RAW:** Add `Samsung signature compatibility` patch to enable running re-signed APKs on stock Galaxy devices ([2a4850c](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/2a4850c74cb82420958dbf436d538eec6bf130c0))
* Add standalone Python + Smali patcher for patching APKs directly without Morphe Manager ([a9b58b0](https://github.com/ShortEnigma0/expertraw-morphe-patches/commit/a9b58b06548f07ad34eb89e65840d5138122d25c))
