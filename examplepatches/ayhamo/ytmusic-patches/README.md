# YT Music patches

Patches for YouTube Music that add Automix v2, an Apple Music style player, animated artwork and lossless add-ons. They are applied together with Morphe's own patches in Morphe Manager.

[![Latest release](https://img.shields.io/github/v/release/ayhamo/ytmusic-patches?label=release)](https://github.com/ayhamo/ytmusic-patches/releases/latest)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)
[![Works with Morphe 2.8.0](https://img.shields.io/badge/Morphe%20patches-2.8.0-4DA9A9)](https://github.com/MorpheApp/morphe-patches)
[![YouTube Music 9.35.54](https://img.shields.io/badge/YouTube%20Music-9.35.54-red)](#requirements)

This is an independent project. It is not made or endorsed by Morphe, Google or YouTube.

## Install

<a href="https://morphe.software/add-source?github=ayhamo/ytmusic-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Open this page on your phone and tap the button. If it doesn't work, add the source yourself:

- **By address:** in Morphe Manager, open **Sources**, tap **+** and paste `https://github.com/ayhamo/ytmusic-patches`.
- **By file:** download the `.mpp` from the [latest release](https://github.com/ayhamo/ytmusic-patches/releases/latest) and add it as a local source. Local sources don't update by themselves.

Then patch YouTube Music:

1. Turn on **Expert mode** in Manager, so it uses this source and Morphe's together.
2. In Morphe's own patches, turn off **Animated artwork** and **Apple Music player**. This project has its own versions, and both would draw on top of each other.
3. Patch and install.

The settings are in YouTube Music under **Settings > Morphe > Fork settings**.

## Requirements

| | |
|---|---|
| YouTube Music | 9.35.54 |
| Morphe patches | 2.8.0 |
| Morphe MicroG | 8.0.0 or newer |
| Android | 8.0 or newer |
| Phone | 64-bit ARM (arm64-v8a) for Automix v2 |

Other versions are untested. Since 2.8.0, the version number of a release follows the Morphe patches it is made for. Our own small fixes add a fourth number: 2.8.0.1 is the first fix for Morphe patches 2.8.0.

With Morphe 2.8.0, YouTube Music streams with tokens from Morphe's own server. That is part of Morphe's official patches, and this project doesn't change it. To turn it off, set **Morphe MicroG stream spoofing** to **Disabled** in Morphe's settings, then turn on **Spoof video streams**.

## Features

### Automix v2
- Beat-matched transitions between songs. The songs are analysed on your phone.
- Songs up to 12% apart in tempo are matched. For other pairs, the next song starts at full volume as the playing one ends, the way radio does it. A next song that opens quietly starts earlier, under the end of the playing one. Where that would leave a gap, they get a filter mix or an echo out.
- Keys are checked, so clashing songs get a short overlap or none.
- When the next song has a clear drop, the playing song's last beat can repeat faster and faster until the drop hits.
- Uses Apple Music's beat, key and vocal data for a song when Apple has it.
- **Transition editor:** set up the mix between two songs yourself, with waveforms, placement and curves.
- **Mix files:** save your mixes as `.json`, load them again, or import mixes exported from Spotify. A mix can also come as a `.zip` with only the voice or the drums of a song; the app plays these, it can't make them.
- **Best Mix:** reorders the upcoming songs so each one leads well into the next. Pairs you have a saved mix for stay together.

### Player
- Fullscreen cover that fades into the artwork's colours and follows your finger when you swipe between songs (upright only).
- Animated covers from Apple Music, and canvas from Spotify or the song's music video.
- A live lyric line, filled word by word when the lyrics have word timings.
- A **Best part** button that jumps to the most replayed part, or to one you set.
- Its own layout for a phone turned sideways.
- Artist images and videos from Apple Music on artist pages, as an option.
- An equalizer with five presets, off by default.

### Add-ons and downloads
- Plays songs from add-ons that you add yourself, lossless where the add-on has it. No add-ons are included.
- Dolby Atmos as an option, on phones that can decode it.
- Each download asks whether to save YouTube's audio or the lossless file, and whether to keep the lyrics, animated art and canvas for offline use. This needs Morphe's Downloads patch.

### Changed defaults
- YouTube Music's **Don't play music videos** is turned on once per account.
- Morphe's **Disable DRC audio** is turned on once, so loudness matches between sources.

You can turn both off again.

## Building

You need JDK 21, the Android SDK and a GitHub token with `read:packages`.

```sh
cd bundle
./gradlew buildAndroid                               # the .mpp, in patches/build/libs
./gradlew :extensions:extension:testDebugUnitTest    # Java tests
```

Run the Python tests from the main folder with `python -m unittest discover -s tests`.

- `bundle/` holds the patches and the code they add to the app.
- `docs/` holds the release notes.

## Credits

- [Morphe](https://github.com/MorpheApp/morphe-patches) (GPL-3.0): the patcher and the patches this project builds on

Added in this project (licence texts in [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)):

- [Metrolist](https://github.com/MetrolistGroup/Metrolist) (GPL-3.0): the Spotify canvas lookup, the artist picture and video lookup, the full-screen art's zoom and fade bounds, black bar removal on video covers, and how the canvas sources that are on are saved
- [Prism](https://github.com/Yigder/Prism) (GPL-3.0): choosing the music video and its loop, the best part of a song, and the Apple album page lookup
- [AutoMix](https://github.com/heydavidf/automix) by heydavidf (AGPL-3.0): the base of Automix
- Song analysis: [Beat This!](https://github.com/CPJKU/beat_this) and [ONNX Runtime](https://github.com/microsoft/onnxruntime) (MIT), [FireRedVAD](https://github.com/FireRedTeam/FireRedVAD) (Apache-2.0), [Essentia](https://github.com/MTG/essentia) (AGPL-3.0)
- [Signalsmith Stretch](https://github.com/Signalsmith-Audio/signalsmith-stretch) (MIT)

## License

[GPL-3.0](LICENSE). The automix code is based on AGPL-3.0 projects, and those parts stay under the [AGPL-3.0](LICENSES/AGPL-3.0.txt). See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for every component and [NOTICE](NOTICE) for Morphe's notice.
