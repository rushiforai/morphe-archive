## [1.4.0](https://github.com/AbShaheen184/Media-Patches/compare/v1.3.0...v1.4.0) (2026-12-24)

### ✨ New Features

* **monet:** add Monet 1.1.10 premium unlock support ([7e0a94d](https://github.com/AbShaheen184/Media-Patches/commit/7e0a94d0de9f3802a93399d002587a72cf52fc92))

### 🐛 Bug Fixes

* **monet:** d43.s() computed entitlement uses .locals 1+v0 to fix VerifyError on TV ([0d4e41f](https://github.com/AbShaheen184/Media-Patches/commit/0d4e41f9655443cb5a7f753f804df838c35dec95))

## [1.1.0](https://github.com/AbShaheen184/Media-Patches/compare/v1.0.0...v1.1.0) (2026-12-21)

### ✨ New Features

* add Monet 1.1.9 premium unlock patch ([a5c5717](https://github.com/AbShaheen184/Media-Patches/commit/a5c5717de25d998009b38a680829ca45aec8ef58))
* add MovieBox 4.0.05 support ([0ee014b](https://github.com/AbShaheen184/Media-Patches/commit/0ee014bc7dd454f5bb7437bfc9bf67f0e5d8dbe4))
* add MovieBox TV 1.2.4.1214.03 support ([8a244f4](https://github.com/AbShaheen184/Media-Patches/commit/8a244f4bc44eb6117297de5beaf7174d510ca3c4))

### 🐛 Bug Fixes

* **monet:** d43.s() computed entitlement uses .locals 1+v0 to fix VerifyError on TV ([0d4e41f](https://github.com/AbShaheen184/Media-Patches/commit/0d4e41f9655443cb5a7f753f804df838c35dec95))

## [1.3.0](https://github.com/AbShaheen184/Media-Patches/compare/v1.2.0...v1.3.0) (2026-12-18)

### ✨ New Features

* add Monet 1.1.9 premium unlock patch ([c2962d3](https://github.com/AbShaheen184/Media-Patches/commit/c2962d37c1e3300ccbc452f783e969166ea20449))

## [1.2.0](https://github.com/AbShaheen184/Media-Patches/compare/v1.1.0...v1.2.0) (2026-12-14)

### ✨ New Features

* add MovieBox TV 1.2.4.1214.03 support ([9f2f149](https://github.com/AbShaheen184/Media-Patches/commit/9f2f149c4fa94f16ff188ea3808fb7719733d2c3))

## [1.1.0](https://github.com/AbShaheen184/Media-Patches/compare/v1.0.0...v1.1.0) (2026-12-14)

### ✨ New Features

* add MovieBox 4.0.05 support ([0ee014b](https://github.com/AbShaheen184/Media-Patches/commit/0ee014bc7dd454f5bb7437bfc9bf67f0e5d8dbe4))

## 1.0.0 (2026-12-14)

### ✨ New Features

* add CinemaHQ 9.2 support ([3e3a9ff](https://github.com/AbShaheen184/Media-Patches/commit/3e3a9ff40eedfff3681a6157f9895f800d0a9583))
* add CinemaHQ patches for version 8.9 and APKM file type ([db00ab8](https://github.com/AbShaheen184/Media-Patches/commit/db00ab8156834fffabd2191d71590dc263fb51f9))
* add MovieBox patches with support for 4.0.04.1127.03 ([4ec81fd](https://github.com/AbShaheen184/Media-Patches/commit/4ec81fd460c2b666e166b89abaa669b3584ee13b))
* add MovieBox TV patches for 1.2.3.1113.03 ([6a6248b](https://github.com/AbShaheen184/Media-Patches/commit/6a6248b6c1b63dbf24f75352d8bfd0e4cd2523d9))
* fix instruction removal logic in setBody for bytecode patches ([9568775](https://github.com/AbShaheen184/Media-Patches/commit/9568775d9b6eccd7af74d7558b7adc5b28c55733))
* release version 1.2.0 with CinemaHQ patches ([00ca251](https://github.com/AbShaheen184/Media-Patches/commit/00ca2514328dfc294043c60bc02b9b6f02afbcc2))
* rename patch bundle to Cinema HQ Patched ([c4e4e36](https://github.com/AbShaheen184/Media-Patches/commit/c4e4e36a8ed654a01aa979a7604360575f29350c))
* support APKM, XAPK, APKS and APK file types for CinemaHQ 8.9 ([c6bea11](https://github.com/AbShaheen184/Media-Patches/commit/c6bea1175ffd5490e19c883302a0947a13866675))
* suppress Hopmn keep-app-free consent dialog ([dd78fcf](https://github.com/AbShaheen184/Media-Patches/commit/dd78fcfed860b663611afa7b6169a8304880219a))
* update CinemaHQ patches for v9.1 (add EarnFM, remove Appsalt, fix Hopmn/startForeground, fix setBody) ([3fd13fa](https://github.com/AbShaheen184/Media-Patches/commit/3fd13faae826fd8f903dd535b7b19d0be48d5dc4))

### 🐛 Bug Fixes

* adjust invokeSuper parameter types for Morphe patcher ([122e994](https://github.com/AbShaheen184/Media-Patches/commit/122e9946152000828e0f34c4556c69c1e0479afd))
* clear try/catch blocks in setBody to prevent invalid dex on Morphe ([23f670f](https://github.com/AbShaheen184/Media-Patches/commit/23f670f9372888cf19f3ba7f9528795851803fd9))
* collapse on instructionList to avoid leftover anchor instruction ([f24e569](https://github.com/AbShaheen184/Media-Patches/commit/f24e569c8eea5867f125bb8b9e8c873a46609e3b))
* robustly clear try blocks via reflection fallback ([522d36d](https://github.com/AbShaheen184/Media-Patches/commit/522d36d37296e3d2b289cfa8d0c6933f623cacb6))
* use getTryBlocks() instead of reflection for tryBlocks field ([c7e3f70](https://github.com/AbShaheen184/Media-Patches/commit/c7e3f704790692e7e48b29e5638229ad9205ec6b))
* walk class hierarchy to clear try blocks ([7cc16df](https://github.com/AbShaheen184/Media-Patches/commit/7cc16df0c012b852e87846dc4098b40bd0cb2a4e))

## [1.2.4](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.2.3...v1.2.4) (2026-11-27)

### 🐛 Bug Fixes

* collapse on instructionList to avoid leftover anchor instruction ([f24e569](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/f24e569c8eea5867f125bb8b9e8c873a46609e3b))

## [1.2.3](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.2.2...v1.2.3) (2026-11-27)

### 🐛 Bug Fixes

* walk class hierarchy to clear try blocks ([7cc16df](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/7cc16df0c012b852e87846dc4098b40bd0cb2a4e))

## [1.2.2](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.2.1...v1.2.2) (2026-11-27)

### 🐛 Bug Fixes

* robustly clear try blocks via reflection fallback ([522d36d](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/522d36d37296e3d2b289cfa8d0c6933f623cacb6))

## [1.2.1](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.2.0...v1.2.1) (2026-11-27)

### 🐛 Bug Fixes

* use getTryBlocks() instead of reflection for tryBlocks field ([c7e3f70](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/c7e3f704790692e7e48b29e5638229ad9205ec6b))

## [1.2.0](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.1.1...v1.2.0) (2026-11-27)

### ✨ New Features

* rename patch bundle to Cinema HQ Patched ([c4e4e36](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/c4e4e36a8ed654a01aa979a7604360575f29350c))

## [1.1.1](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.1.0...v1.1.1) (2026-11-27)

### 🐛 Bug Fixes

* clear try/catch blocks in setBody to prevent invalid dex on Morphe ([23f670f](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/23f670f9372888cf19f3ba7f9528795851803fd9))

## [1.1.0](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.0.0...v1.1.0) (2026-11-27)

### ✨ New Features

* update CinemaHQ patches for v9.1 (add EarnFM, remove Appsalt, fix Hopmn/startForeground, fix setBody) ([3fd13fa](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/3fd13faae826fd8f903dd535b7b19d0be48d5dc4))

### 🐛 Bug Fixes

* adjust invokeSuper parameter types for Morphe patcher ([122e994](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/122e9946152000828e0f34c4556c69c1e0479afd))

## 1.0.0 (2026-11-05)

### ✨ New Features

* add CinemaHQ patches for version 8.9 and APKM file type ([db00ab8](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/db00ab8156834fffabd2191d71590dc263fb51f9))
* fix instruction removal logic in setBody for bytecode patches ([9568775](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/9568775d9b6eccd7af74d7558b7adc5b28c55733))
* release version 1.2.0 with CinemaHQ patches ([00ca251](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/00ca2514328dfc294043c60bc02b9b6f02afbcc2))
* support APKM, XAPK, APKS and APK file types for CinemaHQ 8.9 ([c6bea11](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/c6bea1175ffd5490e19c883302a0947a13866675))

## [1.1.0](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/compare/v1.0.0...v1.1.0) (2026-11-05)

### ✨ New Features

* fix instruction removal logic in setBody for bytecode patches ([9568775](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/9568775d9b6eccd7af74d7558b7adc5b28c55733))

## 1.0.0 (2026-11-05)

### ✨ New Features

* add CinemaHQ patches for version 8.9 and APKM file type ([db00ab8](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/db00ab8156834fffabd2191d71590dc263fb51f9))
* support APKM, XAPK, APKS and APK file types for CinemaHQ 8.9 ([c6bea11](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/c6bea1175ffd5490e19c883302a0947a13866675))

## 1.0.0 (2026-11-05)

### ✨ New Features

* add CinemaHQ patches for version 8.9 and APKM file type ([db00ab8](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/db00ab8156834fffabd2191d71590dc263fb51f9))
* support APKM, XAPK, APKS and APK file types for CinemaHQ 8.9 ([c6bea11](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/c6bea1175ffd5490e19c883302a0947a13866675))

## 1.0.0 (2026-11-05)

### ✨ New Features

* add CinemaHQ patches for version 8.9 and APKM file type ([db00ab8](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/db00ab8156834fffabd2191d71590dc263fb51f9))
* support APKM, XAPK, APKS and APK file types for CinemaHQ 8.9 ([c6bea11](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/c6bea1175ffd5490e19c883302a0947a13866675))

## 1.0.0 (2026-11-05)

### ✨ New Features

* add CinemaHQ patches for version 8.9 and APKM file type ([db00ab8](https://github.com/AbShaheen184/CinemaHQ-Morphe_Patches/commit/db00ab8156834fffabd2191d71590dc263fb51f9))
