## [1.5.1](https://github.com/frednickler/Morphe_Patches/compare/v1.5.0...v1.5.1) (2026-12-30)

### 🐛 Bug Fixes

* **asr:** keep Firebase ComponentDiscovery registrars intact to prevent playback crash in Morphe Manager ([8f46708](https://github.com/frednickler/Morphe_Patches/commit/8f46708900bde53b7ebcf8859c943db918e8940c))

## [1.5.0](https://github.com/frednickler/Morphe_Patches/compare/v1.4.0...v1.5.0) (2026-12-30)

### ✨ New Features

* **asr:** add ASR Voice Recorder (com.nll.asr 555) Pro, Ad-Free & Telemetry removal patch ([8c44559](https://github.com/frednickler/Morphe_Patches/commit/8c4455943caec2287483525498a2ddf09cc5853f))

## [1.4.0](https://github.com/frednickler/Morphe_Patches/compare/v1.3.1...v1.4.0) (2026-12-14)

### ✨ New Features

* **stabmag:** add Stab Premium (com.maz.combo3891 5.2) Unlock Premium & Remove Ads patch ([b7ae70c](https://github.com/frednickler/Morphe_Patches/commit/b7ae70cf23e8ff6648eaef0255e9761ead2f5c2c))

## [1.3.1](https://github.com/frednickler/Morphe_Patches/compare/v1.3.0...v1.3.1) (2026-12-02)

### 🐛 Bug Fixes

* **surfforecast:** use exact 'membership' RevenueCat entitlement key ([7731390](https://github.com/frednickler/Morphe_Patches/commit/77313905eb85d86ef85302a1c1a25a5b01a5e892))

## [1.3.0](https://github.com/frednickler/Morphe_Patches/compare/v1.2.0...v1.3.0) (2026-12-02)

### ✨ New Features

* **surfforecast:** add Surf-Forecast (com.snowfore.surfforecast.com 3.0.2) Pro & Ad-Free patch ([5952592](https://github.com/frednickler/Morphe_Patches/commit/59525926769b26d2781ad78044b7c4ee84d7837c))

## [1.2.0](https://github.com/frednickler/Morphe_Patches/compare/v1.1.1...v1.2.0) (2026-12-02)

### ✨ New Features

* **surfline:** unlock PREMIUM_CAMS, CAMS, and FORECAST_CAMS without breaking forecasts ([b2a8ba7](https://github.com/frednickler/Morphe_Patches/commit/b2a8ba70364b1fce5593471c4c8c2122883a2306))

## [1.1.1](https://github.com/frednickler/Morphe_Patches/compare/v1.1.0...v1.1.1) (2026-12-02)

### 🐛 Bug Fixes

* **surfline:** switch to Ad-Free Cams & UI patch so forecasts load cleanly ([eda8580](https://github.com/frednickler/Morphe_Patches/commit/eda8580731a5ab1ff184192aee768f4d76d71288))

## [1.1.0](https://github.com/frednickler/Morphe_Patches/compare/v1.0.4...v1.1.0) (2026-12-02)

### ✨ New Features

* add Surfline (com.surfline.android 13.3.2) Premium Plus patch ([de5899e](https://github.com/frednickler/Morphe_Patches/commit/de5899eef7786d3f27006b20a420b3304d3fbd87))

## [1.0.4](https://github.com/frednickler/Morphe_Patches/compare/v1.0.3...v1.0.4) (2026-12-02)

### 🐛 Bug Fixes

* merge standalone APKs, 16KB zipalign, and set extractNativeLibs=true ([14fa95e](https://github.com/frednickler/Morphe_Patches/commit/14fa95eff5dd52c9dc835732dfdd8375b43cf2fd))

## [1.0.3](https://github.com/frednickler/Morphe_Patches/compare/v1.0.2...v1.0.3) (2026-12-02)

### 🐛 Bug Fixes

* **swellnet:** use valid 4-part productIdentifier swellnet_pro_000_1y so Swellnet Pro unlocks ([db9ffa2](https://github.com/frednickler/Morphe_Patches/commit/db9ffa2ee2171945b14fcde6687fd5be913e8c32))

## [1.0.2](https://github.com/frednickler/Morphe_Patches/compare/v1.0.1...v1.0.2) (2026-12-02)

### 🐛 Bug Fixes

* **swellnet:** use v10/v11 register pair for const-wide to prevent VerifyError ([849f744](https://github.com/frednickler/Morphe_Patches/commit/849f74476882cd7989e49fbc54d54d1fc60ded2e))

## [1.0.1](https://github.com/frednickler/Morphe_Patches/compare/v1.0.0...v1.0.1) (2026-12-02)

### 🐛 Bug Fixes

* **swellnet:** use RNPurchasesConverters, fix logIn/purchaseResult maps, and cover all RNPurchasesModule hooks ([e7441a0](https://github.com/frednickler/Morphe_Patches/commit/e7441a05bf04e2fe5a111d11344459b433bd02dc))

## 1.0.0 (2026-12-02)

### ✨ New Features

* initialize clean patches repository for Into the Dead 2, True Surf, and Swellnet ([69a87b0](https://github.com/frednickler/Morphe_Patches/commit/69a87b026ff5a2c68c54d0b082c7c49cb495107b))

# Changelog

All notable changes to this project will be documented in this file.

## [1.0.0] - 2026-12-02

### ✨ Initial Clean Release

- **Into the Dead 2 (`com.pikpok.dr2.play` v1.89.0)**:
  - `AD Instant Rewards` — LevelPlay rewarded-video instant grant + LevelPlay, Tapjoy, and Meta interstitial ad suppression.
  - `Full IAP Unlock` — Java-side `AndroidStore` purchase, consume, acknowledge, and receipt verification bypasses.
  - `PlayCore Bypass` — `PlayAssetDeliveryUnityWrapper` spoof to prevent splash-screen freezes on re-signed split bundles.
  - `Native IAP Patch` — 12 static ARM64 hex patches in `lib/arm64-v8a/libil2cpp.so`.
- **True Surf (`com.trueaxis.truesurf` v1.2.32)**:
  - `Free IAP` — `GoogleBillingHelper` Java bypass + 3 static ARM64 native patches in `lib/arm64-v8a/libtrueaxis.so` (offline purchase verification, 999,999 clams, Perfect Storm, and Frequent Flyer unlocks).
- **Swellnet (`com.app.swellnet` v5.3.1)**:
  - `Unlock Premium` — 3-layer RevenueCat bypass (`CustomerInfoFactory`, `CommonKt`, and `RNPurchasesModule`) unlocking Swellnet Pro forecasts and HD cameras.
- **Tooling & Documentation**:
  - Zero-hardcode `LocalPatchRunner`, `scripts/patch-app.sh` end-to-end patch/sign/install workflow, `scripts/verify-anchors.py` native update checker, and detailed per-app guides under `apps/`.
