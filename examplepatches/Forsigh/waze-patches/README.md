# 🧩 Forsigh Waze Patches

Morphe patches for **Waze** (`com.waze`).

## ➕ Add to Morphe

**One tap** (open on the phone that runs Morphe Manager):
[**Add to Morphe**](https://morphe.software/add-source?github=Forsigh/waze-patches)

**Manually:** Morphe Manager → patch sources **+** → **Remote** → paste
`https://github.com/Forsigh/waze-patches`

Uninstall the Play Store version of Waze first. The patched build is signed with a different key.
For Android Auto visibility, install with Morphe Manager's **Install as Play Store** option (or
KingInstaller as a fallback).

> **Channels.** `0.30.75` is the current stable bundle - that is what everyone gets by default.
> Pre-release builds cut from the `dev` branch appear in Morphe Manager only when *Pre-release patches*
> is on.

> GPLv3 · Not affiliated with Waze. Targets the Waze versions in the patch list below.
> Thirty rows are **off by default** - *Allow high refresh rate*, *Disable Play Store updates*,
> *Skip sign-in*, *Theme*, *AMOLED Dark Mode For UI*, *Bigger speedometer & limit sign*, *Change Waze icon*,
> *Rename app*, *Launch screen background colour*, *Hide recent destinations*, the four **Android Auto**
> rows, the seven **Experimental** rows, and *Report speed limit* and *Speed-limit sign style*.

## 🎯 Which Waze build

Both builds are listed and neither hides behind a setting. **5.29.0.0 is the newest and comes first;
5.28.4.900 stays for anyone still on it.** A row that only works on one build says so in its name and
is skipped on the other, so nothing is ever applied twice.

Going back from 5.29 to 5.28 needs the app's data cleared first (Android Settings > Apps > Waze >
Storage > Clear data): Waze 5.28 reads one config value as a number where 5.29 stored text, and it
stops on launch with `ClassCastException: String cannot be cast to Long` until that data is gone.
After a clean install 5.28 runs fine with the patches, and the settings panel is reachable.

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v0.30.76](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.76)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;41 patches total
<details open>
<summary>📦 Waze&nbsp;&nbsp;•&nbsp;&nbsp;41 patches</summary>
<br>

**🎯 Supported versions:**

| 5.29.5.0 | 5.29.0.0 | 5.28.4.900 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| **Accept AARE as car host** | Lets AARE and other non-Google hosts show Waze's car screen. |  |
| **Alert distances** | How early alerts sound, plus a speed-bump switch and per-alert distances. On 5.29 they can be changed inside Waze (Settings > Forsigh Patches > Alert distances); the nearest alert gets the banner, except a priority type (police by default), so early alerts do not block each other, and the banner names the other alert; new reports arrive sooner (checked every 30 s instead of 2 min). The options here are the starting values. On 5.28 the options are applied as they are; Standard changes nothing. | • Alert distance level<br>• Speed bump (ramp) warnings<br>• Police<br>• Hazards<br>• Crashes<br>• Traffic jams<br>• Speed cams - streets<br>• Speed cams - highways<br>• Speed cams - freeways<br>• Blocked lanes<br>• Gap between alerts<br>• Speed cameras - all types<br>• Enforcement zones |
| **Allow high refresh rate** | Runs above 60 Hz, up to your screen's limit. | • Target refresh rate (Hz) |
| **Any audio app as a Waze audio partner** | Lets you add any music app to Waze's audio player from inside Waze: an "Add app" tile in the player opens a list of the media apps on your phone. The app only needs a media browser service, like Android Auto. |  |
| **Auto zoom** | Keeps your auto-zoom choice from being reset. | • Auto-zoom mode |
| **Bigger alert pins** | Grows the alert pins on the map, phone and car screen alike, and the Speed cameras map icons with them. | • Pin size |
| **Brief voice guidance** | Shorter spoken directions. |  |
| **Cameras & hazards** | Shows every camera and road hazard, with switches for the extra kinds. | • Average-speed zones<br>• Camera chime below the limit<br>• The other camera types<br>• Crosswalk hazards |
| **Car alerts as notifications** | Shows car alerts as notifications. |  |
| **Car map zoom** | Zooms the map on the car screen. | • Car map zoom |
| **Car trip screen text** | Adds arrival time and time left to the car trip bar. |  |
| **Change Waze icon** | Reaper artwork, the stock ghost in any colour, or your own image (square PNG/JPG/WebP, 432x432 recommended, 192x192 minimum). | • Icon<br>• Ghost background<br>• Custom image |
| **Disable Play Store updates** | Stops the Play Store updating Waze. |  |
| **Enable police & enforcement alerts** | Turns police and enforcement alerts on. |  |
| **Extra map info** | Compass always shown on the phone map and toll price on routes. | • Always show compass<br>• Toll price on route |
| **Forsigh Waze Settings** | Adds a Forsigh Patches entry to Waze's Settings, below Voice & sound, with switches for the patch behaviours that can be changed without re-patching. |  |
| **Hide recent destinations** | Keeps the places you navigated to out of every recent list. Waze still stores them. |  |
| **Instrument cluster support** | Shows the map and alerts on the car's cluster screen. | • Light-commercial-vehicle mode (LCV) |
| **Keep Waze alive** | Stops Waze closing when you leave it. | • Where<br>• Minutes alive |
| **Lane guidance** | Shows lane guidance, including straight-ahead hints. |  |
| **Launch screen background colour** | Colour behind the Waze logo while the app starts. #00000000 makes it transparent. | • Background colour<br>• Custom colour |
| **Live drive sharing** | Adds the hidden share-your-drive link. |  |
| **New alert icons** | Uses Waze's newer alert icons. |  |
| **No duplicate car alerts** | Keeps alerts on the map only, without the car alert card. |  |
| **No usage stats** | Stops Waze building, storing and uploading usage statistics, and turns off its background thread-responsiveness monitors. Driving, reports and alerts are unaffected. |  |
| **Picture-in-picture** | Floats Waze in a 9:16 window every time you leave it. Known issues: touch does not work on the floating window, and the UI does not scale down. |  |
| **Remove ads** | Removes ads. | • Block beacon popups |
| **Remove telemetry** | Stops crash reports, usage analytics and performance data leaving the app. Traffic reporting and alerts keep working. |  |
| **Rename app** | Stock name by default. Type your own to replace what the launcher shows. The package stays com.waze. | • App name |
| **Resume drive prompt** | Stops Waze asking to resume the last trip. | • When Waze offers to resume the last trip |
| **Show FPS counter** | Shows the map's frame rate, phone and Android Auto map, in a small box at the top middle of the phone screen. Switch in Settings > Forsigh Patches. |  |
| **Skip sign-in** | Starts as a guest, straight to the map. |  |
| **Smoother Android Auto map** | Smooths map movement on Android Auto. |  |
| **Speed cameras** | Radarbot's fixed cameras, about a kilometre ahead, as a card on the phone and as an Android Auto alert: type, your speed against the limit, position precision and distance. Cameras Waze does not show itself get a limit-sign icon on the map, phone and car alike. Country databases are fetched at runtime and refreshed weekly; the switch and the units live in Forsigh Patches. |  |
| **Speed limits** | Sign always shown, limit-drop warnings, reporting and sign style. | • Sign always shown<br>• Limit-drop warnings<br>• Report the speed limit<br>• Sign style |
| **Speedometer & limit sign** | Size of the speedometer and limit sign, and keeps them on screen. | • Always show speedometer<br>• Speedometer size<br>• Speed limit sign size |
| **Theme** | Picks the map theme for day and night. | • Day theme<br>• Night theme |
| **Traffic meter** | Shows the traffic meter on the car screen. |  |
| **UI Themes** | Chrome colour themes, picked separately for light and dark mode. Stock leaves each mode untouched. | • Light theme<br>• Dark theme |
| **Unlock driver moods** | Unlocks all moods on the device. | • Keep my mood after a restart |
| **YouTube Music as a Waze audio partner** | Lets Morphe YouTube Music and stock YouTube Music play through Waze's audio player. |  |

</details>

<!-- PATCHES_END -->

## 🛠️ Building locally

- `./gradlew buildAndroid` → the bundle lands in `patches/build/libs/patches-*.mpp`
- Patch that file with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other bundle.

## 📜 License

[GNU General Public License v3.0](LICENSE).

## 🙏 Credits

- **Morphe YouTube Music as a Waze audio partner**: ported from [Loupric/morphe-waze-music-patch](https://github.com/Loupric/morphe-waze-music-patch) (GPLv3), extended here to force Waze's audio-extension switches, so the partner does not depend on Waze's server flags.
- **Unlock driver moods** and the resource refresh: ported from [aaayd/waze-custom-patches](https://github.com/aaayd/waze-custom-patches) (GPLv3).
- **Disable Play Store updates**: adapted from [MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches) (GPLv3).
- **In-app settings panel, audio apps, alert distances, speed cameras and the map camera icons**:
  pull requests by [@Raitofod](https://github.com/Raitofod) ([#30](https://github.com/Forsigh/waze-patches/pull/30),
  [#38](https://github.com/Forsigh/waze-patches/pull/38), [#39](https://github.com/Forsigh/waze-patches/pull/39),
  [#41](https://github.com/Forsigh/waze-patches/pull/41)), ported onto the in-app panel in place of
  their Mod settings page.
- **Speed-limit sign style**, **Report speed limit**, the phone side of **Keep Waze alive**, and the extra keys in **Remove ads**, **Enable police & enforcement alerts** and **Alert distances**: ported from [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches) (GPLv3).

More detail in [CREDITS.md](CREDITS.md).

## Support

Like my work?

<a href="https://buymeacoffee.com/forsigh"><img src="store/buy-me-a-coffee.png" alt="Buy me a coffee" width="200"></a>
