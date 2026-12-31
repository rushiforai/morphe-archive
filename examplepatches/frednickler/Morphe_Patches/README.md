<div align="center">

# 🧩 Morphe_Patches

**Personal collection of Morphe patches, local patching tools, and technical update guides for Into the Dead 2, True Surf, and Swellnet.**

[![Release](https://img.shields.io/github/v/release/frednickler/Morphe_Patches?style=for-the-badge&logo=github&color=5865F2)](https://github.com/frednickler/Morphe_Patches/releases)
[![Build Status](https://img.shields.io/github/actions/workflow/status/frednickler/Morphe_Patches/release.yml?branch=main&style=for-the-badge&logo=githubactions&logoColor=white&label=Release)](https://github.com/frednickler/Morphe_Patches/actions/workflows/release.yml)
[![License: GPL v3](https://img.shields.io/github/license/frednickler/Morphe_Patches?style=for-the-badge&color=forestgreen)](LICENSE)
[![Add to Morphe](https://img.shields.io/badge/Morphe-Add%20Source-8A2BE2?style=for-the-badge&logo=android&logoColor=white)](https://morphe.software/add-source?github=frednickler/Morphe_Patches)

[Supported Apps](#-supported-apps) • [Patches List](#-patches-list) • [Local Patching](#-local-patching-workflow) • [Updating for New App Releases](#-updating-for-new-app-releases) • [Repository Layout](#-repository-layout) • [Building](#%EF%B8%8F-building-from-source)

</div>

---

## 📱 Supported Apps

Each app has its own dedicated workspace folder under `apps/` containing full technical documentation, reverse-engineering notes, version-update checklists, and a gitignored `apks/` drop folder:

| App | Package | Target Version | Bundle Type | Patches | Detailed Guide |
|---|---|---:|---|---|---|
| **Into the Dead 2** | `com.pikpok.dr2.play` | `1.89.0` | XAPK / ZIP | Instant Ad Rewards, Full IAP Unlock, PlayCore Bypass, Native IAP (`libil2cpp.so`) | [apps/intothedead2/README.md](apps/intothedead2/README.md) |
| **True Surf** | `com.trueaxis.truesurf` | `1.2.32` | APKM | Free IAP + Subscriptions (`GoogleBillingHelper` + `libtrueaxis.so`) | [apps/truesurf/README.md](apps/truesurf/README.md) |
| **Swellnet** | `com.app.swellnet` | `5.3.1` | XAPK | Unlock Swellnet Pro (`CustomerInfoFactory` + `CommonKt` + `RNPurchasesModule`) | [apps/swellnet/README.md](apps/swellnet/README.md) |
| **Surfline** | `com.surfline.android` | `13.3.2` | APKM | Ad-Free & Premium Cams (`EntitlementsManager`) | [apps/surfline/README.md](apps/surfline/README.md) |
| **Surf-Forecast** | `com.snowfore.surfforecast.com` | `3.0.2` | XAPK | Unlock Pro + Ad-Free (`CustomerInfoFactory` + `CommonKt` + `RNPurchasesModule`) | [apps/surfforecast/README.md](apps/surfforecast/README.md) |
| **Stab Premium (StabMag)** | `com.maz.combo3891` | `5.2` | XAPK | Unlock Premium & Remove Ads (`PurchaseHelper` + `BaseClass` + `GenericUtilsKt`) | [apps/stabmag/README.md](apps/stabmag/README.md) |
| **ASR Voice Recorder** | `com.nll.asr` | `555-arm64-v8a` | APK | Unlock Pro, Remove Ads & Telemetry (`BillingPreferences` + Manifest Privacy) | [apps/asr/README.md](apps/asr/README.md) |

---

## 🚀 How to Use with Morphe Manager

On Android with **Morphe Manager** installed, add this repository as a patch source:

[![Add Source to Morphe](https://img.shields.io/badge/Import%20to%20Morphe-Click%20Here-8A2BE2?style=for-the-badge&logo=android&logoColor=white)](https://morphe.software/add-source?github=frednickler/Morphe_Patches)

Direct URL: **https://morphe.software/add-source?github=frednickler/Morphe_Patches**

---

## 🩹 Patches List

<!-- PATCHES_START EXPANDED -->
> **[v1.5.1](https://github.com/frednickler/Morphe_Patches/releases/tag/v1.5.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;11 patches total
<details open>
<summary>📦 Into the Dead 2&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 1.89.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AD Instant Rewards](#ad-instant-rewards) | Grants rewarded-video rewards instantly and skips interstitial startup ads. |  |
| [Full IAP Unlock](#full-iap-unlock) | Unlocks every purchase in the game for free. Tap buy and it is yours — no Google Play payment screen appears and you are never charged. Subscriptions like VIP membership show as pre-owned, so just open them, no purchase needed. |  |
| [Native IAP Patch](#native-iap-patch) | Patches the game's native code directly so purchases and subscriptions (including VIP) are approved on your own device, with no helper library loaded at runtime. |  |
| [PlayCore Bypass](#playcore-bypass) | Spoofs PlayAssetDeliveryUnityWrapper to always report assets as downloaded and available locally. |  |

</details>

<details open>
<summary>📦 Surfline&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 13.3.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Ad-Free & Premium Cams](#ad-free-premium-cams) | Unlocks Premium surf cams, removes pre-roll cam ads and home ad banners, and keeps forecasts working. |  |

</details>

<details open>
<summary>📦 ASR Voice Recorder&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 555-arm64-v8a |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable Telemetry & Ad ID](#disable-telemetry-ad-id) | Disables Firebase Analytics, Crashlytics, Sessions, and Ad ID permissions in AndroidManifest.xml. |  |
| [Unlock Pro, Remove Ads & Telemetry](#unlock-pro-remove-ads-telemetry) | Unlocks all ASR Pro features (Lifetime), removes ads, disables Firebase/Crashlytics telemetry, and bypasses signature tamper checks. |  |

</details>

<details open>
<summary>📦 True Surf&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.2.32 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Free IAP](#free-iap) | Unlocks all in-app purchases, Clams, Perfect Storm, and Frequent Flyer subscriptions for free. |  |

</details>

<details open>
<summary>📦 Surf-Forecast&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.0.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Unlocks Surf-Forecast Pro features (12-day & hourly forecasts, unlimited breaks, alerts) and removes ads. |  |

</details>

<details open>
<summary>📦 Swellnet&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 5.3.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Unlocks Swellnet Pro / Premium surf forecasts, high-definition camera feeds, and removes ads. |  |

</details>

<details open>
<summary>📦 Stab Premium&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 5.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium & Remove Ads](#unlock-premium-remove-ads) | Unlocks Stab Premium articles and videos, removes free-view limits, and disables banner/video ads. |  |

</details>

<!-- PATCHES_END -->

---

## 💻 Local Patching Workflow

This repository includes a **zero-hardcode** local patching pipeline (`LocalPatchRunner` + `scripts/patch-app.sh`) that automatically extracts split bundles (`.xapk`, `.apkm`, `.zip`), merges them into **one standalone, individually installable ARM64 APK** (with `android:extractNativeLibs="true"` and split-APK manifest requirements stripped), runs Morphe bytecode patches, applies ARM64 native `.so` patches, aligns with 16 KB page alignment (`zipalign -P 16 4`), signs with `apksigner`, cleans up temp files, and optionally installs directly via `adb install -r`.

### Prerequisites
- **JDK 21+** (Temurin / OpenJDK)
- **Android SDK** (`build-tools` for `zipalign` & `apksigner`, `platform-tools` for `adb`), configured via `ANDROID_HOME` or `local.properties` (`sdk.dir=/path/to/Android/sdk`)
- **Python 3** (for `scripts/verify-anchors.py` and README generation)

### One-Command Patch, Sign & Install (Standalone APK per App)
1. Drop the original unpatched bundle (`.xapk`, `.apkm`, or `.zip`) into `apps/<app>/apks/`.
2. Run:
   ```bash
   ./scripts/patch-app.sh intothedead2 --install
   ./scripts/patch-app.sh truesurf --install
   ./scripts/patch-app.sh swellnet --install
   ```
3. You can also pass an input file from anywhere on disk without copying it into `apps/<app>/apks/`:
   ```bash
   ./scripts/patch-app.sh swellnet --input ~/Downloads/Swellnet_5.3.1.xapk --install
   ```
4. Each app produces **one standalone signed APK** at `apps/<app>/output/signed/<app>-patched-signed.apk` that can be copied to any ARM64 Android phone and installed individually by tapping it (or via `adb install -r`). Pass `--splits` if you prefer unmerged split APKs (`adb install-multiple -r`), or `--keep-work` / `--keep-unsigned` to inspect intermediates.

### Running Gradle Patch Runners Directly (Unsigned Only)
```bash
./gradlew :patches:runIntoTheDead2PatchRunner
./gradlew :patches:runTrueSurfPatchRunner
./gradlew :patches:runSwellnetPatchRunner
# Override input path on the fly:
./gradlew :patches:runTrueSurfPatchRunner -Pinput=/path/to/truesurf.apkm
```

---

## 🔄 Updating for New App Releases

When a new version of any app drops:

1. **Check native ARM64 anchors first** (for Into the Dead 2 and True Surf):
   ```bash
   python3 scripts/verify-anchors.py intothedead2 /path/to/new_bundle.zip
   python3 scripts/verify-anchors.py truesurf     /path/to/new_bundle.apkm
   ```
   This inspects `libil2cpp.so` / `libtrueaxis.so` directly inside the `.xapk`/`.apkm`/`.zip` in memory and reports whether every hex anchor still has a unique match (`Matches = 1`) or needs updating.
2. **Test local patching & install**:
   ```bash
   ./scripts/patch-app.sh <app> --input /path/to/new_bundle --install
   ```
3. **Update `TARGET_VERSION`** inside `patches/src/main/kotlin/app/<app>/patches/shared/Constants.kt` (and update any broken anchors/fingerprints using the per-app guide in `apps/<app>/README.md`).
4. **Rebuild the `.mpp` bundle and refresh metadata**:
   ```bash
   ./gradlew :patches:buildAndroid generatePatchesList
   python3 .github/scripts/generate_patches_readme.py frednickler/Morphe_Patches main patches-list.json README.md --expanded
   ```
5. **Commit using Conventional Commits** (used by Semantic Release CI):
   - `bump(<app>): update target support to vX.Y.Z` -> patch release
   - `fix(<app>): ...` -> patch release
   - `feat(<app>): ...` -> minor release

---

## 📂 Repository Layout

```text
Morphe_Patches/
├── apps/                                # Per-app docs, update checklists, & local APK staging
│   ├── intothedead2/
│   │   ├── README.md                    # Technical guide & update checklist
│   │   └── apks/                        # (gitignored) Drop original XAPK/ZIP here
│   ├── truesurf/
│   │   ├── README.md                    # Technical guide, ARM64 disassembly & update checklist
│   │   └── apks/                        # (gitignored) Drop original APKM here
│   └── swellnet/
│       ├── README.md                    # Technical guide, RevenueCat 3-layer hooks & update checklist
│       └── apks/                        # (gitignored) Drop original XAPK here
├── patches/
│   ├── build.gradle.kts                 # Morphe patch metadata & Gradle runner tasks
│   └── src/main/kotlin/app/
│       ├── shared/LocalPatchRunner.kt   # Shared zero-hardcode bundle/split patcher engine
│       ├── intothedead2/                # Ads, Billing, PlayCore, Native IL2CPP + PatchRunner
│       ├── truesurf/                    # Billing + Native libtrueaxis.so + PatchRunner
│       └── swellnet/                    # RevenueCat 3-layer Premium unlock + PatchRunner
├── scripts/
│   ├── patch-app.sh                     # End-to-end local patch -> zipalign -> sign -> ADB install
│   └── verify-anchors.py                # Fast native hex-anchor verifier for new app versions
├── .github/                             # Release & PR workflows + README patch table generator
├── gradle/                              # Gradle wrapper & dependency version catalog
├── CHANGELOG.md
├── patches-bundle.json
├── patches-list.json
└── settings.gradle.kts
```

---

## 🛠️ Building from Source

```bash
# Compile the Morphe patch package (.mpp) -> patches/build/libs/patches-<version>.mpp
./gradlew :patches:buildAndroid

# Build + regenerate patches-list.json
./gradlew generatePatchesList
```

---

## ⚠️ Disclaimer & License

This project is provided for **educational and personal research purposes only**.
Licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for Morphe compatibility notice terms.
