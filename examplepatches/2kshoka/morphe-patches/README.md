<div align="center">

# SoundCloud Russian

Patches for SoundCloud (`com.soundcloud.android`): Russian localization, Android Auto Home, ad and tracking removal, AMOLED theme, Liquid Glass tab bar, sleep timer and client-side Go caching.

Built for [Morphe](https://morphe.software) (Morphe Manager & Morphe CLI) and cryptographically signed with MorpheSig1 (Ed25519).

[![Add to Morphe](https://img.shields.io/badge/Add%20to%20Morphe-add%20source-FF5500?style=for-the-badge)](https://morphe.software/add-source?github=2kshoka/morphe-patches)

[![Release](https://img.shields.io/github/v/release/2kshoka/morphe-patches?include_prereleases&style=for-the-badge&color=FF5500)](https://github.com/2kshoka/morphe-patches/releases)
[![Downloads](https://img.shields.io/github/downloads/2kshoka/morphe-patches/total?style=for-the-badge&color=FF5500)](https://github.com/2kshoka/morphe-patches/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/2kshoka/morphe-patches/release.yml?style=for-the-badge&label=build)](https://github.com/2kshoka/morphe-patches/actions/workflows/release.yml)
[![Stars](https://img.shields.io/github/stars/2kshoka/morphe-patches?style=for-the-badge&color=FF5500)](https://github.com/2kshoka/morphe-patches/stargazers)

[![SoundCloud](https://img.shields.io/badge/SoundCloud-2026.12.03-FF5500?style=for-the-badge&logo=soundcloud&logoColor=white)](#target-app)
[![Android](https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#target-app)
[![License](https://img.shields.io/github/license/2kshoka/morphe-patches?style=for-the-badge)](LICENSE)
[![Signed](https://img.shields.io/badge/releases-Ed25519%20signed-2EA44F?style=for-the-badge)](morphe-signing.pub)
[![Issues](https://img.shields.io/github/issues/2kshoka/morphe-patches?style=for-the-badge)](https://github.com/2kshoka/morphe-patches/issues)

[Install](#install) · [Target app](#target-app) · [Patches](#patches) · [Details](#patch-details) · [Build](#building-from-source) · [Credits](#credits) · [Русский](README.ru.md)

</div>

---

## Install

1. Install [Morphe Manager](https://morphe.software).
2. Add this repository as a source. Use the **Add to Morphe** button above, or open **Settings → Sources** in Morphe Manager and add `https://github.com/2kshoka/morphe-patches`.
3. Get the matching SoundCloud APKM (see [Target app](#target-app)).
4. Select SoundCloud in Morphe Manager, choose the patches you want and run the patcher.

## Target app

| App | Package | Format | Version | Version code | Min SDK |
|---|---|---|---|---|---|
| SoundCloud | `com.soundcloud.android` | `APKM` | `2026.12.03-release` | `384050` | `29` (Android 10+) |

Official SoundCloud APKM builds with the same version and build number, signed with certificate `aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2`, are accepted.

## Patches

12 patches in total: 10 are on by default and 2 (Hide Cast icon, Hide Message icon) are opt-in.

<!-- PATCHES_START EXPANDED -->
> **[v1.9.0](https://github.com/2kshoka/morphe-patches/releases/tag/v1.9.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;16 patches total
<details open>
<summary>📦 SoundCloud&nbsp;&nbsp;•&nbsp;&nbsp;16 patches</summary>
<br>

**🎯 Supported versions:**

| 2026.12.03-release |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ✅&nbsp;Default | ⚙️&nbsp;Options |
|----------|----------------| :---: |-----------|
| [AMOLED dark theme](#amoled-dark-theme) | Changes dark theme surfaces, the bottom navigation bar, and the mini-player footer to true black (#000000) for AMOLED screens while preserving SoundCloud orange accents. | ON |  |
| [Disable analytics](#disable-analytics) | Stops SoundCloud's TrackingHandler from storing and dispatching analytics events. Other tracking SDKs and online services remain active. | ON |  |
| [Disable consent popup](#disable-consent-popup) | Uses SoundCloud's no-op consent controller to skip the OneTrust popup. Does not grant consent or disable tracking; select Disable analytics separately. | ON |  |
| [Download tracks from anywhere](#download-tracks-from-anywhere) | Adds native offline download buttons to Artist Top Tracks, User Likes/Reposts, Artist All Tracks, and Artist Profile. | ON |  |
| [Enable SoundCloud Go](#enable-soundcloud-go) | Enables client-side Go+ UI flags and standard-quality (SQ) offline track/playlist caching. High-quality audio streaming (HQ / 256kbps AAC) and high-quality downloads do NOT work because stream quality entitlements are enforced server-side. | ON |  |
| [Glass player widget](#glass-player-widget) | Redesigns SoundCloud's home screen player widget with dark glassmorphism, rounded artwork, minimalist controls, and adaptive colors extracted from the current track cover. | ON |  |
| [Hide Cast icon](#hide-cast-icon) | Hides SoundCloud's Cast button in both the toolbar menu and standalone media route views. | OFF |  |
| [Hide Message icon](#hide-message-icon) | Hides SoundCloud's direct message / inbox icon on user profile headers and the top toolbar. | OFF |  |
| [Home in Android Auto](#home-in-android-auto) | Fills the car Home tab with regular cover tiles from the phone's Home, using the app's existing account. Tracks, mixes and artists play; playlists and albums open. Publishes the real playback queue for Up next, with queue item selection. Falls back to SoundCloud's original car Home if the phone Home cannot load. | ON |  |
| [Liquid glass tab bar](#liquid-glass-tab-bar) | Replaces SoundCloud's bottom navigation bar and mini-player with a full-width Liquid Glass bar featuring real-time backdrop blur, refraction and RGB dispersion. | OFF |  |
| [Realtime miniplayer audio visualizer](#realtime-miniplayer-audio-visualizer) | Real-time audio visualizer using Fast Fourier Transform frequency analysis to react to music, bass, and rhythm. | OFF |  |
| [Remove ads and upsells](#remove-ads-and-upsells) | Stops SoundCloud from requesting audio/display ads and hides Go upsell prompts. Does not change the account's plan, features or entitlements. | ON |  |
| [Russian language](#russian-language) | Adds support for Russian UI resources and known server-provided interface labels, preserves content titles, and enables russian in app locale selection. | ON |  |
| [Sleep timer in track menu](#sleep-timer-in-track-menu) | Adds a customizable sleep timer to SoundCloud with a circular time selector, saved presets, and one-tap controls to start, stop, or extend playback time. | ON |  |
| [Smooth Waveform](#smooth-waveform) | Fixes 2 FPS waveform stuttering during playback by keeping 60 FPS ProgressAnimator active across power-saving/animation scales and increasing ExoPlayer progress polling from 500ms to 100ms. | ON |  |
| [Synced Lyrics Overlay](#synced-lyrics-overlay) | Swipe up on the player to open interactive synced lyrics (LRCLIB + Lyrically) with cover blur, waveform animation, Google romanization, 0.1s sync offset, slowed/speed-up sync, and built-in LRC editor. | ON |  |

</details>

<!-- PATCHES_END -->

## Patch details

### Russian language

- Adds 2,783+ translated strings and 64 plural rules (`res/values-ru/`).
- Adds **Русский язык** to SoundCloud's **Basic settings → Language** through Android 13+ per-app language (`res/xml/locales_config.xml`), and follows the system language when it is Russian.
- Translates recognized server-provided Discover and Search labels, headers, banners, filters, tabs and system playlist prefixes (`Liked By`) at display time. Track titles, user playlist titles, artist names, genres and search queries are left as they are.

### Home in Android Auto

- Fills the Android Auto **Home** tab with regular cover tiles from the phone's Home feed, using your logged-in account. Tracks, mixes and artists play; playlists and albums open.
- Exports the active playback queue (Up next) to MediaSession with queue item selection.
- Falls back to the original car Home if the feed cannot load. 

### Liquid glass tab bar

- Replaces the bottom navigation bar and the mini-player with a single full-width Liquid Glass bar.
- Real-time backdrop blur, refraction and RGB dispersion.

### Sleep timer in track menu

- Adds a sleep timer to the track menu with a circular time selector and saved presets.
- One-tap controls to start, stop or extend the timer.

### AMOLED dark theme

- Sets dark mode backgrounds, `BottomTabBarRestyle`, dialogs and the mini-player footer (`bth_footer_shape`) to pure black (`#000000`).
- SoundCloud's orange accents stay as they are.

### Remove ads and upsells

- Turns off the client-side audio and display ad request switches (`getShouldRequestAds`, `isMonetizableAdGeo`, `AdPlacementConfiguration`) and hides Go and Go+ upsell prompts.
- Does not change the account's plan or entitlements.

### Disable analytics

- Stops SoundCloud's `TrackingHandler` from storing or dispatching tracking events. Worker shutdown messages are kept so that `Looper` instances are not leaked.
- Other tracking SDKs and online services keep working.

### Disable consent popup

- Routes the OneTrust consent prompt to SoundCloud's built-in no-op consent controller.
- Does not grant consent and does not turn tracking off. Use Disable analytics for that.

### Enable SoundCloud Go

- Forces the client-side `offline_sync`, `no_audio_ads` and `hq_audio` feature flags (`GoFeatures`) and shows Go+ tier status (`UserConsumerPlan`, `Tier.HIGH`), which unlocks the native offline caching UI for tracks and playlists.

> [!WARNING]
> High-quality streaming and high-quality downloads do not work with this patch.
>
> It only changes client-side feature flags. What works: the Go+ badge, the upsell gate, and standard-quality (`sq`) offline caching through SoundCloud's native offline storage. Stream quality tiers and HQ audio URLs are checked on SoundCloud's servers, so selecting "High" in streaming or download settings still gives standard-quality (`sq`) streams on free accounts.

### Hide Cast icon

Opt-in. Hides the Google Cast button in toolbar menus and in `ThemeableMediaRouteButton` views.

### Hide Message icon

Opt-in. Hides the direct message / inbox icon on user and artist profile headers (`ProfileHeaderKt`, `HeaderWidgetKt`) and in the top toolbar (`TitleBarInboxController`, `TitleBarInboxView`).

---

## Building from source

You need JDK 21 and an Android SDK (via `ANDROID_HOME` or `local.properties`).

```bash
./gradlew :extensions:soundcloud:testDebugUnitTest :patches:generatePatchesList
```

The `.mpp` bundle ends up in `patches/build/libs/patches-<version>.mpp`.

Releases, Git tags, `patches-bundle.json`, `patches-list.json` and `CHANGELOG.md` are produced by GitHub Actions (`.github/workflows/release.yml`). Pushes to `main` make stable releases, pushes to `Experimental` make pre-releases.

## Disclaimer

This project is for educational and personal interoperability purposes.

- Not affiliated with, endorsed by or connected to SoundCloud or the Morphe project.
- Provided as is, without warranty of any kind. Use it at your own risk.
- Pre-patched APKs are not distributed here. Apply the `.mpp` bundle to your own legally obtained APKM with Morphe.

## Credits

This bundle combines and builds on open-source work from:

| Project | Used for |
|---|---|
| [JohninNL/nl-morphe-patches](https://gitlab.com/johninnld/nl-morphe-patches) | Home in Android Auto, Disable analytics, Disable consent popup, Remove ads and upsells, extension bridge architecture |
| [qwocdat/soundcloud](https://github.com/qwocdat/soundcloud) | Liquid Glass physics |
| [lootdev78/psylos-morphe-patches](https://github.com/lootdev78/psylos-morphe-patches) | Hide Cast icon |
| [V4n1X/morphe-patches](https://github.com/V4n1X/morphe-patches) | AMOLED dark theme, Enable SoundCloud Go+ baseline overrides |
| Hoo-dles, kondratjev | Original SoundCloud patch logic inherited through upstream repositories |
| [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) | Patcher API and Morphe release tooling |

## License

GNU General Public License v3.0 (GPLv3). See [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE), which includes the Morphe GPLv3 Section 7c name restrictions and upstream notices.
