# Engineering Checkpoint — 5-App Play Store Upgrade & Morphe CLI `--validate` Verification (`dev`)

- **Date:** 2026-12-15
- **Branch:** `dev`
- **Device Used for Stock APK Extraction:** Xiaomi 12T Pro (`22081212G` / `diting`, Android 15 / API 35, `arm64-v8a`, rooted — serial `49d8c506`)

## Stock APKs Pulled & Replaced (Old APKs Deleted)

| App | Package | Old Version | New Stock Version (`aapt2`) | `versionCode` | Local Storage Updated |
| :--- | :--- | :--- | :--- | ---: | :--- |
| **Locket Widget** | `com.locket.Locket` | `2.4.1` | **`2.5.0`** | `678` | `rea/locket/` + `apks/locket/` (4 splits) |
| **Facebook** | `com.facebook.katana` | `589.0.0.100.55` | **`590.1.0.55.111`** | `708024990` | `rea/facebook/` (8 splits) |
| **Tinder** | `com.tinder` | `17.46.1` | **`17.47.0`** | `17470025` | `rea/tinder/` (4 splits) |
| **Threads** | `com.instagram.barcelona` | `458.0.0.54.164` | **`459.0.0.50.69`** | `512908289` | `rea/threads/` (3 splits) |
| **CapCut** | `com.lemon.lvoverseas` | `20.5.0` | **`20.6.0`** | `20601600` | `rea/capcut/` (4 splits) |

*(Note: `com.instagram.android` and `com.google.android.apps.photos` installed on device `49d8c506` were still `458.0.0.58.163` and `8.3.0.1035852144`, matching existing `apks/`.)*

## Compatibility Target Updates
- `patches/src/main/kotlin/app/zaxor/patches/locket/shared/Constants.kt`: Added `2.5.0` (`minSdk = 32`) ahead of `2.4.1`, `2.2.3`, and experimental `null`.
- `patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookConstants.kt`: Added `590.1.0.55.111` (`minSdk = 30`) ahead of `589.0.0.100.55`.
- `patches/src/main/kotlin/app/zaxor/patches/tinder/shared/TinderConstants.kt`: Added `17.47.0` (`minSdk = 32`) ahead of `17.46.1`.
- `patches/src/main/kotlin/app/zaxor/patches/threads/shared/ThreadsConstants.kt`: Added `459.0.0.50.69` (`minSdk = 28`) ahead of `458.0.0.54.164`.
- `patches/src/main/kotlin/app/zaxor/patches/capcut/shared/CapCutConstants.kt`: Added `20.6.0` (`minSdk = 23`) ahead of `20.5.0`.
- `engineering/APPLICATION_REGISTRY.json`: Updated Locket Widget declared version to `2.5.0`.

## Verification Results
- **REA Package Analysis:**
  - `rea/locket/base.apk` (`2.5.0`, 22,114 classes, 2,159 resources) — **PASS**
  - `rea/tinder/base.apk` (`17.47.0`, 71,896 classes, 4,942 resources) — **PASS**
  - `rea/threads/base.apk` (`459.0.0.50.69`, 144,131 classes, 6,224 resources) — **PASS**
  - `rea/capcut/base.apk` (`20.6.0`) — JADX OOM at 4 GiB heap (`NOT_RUN` in JADX, fully validated via Morphe CLI `--validate` below).
- **Morphe CLI `v2.7.1-dev.5` (`--validate --continue-on-error`) against `patches-1.150.1-dev.1.mpp`:**
  - **Locket `2.5.0`:** Default `98/98` PASS (`0` failed); Full Opt-In (`+Play Store Shield +Custom App Name`) **`100/100` PASS (`0` failed)**; `dexdump -c` **`5/5` DEX files PASS**; `zipalign -p 4` + `apksigner verify` **PASS**.
  - **Tinder `17.47.0`:** Default `4/4` PASS (`0` failed); Clone Opt-In **`5/5` PASS (`0` failed)**; `apksigner verify` **PASS**.
  - **CapCut `20.6.0`:** Default `4/4` PASS (`0` failed); Clone Opt-In **`5/5` PASS (`0` failed)**.
  - **Threads `459.0.0.50.69`:** Default `4/4` PASS (`0` failed); Clone Opt-In **`5/5` PASS (`0` failed)**; `apksigner verify` **PASS**.
  - **Facebook `590.1.0.55.111`:** Default `4/4` PASS (`0` failed); Clone Opt-In **`5/5` PASS (`0` failed)**.
- **Gradle Unit Tests & Bundle Build:**
  - `:patches:assemble` — **PASS**
  - `:extensions:locket:test`, `:extensions:facebook:test`, `:extensions:tinder:test`, `:extensions:threads:test`, `:extensions:capcut:test` — **PASS**
- **CI Safety Gates:**
  - `scripts/bytecode_safety_gate.py` — **PASS** (`HIGH=0 MEDIUM=0 LOW=0 GUARDED=17`)
  - `scripts/verify_return_hooks_audit.py` — **PASS**
  - `scripts/portfolio_quality_gate.py` — **PASS** (`blockers=0 warnings=0`)
- **Live Device Runtime Install:** `NOT_RUN` (split-APK base-only patches verified with `dexdump -c` and `apksigner verify`; installing split APKs on non-root requires Morphe Manager / split-aware bundle patching).
