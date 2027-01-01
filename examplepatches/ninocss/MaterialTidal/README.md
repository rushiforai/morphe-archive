<div align="center">

# MaterialTidal

**M3 Expressive redesign, Material You dynamic theming, Jam Sessions, Smart DJ transitions, scrobbling, custom fonts, swipe gestures, and optional Linn DSM Wi-Fi playback for TIDAL on Android.**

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

MaterialTidal is an open-source collection of **23 Morphe patches** for the Android **TIDAL** app (`com.aspiro.tidal`). It brings Material You Monet colors, Light & Dark theming, custom typography, GPU frosted-glass blur, floating M3 navigation, karaoke lyrics, waveform seekbar, Crossfade & Smart DJ transitions, swipe gestures, Jam Sessions, Last.fm & ListenBrainz scrobbling, M3 homescreen widgets, smart caching, and optional Linn OpenHome Wi-Fi streaming directly into stock TIDAL.

> [!IMPORTANT]
> - **Current release:** **`v0.8.0`** — **23 patches** across 8 Morphe categories with **99 live settings**
> - **Supported target app:** TIDAL **`v2.222.0`** (recommended) and **`v2.220.1`** (`com.aspiro.tidal`)
> - **Minimum Android version:** **Android 12L (API 32)** or newer
> - **Patcher toolchain:** `app.morphe.patches` `2.1.1` / `morphe-patcher` `2.4.0`

---

## Highlights

- **Material You & M3 Expressive** — Wallpaper Monet colors with Expressive / Vibrant / Subtle palettes, pure-black AMOLED mode, automatic Light & Dark themes, rounder M3 shapes, frosted-glass blur, shape-morphing loading indicators, and a theme-aware Monet splash screen.
- **Every screen redesigned** — Floating split-pill navigation dock & swipeable mini-player, full player with cover blur and tablet two-pane layout, expressive homepage presets, playlist/album/artist/library pages, search & explore, bottom sheets, menus, dialogs, and four scalable M3 homescreen widgets.
- **Typography** — Ships with **Google Sans Rounded** (variable font) as the default, or switch to your system font, Roboto, Serif, Monospace, or any custom `.ttf`/`.otf` file while optionally preserving monospace for timers and technical labels.
- **Audio & playback** — Animated song waveform seekbar, word-by-word karaoke lyrics, dual-player Crossfade (classic) and optional Smart DJ (AutoMix) with Bass-Swap/filter/Echo-Out DSP, BPM/Key sync, and vocal stem blending.
- **Jam Sessions** — Listen together in real time: zero-install browser guests via QR code or link, plus App-to-App shared queues over Wi-Fi discovery or an optional self-hostable WebSocket relay.
- **Scrobbling** — Built-in Last.fm & ListenBrainz support with Now Playing updates, configurable thresholds, custom ListenBrainz servers, and an offline retry queue.
- **Privacy & performance** — Developer feature flags (32-bit float audio, Debug Menu, log export), Datadog telemetry blocking, and memory-aware Stale-While-Revalidate smart caching.
- **Optional Linn DSM playback** — Discover Linn DS/DSM OpenHome speakers on your Wi-Fi and stream Lossless or 24-bit/192 kHz Hi-Res FLAC with full transport, queue, volume, and lockscreen controls.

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

*All options can be configured in Morphe Manager and adjusted live inside **Settings → MaterialTidal**. See the full [**Patches & Options Reference**](docs/PATCHES.md) for every setting and default.*

| Patch | Category | Default | Summary |
| :--- | :--- | :---: | :--- |
| [Material You dynamic theme](docs/PATCHES.md#1-material-you-dynamic-theme) | Theme | On | Wallpaper Monet colors, AMOLED black, M3 shapes, frosted-glass blur & morphing loaders |
| [System Light & Dark theme](docs/PATCHES.md#2-system-light--dark-theme) | Theme | On | Monet Light & Dark modes following Android's system theme (or locked) |
| [Custom & system fonts](docs/PATCHES.md#3-custom--system-fonts) | Theme | On | System, Roboto, Serif, Monospace, TIDAL or custom `.ttf`/`.otf` typography |
| [M3 full player](docs/PATCHES.md#4-m3-full-player) | Layout | On | Blurred cover backdrop, wavy seekbar, expressive controls, queue & tablet two-pane layout |
| [M3 homepage](docs/PATCHES.md#9-m3-homepage) | Layout | On | Expressive / Clean M3 presets, ambient glow, organic artist cards, pull-to-refresh & banner hiding |
| [M3 playlist screen](docs/PATCHES.md#10-m3-playlist-screen) | Layout | On | Fading hero cover, adaptive Monet palette, pill controls & polished track rows |
| [M3 albums, artists & library](docs/PATCHES.md#11-m3-albums-artists--library) | Layout | On | Fading covers, pill controls & Bento collection grid |
| [M3 search & explore](docs/PATCHES.md#12-m3-search--explore) | Layout | On | Rounded Monet search bars, frosted headers, filter pills & Expressive browse cards |
| [M3 bottom sheets & menus](docs/PATCHES.md#13-m3-bottom-sheets--menus) | Layout | On | Grouped context-menu cards, crisp vector icons, expressive menus, sheets & dialogs |
| [M3 homescreen widgets](docs/PATCHES.md#14-m3-homescreen-widgets) | Layout | On | Four scalable M3 widgets with cover art, Monet colors & playback controls |
| [M3 navbar & mini-player](docs/PATCHES.md#15-m3-navbar--mini-player) | Navigation | On | Floating split-pill dock, detached Search circle & swipeable mini-player |
| [Compact scrolling dock (Apple Music style)](docs/PATCHES.md#compact-scrolling-dock-apple-music-style) | Navigation | On | Morphs the mini-player between Menu and Search on scroll with spring physics & haptics |
| [Song waveform seekbar](docs/PATCHES.md#5-song-waveform-seekbar) | Audio | On | Animated audio waveform seekbar with scrub zoom & live beat pulse |
| [Syllable-synced karaoke lyrics](docs/PATCHES.md#6-syllable-synced-karaoke-lyrics) | Audio | On | Word-by-word karaoke sweep, lift physics, depth blur & community lyric fallback |
| [Seamless track transitions (Crossfade · Legacy)](docs/PATCHES.md#7-seamless-track-transitions-crossfade--legacy) | Audio | Off | Classic dual-player Crossfade (`0–12 s`), 4 fade curves & gapless albums |
| [Smart DJ transitions (AutoMix)](docs/PATCHES.md#8-smart-dj-transitions-automix) | Audio | On | Per-deck EQ Bass-Swap, filter sweeps, Echo-Out, optional BPM/Key sync & stem blending |
| [Track swipe gestures](docs/PATCHES.md#16-track-swipe-gestures) | Gestures | On | Spring-back left & right swipe actions on track rows |
| [Jam session (Shared Queue)](docs/PATCHES.md#17-jam-session-shared-queue) | Integrations | On | QR/browser Jam UI & App-to-App shared queue over LAN or relay |
| [Last.fm & ListenBrainz scrobbling](docs/PATCHES.md#18-lastfm--listenbrainz-scrobbling) | Integrations | On | Direct scrobbling with Now Playing updates & persistent offline queue |
| [Linn Majik DSM Wi-Fi playback](docs/PATCHES.md#19-linn-majik-dsm-wi-fi-playback) | Integrations | Off | OpenHome Wi-Fi discovery & Lossless/Hi-Res FLAC streaming |
| [Dynamic smart caching](docs/PATCHES.md#20-dynamic-smart-caching) | Performance | On | Memory-aware SWR caching, tab preservation, palette cache & lyrics disk cache |
| [In-app patch settings](docs/PATCHES.md#21-in-app-patch-settings) | Settings | On | Live `MaterialTidal` settings menu inside TIDAL Settings with 99 options |
| [Developer flags & telemetry blocker](docs/PATCHES.md#22-developer-flags--telemetry-blocker) | Settings | On | 32-bit float audio, Debug Menu, log export & Datadog telemetry blocking |

---

## What's New in v0.8.0

- **Compact scrolling dock (Apple Music style):** New patch in `Navigation` that morphs the mini-player between the Menu and Search buttons when scrolling down, expanding back on scroll-up or Menu tap with damped spring physics and haptic feedback. Adds 3 live options (`dock on scroll`, `haptics`, `scroll sensitivity`).
- **Google Sans Rounded default font:** Bundles Google Sans Rounded (variable `.ttf`, SIL OFL 1.1) as the new default font across Compose and Android Views (still switchable in **Settings → MaterialTidal → Typography**).
- **M3 Expressive settings, quality selector & switches:** Upgrades TIDAL's Compose Settings screen, Quality selector bottom sheet, and `WaveSwitch` toggles with grouped cards and checked thumb checkmarks.
- **Pull-to-refresh & loading theming:** Square Market `MarketPullRefreshIndicator` and `CircularProgressIndicator` now use dynamic Monet `primaryContainer` / `onPrimaryContainer` colors.
- **Track row durations & smoother motion:** Subtle theme-tinted track durations on phone media pages plus velocity-preserving analytic spring animations (`MotionSpring`) and pull-to-dismiss in the Play Queue.
- **UI polish:** Refinements across navbar, mini-player, progressive blur, search, subpages, and `PatchSettingsBottomSheet` reload state handling.

See the [**Changelog**](CHANGELOG.md) for the full release history and details.

---

## In-App Settings

With **In-app patch settings** enabled, open **Settings → MaterialTidal** inside TIDAL to adjust all **99 live options** without re-patching. Values chosen in Morphe Manager act as the initial defaults; changes in the app can be reset per page or all at once. Settings are organized into pages for **Theme & Monet**, **Navigation & Gestures**, **Audio & Playback**, **Jam Session**, **Scrobbling**, **Smart DJ**, **Typography**, **Performance & Caching**, and **Developer & Privacy**.

---

## Jam Sessions

Start a Jam from the **Jam button in the full player header**, any track's **`⋮` → Start Jam** menu, or **Settings → MaterialTidal → Jam Session**.

- **Browser guests (zero install):** Share the generated QR code or link; friends join on the same Wi-Fi in a Material 3 web app, search TIDAL, add tracks, play next, and follow live Now Playing — no app or TIDAL account needed.
- **App-to-App:** Other MaterialTidal devices discover nearby Jams automatically over Wi-Fi, or join via 6-character room code using an optional self-hosted Cloudflare Worker relay.
- **Host controls:** Allow or block guest playback control, queue editing, and Play Next; all Jam API endpoints are protected by a random join token and sliding-window rate limiting.

See the [**Jam Session Guide**](docs/JAM_SESSION.md) for setup, permissions, and relay deployment instructions.

---

## Documentation

- [**Patches & Options Reference**](docs/PATCHES.md) — Detailed descriptions, dependencies, and all configurable options for every patch.
- [**Jam Session Guide**](docs/JAM_SESSION.md) — Variant A/B usage, host controls, and Cloudflare Worker relay deployment.
- [**Building & Releasing**](docs/BUILDING_AND_RELEASING.md) — Local Gradle build setup, DEX verification, and automated GitHub Releases.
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

## Credits & Disclaimer

MaterialTidal is an independent, unofficial open-source project and is not affiliated with, endorsed by, or associated with TIDAL, Square/Block, Linn Products, Last.fm, or ListenBrainz. All trademarks belong to their respective owners.

Syllable-synced and fallback lyrics are fetched from open community providers — thank you to [`lrc.red`](https://lrc.red), [BetterLyrics](https://docs.betterlyrics.org), [LyricsPlus](https://github.com/ibratabian17/LyricsPlus), and [LRCLIB](https://lrclib.net).

Licensed under the [GNU General Public License v3.0](LICENSE).
