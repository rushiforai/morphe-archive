# Google Maps Automotive for MicroG-RE on BYD cars

Google Maps Automotive on a BYD DiLink 3 head unit (Android 10) with [MicroG-RE 7.3.0](https://github.com/MorpheApp/MicroG-RE/releases/tag/7.3.0). The patched app, **Maps**, installs alongside phone Google Maps. This repository publishes `.mpp` bundles only; bring your own original APK.

[BYD Files](https://tryy.cc/byd), PIN: 344993

![The patched Maps on a BYD Dolphin during guidance: the car's speed (0 km/h) and battery (15%) at the top left, and the arrival in 44 min (41 km, 16:51) with 4% battery](docs/byd-24017.webp)

## Features

### Screen

- **Display size**: Fits the car layout to split screen.
- **Language**: English or Thai for this app, whatever the head unit's language.
- **Driver side**: Puts Maps' cards on the driver's side.
- **Day/night colors**: Auto (headlights) uses night colors only while the low beam is on, since BYD keeps the head unit in night mode. Auto (time) uses night colors between two times you set, 18:00 to 06:00 by default. System uses the head unit's own day/night mode, for cars that switch it with the car's setting.
- **3D buildings** in the map layer menu.
- **Home and Work** replace the third and fourth icons under the search box (shopping and cafes on the Dolphin). A charging or gas station icon in either place stays. Tap Home or Work to start the route to the place saved in your Google account.
- **Search card starts collapsed**, off by default (choose it in Morphe Desktop): The search card opens with only the search box showing. Tap its arrow to see the rest. Contributed by a BYD Seal owner.
- **Floating window**: During guidance, when the camera, another app or Home covers Maps, a small window at the bottom right shows the next turn, the map and the arrival time. Tap it to open Maps. Drag it to move it, or drag its top-left corner to resize it. On BYD it shows only in D (S and M count as D), so it never covers the rear camera. After P, R or N it comes back once the car has been in D for 30 seconds. It needs "Display over other apps". The Floating window row in Maps' Settings opens that page, turns the window on or off, keeps it off Home and sets its size and opacity.
- **Cluster map**: If Maps also draws a map on the instrument cluster, it gets the same colors and map layers (satellite, 3D buildings) as the main map. One BYD Seal owner checked this; the Dolphin's cluster doesn't show Maps.

### BYD battery (EV)

- Battery on arrival from the car's own reading (read-only).
- **Battery icon**: The battery on arrival and at chargers shows as a number inside a horizontal battery, green, yellow or red by level. The map also shows the car's speed and battery. To go back to Maps' own icon or hide the speed and battery, open **Battery icon** in Maps' Settings.
- Choose the battery to arrive with at charging stops, and see the battery health.
- **Battery on the phone**, on by default: Maps sends the battery percentage to your Google account every 2 minutes while it runs and again when the percentage drops, and this car's energy model (capacity, weight, consumption, charging curves and the outside temperature, without the battery level) when it starts and every 2 hours. Google Maps on a phone signed in to the same account can then show this car's battery and the battery on arrival. A switch in the BYD battery dialog turns it off. In tests, the phone's battery on arrival was within 1% of the car's.
- On cars with BYD's energy table, Maps plans with that table adjusted for your car from the A/C draw and guided routes.
- If your car uses much more or less than BYD's table, guided routes can adjust the model from 0.6 to 2 times the table, once the speed records agree.
- Above 90% each percent of a BYD battery holds more energy. Maps' battery percentages, now and on arrival, follow the dashboard there, so a trip that starts above 90% doesn't show an arrival a few points low.
- The dialog's km per 1% comes from the percents you drove.
- **BYD's trip log**: Maps reads the car's own trip log, so a new install starts from the car's real consumption. If the car already trusts Maps (after "Do it now"), this happens by itself. Otherwise tap **Allow** on the card in the BYD battery dialog, then on Android's prompt.
- **Export records** copies the drive records to `Android/data/app.morphe.android.apps.maps.automotive/files/Documents/morphe-drive-records`.

### More

- **Send to car** from phone Google Maps on the same Google account, with a status check. If a launcher shows Maps in a frame, a sent trip opens in that frame. Contributed by a BYD Seal owner.
- **BYD navigation volume** for spoken directions.
- **BYD GPS interval**: During guidance on DiLink 3, Maps asks for GPS every 500 ms instead of every 100 ms. The car delivers a fix every 500 ms either way.
- **BYD motion sensors**: On cars with the same sensors as the Dolphin, Maps gets the car's gyro, accelerometer and speed to place the arrow between GPS fixes. Tested on a Dolphin only. Based on a BYD Seal owner's contribution.
- **Navigation speech**: When Google's online voice has no prompt ready, Maps uses the head unit's text-to-speech voice, so you still hear street names. Contributed by a BYD Atto 3 owner.
- **Updates**: A daily check for a new release, on by default. It sends only the patches version. Maps from the ready-made APK in BYD Files can install the next release after you confirm.
- **Report Maps** icon for problem reports, and a safe mode.

Display size, Language, Driver side, Day/night colors, Floating window, BYD battery, Battery icon, Send to car, MicroG-RE reminder and Updates are in Maps' Settings. All patches except Android 9 (API 28) and Search card starts collapsed are on by default; only that set is tested.

## Tested

Tested on a BYD Dolphin (DiLink 3.0, Android 10) with MicroG-RE 7.3.0.

- Other BYD models, DiLink 5 and Android 11 or newer are untested.
- BYD battery starts on for every BYD on DiLink 3 that has BYD's energy tables. If the car's own data is too far from its table, it starts off and the dialog says why. On DiLink 5 it starts off.
- Plug-in hybrids are not supported.

## Requirements

- [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) 2.2.0 or newer, with Java 21
- The original **Google Maps (Android Automotive) 26.10.120003.E** APK (version code `1068833413`), for example from APKMirror. Other versions are untested.
- An ARM64 BYD head unit with Android 10 or newer, 4 KiB memory pages and wireless ADB on

## Install

### 1. MicroG-RE on the head unit

1. Install `microg-7.3.0-icon-arm64-v8a.apk` from [MicroG-RE 7.3.0](https://github.com/MorpheApp/MicroG-RE/releases/tag/7.3.0). If another MicroG is installed, uninstall it first.
2. Turn OFF **MicroG RE** in BYD's **Disable Autostart**.
3. Open MicroG-RE and sign in.
4. For Send to car, turn on **Cloud messaging** and keep **Device registration** on.
5. For voice guidance, install [Google TTS for MicroG-RE](https://github.com/fangkampanat/google-tts-microg) and download your voices.

### 2. Patch in Morphe Desktop

1. Add this repository as a **Remote** source and turn off other sources for Google Maps:

   ```text
   https://github.com/fangkampanat/google-maps-automotive-patches
   ```

2. Turn on **Settings › Advanced › Expert mode**.
3. Drop the original APK onto **Drop APK here** and click **Continue**.
4. Optional: To rename the app, set **App name** under **Configure options** of "Google Maps Automotive for MicroG-RE".
5. Click **Patch**. Leave **Continue on error** off, and don't patch in a synced folder such as Google Drive.

### 3. Maps on the head unit

1. Install the result and start **Maps**. Allow every permission Android asks for.
2. When Maps shows "MicroG-RE needs a setting", tap **Do it now**, tick "Always allow" on Android's prompt and tap **Allow**. Without it, MicroG-RE stops sending your location to Maps on DiLink 3.
3. For Send to car, turn OFF **Maps** in BYD's **Disable Autostart**. BYD turns it back on after each install or update.

## Reporting problems

1. Open the red **Report Maps** icon and tap **Send**. If the app hangs on a grey screen, send the report before you restart the head unit.
2. Tap **QR code to talk** and scan it with your phone. On that page you can add details and read the developer's reply. You get no notification, so open the page again later.

Only the latest release can send reports. The release before it can still send them for 3 days.

Reports leave out your location, e-mail, VIN and push tokens, and are deleted after 14 days. If no report can be sent, attach the crash file from `/sdcard/Documents/Morphe/` to an [issue](https://github.com/fangkampanat/google-maps-automotive-patches/issues).

**Safe mode**: After two crashes within 10 minutes, the app starts with its extra features off. Turn them back on one at a time in Report Maps to find the one that crashes.

## Patches list

<!-- PATCHES_START -->
[v0.2.1](https://github.com/fangkampanat/google-maps-automotive-patches/releases/tag/v0.2.1) · 14 patches

Eligible versions: Any version.

| Patch | Description | Options |
| --- | --- | --- |
| 3D buildings | Adds Maps' own 3D buildings to the map layers. Google hides them in this app. The cluster map shows them only when you turn them on. |  |
| Android 9 (API 28) | Test builds for Android 9 head units (issue #11): lets the app install and start on Android 9. Tested on one Android 9 head unit; BYD head units do not need it. |  |
| BYD GPS interval | On BYD DiLink 3 (Android 10), asks for GPS every 500 ms instead of every 100 ms during guidance. The car delivers a fix every 500 ms either way. |  |
| BYD battery (EV) | Feeds the BYD battery into Maps' EV routing (battery on arrival, chargers). On by default on DiLink 3 cars with BYD's energy tables, unless the car's own data is too far from the table; off on DiLink 5. A Settings row turns it on or off and sets the battery to arrive with at charging stops and at the destination. By default Maps also sends the battery percentage and this car's energy model to your Google account, so Google Maps on your phone can show the battery; a switch there turns that off. |  |
| BYD location flicker fix | Holds back BYD's brief location off/on flips for up to 3 s, so Maps does not flash its location lockout. |  |
| BYD motion sensors | On BYD DiLink 3 cars with the Dolphin's motion sensors, Maps' dead reckoning between GPS fixes uses the car's gyroscope and accelerometer, and with BYD battery on, the car's speed. Tested on a Dolphin only. |  |
| BYD navigation volume | Plays Maps' spoken directions on BYD's navigation volume instead of the media volume. |  |
| Battery icon | Shows the battery on arrival and at chargers as a horizontal battery with the percentage inside, green, yellow or red by level, where Maps shows the percentage beside its battery icon (guidance card, stops, search results). On BYD the map also shows the car's speed and battery. A Battery icon row in Settings switches back to Maps' icon or turns the speed and battery off. |  |
| Floating Maps window | Shows the next turn, the map and the arrival time in a small window at the bottom right during guidance, when the camera, another app or Home covers Maps. Tap the window to open Maps; drag it to move it, or drag its top-left corner to resize it. On BYD it shows only in D; after P, R or N it comes back after 30 s in D. It needs "Display over other apps"; its Settings row opens that page, turns the window on or off, keeps it off Home and sets its size and opacity. |  |
| Google Maps Automotive for MicroG-RE | Runs Google Maps for Android Automotive on Android 10 with MicroG-RE 7.3.0, named "Maps" unless the App name option says otherwise. Adds display size, language, driver side and day/night color settings, a problem report, an update check and a safe mode. The cluster map uses the main map's colors and satellite layer. | • App name |
| Home and Work shortcuts | Turns the third and fourth icons under the search box into Home and Work, but keeps a charging or gas station icon there. Tap Home or Work to start the route to the place saved in your Google account. |  |
| Navigation speech | Lets Maps use the head unit's text-to-speech voice for spoken directions when Google's online voice has none ready, so you hear street names instead of short canned prompts. |  |
| Search card starts collapsed | The home screen's search card opens collapsed to the search box; the chevron expands it. |  |
| Send to car | Lets phone Maps send a trip to the head unit through MicroG-RE (push routes, the notification service identity and maps.app.goo.gl links). A sent trip opens on the display Maps is on, so Maps stays in a launcher's map frame. Adds a Send to car row in Settings: a status check and the car's name in phone Maps (default "Vehicle 1"). |  |

<!-- PATCHES_END -->

## Credits and license

Built on [Morphe](https://github.com/MorpheApp) and [MicroG-RE](https://github.com/MorpheApp/MicroG-RE). The project is unofficial and not endorsed by Google, BYD or Morphe. Source code is licensed under [GPL-3.0](LICENSE); preserve [NOTICE](NOTICE). Build instructions: [docs/build-setup.md](docs/build-setup.md).
