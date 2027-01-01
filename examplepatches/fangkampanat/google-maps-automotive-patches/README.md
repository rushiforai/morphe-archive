# Google Maps Automotive for MicroG on BYD cars

Google Maps Automotive on a BYD DiLink 3 head unit (Android 10) with [Morphe MicroG 8.0.1](https://github.com/MorpheApp/MicroG-RE/releases/tag/8.0.1). The patched app, **Maps**, installs alongside phone Google Maps. This repository publishes `.mpp` bundles only; bring your own original APK.

[BYD Files](https://tryy.cc/byd), PIN: 344993

![The patched Maps on a BYD Dolphin during guidance: a 3D Dolphin instead of the arrow, the car's speed (38 km/h) and battery (46%) at the bottom left, and the arrival in 13 min (6.8 km, 14:32) with 46% battery](docs/byd-141940.webp)

## Features

### Screen

- **Display size**: Makes everything in Maps smaller or larger with − and +, for example to fit split screen.
- **Language**: English, Thai or Spanish for this app, whatever the head unit's language.
- **Driver side**: Puts Maps' cards on the driver's side.
- **Day/night colors**: By headlights, by time (18:00 to 06:00 by default) or the head unit's own mode.
- **3D buildings** in the map layer menu.
- **Speed limits**: Maps' speed limit sign also shows without guidance, where Google's map data has a limit (few on Thai roads so far).
- **Home and Work** replace the third and fourth icons under the search box. Tap one to start the route to the place saved in your Google account.
- **Search card starts collapsed**, off by default (choose it in Morphe Desktop): The search card opens with only the search box.
- **Vehicle icon**: A 3D car on the map instead of the arrow: a BYD Dolphin, Atto 3, Seal or Sealion 7, or Google's car, SUV or truck. The one you choose is downloaded once (up to 0.3 MB): BYD cars from this project's server, the others from Google. The arrow is the default.
- **Your zoom stays**: When you come back to Maps from another app or the car's camera, the map keeps the zoom you set, until you tap the recenter button or start guidance.
- **Floating window**: During guidance, when the camera, another app or Home covers Maps, a small window shows the next turn, the map and the arrival time. On BYD it shows only in D, and after P, R or N only once the car has been in D for 30 seconds, so it never covers the rear camera. After you start guidance, keep Maps open for about 10 seconds, or about 30 while driving, so the window can get ready. It needs "Display over other apps", which the Floating window row in Maps' Settings opens. If the window doesn't show on Android 12 or newer, turn on "Use picture-in-picture" in that row.
- **Cluster map**: If Maps also draws a map on the instrument cluster, it uses the main map's colors and layers.
- **Music card**, off by default: The song that plays, with its cover and buttons, in one of three corners of the map, when Maps is full screen or in a launcher's frame. When you turn it on in Settings, tap **Do it now** to let Maps see what plays. After you start the car, the card's play button starts the music app you choose, or the one that played last.
- **HUD and instrument cluster**, off by default: During guidance, the next turn on the head-up display, and BYD's turn card or Google's map on the instrument cluster. Its row in Settings shows only on BYD cars that let apps do this. Made for the Sealion 7, where the HUD, the turn card and both maps on the cluster work.

### BYD battery (EV)

- Battery on arrival from the car's own reading (read-only), with BYD's energy table adjusted to your car from guided routes.
- On cars with BYD's energy table, **Range by speed** estimates how far you can go at 80, 90, 100, 110 and 120 km/h (50 to 70 mph when Maps shows miles) before the battery is down to the level you choose. An asterisk marks estimates from BYD's model when there's too little trip data at that speed.
- **Battery icon**: The battery on arrival and at chargers shows as a number inside a battery, colored by level, and the map shows the car's speed and battery.
- **Charging stations**: Choose your charging networks under EV payment filters in Maps' Settings. A station's page also shows the networks it takes and how to find the charger. All of this shows only where Google has the data.
- Choose the battery to arrive with at charging stops, choose whether Maps adds charging stops, and see the battery health.
- Charging times from your car's own fast-charging power: learned from DC charges with Maps open, or picked in the battery dialog.
- **Battery on the phone**, on by default: Maps sends the battery percentage and this car's energy model (capacity, weight, consumption, charging curves, outside temperature) to your Google account, so Google Maps on your phone can show the battery. A switch in the BYD battery dialog turns it off.
- **Plug-in hybrids** on DiLink 3 get the battery and fuel level only, on the map and in the BYD battery dialog. Maps can't calculate the battery on arrival for a car that also uses fuel.
- **BYD's trip log**: Maps reads the car's trip log, so a new install starts from the car's real consumption. Without "Do it now", tap **Allow** on the card in the BYD battery dialog, then on Android's prompt.

### More

- **Send to car** from phone Google Maps on the same Google account, with a status check. Navigation to a place you send starts by itself after 10 seconds; the Send to car row in Settings turns that off.
- **BYD navigation volume** for spoken directions. If they're too loud even at the car's lowest volume, turn them down with − and + in the **Voice volume** row.
- **BYD motion sensors**: On cars with the Dolphin's, the Seal's or the Sealion 7's sensors, Maps uses the car's gyro, accelerometer and speed to place the arrow between GPS fixes.
- **Even map motion**: Maps shows its map frames at even intervals, so the map moves with fewer small jerks.
- **Position and arrow**: The arrow is steadier while you drive, stop and go through tunnels. On Android 10, GPS keeps working while another app covers Maps during guidance. Each is a switch in one Settings row.
- **Stuck position fix**: Maps starts from the car's GPS position, not from the place where it was last parked. If the arrow still stays far from the car while you're parked, Maps works out its position again after about 10 seconds.
- **Google account**: Choose which Morphe MicroG account Maps uses.
- **Traffic delay and trip bar**, off by default (turn each part on in Settings): "(+N min)" after the travel time shows the delay from traffic, and a bar in the trip box or beside the map shows the trip. Slow stretches and long waits are orange or red on the bar and on the route line.
- **Navigation speech**: When Google's online voice has no prompt ready, Maps uses the head unit's voice, so you still hear street names.
- **Updates**: A daily check for a new release, on by default. It sends only the patches version. Maps from the ready-made APK in BYD Files can install the next release after you confirm.
- **Report Maps** icon for problem reports, and a safe mode.

Most features have a row in Maps' Settings. All patches except Search card starts collapsed are on by default; only that set is tested.

## Tested

Tested on a BYD Dolphin (DiLink 3.0, Android 10) with Morphe MicroG 8.0.1.

- Other BYD models, DiLink 5 and Android 11 or newer are untested, except the HUD and instrument cluster on the Sealion 7.
- BYD battery starts on for every BYD on DiLink 3 that has BYD's energy tables. If the car's own data is too far from its table, or the car refuses the battery readings, it starts off and the dialog says why. On DiLink 5 it starts off.
- Plug-in hybrids are untested.

## Requirements

- [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) 2.2.0 or newer, with Java 21
- The original **Google Maps (Android Automotive) 26.11.300005.E** APK (version code `1068917791`), for example from APKMirror. Other versions can't be patched.
- An ARM64 BYD head unit with Android 10 or newer, 4 KiB memory pages and wireless ADB on. For Android 9, use the last [0.2.x release](https://github.com/fangkampanat/google-maps-automotive-patches/releases) with Maps 26.10.120003.E and [MicroG-RE 7.6.0](https://github.com/MorpheApp/MicroG-RE/releases/tag/7.6.0).

## Install

### 1. Morphe MicroG on the head unit

1. Install `microg-8.0.1-icon-arm64-v8a.apk` from [Morphe MicroG 8.0.1](https://github.com/MorpheApp/MicroG-RE/releases/tag/8.0.1). If you have MicroG-RE 7, don't uninstall it first.
2. Turn OFF **Morphe MicroG** in BYD's **Disable Autostart**.
3. Open Morphe MicroG. If you had MicroG-RE 7, it copies your account; otherwise sign in.
4. For Send to car, turn on **Cloud messaging** and keep **Device registration** on.
5. For voice guidance, install [Google TTS for MicroG](https://github.com/fangkampanat/google-tts-microg) and download your voices.

### 2. Patch in Morphe Desktop

1. Add this repository as a **Remote** source and turn off other sources for Google Maps:

   ```text
   https://github.com/fangkampanat/google-maps-automotive-patches
   ```

2. Turn on **Settings › Advanced › Expert mode**.
3. Drop the original APK onto **Drop APK here** and click **Continue**.
4. Optional: To rename the app, set **App name** under **Configure options** of "Google Maps Automotive for MicroG".
5. Click **Patch**. Leave **Continue on error** off, and don't patch in a synced folder such as Google Drive.

### 3. Maps on the head unit

1. Install the result and start **Maps**. Allow every permission Android asks for.
2. When Maps shows "Morphe MicroG needs a setting", tap **Do it now**, tick "Always allow" on Android's prompt and tap **Allow**. Without it, Morphe MicroG stops sending your location to Maps on DiLink 3.
3. For Send to car while Maps is closed, turn OFF **Maps** in BYD's **Disable Autostart**. BYD turns it back on after each install or update.

## Reporting problems

1. Open the red **Report Maps** icon and tap **Send**. If the app hangs on a grey screen, send the report before you restart the head unit.
2. Tap **QR code to talk** and scan it with your phone. On that page you can add details and read the developer's reply. You get no notification, so open the page again later.

Only the latest release can send reports. The release before it can still send them for 3 days.

Reports leave out your location, e-mail, VIN and push tokens, and are deleted after 14 days. If no report can be sent, attach the crash file from `/sdcard/Documents/Morphe/` to an [issue](https://github.com/fangkampanat/google-maps-automotive-patches/issues).

**Safe mode**: After two crashes within 10 minutes, the app starts with its extra features off. Turn them back on one at a time in Report Maps to find the one that crashes.

## Patches list

<!-- PATCHES_START -->
[v0.3.3](https://github.com/fangkampanat/google-maps-automotive-patches/releases/tag/v0.3.3) · 28 patches

Eligible versions: 26.11.300005.E.

| Patch | Description | Options |
| --- | --- | --- |
| 3D buildings | Adds Maps' own 3D buildings to the map layers. Google hides them in this app. The cluster map shows them only when you turn them on. |  |
| BYD GPS interval | On BYD DiLink 3 (Android 10), asks for GPS every 500 ms instead of every 100 ms. The car delivers a fix every 500 ms either way. |  |
| BYD battery (EV) | Feeds the BYD battery into Maps' EV routing (battery on arrival, chargers). On by default on DiLink 3 cars with BYD's energy tables, unless the car's own data is too far from the table; off on DiLink 5. A plug-in hybrid on DiLink 3 gets its battery and fuel level only, as Maps can't calculate the battery on arrival for a car that also uses fuel. A Settings row turns it on or off and sets the battery to arrive with at charging stops and at the destination, whether Maps adds charging stops by itself, and the car's fastest DC charging for the charging times (Auto learns it from the car's DC charges). By default Maps also sends the battery percentage and this car's energy model to your Google account, so Google Maps on your phone can show the battery; a switch there turns that off. |  |
| BYD location flicker fix | Holds back BYD's brief location off/on flips for up to 3 s, so Maps does not flash its location lockout. |  |
| BYD motion sensors | On BYD cars with the Dolphin's, the Seal's or the Sealion 7's motion sensors, Maps' dead reckoning between GPS fixes uses the car's gyroscope, accelerometer and speed (on DiLink 3 the speed needs BYD battery on). Tested on a Dolphin, a Seal and a Sealion 7. |  |
| BYD navigation volume | Plays Maps' spoken directions on BYD's navigation volume instead of the media volume. The Voice volume row in Settings makes them quieter than the lowest volume of the car. |  |
| Battery icon | Shows the battery on arrival and at chargers as a horizontal battery with the percentage inside, green, yellow or red by level, where Maps shows the percentage beside its battery icon (guidance card, stops, search results). On BYD the map also shows the car's speed and battery, and a plug-in hybrid's fuel level, in a bottom corner. A Battery icon row in Settings switches back to Maps' icon, moves the speed and battery to the top or turns them off. |  |
| Charging networks and station details | Turns on parts of Maps that Google keeps off on some cars: choosing your charging networks (EV payment filters in Settings), the networks a station takes, and how to find the charger, with photos. Each shows only where Google has the data. |  |
| Even map motion | Shows the map's frames at even intervals, so the map and the floating window move with fewer small jerks. A frame may come up to 0.03 s later. |  |
| Floating Maps window | Shows the next turn, the map and the arrival time in a small window at the bottom right during guidance, when the camera, another app or Home covers Maps. Tap the window to open Maps; drag it to move it, or drag its top-left corner to resize it. On BYD it shows only in D; after P, R or N it comes back after 30 s in D. It needs "Display over other apps"; its Settings row opens that page, turns the window on or off, keeps it off Home and sets its size and opacity. |  |
| Google Maps Automotive for MicroG | Runs Google Maps for Android Automotive on Android 10 with Morphe MicroG 8.0.1, named "Maps" unless the App name option says otherwise. Adds display size, language, driver side and day/night color settings, a problem report, an update check and a safe mode. The cluster map uses the main map's colors and satellite layer. | • App name |
| Google account switch | Choose which Morphe MicroG account Maps uses, in a Google account row in Settings. Another app signed with your key, or adb, can switch it with the broadcast app.morphe.mapsautomotive.SWITCH_ACCOUNT or app.morphe.android.apps.maps.automotive.SWITCH_ACCOUNT sent to Maps' package. |  |
| HUD and instrument cluster | For BYD cars with a head-up display or an instrument cluster that takes navigation from apps (known from a Sealion 7, where the HUD, the turn card and both maps on the cluster work). During guidance: the next turn on the HUD, and BYD's turn card or Google's map on the cluster. Off by default: choose in the HUD and instrument cluster row in Settings, which other cars do not show. |  |
| Home and Work shortcuts | Turns the third and fourth icons under the search box into Home and Work, but keeps a charging or gas station icon there. Tap Home or Work to start the route to the place saved in your Google account. |  |
| Location in the background | On Android 10, keeps Maps' GPS working while another app covers Maps during guidance or with Maps in a launcher's frame, with a notification. A switch in the Position and arrow row in Settings. |  |
| Music card | Shows the song that plays in one of three corners of the map while Maps is full screen or in a launcher's frame: its cover, name and artist, with previous, play or pause, and next. After the car starts, its play button starts the music app you choose, or the one that played last. Works with music apps as they are. Off by default: turn it on in the Music card row in Settings, which asks for Android's permission. |  |
| Navigation speech | Lets Maps use the head unit's text-to-speech voice for spoken directions when Google's online voice has none ready, so you hear street names instead of short canned prompts. |  |
| Position priority | Starts Maps' position and guidance threads at a higher CPU priority, so the arrow doesn't fall behind while another app keeps the head unit busy. A switch in the Position and arrow row in Settings. |  |
| Search card starts collapsed | The home screen's search card opens collapsed to the search box; the chevron expands it. |  |
| Send to car | Lets phone Maps send a trip to the head unit through Morphe MicroG (push routes, the notification service identity and maps.app.goo.gl links). A sent trip opens on the display Maps is on, so Maps stays in a launcher's map frame, and navigation starts by itself 10 seconds later. Adds a Send to car row in Settings: a status check, the car's name in phone Maps (default "Vehicle 1") and the switch for that start. |  |
| Smooth arrow | Stops the arrow from jumping back while driving or stopping: it aims at where the car is now, not where a late position put it. A switch in the Position and arrow row in Settings. |  |
| Speed limits | Shows Maps' own speed limit sign also without guidance, on every road where Google's map data has a limit. Google turns it on for this app only in some countries. |  |
| Stuck position fix | Keeps Maps from starting at an old place: with a good GPS fix it leaves out the position it saved when the car last stopped. If the arrow still stays more than 200 m from GPS while the car is parked, Maps works out its position again. |  |
| Traffic delay and trip bar | While navigating, shows "(+N min)" after the travel time when traffic adds to it, and a trip progress bar in the trip box or beside the map. Slow stretches and long waits are orange or red on the bar and on the route line. Off by default: turn each part on in the Traffic delay and trip bar row in Settings. Tested on a Dolphin and a Seal. |  |
| Tunnel arrow | In tunnels, keeps the arrow normal (no grey arrow, no "Searching for GPS") for up to 3 minutes while Maps gets the car's speed from BYD motion sensors. A switch in the Position and arrow row in Settings. |  |
| Tunnel rhythm | Without GPS (tunnels), Maps places the arrow about every second instead of every 1.5-2 s. A switch in the Position and arrow row in Settings. |  |
| Vehicle icon | Adds a Vehicle icon row to Settings: a BYD car, or Google's 3D car, SUV or truck, on the map instead of the arrow. The arrow stays until you choose one, and whenever Maps can't show the icon. |  |
| Zoom buttons | Hides the + and - buttons beside the map and moves the arrival time card to the edge, so more of the map shows. The Zoom buttons row in Settings brings the buttons back or leaves the card where it was. The zoom you set also stays when you come back to Maps, until you tap the recenter button or start guidance. |  |

<!-- PATCHES_END -->

## Credits and license

Built on [Morphe](https://github.com/MorpheApp) and [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE). The project is unofficial and not endorsed by Google, BYD or Morphe. Source code is licensed under [GPL-3.0](LICENSE); preserve [NOTICE](NOTICE). Build instructions: [docs/build-setup.md](docs/build-setup.md).

Many features came from BYD owners' pull requests (Seal, Atto 3 and Yuan Up).

Base pull requests on the `dev` branch, which has the changes since the last release. `main` is the latest release.
