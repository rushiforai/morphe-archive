# Pamogug

**English** | [中文](README.zh-TW.md)

Pamogug is an Android app that patches Google Maps right on your phone. The patched Maps can navigate by motorcycle or by car on Android Auto, and both the phone and the car screen show alerts for Taiwan's speed cameras, average-speed zones and technology enforcement.

Patching, signing and installing all happen on the phone. You need neither a computer nor root. The patched Maps is installed separately, so you can keep using the original Google Maps.

![An average-speed zone on the car screen: the road changes colour, and the lower right shows the remaining distance, limit, average speed and speed](docs/images/car-zone.webp)

<sub>Screen of a simulated Android Auto car display. The trip and the speed are simulated. Map display and map data © Google</sub>

Formerly **Maps-AA-AnyMode-Morphe**, renamed Pamogug as of 27 December 2026.

- With v2 you do not install Morphe Manager or KingInstaller separately. You patch and install right in Pamogug.
- For now, the alerts for speed cameras, average-speed zones and technology enforcement only have data for Taiwan.

**[Download Pamogug v2.1.0](https://github.com/shuili1013/Pamogug/releases)** · [Installation](#installation) · [Known limits](#known-limits)

The old version [v1.0.3](https://github.com/shuili1013/Pamogug/releases/tag/v1.0.3) is for Google Maps 26.44, is patched with Morphe Manager, and does not have the speed and enforcement alerts of v2. Its description and source code are kept in [archive/v1.0.3](archive/v1.0.3/README.md).

Unless noted otherwise, everything below is about v2.

> **Before you use it**
> - Pamogug is an independent project. It is not affiliated with Google and not endorsed by Google.
> - This project does not provide any Google APK. Download the APKM of the supported Google Maps version yourself from APKMirror.
> - The position, direction and speed limit of an enforcement point may be wrong. The signs, markings, signals and speed limits on the road decide.
> - Some features are still experimental. Earlier test versions were used on real roads; the new features of v2.1.0 were mainly tested with simulated drives on an emulator. Try it while parked before you ride or drive, see [What has been tested](#what-has-been-tested). This software comes without any warranty.

## Features

### Navigation on Android Auto

- Keeps Google Maps' own map display and turn cards on the car screen.
- Motorcycle navigation uses motorcycle routes, and car navigation uses car routes. Maps no longer refuses to show on the car screen because of the travel mode.
- The patched Maps is installed separately from the original Google Maps, so you can keep both.

### Ordinary and large motorcycles

- Ordinary motorcycle: uses Google's motorcycle routes.
- Large motorcycle (experimental): uses car routes instead, and avoids the freeways and the sections of Provincial Highways 65, 74, 76, 78, 82 and 88 and of the Dazhong Road viaduct in Kaohsiung that are announced as closed to large motorcycles. Where a route uses one of them, a pass-through point or another route leads round it, and a notification says how much time and distance that changes. It does not know every closed road, so read [Known limits](#known-limits) first.

### Driving alerts

Alerts are off by default. Turn them on in Pamogug's settings.

- **Speed cameras**: the map marks fixed speed cameras. About 30 seconds before you pass one, a card appears and a tone plays.
- **Average-speed zones**: inside a zone you see your average speed and the remaining distance. The route in the zone is teal by day and bright green at night. The start is labelled "Zone start", and a chequered flag marks the end.
- **Technology enforcement**: alerts you about 20 seconds before places that enforce running a red light, not yielding to pedestrians, illegal lane changes and similar.
- The round badge above the speedometer shows the distance to the next enforcement point. Below it are the speed limit and your speed. The lower half of the speedometer turns red when you are over the limit.
- There are different tones for approaching an enforcement point, entering a zone, passing a speed camera or leaving a zone, and speeding. You can listen to them on the settings page.
- **Voice**: choose tones, voice or both. The voice says the distance, the speed limit and your speed. A tone is used when the voice cannot be.
- **Elevated roads**: while your route runs on an elevated road, there are no alerts for the enforcement points on the street below.

| Zone start | In a zone | Speed camera | Enforcement |
|---|---|---|---|
| <img src="docs/images/phone-zone-start.webp" width="180" alt="Start of a zone"> | <img src="docs/images/phone-zone-average.webp" width="180" alt="Average speed in a zone"> | <img src="docs/images/phone-camera.webp" width="180" alt="Speed camera card"> | <img src="docs/images/phone-enforcement.webp" width="180" alt="Technology enforcement card"> |

<sub>Screenshots from a real Galaxy S25. The position and the speed are simulated; nobody really rode or drove like this. Map display and map data © Google</sub>

![A technology enforcement alert on the car screen](docs/images/car-enforcement.webp)

<sub>Screen of a simulated Android Auto car display. Map display and map data © Google</sub>

### Cruise mode

Alerts without a destination. Off by default, and set separately for the phone and for Android Auto.

- **Android Auto**: the map shows the enforcement points nearby. Near one, a card appears at the upper left and the alert plays.
- **Phone**: the points nearby appear as soon as you open Google Maps. With "Phone alerts" on as well, you also get a sound and a notification near a point. This only works while the map is on the screen.
- Without a route, there are alerts for both levels where an elevated road runs above a street. They say whether the point is on the elevated road or on the street.

### Reporting enforcement points

- On the enforcement map in the app or on the [website](https://pamogug.shuili.dev/map.html), you can report points that are missing, removed or wrong, with photos if you like.
- With "Reports while driving" on, you can also report a missing point from Google Maps' own report menu while navigating. After you pass a point, Maps may also ask whether it is still there.
- The maintainer reviews every report. Only approved ones are added to the data, marked "Reported by users".

### Maps links

- When you share a Google Maps link in another app, choose "Open in Maps" to open it in the patched Maps. `maps.app.goo.gl` short links work too.
- For links to open in the patched Maps with just a tap, one more setup step is needed, see [Frequently asked questions](#frequently-asked-questions).

### The Pamogug app

- After you choose an APKM, checks whether the file is complete, whether it is Google Maps, and whether its signature and version are right.
- Patches, signs and installs on the phone, and checks whether the install source meets the requirements of Android Auto.
- Can download and install MicroG, which is used to sign in to a Google account.
- Has a map of the speed cameras, technology enforcement and average-speed zones nearby.
- After an update of Pamogug, reminds you to patch Maps again if it still has the patches of the old version.
- Backs up and imports the signing key.

## System requirements

| Item | Notes |
|---|---|
| Phone | Android 12L (API 32) or later, 64-bit ARM (arm64-v8a). Tested on a Samsung Galaxy S25 (Android 16) with simulated drives |
| Google Maps | **Only `26.49.01.1032234246` is supported**. Download the full APKM file yourself from APKMirror |
| MicroG | Used to sign in to a Google account. The official MicroG-RE 8 can be downloaded in Pamogug (about 47 MB) |
| Android Auto | The full version must be installed on the phone, not only the empty factory stub. The install source rule was checked against version 18.3 |
| Free space | At least 2 GB is recommended |

## Installation

You can download v2 directly from [GitHub Releases](https://github.com/shuili1013/Pamogug/releases). To compile it yourself, see [Building from source](#building-from-source).

For the first installation, follow the first five steps below in order. The sixth is optional. Do this while parked.

### 1. Install Pamogug

1. Download `Pamogug-[version].apk` of v2 from [Releases](https://github.com/shuili1013/Pamogug/releases).
2. Open the APK and install it. If Android asks you to allow your browser or file manager to install unknown apps, turn the permission on as shown and try again.

Google Play Protect may say that it has not seen this app before and recommend a scan. Tap **Scan app**, then **Install** after the scan.

If you have installed v2.0.2 or earlier, read [Upgrading from an older version](#upgrading-from-an-older-version) first, so that you do not lose your Maps data.

### 2. Install MicroG

1. Open Pamogug. In the **MicroG** block on the home page, tap **Download and install (about 47 MB)**.
2. If "Permission to install" appears, tap **Open settings**, allow Pamogug to install apps, and come back.
3. When you see "MicroG is installed", tap **Open MicroG settings**, sign in to your Google account and allow the permissions it needs.

If the phone already has an older MicroG (version 7 or earlier, including the 7.3.0 that Pamogug installed until 2.0.3), you can keep using it, and the home page does not show the download block. To change to the official MicroG 8, open **MicroG** on the **Check** page:

1. Tap **Download the official MicroG 8**. It is installed beside the old one and does not affect your present sign-in.
2. Sign in to your Google account in the official one and allow the permissions it needs.
3. Tap **Remove the old MicroG**, and Maps uses the official one. The accounts and settings in the old MicroG are deleted; if other modified apps such as YouTube sign in through it, they are signed out too.

A Maps patched with a Pamogug before 2.0.0 does not know MicroG 8 and has to be patched again first.

### 3. Patch and install Maps

1. Tap **Install** on the home page.
2. Tap **Download from APKMirror** and download the full APKM of Google Maps `26.49.01.1032234246`. Do not download only the base APK in it.
3. Return to Pamogug, tap **Choose APKM file** and choose the file you just downloaded.
4. Make sure that all four checks pass: "Is Google Maps", "Signed by Google", "Supported version", "Complete and right for this phone".
5. Tap **Start patching**. Android may ask for the notification permission, which is used to show the progress. Patching also works without it.
6. When you see "Patched and ready to install", tap **Install**, then confirm on Android's install screen.
7. Look at the result after installing. If it says **Android Auto accepts the install source**, you can connect the car. If it says **Maps may be missing in the car**, see [Frequently asked questions](#frequently-asked-questions).

| Patching | Patched |
|---|---|
| <img src="docs/images/app-progress-en.webp" width="280" alt="Pamogug while patching"> | <img src="docs/images/app-done-en.webp" width="280" alt="Pamogug after patching"> |

<sub>Screens on an Android emulator</sub>

### 4. Allow location and turn on the alerts

1. Open the patched Google Maps and allow **precise location**.
2. Return to Pamogug and tap **Settings**.
3. Under **Motorcycle**, choose **Ordinary motorcycle** or **Large motorcycle**. This only affects motorcycle navigation, not car navigation.
4. Under **Alerts**, turn on **Speed cameras** and **Technology enforcement**. Both are off by default.

### 5. Connect the car

1. Reconnect the phone to the car screen.
2. Open the patched Google Maps on the car screen. If the list shows two Google Maps, make sure you open the patched one.
3. Try a navigation once while parked. Make sure that the map, turn cards and tones work.
4. Before you leave, make sure that the car screen shows the right kind of route, motorcycle or car.

### 6. Open links in the patched Maps with a tap (optional)

Without this, a Google Maps link usually opens in the browser or in the original Maps. It is set once, with adb on a computer or with Shizuku on the phone:

**With a computer (adb)**

1. Download Google's [SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools) to the computer and unpack them. They contain `adb`.
2. On the phone, turn on **USB debugging** in the developer options, connect it to the computer, and allow this computer to debug it.
3. Open a terminal in the unpacked folder and run the line below. **Copy the command for the computer** on the **Check** page of Pamogug gives the same line. In PowerShell on Windows, write `.\adb` instead of `adb` at the start.

```
adb shell pm set-app-links --package org.ungoogled.android.apps.maps.microg STATE_APPROVED www.google.com google.com goo.gl maps.app.goo.gl
```

4. Return to the **Check** page. When `maps.app.goo.gl` and `www.google.com/maps` both show OK, it is done. You can turn USB debugging off again.

**With Shizuku (no computer)**

Install and start [Shizuku](https://shizuku.rikka.app/), then tap **Set with Shizuku** on the **Check** page. This way has not been tested on a real phone yet.

Updating Maps keeps the setting. After uninstalling Maps and installing it again, set it once more. Old addresses that start with `maps.google.com` are not covered; use Share → "Open in Maps" for them.

After installing, remember to [back up the signing key](#updating). If you lose the key later, you may not be able to update Maps in place, only to uninstall it and install it again.

## Upgrading from an older version

### From v2.0.3

1. Download the new Pamogug and install it over the old one. The settings and the signing key are kept.
2. Open Pamogug, tap **Patch again** and install Maps once more. Without this step there are no new features. Your Maps data and sign-in are kept.
3. Turn on the new features you want (voice, cruise mode, reports while driving) in **Settings**.

### From v2.0.0, v2.0.1 or v2.0.2

Google Play Protect has flagged the package name of these three versions, `tw.pamogug.manager`, as a harmful app and now blocks them. From v2.0.3 on, Pamogug uses the new package name `tw.pamogug.app`. Android treats it as a different app, so it does not replace the old one, and you will see two Pamogugs side by side.

1. In the old Pamogug, open **Settings** → **Advanced** → **Signing key** → **Back up** and create a backup file. **Do not remove the old Pamogug yet.**
2. Install the new Pamogug. The one that shows version 2.0.3 or later is the new one.
3. In the new Pamogug, open **Signing key** → **Import**, choose that backup file and enter its password.
4. Choose the kind of motorcycle, the alerts and the tone again. Speed cameras and technology enforcement are off by default.
5. Patch and install Maps once more, as in [Patch and install Maps](#3-patch-and-install-maps). Without this, Maps cannot read the new Pamogug.
6. Remove the old Pamogug only when Maps and the alerts work.

If you do not need to keep your Maps data, you can also remove both the old Pamogug and the patched Maps and start as if for the first time. This deletes the offline maps, the settings of Maps and its sign-in. MicroG can stay.

### From v1.0.3 or earlier

v1.0.3 and earlier were patched with Morphe Manager, and the signing key is kept there too. To keep your present Maps data, you must use the original key when you upgrade.

1. Export a backup file of the signing key in Morphe Manager. **Do not uninstall Morphe Manager yet.**
2. In Pamogug, open **Settings** → **Advanced** → **Signing key** → **Import** and tap **Choose a backup file**. If you never changed the password, you can leave it empty.
3. Follow the steps in [Patch and install Maps](#3-patch-and-install-maps). This updates the old version in place.

If you cannot find the original key, Pamogug shows "Another key, cannot update directly". Then you can only remove the old version before installing, which also deletes its offline maps, settings and sign-in. The original Google Maps is not affected.

## Settings

You do not need to patch again after changing the alert or motorcycle settings. This is when each setting takes effect:

| Setting | Choices | When it takes effect |
|---|---|---|
| Motorcycle | Ordinary motorcycle, Large motorcycle | At the next route search. If you are navigating, end the navigation and start it again |
| Speed cameras | On, off (off by default) | On: at the next navigation. Off: at once |
| Technology enforcement | On, off (off by default) | Same as above |
| Speeding tone | Off, for 3 seconds, for 5 seconds (default), for 10 seconds, until back at the limit | Only sounds near a camera or inside a zone, when you are more than 5 km/h over the limit |
| Alert sound | Tone (default), voice, both | At once |
| Cruise | Phone, Phone alerts, Android Auto (all off by default) | At once |
| Reports while driving | On, off (off by default) | The next time you open the report menu |
| Theme, Dynamic colour | How Pamogug itself looks | At once |
| Signing key | Back up, import | At the next patching |

We recommend keeping Pamogug installed, because the patched Maps reads its settings and enforcement data from it. If you remove Pamogug, Maps goes back to the ordinary motorcycle the next time you open it. The alert switches stay as they were, and Maps uses the enforcement data it has already stored. The signing key in Pamogug is deleted too.

Below "Alerts" on the settings page you can see the number of enforcement points, the date of the data, and whether Maps has read it.

## Updating

Before updating, we recommend to **back up the signing key**: open **Settings** → **Advanced** → **Signing key** → **Back up**, set a password and tap **Create a backup file**. Keep a copy somewhere other than the phone, and keep the password safe. If you forget it, the backup cannot be restored.

- **Updating Pamogug**: tap **Check for updates** on the home page to see whether there is a new version. If so, download it from [Releases](https://github.com/shuili1013/Pamogug/releases) and install it over the old one. If Pamogug then says "Maps needs to be patched again", tap **Patch again** and install Maps once more.
- **Updating Google Maps**: each version of Pamogug only supports one given version of Google Maps. Once a new Pamogug supports a newer one, download that APKM and tap **Update** or **Patch again** on the home page.
- **Updating the enforcement data**: the data is released with Pamogug. After updating Pamogug, just open Maps once. You do not need to patch again. If you are navigating, Maps waits until the navigation ends before it takes the new data.
- Pamogug does not download new enforcement data by itself yet. The data in this version was compiled on 2026-12-28.
- The National Police Agency's list of speed cameras is an exception. When the speed camera alerts are on and the included list is more than a week old, Maps downloads a newer list by itself, once a week at most.

To keep the patched Maps of a certain version, use **Save APK** after patching.

## What has been tested

"Simulated" in the table below means an Android emulator, or simulated driving positions played on a real phone. It does not mean a test on a real road.

**Before its release, v2.0.0 was tested with motorcycle navigation in a simulated drive on a real phone and a car screen connected by cable.** The alerts for speed cameras, technology enforcement, average-speed zones and speeding all worked, and nothing crashed. Earlier test versions were used on real roads, v2.0.0 itself not yet. What is new in v2.0.1 (where the speed stands on the car screen, limits of the slow lane, points reported by users) was only tested on an emulator, on its phone and Android Auto screens. **v2.1.0 has been installed on a real phone, while its new features were tested with simulated drives on an emulator**, on its phone and Android Auto screens. They have not been fully tested on real roads yet. Some of the other records for the real phone and car screen below come from earlier test versions.

| Item | Real phone (Galaxy S25, Android 16) | Real car screen | Emulator |
|---|---|---|---|
| Patching, installing, updating the installed Maps in place | Works | — | Works |
| Cards and tones for speed cameras and technology enforcement | Work | Work. An earlier test version was used on one real drive over wireless Android Auto, past 8 cameras. The card and the passing tone came each time | Work |
| Average speed and remaining distance in a zone | Seen in a simulated drive | Seen in a simulated drive, connected by cable. **Not** tested on a real road | Work |
| Colour of the route in a zone | Seen in a simulated drive | Seen in a simulated drive, connected by cable | Works |
| The last test version over wireless Android Auto | — | **Not tested** | — |
| Speed and distance still shown when Google turns off the car speedometer remotely | — | **Not tested** | Works (with the remote switch simulated) |
| Maps taking newer data from Pamogug | **Not tested**. Both had the same data that time | — | Works |
| Telling points on elevated roads from those on the street below, while navigating | **Not tested** | **Not tested** | Works (Civic Boulevard) |
| Voice alerts | **No test record** | **Not tested** | Works |
| Alerts, cards and notifications in cruise mode | **No test record** | **Not tested** | Works |
| Reporting from Google Maps' menu | **No test record** | **Not tested** | Works |
| Downloading and installing MicroG in Pamogug | **No test record** | — | Works |
| Motorcycle mode and motorcycle routes (26.49) | Seen in a simulated drive | Seen in a simulated drive, connected by cable. The old version 1.0.3 was confirmed on a Pernis MS700CL | **No test record** |
| Leading large motorcycles round closed sections | **Not tested** | **Not tested** | Tested for some sections |
| Signing in to a Google account with the new version | **No test record** | — | — |
| Opening links with a tap | Works after setting it with a command from a computer | — | Works |
| Sharing with "Open in Maps", setting links with Shizuku | **Not tested** | — | — |

Other phones, car screens and Android versions have not been tested, so we cannot guarantee that they work.

## Known limits

### Installation and car screen

- Android Auto only shows navigation apps whose install source is recorded as the Play Store. When Pamogug installs Maps, it asks Android's installer to record it that way. This is not an installation method provided by Google, and it may stop working.
- Newer Android versions may block this installation method. It has not been tested on a real phone with Android 17 yet.
- Other versions of Google Maps are not supported, and the patched Maps is not updated through the Play Store.
- When you search for a destination directly on the car screen, it has not been confirmed on a real car screen whether v2 uses a motorcycle or a car route. Check before you leave.
- A user reported that the bar at the bottom of the car screen disappeared. This is not solved yet, see [issue 1](https://github.com/shuili1013/Pamogug/issues/1).

### Large motorcycle (experimental)

- It calculates car routes. Travel time, traffic and voice are all those of car mode, and a route may not be suitable for a large motorcycle.
- It only avoids the freeways and the closed sections of expressways on record. City roads, temporary closures and other sections are not included, and what is on record may be wrong or outdated.
- Sometimes no suitable route is found. Then there is only a notification. Do not enter a closed road even if the navigation leads there. Follow the signs on the road.
- Offline routes are still those of an ordinary motorcycle.

### Alerts

- They use fixed enforcement points published by the government, and a few confirmed reports by users. There are no alerts for mobile speed traps or temporary checks.
- The data may be outdated or miss new enforcement points, and a position or direction may be wrong. A camera that was removed may still give an alert.
- There are 3,306 points at present, and 3,250 of them give alerts. 39 are waiting to be confirmed, and another 17 have not started yet or are suspended. Points with a published starting date turn on by themselves, by the date of the phone.
- 139 points are no longer in the newer notices of the police departments, most of them in New Taipei and Pingtung County. They may have been removed, but for now they still give alerts.
- Some notices have no coordinates or wrong ones, so the position of the junction is used instead. For about 20 places no position was found, and they are not included. The speed cameras of Lienchiang County are not included either, because their positions are missing.
- Some notices on technology enforcement do not say which direction is enforced, so both directions give an alert.
- Where an elevated road runs above a street, a camera on the other level may be matched by mistake. If you start navigating while already on the elevated road, Google may first place you on the street, and both levels give alerts until the route is calculated again. Cruise mode always gives alerts for both levels.
- The distance said by the voice is estimated from your speed, and may be off by some ten metres.
- For some average-speed zones the data is incomplete. In cruise mode these only give an alert at the start, without an average speed.
- Average-speed zones without data on their start or end only give an alert as a single point, without an average speed.
- The average speed is for reference only. Positions in tunnels may be inaccurate, and there is no average speed if you start navigating after entering the zone.
- Google may turn off the car speedometer remotely. v2 has a fix that still shows the speed and distance in that case, but it was only tested on an emulator.
- On a small car screen or in split screen, the average speed may not be shown.

### Other

- Once patched again, Google Maps gets its push notifications only through MicroG 8, not through an older MicroG.

## Frequently asked questions

### Is this an app from Google?

No. Pamogug is not affiliated with Google. Google Maps and Android Auto are trademarks of Google LLC. They are only used here to explain what this project is for.

### Is my Google account safe?

We cannot guarantee that. The patched Maps signs in through MicroG, which is not from Google, and Google may restrict the use of modified apps. If you are worried about your account, you can choose not to sign in, or use an account that is not your main one.

### Does it affect my original Google Maps?

No. The patched Maps uses a different package name, and its app data is separate too.

### Can I use it in a car?

Yes. The alerts for speed cameras, average-speed zones and technology enforcement work in both car and motorcycle navigation.

### It says "Maps may be missing in the car" after installing?

It means that Android did not record the Play Store as the source of this installation. You can tap "Install again" to try once more, then reconnect the car. Newer Android versions may block this installation method, so installing again does not always help. You can still use Maps on the phone.

### The patched Maps does not appear on the car screen?

Open Pamogug's "Check" page, make sure that "Install source" and "Android Auto" are fine, then reconnect the car. Also make sure that the patched Maps is ticked in the launcher settings of Android Auto on the phone.

### Maps links open in the browser or in the original Maps?

You can tap "Share" in the other app and choose "Open in Maps". For links to open in the patched Maps with just a tap, find `maps.app.goo.gl` or `www.google.com/maps` on the "Check" page. If you have [Shizuku](https://shizuku.rikka.app/) installed, tap "Set with Shizuku". You can also tap "Copy the command for the computer" and run it once with adb on a computer, as described in [step 6 of the installation](#6-open-links-in-the-patched-maps-with-a-tap-optional). After uninstalling Maps you need to set this again.

### A camera is in the wrong place or was removed?

Tap the point on the enforcement map in the app or on the [website](https://pamogug.shuili.dev/map.html), then tap Report. You can also use the "Wrong or missing camera" issue template on GitHub. Pamogug can compile or correct the data it uses, but the official source data has to be corrected by the agency that provides it.

### Do I need a log to report a problem?

If patching or installing fails, use "Share log" in Pamogug. The log contains the phone model and the Maps version. It is designed not to contain accounts, positions or keys, but still check it before you make it public. **Do not post the full system log of the phone (logcat)**: MicroG writes sign-in tokens into it, and it may also contain e-mail addresses and positions.

### May I give the patched Maps to others?

Please do not. The patched APK still contains Google's software. Let them download and patch Google Maps themselves.

## Privacy

- **Pamogug** needs no account, and does not collect your location or your routes in the background. It only goes online in these cases:
  - When you download MicroG or check for updates, it connects to GitHub.
  - When you open the enforcement map, it loads the map from OpenFreeMap, which receives your IP address and the area you are viewing. Your own position is only shown on the phone.
  - When you send a report, it sends what you filled in to this project's server at Cloudflare. Cloudflare Turnstile then checks that you are not a bot.
- **Reports while driving** are off by default. When they are on and you tap "Still there", "Gone" or "One is missing here", Pamogug sends the answer to the same server. Only "One is missing here" includes your position at that moment, the direction of travel and the type. It does not include who you are or the route you drove.
- How long reports are kept and who can see them is in the [privacy notes for reports](https://pamogug.shuili.dev/report/privacy).
- **Voice alerts** use the navigation voice of Google Maps. The sentences are sent to Google's voice service. They contain the distance, the speed limit and your speed, but not your location. Without a connection, the phone's own voice is used.
- Pamogug provides the enforcement data for the patched Maps to read. This does not send data to any outside server.
- Pamogug's settings (such as the kind of motorcycle, alerts and cruise mode) can be read by other apps on the phone, but not changed. They contain no personal data.
- **The patched Maps** still connects to Google's servers as usual, for example for routes and location services. Google's policies apply to that.
- This project adds two kinds of connection to Maps. When "Speed cameras" is on, it downloads the public list from a server of the Ministry of the Interior, once a week at most (not while the list on the phone is less than a week old). When you open a short link, it asks `maps.app.goo.gl` where it leads. Neither includes your location or account, but the servers see your IP address, and Google also learns which link you opened.
- Speed and enforcement points are compared on the phone. Apart from the reports you send yourself, this project does not receive your location data.
- **MicroG** connects to Google to sign in to your account, and writes sign-in tokens into the phone's system log. Please do not make that log public.

## Data sources

Enforcement points and corrections marked "Reported by users" are not government data. The other data was published by government agencies and has been compiled and modified by this project. It is not covered by this project's GPLv3 licence, and the agencies do not endorse this project. All of it is used under the [Open Government Data License, version 1.0](https://data.gov.tw/en/license), except for the notices on the websites of police departments, which are used under the terms of each website.

- **Speed cameras and some average-speed zones**: National Police Agency, Ministry of the Interior (內政部警政署) [2026] [測速執法設置點](https://data.gov.tw/dataset/7320)
- **Technology enforcement, average-speed zones and other fixed cameras**: 58 datasets provided by 國道公路警察局, 臺北市政府警察局交通警察大隊, 新北市政府警察局, 基隆市警察局, 桃園市政府警察局, 新竹市警察局, 新竹縣政府警察局, 苗栗縣警察局, 臺中市政府警察局, 彰化縣警察局, 南投縣政府, 雲林縣警察局, 嘉義縣警察局, 嘉義市政府, 高雄市政府警察局, 屏東縣政府警察局, 宜蘭縣政府, 臺東縣政府, 澎湖縣政府, 金門縣警察局. The name, update date and address of each are in [SOURCE.txt](patch/patches/src/main/resources/tw_tech_enforcement/SOURCE.txt)
- **Datasets added later**: [fixed speed cameras in Pingtung County](https://data.gov.tw/dataset/146681), [junction enforcement systems in New Taipei](https://data.gov.tw/dataset/164507), [fixed speed cameras in Hsinchu County](https://data.gov.tw/dataset/173211), [fixed speed cameras on freeways](https://data.gov.tw/dataset/13940)
- **Notices on the websites of police departments**: Taipei, New Taipei, Taoyuan, Miaoli, Taichung, Yunlin, Chiayi City, Tainan, Yilan, Hualien and the Highway Police Bureau. Their addresses are in [NOTICE](NOTICE)
- **Used to find positions**: National Land Surveying and Mapping Center, Ministry of the Interior (內政部國土測繪中心), [junctions](https://data.gov.tw/dataset/167920); Freeway Bureau (交通部高速公路局), [100-metre posts on freeways](https://data.gov.tw/dataset/95016)
- **Place names, only used to work out camera directions**: Department of Land Administration, Ministry of the Interior (內政部地政司), [settlements](https://data.gov.tw/dataset/53677) and [public facilities](https://data.gov.tw/dataset/40454); Taiwan Railway Corporation (國營臺灣鐵路股份有限公司), [stations](https://data.gov.tw/dataset/33425); Ministry of Agriculture (農業部), [fishing harbours](https://data.gov.tw/dataset/41755). See [SOURCE.txt](patch/patches/src/main/resources/tw_speed_cameras/SOURCE.txt)
- **Sections closed to large motorcycles, and roads above each other**: the lines of the roads are from [OpenStreetMap](https://www.openstreetmap.org/copyright), © OpenStreetMap contributors, under the ODbL. Which sections are closed follows the notices of the Highway Bureau and the Freeway Bureau. Both files are kept apart from the enforcement data, see [NOTICE](NOTICE)

> The Open Data is made available to the public under the Open Government Data License, User can make use of it when complying to the condition and obligation of its terms.
> Open Government Data License: https://data.gov.tw/license

## Building from source

Before building, you need JDK 21, the Android SDK (platform 37), Git, and a GitHub token with the `read:packages` permission. The token is used to download the build tool for the patches from GitHub Packages.

1. Write `gpr.user=your GitHub account` and `gpr.key=your token` into `.gradle/gradle.properties` in your home folder. Do not put this file into the project, and do not make it public.
2. Build the patches. The result is in `patch/patches/build/libs/`:

   ```sh
   cd patch
   ./gradlew :patches:buildAndroid
   ```

3. Build Pamogug. It takes in the result of the previous step by itself:

   ```sh
   cd ../manager
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleRelease
   ```

The result of `assembleRelease` is not signed. You need to sign it with your own key before you can install it. Adding `-PsignWithDebugKey` makes a version for testing; do not publish such a version. On Windows, use `gradlew.bat` instead of `./gradlew`.

## Licence and credits

This project is released under the GNU GPL, version 3 or later, see [LICENSE](LICENSE). Third-party software, the record of changes and additional terms are in [NOTICE](NOTICE). The complete source code of each release is the content of its tag.

- [Dutch App Patches](https://codeberg.org/JohninNL/nl-morphe-patches) (JohninNL and contributors, GPLv3): basis of the Maps patches and of navigation on Android Auto.
- [bearinmind patches](https://github.com/bearinmindcat/morphe-patches) (bearinmindcat and contributors, GPLv3): original source of those Maps features.
- [Ungoogled Maps AA](https://github.com/bart594/Ungoogled-Maps-AA-DutchPharaoh) (DutchPharaoh, bart594 and contributors, GPLv3): the fix for scrolling lists on the car screen.
- [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher) (GPLv3): the patching engine used by Pamogug.
- [KingInstaller](https://github.com/fcaronte/KingInstaller) (fcaronte, GPLv3): source of the installation method; the code was written anew.
- [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) and [microG](https://github.com/microg/GmsCore) (Apache-2.0): signing in to a Google account. Pamogug downloads the official MicroG-RE 8.0.1, unmodified.
- [Shizuku API](https://github.com/RikkaApps/Shizuku-API) (RikkaW, MIT): setting the links.
- [MapLibre Native](https://github.com/maplibre/maplibre-native) (BSD-2-Clause): the enforcement map in the app. The map comes from [OpenFreeMap](https://openfreemap.org/), © OpenMapTiles, with data © OpenStreetMap contributors.
- [Aliucord Manager](https://github.com/Aliucord/Manager): inspiration for the design. None of its code or icons are used.

Pamogug is an independent project. It is not an official version of Morphe or of any project above, and is not endorsed by them.

## Disclaimer

This software is provided as it is, without any warranty. You use it at your own risk, including restricted accounts, lost data, wrong routes and traffic violations. Modifying and using Google Maps may not comply with Google's terms of service; please judge for yourself. The alerts are for reference only and do not replace watching the road and keeping to the speed limit. Do not operate the phone while riding or driving.

See [CONTRIBUTING.md](CONTRIBUTING.md) for how to take part, and [CHANGELOG.md](CHANGELOG.md) for the changes in each version.
