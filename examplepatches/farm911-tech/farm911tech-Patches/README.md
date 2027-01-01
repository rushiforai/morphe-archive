# farm911tech's Patches 🩹
[![License](https://img.shields.io/badge/License-GPL_v3-yellow.svg)](https://opensource.org/licenses/GPL-3.0)
[![Latest Release](https://img.shields.io/github/v/release/farm911-tech/farm911tech-Patches?style=for-the-badge&color=blueviolet&logo=github)](https://github.com/farm911-tech/farm911tech-Patches/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)

## ❓ About

Patches for the best apps from Playstore🛍️

### How to use these patches 🤔

[Add this source to Morphe](https://morphe.software/add-source?github=farm911-tech/farm911tech-Patches)

Or download the `.mpp` file from [Releases](https://github.com/farm911-tech/farm911tech-Patches/releases)
and patch with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.1.5](https://github.com/farm911-tech/farm911tech-Patches/releases/tag/v1.1.5)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;5 patches total
<details open>
<summary>📦 Ezan Vakti&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 9.5.22-ps | 9.5.22 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable PairIP check](#disable-pairip-check) | Bypasses Ezan Vakti's Java PairIP signature check (SignatureCheck.verifyIntegrity/verifySignatureMatches). The native PairIP VM check in pairipcore may still react to re-signed builds. Tested on 9.5.22-ps (755). |  |
| [Remove Ads](#remove-ads) | Disables Ezan Vakti ads by forcing the ads-enabled gates (Lis/d1;->g/f) to false. Tested on 9.5.22-ps (755). |  |
| [Unlock Premium](#unlock-premium) | Unlocks Ezan Vakti premium by forcing the RevenueCat entitlement check and the persisted subscriber (isabone) gates to true. Tested on 9.5.22-ps (755). |  |

</details>

<details open>
<summary>📦 Mackolik&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 8.5.9 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Remove Ads](#remove-ads) | Disables Mackolik ads by forcing the ads-blocked gates (wr/b i/S0) and the overlay interstitial gate (wr/b A2) to true. Tested on 8.5.9 (8590). |  |
| [Unlock Premium](#unlock-premium) | Unlocks Mackolik PRO by forcing the ads-blocked/PRO gates (wr/b i/S0), the pro-account prefs (R/Z) and the per-sport isPro header getters to true. Tested on 8.5.9 (8590). |  |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License
farm911tech Patches are licensed under the [GNU General Public License v3.0](LICENSE)
