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

> [!IMPORTANT]
> Hemos dejado de mantener los parches de **YouTube para Android TV**. No contamos con un entorno de pruebas adecuado para verificar que funcionen correctamente. Les pedimos disculpas por las molestias. Gracias por probar los parches, compartir sus comentarios y apoyar a PatchLab.
>
> We’ve stopped maintaining patches for **YouTube for Android TV**. We don’t have a suitable test environment to verify that they work correctly. We’re sorry for the inconvenience. Thank you for trying the patches, sharing your feedback, and supporting PatchLab.

## Supported apps

The list below shows the apps we currently support.

<!-- PATCHES_START -->
> **[v0.42.1](https://github.com/stivencop-lab/PatchLab/releases/tag/v0.42.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**131 patches** across **7 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Ditu**](PATCHES.md#ditu-comcaracolstreaming) | 7 | `2.8.1` | [`com.caracol.streaming`](https://play.google.com/store/apps/details?id=com.caracol.streaming) |
| 2 | [**Obsidian**](PATCHES.md#obsidian-mdobsidian) | 56 | `1.16.2`, `1.15.1` | [`md.obsidian`](https://play.google.com/store/apps/details?id=md.obsidian) |
| 3 | [**PandaVPN**](PATCHES.md#pandavpn-compandavpnandroidproxy) | 5 | `10.3.1` | [`com.pandavpn.androidproxy`](https://play.google.com/store/apps/details?id=com.pandavpn.androidproxy) |
| 4 | [**TV Colombia Play**](PATCHES.md#tv-colombia-play-colombiatvplus) | 3 | `1016` | [`colombia.tv.plus`](https://play.google.com/store/apps/details?id=colombia.tv.plus) |
| 5 | [**ViX**](PATCHES.md#vix-comunivisionprendetv) | 13 | `4.54.0_mobile`, `4.53.0_mobile` | [`com.univision.prendetv`](https://play.google.com/store/apps/details?id=com.univision.prendetv) |
| 6 | [**YouTube**](PATCHES.md#youtube-comgoogleandroidyoutube) | 31 | `21.51.370`, `21.49.128`, `21.49.124`, `21.46.524`, `21.46.523` | [`com.google.android.youtube`](https://play.google.com/store/apps/details?id=com.google.android.youtube) |
| 7 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 16 | `9.51.51`, `9.50.51`, `9.47.53` | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
<!-- PATCHES_END -->

Each patch is intended for the versions and original signing certificates listed in its compatibility details. Other versions or distributions may not work.

## Highlights

- **YouTube (`21.51.370`) & AI Voice Dubbing:** Updated compatibility with Morphe MicroG `8.0.0`, hardened ad/telemetry blocking (`LogSamplerImpl` + manifest-level Firebase deactivation), startup Primes native-crash bypass, expanded Cronet QUIC ad-host filtering, SponsorBlock, Return YouTube Dislike, client spoofing, and the **AI Voice Dubbing** patch (transcript translation, Gemini-assisted natural voice matching, and Deepgram TTS playback).
- **YouTube Music (`9.51.51`) & AI DJ v4.0:** Updated compatibility with ad/telemetry/Cronet hardening plus **AI DJ v4.0** — 6 distinct host personas, 13 rotating radio segments (`DjScriptBank`), name-mention cooldown and anti-cliché repetition detection, script regeneration and feedback history, 8 moods, custom DJ requests, multi-provider LLM fallback (Gemini, OpenAI, Claude, DeepSeek, OpenRouter, Groq, Mistral, Together, Ollama/LAN), multi-tier voice engines (Gemini TTS, ElevenLabs, Deepgram Aura-2, OpenAI TTS, Android Neural), zero-latency prefetch, broadcast vocal DSP, and dual-bus dB music ducking.
- **Obsidian (`1.16.2`) & ViX (`4.54.0_mobile`):** Expanded support to the latest releases (`Obsidian 1.16.2` alongside `1.15.1`, 56 patches; `ViX 4.54.0_mobile` alongside `4.53.0_mobile`, 13 patches).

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
./gradlew :patches:buildAndroid :patches:generatePatchesList --no-daemon
```

The Android build produces the `.mpp` bundle. Releases and the patch list are generated automatically through GitHub Actions.

## License

[GPL-3.0](LICENSE), with the additional terms and upstream notices in [NOTICE](NOTICE). PatchLab does not distribute app APKs or XAPKs.
