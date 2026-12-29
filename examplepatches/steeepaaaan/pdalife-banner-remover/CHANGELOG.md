## [1.2.0](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.21...v1.2.0) (2026-12-27)

### ✨ New Features

* make patch targeted per-game + add guide for new PDALIFE apps ([e9b51b2](https://github.com/steeepaaaan/pdalife-banner-remover/commit/e9b51b2637478f33bf77e666fb55ef5b5d920e98))

## [1.1.21](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.20...v1.1.21) (2026-12-26)

### 🐛 Bug Fixes

* ensure verifier script is game-agnostic ([a948381](https://github.com/steeepaaaan/pdalife-banner-remover/commit/a948381ffc12f7466675bb8d1d56e949e34a82fe))

## [1.1.20](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.19...v1.1.20) (2026-12-26)

### 🐛 Bug Fixes

* correct Slime Rancher hook installer offsets ([7ca271c](https://github.com/steeepaaaan/pdalife-banner-remover/commit/7ca271c518135be7db35f7b8935dcee62c6d5548))

## [1.1.19](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.18...v1.1.19) (2026-12-26)

### 🐛 Bug Fixes

* use vaddr directly as file offset ([47006c0](https://github.com/steeepaaaan/pdalife-banner-remover/commit/47006c02056dd85638acced0903be4258aefe212))

## [1.1.18](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.17...v1.1.18) (2026-12-26)

### 🐛 Bug Fixes

* use .so file size instead of build ID for game detection ([da982d6](https://github.com/steeepaaaan/pdalife-banner-remover/commit/da982d6f9b0e320a39377148e693101f50fcf3b7))

## [1.1.17](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.16...v1.1.17) (2026-12-26)

### 🐛 Bug Fixes

* build ID extraction via direct note scanning ([689aa8e](https://github.com/steeepaaaan/pdalife-banner-remover/commit/689aa8e7b5d9e050701886728b6adaea3d41a049))

## [1.1.16](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.15...v1.1.16) (2026-12-26)

### 🐛 Bug Fixes

* add missing kotlin.math.min import ([3e80719](https://github.com/steeepaaaan/pdalife-banner-remover/commit/3e807198ef64d87ad62e811e983f297fad204c61))
* build ID-based hook installer detection ([fd787fb](https://github.com/steeepaaaan/pdalife-banner-remover/commit/fd787fb8f426eb45b5141f31a445622763c44608))
* dynamic hook installer detection via ELF parsing ([1b7b9af](https://github.com/steeepaaaan/pdalife-banner-remover/commit/1b7b9af6e76ae420c53c4a194f390dae47f22dba))
* Kotlin compilation errors ([032418f](https://github.com/steeepaaaan/pdalife-banner-remover/commit/032418f7a6dbfdc9052b5c5b5e71cc4c68749672))
* Kotlin compilation errors ([798ca21](https://github.com/steeepaaaan/pdalife-banner-remover/commit/798ca211ee3821ce84fd5770b102e1c235f10048))
* Kotlin label syntax (use @ not :) ([9154fb6](https://github.com/steeepaaaan/pdalife-banner-remover/commit/9154fb6bff3cb4918d271c70ab9b9d3bba3a5b8d))
* more Kotlin compilation errors ([4d49041](https://github.com/steeepaaaan/pdalife-banner-remover/commit/4d49041497bfecd5e64342ffe0af445d1603023e))
* remaining Kotlin compilation errors ([a8c032f](https://github.com/steeepaaaan/pdalife-banner-remover/commit/a8c032f6234208f56c2f5b35dbfb47bd559940a2))

## [1.1.15](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.14...v1.1.15) (2026-12-26)

### 🐛 Bug Fixes

* verify-release.sh: use unzip -p for asset existence check ([fefaadc](https://github.com/steeepaaaan/pdalife-banner-remover/commit/fefaadc341631d964767638b347956c6ea1e1d13))

## [1.1.14](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.13...v1.1.14) (2026-12-26)

### 🐛 Bug Fixes

* add missing kotlin.math.min import ([1c2e890](https://github.com/steeepaaaan/pdalife-banner-remover/commit/1c2e89011af7d504c9147f1743612034e787a766))
* surgical patch v3 — NOP 4 functions + empty config assets ([748ea66](https://github.com/steeepaaaan/pdalife-banner-remover/commit/748ea6651fb685f88db1802665fe7d49421c4a90))

## [1.1.13](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.12...v1.1.13) (2026-12-26)

### 🐛 Bug Fixes

* minimal patch v2 — replace config assets with empty files ([9b46114](https://github.com/steeepaaaan/pdalife-banner-remover/commit/9b46114f8aa20521976b1f2267e470df47a36ef5))

## [1.1.12](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.11...v1.1.12) (2026-12-26)

### 🐛 Bug Fixes

* minimal patch — keep libPDALIFE.so intact, remove only config assets ([665c58c](https://github.com/steeepaaaan/pdalife-banner-remover/commit/665c58c7078a00a417508c58974c48a537d6cb33))

## [1.1.11](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.10...v1.1.11) (2026-12-26)

### 🐛 Bug Fixes

* Kotlin compile errors in surgical patch ([c9e359e](https://github.com/steeepaaaan/pdalife-banner-remover/commit/c9e359ea73451c44e31ce5b50cc847d5fc9b5462))
* restore plugin build, gate releases on classes.dex, fail loudly on missing pdalife artifacts ([9fe281c](https://github.com/steeepaaaan/pdalife-banner-remover/commit/9fe281cc51023a35721b2019e7fe9b19c18e0819))
* surgical patch — keep JNI_OnLoad/RegisterNatives, NOP hook installers instead ([fc603e5](https://github.com/steeepaaaan/pdalife-banner-remover/commit/fc603e5318e9f69958a2546581d97695750b0067))

## [1.1.11](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.10...v1.1.11) (2026-12-26)

### 🐛 Bug Fixes

* restore plugin build, gate releases on classes.dex, fail loudly on missing pdalife artifacts ([9fe281c](https://github.com/steeepaaaan/pdalife-banner-remover/commit/9fe281cc51023a35721b2019e7fe9b19c18e0819))

## [1.1.10](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.9...v1.1.10) (2026-12-26)

### 🐛 Bug Fixes

* add successCmd to reinstate name field in patches-bundle.json after release ([534f350](https://github.com/steeepaaaan/pdalife-banner-remover/commit/534f3502447cfef7f93d1c99fef79b063d2b44eb))

## [1.1.9](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.8...v1.1.9) (2026-12-26)

### 🐛 Bug Fixes

* inject name field into patches-bundle.json during release so Morphe Manager shows a source name instead of "unnamed" ([bd2d82e](https://github.com/steeepaaaan/pdalife-banner-remover/commit/bd2d82e0d26934e4d873381a26b732d6068743d1))

## [1.1.8](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.7...v1.1.8) (2026-12-26)

### 🐛 Bug Fixes

* add build status note to README ([01e6744](https://github.com/steeepaaaan/pdalife-banner-remover/commit/01e674455e68f81dc4b7c5ac12c9f365c3d25b77))

## [1.1.7](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.6...v1.1.7) (2026-12-26)

### 🐛 Bug Fixes

* add name field to patches-bundle.json so Morphe Manager shows a source name instead of "unnamed" ([044a25e](https://github.com/steeepaaaan/pdalife-banner-remover/commit/044a25e267049499cf633ac6803f6fa8f48e28a7))

## [1.1.6](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.5...v1.1.6) (2026-12-23)

### 🐛 Bug Fixes

* expose patch as public static Patch field for Morphe discovery ([03ce04d](https://github.com/steeepaaaan/pdalife-banner-remover/commit/03ce04d5ff34532084d617f1b7b6043a86fa9938))
* type patch field as Patch<ResourcePatchContext> for Morphe discovery ([8ce172e](https://github.com/steeepaaaan/pdalife-banner-remover/commit/8ce172e66d9b1183368a8809f2205c2f0d2b1127))

## [1.1.5](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.4...v1.1.5) (2026-12-23)

### 🐛 Bug Fixes

* Morphe cannot load patches from .mpp ([23e4983](https://github.com/steeepaaaan/pdalife-banner-remover/commit/23e4983cecb3ff77517b77af11e1409aa8548a81))

## [1.1.4](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.3...v1.1.4) (2026-12-23)

### 🐛 Bug Fixes

* make Gradle version dynamic to match semantic-release version ([1e2b5cd](https://github.com/steeepaaaan/pdalife-banner-remover/commit/1e2b5cd062ae1fb61bda3802d0d1a75c5e263954))

## [1.1.3](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.2...v1.1.3) (2026-12-23)

### 🐛 Bug Fixes

* mpp task reads from compileKotlin output instead of classes ([3bd88e8](https://github.com/steeepaaaan/pdalife-banner-remover/commit/3bd88e8008c03f91b3db4082eb85ea3624aa15a9))

## [1.1.2](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.1...v1.1.2) (2026-12-23)

### 🐛 Bug Fixes

* align Gradle version with release 1.1.1 so .mpp artifact name matches ([d89e58f](https://github.com/steeepaaaan/pdalife-banner-remover/commit/d89e58f3a115c145b664339ed11c87658f9cbee9))

## [1.1.1](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.1.0...v1.1.1) (2026-12-23)

### 🐛 Bug Fixes

* ELF parse ArrayIndexOutOfBoundsException in PDALIFE banner patch (v1.1.1) ([16ce317](https://github.com/steeepaaaan/pdalife-banner-remover/commit/16ce317a36ae6ede59614b6cdff4f5b07b4a0e30))
* Kotlin Long/Int comparison error in ELF parser ([71b632d](https://github.com/steeepaaaan/pdalife-banner-remover/commit/71b632d7e17724dd659b991694c8c848b18fab2b))

## [1.1.0](https://github.com/steeepaaaan/pdalife-banner-remover/compare/v1.0.0...v1.1.0) (2026-12-22)

### ✨ New Features

* make patch universal — works on any app with PDALIFE injection ([de1d168](https://github.com/steeepaaaan/pdalife-banner-remover/commit/de1d1680c495c6236ef2a5f7ea5f9fd2f586ee83))

## 1.0.0 (2026-12-22)

### 🐛 Bug Fixes

* add package-lock.json for npm cache ([e59211a](https://github.com/steeepaaaan/pdalife-banner-remover/commit/e59211aae4ce7f2e983ba3af6ebe5c55af13df16))
* correct rawResourcePatch import path ([3b5096a](https://github.com/steeepaaaan/pdalife-banner-remover/commit/3b5096ade3acb7c7dd8fddea4f5f91682f000f45))

### ✨ New Features

* add GitHub Actions auto-build for .mpp releases ([f72af71](https://github.com/steeepaaaan/pdalife-banner-remover/commit/f72af718409e89c0d4922af01259b02d70a1a5df))
* add working Gradle build setup for .mpp output ([f62bcf2](https://github.com/steeepaaaan/pdalife-banner-remover/commit/f62bcf2f94131638eb4487e5126cc09bb59246a3))
* initial PDALIFE banner and toast remover patch ([a9fa954](https://github.com/steeepaaaan/pdalife-banner-remover/commit/a9fa95453605f0896dc8f9caf4e5589f10eabb88))
