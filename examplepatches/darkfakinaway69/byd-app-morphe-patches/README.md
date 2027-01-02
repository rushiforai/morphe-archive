# Google Maps for BYD Destroyer

[Morphe](https://morphe.software) patches for Google Maps Automotive on BYD head units without Google services.

Car info live cards only work on a BYD Destroyer 05 (DiLink 3.0, Android 10). I'd like to support other cars too: if you try it on yours, [open an issue](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer/issues/new) and tell me how it went.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

**Landscape**

<table>
<tr><th>Now playing (1/3)</th><th>Now playing (2/3)</th><th>Split view (1/3 + 2/3)</th></tr>
<tr>
<td><img src=".github/assets/now-playing-third-2.webp" alt="Live card: Now playing, 1/3 card"></td>
<td><img src=".github/assets/now-playing-two-thirds-2.webp" alt="Live card: Now playing, 2/3 card"></td>
<td><img src=".github/assets/live-cards-split-3.webp" alt="Live cards: Now playing (1/3) and Car info (2/3) stacked together"></td>
</tr>
</table>

<table>
<tr><th>Car info (1/3)</th><th>Car info (2/3)</th><th>Car info (3/3)</th><th>Car info settings</th></tr>
<tr>
<td><img src=".github/assets/car-info-third-3.webp" alt="Live card: Car info, 1/3 card with battery, fuel, gear and range"></td>
<td><img src=".github/assets/car-info-two-thirds-3.webp" alt="Live card: Car info, 2/3 card with battery, fuel, the car with its tyre pressure, gear and range"></td>
<td><img src=".github/assets/car-info-3.webp" alt="Live card: Car info, 3/3 card with battery, fuel, car drawing with tyre pressure and lights, gear and range"></td>
<td><img src=".github/assets/car-info-settings.webp" alt="Car info settings: car preview (model, colour and sunroof follow BYD Destroyer Services)"></td>
</tr>
</table>

**Portrait**

<table>
<tr><th>Now playing (1/3)</th><th>Now playing (2/3)</th><th>Both cards</th><th>Car info (1/3)</th><th>Car info (2/3)</th></tr>
<tr>
<td><img src=".github/assets/portrait-now-playing-third-4.webp" alt="Portrait: Now playing, 1/3 card at the bottom of the map, with the line being sung (sample text)"></td>
<td><img src=".github/assets/portrait-now-playing-two-thirds-4.webp" alt="Portrait: Now playing, 2/3 card with the song's progress and lyrics (sample text)"></td>
<td><img src=".github/assets/portrait-both-cards-5.webp" alt="Portrait: Now playing and Car info side by side"></td>
<td><img src=".github/assets/portrait-car-info-third-5.webp" alt="Portrait: Car info, 1/3 card with battery, fuel, fuel use, tyre pressure, gear and range"></td>
<td><img src=".github/assets/portrait-car-info-two-thirds-5.webp" alt="Portrait: Car info, 2/3 card with battery, fuel, the car with its tyre pressure, fuel use, gear and range"></td>
</tr>
</table>

*Sample values shown.*

The patches follow the car's language: English, Español, Русский, 简体中文, Português (Brasil), ไทย and Bahasa Indonesia.

## Patches

| Patch | What it does |
|---|---|
| Live card: Now playing | Your song, controls and lyrics on the map, from any music app. Spotify lyrics need the [Spotify patch](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer). |
| Live card: Car info | Battery, fuel, tyres, gear and range on the map. Needs [BYD Destroyer Services](https://github.com/darkfakinaway69/BYD-Destroyer-Services). |
| BYD battery planner | Battery and fuel on arrival, for full EVs and hybrids. Needs [BYD Destroyer Services](https://github.com/darkfakinaway69/BYD-Destroyer-Services). |
| Navigation voice engine | Speaks directions with the voice app you choose, such as [Google TTS Morphe](https://github.com/darkfakinaway69/google-tts-for-byd-destroyer) (preferred) or [BYD Destroyer Voice](https://github.com/darkfakinaway69/BYD-Destroyer-Voice). |
| BYD navigation voice volume | Uses the car's navigation volume. |
| BYD GPS stability | Steadier GPS, and no flashing "Turn on location" screen. |
| Saved Home and Work | "Navigate home" and "Navigate to work" go to your saved places. Needed for [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). |
| Assistant button | Opens [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). |
| Display size | Smaller text and buttons, more map. |
| Faster Maps | Less work for the processor, and Maps opens faster. |
| MicroG-RE support | Runs without Google Play services. |
| Android 10 support | Runs on Android 10 and 11. |
| Patch log | A log to share when something goes wrong. It records nothing until you turn it on. |

**How accurate is it?** On test drives with my BYD Destroyer 05, a hybrid, the battery and fuel estimates on arrival in Google Maps have been very accurate so far. They still need testing on more trips and other cars, so please [tell me how close they are on yours](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer/issues/new).

## Install

1. Install [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases) **8.0 or newer**. On BYD, untick Morphe MicroG under **Disable Autostart**. Do this again after every MicroG update.
2. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer`
3. Patch Google Maps Automotive in **expert mode** and install it.
4. Turn on what you want in Maps: **Settings → BYD Settings**. **Now playing** works as it is with patched music apps. For the radio and unpatched ones, tap **Allow ADB access** on its page.

**Empty map?** Check that Morphe MicroG is still unticked under **Disable Autostart**, open it once and restart the head unit. If that doesn't help, install the large `microg-<version>.apk`.

## App version

| App | Package | Version | Android |
|---|---|---|---|
| Google Maps Automotive | `com.google.android.apps.maps` | **26.11.300005.E** | 12L or newer; 10 and 11 with Android 10 support |

## Credits

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE).

Not affiliated with Morphe, Google or BYD. More apps and patches: [darkfakinaway69](https://github.com/darkfakinaway69).
