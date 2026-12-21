## [1.58.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.57.1...v1.58.0) (2026-12-20)

### ✨ New Features

* **pixel-camera:** develop the shot RAW on the ISP while HDR+ runs ([#75](https://github.com/sofianeO1/euthopiar-patches/issues/75)) ([ceccb43](https://github.com/sofianeO1/euthopiar-patches/commit/ceccb436b163aa0ce16c8b23fc790b80fb96af8c))

## [1.57.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.57.0...v1.57.1) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** keep the ISP for tele and ultrawide in low light ([#74](https://github.com/sofianeO1/euthopiar-patches/issues/74)) ([6b963da](https://github.com/sofianeO1/euthopiar-patches/commit/6b963daeb077e1a589d6c3889a17a0bd3b17eada))

## [1.57.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.56.1...v1.57.0) (2026-12-19)

### ✨ New Features

* **pixel-camera:** develop on the ISP only in good light ([#73](https://github.com/sofianeO1/euthopiar-patches/issues/73)) ([18a4adf](https://github.com/sofianeO1/euthopiar-patches/commit/18a4adf23c52c5948477b7c0247796321c5cfc67))

## [1.56.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.56.0...v1.56.1) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** request the full-resolution tele as RAW10 ([#72](https://github.com/sofianeO1/euthopiar-patches/issues/72)) ([c41ecbb](https://github.com/sofianeO1/euthopiar-patches/commit/c41ecbb687a253edf1ff3dd778fad330c8c90f28))

## [1.56.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.7...v1.56.0) (2026-12-19)

### ✨ New Features

* **pixel-camera:** full-resolution tele through a physical RAW stream (tele_full, off by default) ([#71](https://github.com/sofianeO1/euthopiar-patches/issues/71)) ([2cb70de](https://github.com/sofianeO1/euthopiar-patches/commit/2cb70de00d49b02b0f76ba0662d06d644a6cb5a1))

## [1.55.7](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.6...v1.55.7) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** develop tele and ultrawide shots on the ISP with the right CFA ([#70](https://github.com/sofianeO1/euthopiar-patches/issues/70)) ([e79aa8a](https://github.com/sofianeO1/euthopiar-patches/commit/e79aa8af6a7da58577c42216116bdf34d4cdd035))

## [1.55.6](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.5...v1.55.6) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** start the zoom at true 1x ([#69](https://github.com/sofianeO1/euthopiar-patches/issues/69)) ([1c7940b](https://github.com/sofianeO1/euthopiar-patches/commit/1c7940bf165dbc8af92bbcd89d45a51bb8a5e05c))

## [1.55.5](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.4...v1.55.5) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** convert only the logical RGGB CFA, with a fresh active camera ([#68](https://github.com/sofianeO1/euthopiar-patches/issues/68)) ([36f140d](https://github.com/sofianeO1/euthopiar-patches/commit/36f140d3b457ae6caaf664a033a9f4d4571c4bf2)), closes [#63](https://github.com/sofianeO1/euthopiar-patches/issues/63)

## [1.55.4](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.3...v1.55.4) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** use the active physical camera's CFA for tele/ultrawide shots ([#67](https://github.com/sofianeO1/euthopiar-patches/issues/67)) ([d6155e8](https://github.com/sofianeO1/euthopiar-patches/commit/d6155e81d381ac1523cacb96c6c66b2041a9696c)), closes [#63](https://github.com/sofianeO1/euthopiar-patches/issues/63)

## [1.55.3](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.2...v1.55.3) (2026-12-19)

### 🔧 Improvements

* **pixel-camera:** cut 1.6 s of idle waits from ISP develop ([#66](https://github.com/sofianeO1/euthopiar-patches/issues/66)) ([4347d0c](https://github.com/sofianeO1/euthopiar-patches/commit/4347d0c0840ab787a831a20fcb56c42fe2ba3db5)), closes [#63](https://github.com/sofianeO1/euthopiar-patches/issues/63)

## [1.55.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.1...v1.55.2) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** find the shot result nested in the HDR+ wrapper for ISP develop ([#65](https://github.com/sofianeO1/euthopiar-patches/issues/65)) ([cd2cb30](https://github.com/sofianeO1/euthopiar-patches/commit/cd2cb30c4eb510694488d0d2f08fbee0f007f7dd))

## [1.55.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.55.0...v1.55.1) (2026-12-19)

### 🐛 Bug Fixes

* **pixel-camera:** keep the HDR+ shot result for ISP develop ([#64](https://github.com/sofianeO1/euthopiar-patches/issues/64)) ([a1b3803](https://github.com/sofianeO1/euthopiar-patches/commit/a1b38036ff9aa2a819f7e8862f0740aa00f28b51))

## [1.55.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.54.1...v1.55.0) (2026-12-15)

### ✨ New Features

* **pixel-camera:** develop the HDR+ merged RAW on the Snapdragon ISP ([#62](https://github.com/sofianeO1/euthopiar-patches/issues/62)) ([fccbb1a](https://github.com/sofianeO1/euthopiar-patches/commit/fccbb1ac7f136bd178f914f0de60f1720e970b24))

## [1.54.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.54.0...v1.54.1) (2026-12-15)

### 🐛 Bug Fixes

* **pixel-camera:** keep the driver's illuminant order in the calibration ([#61](https://github.com/sofianeO1/euthopiar-patches/issues/61)) ([20a3499](https://github.com/sofianeO1/euthopiar-patches/commit/20a3499bce1e30845d692f1c6f8cc90ce986c54d))

## [1.54.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.53.1...v1.54.0) (2026-12-15)

### ✨ New Features

* **pixel-camera:** OnePlus color calibration for HDR+ ([#60](https://github.com/sofianeO1/euthopiar-patches/issues/60)) ([4a04eac](https://github.com/sofianeO1/euthopiar-patches/commit/4a04eacf31693485fe3ae2e6dc11c74685930a8e))

## [1.53.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.53.0...v1.53.1) (2026-12-15)

### 🐛 Bug Fixes

* **tools:** correct meaning of the offline configure fields ([#59](https://github.com/sofianeO1/euthopiar-patches/issues/59)) ([c917b34](https://github.com/sofianeO1/euthopiar-patches/commit/c917b34d4fa9248fb0fd057d12f2c3f289e1a1ff))

## [1.53.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.52.0...v1.53.0) (2026-12-15)

### ✨ New Features

* **tools:** offline_test can send real camera metadata ([#58](https://github.com/sofianeO1/euthopiar-patches/issues/58)) ([4c29c49](https://github.com/sofianeO1/euthopiar-patches/commit/4c29c4961bad622ab5721b8d3c5a6f68bb42ca34))

## [1.52.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.51.2...v1.52.0) (2026-12-15)

### ✨ New Features

* **tools:** native offline ISP test (first real request) ([#57](https://github.com/sofianeO1/euthopiar-patches/issues/57)) ([a25e675](https://github.com/sofianeO1/euthopiar-patches/commit/a25e675e8ca54f3a5d09d59d78233bf9c5bd26fb))

## [1.51.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.51.1...v1.51.2) (2026-12-15)

### 🐛 Bug Fixes

* **pixel-camera:** configureOfflineSession takes only the info parcelable ([#56](https://github.com/sofianeO1/euthopiar-patches/issues/56)) ([5d6efd7](https://github.com/sofianeO1/euthopiar-patches/commit/5d6efd7165fb80ea548b84b03fda1a07e3040b48))

## [1.51.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.51.0...v1.51.1) (2026-12-15)

### 🐛 Bug Fixes

* **pixel-camera:** answer INTERFACE_TRANSACTION in the offline callback ([#55](https://github.com/sofianeO1/euthopiar-patches/issues/55)) ([4cc9a1d](https://github.com/sofianeO1/euthopiar-patches/commit/4cc9a1d232e6707510855a4f10b990b281780bfc))

## [1.51.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.50.0...v1.51.0) (2026-12-15)

### ✨ New Features

* **pixel-camera:** offline session open/configure/close test ([#54](https://github.com/sofianeO1/euthopiar-patches/issues/54)) ([28f2c1f](https://github.com/sofianeO1/euthopiar-patches/commit/28f2c1f8922fb1b8536b7e41d858b5fc536086d4))

## [1.50.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.49.1...v1.50.0) (2026-12-15)

### ✨ New Features

* **pixel-camera:** probe for the Snapdragon offline camera service ([#52](https://github.com/sofianeO1/euthopiar-patches/issues/52)) ([2ea5bbc](https://github.com/sofianeO1/euthopiar-patches/commit/2ea5bbc179306b442c53ebc0d878d31d99957ca3))

## [1.49.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.49.0...v1.49.1) (2026-12-15)

### 🐛 Bug Fixes

* **pixel-camera:** skip invalid frames before BurstCurator (5x crash) ([#51](https://github.com/sofianeO1/euthopiar-patches/issues/51)) ([052c0db](https://github.com/sofianeO1/euthopiar-patches/commit/052c0db87782b825d729ef14b9c6d4e930c2216f))

## [1.49.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.48.0...v1.49.0) (2026-12-15)

### ✨ New Features

* **pixel-camera:** Snapdragon session mode like the OnePlus camera ([#50](https://github.com/sofianeO1/euthopiar-patches/issues/50)) ([f40e28a](https://github.com/sofianeO1/euthopiar-patches/commit/f40e28a4f81b39073e48a890596420cd5d4f131d))

## [1.48.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.47.0...v1.48.0) (2026-12-15)

### ✨ New Features

* **pixel-camera:** test knobs for colors and driver keys ([#49](https://github.com/sofianeO1/euthopiar-patches/issues/49)) ([9919cae](https://github.com/sofianeO1/euthopiar-patches/commit/9919cae485dd47c4144e9514ae095f1a7b1cb287))

## [1.47.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.46.2...v1.47.0) (2026-12-15)

### ✨ New Features

* **pixel-camera:** runtime override of the tele color filter order ([#48](https://github.com/sofianeO1/euthopiar-patches/issues/48)) ([2ed7f89](https://github.com/sofianeO1/euthopiar-patches/commit/2ed7f89a1b697fc4ce5709a6e58133c2c9867255))

## [1.46.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.46.1...v1.46.2) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** use the shooting physical camera's color data for HDR+ ([#47](https://github.com/sofianeO1/euthopiar-patches/issues/47)) ([e44300d](https://github.com/sofianeO1/euthopiar-patches/commit/e44300d99da997a519a92ba014a30f735e3036be))

## [1.46.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.46.0...v1.46.1) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** swap red/blue CFA for tele, register zoom_ratio key ([#46](https://github.com/sofianeO1/euthopiar-patches/issues/46)) ([0dadff1](https://github.com/sofianeO1/euthopiar-patches/commit/0dadff1f8fcfc92feab1f333963e48295d1f798f)), closes [#44](https://github.com/sofianeO1/euthopiar-patches/issues/44)

## [1.46.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.45.1...v1.46.0) (2026-12-14)

### ✨ New Features

* **pixel-camera:** optional OnePlus-style zoom ratio ([#45](https://github.com/sofianeO1/euthopiar-patches/issues/45)) ([aa5320f](https://github.com/sofianeO1/euthopiar-patches/commit/aa5320f1a1776d28a5b59fb9211192987fbe2014))

## [1.45.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.45.0...v1.45.1) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** clamp SF settings, add dump command, softer white balance scale ([#44](https://github.com/sofianeO1/euthopiar-patches/issues/44)) ([effe133](https://github.com/sofianeO1/euthopiar-patches/commit/effe13345abcab879367ebf49826acfb19d2ee10))

## [1.45.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.44.0...v1.45.0) (2026-12-14)

### ✨ New Features

* **pixel-camera:** SF patches settings screen and runtime toggles ([#43](https://github.com/sofianeO1/euthopiar-patches/issues/43)) ([7dc70b4](https://github.com/sofianeO1/euthopiar-patches/commit/7dc70b48307c9139c686e524894ff0a86f458a00))

## [1.44.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.43.1...v1.44.0) (2026-12-14)

### ✨ New Features

* **pixel-camera:** sharp, then blur, sparkles, then gradual unblur ([#42](https://github.com/sofianeO1/euthopiar-patches/issues/42)) ([322dfae](https://github.com/sofianeO1/euthopiar-patches/commit/322dfaecf3b4beb3d67c7e3d73799f455c7388a9))

## [1.43.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.43.0...v1.43.1) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** no double animation and no framing jump when opening ([#41](https://github.com/sofianeO1/euthopiar-patches/issues/41)) ([9adf32b](https://github.com/sofianeO1/euthopiar-patches/commit/9adf32b4055b5c653a7f39e7775196cec0b3763a))

## [1.43.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.42.0...v1.43.0) (2026-12-14)

### ✨ New Features

* **pixel-camera:** one short open sequence for every photo ([#40](https://github.com/sofianeO1/euthopiar-patches/issues/40)) ([e407d38](https://github.com/sofianeO1/euthopiar-patches/commit/e407d386a2daaa65684c7213326599a8b0715e7b))

## [1.42.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.41.4...v1.42.0) (2026-12-14)

### ✨ New Features

* **pixel-camera:** open ready photos with a grow-from-thumbnail animation ([#39](https://github.com/sofianeO1/euthopiar-patches/issues/39)) ([b0b1cee](https://github.com/sofianeO1/euthopiar-patches/commit/b0b1cee85adaa75c88685e1998f40a6e0ac00944))

## [1.41.4](https://github.com/sofianeO1/euthopiar-patches/compare/v1.41.3...v1.41.4) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** keep HDR+ metadata, Ultra HDR and Motion Photo in AI photos ([#38](https://github.com/sofianeO1/euthopiar-patches/issues/38)) ([ec6f109](https://github.com/sofianeO1/euthopiar-patches/commit/ec6f1095fc8b666527c37077809ec02db8fc5f8a))

## [1.41.3](https://github.com/sofianeO1/euthopiar-patches/compare/v1.41.2...v1.41.3) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** save AI photos and convert the tele crop ourselves ([#37](https://github.com/sofianeO1/euthopiar-patches/issues/37)) ([6666928](https://github.com/sofianeO1/euthopiar-patches/commit/66669289988e356d5a0955d4c869fd79cb9a093a))

## [1.41.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.41.1...v1.41.2) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** give HDR+ the tele own crop region ([#36](https://github.com/sofianeO1/euthopiar-patches/issues/36)) ([b86a36a](https://github.com/sofianeO1/euthopiar-patches/commit/b86a36af9b3b93e5d74a12a8ebdb45988243e5da))

## [1.41.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.41.0...v1.41.1) (2026-12-14)

### 🐛 Bug Fixes

* **pixel-camera:** keep real detail in AI zoom ([#35](https://github.com/sofianeO1/euthopiar-patches/issues/35)) ([a3defa2](https://github.com/sofianeO1/euthopiar-patches/commit/a3defa2906260bf2d702d80cbb96459503dad6aa))

## [1.41.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.40.0...v1.41.0) (2026-12-14)

### ✨ New Features

* **pixel-camera:** run AI enhancement on the Hexagon NPU ([#34](https://github.com/sofianeO1/euthopiar-patches/issues/34)) ([8e29806](https://github.com/sofianeO1/euthopiar-patches/commit/8e29806c7ac06f8643b3faab75c4a93dd583b4c1))

## [1.40.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.39.0...v1.40.0) (2026-12-14)

### ✨ New Features

* **pixel-camera:** Google Photos-like sparkle processing animation ([#33](https://github.com/sofianeO1/euthopiar-patches/issues/33)) ([0db5649](https://github.com/sofianeO1/euthopiar-patches/commit/0db56498c07cb7c382586c109a4733c7311266e7))

## [1.39.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.38.0...v1.39.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** AI zoom for digital zoom shots ([#32](https://github.com/sofianeO1/euthopiar-patches/issues/32)) ([f53f417](https://github.com/sofianeO1/euthopiar-patches/commit/f53f417c24f4b6701e676982df0f3036a8f43dc6))

## [1.38.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.37.2...v1.38.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** Photos-style viewer while a photo is processing ([#31](https://github.com/sofianeO1/euthopiar-patches/issues/31)) ([bdd14ef](https://github.com/sofianeO1/euthopiar-patches/commit/bdd14efcf30ac1a388f7022a6cb8e01423d2cfb7))

## [1.37.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.37.1...v1.37.2) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** open Google Photos without the bouncing shared transition ([#30](https://github.com/sofianeO1/euthopiar-patches/issues/30)) ([610d0c4](https://github.com/sofianeO1/euthopiar-patches/commit/610d0c40efd29057b1f7e647359cf04cd550ff0c))

## [1.37.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.37.0...v1.37.1) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** smoother viewfinder and no Photos reload during AI ([#29](https://github.com/sofianeO1/euthopiar-patches/issues/29)) ([80b4031](https://github.com/sofianeO1/euthopiar-patches/commit/80b4031d31a7d79c07ca702eb9beb97991f3429f))

## [1.37.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.36.0...v1.37.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add on-device AI enhancement after HDR+ ([#28](https://github.com/sofianeO1/euthopiar-patches/issues/28)) ([edc8250](https://github.com/sofianeO1/euthopiar-patches/commit/edc82509b99fe358057373dfb0b5b967d5ebed7a))

## [1.36.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.35.0...v1.36.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** enable Almond ML frame alignment on CPU/GPU ([#27](https://github.com/sofianeO1/euthopiar-patches/issues/27)) ([d66bb71](https://github.com/sofianeO1/euthopiar-patches/commit/d66bb71b95017d84c57bd4f15e6223bc6f7e7e01))

## [1.35.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.34.0...v1.35.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** show a processing ring instead of opening Photos early ([#26](https://github.com/sofianeO1/euthopiar-patches/issues/26)) ([743c95f](https://github.com/sofianeO1/euthopiar-patches/commit/743c95f0924f43f85dffd6323812bbe641e8d9ec))

## [1.34.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.33.0...v1.34.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** open Google Photos while a shot is processing ([#25](https://github.com/sofianeO1/euthopiar-patches/issues/25)) ([edf639f](https://github.com/sofianeO1/euthopiar-patches/commit/edf639f0211339e80edeccc274842639818cca20))

## [1.33.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.32.2...v1.33.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** shift device white balance towards neutral ([#24](https://github.com/sofianeO1/euthopiar-patches/issues/24)) ([926c497](https://github.com/sofianeO1/euthopiar-patches/commit/926c4979b419d3663dfdf76740913fb2816bdb08))

## [1.32.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.32.1...v1.32.2) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** force CPU frame merge and fix WB pointer lookup ([#23](https://github.com/sofianeO1/euthopiar-patches/issues/23)) ([775291c](https://github.com/sofianeO1/euthopiar-patches/commit/775291c95e45981627f8795cc456f099876d56f2))

## [1.32.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.32.0...v1.32.1) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** merge HDR+ frames on the CPU ([#22](https://github.com/sofianeO1/euthopiar-patches/issues/22)) ([9e8b586](https://github.com/sofianeO1/euthopiar-patches/commit/9e8b58612d1879312ae6e70a457fdaccfa27e511))

## [1.32.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.31.0...v1.32.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add Device white balance patch ([#21](https://github.com/sofianeO1/euthopiar-patches/issues/21)) ([55bb1d9](https://github.com/sofianeO1/euthopiar-patches/commit/55bb1d997085933b22a734bd595235e35e1f8a24))

## [1.31.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.30.0...v1.31.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add Exposure diagnostics patch ([#20](https://github.com/sofianeO1/euthopiar-patches/issues/20)) ([1ed986d](https://github.com/sofianeO1/euthopiar-patches/commit/1ed986d146a99104305616c4dc843beb77605fe6))

## [1.30.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.29.0...v1.30.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** skip clImportMemoryARM on non-Mali GPUs ([#19](https://github.com/sofianeO1/euthopiar-patches/issues/19)) ([e031f1e](https://github.com/sofianeO1/euthopiar-patches/commit/e031f1eea7136b85021eb47f5e5863e14e0ffc79))

## [1.29.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.28.1...v1.29.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** declare libOpenCL.so with uses-native-library ([#18](https://github.com/sofianeO1/euthopiar-patches/issues/18)) ([e8b4954](https://github.com/sofianeO1/euthopiar-patches/commit/e8b4954482cbcee18eff5fe5f59c0e3bae138a0d))

## [1.28.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.28.0...v1.28.1) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** also run the OpenCL probe from the request path ([#17](https://github.com/sofianeO1/euthopiar-patches/issues/17)) ([8f0691a](https://github.com/sofianeO1/euthopiar-patches/commit/8f0691a874db9f62b9c90187d71d2a81af6a658e))

## [1.28.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.27.1...v1.28.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add OpenCL diagnostics patch ([#16](https://github.com/sofianeO1/euthopiar-patches/issues/16)) ([92ba0bf](https://github.com/sofianeO1/euthopiar-patches/commit/92ba0bfcf286db62706d3d04a92554d292238e0d))

## [1.27.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.27.0...v1.27.1) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** skip request keys the phone does not know ([#15](https://github.com/sofianeO1/euthopiar-patches/issues/15)) ([b0a53c9](https://github.com/sofianeO1/euthopiar-patches/commit/b0a53c96340f8fa43d2d522c1d0e8483c3121ff3))

## [1.27.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.26.0...v1.27.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add Interface size patch ([#14](https://github.com/sofianeO1/euthopiar-patches/issues/14)) ([a271e9e](https://github.com/sofianeO1/euthopiar-patches/commit/a271e9eb873e20754e1fc17b63d20633f112b41d))

## [1.26.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.25.0...v1.26.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** per-lens calibration and optional AI stages ([#13](https://github.com/sofianeO1/euthopiar-patches/issues/13)) ([0bc59e2](https://github.com/sofianeO1/euthopiar-patches/commit/0bc59e244d56fec370582149d60b956da843ba84))

## [1.25.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.24.1...v1.25.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** map logical camera results to the main physical lens ([#12](https://github.com/sofianeO1/euthopiar-patches/issues/12)) ([236729d](https://github.com/sofianeO1/euthopiar-patches/commit/236729d21e143f400aba566e01a2e16e63848559))

## [1.24.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.24.0...v1.24.1) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** return the saved logical camera, not p0 ([#11](https://github.com/sofianeO1/euthopiar-patches/issues/11)) ([9ace8c6](https://github.com/sofianeO1/euthopiar-patches/commit/9ace8c69bc0c7fdd9a0f85e5742b9d3f161bca43))

## [1.24.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.23.1...v1.24.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** fall back to logical camera when physical ID is unknown ([#10](https://github.com/sofianeO1/euthopiar-patches/issues/10)) ([2c31fa7](https://github.com/sofianeO1/euthopiar-patches/commit/2c31fa7dad3e1a23277d2ab9a1a60d6e00b9b6ce))

## [1.23.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.23.0...v1.23.1) (2026-12-13)

### 🐛 Bug Fixes

* **pixel-camera:** never rewrite calls inside extension classes ([#9](https://github.com/sofianeO1/euthopiar-patches/issues/9)) ([a168de2](https://github.com/sofianeO1/euthopiar-patches/commit/a168de23dc64c13f7e2def7a121157148e14be7c))

## [1.23.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.22.0...v1.23.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add Fix RAW buffers patch ([#8](https://github.com/sofianeO1/euthopiar-patches/issues/8)) ([c327b16](https://github.com/sofianeO1/euthopiar-patches/commit/c327b162897bb6fe81e0600563afd3ef5dfc231d))

## [1.22.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.21.0...v1.22.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** load OpenCL lazily before the platform query ([#7](https://github.com/sofianeO1/euthopiar-patches/issues/7)) ([3386f64](https://github.com/sofianeO1/euthopiar-patches/commit/3386f64f36e919d72f47faba575e6eff9938753a))

## [1.21.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.20.0...v1.21.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** skip missing Pixel request keys ([#6](https://github.com/sofianeO1/euthopiar-patches/issues/6)) ([0187289](https://github.com/sofianeO1/euthopiar-patches/commit/0187289bd3d84e2cd32b68309ab493089358e68a))

## [1.20.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.19.0...v1.20.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add OpenCL fallback patch ([#5](https://github.com/sofianeO1/euthopiar-patches/issues/5)) ([d282dd4](https://github.com/sofianeO1/euthopiar-patches/commit/d282dd467d1fea83359022e4ff18f2f92796d934))

## [1.19.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.18.0...v1.19.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** tolerate missing Pixel camera keys ([#4](https://github.com/sofianeO1/euthopiar-patches/issues/4)) ([f849ed5](https://github.com/sofianeO1/euthopiar-patches/commit/f849ed581fadaadc4055af284c12107fb60fa857))

## [1.18.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.17.0...v1.18.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add Skip Aion check patch ([#3](https://github.com/sofianeO1/euthopiar-patches/issues/3)) ([6c1001f](https://github.com/sofianeO1/euthopiar-patches/commit/6c1001fae67ae2cad15d624bf9fb2c8ff268c5d8))

## [1.17.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.16.0...v1.17.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add CPU-only HDR+ patch ([#2](https://github.com/sofianeO1/euthopiar-patches/issues/2)) ([c6eb9d4](https://github.com/sofianeO1/euthopiar-patches/commit/c6eb9d4e5d5086798e6091011254f7324f73c6ac))

## [1.16.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.15.1...v1.16.0) (2026-12-13)

### ✨ New Features

* **pixel-camera:** add Allow unknown devices patch ([#1](https://github.com/sofianeO1/euthopiar-patches/issues/1)) ([4b7a874](https://github.com/sofianeO1/euthopiar-patches/commit/4b7a87498466f5a22be9ece2e1c5415711934641))

## [1.15.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.15.0...v1.15.1) (2026-12-12)

### 🐛 Bug Fixes

* Recolor Telegram chat bubbles, themed chats and gradient chat backgrounds ([f271010](https://github.com/sofianeO1/euthopiar-patches/commit/f271010ecdc8287d24cb2a25297afde0f151414b))

## [1.15.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.14.0...v1.15.0) (2026-12-12)

### ✨ New Features

* Add Material You colors patch for Telegram ([930b62d](https://github.com/sofianeO1/euthopiar-patches/commit/930b62ddd62029e1c55def5476d49648ea1a77fe))

## [1.14.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.13.1...v1.14.0) (2026-12-12)

### ✨ New Features

* Add Material You colors patch for Friend Shoulder ([27edbc3](https://github.com/sofianeO1/euthopiar-patches/commit/27edbc3a5ddc067b24ea5654fa8aa3b9d8c38a28))

## [1.13.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.13.0...v1.13.1) (2026-12-12)

### 🐛 Bug Fixes

* Recolor MiXplorer backgrounds and bars prepared at startup ([00873ea](https://github.com/sofianeO1/euthopiar-patches/commit/00873ea256eca28fb4a6fb91929f2a833a981b9d))
* Recolor MiXplorer backgrounds and bars prepared at startup (build fix) ([2be6d49](https://github.com/sofianeO1/euthopiar-patches/commit/2be6d49c85276ec013b54e974c26e27e6c62a45b))

## [1.13.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.12.3...v1.13.0) (2026-12-12)

### ✨ New Features

* Add Material You colors patch for MiXplorer ([b721b41](https://github.com/sofianeO1/euthopiar-patches/commit/b721b41f43c08956fb85690e9c1cf6589b05c67a))

## [1.12.3](https://github.com/sofianeO1/euthopiar-patches/compare/v1.12.2...v1.12.3) (2026-12-12)

### 🐛 Bug Fixes

* Recolor Gemini view colors (input bar and glow) with Material You ([a069d13](https://github.com/sofianeO1/euthopiar-patches/commit/a069d133959e03e3a7e4d1f834f9dc0ba5eabb89))

## [1.12.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.12.1...v1.12.2) (2026-12-12)

### 🐛 Bug Fixes

* Recolor Gemini theme colors used by the background animation ([c462d6f](https://github.com/sofianeO1/euthopiar-patches/commit/c462d6f2d312f6dff08c3208fbff83891380dcf4))

## [1.12.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.12.0...v1.12.1) (2026-12-12)

### 🐛 Bug Fixes

* Recolor Gemini backgrounds, buttons and gradients with Material You ([036bbac](https://github.com/sofianeO1/euthopiar-patches/commit/036bbac76023f2f3d0c1c22a21f67e859af0fc62))

## [1.12.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.11.1...v1.12.0) (2026-12-12)

### ✨ New Features

* Add Material You colors patch for Gemini (Google app) ([c88c0c6](https://github.com/sofianeO1/euthopiar-patches/commit/c88c0c6dc5858d9146ec7248f5162feb119970a4))

## [1.11.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.11.0...v1.11.1) (2026-12-12)

### 🐛 Bug Fixes

* Recolor Diaro selectors and shapes and tint backgrounds by default ([624569c](https://github.com/sofianeO1/euthopiar-patches/commit/624569c991927c7fb8f851bddf4dd32d23184be8))

## [1.11.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.10.2...v1.11.0) (2026-12-12)

### ✨ New Features

* Add Material You colors patch for Diaro ([7216263](https://github.com/sofianeO1/euthopiar-patches/commit/72162631d857e3dee974523eeecd148d2ee62b39))

## [1.10.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.10.1...v1.10.2) (2026-12-12)

### 🐛 Bug Fixes

* Also recolor the Play Store base theme with Material You ([4e2240d](https://github.com/sofianeO1/euthopiar-patches/commit/4e2240d0bfa4d3064a2dec3f774138c22d9e00b7))

## [1.10.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.10.0...v1.10.1) (2026-12-12)

### 🐛 Bug Fixes

* Use the Play Store's own Material You colors for its main theme ([ff6540c](https://github.com/sofianeO1/euthopiar-patches/commit/ff6540c710555a0b4a64a36ddcf73eb011b67022))

## [1.10.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.9.1...v1.10.0) (2026-12-12)

### ✨ New Features

* Add Material You colors patch for Play Store ([3525b36](https://github.com/sofianeO1/euthopiar-patches/commit/3525b36505c14cb7e1bda27eba3438e2d5cf9a11))

## [1.9.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.9.0...v1.9.1) (2026-12-12)

### 🐛 Bug Fixes

* Find the WhatsApp title and buttons reliably for the iOS header ([43f25d0](https://github.com/sofianeO1/euthopiar-patches/commit/43f25d069ec2d6e75bae2f49eebc8770f4551382))

## [1.9.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.8.0...v1.9.0) (2026-12-12)

### ✨ New Features

* Add iOS header patch for WhatsApp with title row and new chat button ([b6017f6](https://github.com/sofianeO1/euthopiar-patches/commit/b6017f65f9aa4058f3bc563b003ee03b4ccf1286))

## [1.8.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.7.0...v1.8.0) (2026-12-12)

### ✨ New Features

* Replace Round buttons with iOS icons and add Chats title for WhatsApp ([4f5cac9](https://github.com/sofianeO1/euthopiar-patches/commit/4f5cac9b75eef07d459eb7814df2b1a7956aa0be))

## [1.7.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.6.0...v1.7.0) (2026-12-12)

### ✨ New Features

* Add Round buttons patch for WhatsApp ([96aed14](https://github.com/sofianeO1/euthopiar-patches/commit/96aed144ff7950776ce0de313ca5a829332cd608))

## [1.6.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.5.1...v1.6.0) (2026-12-12)

### ✨ New Features

* Add Large title patch for WhatsApp ([e6bbf4f](https://github.com/sofianeO1/euthopiar-patches/commit/e6bbf4fc191c2f068e4c22206bdce261bbd4dce4))

## [1.5.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.5.0...v1.5.1) (2026-12-12)

### 🐛 Bug Fixes

* Read the WhatsApp colors from the APK before changing them ([800765e](https://github.com/sofianeO1/euthopiar-patches/commit/800765e002e60a596928fde5551ef2a6be32942a))

## [1.5.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.4.2...v1.5.0) (2026-12-12)

### ✨ New Features

* Add Material You colors patch for WhatsApp ([2cd7bf2](https://github.com/sofianeO1/euthopiar-patches/commit/2cd7bf230f2cd7a46a054b2c0559c4341c484f8e))

## [1.4.2](https://github.com/sofianeO1/euthopiar-patches/compare/v1.4.1...v1.4.2) (2026-12-12)

### 🐛 Bug Fixes

* Play the intro as an animated image instead of a video ([4d5aa47](https://github.com/sofianeO1/euthopiar-patches/commit/4d5aa479c244c0f8549fc27c79d3700120b28ddd))

## [1.4.1](https://github.com/sofianeO1/euthopiar-patches/compare/v1.4.0...v1.4.1) (2026-12-12)

### 🐛 Bug Fixes

* Show the intro video above the app ([4d56048](https://github.com/sofianeO1/euthopiar-patches/commit/4d560484ded415fb715444a8b03e632a912f3332))

## [1.4.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.3.0...v1.4.0) (2026-12-12)

### ✨ New Features

* Add Custom intro patch with SF intro video ([a468d98](https://github.com/sofianeO1/euthopiar-patches/commit/a468d9897d5385f7b5d3ebcf4a4b9710233d7c5b))

## [1.3.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.2.0...v1.3.0) (2026-12-12)

### ✨ New Features

* Change the app name shown inside the app ([8a6a690](https://github.com/sofianeO1/euthopiar-patches/commit/8a6a6907ed6f4334e291e6bfd3db0aec6171e48a))

## [1.2.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.1.0...v1.2.0) (2026-12-12)

### ✨ New Features

* Pick the app icon from a single image ([cb612e4](https://github.com/sofianeO1/euthopiar-patches/commit/cb612e4ca77057dfbea01720f45b8854e1ddd4ea))

## [1.1.0](https://github.com/sofianeO1/euthopiar-patches/compare/v1.0.0...v1.1.0) (2026-12-12)

### ✨ New Features

* Custom name and icon from photo via Morphe icon creator ([bddb6a8](https://github.com/sofianeO1/euthopiar-patches/commit/bddb6a8e9aa49fed0f9ce4df61fe39f6892076cc))

## 1.0.0 (2026-12-12)

### ✨ New Features

* Add Custom branding patch for Euthopiar ([9230e37](https://github.com/sofianeO1/euthopiar-patches/commit/9230e37da054b295e835546e654f9a1c5201db88))
