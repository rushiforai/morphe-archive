## [1.3.0](https://github.com/fyfixCOM/vn-patches/compare/v1.2.1...v1.3.0) (2026-12-06)

### ✨ New Features

* **vn:** disable in-app update prompts ([bc98582](https://github.com/fyfixCOM/vn-patches/commit/bc985826df9f3654b681c837a1a8cfec0b90c551)), closes [#5](https://github.com/fyfixCOM/vn-patches/issues/5) [#5](https://github.com/fyfixCOM/vn-patches/issues/5)
* **vn:** remove the Made with VN ending card ([da09d0d](https://github.com/fyfixCOM/vn-patches/commit/da09d0d5e945c7f2c2978b0152aee0b25c146a04)), closes [#4](https://github.com/fyfixCOM/vn-patches/issues/4) [#4](https://github.com/fyfixCOM/vn-patches/issues/4)

## [1.2.1](https://github.com/fyfixCOM/vn-patches/compare/v1.2.0...v1.2.1) (2026-12-06)

### 🐛 Bug Fixes

* **vn:** match premium gates structurally so 2.26.2 unlocks again ([191d1bc](https://github.com/fyfixCOM/vn-patches/commit/191d1bc445e915e777670fae93cb73e4e9916c8f)), closes [#2](https://github.com/fyfixCOM/vn-patches/issues/2) [#2](https://github.com/fyfixCOM/vn-patches/issues/2)

## [1.2.0](https://github.com/fyfixCOM/vn-patches/compare/v1.1.0...v1.2.0) (2026-12-04)

### ✨ New Features

* **vn:** add Hide export nags patch ([b324aa0](https://github.com/fyfixCOM/vn-patches/commit/b324aa0958b6eda313ec23f9cc26dd1c7ebf426c))
* **vn:** add Hide projects ads patch ([ccc4202](https://github.com/fyfixCOM/vn-patches/commit/ccc4202d581b39e2e37babf23f52af91d825b09b))
* **vn:** obfuscation-resilient premium unlock via PremiumServiceImpl and FORCE_PRO gates ([40134a9](https://github.com/fyfixCOM/vn-patches/commit/40134a99ceca8cef52cfe991df8754a4147d92ad))

### 🐛 Bug Fixes

* **build:** pass GITHUB_TOKEN to Gradle for GitHub Packages resolution ([6c72d62](https://github.com/fyfixCOM/vn-patches/commit/6c72d625d3eaf198af6f7abb0a952abbe23c1081))

### 🚀 Updated App Support

* **vn:** declare 2.20.0, 2.22.1 and 2.26.2 targets plus version-unpinned fallback ([6ae8719](https://github.com/fyfixCOM/vn-patches/commit/6ae8719ed685a1826c92b974df13048a21e77b66))

## [1.2.0-dev.2](https://github.com/fyfixCOM/vn-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-12-04)

### 🐛 Bug Fixes

* **build:** pass GITHUB_TOKEN to Gradle for GitHub Packages resolution ([6c72d62](https://github.com/fyfixCOM/vn-patches/commit/6c72d625d3eaf198af6f7abb0a952abbe23c1081))

## [1.2.0-dev.1](https://github.com/fyfixCOM/vn-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-12-04)

### ✨ New Features

* **vn:** add Hide export nags patch ([b324aa0](https://github.com/fyfixCOM/vn-patches/commit/b324aa0958b6eda313ec23f9cc26dd1c7ebf426c))
* **vn:** add Hide projects ads patch ([ccc4202](https://github.com/fyfixCOM/vn-patches/commit/ccc4202d581b39e2e37babf23f52af91d825b09b))
* **vn:** obfuscation-resilient premium unlock via PremiumServiceImpl and FORCE_PRO gates ([40134a9](https://github.com/fyfixCOM/vn-patches/commit/40134a99ceca8cef52cfe991df8754a4147d92ad))

### 🚀 Updated App Support

* **vn:** declare 2.20.0, 2.22.1 and 2.26.2 targets plus version-unpinned fallback ([6ae8719](https://github.com/fyfixCOM/vn-patches/commit/6ae8719ed685a1826c92b974df13048a21e77b66))

## 1.1.0 (2026-12-04)

### ✨ New Features

* standalone **Hide Pro tab & upgrade prompts** patch — hide the Pro/crown entry point without unlocking anything

### 🔧 Improvements

* broader ad & analytics SDK coverage: ironSource/LevelPlay, Chartboost, InMobi, Tapjoy, Yandex AppMetrica
* manifest hardening: 15 more tracking broadcast-receiver prefixes and Google Analytics ADID/SSAID opt-outs
* modular premium patch: UI hiding decoupled from the entitlement unlock

## 1.0.0 (2026-12-03)

### ✨ New Features

* VN patches — premium unlock, ad & analytics SDK disable, manifest tracking opt-outs ([e65ef37](https://github.com/fyfixCOM/vn-patches/commit/e65ef37d78f5ed136d1cf092544fa0f7dfde287d))

### 🐛 Bug Fixes

* add missing PATCHES_END marker in README ([abe836c](https://github.com/fyfixCOM/vn-patches/commit/abe836c2cdf43e85b3d63ea2dec87723d53cccbe))
* import InstructionExtensions.addInstructions in DisableAdSdksPatch ([0f575b4](https://github.com/fyfixCOM/vn-patches/commit/0f575b4fd1b6b0bf952e8e11f6c6fa3567f70ea0))
