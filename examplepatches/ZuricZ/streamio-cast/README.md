<p align="center"><img src="patches-bundle.png" alt="" width="96"></p>

# Stremio Cast

A [Morphe](https://morphe.software) patch that brings **Chromecast casting back to Stremio for
Android phones** (`com.stremio.one` 2.7.0). Stremio 1.x could cast; the 2.x rewrite never got it back
([Stremio/stremio-bugs#1329](https://github.com/Stremio/stremio-bugs/issues/1329)).

<a href="https://morphe.software/add-source?github=ZuricZ/streamio-cast">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Features

- **A cast button in Stremio's player**, among its own controls, like Stremio 1.x had it. It works with
  every player engine (ExoPlayer, VLC, mpv) and casts from where you are in the video.
- **Torrents and debrid streams**: torrents stream from Stremio's server on your phone over Wi-Fi.
- **Subtitles**: the addon subtitle you picked in the player goes to the TV, with its timing. Change the
  timing (0.25 s steps) and size while casting.
- **Remote control** styled like Stremio's player: play/pause, skip 10 s, seek, and the TV's volume (also
  with the phone's volume buttons).
- **Stremio's own Chromecast receiver**, the one 1.x used, with Google's standard receiver as an automatic
  fallback when a TV cannot run it.
- **Audio for Chromecasts**: Chromecasts cannot play Dolby (AC3, E-AC3/DD+), DTS or TrueHD sound, which
  most movie releases have. Like desktop Stremio, the patch converts the sound to stereo AAC on the
  phone (with a bundled ffmpeg) while the video is passed through unchanged, and sends the result to
  Stremio's receiver as one stream. This is done only when the audio needs it. Seeking restarts the
  converted stream at the new position (a few seconds). If the conversion does not work, the stream is
  sent as is.
- **DLNA TVs** (Hisense, Samsung, LG, Sony and other smart TVs, Kodi): listed next to the Chromecasts in
  "Cast to", with the same remote control. The TV plays the stream itself, so only formats it supports;
  no subtitles yet.
- When you close the cast screen, Stremio's player picks up where the TV stopped.
- Casting goes on with Stremio closed: a "Casting to …" notification shows while it runs, with "Stop
  casting". For torrents, also turn on **Run in the background** in Stremio's settings, or Stremio stops
  its streaming server when you leave the app.

| Cast to | Cast screen | Subtitles |
|---|---|---|
| <img src="docs/screenshots/cast-devices-connected.png" width="240"> | <img src="docs/screenshots/cast-screen-portrait.png" width="240"> | <img src="docs/screenshots/cast-subtitles.png" width="240"> |

## Install

1. Install [Morphe Manager](https://morphe.software) and add this repository: tap **Add to Morphe**
   above, or add `https://github.com/ZuricZ/streamio-cast` as a patch source.
2. Get Stremio **2.7.0** for arm64-v8a phones, for example the APKMirror bundle.
3. **Uninstall the official Stremio first.** The patched app is signed with another key, so Android will
   not install it over the official one. Sign in again afterwards.
4. Patch it with **Cast to Chromecast** and install.

To cast, start a video and tap the cast icon in the player's bottom bar. Your phone and the Chromecast
or TV need to be on the same Wi-Fi. A TV may need its DLNA or "content sharing" setting turned on.

Stremio's **Play in external player** setting is left alone: it opens your external player as usual.
(Only if the patch cannot add the cast button, as on another Stremio version, does the external player
open the cast screen instead, with **Play on this phone** to go on to the external player.)

### Tested on

So far only on **Google TV** and an **older-generation Chromecast**, from one Android phone. Other Cast
devices (newer Chromecasts, Nest Hubs, TVs with Chromecast built in) should work the same way but have
not been tried. DLNA TVs have not been confirmed on a real TV yet. If you try it on other hardware,
please open an issue and say what worked and what didn't.

### Known limits

- **x265/HEVC video does not work** on these devices: you get sound but no picture. The patch converts
  only the audio and passes the video through as it is, and these Chromecasts cannot decode HEVC
  (especially 10-bit). Pick an x264/H.264 stream instead. Converting the video is on the to-do list
  below.

- **Sign in with Google** does not work in a re-signed app; sign in with email and password.
- Embedded subtitles (inside the video file) cannot be cast, only addon subtitles.
- With Google's receiver (the fallback), subtitle timing is fixed when the video starts; set it in
  Stremio's player before casting.
- DLNA TVs get no subtitles, and play only files they can decode themselves (no transcoding). Many TVs
  cannot open HTTPS (debrid) links; torrents, served over plain HTTP from the phone, work best.
- The bundled ffmpeg makes the download about 9 MB and the installed app about 18 MB bigger. It is
  added only to arm64-v8a builds of Stremio.
- Only Stremio 2.7.0 is supported. A newer Stremio may need an updated patch.

### To do

- **Convert x265/HEVC video to H.264** for Chromecasts that cannot play it, with the phone's hardware
  video encoder (ffmpeg's `h264_mediacodec`; the bundled LGPL build has no software x264 encoder).
  Not started: it needs testing on real phones for speed, heat and battery.
- Subtitles for DLNA TVs.
- Casting embedded subtitles (inside the video file).

## Contributing

Collaborators are very welcome: bug reports, testing on other Cast devices and TVs, and pull requests
alike. The x265 conversion above is a good place to start. See
[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for how to build and test the patch, and open an issue or pull
request against the `dev` branch.

## Patches

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/ZuricZ/streamio-cast/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.stremio.one" width="24" height="24" align="absmiddle" alt=""> [**Stremio**](PATCHES.md#stremio-comstremioone) | 1 | `2.7.0` | [`com.stremio.one`](https://play.google.com/store/apps/details?id=com.stremio.one) |
<!-- PATCHES_END -->

## Development

Building, testing and how the patch works: [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

## License

[GPLv3](LICENSE), with the Morphe [NOTICE](NOTICE). This project is not affiliated with Stremio, Google
or the Morphe project. Chromecast is a trademark of Google LLC.
