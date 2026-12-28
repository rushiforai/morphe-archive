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

# Files by Google for BYD Destroyer

[Morphe](https://morphe.software) patches for **Files by Google** on **BYD head units** (DiLink, Android 10), made for
cars without Google services.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

## Install

1. Install [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases) **8.0 or newer** and open it once. It installs next to MicroG 7 and copies its accounts.
2. Download **Files by Google 1.13458.1032388827.0-release** (arm64-v8a, nodpi)
   [from APKMirror](https://www.apkmirror.com/apk/google-inc/files-go/files-by-google-1-13458-1032388827-0-release-release/files-by-google-1-13458-1032388827-0-release-5-android-apk-download/).
3. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer`
4. Patch Files by Google with **MicroG-RE support**, **USB drives** and **Install apps**, plus any optional patch you want.
5. Patch settings are in Files: **Settings → BYD Settings** (just above About).

## Patches

| Patch | What it does |
|---|---|
| MicroG-RE support | Runs Files without Google Play services, using Morphe MicroG 8.0 or newer (`1.1.4` and older: MicroG 7). Replaces the original app (uninstall it first if Android refuses). |
| USB drives | Files only shows USB drives on Android 12 and newer: this makes them show on the head unit's Android 10, under **USB storage**, so you can install APKs and copy files from them. Files opens the drive directly where the head unit lets apps read it, and otherwise asks once for access to it. To eject, use the car's settings or unplug it. |
| Install apps | Fixes installing APKs from Files, which stopped with "Canceling…" right after Install was pressed. |
| Disable Recents | Optional. Removes the Recents row from the Browse screen (and from the Two panes folder pane). |
| Disable Quick Share | Optional. Removes Quick Share: the Receive button on the home screen and the Quick Share entries in the folders' menus. |
| Disable Safe folder | Optional. Removes Safe folder from Browse, Settings and the menus. Files already in it stay there: move them out first. |
| Display size | Makes Files' text and buttons larger or smaller, for Files only: **Settings → BYD Settings → Display size**. |
| Two panes | Files only shows its wide-screen layout (home beside a folder) on Android 12L and newer: this brings it to Android 12 and older. Categories, Internal storage and Other storage open in the folder pane. Folders on the right or the left, or off: **Settings → BYD Settings → Two panes**. |
| Patch log | **For the developer only: don't select it** unless asked. Adds a "Files log" icon to record a log. |

How each patch works and its limits: [docs/DETAILS.md](docs/DETAILS.md).

## App version

| App | Package | Version | Android |
|---|---|---|---|
| Files by Google | `com.google.android.apps.nbu.files` | **1.13458.1032388827.0-release** (arm64-v8a, nodpi) | 10 or newer |

Only this version is supported: Morphe Manager offers no other.

## Patch log

Only when the developer asks for a log: open the **Files log** icon, turn on **Recording**, reopen Files and do what
goes wrong, then open the icon again to **View**, **Save** or **Share** the log. Turn it off when done.

## Related

- Google Maps Automotive, YouTube Music and Spotify patches: [google-maps-automotive-for-byd-destroyer](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer)
- [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant)

## License

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE). Not affiliated with Morphe, Google or BYD.
