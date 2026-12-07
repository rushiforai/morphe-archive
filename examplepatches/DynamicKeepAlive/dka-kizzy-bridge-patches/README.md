<div align="center">

# DKA-Kizzy Bridge

**Unofficial add-on patches for [Morphe Manager](https://github.com/MorpheApp) that let a patched
YouTube or YouTube Music app tell the [DKA-Kizzy](https://github.com/DynamicKeepAlive/dka-kizzy-bridge-patches#about-dka-kizzy)
app which video is playing.**

[![Latest release](https://img.shields.io/github/v/release/DynamicKeepAlive/dka-kizzy-bridge-patches?include_prereleases&label=release)](https://github.com/DynamicKeepAlive/dka-kizzy-bridge-patches/releases)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)

<a href="https://morphe.software/add-source?github=DynamicKeepAlive/dka-kizzy-bridge-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

</div>

> **Status: early version.** The patches are small and use only public hooks of the Morphe
> patches, but they have had limited testing. Please open an issue if something does not work.

## About

Android media sessions of the YouTube apps usually carry the video title and channel, but **no
thumbnail and no video link**. DKA-Kizzy shows what you play as a Discord Rich Presence, and with
these patches it can show:

- the **original thumbnail** of the video, in full, on a square (transparent space above and below),
- a **"Watch on YouTube" / "Listen on YouTube Music" button** with the link of the video,
- the link in the `{{media_url}}` placeholder of its Media RPC.

## How to use

1. Install **DKA-Kizzy** (a version with YouTube bridge support) on the same phone and turn **Media RPC** on.
2. In **Morphe Manager**, add this repository as a patch source. Use the button above, or add this
   address manually: `https://github.com/DynamicKeepAlive/dka-kizzy-bridge-patches`
3. Patch **YouTube** and/or **YouTube Music** with:
   - the official Morphe patches, **and**
   - **DKA-Kizzy bridge for YouTube** / **DKA-Kizzy bridge for YouTube Music** from this source.
4. Install the patched app and play a video.

> **At least one Morphe patch that uses video information must be selected** together with the
> bridge (for example SponsorBlock or Return YouTube Dislike for YouTube, SponsorBlock or
> Scrobbling for YouTube Music). Morphe only reports the current video when such a patch is applied;
> without one, the bridge has nothing to send.

In DKA-Kizzy open **Home → the Media wheel entry** and turn on *YouTube: thumbnail* and, if you want
the link button, *YouTube: video button*.

## What is sent, and where

Only two values, in a broadcast addressed to the DKA-Kizzy package (`com.dka.kizzy`) **on your own
phone**. Nothing is sent over the network by these patches.

| Value | Example |
| --- | --- |
| `video_id`: the 11-character id of the video that started | `dQw4w9WgXcQ` |
| `package`: the package name of the patched app | `app.morphe.android.youtube` |

Action: `com.dka.kizzy.YOUTUBE_VIDEO`. The broadcast is explicit (it names the receiving app), so
other apps do not receive it. If DKA-Kizzy is not installed, nothing happens.

## How it works

1. The patch adds a small `ContentProvider` (`DkaBridgeProvider`) to the app's manifest, and a
   `<queries>` entry for `com.dka.kizzy` so the app can see it on Android 11 and newer.
2. Android creates the provider when the app's process starts, before the app itself. It registers a
   listener with code the Morphe patches already contain, found by reflection, so these patches need no
   bytecode hook of their own and do not depend on the app version:
   - **YouTube:** Morphe's public add-on API, `AddOnApi.addVideoIdListener(Consumer<String>)`.
   - **YouTube Music:** `VideoInformation.addVideoIdListener(...)`.
3. When the video changes, the listener validates the id and sends the broadcast above (the same id is
   not sent twice within two seconds).
4. DKA-Kizzy turns the id into the link (`https://www.youtube.com/watch?v=<id>`, or
   `music.youtube.com` for YouTube Music) and the thumbnail
   (`https://i.ytimg.com/vi/<id>/maxresdefault.jpg`, falling back to `mqdefault.jpg`).

Known limit: Morphe's YouTube hook does not fire when the next video starts in the **background**
without a video on screen. DKA-Kizzy ignores an id that is older than the current track, so you get
no thumbnail in that case instead of a wrong one.

## Troubleshooting

- **Nothing happens:** check that a Morphe video-information patch (see above) was selected. With
  `adb logcat -s DkaBridge` the bridge logs `registered with the YouTube add-on API` (or
  `... YouTube Music video information`) at app start, or `no Morphe video id API found`.
- **See what DKA-Kizzy received:** open its **Logs** screen and look for the `YouTubeRPC` line:
  `patchVideoId=` is the id the bridge sent.
- **Test DKA-Kizzy without any patch** (Termux or `adb shell`):

  ```
  am broadcast -a com.dka.kizzy.YOUTUBE_VIDEO -p com.dka.kizzy \
    --es video_id dQw4w9WgXcQ --es package com.google.android.youtube
  ```

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/DynamicKeepAlive/dka-kizzy-bridge-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YouTube**](PATCHES.md#youtube-comgoogleandroidyoutube) | 1 | — | [`com.google.android.youtube`](https://play.google.com/store/apps/details?id=com.google.android.youtube) |
| 2 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 1 | — | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
<!-- PATCHES_END -->

## Build from source

You need JDK 21 and a GitHub personal access token with `read:packages` (the Morphe patcher library is
downloaded from GitHub Packages). Add to `~/.gradle/gradle.properties`:

```
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_TOKEN
```

Then run `./gradlew buildAndroid`. The patch bundle is `patches/build/libs/patches-*.mpp`.

Releases are made by [release.yml](.github/workflows/release.yml) (semantic release): commits of type
`feat:` and `fix:` on `dev` create pre-releases, and merging `dev` into `main` creates a stable release.

## Credits and license

- Built from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template) and
  built on the hooks of the [Morphe patches](https://github.com/MorpheApp/morphe-patches).
- Licensed under the **GNU GPL v3** with the additional terms of the [NOTICE](NOTICE) file. See
  [LICENSE](LICENSE).
- **This project is not affiliated with or endorsed by Morphe, Google or YouTube.** YouTube and
  YouTube Music are trademarks of Google LLC. No YouTube code or app is included here: you patch
  your own copy of the app on your own device.

### About DKA-Kizzy

DKA-Kizzy is an Android app, a fork of [Kizzy](https://github.com/dead8309/Kizzy), that shows what you
do on your phone as a Discord Rich Presence.
