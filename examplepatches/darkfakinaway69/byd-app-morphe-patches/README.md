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

# Google Maps Automotive for BYD Destroyer

[Morphe](https://morphe.software) patches for **Google Maps Automotive** on **BYD head units** (DiLink), made for cars
without Google services. Patches for YouTube Music and Spotify are in [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer).

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

## Install

1. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer`
2. Patch Google Maps Automotive in **expert mode**.
3. Patch settings are in Maps: **Settings → BYD Settings** (just above About & help).

## Patches

| Patch | What it does |
|---|---|
| Navigation voice engine | Speaks directions with the text-to-speech app you choose (such as [SherpaTTS](https://github.com/woheller69/ttsEngine)) instead of Google's. Pick it in BYD Settings → Voice. |
| Saved Home and Work | "Navigate home" / "Navigate to work" goes to your saved Home or Work. |
| Assistant button | Maps' Gemini button opens the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). |
| Live card: Now playing | The song YouTube Music or Spotify is playing, on the map: cover art, controls and scrolling lyrics in **1/3**, **2/3** and **3/3** sizes. Tap to resize, swipe between cards, long-press to show two cards together, pull the side bar to close to an edge tab. The music app needs **Live card: Now playing support** from [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer). Turn it on in BYD Settings → Live cards → the card. |
| Live card: Car info | Battery, fuel, tyre pressure/temperature, gear (P R N D) and combined range in **1/3**, **2/3** and **3/3** sizes, on the same card: swipe sideways or long-press to stack both cards. Needs [BYD Destroyer Services](https://github.com/darkfakinaway69/BYD-Destroyer-Services) 1.1.0 or newer. Turn it on in BYD Settings → Live cards → Car info. |
| BYD vehicle icon | Your vehicle instead of the arrow while navigating: Google's 3D car, truck or SUV, chosen in BYD Settings → Vehicle icon. |
| BYD battery planner | Maps' own electric-car planner with the car's battery and battery size from BYD Destroyer Services. Hybrid: battery on arrival stops at the level the car keeps, no automatic charging stops unless chosen. BYD Settings → EV/Hybrid: Off (at first), EV or Hybrid. Not together with another battery patch. |
| BYD GPS stability | Asks for GPS at the car's real rate, and stops the "Turn on location" screen flashing. |
| BYD navigation voice volume | Maps speaks on the car's navigation volume, not the media volume. |
| Display size | Maps' own display density: smaller text and buttons, more map. |
| MicroG-RE support | Runs Maps without Google Play services, using [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases) **8.0 or newer** (`1.4.5` and older: MicroG 7). Installs next to the stock Maps. **If the map stays empty:** untick Morphe MicroG under **Disable Autostart**, open it once and restart the head unit; if that doesn't help, install the large `microg-<version>.apk`, which works on every head unit. |
| Android 10 support | Runs Maps on Android 10 and 11 head units (DiLink 3). |
| Patch log | **For the developer only: don't select it** unless asked. Adds a "Maps log" icon to record a log. |

**Landscape**

<table>
<tr><th>Now playing (1/3)</th><th>Now playing (2/3)</th><th>Now playing (3/3)</th><th>Split view (1/3 + 2/3)</th></tr>
<tr>
<td><img src=".github/assets/now-playing-third.webp" alt="Live card: Now playing, 1/3 card"></td>
<td><img src=".github/assets/now-playing-two-thirds.webp" alt="Live card: Now playing, 2/3 card"></td>
<td><img src=".github/assets/now-playing-full.webp" alt="Live card: Now playing, 3/3 card"></td>
<td><img src=".github/assets/live-cards-split.webp" alt="Live cards: Now playing (1/3) and Car info (2/3) stacked together"></td>
</tr>
</table>

<table>
<tr><th>Car info (1/3)</th><th>Car info (2/3)</th><th>Car info (3/3)</th><th>Car info settings (BYD Destroyer 05)</th></tr>
<tr>
<td><img src=".github/assets/car-info-third.webp" alt="Live card: Car info, 1/3 card with battery, fuel, gear and range"></td>
<td><img src=".github/assets/car-info-two-thirds.webp" alt="Live card: Car info, 2/3 card with battery, fuel, the car with its tyre pressure, gear and range"></td>
<td><img src=".github/assets/car-info.webp" alt="Live card: Car info, 3/3 card with battery, fuel, car drawing with tyre pressure and lights, gear and range"></td>
<td><img src=".github/assets/car-info-settings.webp" alt="Car info settings: the car's colour, its sunroof and the sections shown"></td>
</tr>
</table>

**Portrait**

<table>
<tr><th>Now playing (1/3)</th><th>Now playing (2/3)</th><th>Both cards</th><th>Car info (1/3)</th><th>Car info (2/3)</th></tr>
<tr>
<td><img src=".github/assets/portrait-now-playing-third-3.webp" alt="Portrait: Now playing, 1/3 card across the screen, the lyrics beside the title (sample text)"></td>
<td><img src=".github/assets/portrait-now-playing-two-thirds-3.webp" alt="Portrait: Now playing, 2/3 card with the song's progress and lyrics (sample text)"></td>
<td><img src=".github/assets/portrait-both-cards-3.webp" alt="Portrait: Now playing and Car info side by side"></td>
<td><img src=".github/assets/portrait-car-info-third-3.webp" alt="Portrait: Car info, 1/3 card with battery, fuel, fuel use, tyre pressure, gear and range"></td>
<td><img src=".github/assets/portrait-car-info-two-thirds-3.webp" alt="Portrait: Car info, 2/3 card with battery, fuel, the car with its tyre pressure, fuel use, gear and range"></td>
</tr>
</table>

How each patch works, its settings and its limits: [docs/DETAILS.md](docs/DETAILS.md).

## App version

| App | Package | Version | Android |
|---|---|---|---|
| Google Maps Automotive | `com.google.android.apps.maps` | **26.11.300005.E** | 12L or newer; 10 and 11 with Android 10 support |

Other versions may work; use this one if something doesn't.

## Related

- YouTube Music and Spotify patches: [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer)
- Files by Google patches: [files-by-google-for-byd-destroyer](https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer)
- [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant)

## License

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE). Navigation voice engine, BYD GPS stability, BYD navigation voice
volume, Display size and parts of Android 10 support are ported from or based on
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches) (GPLv3).
Thanks to fangkampanat for his work. Not affiliated with Morphe, Google or BYD.
