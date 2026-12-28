## BYD DESTROYER SUITE

Apps, [Morphe](https://morphe.software) patches, and tools made to work together on BYD Destroyer 05 (DiLink) head units without Google services:

**Apps**
- **[BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant)** — A Gemini voice assistant overlay using your own API key, with custom themes (default **Dusty Nebula**), permanent bubble mode, wake word support, and hands-free car & camera control.
- **[BYD Destroyer Services](https://github.com/darkfakinaway69/BYD-Destroyer-Services)** — Background service that reads live car data and **integrates climate control into BYD Destroyer Assistant's voice commands**. It also powers **real-time battery, fuel, and range estimates inside the patched Google Maps Automotive** EV/Hybrid planner and Car info live card, plus home screen widgets for car status, tyres, levels, and fuel use.
- **[BYD Destroyer Camera](https://github.com/darkfakinaway69/BYD-Destroyer-Camera)** — Pixel Camera-based app for taking photos, Night shots, videos, and time lapses for fun (not intended for continuous dashcam security recording), with HDR, 22 color palettes, and voice control via BYD Destroyer Assistant.
- **[BYD Destroyer Launcher](https://github.com/darkfakinaway69/BYD-Destroyer-Launcher)** — A Material 3 home screen with widgets, a floating dock, and an apps list, with car cards from BYD Destroyer Services.

**Morphe Patches**
- **[Google Maps Automotive](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer)** — MicroG-RE & Android 10 support, EV/Hybrid battery & fuel planner, 3D vehicle icon, voice engine, Now playing & Car info live cards, and BYD Destroyer Assistant button integration.
- **[YouTube Music & Spotify](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer)** — Adds Now playing live card & lyrics support for the patched Google Maps Automotive, and BYD Destroyer Assistant autoplay integration for BYD head units.
- **[Files by Google](https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer)** — MicroG-RE, Android 10, and USB drive support for Files by Google on DiLink head units.
- **[Files (DocumentsUI)](https://github.com/darkfakinaway69/documentsui-for-byd-destroyer)** — Runs Google's Files (DocumentsUI) on Android 10 BYD head units with internal storage, Downloads, SD card, and USB drive support.
- **[Google TTS Morphe](https://github.com/darkfakinaway69/google-tts-for-byd-destroyer)** — Google's text-to-speech voices in 81 languages and variants on head units without Google services, for the patched Google Maps Automotive, BYD Destroyer Assistant, BYD Destroyer Services, and other apps.

**Tools**
- **[LiveKit wake word maker](https://github.com/darkfakinaway69/livekit-wakeword-maker)** — Generates custom on-device `.onnx` wake word models on your own Windows PC, free, for BYD Destroyer Assistant 1.1.12 and newer. An NVIDIA graphics card is recommended; without one it takes many hours.

---

# Files (DocumentsUI) for BYD Destroyer

[Morphe](https://morphe.software) patch that runs **Google's Files** (DocumentsUI, the "Files" that comes with Android)
on **BYD head units** (DiLink, Android 10). The original needs Android 12.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

## Install

1. Get **Files 17**, build **370401260** (`com.google.android.documentsui`, nodpi, Android 12+). Only this build works.
2. In Morphe Manager, add the patches file (`patches-1.0.0.mpp`) or this repository as a patch source.
3. Patch with **Android 10 support** and install.
4. Open **Files** and allow storage access.

The car's own file picker stays as it is: this is a second app. Tested and working on a BYD Destroyer 05 (DiLink 3.0, Android 10).

## What the patch does

| Part | Why |
|---|---|
| Android 10 as the minimum | The original refuses to install below Android 12. |
| Replaces newer Android code | The app calls Android 11 and 12 code directly, which stops it on Android 10. |
| Own storage provider | Android opens its storage only to the system's file picker, so the app would be empty. The patch adds internal storage, Downloads, SD cards and USB drives. |
| Own provider names | The car's file picker already uses the original ones, and Android refuses a second app with them. |
| Fixed colors | Android 10 has no wallpaper colors: Android 12's default ones are used. |

## Limits

- No eject button, and no files from other apps' storage (such as Drive): only system apps can do these.
- On a phone that already has this app as a system app, Android refuses the patched one (different signature).

## Build

`./gradlew :patches:buildAndroid`, or push to `main`: the GitHub workflow builds and publishes the release.

GPLv3. Compatible with Morphe; not made by the Morphe project. See [NOTICE](NOTICE).
