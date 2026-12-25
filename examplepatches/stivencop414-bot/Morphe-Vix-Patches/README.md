<p align="center">
  <img src=".github/assets/patchlab-banner.svg" alt="PatchLab — community patches for a more personal app experience" width="100%">
</p>

<p align="center">
  <a href="https://github.com/stivencop-lab/PatchLab/releases/latest"><img src="https://img.shields.io/github/v/release/stivencop-lab/PatchLab?label=release&color=746bff" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-4388c7" alt="License: GPL-3.0"></a>
  <img src="https://img.shields.io/badge/platform-Android-3bba81" alt="Platform: Android">
  <img src="https://img.shields.io/badge/works%20with-Morphe-26a99b" alt="Works with Morphe">
</p>

<p align="center">
  <strong>One collection. More ways to make your apps your own.</strong><br>
  Community patches for privacy, personalization, and a less cluttered experience.
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=stivencop-lab%2FPatchLab"><img src="https://img.shields.io/badge/Add%20to-Morphe-7769ff?style=for-the-badge" alt="Add PatchLab to Morphe"></a>
  &nbsp;
  <a href="https://github.com/stivencop-lab/PatchLab/releases/latest"><img src="https://img.shields.io/badge/View%20latest-release-26364e?style=for-the-badge" alt="View the latest release"></a>
</p>

## What is PatchLab?

PatchLab brings community patches for different Android apps together in a single bundle. Depending on the app, patches can reduce ads and tracking, adjust the interface, or add convenient options. Choose the patches you want in Morphe Manager.

PatchLab is an independent community project. It is not affiliated with Morphe or the developers of the supported apps.

## Supported apps

The list below is generated from the current release and will grow as new apps and patches are added.

<!-- PATCHES_START -->
> **[v0.36.0](https://github.com/stivencop-lab/PatchLab/releases/tag/v0.36.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**137 patches** across **7 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Ditu**](PATCHES.md#ditu-comcaracolstreaming) | 7 | `2.8.1` | [`com.caracol.streaming`](https://play.google.com/store/apps/details?id=com.caracol.streaming) |
| 2 | [**Obsidian**](PATCHES.md#obsidian-mdobsidian) | 56 | `1.16.2`, `1.15.1` | [`md.obsidian`](https://play.google.com/store/apps/details?id=md.obsidian) |
| 3 | [**TV Colombia Play**](PATCHES.md#tv-colombia-play-colombiatvplus) | 3 | `1016` | [`colombia.tv.plus`](https://play.google.com/store/apps/details?id=colombia.tv.plus) |
| 4 | [**ViX**](PATCHES.md#vix-comunivisionprendetv) | 13 | `4.54.0_mobile`, `4.53.0_mobile` | [`com.univision.prendetv`](https://play.google.com/store/apps/details?id=com.univision.prendetv) |
| 5 | [**YouTube**](PATCHES.md#youtube-comgoogleandroidyoutube) | 29 | `21.49.128`, `21.49.124`, `21.46.524`, `21.46.523` | [`com.google.android.youtube`](https://play.google.com/store/apps/details?id=com.google.android.youtube) |
| 6 | [**YouTube for Android TV**](PATCHES.md#youtube-for-android-tv-comgoogleandroidyoutubetv) | 13 | `experimental 8.05.300` | [`com.google.android.youtube.tv`](https://play.google.com/store/apps/details?id=com.google.android.youtube.tv) |
| 7 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 16 | `9.50.51`, `9.47.53` | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
<!-- PATCHES_END -->

Each patch is intended for the versions and original signing certificates listed in its compatibility details. Other versions or distributions may not work.

## Highlights

- **YouTube (`21.49.128`):** Hardened ad/telemetry blocking (`LogSamplerImpl` + manifest-level Firebase deactivation), startup Primes native-crash sidecar bypass, expanded Cronet QUIC ad-host filtering, SponsorBlock, Return YouTube Dislike, and client spoofing.
- **YouTube Music (`9.50.51`) & AI DJ v3.1:** Ad/telemetry/Cronet hardening plus the upgraded **AI DJ — Signature Experience** featuring 8 moods, free-form custom DJ requests, instant stop-voice control, 1-tap LLM provider presets with fallback & same-origin key sharing (Gemini, OpenAI, Claude, DeepSeek, OpenRouter, Groq, Mistral, Together, Ollama/LAN), multi-tier voice engines (Gemini TTS, ElevenLabs, Deepgram Aura-2, OpenAI TTS, Android Neural), zero-latency prefetch, broadcast vocal DSP with silence trimming, and race-free dual-bus dB music ducking.
- **YouTube for Android TV (`8.05.300`, Experimental):** New 13-patch Chrobalt/TV suite marked experimental (`isExperimental = true`) with ad removal (JSON/Fetch/XHR/SSR), SponsorBlock (7 categories) + optional DeArrow titles, Return YouTube Dislike, video codec & HDR override (`Auto`, `VP9`, `H.264`, `SDR`), background playback, splash-screen skip, Chrobalt performance tuning, telemetry blocking, phone/tablet leanback unlock, and a native D-Pad settings menu (`MENU` / `INFO` / Long-Press `BACK`). See [docs/YOUTUBE-TV-AND-UPDATES-REPORT.md](docs/YOUTUBE-TV-AND-UPDATES-REPORT.md) for verification details.

## Get started

1. Install **Morphe Manager 2.6.0 or newer**.
2. Tap **Add to Morphe** above, or add this repository under **Sources**:

   `https://github.com/stivencop-lab/PatchLab`

3. Choose a compatible, original APK or XAPK obtained through authorized means.
4. Select your patches and build the patched app on your device.

[Browse all patches and compatibility details](PATCHES.md) · [Download the latest bundle](https://github.com/stivencop-lab/PatchLab/releases/latest)

> Patches change app behavior on the client; they do not grant paid subscriptions or DRM licenses. Ads embedded in a broadcast may remain, and protected video surfaces can still block screenshots.

## Build from source

You need JDK 21, Node.js (for the Obsidian extension), the Android SDK, and the Morphe dependencies used by this project, including `morphe-patcher` 2.4.0.

```bash
bash extensions/obsidian/build_extensions.sh
bash extensions/ai-dj/build_extensions.sh
bash extensions/youtube/build_extensions.sh
bash extensions/youtube-tv/build_extensions.sh
./gradlew :patches:buildAndroid :patches:generatePatchesList --no-daemon
```

The Android build produces the `.mpp` bundle. Releases and the patch list are generated automatically through GitHub Actions.

## License

[GPL-3.0](LICENSE), with the additional terms and upstream notices in [NOTICE](NOTICE). PatchLab does not distribute app APKs or XAPKs.
