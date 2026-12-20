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
| Live card: Now playing | The song YouTube Music or Spotify is playing, on the map: controls and scrolling lyrics. The music app needs **Live card: Now playing support** from [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer). Turn it on in BYD Settings → Live cards → the card. |
| Live card: Car info | Battery, fuel, gear, combined range, fuel use, distance and more, on the same card: swipe it sideways. Needs [BYD Destroyer Services](https://github.com/darkfakinaway69/BYD-Destroyer-Services) 1.1.0 or newer. Turn it on in BYD Settings → Live cards → Car info. |
| BYD battery planner | Maps' own electric-car planner with the car's battery and battery size from BYD Destroyer Services. Hybrid: battery on arrival stops at the level the car keeps, no automatic charging stops unless chosen. BYD Settings → Battery: Off (at first), EV or Hybrid. Not together with another battery patch. |
| BYD GPS stability | Asks for GPS at the car's real rate, and stops the "Turn on location" screen flashing. |
| BYD navigation voice volume | Maps speaks on the car's navigation volume, not the media volume. |
| Display size | Maps' own display density: smaller text and buttons, more map. |
| MicroG-RE support | Runs Maps without Google Play services, using [MicroG-RE](https://github.com/MorpheApp/MicroG-RE). Installs next to the stock Maps. |
| Android 10 support | Runs Maps on Android 10 and 11 head units (DiLink 3). |
| Patch log | **For the developer only: don't select it** unless asked. Adds a "Maps log" icon to record a log. |

<table>
<tr><th>Small</th><th>Large: Backdrop</th><th>Large: Cover</th></tr>
<tr>
<td><img src=".github/assets/now-playing-small.webp" alt="Live card: Now playing, small card"></td>
<td><img src=".github/assets/now-playing-backdrop-lyrics.webp" alt="Live card: Now playing, Backdrop layout with lyrics"></td>
<td><img src=".github/assets/now-playing-cover-lyrics.webp" alt="Live card: Now playing, Cover layout with lyrics"></td>
</tr>
</table>

<table>
<tr><th>Car info</th><th>Car info, scrolled</th><th>Car info settings (BYD Destroyer 05)</th></tr>
<tr>
<td><img src=".github/assets/car-info.webp" alt="Live card: Car info, with battery, fuel, combined range, tyre pressure and temperature, and fuel use"></td>
<td><img src=".github/assets/car-info-scrolled.webp" alt="Live card: Car info, scrolled to distance, doors and windows, with a door open on the drawing"></td>
<td><img src=".github/assets/car-info-settings.webp" alt="Car info settings: the car's colour, its sunroof and the sections shown"></td>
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
