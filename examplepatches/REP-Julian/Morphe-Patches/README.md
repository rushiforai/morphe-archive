<div align="center">

<img src=".github/banner.svg?v=1.18.9" alt="REP-Julian Morphe Patches" width="100%"/>

<br/><br/>

[![Latest Release](https://img.shields.io/github/v/release/REP-Julian/Morphe-Patches?style=for-the-badge&label=RELEASE&logo=github&labelColor=0f172a&color=38bdf8)](https://github.com/REP-Julian/Morphe-Patches/releases/latest)
[![Build Status](https://img.shields.io/github/actions/workflow/status/REP-Julian/Morphe-Patches/release.yml?style=for-the-badge&label=BUILD&logo=githubactions&labelColor=0f172a&color=22c55e)](https://github.com/REP-Julian/Morphe-Patches/actions)
[![License](https://img.shields.io/badge/LICENSE-GPLv3-c084fc?style=for-the-badge&labelColor=0f172a)](LICENSE)

</div>

<br/>

<img src=".github/divider.svg" width="100%" alt=""/>

## <img src=".github/icons/patches-icon.svg" width="28" align="absmiddle" alt=""/> Patches list

> [v1.18.9](https://github.com/REP-Julian/Morphe-Patches/releases/latest) · `main` · **42 patches** · [Full details](PATCHES.md)

### Featured apps

<div align="center">

<table>
  <tr>
    <td align="center" width="180">
      <a href="PATCHES.md#last-extract">
        <img src=".github/icons/last-extract.svg" width="76" height="76" alt="Last Extract"/>
      </a>
      <br/>
      <a href="PATCHES.md#last-extract"><b>Last Extract</b></a>
      <br/>
      <sub><code>v0.0.45</code> · XAPK</sub>
      <br/>
      <sub>4 patches</sub>
    </td>
    <td align="center" width="180">
      <a href="PATCHES.md#punch-hero">
        <img src=".github/icons/punch-hero.svg" width="76" height="76" alt="Punch Hero"/>
      </a>
      <br/>
      <a href="PATCHES.md#punch-hero"><b>Punch Hero</b></a>
      <br/>
      <sub><code>v1.3.8</code> · APK</sub>
      <br/>
      <sub>4 patches</sub>
    </td>
    <td align="center" width="180">
      <a href="PATCHES.md#xp-hero">
        <img src=".github/icons/xp-hero.svg" width="76" height="76" alt="XP Hero"/>
      </a>
      <br/>
      <a href="PATCHES.md#xp-hero"><b>XP Hero</b></a>
      <br/>
      <sub><code>v26.2 – v27.2</code> · XAPK</sub>
      <br/>
      <sub>15 patches</sub>
    </td>
    <td align="center" width="180">
      <a href="PATCHES.md#undead-slayer">
        <img src=".github/icons/undead-slayer.svg" width="76" height="76" alt="Undead Slayer"/>
      </a>
      <br/>
      <a href="PATCHES.md#undead-slayer"><b>Undead Slayer</b></a>
      <br/>
      <sub><code>v2.0.0</code> · APK </sub>
      <br/>
      <sub>5 patches</sub>
    </td>
    <td align="center" width="180">
      <a href="PATCHES.md#they-are-coming">
        <img src=".github/icons/they-are-coming.svg" width="76" height="76" alt="They Are Coming"/>
      </a>
      <br/>
      <a href="PATCHES.md#they-are-coming"><b>They Are Coming</b></a>
      <br/>
      <sub><code>v1.30.1</code> · APKS</sub>
      <br/>
      <sub>5 patches</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="180">
      <a href="PATCHES.md#mini-militia">
        <img src=".github/icons/mini-militia.svg" width="76" height="76" alt="Mini Militia"/>
      </a>
      <br/>
      <a href="PATCHES.md#mini-militia"><b>Mini Militia</b></a>
      <br/>
      <sub><code>v5.6.0</code> · APKS</sub>
      <br/>
      <sub>4 patches</sub>
    </td>
    <td align="center" width="180">
      <a href="PATCHES.md#grow-castle">
        <img src=".github/icons/grow-castle.svg" width="76" height="76" alt="Grow Castle"/>
      </a>
      <br/>
      <a href="PATCHES.md#grow-castle"><b>Grow Castle</b></a>
      <br/>
      <sub><code>v1.51.10</code> · APKS</sub>
      <br/>
      <sub>5 patches</sub>
    </td>
  </tr>
</table>

</div>

<br/>

<img src=".github/divider.svg" width="100%" alt=""/>

## <img src=".github/icons/installing-icon.svg" width="28" align="absmiddle" alt=""/> Installing

Click the button below, or manually add this repo URL to **Morphe Manager**: `https://github.com/REP-Julian/Morphe-Patches`

<a href="https://morphe.software/add-source?github=REP-Julian/Morphe-Patches">
  <img src=".github/icons/add-to-morphe.svg" height="44" alt="+ Add to Morphe"/>
</a>

Manager needs Android 8.0 or later. Turn on **Pre-release patches** for this source to get early builds. Updates are fetched automatically from `patches-bundle.json`.

<br/>

<img src=".github/divider.svg" width="100%" alt=""/>

## <img src=".github/icons/building-icon.svg" width="28" align="absmiddle" alt=""/> Building

You need Java 21, the Android SDK (`ANDROID_HOME` or `sdk.dir` in `local.properties`), and a GitHub token with `read:packages`:

```bash
./gradlew :patches:buildAndroid --no-daemon
```

The build writes the Android-ready bundle (with `classes.dex`) to `patches/build/libs/`. See [CHANGELOG.md](CHANGELOG.md) for release history.

<br/>

<img src=".github/divider.svg" width="100%" alt=""/>

## <img src=".github/icons/disclaimer-icon.svg" width="28" align="absmiddle" alt=""/> Disclaimer

Everything in this repository is shared strictly for **personal experimentation and educational study**, with no warranties of any kind.

- **Personal & lawful use only.** Apply these patches solely to software you already own, hold a valid license for, or that is freely distributed. Never use this project to bypass paid licenses, unlock commercial subscriptions, or share modified binaries.
- **Source code only — zero APKs.** This repository hosts Kotlin patch definitions, build scripts, and metadata exclusively. No original or patched `.apk` / `.xapk` files are stored or served here.
- **Strictly non-commercial.** All patches here are free and open. There are no paid features, private tiers, or donations required — avoid any third party attempting to sell this bundle.
- **Proceed at your own discretion.** Patching third-party applications can break functionality, void support, or violate a publisher's terms of service, potentially resulting in account suspension or lost progress. You assume full responsibility for any outcome.
- **Independent project.** `REP-Julian/Morphe-Patches` is a community effort and has no official link, partnership, or endorsement from Morphe, ReVanced, Google, or any game publisher. All product names and trademarks remain the property of their respective owners.
- **Copyright & takedown notices.** If you represent a rights holder and believe a file or patch here raises a legal concern, please open an issue specifying the exact path and details so it can be addressed promptly.

<br/>

<img src=".github/divider.svg" width="100%" alt=""/>

## <img src=".github/icons/license-icon.svg" width="28" align="absmiddle" alt=""/> License

All original patch code and build tooling in `REP-Julian/Morphe-Patches` is released under the [GNU General Public License v3.0](LICENSE). In compliance with Morphe's upstream GPLv3 Section 7 terms:

- **Preserved notices (Section 7b):** Existing copyright headers, license texts, and legal disclaimers remain intact across all files.
- **Distinct identity (Sections 7c & 7e):** This is an independent third-party patch bundle built *to run with* Morphe; it does not claim Morphe's official name, branding, or endorsement.

This repository unifies earlier work from [Last-Extracted](https://github.com/REP-Julian/Last-Extracted) and [lopikss-patches](https://github.com/REP-Julian/lopikss-patches), standing on the open-source foundation of [ReVanced](https://github.com/ReVanced) and [Morphe](https://morphe.software). Full authorship and timestamps are preserved in the Git commit log.

<br/>

<img src=".github/footer.svg" width="100%" alt="Built for Morphe"/>
