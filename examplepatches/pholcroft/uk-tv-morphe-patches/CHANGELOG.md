# Changelog

## 1.0.8 (2026-11-30)

- **BBC iPlayer (Android TV):** version 1.0.1 now has a note in Morphe Manager: use rushiranpise/helper-for-morphe (7.2.0 or newer) if you can't download the APK. The README leads with Morphe Helper and keeps the Aurora walkthrough as a fallback.

## 1.0.7 (2026-11-30)

- **BBC iPlayer (Android TV):** the patch writes its flags with `const/16`, so it keeps working if a later build moves registers. No change in behaviour.

## 1.0.6 (2026-11-30)

- **BBC iPlayer (Android TV):** the model code menu now lists `P1`, `X2`, then `X3`. The default is still `X3`.

## 1.0.5 (2026-11-30)

- **BBC iPlayer (Android TV):** the patch now keeps iPlayer's own Google TV user agent and changes only the model code. Pick the model in the patch options: `X3` Google TV Streamer (default), `P1` Chromecast with Google TV 4K or `X2` Chromecast with Google TV HD.
- The bundle now declares the Android TV form factor, so Morphe Manager and Morphe Helper look for the TV build.
- Built with Morphe Patcher 2.3.0. Needs Morphe Manager 2.5.0 or newer.

## 1.0.4 (2026-11-29)

- Added an optional experimental patch for BBC iPlayer on NVIDIA SHIELD 1.8.0 (build 137). It lets Android TV devices with 32-bit ARM app support pass the startup device check.

## 1.0.3 (2026-11-22)

### Changes

- **BBC iPlayer (Android TV):** Get version **1.0.1 (build 101)** before patching. Ordinary APK searches can turn up the phone app or an older TV build. Use Aurora Store in Anonymous mode with our Google TV Streamer profile.
- [Watch the Aurora Store walkthrough](https://github.com/pholcroft/morphe-androidtv-patches/blob/feat/bbc-iplayer-1.0.1-preview/docs/bbc-iplayer/walkthroughs/README.md)
