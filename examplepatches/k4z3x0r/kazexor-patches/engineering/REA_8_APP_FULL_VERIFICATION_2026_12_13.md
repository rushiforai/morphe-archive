# 8-App Full Real-APK REA Verification Report — 2026-12-13

- **Base Revision:** `origin/dev` (`6e5b4ef7`, `v1.137.0-dev.2`)
- **Morphe CLI:** `morphe-desktop-2.7.0-dev.5-all.jar`
- **APK Corpus Location:** `C:\Users\KazeLAB\Documents\GitHub\zaxor-patches\apks\` (local git-excluded)

## 1. Full Default & Isolated Lab Real-APK Matrix (8 / 8 PASS, 0 Failed Patches)

| # | Application | Stock Target Version | Default Patches Applied | Failed | Classes Modified (Full) | Isolated Flag-Lab Classes Modified (Through R8/Redex) | Elapsed | Status |
| :---: | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| 1 | **Zalo** (`com.zing.zalo`) | `26.12.01` (`zalo.apks`) | **56 / 56** | **0** | 340 / 56,663 | Built-in `ZaloDynamicFlagLab` / `ZaloRemoteConfig` | 24.9s | `PASS` |
| 2 | **Locket** (`com.locket.Locket`) | `2.2.3` (`locket-2.2.3-stock.apkm`) | **63 / 63** | **0** | 50 / 24,757 | Built-in `LocketRemoteConfigStore` + Hermes | 5.0s | `PASS` |
| 3 | **Messenger** (`com.facebook.orca`) | `590.0.0.61.199` | **147 / 147** | **0** | 394 / 182,810 | **82 / 182,810** (`Messenger MobileConfig & Internal Developer Lab`) | 38.8s | `PASS` |
| 4 | **Netflix** (`com.netflix.mediaclient`) | `9.95.0 build 3 74836` (`netflix.apks`) | **70 / 70** | **0** | 200 / 80,296 | **4 / 80,296** (`Netflix A/B Experiments & Flag Lab`, Widevine-L1-safe) | 16.3s | `PASS` |
| 5 | **Google Maps** (`com.google.android.apps.maps`) | `26.49.00.1032234246` (`maps.apks`) | **45 / 45** | **0** | 695 / 73,470 | **251 / 73,470** (`Maps Phenotype & Hidden Features Lab`) | 16.1s | `PASS` |
| 6 | **Spotify** (`com.spotify.music`) | `9.2.8.2987` | **39 / 39** | **0** | 83 / 114,481 | **45 / 114,481** (`Spotify Remote Config & Flag Explorer`) | 9.5s | `PASS` |
| 7 | **Google Photos** (`com.google.android.apps.photos`) | `8.4.0.1038368332` | **34 / 34** | **0** | 451 / 76,606 | **18 / 76,606** (`Photos Phenotype & Dynamic Flag Lab`) | 37.7s | `PASS` |
| 8 | **Instagram** (`com.instagram.android`) | `458.0.0.58.163` (`base.apk`) | **34 / 34** | **0** | 42 / 255,482 | **41 / 255,482** (`Instagram MobileConfig & Internal Developer Lab`) | 7.2s | `PASS` |

**Totals:** **488 / 488** default patches applied cleanly across all 8 official stock APKs with **0 failures**, **0 `PatchException`s**, and **0 `SEVERE` errors**.

## 2. Structural Flag-Lab REA Findings

- `StructuralFlagHookEngine` v2 (`9240c16f`) successfully penetrated both **Redex** (`Messenger`: 82 classes, `Instagram`: 41 classes via `MobileConfigUnsafeContext` interface matching) and **R8** (`Maps`: 251 classes, `Photos`: 18 classes via Phenotype/GServices URI & interface matching; `Spotify`: 45 classes via RemoteConfig/ProductState anchors; `Netflix`: 4 FastProperty classes with strict `NETFLIX_DRM_DENYLIST` isolation).
- **Honest Runtime Note:** All 8 APKs passed Morphe bytecode patching, DEX recompilation, resource rebuild, and APK signing (`PASS`). On-device interactive UI/network testing across Android API 30–37 remains `REAL_DEVICE_TEST_REQUIRED` per `AGENTS.md` Rule 15–16.
