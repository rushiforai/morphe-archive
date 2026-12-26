# Patches

> Generated from `patches-list.json` — **v1.2.0** (`main`) · **51 patches** across **3 apps** · back to [README](README.md)

---

## Colgate Connect (com.colgate.hum)

**Supported versions:** `2.27.0`

| Patch | Details |
|---|---|
| **Change package name** | Changes the app package name and ContentProvider authorities so the patched app can be installed side-by-side with the official Colgate Connect app.<br><sub>Options: Package name</sub> |
| **Custom branding** | Changes the app name and/or recolors the red launcher icon to blue.<br><sub>Options: App name, Blue app icon</sub> |
| **Disable app retirement** | Disables the Dec 12, 2026 decommission kill-switch, local data wiper, and App Retirement nag popup. |
| **Local database backup &amp; restore** | Replaces 'Email me my data' in Settings with a local .zip backup &amp; restore picker, and automatically mirrors databases to Android/data/&lt;pkg&gt;/files/backup/. |
| **Offline backend fallback** | Passes API requests through while live servers are available, and seamlessly falls back to local mock responses when offline or after server shutdown. Supports initializing from exported profile data via patch options or Android/data/com.colgate.hum/files/seed.json.<br><sub>Options: Force offline mode, Offline profile email, Offline profile first name, +4 more</sub> |

---

## HotWired (com.hotwired.mec)

**Supported versions:** `1.1.4`

| Patch | Details |
|---|---|
| **Android Auto support** | Adds an Android Auto IoT CarAppService to control paired HotWired heated gear zones (Off, Low, Med, High, Max, and -1/+1 steps) directly from your Android Auto head unit. |
| **Change package name** | Changes the HotWired package name (and optionally app label) so the patched app can be installed side-by-side with the official HotWired app.<br><sub>Options: Package name, App name</sub> |

---

## Waze (com.waze)

**Supported versions:** `5.29.5.0` `experimental 5.30.0.0` `experimental 5.30.4.900`

| Patch | Details |
|---|---|
| **Accept AARE as car host** | Allows non-Google car hosts like AARE to show Waze's car screen. |
| **Alert distances** | Choose how early alerts sound. Also has a speed-bump switch.<br><sub>Options: Alert distance level, Speed bump (ramp) warnings, Police, +10 more</sub> |
| **Allow high refresh rate** | Runs above 60 Hz, up to your screen's limit.<br><sub>Options: Target refresh rate (Hz)</sub> |
| **Any audio app as a Waze audio partner** | Add almost any music app to Waze's audio player from inside Waze. |
| **Auto vehicle type from AARE** | Automatically sets Waze's vehicle type (Private / Motorcycle) based on the head unit connected in AARE. |
| **Auto zoom** | Keeps your auto-zoom choice from being reset.<br><sub>Options: Auto-zoom mode</sub> |
| **Bigger alert pins** | Makes alert pins bigger on the phone, car and map.<br><sub>Options: Pin size</sub> |
| **Brief voice guidance** | Shorter spoken directions. |
| **Cameras &amp; hazards** | Shows every camera and road hazard, with switches for the extra kinds.<br><sub>Options: Average-speed zones, Camera chime below the limit, The other camera types, +1 more</sub> |
| **Car map zoom** | Zooms the map on the car screen.<br><sub>Options: Car map zoom</sub> |
| **Car trip screen text** | Adds arrival time and time left to the car trip bar. |
| **Change Waze icon** | Swap the Waze icon for the Reaper, a recoloured ghost or your own picture.<br><sub>Options: Icon, Ghost background, Custom image</sub> |
| **Change package name** | Changes the Waze package name, ContentProvider authorities, and package-scoped permissions so the patched app can be installed side-by-side with the official Waze app.<br><sub>Options: Package name</sub> |
| **Disable Play Store updates** | Stops the Play Store updating Waze. |
| **Driving assistant** | Extra driving info in one place: cameras, speed limits, weather, police and stops. |
| **Enable police &amp; enforcement alerts** | Turns police and enforcement alerts on. |
| **Extra map info** | Adds switches for the compass and for toll prices on routes.<br><sub>Options: Always show compass, Toll price on route</sub> |
| **Forsigh Waze Settings** | Adds the Forsigh Patches menu to Waze's own Settings. |
| **Hide recent destinations** | Adds a switch to hide recent destinations. Waze still stores them. |
| **Instrument cluster support** | Shows the map and alerts on the car's cluster screen.<br><sub>Options: Light-commercial-vehicle mode (LCV)</sub> |
| **Keep Waze alive** | Adds a switch to keep Waze running in the background.<br><sub>Options: Where, Minutes alive</sub> |
| **Lane guidance** | Shows lane guidance, including straight-ahead hints. |
| **Launch screen background colour** | Changes the background colour behind the Waze logo while it starts.<br><sub>Options: Background colour, Custom colour</sub> |
| **Live drive sharing** | Adds the hidden share-your-drive link. |
| **New alert icons** | Uses Waze's newer alert icons. |
| **No duplicate car alerts** | Keeps alerts on the map only, without the extra car alert card. |
| **No usage stats** | Stops Waze collecting and uploading usage stats. |
| **Picture-in-picture** | Floats Waze in a small window when you leave the app. Touch doesn't work yet. |
| **Remove ads** | Removes ads.<br><sub>Options: Block beacon popups</sub> |
| **Remove telemetry** | Stops crash reports and analytics leaving the app. Traffic and alerts still work. |
| **Rename app** | Changes the app's name in your launcher. The package stays com.waze.<br><sub>Options: App name</sub> |
| **Resume drive prompt** | Adds a switch to hide Waze's offer to resume the last trip.<br><sub>Options: When Waze offers to resume the last trip</sub> |
| **Show FPS counter** | Adds a switch to show the map's frame rate at the top of the screen. |
| **Skip sign-in** | Starts as a guest, straight to the map. |
| **Smoother Android Auto map** | Smooths map movement on Android Auto. |
| **Speed cameras** | Shows fixed speed cameras from Radarbot, on the phone and Android Auto. |
| **Speed limits** | Keeps the limit sign on screen, warns when the limit drops and lets you report it.<br><sub>Options: Sign always shown, Limit-drop warnings, Report the speed limit, +1 more</sub> |
| **Speedometer &amp; limit sign** | Changes the size of the speedometer and limit sign, and keeps them visible.<br><sub>Options: Always show speedometer, Speedometer size, Speed limit sign size</sub> |
| **Stop signs on the map** | Shows OpenStreetMap stop signs on the map, offline. |
| **Theme** | Picks the map theme for day and night.<br><sub>Options: Day theme, Night theme</sub> |
| **Traffic meter** | Shows the traffic meter on the car screen. |
| **UI Themes** | Changes Waze's colours, separately for light and dark mode.<br><sub>Options: Light theme, Dark theme</sub> |
| **Unlock driver moods** | Unlocks all moods on the device.<br><sub>Options: Keep my mood after a restart</sub> |
| **YouTube Music as a Waze audio partner** | Lets Morphe and stock YouTube Music play through Waze's audio player. |

---
