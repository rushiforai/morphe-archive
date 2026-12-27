# Pamogug

**English** | [中文](README.zh-TW.md)

Pamogug is an Android app. On your phone, it patches a copy of Google Maps that you downloaded yourself, so that the patched Maps can navigate **by motorcycle or by car** on an Android Auto screen, and alerts you to Taiwan's speed cameras, average-speed zones and technology enforcement during navigation.

It is for people in Taiwan who use an Android Auto screen on a motorcycle or in a car. Patching and installing happen on the phone. You need neither a computer nor root.

> **Formerly Maps-AA-AnyMode-Morphe.** Reworked and renamed Pamogug as of 27 December 2026.
> - **Morphe Manager and KingInstaller are no longer needed as separate apps**: Pamogug patches and installs by itself.
> - **Alerts for speed cameras, average-speed zones and technology enforcement work in Taiwan only for now.** There is no data for other places, so there are no alerts there.

> **Version 2 is not released yet.** This is the source of v2.0.0. There is no file to download and install.
> What you can download today is [v1.0.3](https://github.com/shuili1013/Pamogug/releases/tag/v1.0.3). It is for Google Maps 26.44, is patched with Morphe Manager, and has neither Pamogug nor alerts for speed cameras and technology enforcement. Its description and source are in the folder [`archive/v1.0.3`](archive/v1.0.3/README.md).
> Everything below is about version 2.

> **Know this first:**
> - This is not a Google product. It is not affiliated with or endorsed by Google.
> - No Google APK is provided here. You download Google Maps yourself from APKMirror.
> - The camera and enforcement data may be outdated or incomplete. The signs, markings, signals and speed limits on the road always decide.
> - This is an experimental project without any warranty. Test it while parked before you ride or drive. See [What has been tested](#what-has-been-tested) for what was checked and what was not.

## Features

**Navigation on Android Auto**

- Shows Google Maps' native map and turn cards on the car screen.
- Motorcycle mode gives a motorcycle route and car mode gives a car route. The car screen no longer refuses to navigate because of the mode.
- The patched Maps is installed beside the original Google Maps. Both can be used.

**Ordinary and large motorcycles**

- Ordinary motorcycle: Google's motorcycle routes.
- Large motorcycle (experimental): motorcycle routes are calculated as car routes that avoid highways. It does not know which roads are closed to large motorcycles. Read [Known limits](#known-limits) before you use it.

**Alerts during navigation** (off until you turn them on)

- Speed cameras: fixed cameras are shown on the map. A card and a sound come about 30 seconds before.
- Average-speed zones: inside a zone you see your average speed and the remaining distance, and the road of the zone has its own colour. It is teal by day and bright green at night. The start has a label ("區間起點") and the end a chequered flag.
- Technology enforcement: junctions where running a red light, not yielding to pedestrians, lane violations and similar are enforced automatically. The alert comes about 20 seconds before.
- A badge at the lower left shows the distance to the next one. Below it are the limit and your speed. The lower part turns red above the limit.
- Tones: approaching, entering a zone, passing or leaving a zone, and speeding each have their own sound. You can listen to them on the settings page.

**Maps links**

- In another app, tap Share and choose "Open in Maps" to open a Google Maps link in the patched Maps, including `maps.app.goo.gl` short links.
- For links to open on a tap, one more setup step is needed. See [Questions](#questions).

**The Pamogug app**

- Checks whether the file you chose is Google Maps signed by Google, the right version, and complete.
- Patches, signs and installs it, then checks whether Android Auto will accept the installation.
- Downloads and installs MicroG, which is needed to sign in to a Google account.
- Backs up and imports the signing key.

## What you need

| Item | Notes |
|---|---|
| Phone | Android 12L (API 32) or later, 64-bit ARM (arm64-v8a). Only one phone was really tested: a Samsung Galaxy S25 with Android 16 |
| Google Maps | **Only `26.49.01.1032234246`**, as an APKM that you download yourself from APKMirror |
| MicroG | Needed to sign in to a Google account. Pamogug can download it, about 127 MB |
| Android Auto | The full version, not only the empty factory version. The install source rule was checked against 18.3 |
| Space | 2 GB free is recommended |

## Installation

Once version 2 is released, install it with the steps below. Until then you can only [build it from source](#building-from-source).

The first time there are five things to do: install Pamogug, install MicroG, patch Maps, turn on the alerts, and connect the car. Do this while parked.

### 1. Install Pamogug

1. Download the latest `Pamogug-[version].apk` from [Releases](https://github.com/shuili1013/Pamogug/releases).
2. Open the file. Android may ask you to allow your browser or files app to install unknown apps. Allow it as shown, then install.

If you installed 1.0.3 or earlier with Morphe Manager, read [Coming from an older version](#coming-from-an-older-version) first.

### 2. Install MicroG

1. Open Pamogug. The **MicroG** block on the home page has **Download and install (about 127 MB)**. Tap it.
2. If "Permission to install" appears, tap **Open settings**, allow Pamogug to install apps, and come back.
3. "MicroG is installed" appears afterwards. Tap **Open MicroG settings**, sign in to your Google account and allow the permissions it asks for.

The block does not appear if you already have a MicroG signed by someone else. If sign-in and location work, there is no need to switch. To switch, go to the **Check** page and choose **Switch to this project's MicroG**. This deletes the Google accounts and settings in the present MicroG, and other apps that use it are signed out.

### 3. Patch and install Maps

1. Tap **Install** on the home page.
2. Tap **Download from APKMirror** and download the APKM of `26.49.01.1032234246`. Take the full APKM, not only the base APK inside it.
3. Return to Pamogug, tap **Choose APKM file** and choose the file you downloaded.
4. Make sure all four checks pass: "Is Google Maps", "Signed by Google", "Supported version", "Complete and right for this phone".
5. Tap **Start patching**. Android may first ask about notifications, which show the progress. Patching works without them too.
6. When "Patched and ready to install" appears, tap **Install** and confirm on Android's screen.
7. Read the result. With **Android Auto accepts the install source** you can connect the car. If it says **Maps may be missing in the car**, see [Questions](#questions).

### 4. Allow location and turn on the alerts

1. Open the patched Maps and allow **precise location**.
2. Return to Pamogug and tap **Settings**.
3. Under **Motorcycle**, choose **Ordinary motorcycle** or **Large motorcycle**. This affects motorcycle navigation only, not car navigation.
4. Under **Alerts**, turn on **Speed cameras** and **Technology enforcement**. Both are off at first.

### 5. Connect the car

1. Reconnect the phone to the car screen.
2. Open the patched Maps on the car screen. The original Maps may be in the list too, so make sure you open the patched one.
3. Try a navigation while parked. Make sure the map, turn cards and sounds work.
4. Before you leave, look whether the car screen shows a motorcycle route or a car route.

Finally, **back up the signing key**, see [Updating](#updating). Without a backup you may later have to delete the data of Maps and install it anew.

## Coming from an older version

Versions up to 1.0.3 were patched with Morphe Manager, which holds the signing key. To keep the data of Maps you need the same key.

1. Export a backup of the signing key in Morphe Manager. **Do not remove Morphe Manager yet.**
2. In Pamogug, go to **Settings** → **Advanced** → **Signing key** → **Import** and tap **Choose a backup file**. If you never changed the password, leave the password field empty.
3. Patch and install as in step 3 above. This updates the old version in place.

Without the old key, Pamogug shows "Another key, cannot update directly". Then the old version can only be uninstalled, which deletes its offline maps, settings and sign-in. The original Google Maps is not affected.

## Settings

Changing a setting needs no new patching.

| Setting | Choices | When it applies |
|---|---|---|
| Motorcycle | Ordinary motorcycle, Large motorcycle | At the next route search. End a running navigation and start it again |
| Speed cameras | On, off (off at first) | On: with the next navigation. Off: at once |
| Technology enforcement | On, off (off at first) | The same |
| Speeding tone | Off, for 3 seconds, for 5 seconds (default), for 10 seconds, until back at the limit | Sounds near a camera or inside a zone, only when you are more than 5 km/h over the limit |
| Theme, Dynamic colour | How Pamogug itself looks | At once |
| Signing key | Back up, import | With the next patching |

Maps reads these settings and the enforcement points from Pamogug, so keep Pamogug installed. After it is removed, Maps goes back to the ordinary motorcycle at its next start. Both alerts stay as they were, with the data Maps has kept. The signing key stored in Pamogug is deleted with it.

Below "Alerts", the settings page shows how many enforcement points there are, the date of the data, and whether Maps has them.

## Updating

**Back up the key first:** **Settings** → **Advanced** → **Signing key** → **Back up**, enter a password and tap **Create a backup file**. Keep the file somewhere other than the phone. Without the password it cannot be restored.

- **Pamogug**: it does not look for new versions by itself. Download the new one from [Releases](https://github.com/shuili1013/Pamogug/releases) and install it over the old one.
- **Maps**: each Pamogug supports one given version of Google Maps. Wait for a Pamogug that supports a newer one, download that APKM, and tap **Update** or **Patch again** on the home page.
- **Enforcement points**: they are kept in Pamogug and read by Maps. After updating Pamogug, open Maps once and it takes the new data. **No new patching is needed.** Data is never changed during navigation, only after it ends.
- Pamogug **does not download new data by itself yet**. New data comes with a new Pamogug. The present data was compiled on 2026-12-27.
- The National Police Agency's speed camera list is an exception: with "Speed cameras" on, Maps downloads a newer one itself if the one from Pamogug is more than a week old, once a week at most.

To be able to go back to a version of Maps, keep a copy with **Save APK** after patching.

## What has been tested

"Simulated" means an Android emulator on a computer, or simulated driving positions played on the phone. It is not a real drive.

What ran on a real phone and car screen were test versions made before the present code. **The present code has only run on an emulator.** Compared with the last test version, it adds the fix for the car's speedometer and has a new version number.

| Item | Real phone (Galaxy S25, Android 16) | Real car screen | Emulator |
|---|---|---|---|
| Patching, installing, updating the installed Maps in place | Works | — | Works |
| Cards and sounds for speed cameras and technology enforcement | Work | Work. On one real drive past 8 of them with an earlier test version over wireless Android Auto, each had its card and its passing tone | Work |
| Average speed and remaining distance in a zone | Seen with a simulated drive | Seen by cable with a simulated drive. **Not yet** tested on a real road | Work |
| Colour of the road in a zone | Seen with a simulated drive | Seen by cable with a simulated drive | Works |
| The last test version over wireless Android Auto | — | **Not yet** | — |
| Speed and distance stay on the car screen when Google turns its speedometer off remotely | — | **Not yet** | Works. The turning off was simulated |
| Maps taking newer data from Pamogug | **Not yet**. Both had the same data then | — | Works |
| Telling cameras on elevated roads from those on the street below | **Not yet** | **Not yet** | Only calculated with stored routes |
| Downloading and installing MicroG in Pamogug | **No record** | — | Works |
| Motorcycle mode and motorcycle routes (26.49) | **Not yet** | **Not yet**. The older 1.0.3 was confirmed on a Pernis MS700CL | **No record** |
| Large motorcycle routes | **Not yet** | **Not yet** | **No record** |
| Signing in to Google with this version | **No record** | — | — |
| Opening a link with a tap | Works after setting it with a computer | — | Works |
| Sharing with "Open in Maps", setting links with Shizuku | **Not yet** | — | — |

No other phone, car screen or Android version was tested. There is no guarantee that it works on them.

## Known limits

**Installation and car screen**

- Android Auto only shows navigation apps recorded as coming from the Play Store. When Pamogug installs Maps, it asks Android's installer to record it that way. Google does not provide this method, and it may stop working.
- Newer Android versions may block this kind of installation. No real phone with Android 17 was tested.
- Other versions of Google Maps are not supported. The patched Maps is not updated by the Play Store either.
- When you search for a destination on the car screen itself, it has not been confirmed on a real one whether this version takes a motorcycle or a car route. Car drivers should take special care.
- A user reported that the bar at the bottom of the car screen is missing. This is not solved, see [issue 1](https://github.com/shuili1013/Pamogug/issues/1).

**Large motorcycle (experimental)**

- Routes may be wrong. Times, traffic and voice are those of a car.
- It does not know which roads are closed to large motorcycles. Motorcycles are prohibited on freeways, apart from a few announced sections, and some expressway sections are closed to large motorcycles. Do not enter one even if the route says so.
- Offline routes stay those of an ordinary motorcycle.

**Alerts**

- They only cover fixed places published by the government. Mobile speed traps and temporary checks are not included.
- The data may be outdated, incomplete, or wrong about a position or direction. A removed camera may still give an alert, and a new one may give none.
- There are 3306 points at present, and 3250 of them give alerts. 39 are unconfirmed and give none. Another 17 have not started or are suspended; those with a published starting date begin by themselves, by the date of the phone.
- 139 points are no longer in the newer notices of the police departments and may have been removed, most of them in New Taipei and Pingtung. For now they still give alerts.
- Some notices give no coordinates, or clearly inaccurate ones. We use the position of the junction instead. For about 20 places no position was found, so they are left out. The speed cameras of Lienchiang have no position yet and are left out too.
- For many enforcement junctions the notice does not say which direction is watched, so both directions give an alert.
- Where an elevated road runs above a street, you may get an alert for a camera on the other level.
- For some average-speed zones the data is not enough to find the start and end. They give an alert as a single place, without an average speed.
- The average speed is for reference only. Positions in tunnels are inaccurate, and no average is shown if navigation starts in the middle of a zone.
- Google can turn off the speedometer on the car screen remotely. This version keeps showing it, but that was only tested on an emulator.
- Alerts only work during navigation. There are only tones; the navigation voice does not announce cameras.
- On small car screens or in split screen the average speed may not be shown.

**Other**

- With MicroG 8, push notifications of Maps do not work.

## Questions

**Is this an app from Google?**
No. Google Maps and Android Auto are trademarks of Google LLC. They are named here only to say what this is for.

**Is my Google account safe?**
There is no guarantee. This is a modified Maps, and you sign in through MicroG, which is not from Google. Google may restrict this kind of use. If that worries you, do not sign in, or use another account that does not matter to you.

**Does it affect my original Google Maps?**
No. The patched one is installed under another package name and keeps its own data.

**Can I use it in a car?**
Yes. The alerts work for both car and motorcycle navigation.

**It says "Maps may be missing in the car" after installing?**
Android did not record this installation as coming from the Play Store. You can tap "Install again" and reconnect the car. Newer Android versions block this kind of installation, so that may not help. Maps can still be used on the phone.

**The patched Maps does not appear on the car screen?**
Look at "Install source" and "Android Auto" on Pamogug's Check page, then reconnect the car. Also see whether it is ticked in the launcher settings of Android Auto on the phone.

**Maps links open in the browser or in the original Maps?**
The easiest way is to tap Share in the other app and choose "Open in Maps". For links to open on a tap, go to `maps.app.goo.gl` or `www.google.com/maps` on the Check page. With [Shizuku](https://shizuku.rikka.app/) tap "Set with Shizuku", or tap "Copy the command for the computer" and run it once on a computer. After uninstalling Maps, do it again with the next installation.

**A camera is in the wrong place or was removed?**
Please report it with the "Wrong or missing camera" issue template. The data comes from the government, and only the agency that provides it can correct the official data.

**Do I need a log to report a problem?**
If patching or installing fails, use "Share log" in Pamogug. It names the phone model and Maps version and is designed to leave out accounts, positions and keys, but read it yourself before you post it. **Do not post a full system log of the phone (logcat)**: MicroG writes sign-in tokens into it, and it may contain e-mail addresses and positions.

**May I pass the patched Maps on to others?**
Please do not. It contains Google's software. Let them download and patch it themselves.

## Privacy

- **Pamogug** collects nothing. It goes online only when you download MicroG, and then only to GitHub.
- Pamogug hands the enforcement points to Maps and sends nothing out for that.
- Pamogug's four settings (kind of motorcycle, the two alert switches, speeding tone) can be read by other apps on the phone but not changed by them. They hold no personal data.
- **The patched Maps** is still Google Maps. It connects to Google's servers as usual, also with routes and your location. Google's own policies apply to that.
- This project adds two kinds of connection to Maps: with "Speed cameras" on, it downloads the public list from a server of the Ministry of the Interior, once a week at most, and not while the list it has is less than a week old; and when you open a short link, it asks `maps.app.goo.gl` where the link leads. Neither includes your location or account, but the servers see your IP address, and Google learns which link you opened.
- Your position is compared with the cameras on the phone. This project does not receive your location.
- **MicroG** connects to Google to sign you in, and writes sign-in tokens into the phone's system log. Do not publish that log.

## Data sources

The following data was compiled and modified, and is not covered by this project's GPLv3. The agencies do not endorse this project. It is used under the [Open Government Data License, version 1.0](https://data.gov.tw/en/license), except for the notices on the websites of police departments, which follow the terms of each website.

- **Speed cameras and some average-speed zones**: National Police Agency, Ministry of the Interior (內政部警政署) [2026] [測速執法設置點](https://data.gov.tw/dataset/7320)
- **Technology enforcement, average-speed zones and other fixed cameras**: 58 datasets from these agencies: 國道公路警察局, 臺北市政府警察局交通警察大隊, 新北市政府警察局, 基隆市警察局, 桃園市政府警察局, 新竹市警察局, 新竹縣政府警察局, 苗栗縣警察局, 臺中市政府警察局, 彰化縣警察局, 南投縣政府, 雲林縣警察局, 嘉義縣警察局, 嘉義市政府, 高雄市政府警察局, 屏東縣政府警察局, 宜蘭縣政府, 臺東縣政府, 澎湖縣政府, 金門縣警察局. The name, update date and address of each are in [SOURCE.txt](patch/patches/src/main/resources/tw_tech_enforcement/SOURCE.txt)
- **Datasets added later**: [fixed speed cameras in Pingtung](https://data.gov.tw/dataset/146681), [junction enforcement in New Taipei](https://data.gov.tw/dataset/164507), [fixed speed cameras in Hsinchu County](https://data.gov.tw/dataset/173211), [fixed speed cameras on freeways](https://data.gov.tw/dataset/13940)
- **Notices on the websites of police departments**: Taipei, New Taipei, Taoyuan, Miaoli, Taichung, Yunlin, Chiayi City, Tainan, Yilan, Hualien and the Highway Police Bureau. Their addresses are in [NOTICE](NOTICE)
- **Used to find positions**: National Land Surveying and Mapping Center (內政部國土測繪中心), [junctions](https://data.gov.tw/dataset/167920); Freeway Bureau (交通部高速公路局), [kilometre posts](https://data.gov.tw/dataset/95016)
- **Place names, used only to work out camera directions**: Department of Land Administration, Ministry of the Interior (內政部地政司), [settlements](https://data.gov.tw/dataset/53677) and [public facilities](https://data.gov.tw/dataset/40454); Taiwan Railway Corporation (國營臺灣鐵路股份有限公司), [stations](https://data.gov.tw/dataset/33425); Ministry of Agriculture (農業部), [fishing harbours](https://data.gov.tw/dataset/41755). See [SOURCE.txt](patch/patches/src/main/resources/tw_speed_cameras/SOURCE.txt)

> The Open Data is made available to the public under the Open Government Data License, User can make use of it when complying to the condition and obligation of its terms.
> Open Government Data License: https://data.gov.tw/license

## Building from source

You need JDK 21, the Android SDK (platform 37) and git. The build tool for the patches is on GitHub Packages, which requires a GitHub token with the `read:packages` permission.

1. Put `gpr.user=your GitHub name` and `gpr.key=your token` in `.gradle/gradle.properties` in your home folder. Do not put that file into the project or publish it.
2. Build the patches. The result is in `patch/patches/build/libs/`:

   ```sh
   cd patch
   ./gradlew :patches:buildAndroid
   ```

3. Build Pamogug, which takes in the result of the step before:

   ```sh
   cd ../manager
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleRelease
   ```

The result of `assembleRelease` is not signed. Sign it with your own key before installing. `-PsignWithDebugKey` makes a version for testing; do not publish such a version. On Windows, use `gradlew.bat` instead of `./gradlew`.

## Licence and credits

This project is released under the GNU GPL, version 3 or later, see [LICENSE](LICENSE). Third-party software, the record of changes and additional terms are in [NOTICE](NOTICE). The complete source code of each release is what its tag holds.

- [Dutch App Patches](https://codeberg.org/JohninNL/nl-morphe-patches) (JohninNL and contributors, GPLv3): basis of the Maps patches and of navigation on Android Auto.
- [bearinmind patches](https://github.com/bearinmindcat/morphe-patches) (bearinmindcat and contributors, GPLv3): original source of those Maps features.
- [Ungoogled Maps AA](https://github.com/bart594/Ungoogled-Maps-AA-DutchPharaoh) (DutchPharaoh, bart594 and contributors, GPLv3): the fix for scrolling lists on the car screen.
- [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher) (GPLv3): the patching engine Pamogug uses.
- [KingInstaller](https://github.com/fcaronte/KingInstaller) (fcaronte, GPLv3): source of the way of installing; the code was written anew.
- [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) and [microG](https://github.com/microg/GmsCore) (Apache-2.0): signing in to Google. Pamogug downloads [this modified version](https://github.com/shuili1013/MicroG-RE).
- [Shizuku API](https://github.com/RikkaApps/Shizuku-API) (RikkaW, MIT): setting the links.
- [Aliucord Manager](https://github.com/Aliucord/Manager): inspiration for the design. None of its code or icons are used.

Pamogug is an independent project. It is not an official version of Morphe or of any project above, and is not endorsed by them.

## Planned

Version 3 is meant to add reports and places of your own, spoken alerts, and a cone on the map that shows which way a camera looks. None of this exists yet, and there is no date for it.

## Disclaimer

This software is provided as it is, without any warranty. You use it at your own risk, including restricted accounts, lost data, wrong routes and traffic violations. Modifying and using Google Maps this way may not comply with Google's terms of service; judge for yourself. The alerts are for reference only. They do not replace watching the road and keeping to the speed limit. Do not operate the phone while riding or driving.

See [CONTRIBUTING.md](CONTRIBUTING.md) for how to take part, and [CHANGELOG.md](CHANGELOG.md) for the changes in each version.
