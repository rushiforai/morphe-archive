## [1.18.4](https://github.com/0x11DFE/morphe-patches/compare/v1.18.3...v1.18.4) (2026-12-02)

### Bug Fixes

* **scene:** expiry-date option rejected every choice but the default ([e83774f](https://github.com/0x11DFE/morphe-patches/commit/e83774f3e5352c117aa515b1e3e03ce76099aa9b)), closes [#3](https://github.com/0x11DFE/morphe-patches/issues/3)

## [1.18.3](https://github.com/0x11DFE/morphe-patches/compare/v1.18.2...v1.18.3) (2026-11-24)

### Bug Fixes

* **galaxymaxhz:** anchor the launcher via the request executor class ([234ee65](https://github.com/0x11DFE/morphe-patches/commit/234ee6579278b85173611965ad934ff239aed054))

## [1.18.2](https://github.com/0x11DFE/morphe-patches/compare/v1.18.1...v1.18.2) (2026-11-23)

### Bug Fixes

* **galaxymaxhz:** escape the JSON quotes for the smali assembler ([2da8e84](https://github.com/0x11DFE/morphe-patches/commit/2da8e848121a4e4f1b6a057374537ed0a36914c6))

## [1.18.1](https://github.com/0x11DFE/morphe-patches/compare/v1.18.0...v1.18.1) (2026-11-23)

### Bug Fixes

* re-release pending Galaxy MaxHz changes ([67f025f](https://github.com/0x11DFE/morphe-patches/commit/67f025f5fdfd3241e8d0b288e57d2acd5d7f7515))

## [1.18.0](https://github.com/0x11DFE/morphe-patches/compare/v1.17.0...v1.18.0) (2026-11-23)

### New Features

* **galaxymaxhz:** support 9.2.1x and drop all baked version data ([b18688c](https://github.com/0x11DFE/morphe-patches/commit/b18688ccf899990656c046412fa1dd7d1691b453))

### Bug Fixes

* **galaxymaxhz:** compile against the real dexlib2 accessors ([98dfc4c](https://github.com/0x11DFE/morphe-patches/commit/98dfc4cea52f7cd205aa016f456c7cd7d56e8a2d))

## [1.17.0](https://github.com/0x11DFE/morphe-patches/compare/v1.16.0...v1.17.0) (2026-11-23)

### New Features

* **galaxymaxhz:** rewrite Unlock Premium as a fully offline unlock ([ab92a54](https://github.com/0x11DFE/morphe-patches/commit/ab92a54dd06f5388d9ed399318432178b64196ee))

### Bug Fixes

* **galaxymaxhz:** fingerprints, honest update check, drop stock-crash patch ([d25bcf5](https://github.com/0x11DFE/morphe-patches/commit/d25bcf56ae565502c0bba7885f811bce3896e44a))

## [1.16.0](https://github.com/0x11DFE/morphe-patches/compare/v1.15.0...v1.16.0) (2026-11-23)

### New Features

* **galaxymaxhz:** bake the device id salt per patch run ([cfe69bc](https://github.com/0x11DFE/morphe-patches/commit/cfe69bc57d1e4185c6305960a896dc36376d3cd1))

## [1.15.0](https://github.com/0x11DFE/morphe-patches/compare/v1.14.0...v1.15.0) (2026-11-23)

### New Features

* **galaxymaxhz:** add Randomise Device ID patch ([4dd7e15](https://github.com/0x11DFE/morphe-patches/commit/4dd7e154aead661a7480db59ed024431f753b6d6))

## [1.14.0](https://github.com/0x11DFE/morphe-patches/compare/v1.13.0...v1.14.0) (2026-11-23)

### New Features

* **galaxymaxhz:** add Unlock Premium patch for Galaxy MaxHz 9.2.0x ([e246f3d](https://github.com/0x11DFE/morphe-patches/commit/e246f3daeeed896b3a4921868ce562e4d577ae54))

## [1.13.0](https://github.com/0x11DFE/morphe-patches/compare/v1.12.9...v1.13.0) (2026-11-22)

### New Features

* **scene:** locate the daemon gate by instruction signature ([579bc79](https://github.com/0x11DFE/morphe-patches/commit/579bc7906493e7ddce42cfaee506cb05715dadf6)), closes [#1](https://github.com/0x11DFE/morphe-patches/issues/1)

## [1.12.9](https://github.com/0x11DFE/morphe-patches/compare/v1.12.8...v1.12.9) (2026-11-21)

### Bug Fixes

* **scene:** ignore daemon startup writes when arming the gate poker ([d6e6eb5](https://github.com/0x11DFE/morphe-patches/commit/d6e6eb56e7c276f603f351d2e60adb692304ca2f))

## [1.12.8](https://github.com/0x11DFE/morphe-patches/compare/v1.12.7...v1.12.8) (2026-11-21)

### Bug Fixes

* **scene:** make the gate poker verify its offsets at runtime ([861519c](https://github.com/0x11DFE/morphe-patches/commit/861519c0881ce5d569d72abe240b15f445fe18b4))

## [1.12.7](https://github.com/0x11DFE/morphe-patches/compare/v1.12.6...v1.12.7) (2026-11-21)

### Bug Fixes

* **scene:** correct the daemon ELF magic check types ([2bcea3b](https://github.com/0x11DFE/morphe-patches/commit/2bcea3bd9453424f70e7c8ed6be847561b767f27))
* **scene:** skip the gate poker on daemon builds with stale offsets ([5297508](https://github.com/0x11DFE/morphe-patches/commit/52975085b808764bc6fe4748efeb53813a682828))

### Updated App Support

* **scene:** support N1 2026.11 PreRelease 5 ([9f64461](https://github.com/0x11DFE/morphe-patches/commit/9f64461db66a752288dd8cb1cb349d563ca9d301))

## [1.12.6](https://github.com/0x11DFE/morphe-patches/compare/v1.12.5...v1.12.6) (2026-11-21)

### Bug Fixes

* **scene:** make the daemon gate poker idle-cheap ([06d39ce](https://github.com/0x11DFE/morphe-patches/commit/06d39cee8d4fe84a9febfd83fc2a586aa21f7d31))
* **scene:** repair the duplicated poker block in the patch source ([d094ca3](https://github.com/0x11DFE/morphe-patches/commit/d094ca3b46ed15603acb6ae467b1fbcf71e8a5b0))

## [1.12.5](https://github.com/0x11DFE/morphe-patches/compare/v1.12.4...v1.12.5) (2026-11-19)

### Bug Fixes

* shorten the Scene and Waypoint patch descriptions ([7e563b5](https://github.com/0x11DFE/morphe-patches/commit/7e563b575051e180b6bbdb5c135dbdf45479c729))

## [1.12.4](https://github.com/0x11DFE/morphe-patches/compare/v1.12.3...v1.12.4) (2026-11-18)

### Bug Fixes

* **mdproxy:** shorten the patch descriptions ([2e13e32](https://github.com/0x11DFE/morphe-patches/commit/2e13e32a62dad80a09a7f4d6b9927aa67063d0d3))

## [1.12.3](https://github.com/0x11DFE/morphe-patches/compare/v1.12.2...v1.12.3) (2026-11-18)

### Bug Fixes

* **mdproxy:** release cast fix and unit-agnostic fingerprints ([cc7ce33](https://github.com/0x11DFE/morphe-patches/commit/cc7ce33c4df361387cc340bd95844a0addc7e7eb))
* **scene:** discover the launcher resource instead of hardcoding res/Bp ([e07ba5f](https://github.com/0x11DFE/morphe-patches/commit/e07ba5fe206f32149c34ffb04c7bc62d122d3c44))

## [1.12.2](https://github.com/0x11DFE/morphe-patches/compare/v1.12.1...v1.12.2) (2026-11-18)

### Bug Fixes

* **mdproxy:** skip field references when extracting call sites from bytecode ([3181e26](https://github.com/0x11DFE/morphe-patches/commit/3181e26ba9f9840d5fc52df024eeca2456d0168a))

## [1.12.1](https://github.com/0x11DFE/morphe-patches/compare/v1.12.0...v1.12.1) (2026-11-18)

### Bug Fixes

* **mdproxy:** mirror instruction order in the rewarded-loader fingerprint ([75ef7a1](https://github.com/0x11DFE/morphe-patches/commit/75ef7a137e3f4e3006d5d507f928c146159f8807))

## [1.12.0](https://github.com/0x11DFE/morphe-patches/compare/v1.11.0...v1.12.0) (2026-11-18)

### New Features

* **mdproxy:** add unlimited time, ad removal and instant speed boost patches ([f544a5d](https://github.com/0x11DFE/morphe-patches/commit/f544a5da45a9bd3c12cd282c50e211c871bb7f0a))

### Bug Fixes

* **mdproxy:** escape $ in inner-class fingerprints, use public dexlib2 refs ([2b5916c](https://github.com/0x11DFE/morphe-patches/commit/2b5916c7affbabcc99b9ea2b06f398f8af45cb5a))

## [1.11.0](https://github.com/0x11DFE/morphe-patches/compare/v1.10.3...v1.11.0) (2026-11-18)

### New Features

* **scene:** unlock gated optional features; keep daemon gate open for the daemon's lifetime ([454bd38](https://github.com/0x11DFE/morphe-patches/commit/454bd38f8ef4ecd0c2183c6f032b59e04f0e79b0))

## [1.10.3](https://github.com/0x11DFE/morphe-patches/compare/v1.10.2...v1.10.3) (2026-11-18)

### Bug Fixes

* **scene:** adopt the launcher's CRLF line endings in the anchor ([5e7c0f2](https://github.com/0x11DFE/morphe-patches/commit/5e7c0f2d65454b083fa2214ea9cb2e02110f7a87))

## [1.10.2](https://github.com/0x11DFE/morphe-patches/compare/v1.10.1...v1.10.2) (2026-11-18)

### Bug Fixes

* align smali pin with patcher 2.4.0 (4220ae75f7) ([905446a](https://github.com/0x11DFE/morphe-patches/commit/905446a1507f2c94e930af4f02e1ab137ace3393))

## [1.10.1](https://github.com/0x11DFE/morphe-patches/compare/v1.10.0...v1.10.1) (2026-11-18)

### Bug Fixes

* **scene:** build against patcher 2.4.0 so res/Bp is reachable ([35d1a4e](https://github.com/0x11DFE/morphe-patches/commit/35d1a4e59300ddc76ac713a842ce7a4d7d4a7516))
* **scene:** use resourceFile for the raw res/Bp entry ([ac44c1d](https://github.com/0x11DFE/morphe-patches/commit/ac44c1d9544ebe2563b22686561fd3feeab932de))

## [1.10.0](https://github.com/0x11DFE/morphe-patches/compare/v1.9.1...v1.10.0) (2026-11-18)

### New Features

* **scene:** add Daemon gate bypass patch ([d76aa8c](https://github.com/0x11DFE/morphe-patches/commit/d76aa8c6c63b0a4a6a2aaaa7c2aa95d60432e6ac))

## [1.9.1](https://github.com/0x11DFE/morphe-patches/compare/v1.9.0...v1.9.1) (2026-11-16)

### Bug Fixes

* stub activation request so identity changes cannot pop the trial-expired dialog ([b64702b](https://github.com/0x11DFE/morphe-patches/commit/b64702b7c3ea9b5cdd384dcaabb737e03cf5f77d))

## [1.9.0](https://github.com/0x11DFE/morphe-patches/compare/v1.8.0...v1.9.0) (2026-11-16)

### New Features

* spoof device SN at the collector, jitter expiry timestamp ([d6ef093](https://github.com/0x11DFE/morphe-patches/commit/d6ef0932a7b6ac3ce5381fc03bf9ec1255c6293d))

## [1.8.0](https://github.com/0x11DFE/morphe-patches/compare/v1.7.1...v1.8.0) (2026-11-16)

### New Features

* build spoofed constants at runtime from random fragments ([3c0098f](https://github.com/0x11DFE/morphe-patches/commit/3c0098f7272fcb9410f9b43102b85d967359e1b3))

## [1.7.1](https://github.com/0x11DFE/morphe-patches/compare/v1.7.0...v1.7.1) (2026-11-16)

### Bug Fixes

* disambiguate signature MD5 fingerprint from kr-script cache hasher ([35c303e](https://github.com/0x11DFE/morphe-patches/commit/35c303e39ebb35d178f0d6abb828e92c77050f94))
* import methodCall filter helper ([b5eb807](https://github.com/0x11DFE/morphe-patches/commit/b5eb8074ef3340bca96b0532caf52073837cb6af))

## [1.7.0](https://github.com/0x11DFE/morphe-patches/compare/v1.6.0...v1.7.0) (2026-11-16)

### New Features

* locate obfuscated Scene targets by fingerprint instead of class names ([66a283e](https://github.com/0x11DFE/morphe-patches/commit/66a283e2dc0ae0f93328c7b9f132939582032229))

## [1.6.0](https://github.com/0x11DFE/morphe-patches/compare/v1.5.0...v1.6.0) (2026-11-16)

### New Features

* split random device ID into a standalone Scene patch ([f1674f1](https://github.com/0x11DFE/morphe-patches/commit/f1674f114f25cbe07453e9d86d92120e11048a69))

## [1.5.0](https://github.com/0x11DFE/morphe-patches/compare/v1.4.0...v1.5.0) (2026-11-16)

### New Features

* Scene random device ID option, default expiry 2077-01-01, APK download sources ([34372d2](https://github.com/0x11DFE/morphe-patches/commit/34372d2330c14cbb38ebbaa9b4ab36dd7db32c6e))

### Bug Fixes

* nullable boolean option check compiles ([fe7ec75](https://github.com/0x11DFE/morphe-patches/commit/fe7ec758c8f096b49af84cc59735b98fb1fef547))

## [1.4.0](https://github.com/0x11DFE/morphe-patches/compare/v1.3.0...v1.4.0) (2026-11-16)

### New Features

* Scene unlock expiry-date option and 2026.11 PreRelease 2 support ([bafbe78](https://github.com/0x11DFE/morphe-patches/commit/bafbe78743817987fae4e2a6e86fc6adb70732f5))

## [1.3.0](https://github.com/0x11DFE/0x11dfe-morphe-patches/compare/v1.2.4...v1.3.0) (2026-11-16)

### New Features

* add Scene N1 unlock (license state, type and signature spoof) ([a31b694](https://github.com/0x11DFE/0x11dfe-morphe-patches/commit/a31b69480df7f3c7f0b8709e0a4d3f076f27158c))

## [1.2.4](https://github.com/0x11DFE/waypoint-morphe-patches/compare/v1.2.3...v1.2.4) (2026-11-16)

### Bug Fixes

* package-scope the three patches to Waypoint 1.10.1 so it lists in the Morphe catalog ([ddc48fd](https://github.com/0x11DFE/waypoint-morphe-patches/commit/ddc48fd393f026f3eafbe1d152fd018fc8b60243))

## [1.2.3](https://github.com/0x11DFE/waypoint-morphe-patches/compare/v1.2.2...v1.2.3) (2026-11-16)

### Bug Fixes

* declare universal patches default false ([7948402](https://github.com/0x11DFE/waypoint-morphe-patches/commit/7948402d2da38d43acce3ada033371eae6c732c3))

## [1.2.2](https://github.com/0x11DFE/waypoint-morphe-patches/compare/v1.2.1...v1.2.2) (2026-11-16)

### Bug Fixes

* migrate to official Morphe semantic-release pipeline ([fc639fd](https://github.com/0x11DFE/waypoint-morphe-patches/commit/fc639fd84b0361f2ec6d68d467bf2fe61c43d6d6))

# Changelog

## 1.2.1

- fix: restore version (gradle.properties was empty), derive bundle URL from artifact

## 1.2.0

- v1.2.0: unpin versions, add paywall pattern derivation script

## 1.1.0

- feat: skip onboarding paywall (bundle byte patch)
- fix: use rawResourcePatch + get() API for bundle byte patch

## 1.0.0

- Waypoint 1.10.1: Unlock Waypoint Pro + Disable PairIP license check
