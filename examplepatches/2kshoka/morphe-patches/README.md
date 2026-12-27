<div align="center">

# SoundCloud Russian

Russian localization, studio DSP audio panel, synced lyrics overlay, 60 FPS waveform, Glass widget, Liquid Glass tab bar with FFT visualizer, Android Auto Home, ad/tracking removal, AMOLED theme, offline downloads, sleep timer and client-side Go caching for SoundCloud (`com.soundcloud.android`).

[![Add to Morphe](https://img.shields.io/badge/Add%20to%20Morphe-add%20source-FF5500?style=for-the-badge)](https://morphe.software/add-source?github=2kshoka/morphe-patches)

[![Release](https://img.shields.io/github/v/release/2kshoka/morphe-patches?include_prereleases&style=flat-square&color=FF5500)](https://github.com/2kshoka/morphe-patches/releases) [![Downloads](https://img.shields.io/github/downloads/2kshoka/morphe-patches/total?style=flat-square&color=FF5500)](https://github.com/2kshoka/morphe-patches/releases) [![Build](https://img.shields.io/github/actions/workflow/status/2kshoka/morphe-patches/release.yml?style=flat-square&label=build)](https://github.com/2kshoka/morphe-patches/actions/workflows/release.yml) [![Stars](https://img.shields.io/github/stars/2kshoka/morphe-patches?style=flat-square&color=FF5500)](https://github.com/2kshoka/morphe-patches/stargazers) [![SoundCloud](https://img.shields.io/badge/SoundCloud-2026.12.04-FF5500?style=flat-square&logo=soundcloud&logoColor=white)](#target-app) [![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#target-app) [![License](https://img.shields.io/github/license/2kshoka/morphe-patches?style=flat-square)](LICENSE) [![Signed](https://img.shields.io/badge/releases-Ed25519%20signed-2EA44F?style=flat-square)](morphe-signing.pub) [![Issues](https://img.shields.io/github/issues/2kshoka/morphe-patches?style=flat-square)](https://github.com/2kshoka/morphe-patches/issues)

[Patches](#features--patches) · [Install](#install) · [Target app](#target-app) · [Build](#building-from-source) · [Credits](#credits) · [Русский](README.ru.md)

</div>

---

## Features & Patches

### 1. Advanced audio settings `ON`
Adds a studio DSP panel right inside the track menu with per-track and global profiles plus an **A/B Original** hold button for instant comparison.

- **Equalizer**: 10-band EQ (`31 Hz – 16 kHz`, ±12 dB), live logarithmic 4096-pt FFT spectrum overlay, Magnetic Bands coupling, infinite circular preset carousel (12 built-in + custom user presets), Preamp, Bass Boost, soft-knee Compressor (Threshold / Ratio / Makeup Gain), and 2.5 ms look-ahead Limiter.
- **Speed & Pitch**: independent `0.25x – 4.00x` Speed and Pitch powered by WSOLA + Catmull-Rom cubic interpolation (with Link toggle), Balance, Stereo Width, Mono, Reverb, and Room Size with a live 3D acoustic room visualizer.
- **Settings**: overlapping dual-ExoPlayer Crossfade (`0 – 15 s`), conservative Silence Skipper (`< -58 dBFS`, `> 1.2 s`), ITU-R BS.1770-4 loudness normalization (`-24 .. -6 LUFS`), hardware-aware cubic Resampling (`44.1 – 192 kHz`), and a 4-stage Audio Enhancement chain (Harmonic Exciter, Transient Shaper, Mid/Side with `<130 Hz` mono bass, Soft-Knee Limiter).

<p>
  <img width="1017" height="2560" alt="Advanced audio settings - Equalizer" src="https://github.com/user-attachments/assets/8dacd2d6-f497-43e6-9c38-07ffc12422ac" />
<img width="1272" height="2398" alt="Advanced audio settings - Speed, Pitch and 3D Room" src="https://github.com/user-attachments/assets/7a4d2c41-266d-4fd6-8abe-7b6c0fc5816b" />
<img width="1021" height="2560" alt="Advanced audio settings - Settings" src="https://github.com/user-attachments/assets/099502c9-d1d5-4243-bff1-ada12d94ac4d" />
</p>

---

### 2. Synced Lyrics Overlay `ON`
Swipe up on the player artwork or track info to open interactive synced lyrics; swipe down to close.

- Fetches synced & plain lyrics from **LRCLIB** and **Lyrically** with local caching, cover blur, and smooth waveform animation.
- Supports tap-to-seek and Scroll-to-Seek modes, `0.1 s` timing offset (`±15 s`), automatic and manual **Slowed / Speed Up** timing scaling, Google romanization (Japanese/Chinese) + local transliteration (Korean/Cyrillic), manual search, and a built-in LRC editor with live timestamp stamping.

<p>
<img width="588" height="1280" alt="Synced Lyrics Overlay" src="https://github.com/user-attachments/assets/28e257f3-8d2e-4ad0-ae2b-9ca3e9964789" />
</p>

---

### 3. Liquid glass tab bar `OFF`
Replaces SoundCloud's bottom navigation bar and mini-player with floating Liquid Glass capsules featuring a draggable tab lens and a glass `+` button.

- Real-time backdrop blur, refraction, and RGB chromatic dispersion run on Android 13+ (API 33+); Android 10–12 uses a clean translucent glass tint fallback.

<p>
  <img width="856" height="354" alt="Liquid glass tab bar with Realtime miniplayer audio visualizer" src="https://github.com/user-attachments/assets/c1b7af6e-551a-4970-a837-35bb9d7989e5" />

</p>

---

### 4. Realtime miniplayer audio visualizer `OFF`
*Requires **Liquid glass tab bar**.* Taps `AudioTrack` PCM buffers to render a 40-band Mel-scaled FFT wave, glowing peak envelope, and bass beat pulse inside the Liquid Glass mini-player capsule using colors extracted from the current cover art.

---

### 5. Glass player widget `ON`
Redesigns SoundCloud's home screen player widget (`widget_player` & `widget_empty_player`) with dark glassmorphism, rounded artwork, minimalist controls, adaptive palette extracted from the current track cover, and launcher-native animations.

<p>
 <img width="1166" height="358" alt="Glass player widget" src="https://github.com/user-attachments/assets/03705a46-e648-47aa-a58a-7e010d9f2959" />
<img width="1269" height="361" alt="Glass player widget" src="https://github.com/user-attachments/assets/23f1c5b0-2b93-4471-89ed-c2bfa8246b53" />
</p>

---

### 6. Sleep timer in track menu `ON`
Adds a sleep timer right above *Add to playlist* with a continuous multi-turn circular dial, a `1–60 s` smooth player fade-out slider, saved preset chips (hold on the dial to save, long-press a chip to remove), and `+5 min` extension while active. Supports EN/RU localization and AMOLED theme.

<p>
 <img width="1271" height="2152" alt="Sleep timer menu" src="https://github.com/user-attachments/assets/852e4969-da6c-4164-99b6-43e88853ca91" />
</p>

---

### 7. Smooth Waveform `ON`
Fixes 2 FPS waveform stuttering during playback by keeping the 60 FPS `ProgressAnimator` active across power-saving modes and custom `ANIMATOR_DURATION_SCALE` values, while increasing ExoPlayer progress polling from `500 ms` to `100 ms`.

---

### 8. Download tracks from anywhere `ON`
Adds native offline download buttons (with cancel and live progress states) to **Artist Top Tracks**, **User Likes / Reposts** toolbars, and **Artist All Tracks**.

<p>
 <img width="2544" height="2560" alt="Download tracks from anywhere" src="https://github.com/user-attachments/assets/9e211692-9d3d-4dd7-9161-6e7930d7c60d" />
</p>

---

### 9. AMOLED dark theme `ON`
Changes dark theme surfaces, `BottomTabBarRestyle`, dialogs, and the mini-player footer (`bth_footer_shape`) to true `#000000` black for AMOLED screens while keeping SoundCloud orange accents.

---

### 10. Russian language `ON`
- Adds 2,783+ translated strings and 64 plural rules (`res/values-ru/`) plus Android 13+ per-app language selection (`res/xml/locales_config.xml`).
- Translates recognized server-provided Discover/Search labels, headers, banners, filters, tabs, and system playlist prefixes (`Liked By`) at display time without altering track titles, user playlists, or artist names.

---

### 11. Home in Android Auto `ON`
Fills the Android Auto **Home** tab with regular cover tiles from the phone's Home feed using your logged-in account (tracks, mixes, and artists play; playlists and albums open) and exports the real playback queue for *Up next* with queue item selection. Falls back to SoundCloud's stock car Home if loading fails.

---

### 12. Enable SoundCloud Go `ON`
Forces client-side `offline_sync`, `no_audio_ads`, and `hq_audio` feature flags (`GoFeatures`) and Go+ tier status (`UserConsumerPlan`, `Tier.HIGH`), unlocking the native offline caching UI for tracks and playlists.

> [!WARNING]
> High-quality streaming (HQ / 256kbps AAC) and high-quality downloads do **not** work with this patch. Stream quality entitlements are enforced on SoundCloud's servers, so free accounts still receive standard-quality (`sq`) streams.

---

### 13. Remove ads and upsells `ON`
Disables client-side audio and display ad request switches (`getShouldRequestAds`, `isMonetizableAdGeo`, `AdPlacementConfiguration`) and hides Go/Go+ upsell prompts without modifying account entitlements.

---

### 14. Disable analytics `ON`
Stops SoundCloud's `TrackingHandler` from storing and dispatching analytics events while keeping worker shutdown messages intact so `Looper` threads do not leak. Other SDKs and online services remain active.

---

### 15. Disable consent popup `ON`
Routes the OneTrust consent prompt to SoundCloud's built-in no-op consent controller. Does not grant consent or disable tracking (select **Disable analytics** separately).

---

### 16. Hide Cast icon `OFF`
Hides SoundCloud's Google Cast button in both toolbar menus and standalone `ThemeableMediaRouteButton` views.

---

### 17. Hide Message icon `OFF`
Hides SoundCloud's direct message / inbox icon on user/artist profile headers and the top toolbar.

---

## Install

1. Install [Morphe Manager](https://morphe.software).
2. Add this repository as a source via the **Add to Morphe** button at the top, or open **Settings → Sources** in Morphe Manager and add `https://github.com/2kshoka/morphe-patches`.
3. Get the matching SoundCloud APKM (see [Target app](#target-app)).
4. Select SoundCloud in Morphe Manager, choose the patches you want, and run the patcher.

## Target app

| App | Package | Format | Version | Version code | Min SDK |
|---|---|---|---|---|---|
| SoundCloud | `com.soundcloud.android` | `APKM` | `2026.12.04-release` | `384070` | `29` (Android 10+) |

Official SoundCloud APKM builds matching this version, build number, and signing certificate (`aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2`) are accepted.

## Patch Index

<!-- PATCHES_START EXPANDED -->
> **[v1.12.1-dev.1](https://github.com/2kshoka/morphe-patches/releases/tag/v1.12.1-dev.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;21 patches total
<details open>
<summary>📦 SoundCloud&nbsp;&nbsp;•&nbsp;&nbsp;21 patches</summary>
<br>

**🎯 Supported versions:**

| 2026.12.04-release |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ✅&nbsp;Default | ⚙️&nbsp;Options |
|----------|----------------| :---: |-----------|
| [Advanced audio settings](#advanced-audio-settings) | Adds a studio audio panel to track menus with a 10-band EQ, real-time logarithmic FFT spectrum, preset carousel, independent Speed & Pitch, stereo/reverb DSP, overlapping crossfade, A-B loop with waveform handles, lossless/MP3 export, loudness normalization, enhancement chain, and A/B comparison. | ON |  |
| [AMOLED theme & colors](#amoled-theme--colors) | Customizes dark theme backgrounds (true black AMOLED or any hex color), static accent colors, and optional Android 12+ Material You dynamic wallpaper accents. | ON | • Dark theme background color<br>• Accent color<br>• Material You accents (Android 12+) |
| [Disable analytics](#disable-analytics) | Stops SoundCloud's TrackingHandler from storing and dispatching analytics events. Other tracking SDKs and online services remain active. | ON |  |
| [Disable consent popup](#disable-consent-popup) | Uses SoundCloud's no-op consent controller to skip the OneTrust popup. Does not grant consent or disable tracking; select Disable analytics separately. | ON |  |
| [Download tracks from anywhere](#download-tracks-from-anywhere) | Adds native offline download buttons to Artist Top Tracks, User Likes/Reposts, and Artist All Tracks. | ON |  |
| [Dynamic cover theme](#dynamic-cover-theme) | Dynamically themes SoundCloud's Compose design system, tab headers, tablet RailTabBar, track menus, dividers, scrims, and window-space gradients smoothly from the playing track's cover art. | OFF | • Gradient style<br>• Transition speed<br>• Tint light theme<br>• Keep default theme until playback |
| [Enable SoundCloud Go](#enable-soundcloud-go) | Enables client-side Go+ UI flags and standard-quality (SQ) offline track/playlist caching. High-quality audio streaming (HQ / 256kbps AAC) and high-quality downloads do NOT work because stream quality entitlements are enforced server-side. | ON |  |
| [Glass player widget](#glass-player-widget) | Redesigns SoundCloud's home screen player widget with dark glassmorphism, rounded artwork, minimalist controls, and adaptive colors extracted from the current track cover. | ON |  |
| [Hide Cast icon](#hide-cast-icon) | Hides SoundCloud's Cast button in both the toolbar menu and standalone media route views. | OFF |  |
| [Hide Message icon](#hide-message-icon) | Hides SoundCloud's direct message / inbox icon on user profile headers and the top toolbar. | OFF |  |
| [Hide plus icon](#hide-plus-icon) | Hides SoundCloud's Plus (+) create/upload button from the bottom navigation bar. | OFF |  |
| [Home in Android Auto](#home-in-android-auto) | Fills the car Home tab with regular cover tiles from the phone's Home, using the app's existing account. Tracks, mixes and artists play; playlists and albums open. Publishes the real playback queue for Up next, with queue item selection. Falls back to SoundCloud's original car Home if the phone Home cannot load. | ON |  |
| [Japanese language](#japanese-language) | Adds support for Japanese UI resources and known server-provided interface labels, preserves content titles, and enables Japanese in app locale selection. | OFF |  |
| [Liquid glass tab bar](#liquid-glass-tab-bar) | Replaces SoundCloud's bottom navigation bar and mini-player with a full-width Liquid Glass bar featuring real-time backdrop blur, refraction, RGB dispersion, swipe-down Play Next and long-press track menu. | OFF |  |
| [Realtime miniplayer audio visualizer](#realtime-miniplayer-audio-visualizer) | Real-time audio visualizer using Fast Fourier Transform frequency analysis to react to music, bass, and rhythm. Works standalone on the stock mini-player and integrated with Liquid glass tab bar. | OFF |  |
| [Remove ads and upsells](#remove-ads-and-upsells) | Stops SoundCloud from requesting audio/display ads and hides Go upsell prompts. Does not change the account's plan, features or entitlements. | ON |  |
| [Russian language](#russian-language) | Adds support for Russian UI resources and known server-provided interface labels, preserves content titles, and enables russian in app locale selection. | OFF |  |
| [Sleep timer in track menu](#sleep-timer-in-track-menu) | Adds a customizable sleep timer to SoundCloud with a circular time selector, fade-out timer, saved presets, and one-tap controls to start, stop, or extend playback time. | ON |  |
| [Smooth Waveform](#smooth-waveform) | Fixes 2 FPS waveform stuttering (60 FPS ProgressAnimator + 100ms polling), stops landscape waveform jumping between 0:00 and playhead during sheet expand/collapse, and promotes the sliding player to a GPU layer with layout/status-bar deduplication. | ON |  |
| [Synced Lyrics Overlay](#synced-lyrics-overlay) | Swipe up on the player to open interactive synced lyrics (LRCLIB + Lyrically) with cover blur, waveform animation, Google romanization, 0.1s sync offset, slowed/speed-up sync, and built-in LRC editor. | ON |  |
| [Vietnamese language](#vietnamese-language) | Adds support for Vietnamese UI resources and known server-provided interface labels, preserves content titles, and enables Vietnamese in app locale selection. | OFF |  |

</details>

<!-- PATCHES_END -->

## Building from source

Requires JDK 21 and an Android SDK (`ANDROID_HOME` or `local.properties`).


```./gradlew :extensions:soundcloud:assemble :patches:generatePatchesList```
The built .mpp bundle is saved to patches/build/libs/patches-<version>.mpp. Releases, tags, patches-bundle.json, patches-list.json, and CHANGELOG.md are produced by GitHub Actions (.github/workflows/release.yml).

## Credits

JohninNL/nl-morphe-patches - Home in Android Auto, Disable analytics, Disable consent popup, Remove ads and upsells, extension bridge architecture

qwocdat/soundcloud - Liquid Glass physics

lootdev78/psylos-morphe-patches - Hide Cast icon

V4n1X/morphe-patches - AMOLED dark theme, Enable SoundCloud Go+ baseline overrides

Hoo-dles, kondratjev - Original SoundCloud patch logic inherited through upstream repositories

MorpheApp/morphe-patches-template - Patcher API and Morphe release tooling

## License

GNU General Public License v3.0 (GPLv3). See LICENSE and NOTICE.
