<div align="center">

# AW3090 Patches

Based on [Nich87 Patches](https://github.com/Nich87/nich87-patches).

> **Modified by AW3090 starting December 2026.** This repository contains
> modifications to the original work by [Nich87](https://github.com/Nich87).




<br>

<p align="center">
  <a href="https://github.com/AW3090/AW3090-patches/releases/latest"><img src="https://img.shields.io/github/v/release/AW3090/AW3090-patches?style=flat-square&color=blue" alt="GitHub Release"></a>
  <a href="https://github.com/AW3090/AW3090-patches/releases"><img src="https://img.shields.io/github/v/release/AW3090/AW3090-patches?include_prereleases&style=flat-square&color=orange&label=dev" alt="Latest dev build"></a>
  <a href="https://github.com/AW3090/AW3090-patches/actions"><img src="https://img.shields.io/github/actions/workflow/status/AW3090/AW3090-patches/release.yml?branch=main&style=flat-square&label=CI" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/AW3090/AW3090-patches?style=flat-square" alt="License"></a>
  <a href="https://morphe.software"><img src="https://img.shields.io/badge/Morphe-compatible-00D26A?style=flat-square" alt="Morphe Compatibility"></a>
  <a href="https://play.google.com/store/apps/details?id=com.apple.android.music"><img src="https://img.shields.io/badge/Apple%20Music-v7.0.0--7.1.0-FA243C?logo=apple-music&logoColor=white&style=flat-square" alt="Apple Music 7.0.0-7.1.0"></a>
 

<p align="center">
  <strong>Custom patches by Nich87 and AW3090 for use with <a href="https://morphe.software">Morphe</a>.</strong><br>
  This is an independent project based on the <a href="https://github.com/MorpheApp/morphe-patches-template">Morphe patches template</a>.<br>
  Customize playback quality, lyrics, Spotify Canvas, Support Mornye redirect for download, Now Playing and your library in Apple Music for Android, speed/reverb music effects or share what you're listening to on Discord.
</p>

</div>

## Using the patches

Add the source to Morphe Manager with this button below or find on release page in this url `https://github.com/AW3090/AW3090-patches/releases` manually.

<a href="https://morphe.software/add-source?github=AW3090/AW3090-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>


**Package name:** `com.apple.android.music`

<!-- PATCHES_START EXPANDED -->
> **[v1.3.2](https://github.com/AW3090/AW3090-patches/releases/tag/v1.3.2)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;49 patches total
<details open>
<summary>📦 Apple Music&nbsp;&nbsp;•&nbsp;&nbsp;49 patches</summary>
<br>

**Package name:** `com.apple.android.music`

**🎯 Supported versions:**

| 7.1.0-beta | 7.1.0 | 7.0.3 | 7.0.2 | 7.0.1 | 7.0.0 |
| :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Add a song to multiple playlists](#add-a-song-to-multiple-playlists) | Select multiple playlists in Apple's Add to Playlist screen and add the song to all selected playlists in order. |  |
| [Android Auto album and artist browsing](#android-auto-album-and-artist-browsing) | Browse a library album or artist in Android Auto and play its songs in order starting at the selected track. |  |
| [Android Auto full library lists](#android-auto-full-library-lists) | Adds Songs to the Android Auto library and shows complete song, album, artist, and playlist lists. |  |
| [Android Auto full playback queue](#android-auto-full-playback-queue) | Show all upcoming tracks in a single scrollable Android Auto playback queue. |  |
| [Apple Music clone support](#apple-music-clone-support) | Use with Morphe's Clone app to install a separately signed copy alongside Apple Music. |  |
| [Audio quality signal path](#audio-quality-signal-path) | Shows the live audio signal path (current output, source format, resampling, playback device, connected hardware, and Bluetooth codec) when you tap a Now Playing quality badge. |  |
| [Binaural playback](#binaural-playback) | Adds the Now Playing quality switch and automatic binaural streaming for headphones and optional speakers on Android 13 or later. |  |
| [Blur unfocused lyrics](#blur-unfocused-lyrics) | Blurs unfocused synced lyrics during playback. Can be turned off in Lyrics settings. Requires Android 12 or later. |  |
| [Classic Replay highlight reel](#classic-replay-highlight-reel) | Renders Apple Music Replay 2026 (and newer) highlight reels in the classic 2025, 2024, or 2023 format—or the original 2026 format—via an in-Replay switcher with accurate year branding, localized strings, image/video sharing, and an optional toggle to apply the chosen format to earlier years (2022–2025). |  |
| [Classic playlist collage artwork](#classic-playlist-collage-artwork) | Creates new playlists with the classic 4-up track collage artwork instead of auto-generated title-gradient covers, while keeping custom photo uploads and manual cover style selection. |  |
| [Custom font](#custom-font) | Replaces Apple Music's font across views, Compose screens, and lyrics using imported .ttf/.otf/.ttc files or system fonts, with optional SF Pro Latin preservation and per-scope settings. |  |
| [Custom launcher icon](#custom-launcher-icon) | Recreates the classic white music note on a pink-to-red gradient, or uses your own PNG launcher icon. | • Custom icon<br>• Themed icon |
| [Discord Rich Presence](#discord-rich-presence) | Shares playback on Discord using local IPC or OAuth, with optional song and project buttons. | • Discord Application ID |
| [Download via Mornye](#download-via-mornye) | Adds Download via Mornye to song menus and the album download button. It opens the Mornye app on its search screen with the song or album and artist. |  |
| [Fade on pause and resume](#fade-on-pause-and-resume) | Fades the volume out when playback pauses and back in when it resumes. |  |
| [Fix Wear OS media controls](#fix-wear-os-media-controls) | Lets watch companion apps with notification access control playback and select upcoming songs. |  |
| [Fix album artist navigation](#fix-album-artist-navigation) | Recovers the artist ID for album headers when Apple Music returns incomplete artist relationships, so tapping the artist name consistently opens the artist profile. |  |
| [Fix playlist header metadata](#fix-playlist-header-metadata) | Keeps audio badges and the updated date when a playlist refresh omits them from the catalog response. |  |
| [Fix search history download icon flicker](#fix-search-history-download-icon-flicker) | Keeps the downloaded icon stable for songs in Recently Searched. |  |
| [Hide bottom bar tabs](#hide-bottom-bar-tabs) | Choose which tabs appear in the phone bottom bar and tablet navigation in Apple Music settings. |  |
| [Immersive player](#immersive-player) | Expand Now Playing artwork edge to edge, hide system bars and fade controls after inactivity. |  |
| [Keep playback controls visible in lyrics](#keep-playback-controls-visible-in-lyrics) | Adds a switch in Lyrics settings to keep playback controls visible during playback and scrolling. Off by default. |  |
| [Keep playing after closing](#keep-playing-after-closing) | Keeps music playing after Apple Music is swiped away from recent apps. |  |
| [LRCLIB lyrics](#lrclib-lyrics) | Loads synced and unsynced lyrics from LRCLIB (lrclib.net) with automatic matching, manual search, per-song overrides, timing offsets, LRC export, and a source indicator. Can be used standalone or alongside Local LRC lyrics. |  |
| [Library import, export and downloads](#library-import-export-and-downloads) | Adds JSON library and playlist backups, additive import, and a native download action for the entire library. |  |
| [Liquid Glass bottom bar](#liquid-glass-bottom-bar) | Adds live refractive glass to Apple Music's mini-player, bottom tabs, tablet sidebar, top navigation, floating buttons, playlist actions and search bar, with an animated selection lens and a glass transition between the mini-player and Now Playing. Android 13 or newer is required for refraction and for adjusting blur and opacity in settings. |  |
| [Local LRC lyrics](#local-lrc-lyrics) | Loads local LRC and Apple TTML files for individual songs or from an auto-matched folder, and accepts pasted plain text, LRC, or Apple TTML. Works offline with per-song overrides, timing offsets, LRC export, and a source indicator. Works standalone or alongside LRCLIB lyrics. |  |
| [Local smart playlists](#local-smart-playlists) | Builds local smart playlists from grouped playlist and song rules, with optional limits, sorting, and live updates. |  |
| [Lyrics editor](#lyrics-editor) | Adds an Apple Music-style full-song lyrics editor (accessed by long-pressing any lyric line) with batch editing, timing adjustments, interlude insertion with native three-dot indicators, LRC export, and edit restore controls. |  |
| [Lyrics frame rate limit](#lyrics-frame-rate-limit) | Caps syllable-synced lyrics at 60 or 90 fps and line-synced lyrics at 60 fps. Off by default in Lyrics settings. |  |
| [Material You accent](#material-you-accent) | Sets Apple Music's accent to a custom HEX color or the Android 12+ system palette. | • Custom accent color |
| [Mini-player previous button](#mini-player-previous-button) | Adds Apple Music's previous track button to the left of play/pause in the phone mini-player. |  |
| [Minimize bottom bar on scroll](#minimize-bottom-bar-on-scroll) | Combines the mini-player and bottom tabs into one row when scrolling down on phones. The left button can follow the current tab or open a tab you choose. |  |
| [Music effect](#music-effect) | Adds speed and reverb controls to the player. Reverb needs stereo PCM output; neither works with passthrough. Reverb from apple-music-rust. |  |
| [Music recommendations](#music-recommendations) | Adds a Library section with Apple Music songs picked from listening history, favorite genres and related artists. |  |
| [Now Playing swipe gestures](#now-playing-swipe-gestures) | Swipe sideways to change songs, swipe up for lyrics (left half) or the queue (right half), and hold an artwork edge to seek. |  |
| [On-device pronunciation guides](#on-device-pronunciation-guides) | Generates on-device pronunciation guides for Apple Music, custom, and external lyrics (offline Japanese Kuromoji dictionary and Android ICU) with word-synced karaoke and unsynced lyrics support. |  |
| [On-device vocal separation](#on-device-vocal-separation) | Adds a vocal and accompaniment mix slider to the lyrics screen. Supports stereo and Dolby Atmos PCM after a one-time model download. |  |
| [Pause at zero volume](#pause-at-zero-volume) | Pauses playback when the media volume reaches zero and resumes when the volume is raised. |  |
| [Playback history](#playback-history) | Adds a Library section for browsing and playing recently played Apple Music tracks. |  |
| [Playback quality switch](#playback-quality-switch) | Choose Dolby Atmos, Apple’s binaural mix or the highest available stereo quality in the Now Playing Audio Quality sheet. Streams an alternate format when needed and keeps downloads available offline. |  |
| [Predictive back gesture](#predictive-back-gesture) | Enables Android's predictive back and makes album and playlist pages follow your finger when swiping back (Android 14+). |  |
| [Repair Japanese library metadata](#repair-japanese-library-metadata) | Finds romanized library metadata and repairs selected songs using Japanese catalog data, preserving library entries and syncing changes to the account. |  |
| [Repair unavailable library tracks](#repair-unavailable-library-tracks) | Detects unavailable tracks in the library and playlists, compares playable album replacements using Apple Music equivalents, ISRC and catalog search, and repairs selected tracks while preserving playlist positions. |  |
| [Samsung Modes and Routines support](#samsung-modes-and-routines-support) | Adds Apple Music to Samsung Modes and Routines' Play music action so a routine can resume the current playback queue. |  |
| [Song tempo and key](#song-tempo-and-key) | Shows the tempo and key of the current song below the audio quality badge on Now Playing. |  |
| [Spotify Canvas](#spotify-canvas) | Shows Spotify Canvas loops over Now Playing artwork. |  |
| [Tablet split-view Now Playing](#tablet-split-view-now-playing) | Switches navigation and Now Playing with the window shape. Wide windows use tablet navigation and two columns for Now Playing, lyrics and Up Next. Square and tall windows use the phone layout. |  |
| [USB DAC bit-perfect output](#usb-dac-bit-perfect-output) | Adds bit-perfect USB DAC output to bypass Android resampling and mixing via Android 14+ USB exclusive/native-rate mixer modes or an experimental userspace USB Direct driver with DAC hardware volume. Configured from the Now Playing audio quality sheet. |  |

</details>

<!-- PATCHES_END -->

## Credits

- **Discord Rich Presence** was added to [Nich87 Patches](https://github.com/Nich87/nich87-patches) by **ysr9029** ([196937c](https://github.com/Nich87/nich87-patches/commit/196937c9e40c93630fa753bed4b9c2fbf4b8ccb0)).


The Android bundle is written to `patches/build/libs/patches-*.mpp`.
The local launcher reads credentials from GitHub CLI and uses a separate
temporary Gradle cache. It does not store the token in this repository.




- **Complete, detailed descriptions are required.** Include the target app and version, reproduction steps or use case, and verification results for code changes. Incomplete submissions may be closed without review.
- We immediately close requests and contributions that bypass subscriptions, billing, paywalls or platform restrictions, or access accounts or data without the owner's permission. In malicious, abusive or repeated cases, we lock the conversation and block the user.
- Features that use unofficial third-party APIs, such as Spotify Canvas, must only use the user's own account when sign-in is needed, and must list their data sources in [Third-party licenses](THIRD_PARTY_LICENSES.md).

# Disclaimer

AW3090 Patches is a completely independent project created **strictly for educational and learning purposes**.
It is **not affiliated with, endorsed by, or associated with Apple Inc.**, Discord Inc., or any other third-party app or service owner.
All trademarks, logos and brand names belong to their respective owners.

This software is provided “as is” without warranty of any kind.
The author and contributors assume no responsibility or liability for any damages, losses, account restrictions or other issues arising from its use.
**Use it entirely at your own risk.**

## Development

Use JDK 21, Android SDK Platform 36, Build Tools 36.0.0 and the Android NDK.
Authenticate GitHub CLI with the `read:packages` scope, then build on `dev`.

```sh
gh auth refresh --hostname github.com --scopes read:packages
./scripts/gradle.sh buildAndroid
```

The Android bundle is written to `patches/build/libs/patches-*.mpp`.
The local launcher reads credentials from GitHub CLI and uses a separate
temporary Gradle cache. It does not store the token in this repository.

For setup, validation and release rules, see [DEVELOPMENT.md](DEVELOPMENT.md). Coding agents should also read [AGENTS.md](AGENTS.md) and the repository's development skill.

## Contributors

Original project and most patches by [Nich87](https://github.com/Nich87) ([nich87-patches](https://github.com/Nich87/nich87-patches)).

[![Contributors to AW3090 Patches](https://contrib.rocks/image?repo=AW3090/AW3090-patches)](https://github.com/AW3090/AW3090-patches/graphs/contributors)
<a href="https://github.com/Nich87"><img src="https://wsrv.nl/?url=github.com/Nich87.png&w=64&h=64&mask=circle" width="64" height="64" alt="Nich87"></a>
<a href="https://github.com/hiraginoyuki"><img src="https://wsrv.nl/?url=github.com/hiraginoyuki.png&w=64&h=64&mask=circle" width="64" height="64" alt="hiraginoyuki"></a>

For bug reports and patch contributions, see [CONTRIBUTING.md](CONTRIBUTING.md).


## License

Licensed under [GPLv3](LICENSE), with the name restrictions in [NOTICE](NOTICE).

See [Third-party licenses and credits](THIRD_PARTY_LICENSES.md) for bundled components and optional downloads.
In Apple Music, open **Settings → AW3090 Patches → Third-party licenses** to see the notices for the patches you applied.

## Music effect credit

The reverb in Music effect is ported from [apple-music-rust](https://github.com/cheditx/apple-music-rust) by [cheditx](https://github.com/cheditx) and contributors (MIT License). See `THIRD_PARTY_LICENSES.md`.
Speed and pitch control is this project's own code and uses no code from apple-music-rust.
