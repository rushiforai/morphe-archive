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

# Youtube Music & Spotify for BYD Destroyer

[Morphe](https://morphe.software) patches for **Spotify** on **BYD head units** (DiLink), and the patches
**YouTube Music** needs for the instrument cluster, home screen widgets, Maps' Live card and the BYD Destroyer
Assistant.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

## Install

1. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer`
2. Get Spotify **9.2.14.22** as an APKM or YouTube Music **9.35.54** as an APK from APKMirror.
3. Patch it with the patches below. Everything is chosen in the patches' options. YouTube Music can be patched with
   Morphe's own YouTube Music patches at the same time.
4. **Live card: Now playing support** needs Maps patched with **Live card: Now playing** from
   [google-maps-automotive-for-byd-destroyer](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer).

## Patches

**Spotify**

| Patch | What it does |
|---|---|
| Package name | Renames Spotify so it installs next to another one (such as the car's own): `com.spotify.music.morphe` by default, as Morphe's Clone app. Use this or Clone app, not both. |
| Sign-in on head units | **Experimental.** Turns off sign-in steps that can't work on a head unit without Google Play services or in a patched Spotify: reCAPTCHA, Credential Manager, passkeys and saved sign-ins. |
| Song on the BYD instrument cluster | Shows the song, play / pause and its progress on the BYD instrument cluster. |
| Music widgets | Adds 11 home screen widgets: players, covers, lyrics, up next, quick picks and a dashboard. They fit any size, day and night, and BYD Destroyer Launcher's colours. |
| Player location | Puts the player and its side panel on the left (default, for left-hand-drive cars) or the right. |
| Assistant autoplay | Lets the BYD Destroyer Assistant play songs in the background, with no Spotify screen. |
| Live card: Now playing support | Shows Spotify's song and lyrics on Maps' Live card. |

**YouTube Music (use with Morphe patches)**

| Patch | What it does |
|---|---|
| Assistant autoplay | Lets the BYD Destroyer Assistant play songs in the background, with no YouTube Music screen, and plays the top result of its "play from search" requests. |
| Song on the BYD instrument cluster | Shows the song, play / pause and its progress on the BYD instrument cluster. |
| Music widgets | Adds 11 home screen widgets: players, covers, lyrics, up next, quick picks and a dashboard. They fit any size, day and night, and BYD Destroyer Launcher's colours. |
| Live card: Now playing support | Shows YouTube Music's song and lyrics (from Morphe's Third-party lyrics, when selected) on Maps' Live card. |

How each patch works: [docs/DETAILS.md](docs/DETAILS.md).

## App versions

| App | Package | Version | Android |
|---|---|---|---|
| Spotify | `com.spotify.music` | **9.2.14.22** (APKM) | 7.0 or newer |
| YouTube Music | `com.google.android.apps.youtube.music` | **9.35.54** | 8.0 or newer |

## Notes

1. Signing in and playing worked in a car with these patches (Clone app instead of Package name).
2. To update, patch again with the same package name: it installs over the old one and you stay signed in.

## Thanks

- [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher) by AR-D-R (MIT): the left-hand player
  and the instrument cluster relay's player part.
- [Morphe](https://github.com/MorpheApp/morphe-patches): Package name is its Clone app for Spotify.

## License

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE). The code ported from BYD Multi Patcher keeps its MIT notice (in
NOTICE), and Package name keeps Morphe's notice in its file.
