## [1.12.1](https://github.com/windwanderer/morphe-patches/compare/v1.12.0...v1.12.1) (2026-12-16)

### 🐛 Bug Fixes

* **stellarium:** hook getPackLocation at entry instead of wrapping return sites ([7ad8d3f](https://github.com/windwanderer/morphe-patches/commit/7ad8d3f25593d0126df29f155222be2ebd7a11f5))
* **stellarium:** support the 1.17.0 native license API ([47aabbb](https://github.com/windwanderer/morphe-patches/commit/47aabbb6f580d014987c43c6974e77e19253b681))

## [1.12.1-dev.2](https://github.com/windwanderer/morphe-patches/compare/v1.12.1-dev.1...v1.12.1-dev.2) (2026-12-16)

### 🐛 Bug Fixes

* **stellarium:** hook getPackLocation at entry instead of wrapping return sites ([7ad8d3f](https://github.com/windwanderer/morphe-patches/commit/7ad8d3f25593d0126df29f155222be2ebd7a11f5))

## [1.12.1-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.12.0...v1.12.1-dev.1) (2026-12-16)

### 🐛 Bug Fixes

* **stellarium:** support the 1.17.0 native license API ([47aabbb](https://github.com/windwanderer/morphe-patches/commit/47aabbb6f580d014987c43c6974e77e19253b681))

## [1.12.0](https://github.com/windwanderer/morphe-patches/compare/v1.11.0...v1.12.0) (2026-12-16)

### ✨ New Features

* update metservice version ([4d5e277](https://github.com/windwanderer/morphe-patches/commit/4d5e2779da3e95a10b11801d7e1a0cb9a192b7eb))

### 🐛 Bug Fixes

* typo error ([1623197](https://github.com/windwanderer/morphe-patches/commit/16231971fbb23164d7d64083b43530a3a0fb6ecd))

## [1.12.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.11.0...v1.12.0-dev.1) (2026-12-16)

### ✨ New Features

* update metservice version ([4d5e277](https://github.com/windwanderer/morphe-patches/commit/4d5e2779da3e95a10b11801d7e1a0cb9a192b7eb))

### 🐛 Bug Fixes

* typo error ([1623197](https://github.com/windwanderer/morphe-patches/commit/16231971fbb23164d7d64083b43530a3a0fb6ecd))

## [1.11.0](https://github.com/windwanderer/morphe-patches/compare/v1.10.0...v1.11.0) (2026-12-01)

### ✨ New Features

* **twtapp:** add Skip Splash Screen patch (removes the SplashScreenView immediately) ([5f3fe96](https://github.com/windwanderer/morphe-patches/commit/5f3fe967303a8be18614aedeebbb3afe4e3c123d))
* **twtapp:** add subscription unlock patch ([1bc5770](https://github.com/windwanderer/morphe-patches/commit/1bc577096838521400541f476c671b725694077a))
* **twtapp:** rewrite as Force Paid Status (force is_paid=true) ([3c401d2](https://github.com/windwanderer/morphe-patches/commit/3c401d29fd20cb06880bdf2b89e05b5fb1019c4c))
* **twtapp:** split splash ad intercept into its own patch ([b0aecd6](https://github.com/windwanderer/morphe-patches/commit/b0aecd6db61caf92c2cdacf3dbcac9e3a2a72194))
* update metservice version ([d9c7071](https://github.com/windwanderer/morphe-patches/commit/d9c70716eb79ff11cb19af17efcf73f732565f36))

### 🐛 Bug Fixes

* remove twtapp ([ab7f459](https://github.com/windwanderer/morphe-patches/commit/ab7f4598845c5ae9809ecf44a9626d64cb696532))
* **twtapp:** 3.7.0-only, forge membership snapshot, intercept splash ad ([a21d6ad](https://github.com/windwanderer/morphe-patches/commit/a21d6ad94acd0306b4b087bb902207410795fab7))
* **twtapp:** accept BaseBundle.putBoolean in Force Paid behavioral check ([42498f2](https://github.com/windwanderer/morphe-patches/commit/42498f2c206b7664ae8460d19baa7346912beffd))
* **twtapp:** behavioral check + smali forms for splash intercept ([4cbc148](https://github.com/windwanderer/morphe-patches/commit/4cbc14841b1770a45096f6b9e2fdba762cd1760f))
* **twtapp:** call success on the iget dest register, matching the app ([cd0a3ec](https://github.com/windwanderer/morphe-patches/commit/cd0a3eca7a06a6cddce724320a170ec57f6c6cd3))
* **twtapp:** find subscription hooks by behavior, not obfuscated names ([4f21316](https://github.com/windwanderer/morphe-patches/commit/4f213164d26bb621f4e33eba1cd3bc13becdfb40))
* **twtapp:** fix patchInjectSnapshotIntoMap signature for c.s() call ([dd8df74](https://github.com/windwanderer/morphe-patches/commit/dd8df74c22bf535bd92b64608c7fa31657c61ed8))
* **twtapp:** forge the 3.7.0 membership snapshot for premium unlock ([9bea89a](https://github.com/windwanderer/morphe-patches/commit/9bea89a345bf501e60b2be4b6e4074734fea23e3))
* **twtapp:** remove splash intercept diagnostics ([bb50c99](https://github.com/windwanderer/morphe-patches/commit/bb50c993bfa91d5c9c5ffc5dfd08cc1713438765))
* **twtapp:** revert iget smali to validated form ([c1f320e](https://github.com/windwanderer/morphe-patches/commit/c1f320efecd99cf56ae21f29847024dd67ce6bc8))
* **twtapp:** robust behavioral check for splash intercept + debug log ([e181dde](https://github.com/windwanderer/morphe-patches/commit/e181dde340ef29e4a72748bc1a8f2144e2ca0c59))
* **twtapp:** splash smali - type-form iget, no const-null, success(name) ([4f61b33](https://github.com/windwanderer/morphe-patches/commit/4f61b33a64dc2e293187b3e83c92b7a2f3b0271c))
* **twtapp:** splash smali - type-form iget, no const-null, success(name) ([b9bb115](https://github.com/windwanderer/morphe-patches/commit/b9bb115d0475fc829e1aa60ad5754e36ac940d74))

## [1.11.0-dev.15](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.14...v1.11.0-dev.15) (2026-11-22)

### 🐛 Bug Fixes

* remove twtapp ([ab7f459](https://github.com/windwanderer/morphe-patches/commit/ab7f4598845c5ae9809ecf44a9626d64cb696532))

## [1.11.0-dev.14](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.13...v1.11.0-dev.14) (2026-11-22)

### ✨ New Features

* **twtapp:** add Skip Splash Screen patch (removes the SplashScreenView immediately) ([5f3fe96](https://github.com/windwanderer/morphe-patches/commit/5f3fe967303a8be18614aedeebbb3afe4e3c123d))

## [1.11.0-dev.13](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.12...v1.11.0-dev.13) (2026-11-21)

### 🐛 Bug Fixes

* **twtapp:** accept BaseBundle.putBoolean in Force Paid behavioral check ([42498f2](https://github.com/windwanderer/morphe-patches/commit/42498f2c206b7664ae8460d19baa7346912beffd))

## [1.11.0-dev.12](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.11...v1.11.0-dev.12) (2026-11-21)

### ✨ New Features

* **twtapp:** rewrite as Force Paid Status (force is_paid=true) ([3c401d2](https://github.com/windwanderer/morphe-patches/commit/3c401d29fd20cb06880bdf2b89e05b5fb1019c4c))

## [1.11.0-dev.11](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.10...v1.11.0-dev.11) (2026-11-20)

### ✨ New Features

* **twtapp:** split splash ad intercept into its own patch ([b0aecd6](https://github.com/windwanderer/morphe-patches/commit/b0aecd6db61caf92c2cdacf3dbcac9e3a2a72194))

## [1.11.0-dev.10](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.9...v1.11.0-dev.10) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** remove splash intercept diagnostics ([bb50c99](https://github.com/windwanderer/morphe-patches/commit/bb50c993bfa91d5c9c5ffc5dfd08cc1713438765))

## [1.11.0-dev.9](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.8...v1.11.0-dev.9) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** call success on the iget dest register, matching the app ([cd0a3ec](https://github.com/windwanderer/morphe-patches/commit/cd0a3eca7a06a6cddce724320a170ec57f6c6cd3))

## [1.11.0-dev.8](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.7...v1.11.0-dev.8) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** splash smali - type-form iget, no const-null, success(name) ([4f61b33](https://github.com/windwanderer/morphe-patches/commit/4f61b33a64dc2e293187b3e83c92b7a2f3b0271c))

## [1.11.0-dev.7](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.6...v1.11.0-dev.7) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** splash smali - type-form iget, no const-null, success(name) ([b9bb115](https://github.com/windwanderer/morphe-patches/commit/b9bb115d0475fc829e1aa60ad5754e36ac940d74))

## [1.11.0-dev.6](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.5...v1.11.0-dev.6) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** revert iget smali to validated form ([c1f320e](https://github.com/windwanderer/morphe-patches/commit/c1f320efecd99cf56ae21f29847024dd67ce6bc8))

## [1.11.0-dev.5](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.4...v1.11.0-dev.5) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** robust behavioral check for splash intercept + debug log ([e181dde](https://github.com/windwanderer/morphe-patches/commit/e181dde340ef29e4a72748bc1a8f2144e2ca0c59))

## [1.11.0-dev.4](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.3...v1.11.0-dev.4) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** behavioral check + smali forms for splash intercept ([4cbc148](https://github.com/windwanderer/morphe-patches/commit/4cbc14841b1770a45096f6b9e2fdba762cd1760f))

## [1.11.0-dev.3](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.2...v1.11.0-dev.3) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** 3.7.0-only, forge membership snapshot, intercept splash ad ([a21d6ad](https://github.com/windwanderer/morphe-patches/commit/a21d6ad94acd0306b4b087bb902207410795fab7))
* **twtapp:** fix patchInjectSnapshotIntoMap signature for c.s() call ([dd8df74](https://github.com/windwanderer/morphe-patches/commit/dd8df74c22bf535bd92b64608c7fa31657c61ed8))

## [1.11.0-dev.2](https://github.com/windwanderer/morphe-patches/compare/v1.11.0-dev.1...v1.11.0-dev.2) (2026-11-20)

### 🐛 Bug Fixes

* **twtapp:** forge the 3.7.0 membership snapshot for premium unlock ([9bea89a](https://github.com/windwanderer/morphe-patches/commit/9bea89a345bf501e60b2be4b6e4074734fea23e3))

### ✨ New Features

* update metservice version ([d9c7071](https://github.com/windwanderer/morphe-patches/commit/d9c70716eb79ff11cb19af17efcf73f732565f36))

## [1.11.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.10.0...v1.11.0-dev.1) (2026-10-20)

### 🐛 Bug Fixes

* **twtapp:** find subscription hooks by behavior, not obfuscated names ([4f21316](https://github.com/windwanderer/morphe-patches/commit/4f213164d26bb621f4e33eba1cd3bc13becdfb40))

### ✨ New Features

* **twtapp:** add subscription unlock patch ([1bc5770](https://github.com/windwanderer/morphe-patches/commit/1bc577096838521400541f476c671b725694077a))

## [1.10.0](https://github.com/windwanderer/morphe-patches/compare/v1.9.0...v1.10.0) (2026-10-20)

### ✨ New Features

* update metservice support ([77f7224](https://github.com/windwanderer/morphe-patches/commit/77f7224fd124a8291a56a9a114dc16a762e75632))

## [1.10.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.9.0...v1.10.0-dev.1) (2026-10-20)

### ✨ New Features

* update metservice support ([77f7224](https://github.com/windwanderer/morphe-patches/commit/77f7224fd124a8291a56a9a114dc16a762e75632))

## [1.9.0-dev.16](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.15...v1.9.0-dev.16) (2026-10-20)

### ✨ New Features

* update metservice support ([77f7224](https://github.com/windwanderer/morphe-patches/commit/77f7224fd124a8291a56a9a114dc16a762e75632))

## [1.9.0-dev.15](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.14...v1.9.0-dev.15) (2026-10-20)

### 🐛 Bug Fixes

* apply Stellarium's ZIP catalog support by default ([2302083](https://github.com/windwanderer/morphe-patches/commit/23020839e0395b2416ff4046049bfeef155606eb))

## [1.9.0-dev.14](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.13...v1.9.0-dev.14) (2026-10-20)

### 🐛 Bug Fixes

* branch Stellarium's pack hook to the original return ([27519e0](https://github.com/windwanderer/morphe-patches/commit/27519e005270f2ada40e9fc4a1d0f9aa58438a37))

## [1.9.0-dev.13](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.12...v1.9.0-dev.13) (2026-10-20)

### ✨ New Features

* import Stellarium extended catalogs from a local ZIP ([43d025c](https://github.com/windwanderer/morphe-patches/commit/43d025c99683433c90a7b2f30b1c140bf5511f24))

## [1.9.0-dev.12](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.11...v1.9.0-dev.12) (2026-10-20)

### ✨ New Features

* unlock every Stellarium release that was inspected ([fefd42b](https://github.com/windwanderer/morphe-patches/commit/fefd42bf183a9dbe23042898d0b3f0d3cb8c8642))

## [1.9.0-dev.11](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.10...v1.9.0-dev.11) (2026-10-19)

### 🐛 Bug Fixes

* return the 32 bit license checks to their caller ([78e920f](https://github.com/windwanderer/morphe-patches/commit/78e920ff3f7915e9b8a0fc3e3a457fdc783a60e7))

## [1.9.0-dev.10](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.9...v1.9.0-dev.10) (2026-10-19)

### ✨ New Features

* unlock Stellarium Plus on 32 bit devices too ([3c19423](https://github.com/windwanderer/morphe-patches/commit/3c1942361fe94e58f7c6547f57b933283d40f817)), closes [#1](https://github.com/windwanderer/morphe-patches/issues/1)

## [1.9.0-dev.9](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.8...v1.9.0-dev.9) (2026-10-19)

### 🐛 Bug Fixes

* log the entry, hash and edit offsets of the Stellarium patch ([48bc77e](https://github.com/windwanderer/morphe-patches/commit/48bc77e5dfbe5af292da32984e4ed031e314b23b))

## [1.9.0-dev.8](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.7...v1.9.0-dev.8) (2026-10-19)

### 🐛 Bug Fixes

* list only the 1.16.8 target for the Stellarium patch again ([5328352](https://github.com/windwanderer/morphe-patches/commit/53283528ba512b4a31feefbeec9309e2eb219de4))

## [1.9.0-dev.7](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.6...v1.9.0-dev.7) (2026-10-19)

### 🐛 Bug Fixes

* keep the Stellarium unlock from silently patching half the checks ([d85ebcd](https://github.com/windwanderer/morphe-patches/commit/d85ebcd4dade09800bc6f749c44138db06d67fd9))

## [1.9.0-dev.6](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.5...v1.9.0-dev.6) (2026-10-19)

### ✨ New Features

* skip the Play data pack request in the Stellarium Premium patch ([6a33c21](https://github.com/windwanderer/morphe-patches/commit/6a33c21963a1e72539fc5fedd571e406ab0c3456))

## [1.9.0-dev.5](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.4...v1.9.0-dev.5) (2026-10-19)

### ✨ New Features

* unlock Stellarium Plus with a native patch ([ba7b2c7](https://github.com/windwanderer/morphe-patches/commit/ba7b2c74140fc57c5ff4112553ab1f56ebc2eb55))

## [1.9.0-dev.4](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.3...v1.9.0-dev.4) (2026-10-18)

### ✨ New Features

* update Stellarium patch ([caf3798](https://github.com/windwanderer/morphe-patches/commit/caf3798a26f891cd0c94640d8b900d91981248fb))

## [1.9.0-dev.3](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.2...v1.9.0-dev.3) (2026-10-18)

### ✨ New Features

* update Stellarium patch ([c2a66b8](https://github.com/windwanderer/morphe-patches/commit/c2a66b8abb55011ddf2c4de3ec03836271e92336))

## [1.9.0-dev.2](https://github.com/windwanderer/morphe-patches/compare/v1.9.0-dev.1...v1.9.0-dev.2) (2026-10-18)

### ✨ New Features

*  Stellarium patch ([d31d08e](https://github.com/windwanderer/morphe-patches/commit/d31d08e12b9a49d140070a4177f6b46c5527142e))

## [1.9.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.8.0...v1.9.0-dev.1) (2026-10-18)

### 🐛 Bug Fixes

* appIconColor value ([546c3b9](https://github.com/windwanderer/morphe-patches/commit/546c3b9b55d742984563502de7c5c556efe6bb7f))

### ✨ New Features

* add Stellarium patch ([7a24ea5](https://github.com/windwanderer/morphe-patches/commit/7a24ea570eb324cc61498ddaae2a6f5ea7be76bd))

## [1.8.0](https://github.com/windwanderer/morphe-patches/compare/v1.7.0...v1.8.0) (2026-10-10)

### ✨ New Features

* remove unused version ([2928c73](https://github.com/windwanderer/morphe-patches/commit/2928c7399a6b24b4597c5100fab70f708b67717e))
* update metservice support ([f0c0152](https://github.com/windwanderer/morphe-patches/commit/f0c01525d84d6ca1c612252c066fc7f7b3a0b143))

## [1.8.0-dev.2](https://github.com/windwanderer/morphe-patches/compare/v1.8.0-dev.1...v1.8.0-dev.2) (2026-10-09)

### ✨ New Features

* remove unused version ([2928c73](https://github.com/windwanderer/morphe-patches/commit/2928c7399a6b24b4597c5100fab70f708b67717e))

## [1.8.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.7.0...v1.8.0-dev.1) (2026-10-09)

### ✨ New Features

* update metservice support ([f0c0152](https://github.com/windwanderer/morphe-patches/commit/f0c01525d84d6ca1c612252c066fc7f7b3a0b143))

## [1.7.0](https://github.com/windwanderer/morphe-patches/compare/v1.6.0...v1.7.0) (2026-09-26)

### ✨ New Features

* change AppTarget for metservice ([7a73f75](https://github.com/windwanderer/morphe-patches/commit/7a73f75e93d79120bd8ae3a5874733d5a71360e3))
* try a more pattern based patch ([faaf31a](https://github.com/windwanderer/morphe-patches/commit/faaf31a65b2594409d2325958e979feeaca089f5))
* try a more pattern based patch ([14c2d5a](https://github.com/windwanderer/morphe-patches/commit/14c2d5a53a39b6e1b1ef5209cd8e7b7aebec8f40))
* update patch for metservice v2.34.1 ([67afb0b](https://github.com/windwanderer/morphe-patches/commit/67afb0b39a0994dfa24c180d85a9f16f1e1f85fa))
* update patch for metservice v2.34.1 ([14219e8](https://github.com/windwanderer/morphe-patches/commit/14219e8bc5a3e4095af9b2827d23be4e81e10b6d))
* update patch for metservice v2.34.1 ([7e2a25a](https://github.com/windwanderer/morphe-patches/commit/7e2a25a01c644528ed56e18a93130eaec5ede382))
* update patch for metservice v2.34.1 ([affdf0e](https://github.com/windwanderer/morphe-patches/commit/affdf0ef500880d291abab03159ff2427e19f838))
* update patch for metservice v2.34.1 ([3afed55](https://github.com/windwanderer/morphe-patches/commit/3afed5586975ba7a077596c2e86cd16f49081406))
* update patch for metservice v2.34.1 ([53d7cfe](https://github.com/windwanderer/morphe-patches/commit/53d7cfee6c2750e1f68bffd859e28d7f78dade62))

## [1.7.0-dev.6](https://github.com/windwanderer/morphe-patches/compare/v1.7.0-dev.5...v1.7.0-dev.6) (2026-09-26)

### ✨ New Features

* change AppTarget for metservice ([7a73f75](https://github.com/windwanderer/morphe-patches/commit/7a73f75e93d79120bd8ae3a5874733d5a71360e3))

## [1.7.0-dev.5](https://github.com/windwanderer/morphe-patches/compare/v1.7.0-dev.4...v1.7.0-dev.5) (2026-09-26)

### ✨ New Features

* try a more pattern based patch ([faaf31a](https://github.com/windwanderer/morphe-patches/commit/faaf31a65b2594409d2325958e979feeaca089f5))
* try a more pattern based patch ([14c2d5a](https://github.com/windwanderer/morphe-patches/commit/14c2d5a53a39b6e1b1ef5209cd8e7b7aebec8f40))

## [1.7.0-dev.4](https://github.com/windwanderer/morphe-patches/compare/v1.7.0-dev.3...v1.7.0-dev.4) (2026-09-26)

### ✨ New Features

* update patch for metservice v2.34.1 ([67afb0b](https://github.com/windwanderer/morphe-patches/commit/67afb0b39a0994dfa24c180d85a9f16f1e1f85fa))

## [1.7.0-dev.3](https://github.com/windwanderer/morphe-patches/compare/v1.7.0-dev.2...v1.7.0-dev.3) (2026-09-26)

### ✨ New Features

* update patch for metservice v2.34.1 ([14219e8](https://github.com/windwanderer/morphe-patches/commit/14219e8bc5a3e4095af9b2827d23be4e81e10b6d))

## [1.7.0-dev.2](https://github.com/windwanderer/morphe-patches/compare/v1.7.0-dev.1...v1.7.0-dev.2) (2026-09-26)

### ✨ New Features

* update patch for metservice v2.34.1 ([7e2a25a](https://github.com/windwanderer/morphe-patches/commit/7e2a25a01c644528ed56e18a93130eaec5ede382))

## [1.7.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.6.0...v1.7.0-dev.1) (2026-09-26)

### ✨ New Features

* update patch for metservice v2.34.1 ([affdf0e](https://github.com/windwanderer/morphe-patches/commit/affdf0ef500880d291abab03159ff2427e19f838))
* update patch for metservice v2.34.1 ([3afed55](https://github.com/windwanderer/morphe-patches/commit/3afed5586975ba7a077596c2e86cd16f49081406))
* update patch for metservice v2.34.1 ([53d7cfe](https://github.com/windwanderer/morphe-patches/commit/53d7cfee6c2750e1f68bffd859e28d7f78dade62))

## [1.6.0](https://github.com/windwanderer/morphe-patches/compare/v1.5.0...v1.6.0) (2026-09-19)

### ✨ New Features

* update compatibility ([6d5bb64](https://github.com/windwanderer/morphe-patches/commit/6d5bb64e636cbc4f16a50a69c6cf23740b12404f))
* update compatibility ([3309fa1](https://github.com/windwanderer/morphe-patches/commit/3309fa1c3ed751735383361d6964ac4759f5d785))

## [1.6.0-dev.2](https://github.com/windwanderer/morphe-patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-09-19)

### ✨ New Features

* update compatibility ([6d5bb64](https://github.com/windwanderer/morphe-patches/commit/6d5bb64e636cbc4f16a50a69c6cf23740b12404f))

## [1.6.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.5.0...v1.6.0-dev.1) (2026-09-19)

### ✨ New Features

* update compatibility ([3309fa1](https://github.com/windwanderer/morphe-patches/commit/3309fa1c3ed751735383361d6964ac4759f5d785))

## [1.5.0](https://github.com/windwanderer/morphe-patches/compare/v1.4.0...v1.5.0) (2026-09-19)

### 🐛 Bug Fixes

* skip splash ([7618b18](https://github.com/windwanderer/morphe-patches/commit/7618b187952e23add92d435a07c3ef6381193e25))
* skip splash ([98bbd36](https://github.com/windwanderer/morphe-patches/commit/98bbd36bec61a86e2edf5db86f28307eda538c29))
* skip splash ([e93a175](https://github.com/windwanderer/morphe-patches/commit/e93a175c23ae283fbcfc3b48ffd27983d83bf432))
* skip splash ([e68261a](https://github.com/windwanderer/morphe-patches/commit/e68261a488c361037cc65dec022157cebb7cb28f))
* update 2s skip ([c0a8c0c](https://github.com/windwanderer/morphe-patches/commit/c0a8c0cd9c7323fdd8ee01b3c5bc8d92c4f5197a))
* update 2s skip ([dd1b1f8](https://github.com/windwanderer/morphe-patches/commit/dd1b1f87cd8a700d6e034baf037d9c4ab9fff8a2))
* update 2s skip ([9eba8f7](https://github.com/windwanderer/morphe-patches/commit/9eba8f78248f24b6c5a03f9f7f636d3f9a6c7d92))
* update 2s skip ([5542b2b](https://github.com/windwanderer/morphe-patches/commit/5542b2b6cb5a0957fe09e72ce66e9a92e6aafb3b))

### ✨ New Features

* patch premium ([becdf78](https://github.com/windwanderer/morphe-patches/commit/becdf78c3d6c472ae2e68806c6d1f3262ef1b0db))
* patch splash ([c5e5998](https://github.com/windwanderer/morphe-patches/commit/c5e59983c69edb2a34ab99ac40b0bd47445dde5f))
* remove unnecessary patch for splash ad ([a119ba8](https://github.com/windwanderer/morphe-patches/commit/a119ba80a0578034c40ba6af9969008c0aba7177))
* Skip MetService Splash ([512cd06](https://github.com/windwanderer/morphe-patches/commit/512cd069060d132a2b25cb82c1dbcc2e27946cd2))
* update MetService patch ([31fc528](https://github.com/windwanderer/morphe-patches/commit/31fc528484976bfaa2c47aef9a5c64bdddbb9f2b))
* update MetService patch ([eff9702](https://github.com/windwanderer/morphe-patches/commit/eff9702aaf9091d4f75f2499dafff4d9e13858a8))
* update MetService patch ([056a2d1](https://github.com/windwanderer/morphe-patches/commit/056a2d1bbb9a5bab5610e0f49ea9962152ad9c35))
* update MetService patch ([1b40a00](https://github.com/windwanderer/morphe-patches/commit/1b40a000d9dbc55d8c98fc0ed723ce0afd15a393))
* update MetService patch ([b172f2e](https://github.com/windwanderer/morphe-patches/commit/b172f2e62e0491d1fb8c4dd943614438996a69b3))
* update MetService patch ([49296dd](https://github.com/windwanderer/morphe-patches/commit/49296dd7d5455f5010eeae59e8bfc3d9d426db89))
* update MetService patch ([9bde9b7](https://github.com/windwanderer/morphe-patches/commit/9bde9b74552d5781cb17ab8a1179d0c8719ecf9c))

## [1.5.0-dev.15](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.14...v1.5.0-dev.15) (2026-09-19)

### ✨ New Features

* remove unnecessary patch for splash ad ([a119ba8](https://github.com/windwanderer/morphe-patches/commit/a119ba80a0578034c40ba6af9969008c0aba7177))

## [1.5.0-dev.14](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.13...v1.5.0-dev.14) (2026-09-19)

### ✨ New Features

* patch splash ([c5e5998](https://github.com/windwanderer/morphe-patches/commit/c5e59983c69edb2a34ab99ac40b0bd47445dde5f))

## [1.5.0-dev.13](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.12...v1.5.0-dev.13) (2026-09-19)

### ✨ New Features

* patch premium ([becdf78](https://github.com/windwanderer/morphe-patches/commit/becdf78c3d6c472ae2e68806c6d1f3262ef1b0db))

## [1.5.0-dev.12](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.11...v1.5.0-dev.12) (2026-09-19)

### 🐛 Bug Fixes

* skip splash ([7618b18](https://github.com/windwanderer/morphe-patches/commit/7618b187952e23add92d435a07c3ef6381193e25))

## [1.5.0-dev.11](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.10...v1.5.0-dev.11) (2026-09-19)

### 🐛 Bug Fixes

* skip splash ([98bbd36](https://github.com/windwanderer/morphe-patches/commit/98bbd36bec61a86e2edf5db86f28307eda538c29))
* skip splash ([e93a175](https://github.com/windwanderer/morphe-patches/commit/e93a175c23ae283fbcfc3b48ffd27983d83bf432))

## [1.5.0-dev.10](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.9...v1.5.0-dev.10) (2026-09-19)

### 🐛 Bug Fixes

* skip splash ([e68261a](https://github.com/windwanderer/morphe-patches/commit/e68261a488c361037cc65dec022157cebb7cb28f))

## [1.5.0-dev.9](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.8...v1.5.0-dev.9) (2026-09-19)

### 🐛 Bug Fixes

* update 2s skip ([c0a8c0c](https://github.com/windwanderer/morphe-patches/commit/c0a8c0cd9c7323fdd8ee01b3c5bc8d92c4f5197a))

## [1.5.0-dev.8](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.7...v1.5.0-dev.8) (2026-09-19)

### 🐛 Bug Fixes

* update 2s skip ([dd1b1f8](https://github.com/windwanderer/morphe-patches/commit/dd1b1f87cd8a700d6e034baf037d9c4ab9fff8a2))

## [1.5.0-dev.7](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.6...v1.5.0-dev.7) (2026-09-19)

### 🐛 Bug Fixes

* update 2s skip ([9eba8f7](https://github.com/windwanderer/morphe-patches/commit/9eba8f78248f24b6c5a03f9f7f636d3f9a6c7d92))
* update 2s skip ([5542b2b](https://github.com/windwanderer/morphe-patches/commit/5542b2b6cb5a0957fe09e72ce66e9a92e6aafb3b))

## [1.5.0-dev.6](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.5...v1.5.0-dev.6) (2026-09-19)

### ✨ New Features

* Skip MetService Splash ([512cd06](https://github.com/windwanderer/morphe-patches/commit/512cd069060d132a2b25cb82c1dbcc2e27946cd2))

## [1.5.0-dev.5](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.4...v1.5.0-dev.5) (2026-09-18)

### ✨ New Features

* update MetService patch ([31fc528](https://github.com/windwanderer/morphe-patches/commit/31fc528484976bfaa2c47aef9a5c64bdddbb9f2b))

## [1.5.0-dev.4](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.3...v1.5.0-dev.4) (2026-09-18)

### ✨ New Features

* update MetService patch ([eff9702](https://github.com/windwanderer/morphe-patches/commit/eff9702aaf9091d4f75f2499dafff4d9e13858a8))

## [1.5.0-dev.3](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-09-18)

### ✨ New Features

* update MetService patch ([056a2d1](https://github.com/windwanderer/morphe-patches/commit/056a2d1bbb9a5bab5610e0f49ea9962152ad9c35))
* update MetService patch ([1b40a00](https://github.com/windwanderer/morphe-patches/commit/1b40a000d9dbc55d8c98fc0ed723ce0afd15a393))

## [1.5.0-dev.2](https://github.com/windwanderer/morphe-patches/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-09-18)

### ✨ New Features

* update MetService patch ([b172f2e](https://github.com/windwanderer/morphe-patches/commit/b172f2e62e0491d1fb8c4dd943614438996a69b3))

## [1.5.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.4.0...v1.5.0-dev.1) (2026-09-18)

### ✨ New Features

* update MetService patch ([49296dd](https://github.com/windwanderer/morphe-patches/commit/49296dd7d5455f5010eeae59e8bfc3d9d426db89))
* update MetService patch ([9bde9b7](https://github.com/windwanderer/morphe-patches/commit/9bde9b74552d5781cb17ab8a1179d0c8719ecf9c))

## [1.4.0](https://github.com/windwanderer/morphe-patches/compare/v1.3.0...v1.4.0) (2026-09-18)

### ✨ New Features

* update MetService patch ([f6feaae](https://github.com/windwanderer/morphe-patches/commit/f6feaae781316855ff9e02c8c2ee12c8a9c6ce1d))

## [1.4.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.3.0...v1.4.0-dev.1) (2026-09-18)

### ✨ New Features

* update MetService patch ([f6feaae](https://github.com/windwanderer/morphe-patches/commit/f6feaae781316855ff9e02c8c2ee12c8a9c6ce1d))

## [1.3.0](https://github.com/windwanderer/morphe-patches/compare/v1.2.0...v1.3.0) (2026-09-18)

### ✨ New Features

* update MetService patch ([3d7f9ed](https://github.com/windwanderer/morphe-patches/commit/3d7f9ed770db97ad1a2a51967502b74d0735f651))

## [1.3.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.2.0...v1.3.0-dev.1) (2026-09-18)

### ✨ New Features

* update MetService patch ([3d7f9ed](https://github.com/windwanderer/morphe-patches/commit/3d7f9ed770db97ad1a2a51967502b74d0735f651))

## [1.2.0](https://github.com/windwanderer/morphe-patches/compare/v1.1.0...v1.2.0) (2026-09-18)

### ✨ New Features

* add MetService patch ([e572b05](https://github.com/windwanderer/morphe-patches/commit/e572b05386fbfa3aadf5c8bf31ad6ca6b0d10481))
* add MetService patch ([f99a7ae](https://github.com/windwanderer/morphe-patches/commit/f99a7ae79995c80bca58d85a7c935ffd2e3f51ac))
* add MetService patch ([2792962](https://github.com/windwanderer/morphe-patches/commit/2792962676b53bb6eb4a4e438e1ab99d30352971))
* add MetService patch ([6435936](https://github.com/windwanderer/morphe-patches/commit/64359363bfb11b9ce0bf82f29c388a336b0b8847))

## [1.2.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-09-18)

### ✨ New Features

* add MetService patch ([e572b05](https://github.com/windwanderer/morphe-patches/commit/e572b05386fbfa3aadf5c8bf31ad6ca6b0d10481))
* add MetService patch ([f99a7ae](https://github.com/windwanderer/morphe-patches/commit/f99a7ae79995c80bca58d85a7c935ffd2e3f51ac))
* add MetService patch ([2792962](https://github.com/windwanderer/morphe-patches/commit/2792962676b53bb6eb4a4e438e1ab99d30352971))
* add MetService patch ([6435936](https://github.com/windwanderer/morphe-patches/commit/64359363bfb11b9ce0bf82f29c388a336b0b8847))

## [1.1.0](https://github.com/windwanderer/morphe-patches/compare/v1.0.0...v1.1.0) (2026-09-18)

### 🐛 Bug Fixes

* revert changes ([ce4c3cc](https://github.com/windwanderer/morphe-patches/commit/ce4c3cc801439b49d7fd82eb9c794cd6378e4ec3))
* update patch ([b102cd1](https://github.com/windwanderer/morphe-patches/commit/b102cd1b245efaff8daab723b6054d7b3ada45dd))
* update patch ([fb15fb9](https://github.com/windwanderer/morphe-patches/commit/fb15fb9396ac560251737754b3abac8d9846d884))

### ✨ New Features

* remove example ([062c4bc](https://github.com/windwanderer/morphe-patches/commit/062c4bc7fb76da34ddf8b2e656f29f5675a80ba5))
* update patch ([309fa31](https://github.com/windwanderer/morphe-patches/commit/309fa31dbf94bc113bf5ba675e8f21d47fc234c8))

## [1.1.0-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.0.1-dev.1...v1.1.0-dev.1) (2026-09-18)

### 🐛 Bug Fixes

* revert changes ([ce4c3cc](https://github.com/windwanderer/morphe-patches/commit/ce4c3cc801439b49d7fd82eb9c794cd6378e4ec3))

### ✨ New Features

* remove example ([062c4bc](https://github.com/windwanderer/morphe-patches/commit/062c4bc7fb76da34ddf8b2e656f29f5675a80ba5))
* update patch ([309fa31](https://github.com/windwanderer/morphe-patches/commit/309fa31dbf94bc113bf5ba675e8f21d47fc234c8))

## [1.0.1-dev.1](https://github.com/windwanderer/morphe-patches/compare/v1.0.0...v1.0.1-dev.1) (2026-09-18)

### 🐛 Bug Fixes

* update patch ([b102cd1](https://github.com/windwanderer/morphe-patches/commit/b102cd1b245efaff8daab723b6054d7b3ada45dd))
* update patch ([fb15fb9](https://github.com/windwanderer/morphe-patches/commit/fb15fb9396ac560251737754b3abac8d9846d884))

## 1.0.0 (2026-09-18)

### 🐛 Bug Fixes

* add missing import ([8195d03](https://github.com/windwanderer/morphe-patches/commit/8195d034b7f0c7daa16156ad5f5211256b572607))
* update patch ([93a8612](https://github.com/windwanderer/morphe-patches/commit/93a861278510dc629fbcc1e0243975d7718f4d58))
* update patch to new ([ed0f2df](https://github.com/windwanderer/morphe-patches/commit/ed0f2df5a3c57f57268e89e4cb4a153b183406c0))

### ✨ New Features

* Add Car Scanner Patch ([32be69b](https://github.com/windwanderer/morphe-patches/commit/32be69b996845b7893ee398cc7cfcf19c28d9dfc))
* Update build.gradle ([6f438a5](https://github.com/windwanderer/morphe-patches/commit/6f438a51c9b9c7cd4898f64360e2259841688210))
* Update build.gradle ([73271db](https://github.com/windwanderer/morphe-patches/commit/73271db5c0c39a624ee972a0b1ba1b93e7c0704a))

## 1.0.0-dev.1 (2026-09-18)

### 🐛 Bug Fixes

* add missing import ([8195d03](https://github.com/windwanderer/morphe-patches/commit/8195d034b7f0c7daa16156ad5f5211256b572607))
* update patch ([93a8612](https://github.com/windwanderer/morphe-patches/commit/93a861278510dc629fbcc1e0243975d7718f4d58))
* update patch to new ([ed0f2df](https://github.com/windwanderer/morphe-patches/commit/ed0f2df5a3c57f57268e89e4cb4a153b183406c0))

### ✨ New Features

* Add Car Scanner Patch ([32be69b](https://github.com/windwanderer/morphe-patches/commit/32be69b996845b7893ee398cc7cfcf19c28d9dfc))
* Update build.gradle ([6f438a5](https://github.com/windwanderer/morphe-patches/commit/6f438a51c9b9c7cd4898f64360e2259841688210))
* Update build.gradle ([73271db](https://github.com/windwanderer/morphe-patches/commit/73271db5c0c39a624ee972a0b1ba1b93e7c0704a))
