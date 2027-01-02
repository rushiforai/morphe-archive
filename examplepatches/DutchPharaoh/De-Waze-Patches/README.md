# DutchPharaoh Patches

A collection of [Morphe](https://morphe.software) patches by DutchPharaoh, in one source. See below for the supported apps and versions.

## ➕ How to use these patches

Click the button below, or add this repository to Morphe Manager: https://github.com/DutchPharaoh/DutchPharaoh-Patches

<a href="https://morphe.software/add-source?github=DutchPharaoh/DutchPharaoh-Patches&name=DutchPharaoh%20Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Morphe Manager shows each app's patches when you patch that app.

| App | Package | Supported version | APK |
| --- | --- | --- | --- |
| [Gearslip](https://github.com/twinksoftware/Gearslip) | `app.seb3thehacker.gearslip` | `0.5.4-alpha` | official universal APK |
| Google Maps | `com.google.android.apps.maps` | `26.47.00.1022347503` | full APK, arm64-v8a |
| Sofascore | `com.sofascore.results` | `26.11.23` | APKMirror bundle (`.apkm`) |
| Waze | `com.waze` | `5.27.4.900` | APKMirror bundle (`.apkm`) |

A patched APK has a different signature, so it cannot update an official installation.

> These patches used to live in three repositories: `DutchPharaohGearslip`, `SofaScore` and `De-Waze-Patches`.
> If you added one of those as a source, replace it with this one.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v2.5.1](https://github.com/DutchPharaoh/DutchPharaoh-Patches/releases/tag/v2.5.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**19 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Gearslip**](PATCHES.md#gearslip-appseb3thehackergearslip) | 14 | `0.5.4-alpha` | [`app.seb3thehacker.gearslip`](https://play.google.com/store/apps/details?id=app.seb3thehacker.gearslip) |
| 2 | [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 1 | `26.47.00.1022347503` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 3 | [**Sofascore**](PATCHES.md#sofascore-comsofascoreresults) | 2 | `26.11.23` | [`com.sofascore.results`](https://play.google.com/store/apps/details?id=com.sofascore.results) |
| 4 | [**Waze**](PATCHES.md#waze-comwaze) | 2 | `5.27.4.900` | [`com.waze`](https://play.google.com/store/apps/details?id=com.waze) |
<!-- PATCHES_END -->

## 🚗 Gearslip

For Gearslip `0.5.4-alpha`. Gearslip 0.5 does a few things on its own that needed a patch on 0.4: it picks the largest video size up to 1080p, shows the arrival time in the phone's 12- or 24-hour format, and draws the turn arrows itself.

| Patch | What it does |
| --- | --- |
| **Nav bar pin limit** | Lets you pin 5 apps to the car's nav bar instead of 3 (option: 4, 5 or 6). |
| **Waze map buttons** | Keeps Waze's trip bar on the right edge of the map clear. For Waze only, the report button moves to the front of the top row (left of search), the zoom button moves to the bottom right, and the pan button is removed. Dragging the map still works. |
| **Waze hide sound button** | Removes Waze's sound button from the top row. Its place stays free, so the other buttons don't move and the Waze alerts bar can start in the top-right corner. In split screen (music player beside the map) the three-dots button moves one place left for the same reason. |
| **Notifications button** | Adds a bell to the car's nav bar, left of the clock, that opens a screen with only the phone's notifications. It lights up when a notification comes in, until the notifications have been on screen (here or on the dashboard). The dashboard (weather, agenda, notifications) stays as it is. |
| **Quiet chats** (off by default) | Messages from the chats you name (option, separated by commas, such as a WhatsApp group) don't pop up on the car screen. They still go to the notifications list and light the bell. |
| **Audio with a locked phone** | With audio through Gearslip, the car stays silent when the phone is still locked as it connects: Android's audio consent never reaches Gearslip behind the lock screen. Gearslip now shows over the lock screen only for that moment, then steps aside to the lock screen again. |
| **Lanes image** | Shows the lanes image a navigation app sends (as Android Auto does) instead of Gearslip's own drawing of the lane list. Waze puts one placeholder lane, a right arrow, in that list at every turn; the real lanes are only in the image. |
| **No route auto-start** | Removes the 5-second countdown on the Go button of a route preview (alternative routes in Waze), so the route only starts when you tap Go, as in Android Auto. |
| **Sharper video** (off by default) | Gearslip 0.5 sends the car at most 8 Mbit/s, over a cable too, to keep the phone cool. This sends up to 25 Mbit/s over a cable and 15 Mbit/s over Wi-Fi, as Gearslip 0.4 did. Gearslip still lowers it when the phone gets hot. For 60 fps over Wi-Fi, set **Video quality** to **High**. |
| **Directions on the car's dashboard** | Shows the directions on the car's instrument cluster, as Android Auto does: claims the car's navigation focus while an app navigates, and sends the turns and distances in the newer messages (0x8006 / 0x8007) that cars on protocol 1.6+ read, such as Hyundai and Kia. |
| **Waze pinch to zoom** | Pinch to zoom works in Waze, as in Android Auto. Gearslip sends both a scroll and a zoom for every pinch step, and every scroll ends Waze's pinch. For Waze only, Gearslip now sends just the zoom while you pinch. Other apps are unchanged. |
| **Keep music player entries** | For apps that also add a car Settings screen, such as YT Music Morphe, Gearslip shows only that Settings screen in the drawer and drops the music player. This patch drops the Settings screen when the same app also has a music player, so the drawer shows the player. Based on JohninNL's patch of the same name from `nl-morphe-patches`, rewritten for Gearslip. |
| **No autoplay from the car** | Some cars, such as the 2023 Hyundai Kona, press Play themselves shortly after connecting, even with the car's own resume option off. This ignores the car's Play key for the first 30 seconds of a connection, until you touch the screen. Play/pause on the steering wheel keeps working. |
| **Fixed colors** (off by default) | Keeps Gearslip in a fixed blue palette, on the phone and the car screen, instead of the one Material You takes from the phone's wallpaper or style setting. |

## 🌍 Google Maps

| Patch | What it does |
| --- | --- |
| **Globe when zoomed out** | Shows the map as a globe you can turn when you zoom far out, as in Google Earth, with a soft transition to and from the flat map. Satellite view gets a globe of its own, with NASA's Blue Marble pictures, borders, country names and your location; its pictures come along in the app, so it works offline. Closer by, with terrain on, and in Android Auto the map stays flat. Also turns on Google Maps' new map renderer, which the globe needs. |

Good to know: saved places and the route line do not show on the globe, only on the flat map. A tap on the satellite globe reaches the map below it. The pictures make the patched app, and this patches file, about 19 MB larger. How it works: [docs/maps.md](docs/maps.md).

## ⚽ Sofascore

| Patch | What it does |
| --- | --- |
| **Show team logos in full standings** | In *Standings*, the compact view shows the club logo before the team name, but the full view (P, W, D, L, goals, points) and the form view drop it. Sofascore only shows the logo there when the table is at least 580dp wide, which in practice means tablets. This patch shows it in every view. The header row is adjusted the same way, so the columns stay lined up. |
| **Show goal difference in full standings** | Adds the goal difference column (*Diff*) after the goals column in the full view, as in the compact view. Sofascore drops it there for football (it only keeps it for handball, rugby, water polo, basketball and baseball). The column is only shown when the table has goal-difference data; the header row uses the same column list. The values shrink their text (8–12sp) to fit, so the table does not scroll sideways. Column titles are kept on one line, so a title such as *PTS* shrinks a little instead of wrapping to *PT / S*. |

## 🗺️ Waze

| Patch | What it does |
| --- | --- |
| **Favorites on map** | Always shows your favorites as stars with their name on the map, on the phone and in Android Auto, also when you are not navigating. Home and work are left out, because Waze already shows those. |
| **Alerts bar in Android Auto** (experimental) | A vertical bar on the right of the Android Auto map with the reports on your route in the next 10 km (speed cameras, police, accidents, jams, hazards, closures). Your car is at the bottom; the higher an icon, the farther away it is, with the distance to its left (in steps of 100 m). In a section control zone (trajectcontrole) a pill above the speedometer shows the speed limit, your average speed so far (green, orange or red) and the distance left. In Gearslip the bar moves along with the buttons when the music player is docked beside the map (split screen). The bar's position is tuned for one car screen so far. |

The Waze patches rely on obfuscated Waze internals, so every new Waze version needs a check before it is added.

## 🛠️ Building

Building needs a GitHub token with `read:packages` for the Morphe registry; see the
[Morphe patcher setup](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md)
(`gpr.user` and `gpr.key` in `~/.gradle/gradle.properties`, or `GITHUB_ACTOR` and `GITHUB_TOKEN`).
The `Release` workflow builds and publishes a release on every push to `main` or `dev`
using conventional commits (`feat:`, `fix:`); on other branches it only checks that the project builds.

```bash
./gradlew :patches:buildAndroid
```

### Layout

- `patches/src/main/kotlin/app/dutchpharaoh/patches/<app>/<feature>/`: one folder per patch
  (the patch itself plus its fingerprints), per app (`gearslip`, `maps`, `sofascore`, `waze`).
- `patches/src/main/kotlin/app/dutchpharaoh/patches/shared/Constants.kt`: the supported app versions.
- `extensions/extension/src/main/java/app/dutchpharaoh/extension/<app>/`: the Java code the patches call at runtime.
- `docs/`: developer notes on how the [Google Maps](docs/maps.md), [Sofascore](docs/sofascore.md) and [Waze](docs/waze.md) patches work.

## 📜 License

GPLv3, see [LICENSE](LICENSE). Based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template);
see [NOTICE](NOTICE) for the Morphe naming notice.

Satellite globe in Google Maps: pictures by NASA Earth Observatory (Blue Marble), borders and places from [Natural Earth](https://www.naturalearthdata.com/) (public domain).
