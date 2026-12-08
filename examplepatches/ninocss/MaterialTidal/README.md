<div align="center">

# MaterialTidal

**M3 redesign, Material You dynamic theming, swipe gestures, and optional Linn DSM Wi-Fi playback for TIDAL on Android.**

<p>
  <a href="https://morphe.software/add-source?github=ninocss/MaterialTidal">
    <img src="docs/assets/add-to-morphe.svg" alt="Add to Morphe Manager" />
  </a>
</p>

<p>
  <a href="https://github.com/ninocss/MaterialTidal/releases/latest">
    <img src="https://img.shields.io/badge/Download-.mpp%20Bundle-1C1B1F?style=for-the-badge&logo=github&logoColor=white" alt="Download .mpp Bundle" />
  </a>
</p>

[![Build](https://github.com/ninocss/MaterialTidal/actions/workflows/build.yml/badge.svg)](https://github.com/ninocss/MaterialTidal/actions/workflows/build.yml)
[![Release](https://github.com/ninocss/MaterialTidal/actions/workflows/release.yml/badge.svg)](https://github.com/ninocss/MaterialTidal/actions/workflows/release.yml)
[![Latest Release](https://img.shields.io/github/v/release/ninocss/MaterialTidal?label=release&color=6750A4)](https://github.com/ninocss/MaterialTidal/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/ninocss/MaterialTidal/total?color=6750A4)](https://github.com/ninocss/MaterialTidal/releases)
[![Stars](https://img.shields.io/github/stars/ninocss/MaterialTidal?style=flat&color=6750A4)](https://github.com/ninocss/MaterialTidal/stargazers)
[![Views](https://komarev.com/ghpvc/?username=ninocss-MaterialTidal&label=views&color=6750A4&style=flat)](https://github.com/ninocss/MaterialTidal)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

</div>

---

MaterialTidal is an open-source collection of **Morphe** patches for the Android **TIDAL** app (`com.aspiro.tidal`). It brings Android 12+ Material You Monet colors, Light & Dark theming, GPU frosted-glass blur, floating M3 navigation, karaoke lyrics, dual-player crossfade, swipe gestures, and optional Linn OpenHome Wi-Fi streaming directly into stock TIDAL.

> [!IMPORTANT]
> - **Supported target app:** TIDAL **`v2.222.0`** (recommended) and **`v2.220.1`** (`com.aspiro.tidal`)
> - **Minimum Android version:** **Android 12L (API 32)** or newer
> - **Patcher toolchain:** `app.morphe.patches` `2.1.1` / `morphe-patcher` `2.4.0`

---

## Previews

> [!NOTE]
> Screenshots are loaded from [`docs/previews/`](docs/previews/). Add `home.png`, `player.png`, `lyrics.png`, `library.png`, `settings.png`, and `queue.png` there to populate the gallery.

<div align="center">
<table>
  <tr>
    <td align="center"><b>Home &amp; Floating Dock</b></td>
    <td align="center"><b>M3 Full Player</b></td>
    <td align="center"><b>Karaoke Lyrics</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/previews/home.png" width="220" alt="M3 Homepage &amp; Floating Dock" /></td>
    <td align="center"><img src="docs/previews/player.png" width="220" alt="M3 Full Player" /></td>
    <td align="center"><img src="docs/previews/lyrics.png" width="220" alt="Syllable-Synced Karaoke Lyrics" /></td>
  </tr>
  <tr>
    <td align="center"><b>Library &amp; Playlists</b></td>
    <td align="center"><b>In-App Patch Settings</b></td>
    <td align="center"><b>Play Queue</b></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/previews/library.png" width="220" alt="M3 Library &amp; Playlists" /></td>
    <td align="center"><img src="docs/previews/settings.png" width="220" alt="In-App MaterialTidal Settings" /></td>
    <td align="center"><img src="docs/previews/queue.png" width="220" alt="Expressive Play Queue" /></td>
  </tr>
</table>
</div>

---

## Installation

### 1. Morphe Manager (Recommended — Auto-Updates)

<p>
  <a href="https://morphe.software/add-source?github=ninocss/MaterialTidal">
    <img src="docs/assets/add-to-morphe.svg" alt="Add to Morphe Manager" />
  </a>
</p>

Or add the remote source manually in **Morphe Manager → Patch Sources (`+`) → Remote**:
```text
https://github.com/ninocss/MaterialTidal
```
Then select your stock **TIDAL `v2.222.0`** (recommended) or **`v2.220.1`** APK/APKM/XAPK, customize patch options if desired, and tap **Patch**.

### 2. Manual `.mpp` Bundle

Download `MaterialTidal-patches-<version>.mpp` from [**GitHub Releases**](https://github.com/ninocss/MaterialTidal/releases/latest) and import it via **Morphe Manager → Patch Sources (`+`) → Local** (or **Morphe Desktop**).

---

## Included Patches

*(All options can be configured in Morphe Manager and toggled live inside **Settings → MaterialTidal**. See the full [**Patches & Options Reference**](docs/PATCHES.md) for every setting.)*

| Patch | Default | Summary |
| :--- | :---: | :--- |
| [Material You dynamic theme](docs/PATCHES.md#1-material-you-dynamic-theme) | On | Wallpaper Monet colors, M3 shapes & frosted-glass blur |
| [System Light & Dark theme](docs/PATCHES.md#2-system-light--dark-theme) | On | Monet Light & Dark modes following your Android system theme |
| [In-app patch settings](docs/PATCHES.md#3-in-app-patch-settings) | On | Live `MaterialTidal` settings menu inside TIDAL Settings |
| [M3 navbar & mini-player](docs/PATCHES.md#4-m3-navbar--mini-player) | On | Floating split-pill dock, detached Search circle & swipeable mini-player |
| [M3 full player](docs/PATCHES.md#5-m3-full-player) | On | Blurred cover backdrop, wavy seekbar, tablet two-pane layout & queue |
| [Song waveform seekbar](docs/PATCHES.md#6-song-waveform-seekbar) | Off | Animated audio waveform seekbar with scrub zoom & beat pulse |
| [Syllable-synced karaoke lyrics](docs/PATCHES.md#7-syllable-synced-karaoke-lyrics) | On | Word-by-word karaoke sweep, lift physics & depth blur |
| [Seamless track transitions (Crossfade)](docs/PATCHES.md#8-seamless-track-transitions-crossfade) | On | Dual-player Crossfade (`0–12 s`), 4 fade curves & gapless albums |
| [Track swipe gestures](docs/PATCHES.md#9-track-swipe-gestures) | On | Spring-back left & right swipe actions on track rows |
| [M3 homepage](docs/PATCHES.md#10-m3-homepage) | On | Expressive shortcuts, pull-to-refresh & optional promo removal |
| [M3 playlist screen](docs/PATCHES.md#11-m3-playlist-screen) | On | Fading hero cover, adaptive Monet palette, pill buttons & rows |
| [M3 albums, artists & library](docs/PATCHES.md#12-m3-albums-artists--library) | On | Fading covers, pill controls & Bento collection grid |
| [M3 search](docs/PATCHES.md#13-m3-search) | On | Rounded search bars, frosted headers & Expressive browse cards |
| [M3 bottom sheets & menus](docs/PATCHES.md#14-m3-bottom-sheets--menus) | On | Tap-anchored action popups, crisp vector icons, sheets & dialogs |
| [Linn Majik DSM Wi-Fi playback](docs/PATCHES.md#15-linn-majik-dsm-wi-fi-playback) | Off | OpenHome Wi-Fi discovery & Lossless/Hi-Res FLAC streaming |

---

## Documentation

- [**Patches & Options Reference**](docs/PATCHES.md) — Detailed descriptions, dependencies, and all configurable options for every patch.
- [**Building & Releasing**](docs/BUILDING_AND_RELEASING.md) — Local Gradle build setup, DEX verification (`verifyPatchTidal`), and automated GitHub Releases.
- [**TIDAL Architecture & Patch Catalog**](docs/TIDAL_ARCHITECTURE_AND_PATCH_CATALOG.md) — Reverse-engineered reference of TIDAL (`com.aspiro.tidal`, `v2.220.1` / `v2.222.0`).
- [**Changelog**](CHANGELOG.md) — Release history and patch updates.

---

## Star & View History

<div align="center">

[![Views](https://komarev.com/ghpvc/?username=ninocss-MaterialTidal&label=Total%20Repo%20Views&color=6750A4&style=for-the-badge)](https://github.com/ninocss/MaterialTidal)

<br />

[![Star History Chart](https://api.star-history.com/svg?repos=ninocss/MaterialTidal&type=Date)](https://www.star-history.com/#ninocss/MaterialTidal&Date)

</div>

---

## Disclaimer & License

MaterialTidal is an independent, unofficial open-source project and is not affiliated with, endorsed by, or associated with TIDAL, Square/Block, or Linn Products. All trademarks belong to their respective owners.

Syllable-synced and fallback lyrics are fetched from open community providers — thank you to [`lrc.red`](https://lrc.red), [BetterLyrics](https://docs.betterlyrics.org), [LyricsPlus](https://github.com/ibratabian17/LyricsPlus), and [LRCLIB](https://lrclib.net).

Licensed under the [GNU General Public License v3.0](LICENSE).
