## [1.8.1](https://github.com/d0nj/morphe-patches/compare/v1.8.0...v1.8.1) (2026-12-13)

### 🐛 Bug Fixes

* **niagara:** read weather coordinates directly and narrow the Breezy launch match ([1082327](https://github.com/d0nj/morphe-patches/commit/108232765c795182edd9a700ee7e7ba5f17bd631)), closes [#33](https://github.com/d0nj/morphe-patches/issues/33)

## [1.8.3](https://github.com/d0nj/morphe-patches/compare/v1.8.2...v1.8.3) (2026-12-15)


### 🐛 Bug Fixes

* **ci:** include classes.dex in release bundles ([ad1cd83](https://github.com/d0nj/morphe-patches/commit/ad1cd83bd12a55b016779e22922201042d9f0e4d))

## [1.8.2](https://github.com/d0nj/morphe-patches/compare/v1.8.1...v1.8.2) (2026-12-14)


### 🐛 Bug Fixes

* **niagara:** support weather coordinates in 1.16.41 ([1b5644e](https://github.com/d0nj/morphe-patches/commit/1b5644e617dcb5c9c520d529c574c358e36faefb))
* **niagara:** support weather coordinates in 1.16.41 ([0769f71](https://github.com/d0nj/morphe-patches/commit/0769f711d728c9d2feceb243696736c6a4658eee))

## [1.8.0-dev.2](https://github.com/d0nj/morphe-patches/compare/v1.8.0-dev.1...v1.8.0-dev.2) (2026-12-13)

### 🐛 Bug Fixes

* **niagara:** read weather coordinates directly and narrow the Breezy launch match ([1082327](https://github.com/d0nj/morphe-patches/commit/108232765c795182edd9a700ee7e7ba5f17bd631)), closes [#33](https://github.com/d0nj/morphe-patches/issues/33)

## [1.8.0](https://github.com/d0nj/morphe-patches/compare/v1.7.0...v1.8.0) (2026-12-11)

### 🐛 Bug Fixes

* **niagara:** correct swapped weather coordinates ([42d058c](https://github.com/d0nj/morphe-patches/commit/42d058c5d99ea0ba7c1c4f8898edadbf82f89498))

### ✨ New Features

* **niagara:** name the weather provider in the powered-by footer ([b35adfa](https://github.com/d0nj/morphe-patches/commit/b35adfa073697d44d10acbed1c6ee47ddcd37e99))
* **niagara:** open Breezy Weather on weather strip long press ([e797a48](https://github.com/d0nj/morphe-patches/commit/e797a4897543eb097def7d7cca1588e19d7f43a5))

## [1.8.0-dev.1](https://github.com/d0nj/morphe-patches/compare/v1.7.0...v1.8.0-dev.1) (2026-12-11)

### 🐛 Bug Fixes

* **niagara:** correct swapped weather coordinates ([42d058c](https://github.com/d0nj/morphe-patches/commit/42d058c5d99ea0ba7c1c4f8898edadbf82f89498))

### ✨ New Features

* **niagara:** name the weather provider in the powered-by footer ([b35adfa](https://github.com/d0nj/morphe-patches/commit/b35adfa073697d44d10acbed1c6ee47ddcd37e99))
* **niagara:** open Breezy Weather on weather strip long press ([e797a48](https://github.com/d0nj/morphe-patches/commit/e797a4897543eb097def7d7cca1588e19d7f43a5))

## [1.7.0-dev.8](https://github.com/d0nj/morphe-patches/compare/v1.7.0-dev.7...v1.7.0-dev.8) (2026-12-09)

### ✨ New Features

* **niagara:** name the weather provider in the powered-by footer ([b35adfa](https://github.com/d0nj/morphe-patches/commit/b35adfa073697d44d10acbed1c6ee47ddcd37e99))

## [1.7.0-dev.7](https://github.com/d0nj/morphe-patches/compare/v1.7.0-dev.6...v1.7.0-dev.7) (2026-12-09)

### 🐛 Bug Fixes

* **niagara:** correct swapped weather coordinates ([42d058c](https://github.com/d0nj/morphe-patches/commit/42d058c5d99ea0ba7c1c4f8898edadbf82f89498))

### ✨ New Features

* **niagara:** open Breezy Weather on weather strip long press ([e797a48](https://github.com/d0nj/morphe-patches/commit/e797a4897543eb097def7d7cca1588e19d7f43a5))

## [1.7.0](https://github.com/d0nj/morphe-patches/compare/v1.6.0...v1.7.0) (2026-12-04)

### 🐛 Bug Fixes

* harden weather provider failure handling ([d54c528](https://github.com/d0nj/morphe-patches/commit/d54c528140d6241a600348a447a48f0d1baf1370))
* **niagara:** support 1.16.40 account record and keep pro flags consistent ([22ffb26](https://github.com/d0nj/morphe-patches/commit/22ffb2695728e8b188a458a28204c09facd55b5f))
* read weather coordinates by field name ([3631ffc](https://github.com/d0nj/morphe-patches/commit/3631ffce49117fccd488630b5f93677e0bbeacdb))
* retry weather fetch on upstream overload ([b6b61cb](https://github.com/d0nj/morphe-patches/commit/b6b61cb38e251eac134fa4f75b0c4b8b6a99bff5))
* use Breezy sourceFeelsLike for feels-like temperature ([9add906](https://github.com/d0nj/morphe-patches/commit/9add9065e08fd7e9db21e6c7ce2acfe6f10c9a9a))
* use hourly daylight flags for weather icons ([2c0dd58](https://github.com/d0nj/morphe-patches/commit/2c0dd58e105bd9004bd8049e5a9ed24b526577b6))

### ✨ New Features

* add Breezy Weather as a Niagara weather provider ([1942a72](https://github.com/d0nj/morphe-patches/commit/1942a726b10b4c89a18c33003827a9e55a86497d)), closes [#21](https://github.com/d0nj/morphe-patches/issues/21)
* add MET Norway as a Niagara weather provider ([f146c00](https://github.com/d0nj/morphe-patches/commit/f146c009dcb82bebcb37e8111cdb991c6818146b))
* **onlyoffice:** add custom AI provider with selectable protocol ([3557120](https://github.com/d0nj/morphe-patches/commit/3557120c672d4d3f2c2e97391fecadc498c352d1))

## [1.7.0-dev.6](https://github.com/d0nj/morphe-patches/compare/v1.7.0-dev.5...v1.7.0-dev.6) (2026-12-04)

### ✨ New Features

* **onlyoffice:** add custom AI provider with selectable protocol ([3557120](https://github.com/d0nj/morphe-patches/commit/3557120c672d4d3f2c2e97391fecadc498c352d1))

## [1.7.0-dev.5](https://github.com/d0nj/morphe-patches/compare/v1.7.0-dev.4...v1.7.0-dev.5) (2026-12-04)

### 🐛 Bug Fixes

* **niagara:** support 1.16.40 account record and keep pro flags consistent ([22ffb26](https://github.com/d0nj/morphe-patches/commit/22ffb2695728e8b188a458a28204c09facd55b5f))

## [1.7.0-dev.4](https://github.com/d0nj/morphe-patches/compare/v1.7.0-dev.3...v1.7.0-dev.4) (2026-11-04)

### ✨ New Features

* add MET Norway as a Niagara weather provider ([f146c00](https://github.com/d0nj/morphe-patches/commit/f146c009dcb82bebcb37e8111cdb991c6818146b))

## [1.7.0-dev.3](https://github.com/d0nj/morphe-patches/compare/v1.7.0-dev.2...v1.7.0-dev.3) (2026-11-03)

### 🐛 Bug Fixes

* use Breezy sourceFeelsLike for feels-like temperature ([9add906](https://github.com/d0nj/morphe-patches/commit/9add9065e08fd7e9db21e6c7ce2acfe6f10c9a9a))

## [1.7.0-dev.2](https://github.com/d0nj/morphe-patches/compare/v1.7.0-dev.1...v1.7.0-dev.2) (2026-11-03)

### 🐛 Bug Fixes

* harden weather provider failure handling ([d54c528](https://github.com/d0nj/morphe-patches/commit/d54c528140d6241a600348a447a48f0d1baf1370))

## [1.7.0-dev.1](https://github.com/d0nj/morphe-patches/compare/v1.6.1-dev.3...v1.7.0-dev.1) (2026-11-03)

### ✨ New Features

* add Breezy Weather as a Niagara weather provider ([1942a72](https://github.com/d0nj/morphe-patches/commit/1942a726b10b4c89a18c33003827a9e55a86497d)), closes [#21](https://github.com/d0nj/morphe-patches/issues/21)

## [1.6.1-dev.3](https://github.com/d0nj/morphe-patches/compare/v1.6.1-dev.2...v1.6.1-dev.3) (2026-11-02)

### 🐛 Bug Fixes

* retry weather fetch on upstream overload ([b6b61cb](https://github.com/d0nj/morphe-patches/commit/b6b61cb38e251eac134fa4f75b0c4b8b6a99bff5))

## [1.6.1-dev.2](https://github.com/d0nj/morphe-patches/compare/v1.6.1-dev.1...v1.6.1-dev.2) (2026-11-02)

### 🐛 Bug Fixes

* read weather coordinates by field name ([3631ffc](https://github.com/d0nj/morphe-patches/commit/3631ffce49117fccd488630b5f93677e0bbeacdb))

## [1.6.1-dev.1](https://github.com/d0nj/morphe-patches/compare/v1.6.0...v1.6.1-dev.1) (2026-11-02)

### 🐛 Bug Fixes

* use hourly daylight flags for weather icons ([2c0dd58](https://github.com/d0nj/morphe-patches/commit/2c0dd58e105bd9004bd8049e5a9ed24b526577b6))

## [1.6.0](https://github.com/d0nj/morphe-patches/compare/v1.5.0...v1.6.0) (2026-11-02)

### ✨ New Features

* split Firefox branding into icon, logo and name patches ([8d2fcb9](https://github.com/d0nj/morphe-patches/commit/8d2fcb917301feed27a79686b4cd7625aead61d8))

## [1.5.0](https://github.com/d0nj/morphe-patches/compare/v1.4.2...v1.5.0) (2026-11-01)

### ✨ New Features

* add Firefox Nightly branding patch ([cdcb33a](https://github.com/d0nj/morphe-patches/commit/cdcb33a40029115cf201f99ebad4b7d9ce91e3b8))

## [1.4.2](https://github.com/d0nj/morphe-patches/compare/v1.4.1...v1.4.2) (2026-11-01)

### 🐛 Bug Fixes

* locate the weather fetch structurally across Niagara versions ([6b56547](https://github.com/d0nj/morphe-patches/commit/6b565477f2e093116a32d097babce47ccc357d94))

## [1.4.1](https://github.com/d0nj/morphe-patches/compare/v1.4.0...v1.4.1) (2026-11-01)

### 🐛 Bug Fixes

* shorten patch descriptions ([4e9d8cd](https://github.com/d0nj/morphe-patches/commit/4e9d8cd12b84029a3d77f599832d9818b517bc46))

## [1.4.0](https://github.com/d0nj/morphe-patches/compare/v1.3.1...v1.4.0) (2026-11-01)

### ✨ New Features

* use Open-Meteo for Niagara weather without an account ([71a5257](https://github.com/d0nj/morphe-patches/commit/71a525713b3ebd8d3a878627ba89eddde667434b))

## [1.3.1](https://github.com/d0nj/morphe-patches/compare/v1.3.0...v1.3.1) (2026-09-11)

### 🐛 Bug Fixes

* merge English voices into the visible list and harden downloads ([0c1edc8](https://github.com/d0nj/morphe-patches/commit/0c1edc8f89675c14482577928eea0ac7a18fd5bc))
* remove English TTS voices patch ([af68c13](https://github.com/d0nj/morphe-patches/commit/af68c13aed738b50ebb8e9604847a13925370ed7))
* use sherpa-compatible model files with embedded metadata ([9418d96](https://github.com/d0nj/morphe-patches/commit/9418d966d85c0269c08fb1c22ba0781f9018f8c9))

## [1.3.0](https://github.com/d0nj/morphe-patches/compare/v1.2.2...v1.3.0) (2026-09-11)

### ✨ New Features

* add English TTS voices for AI Audio Novel Reader ([72996c4](https://github.com/d0nj/morphe-patches/commit/72996c4ea7e310256c54708bf7c71418f26e398d))

## [1.2.2](https://github.com/d0nj/morphe-patches/compare/v1.2.1...v1.2.2) (2026-09-11)

### 🐛 Bug Fixes

* allow Unlock premium patch on any NovelReader version ([e4ce242](https://github.com/d0nj/morphe-patches/commit/e4ce242a00f1fa5cce25e0c1ec2a86b1bae8b483))

## [1.2.1](https://github.com/d0nj/morphe-patches/compare/v1.2.0...v1.2.1) (2026-09-11)

### 🐛 Bug Fixes

* anchor Unlock Pro fingerprint to the niagarald account record ([90b09ec](https://github.com/d0nj/morphe-patches/commit/90b09ec17535348dfb01ebb9987ffd7a00be4020))
* suppress Channels diagnostic tip rendering as giant numbers on home feed ([f5db2c3](https://github.com/d0nj/morphe-patches/commit/f5db2c37a6d555fbe59b1eeffdc906a19e9b1d37))

## [1.2.0](https://github.com/d0nj/morphe-patches/compare/v1.1.0...v1.2.0) (2026-09-10)

### ✨ New Features

* support any launcher version via structural fingerprints ([249313e](https://github.com/d0nj/morphe-patches/commit/249313ead7a051a54f2358aa0dfa849e06bc45b5))

## [1.1.0](https://github.com/d0nj/morphe-patches/compare/v1.0.0...v1.1.0) (2026-09-10)

### ✨ New Features

* version-universal fingerprints (verified on 1.16.23/1.16.27/1.16.28) ([85e0c3a](https://github.com/d0nj/morphe-patches/commit/85e0c3a9dd3bcff426ace6cf5327eafd9fbe383c))

## 1.0.0 (2026-09-09)

### ✨ New Features

* d0nj Patches — Niagara Launcher (unlock Pro, remove analytics), AI Audio Novel Reader (unlock premium) ([edd7c8f](https://github.com/d0nj/morphe-patches/commit/edd7c8f6e5dc16ffe72186bb322330818da15a48))
