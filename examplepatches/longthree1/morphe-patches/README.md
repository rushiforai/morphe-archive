<h1 align="center">SoundCloud Combined Patches</h1>

<p align="center">
  SoundCloud patches for <a href="https://morphe.software">Morphe</a> — Vietnamese language, Android Auto Home, ad &amp; tracking removal, AMOLED dark theme, and optional UI tweaks.
</p>

<p align="center">
  <a href="https://github.com/longthree1/morphe-patches/releases/latest"><img alt="Latest release" height="26" src="https://img.shields.io/github/v/release/longthree1/morphe-patches?display_name=tag&label=Release&style=for-the-badge"></a>
  <a href="https://github.com/longthree1/morphe-patches/releases"><img alt="Total downloads" height="26" src="https://img.shields.io/github/downloads/longthree1/morphe-patches/total?label=Downloads&style=for-the-badge"></a>
  <a href="#included-patches"><img alt="SoundCloud target version" height="26" src="https://img.shields.io/badge/SoundCloud-2026.11.27-FF5500?style=for-the-badge"></a>
  <a href="LICENSE"><img alt="License" height="26" src="https://img.shields.io/github/license/longthree1/morphe-patches?style=for-the-badge"></a>
  <a href="https://github.com/longthree1/morphe-patches/stargazers"><img alt="GitHub stars" src="https://img.shields.io/github/stars/longthree1/morphe-patches?style=social"></a>
</p>

## Quick Start

<a href="https://morphe.software/add-source?github=longthree1/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44">
</a>

1. **Add the patch source:** Tap **Add to Morphe** above, or manually add `https://github.com/longthree1/morphe-patches` in **Morphe Manager → Sources → `+`**.
2. **Get the target app:** Download the official SoundCloud `.apkm` matching the target version below (e.g. from APKMirror). Do **not** unsplit or convert it — Morphe patches `.apkm` files directly.
3. **Patch & install:** Select **SoundCloud** in Morphe Manager, review your patches *(enable **Expert Mode** to toggle opt-in patches)*, then patch and install.

## Included Patches

<!-- PATCHES_START EXPANDED -->
> **Bundle [`v1.2.0`](https://github.com/longthree1/morphe-patches/releases/tag/v1.2.0)** · **Target:** SoundCloud `2026.11.27-release` (`383020`, `APKM`, Android 10+) · **9 patches** (7 default, 2 opt-in)

| Patch | Description | Default |
| --- | --- | :---: |
| **AMOLED dark theme** | Changes dark theme surfaces, the bottom navigation bar, and the mini-player footer to true black (#000000) for AMOLED screens while preserving SoundCloud orange accents. | On |
| **Disable analytics** | Stops SoundCloud's TrackingHandler from storing and dispatching analytics events. Other tracking SDKs and online services remain active. | On |
| **Disable consent popup** | Uses SoundCloud's no-op consent controller to skip the OneTrust popup. Does not grant consent or disable tracking; select Disable analytics separately. | On |
| **Enable SoundCloud Go** | Enables client-side Go+ UI flags and standard-quality (SQ) offline track/playlist caching. High-quality audio streaming (HQ / 256kbps AAC) and high-quality downloads do NOT work because stream quality entitlements are enforced server-side. | On |
| **Hide Cast icon** | Hides SoundCloud's Cast button in both the toolbar menu and standalone media route views. | Off (opt-in) |
| **Hide Message icon** | Hides SoundCloud's direct message / inbox icon on user profile headers and the top toolbar. | Off (opt-in) |
| **Home in Android Auto** | Fills the car Home tab with regular cover tiles from the phone's Home, using the app's existing account. Tracks, mixes and artists play; playlists and albums open. Publishes the real playback queue for Up next, with queue item selection. Falls back to SoundCloud's original car Home if the phone Home cannot load. | On |
| **Remove ads and upsells** | Stops SoundCloud from requesting audio/display ads and hides Go upsell prompts. Does not change the account's plan, features or entitlements. | On |
| **Vietnamese language** | Adds Vietnamese UI resources and known server-provided interface labels, preserves content titles, and enables Tiếng Việt in app locale selection. | On |
<!-- PATCHES_END -->

> [!WARNING]
> **SoundCloud Go+ Limitations** — `Enable SoundCloud Go` only unlocks client-side feature flags:
> - **Works:** Go+ UI badge, upsell gate bypass, and **standard-quality (`sq`) offline caching**.
> - **Does NOT work:** **High-quality streaming (`HQ` / 256 kbps AAC / lossless) and HQ downloads** — stream quality tiers are enforced server-side on free accounts.

<details>
<summary><strong>Patch Notes &amp; Compatibility Details</strong></summary>

- **Vietnamese language:** Follows Vietnamese system language automatically, or select **Tiếng Việt** in **Basic settings → Language** on Android 13+. Translates app UI and recognized server-provided Discover/Search labels while keeping track titles, artist names, user playlists, genres, and search queries untouched.
- **Opt-in patches:** **Hide Cast icon** and **Hide Message icon** are disabled by default — enable **Expert Mode** in Morphe Manager to toggle them on.
- **Home in Android Auto:** Mirrors regular phone Home tiles using your existing account, publishes the active `Up next` queue with item selection, and falls back to stock car Home if the phone feed cannot load.
- **Target verification:** Official `com.soundcloud.android` APKM builds matching version `2026.11.27-release` (build `383020`, Android 10+ / minSdk `29`) and signing certificate SHA-256 `aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2` are accepted.

</details>

<details>
<summary><strong>Build from Source</strong></summary>

Requires **JDK 21** and an Android SDK (`ANDROID_HOME` or `local.properties`):

```bash
./gradlew :extensions:soundcloud:testDebugUnitTest :patches:generatePatchesList
```

Built bundles are written to `patches/build/libs/patches-<version>.mpp`. Releases, tags, `patches-bundle.json`, `patches-list.json`, and `CHANGELOG.md` are published automatically by [`.github/workflows/release.yml`](.github/workflows/release.yml) on pushes to `main`.

</details>

## Credits & License

Built on [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) and combining open-source work from:
- [JohninNL/nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches) — *Home in Android Auto*, *Disable analytics*, *Disable consent popup*, *Remove ads and upsells*, extension bridge
- [lootdev78/psylos-morphe-patches](https://github.com/lootdev78/psylos-morphe-patches) — *Hide Cast icon*
- [V4n1X/morphe-patches](https://github.com/V4n1X/morphe-patches) — *AMOLED dark theme* and *Enable SoundCloud Go+* baseline overrides
- **Hoo-dles** & **kondratjev** — Original SoundCloud patch logic inherited via upstream repositories

**Disclaimer:** Provided for educational and personal interoperability purposes only — not affiliated with SoundCloud or the Morphe project, provided "as is" without warranty, and no pre-patched APKs are distributed.

Licensed under **GNU General Public License v3.0 (GPLv3)** — see [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).
