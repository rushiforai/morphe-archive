# Technical release history through 1.4.0

All notable changes to this repository are documented in this file.

## [1.4.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.1...v1.4.0) (2026-12-25)

### ✨ New Features

* **Bypass Iran domains & IPs**: Replaced stock `geoip.dat`/`geosite.dat` (~27 MB → 8.3 MB) with [Chocolate4U/Iran-v2ray-rules](https://github.com/Chocolate4U/Iran-v2ray-rules) (`geoip-lite` + full `geosite` including `PRIVATE`), routing `.ir`, `geosite:ir`, `geoip:ir`, and `geoip:private` direct and blocking `geosite:ads` ([0d4a736](https://github.com/NaxonM/morphe-jumpjump-patches/commit/0d4a736256fc0d11c0f77d331d5428658687111b), [9a4b60a](https://github.com/NaxonM/morphe-jumpjump-patches/commit/9a4b60ada4753f80f68ecc1b40887f636a5d6f09)).
* **Custom DNS & LAN bypass**: Added customizable `primaryDns`/`secondaryDns` options, `setMetered(false)` (Android 10+), and RFC1918 LAN `excludeRoute` (Android 13+) ([0d4a736](https://github.com/NaxonM/morphe-jumpjump-patches/commit/0d4a736256fc0d11c0f77d331d5428658687111b)).
* **Expanded Iran app bypass list**: Increased default Split Tunneling bypass list from 21 to 48 Iranian apps ([0d4a736](https://github.com/NaxonM/morphe-jumpjump-patches/commit/0d4a736256fc0d11c0f77d331d5428658687111b)).
* **Centered Mod Info dialog**: Replaced the bottom sheet (and removed the fake drag handle and temporary startup HUD) with a clean centered modal dialog and isolated Android 13+ `LocaleManager` for Android 12 ART safety ([72413bd](https://github.com/NaxonM/morphe-jumpjump-patches/commit/72413bd4cd09d5cfa1fb0d88595468d67fb2d142), [0d4a736](https://github.com/NaxonM/morphe-jumpjump-patches/commit/0d4a736256fc0d11c0f77d331d5428658687111b)).
* **Deep APK debloat (-32.4 MiB total)**: Removed `libpag.so`/`libffavc.so`, `explorestack/`, `org/apache/tika/`, dead ad/media/compose/billing SDKs, `FirebaseSessions`/`Transport` registrars, and dead `GeneratedPluginRegistrant` entries — **57,924** dead classes stripped (`166.12 MiB` → `133.71 MiB`) ([7cf262a](https://github.com/NaxonM/morphe-jumpjump-patches/commit/7cf262acb76cc6064f6622d8e45c16d45a05461f), [55de1b0](https://github.com/NaxonM/morphe-jumpjump-patches/commit/55de1b0696ddd063b65a39f1f90cc6b32df27608)).

### 🐛 Bug Fixes

* Fixed `RunCoreLibDaemon` crash on VPN disconnect (`NoClassDefFoundError` on R8-merged `androidx.privacysandbox.ads.adservices.topics.a`) and `PackageInfoPlugin` crash (`gms.internal.ads.p`) by keeping 32 required R8-merged synthetics ([55de1b0](https://github.com/NaxonM/morphe-jumpjump-patches/commit/55de1b0696ddd063b65a39f1f90cc6b32df27608)).
* Fixed `proxyConnectorStart` hook to target `registerE` (`connectorStartOptions` JSON) and switched to full `geosite.dat` for `geosite:private` support ([9a4b60a](https://github.com/NaxonM/morphe-jumpjump-patches/commit/9a4b60ada4753f80f68ecc1b40887f636a5d6f09)).
* Added `dependsOn(bypassLimitsAndUnlocksPatch)` to `Hide locked VIP servers` and fixed regex-safe response rewriting ([72413bd](https://github.com/NaxonM/morphe-jumpjump-patches/commit/72413bd4cd09d5cfa1fb0d88595468d67fb2d142)).

### 📝 Documentation

* Added Persian README ([README.fa.md](../README.fa.md)) and language switcher ([0e6b2eb](https://github.com/NaxonM/morphe-jumpjump-patches/commit/0e6b2eb)).

## [1.3.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.0...v1.3.1) (2026-12-24)

### 🐛 Bug Fixes

* keep original JumpJumpVPN label by default and set APKM metadata with APKMirror link ([d3cd734](https://github.com/NaxonM/morphe-jumpjump-patches/commit/d3cd734281e5bf2a9c5b938d5e24886c1194286c))

## [1.3.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.2...v1.3.0) (2026-12-24)

### ✨ New Features

* add Custom package name and Custom app icon patches ([441de4f](https://github.com/NaxonM/morphe-jumpjump-patches/commit/441de4f207f9ee549d6e42b4e93bd34a9f712c84))

## [1.2.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.1...v1.2.2) (2026-12-24)

### 🐛 Bug Fixes

* stop false oops dialog on fresh install, rename patches, redesign MOD pill and bottom sheet ([d5ebf06](https://github.com/NaxonM/morphe-jumpjump-patches/commit/d5ebf061eb66c0c30bf977acf36ef0dcca7ab522))

## [1.2.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.0...v1.2.1) (2026-12-23)

### 🐛 Bug Fixes

* revert Mod Theme picker and show MOD info pill only on Home screen ([2da2f11](https://github.com/NaxonM/morphe-jumpjump-patches/commit/2da2f11e0e70bb216e3abfe0d7eaa69bea5cb6bc))

## [1.2.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.3...v1.2.0) (2026-12-23)

### ✨ New Features

* add visible MOD info pill on top bar and 4-preset Mod Theme selector ([fa5be77](https://github.com/NaxonM/morphe-jumpjump-patches/commit/fa5be7721808325c41c94fa465e1af1c2db833a7))

## [1.1.3](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.2...v1.1.3) (2026-12-23)

### 🐛 Bug Fixes

* sync live update dot on 3.6.5 MOD badge and add Add-to-Morphe badge to README ([965a7ea](https://github.com/NaxonM/morphe-jumpjump-patches/commit/965a7eaac1c34812171ef29bb70bff668f905638))

## [1.1.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.1...v1.1.2) (2026-12-23)

### 🐛 Bug Fixes

* respect Android 13+ per-app LocaleManager in splash and update checker ([a55c145](https://github.com/NaxonM/morphe-jumpjump-patches/commit/a55c1459a4616c67a69ac21c28578310ce91c58b))

## [1.1.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.0...v1.1.1) (2026-12-23)

### 🐛 Bug Fixes

* update via Morphe Manager, sync BuildConfig version, make 3.6.5 MOD badge clickable ([a6386e2](https://github.com/NaxonM/morphe-jumpjump-patches/commit/a6386e28a18714865811ba0f034c404770a9070f))

## [1.1.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.0.0...v1.1.0) (2026-12-23)

### ✨ New Features

* trim changelog to key changes and add GitHub Releases update checker ([6e9419f](https://github.com/NaxonM/morphe-jumpjump-patches/commit/6e9419f440894f8b29b5fc08665d0b3d5d9cacf2))

## 1.0.0 (2026-12-23)

### ✨ New Features

* add App Shortcuts, GitHub Repo button, and edge-to-edge splash insets ([8d37dc1](https://github.com/NaxonM/morphe-jumpjump-patches/commit/8d37dc1dd61d587487cdf5eea3e89a8141e60a92))
* add Hide VIP Servers patch and real QuickTileService state sync ([d0ebd94](https://github.com/NaxonM/morphe-jumpjump-patches/commit/d0ebd9465d23736d8d68fe0cb8e2c1ab187b28cf))
* add localized Mod Changelog Splash patch and keep account login enabled ([8d9fae4](https://github.com/NaxonM/morphe-jumpjump-patches/commit/8d9fae425d6119ef289d1ba9af853d8fdf271b1c))
* port JumpJump VPN 3.6.5 patches to Morphe ([89fc0f9](https://github.com/NaxonM/morphe-jumpjump-patches/commit/89fc0f97fa426ef3b517557b726faab751d6ad70))

### 🐛 Bug Fixes

* set splitMode=2 for Bypass VPN and split Hide Account Section patch ([7c81aa1](https://github.com/NaxonM/morphe-jumpjump-patches/commit/7c81aa1780415dd53e1de01a5f0460d511902d80))
