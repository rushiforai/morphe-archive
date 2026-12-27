## [1.8.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.7.0...v1.8.0) (2026-12-26)

- Support RuStore 1.118.0.4
- Disable the login-before-download gate triggered when advertising IDs are zeroed
- Update startup cancellation for the renamed tabs-order worker
- Target Morphe 2.9.1 (Morphe Manager 2.12)

## [1.7.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.6.0...v1.7.0) (2026-12-16)

- Support RuStore 1.117.1.0
- Fix Restore secure-session compatibility when native libraries are stripped

## [1.6.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.5.0...v1.6.0) (2026-12-13)

- Update patch targets and upstream audit baselines for RuStore 1.117.0.3
- Disable the new power metrics analytics flag
- Drop targets for the removed subscription update worker while keeping startup cleanup for older installs
- Target Morphe 2.9.0 (Morphe Manager 2.11) and extract native libraries for on-demand resource decoding

## [1.5.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.4.0...v1.5.0) (2026-12-04)

- Support RuStore 1.116.0.1
- Consolidate the 19 patches into 10 selectable patches, keeping Kaspersky background scan separate
- Block startup ad-placement requests, home-feed promotions, web game app tracking URLs, Tracer log sampling, and extra onboarding prompts

## [1.4.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.3.0...v1.4.0) (2026-11-14)

- Added RuStore 1.114.0.3 support.
- Added a patch that disables web games.
- Blocked post-view ad requests and VPN state in ad requests.

## [1.3.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.2.0...v1.3.0) (2026-11-04)

- Added RuStore 1.113.2.0 support.
- Added patches that disable review prompts, ad-link auto-install and TV install.
- Blocked push metrics and promo tracking pixels.
- Startup now cancels background work left from earlier versions.

## [1.2.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.12...v1.2.0) (2026-10-05)

- Added RuStore 1.111.0.3 support.
- Added remote and cached network policy blocking.
- Fixed device identifiers, gaming profile and background updates.

## [1.1.12](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.11...v1.1.12) (2026-09-11)

### 🐛 Bug Fixes

* **RuStore:** replace SDK device identifiers ([91ff20e](https://github.com/Freeman022026/rustore-privacy-patches/commit/91ff20e7f9116501c13233cbbfdf65765f5de055))

## [1.1.11](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.10...v1.1.11) (2026-09-11)

### 🐛 Bug Fixes

* **RuStore:** block direct telemetry and persisted push services ([c49e4e5](https://github.com/Freeman022026/rustore-privacy-patches/commit/c49e4e5dd6e6b8ebe2d52adb83e1cad56a4e4888))

## [1.1.10](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.9...v1.1.10) (2026-09-04)

### 🚀 Updated App Support

* **RuStore:** support RuStore 1.109.1.0 ([431fe65](https://github.com/Freeman022026/rustore-privacy-patches/commit/431fe65e25e2793330d5269c0abf178f5f21e0f5))

## [1.1.9](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.8...v1.1.9) (2026-09-04)

### 🚀 Updated App Support

* **RuStore:** support RuStore 1.109.0.2 ([df90d89](https://github.com/Freeman022026/rustore-privacy-patches/commit/df90d89f011c1625725a955a57a409d718296e24))

## [1.1.8](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.7...v1.1.8) (2026-08-25)

### 🐛 Bug Fixes

* allow automatic updates to complete in foreground ([03d0ceb](https://github.com/Freeman022026/rustore-privacy-patches/commit/03d0ceb61cfac5aa8c60a11bea46384e3b8d99bc))

## [1.1.7](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.6...v1.1.7) (2026-08-24)

### 🐛 Bug Fixes

* **background:** restore automatic-update scheduling ([8396c77](https://github.com/Freeman022026/rustore-privacy-patches/commit/8396c776dd8375e4e1d1ae1c71a61e950d83ec91))

## [1.1.6](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.5...v1.1.6) (2026-08-22)

### 🐛 Bug Fixes

* **privacy:** keep background work update-only ([ada12e6](https://github.com/Freeman022026/rustore-privacy-patches/commit/ada12e651aa847b1241c32b962ed47d23b54b895))

## [1.1.5](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.4...v1.1.5) (2026-08-22)

### 🐛 Bug Fixes

* adapt patches to RuStore 1.108 ([3bd514f](https://github.com/Freeman022026/rustore-privacy-patches/commit/3bd514f6d8a2d9d4c17bcf843eb331edcdbcfc43))

## [1.1.4](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.3...v1.1.4) (2026-08-22)

### 🐛 Bug Fixes

* **RuStore:** support RuStore 1.108.0.2 ([1bb0360](https://github.com/Freeman022026/rustore-privacy-patches/commit/1bb03601ffca589e03800fd69dffd94b9df5457f))

### 🚀 Updated App Support

* **RuStore:** support RuStore 1.108.0.2 ([f59d23e](https://github.com/Freeman022026/rustore-privacy-patches/commit/f59d23e46af8c9d2aedfc023cf25291f8d6e0844))

## [1.1.3](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.2...v1.1.3) (2026-08-18)

### 🐛 Bug Fixes

* Resolve Update All crash ([3ca0aae](https://github.com/Freeman022026/rustore-privacy-patches/commit/3ca0aaeead5ec79f4340c973f55c91c5d2b9c674))

## [1.1.2](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.1...v1.1.2) (2026-08-17)

### 🐛 Bug Fixes

* Preserve disabled manifest components ([d173ab0](https://github.com/Freeman022026/rustore-privacy-patches/commit/d173ab080a21fa961db5195d6fb0aa669220c73e))

## [1.1.1](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.1.0...v1.1.1) (2026-08-17)

### 🐛 Bug Fixes

* Add Morphe bundle icon ([ceeac8e](https://github.com/Freeman022026/rustore-privacy-patches/commit/ceeac8e6145cf02699e13b3adbbf12467c917752))

## [1.1.0](https://github.com/Freeman022026/rustore-privacy-patches/compare/v1.0.0...v1.1.0) (2026-08-17)

### ✨ New Features

* split RuStore patches by feature ([f64bdb3](https://github.com/Freeman022026/rustore-privacy-patches/commit/f64bdb3b41a7faaf77fb0983f08bb0b5008e8c3e))

## 1.0.0 (2026-08-17)

### ✨ New Features

* publish RuStore privacy patch ([9c3d922](https://github.com/Freeman022026/rustore-privacy-patches/commit/9c3d922b09230e71103cbbde6dbd840cf1f9a5a4))

# Changelog
