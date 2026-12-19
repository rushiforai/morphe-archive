# Google Maps Automotive for BYD Destroyer

[Morphe](https://morphe.software) patches for **Google Maps Automotive** on **BYD head units** (DiLink), made for cars
without Google services. YouTube Music and Spotify get small patches so Maps can show what they play.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

## Install

1. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer`
2. Patch the app in **expert mode**. If Morphe Manager warns that the patches come from several sources, continue.
3. Patch settings are in Maps: **Settings → BYD Settings** (just above About & help).

## Patches

**Google Maps Automotive**

| Patch | What it does |
|---|---|
| Navigation voice engine | Speaks directions with the text-to-speech app you choose (such as [SherpaTTS](https://github.com/woheller69/ttsEngine)) instead of Google's. Pick it in BYD Settings → Voice. |
| Saved Home and Work | "Navigate home" / "Navigate to work" goes to your saved Home or Work. |
| Assistant button | Maps' Gemini button opens the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). |
| Live card: Now playing | The song YouTube Music or Spotify is playing, on the map: controls and scrolling lyrics (Spotify 9.2.14: Spotify's own lyrics). Turn it on in BYD Settings → Live cards → the card. |
| Live card: Car info | Battery, fuel, combined range, fuel use, distance and more, on the same card: swipe it sideways. Needs [BYD Destroyer Services](https://github.com/darkfakinaway69/BYD-Destroyer-Services) 1.1.0 or newer. Turn it on in BYD Settings → Live cards → Car info. |
| BYD GPS stability | Asks for GPS at the car's real rate, and stops the "Turn on location" screen flashing. |
| BYD navigation voice volume | Maps speaks on the car's navigation volume, not the media volume. |
| Display size | Maps' own display density: smaller text and buttons, more map. |
| MicroG-RE support | Runs Maps without Google Play services, using [MicroG-RE](https://github.com/MorpheApp/MicroG-RE). Installs next to the stock Maps. |
| Android 10 support | Runs Maps on Android 10 and 11 head units (DiLink 3). |
| Patch log | **For the developer only: don't select it** unless asked. Adds a "Maps log" icon to record a log. |

**Spotify 9.2.14** (`com.spotify.music`): its own patches (package name, sign-in, the BYD instrument cluster, player
location) are now in [spotify-for-byd-destroyer](https://github.com/darkfakinaway69/spotify-for-byd-destroyer). Add
both patch sources and patch Spotify with that one's patches plus **Live card: Now playing support** and **Assistant
autoplay** from here.

**YouTube Music and Spotify**

| Patch | What it does |
|---|---|
| Live card: Now playing support | Needed for the Live card: lets the patched Maps connect to the music app's player. |
| Assistant autoplay | Lets the BYD Destroyer Assistant play songs in the background, like Google Assistant. |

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

## App versions

| App | Package | Version | Android |
|---|---|---|---|
| Google Maps Automotive | `com.google.android.apps.maps` | **26.11.300002.E** | 12L or newer; 10 and 11 with Android 10 support |
| YouTube Music | `com.google.android.apps.youtube.music` | **9.35.54** | 8.0 or newer |
| Spotify (with [spotify-for-byd-destroyer](https://github.com/darkfakinaway69/spotify-for-byd-destroyer)) | `com.spotify.music` | **9.2.14.22** (APKM) | 7.0 or newer |

Other versions may work; use these if something doesn't.

## Note

1. Spotify patches are untested. I am having issues with Spotify in my head unit.

## Related

- Files by Google patches: [files-by-google-for-byd-destroyer](https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer)
- [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant)

## License

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE). Navigation voice engine, BYD GPS stability, BYD navigation voice
volume, Display size and parts of Android 10 support are ported from or based on
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches) (GPLv3).
Thanks to fangkampanat for his work. Not affiliated with Morphe, Google or BYD.
