# 🧩 Forsigh Waze Patches

Patches for Waze (`com.waze`), built for Morphe Manager. You get a settings panel inside Waze, map themes, speed cameras, the Driving assistant, Android Auto changes and a bunch of smaller fixes.

## ➕ Add to Morphe

If you're reading this on the phone that has Morphe Manager, tap [Add to Morphe](https://morphe.software/add-source?github=Forsigh/waze-patches) and it will add the source.

Or add it by hand: open Morphe Manager, go to patch sources, tap **+**, pick **Remote** and paste:

`https://github.com/Forsigh/waze-patches`

You need Morphe Manager 2.11.0 or newer. The bundle is built with Morphe patcher 2.9.0.

Uninstall the Play Store copy of Waze first. The patched build is signed with a different key. On Android Auto, Waze sometimes refuses to show up; installing with Morphe Manager's **Install as Play Store** option handles that, and KingInstaller works too.

`0.30.79` is the current stable build. `0.30.80-dev.6` is the current pre-release on the `dev` branch; it only shows up if you turn on *Pre-release patches* in Morphe Manager. Waze 5.29.5.0 is the stable target. Waze 5.30.0.0 is experimental: turn on *Experimental app versions* for the source to see it.

The current pre-release, [0.30.80-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.6), has 48 patches and adds Average speed zone bar on phone and Android Auto, No Google Assistant and No AI reporting (switches in Forsigh Patches under Privacy, restart to apply; classic voice search and manual reports still work), and Speed cameras everywhere. It also brings PR [#65](https://github.com/Forsigh/waze-patches/pull/65) from Raitofod: the one-tap fuel planner on the map, E85, background camera alerts while navigating, a 30-minute Keep Waze alive default on the phone, and safer convoys with directional arrows for members. Convoy codes changed in #65, so everyone in a convoy needs this build together. The table below is the pre-release list; [stable 0.30.79](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.79) on main has 42.

This is GPLv3 and not affiliated with Waze. 25 of the 48 patches start switched off; that's deliberate. Turn on what you actually use. The list below shows what defaults to on.

## 🎯 Which Waze build

Waze 5.29.5.0 is the stable target. Waze 5.30.0.0 is experimental and sits behind *Experimental app versions*. A patch that only works on one of them is skipped on the other.

## 🩹 Patches

<!-- PATCHES_START EXPANDED -->
> **[v0.30.80-dev.6](https://github.com/Forsigh/waze-patches/releases/tag/v0.30.80-dev.6)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;48 patches total
<details open>
<summary>📦 Waze&nbsp;&nbsp;•&nbsp;&nbsp;48 patches</summary>
<br>

**🎯 Supported versions:**

| 5.29.5.0 | 🧪&nbsp;5.30.0.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| **Accept AARE as car host** | Allows non-Google car hosts like AARE to show Waze's car screen. |  |
| **Alert distances** | Choose how early alerts sound. Also has a speed-bump switch. | • Alert distance level<br>• Speed bump (ramp) warnings<br>• Police<br>• Hazards<br>• Crashes<br>• Traffic jams<br>• Speed cams - streets<br>• Speed cams - highways<br>• Speed cams - freeways<br>• Blocked lanes<br>• Gap between alerts<br>• Speed cameras - all types<br>• Enforcement zones |
| **Allow high refresh rate** | Runs above 60 Hz, up to your screen's limit. | • Target refresh rate (Hz) |
| **Any audio app as a Waze audio partner** | Add almost any music app to Waze's audio player from inside Waze. |  |
| **Auto zoom** | Keeps your auto-zoom choice from being reset. | • Auto-zoom mode |
| **Average speed zone bar** | Shows live average speed, limit and a progress bar inside average-speed zones, on the phone map and in Android Auto's bottom pill. Switch in Forsigh Patches -> Driving (starts off, live). | • Speed tolerance (%)<br>• Minimum tolerance (km/h)<br>• Android Auto bottom pill bar |
| **Bigger alert pins** | Makes alert pins bigger on the phone, car and map. | • Pin size |
| **Brief voice guidance** | Shorter spoken directions. |  |
| **Cameras & hazards** | Shows every camera and road hazard, with switches for the extra kinds. | • Average-speed zones<br>• Camera chime below the limit<br>• The other camera types<br>• Crosswalk hazards |
| **Car map zoom** | Zooms the map on the car screen. | • Car map zoom |
| **Car trip screen text** | Adds arrival time and time left to the car trip bar. |  |
| **Change Waze icon** | Swap the Waze icon for the Reaper, a recoloured ghost or your own picture. | • Icon<br>• Ghost background<br>• Custom image |
| **Disable Play Store updates** | Stops the Play Store updating Waze. |  |
| **Driving assistant** | Extra driving info in one place: cameras, speed limits, weather, police and stops. |  |
| **Enable police & enforcement alerts** | Turns police and enforcement alerts on. |  |
| **Extra map info** | Adds switches for the compass and for toll prices on routes. | • Always show compass<br>• Toll price on route |
| **Forsigh Waze Settings** | Adds the Forsigh Patches menu to Waze's own Settings. |  |
| **🧪 Google Maps traffic** | Shows Google Maps live traffic on Waze's map (Waze 5.30, experimental). |  |
| **Hide car info button** | Hides the blue Car info button on the car map. |  |
| **Hide recent destinations** | Adds a switch to hide recent destinations. Waze still stores them. |  |
| **Instrument cluster support** | Shows the map and alerts on the car's cluster screen. | • Light-commercial-vehicle mode (LCV) |
| **Keep Waze alive** | Adds a switch to keep Waze running in the background. | • Where<br>• Minutes alive |
| **Lane guidance** | Shows lane guidance, including straight-ahead hints. |  |
| **Launch screen background colour** | Changes the background colour behind the Waze logo while it starts. | • Background colour<br>• Custom colour |
| **Live drive sharing** | Adds the hidden share-your-drive link. |  |
| **New alert icons** | Uses Waze's newer alert icons. |  |
| **No AI reporting** | Turns off Waze's Talk to report voice reporting, its tips, onboarding and activation dialog on phone and car; manual reports still work. Switch in Forsigh Patches (starts off, restart to apply). |  |
| **No Google Assistant** | Turns off Waze's Google Assistant link and opt-in prompts and hides the Assistant mic on the map; classic voice search still works. Switch in Forsigh Patches (starts off, restart to apply). |  |
| **No duplicate car alerts** | Keeps alerts on the map only, without the extra car alert card. |  |
| **No usage stats** | Stops Waze collecting and uploading usage stats. |  |
| **Picture-in-picture** | Floats Waze in a small window when you leave the app. Touch doesn't work yet. |  |
| **Remove ads** | Removes ads. | • Block beacon popups |
| **Remove telemetry** | Stops crash reports and analytics leaving the app. Traffic and alerts still work. |  |
| **Rename app** | Changes the app's name in your launcher. The package stays com.waze. | • App name |
| **Resume drive prompt** | Adds a switch to hide Waze's offer to resume the last trip. | • When Waze offers to resume the last trip |
| **Show FPS counter** | Adds a switch to show the map's frame rate at the top of the screen. |  |
| **Skip sign-in** | Starts as a guest, straight to the map. |  |
| **Smoother Android Auto map** | Smooths map movement on Android Auto. |  |
| **Speed cameras** | Shows fixed speed cameras from Radarbot, on the phone and Android Auto. |  |
| **Speed cameras everywhere** | Turns on Waze's danger-zone layer and extra camera alert flags and runs our Speed cameras feed for exact camera pins and alerts where Waze only sends zones. Switch in Forsigh Patches (starts off; check local law). |  |
| **Speed limits** | Keeps the limit sign on screen, warns when the limit drops and lets you report it. | • Sign always shown<br>• Limit-drop warnings<br>• Report the speed limit<br>• Sign style |
| **Speedometer & limit sign** | Changes the size of the speedometer and limit sign, and keeps them visible. | • Always show speedometer<br>• Speedometer size<br>• Speed limit sign size |
| **Stop signs on the map** | Shows OpenStreetMap stop signs on the map, offline. |  |
| **Theme** | Picks the map theme for day and night. | • Day theme<br>• Night theme |
| **Traffic meter** | Shows the traffic meter on the car screen. |  |
| **UI Themes** | Changes Waze's colours, separately for light and dark mode. | • Light theme<br>• Dark theme |
| **Unlock driver moods** | Unlocks all moods on the device. | • Keep my mood after a restart |
| **YouTube Music as a Waze audio partner** | Lets Morphe and stock YouTube Music play through Waze's audio player. |  |

🧪 next to a patch name = only runs on an experimental Waze version. 🧪 in Supported versions = that Waze version is experimental (turn on Experimental app versions for the source).

</details>
<!-- PATCHES_END -->

## 🛠️ Building locally

Run `./gradlew buildAndroid` and the bundle lands in `patches/build/libs/patches-*.mpp`. Patch it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other bundle. You'll need JDK 21.

## 📜 License

[GNU General Public License v3.0](LICENSE).

## 🙏 Credits

Most of these patches started from someone else's work:

- The **YouTube Music audio partner** patch comes from [Loupric/morphe-waze-music-patch](https://github.com/Loupric/morphe-waze-music-patch) (GPLv3). I extended it so it forces Waze's audio-extension switches rather than waiting on Waze's server flags.
- **Unlock driver moods** and the resource refresh come from [aaayd/waze-custom-patches](https://github.com/aaayd/waze-custom-patches) (GPLv3).
- **Disable Play Store updates** was adapted from [MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches) (GPLv3).
- The in-app settings panel, audio apps, alert distances, speed cameras, map camera icons, Driving assistant, readably sized Picture-in-picture, road-feedback radar alerts, police controls and streamed stop-sign fetch come from pull requests by [@Raitofod](https://github.com/Raitofod) ([#30](https://github.com/Forsigh/waze-patches/pull/30), [#38](https://github.com/Forsigh/waze-patches/pull/38), [#39](https://github.com/Forsigh/waze-patches/pull/39), [#41](https://github.com/Forsigh/waze-patches/pull/41), [#50](https://github.com/Forsigh/waze-patches/pull/50), [#60](https://github.com/Forsigh/waze-patches/pull/60), [#63](https://github.com/Forsigh/waze-patches/pull/63), [#65](https://github.com/Forsigh/waze-patches/pull/65)). I moved them onto the in-app panel instead of their separate Mod settings page.
- The speed-limit sign style, report speed limit, phone side of Keep Waze alive, and extra keys in Remove ads, police alerts and Alert distances come from [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches) (GPLv3). The hook ideas, key names and AA pill seam behind **No Google Assistant**, **No AI reporting**, **Average speed zone bar** and **Speed cameras everywhere** were also cross-checked against their v2.10.6 (GPLv3); those four rows are our own code, switches and layout, and all four appear in **Forsigh Patches**.
- The Google Maps traffic overlay comes from [ShindouAris/morphe-patches](https://github.com/ShindouAris/morphe-patches) (GPLv3).

More detail in [CREDITS.md](CREDITS.md).

## Support

Like my work?

<a href="https://buymeacoffee.com/forsigh"><img src="store/buy-me-a-coffee.png" alt="Buy me a coffee" width="200"></a>
