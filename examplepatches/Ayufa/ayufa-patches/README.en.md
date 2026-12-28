<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/banner-light.svg">
  <img alt="Ayufa Patches" src=".github/assets/banner-dark.png" width="540">
</picture>

<br>

A personal Morphe patch collection — ad removal and small quality-of-life tweaks for everyday Android apps.

<br>

<a href="https://morphe.software/add-source?github=Ayufa/ayufa-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

<br>
<br>

[日本語](README.md) &nbsp;/&nbsp; **English** &nbsp;·&nbsp; [Releases](https://github.com/Ayufa/ayufa-patches/releases) &nbsp;·&nbsp; [Changelog](CHANGELOG.md) &nbsp;·&nbsp; [Issues](https://github.com/Ayufa/ayufa-patches/issues) &nbsp;·&nbsp; [Sponsors](https://github.com/sponsors/Ayufa)

</div>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

> Not an official [Morphe](https://github.com/MorpheApp/morphe-patches) repository. Patches are tested on personal devices only; use at your own risk.

## Getting Started

1. Tap **Add to Morphe** above to add this repository as a patch source.
2. Grab the **exact target APK version** listed below (other versions are not supported).
3. Select the patches you want and build — works standalone without upstream patches.

## Supported Apps

| App | Version | Patches |
| :--- | :---: | :---: |
| **Simeji** | `24.0.1` | 15 |
| **Kakao Talk** | `26.10.1` | 79 |
| **Twitch** | `32.5.0` | 26 |
| **Yahoo! Transit** | `8.5.8` | 2 |

<sub>Also includes 1 universal patch (Disable Sentry telemetry).</sub>

<sub>Versions use `major.minor.patch`: major = number of supported apps (4 apps → `4.0.0`), minor = new features, patch = bug fixes; adding an app bumps the major version.</sub>

### Notes

**Simeji (`24.0.1`)**
- With 「アプリ内設定画面を追加」 applied, "Ayufaパッチ設定" appears at the bottom of Simeji's **Settings** tab to toggle every patch without re-patching (all on by default except VIP spoofing).
- Keep 「変換エンジンの署名検証を回避」 enabled on 24.0.1, otherwise conversion candidates will not initialize in re-signed builds.
- Google Sign-In requires installing MicroG RE 8.0 or later and enabling 「MicroG で Google ログイン」 (on by default) when patching. Baidu account (ID/password) login is unaffected.
- VIP spoofing only unlocks on-device features (toolbar customization, VIP parts in custom skins). Server-side perks (cloud skins, backup, translation, AI quota) remain unavailable.

**Kakao Talk (`26.10.1`)**
- 79 patches covering chats, Open Chat, profile media, ads, and telemetry. See the full list in the [Japanese README](README.md#パッチ一覧).

**Twitch (`32.5.0`)**
- With `Ayufa Twitch settings` applied, a custom-designed "Ayufa Settings" screen is added to Twitch Settings with automatic 10-language detection (plus in-app language picker), live `/health` status & latency checks, and runtime toggles for all features.
- `Turbo playlist proxy` blocks live ads on-device by default through the built-in relay and ad swap, without any external proxy server (video segments stream directly from Twitch CDN). Normally it uses the VideoAdBlockForTwitch v6.1-style multi-session ad swap: when an ad is detected, it fetches another session's playback via GQL and splices in segments of the same quality with `EXT-X-DISCONTINUITY`, hiding the ad at full quality (only logged-out session kinds are used; VOD/archive is not handled). If no other session can be obtained, it falls back to the classic 360p relay (picture-by-picture splice). An optional self-hosted Turbo sharing server URL can be configured instead, with `/health` monitoring; paired with `Auto fallback relay`, it fails over to the on-device ad swap when the server is unavailable or loses Turbo and returns to the primary once it recovers. The current route and status are visible in Ayufa Settings and by long-pressing the reload button.
- Includes 26 individually selectable patches covering Turbo playlist proxy, automatic fallback relay, display & client ad blocking, auto-claim channel points & Drops, chat restriction notices, deleted chat messages, ignoring chat clears, chat timestamps, native player for live streams, background audio, hold-for-2x VOD playback speed, visible reload stream button, hiding share/clip/cast buttons, content classification notices, gift & Turbo promotions, Bits buttons, leaderboards, player tooltips, startup tab selection, exact counts, and update prompt blocking (distributed as APKM).
- By default, the chat room-state notice (unique chat, slow mode, followers-only, etc.) is shown when opening a stream with a tappable info icon for details and a longer display time, then smoothly slides down into the chat input bar.

**Yahoo! Transit (`8.5.8`)**
- Removes banner/native ads, full-screen overlay ads, and the LY linkage modal. Video ads are out of scope (distributed as split APKs).

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

## FAQ

<details>
<summary>Can I apply these patches to other app versions?</summary>
<br>

No. Each patch is verified against the exact target version's bytecode.

</details>

<details>
<summary>Why does Google Sign-In fail on Simeji?</summary>
<br>

Re-signed APKs cannot pass Google Play services' package + certificate check. To use Google Sign-In, install MicroG RE 8.0 or later and enable 「MicroG で Google ログイン」 (on by default) when patching. Baidu account (ID/password) login works without it.

</details>

<details>
<summary>Does VIP spoofing unlock cloud skins or AI features?</summary>
<br>

No. Only on-device checks are affected; server-verified perks remain unavailable.

</details>

<details>
<summary>Do I need the official Morphe patches alongside these?</summary>
<br>

No. These patches work standalone.

</details>

## Bug Reports & Building

Please report bugs in [Issues](https://github.com/Ayufa/ayufa-patches/issues) with the **app name & version**, **release tag** (e.g. `v1.8.1`), **APK format** (single APK / XAPK), and **logs** if available.

To build locally (outputs `.mpp` to `patches/build/libs/`):

```bash
./gradlew :patches:buildAndroid
```

<sub>Development happens on `dev`; merging to `main` cuts a stable release ([docs/UPSTREAM.md](docs/UPSTREAM.md)).</sub>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

<p align="center">
  <sub>
    Based on <a href="https://github.com/MorpheApp/">Morphe</a> &amp; <a href="https://github.com/MorpheApp/morphe-patches-template">morphe-patches-template</a>
    &nbsp;·&nbsp; <a href="LICENSE">GPL-3.0</a> (<a href="NOTICE">NOTICE</a>)
    &nbsp;·&nbsp; <a href="https://github.com/sponsors/Ayufa">GitHub Sponsors</a>
  </sub>
</p>
