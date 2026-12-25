# 🧩 btraas's patches

Patches for use with [Morphe](https://morphe.software).

## ❓ About

Patches for Google Home, MyFitnessPal and Yahoo Fantasy Sports. See the [patches list](#-patches-list).
Google sign-in needs [microG](https://morphe.software/microg).

These patches are not piracy and do not unlock paid features. They add customization and new
features that complement the apps as they are, for free and paid users alike.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/btraas/btraas-morphe-patches

<a href="https://morphe.software/add-source?github=btraas/btraas-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> `main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**32 patches** across **5 apps**

### All apps

| # | App | Highlights | Patches | Version | Latest | Package |
|---|---|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.chromecast.app" width="24" height="24" align="absmiddle" alt=""> [**Google Home**](#google-home-comgoogleandroidappschromecastapp) | Longer video event retention | 1 | `4.39.10.1` (Nov 20, 2026) | ⚠️ Newer release on Dec 17, 2026 | [`com.google.android.apps.chromecast.app`](https://play.google.com/store/apps/details?id=com.google.android.apps.chromecast.app) |
| 2 | <img src="https://publicmetadata.co.uk/com.myfitnesspal.android" width="24" height="24" align="absmiddle" alt=""> [**MyFitnessPal**](#myfitnesspal-commyfitnesspalandroid) | Classic UI, hide ads | 14 | `26.46.0` (Nov 17, 2026) | ⚠️ Newer release on Dec 11, 2026 | [`com.myfitnesspal.android`](https://play.google.com/store/apps/details?id=com.myfitnesspal.android) |
| 3 | <img src="https://publicmetadata.co.uk/org.prowl.torquefree" width="24" height="24" align="absmiddle" alt=""> [**Torque Lite**](#torque-lite-orgprowltorquefree) | Modernization, fix theme browser, hide ads | 4 | `1.2.22` | — | [`org.prowl.torquefree`](https://play.google.com/store/apps/details?id=org.prowl.torquefree) |
| 4 | <img src="https://publicmetadata.co.uk/org.prowl.torque" width="24" height="24" align="absmiddle" alt=""> [**Torque Pro**](#torque-pro-orgprowltorque) | Modernization (modern SDK, arm64, edge-to-edge etc) | 6 | `1.8.202` | — | [`org.prowl.torque`](https://play.google.com/store/apps/details?id=org.prowl.torque) |
| 5 | <img src="https://publicmetadata.co.uk/com.yahoo.mobile.client.android.fantasyfootball" width="24" height="24" align="absmiddle" alt=""> [**Yahoo Fantasy Sports**](#yahoo-fantasy-sports-comyahoomobileclientandroidfantasyfootball) | Classic UI, hide ads and specific sports | 7 | `12.13.1` (Nov 26, 2026) | ⚠️ Newer release on Dec 21, 2026 | [`com.yahoo.mobile.client.android.fantasyfootball`](https://play.google.com/store/apps/details?id=com.yahoo.mobile.client.android.fantasyfootball) |

### Patches by app

#### Google Home (com.google.android.apps.chromecast.app)

<img src="https://publicmetadata.co.uk/com.google.android.apps.chromecast.app" width="48" height="48" alt="">

**Supported versions:** `4.39.10.1` (Nov 20, 2026)

| Patch | Details |
|---|---|
| [**Save camera events**](patches/src/main/kotlin/app/morphe/patches/ghome/events/SaveCameraEventsPatch.kt) | Saves camera events on device for a number of hours (24 by default). |

#### MyFitnessPal (com.myfitnesspal.android)

<img src="https://publicmetadata.co.uk/com.myfitnesspal.android" width="48" height="48" alt="">

**Supported versions:** `26.46.0` (Nov 17, 2026)

| Patch | Details |
|---|---|
| [**Classic dashboard**](patches/src/main/kotlin/app/morphe/patches/mfp/layout/dashboard/ClassicDashboardPatch.kt) | Adds an option to show the dashboard from before April 2026, replacing the Today tab. |
| [**Classic diary**](patches/src/main/kotlin/app/morphe/patches/mfp/layout/diary/ClassicDiaryPatch.kt) | Adds an option to show the diary in the classic layout from before April 2026: "Goal - Food + Exercise = Remaining" etc. |
| [**Custom weekly goal**](patches/src/main/kotlin/app/morphe/patches/mfp/goals/CustomWeeklyGoalPatch.kt) | Adds options to enter a custom weekly goal, such as losing 1.25 lb per week, to the Weekly Goal pop-up and the Welcome back screen's Goal pace. |
| [**Customize Today tab**](patches/src/main/kotlin/app/morphe/patches/mfp/layout/today/CustomizeTodayPatch.kt) | Adds options to show, hide and reorder the sections of the Today tab. |
| [**Customize tab bar**](patches/src/main/kotlin/app/morphe/patches/mfp/layout/tabbar/TabBarPatch.kt) | Adds options to show or hide tab bar items, and a Diary tab that opens the full diary. |
| [**Fix Goals screen crash**](patches/src/main/kotlin/app/morphe/patches/mfp/goals/FixGoalsScreenCrashPatch.kt) | Fixes a crash when opening Goals (Manage my goals) while today's goals are not yet saved on the phone, such as on a new account. |
| [**Goal weight date**](patches/src/main/kotlin/app/morphe/patches/mfp/goals/GoalWeightDatePatch.kt) | Adds an optional goal weight date row to the Goals screen, saved on the device. |
| [**Hide ads**](patches/src/main/kotlin/app/morphe/patches/mfp/ad/HideAdsPatch.kt) | Adds an option to hide ads. |
| [**Hide premium promotions**](patches/src/main/kotlin/app/morphe/patches/mfp/premium/HidePremiumPromotionsPatch.kt) | Adds an option to hide premium pop-ups shown at launch and after registration, promo cards and nudges. |
| [**Hide recipe suggestions**](patches/src/main/kotlin/app/morphe/patches/mfp/layout/recipes/HideRecipeSuggestionsPatch.kt) | Adds an option to hide recipe suggestions, such as "Need more protein?". |
| [**Prevent double logging**](patches/src/main/kotlin/app/morphe/patches/mfp/logging/QuickLogPatch.kt) | Ignores a second tap on a quick log + button within 2 seconds, so an item isn't logged twice by accident. |
| [**Undo quick log**](patches/src/main/kotlin/app/morphe/patches/mfp/logging/QuickLogPatch.kt) | After a quick log with a + button, shows Undo for a few seconds to remove the item again. |
| [**Weight change**](patches/src/main/kotlin/app/morphe/patches/mfp/layout/progress/WeightChangePatch.kt) | Shows the estimated weekly weight change for the selected time range above the weight chart, and the change since the previous entry on each weight entry: green toward the goal weight, red away from it. |
| [**Weight chart**](patches/src/main/kotlin/app/morphe/patches/mfp/layout/progress/WeightChartPatch.kt) | Adds options for the number of labels and grid lines on the measurements screen's weight chart, and an optional goal weight date, drawn as a dashed goal line. |

#### Torque Lite (org.prowl.torquefree)

<img src="https://publicmetadata.co.uk/org.prowl.torquefree" width="48" height="48" alt="">

**Supported versions:** `1.2.22`

| Patch | Details |
|---|---|
| **Bump target SDK to 37 (Android 17)** | Edge to edge &amp; taller screen support, reworked permissions (makes Google Play Protect happy). Asks for permissions as required by newer SDK (full file access, nearby devices). |
| [**Fix theme browsing**](patches/src/main/kotlin/app/morphe/patches/torquelite/misc/themes/ThemeBrowsingPatch.kt) | Switch to newer URL for themes that Torque Pro uses that was never backfilled to Torque Lite. |
| [**Hide ads**](patches/src/main/kotlin/app/morphe/patches/torquelite/ad/HideAdsPatch.kt) | Hides the ad banner at the bottom of the screen, and stops loading ads. |
| [**Support current Android versions**](patches/src/main/kotlin/app/morphe/patches/torquelite/misc/compatibility/ModernAndroidPatch.kt) | Makes the app install and run on current Android versions. Asks for the permissions that older versions granted on install before the app starts, and fixes the status notification, GPS and sharing logs. |

#### Torque Pro (org.prowl.torque)

<img src="https://publicmetadata.co.uk/org.prowl.torque" width="48" height="48" alt="">

**Supported versions:** `1.8.202`

| Patch | Details |
|---|---|
| [**Arm64 support**](patches/src/main/kotlin/app/morphe/patches/torque/misc/arm64/Arm64SupportPatch.kt) | Adds 64-bit support, so phones without Arm32 emulation (such as Pixel 7 and later) can run it. Surface plot chart currently unsupported. |
| **Bump target SDK to 37 (Android 17)** | Edge to edge &amp; taller screen support, reworked permissions (makes Google Play Protect happy). Keeps the connection to the adapter running in the background with a notification, and asks for permissions as required by newer SDK (full file access, nearby devices). |
| [**Disable network**](patches/src/main/kotlin/app/morphe/patches/torque/network/DisableNetworkPatch.kt) | Blocks all network access except Wi-Fi OBD adapters and other devices on your local network. Map tiles, theme downloads, and web upload to a server outside your local network stop working. |
| [**Disable telemetry**](patches/src/main/kotlin/app/morphe/patches/torque/network/DisableTelemetryPatch.kt) | Allows connections to the Wi-Fi adapter, OpenStreetMap, theme downloads and a custom website if you enter one. Disables all other network access, including torque-bhp.com and ian-hawkins.com (update checks, optional tracking, etc.), social media and OpenStreetMap track uploads (not working anyway), and anything else. Dashboard map now loads its tiles from OpenStreetMap instead of Torque's servers. |
| [**Disable unsupported features**](patches/src/main/kotlin/app/morphe/patches/torque/logging/DisableUnsupportedFeaturesPatch.kt) | Greys out Twitter and Facebook logging in Data Logging &amp; Upload, which no longer work, and only turns on web upload once you enter a webserver URL. |
| [**Support current Android versions**](patches/src/main/kotlin/app/morphe/patches/torque/misc/compatibility/ModernAndroidPatch.kt) | Makes the app install and run on current Android versions. Asks for the permissions that older versions granted on install before the app starts, and fixes the notification of the floating display and sharing screenshots and logs. |

#### Yahoo Fantasy Sports (com.yahoo.mobile.client.android.fantasyfootball)

<img src="https://publicmetadata.co.uk/com.yahoo.mobile.client.android.fantasyfootball" width="48" height="48" alt="">

**Supported versions:** `12.13.1` (Nov 26, 2026)

| Patch | Details |
|---|---|
| [**Classic players list**](patches/src/main/kotlin/app/morphe/patches/yahoofantasy/players/ClassicPlayersListPatch.kt) | Adds a switch to bring back the league's Players tab from before May 2026, with Top Available Players and its full list and filters. |
| [**Customize home screen**](patches/src/main/kotlin/app/morphe/patches/yahoofantasy/home/HomeItemsPatch.kt) | Adds switches to hide parts of the home screen, such as the promo banners and the shop button. |
| [**Disable league tab swiping**](patches/src/main/kotlin/app/morphe/patches/yahoofantasy/league/LeagueTabSwipePatch.kt) | Adds a switch to stop swiping from moving between the Team, Standings, Players and League tabs, so wide tables scroll sideways instead. |
| [**Game start reminder**](patches/src/main/kotlin/app/morphe/patches/yahoofantasy/notifications/GameReminderPatch.kt) | Adds a notification 30 minutes before the first game of the day that your players play in, if you have not opened one of your teams yet that day. Game times come from ESPN's public scoreboard, which is sent only the sport and the date. |
| [**Hide ads**](patches/src/main/kotlin/app/morphe/patches/yahoofantasy/ads/HideAdsPatch.kt) | Hides ads, including video ads. Can be turned off. |
| [**Hide sports**](patches/src/main/kotlin/app/morphe/patches/yahoofantasy/sports/HideSportsPatch.kt) | Adds switches to hide a sport from the app. |
| [**Remember Players filters**](patches/src/main/kotlin/app/morphe/patches/yahoofantasy/players/PlayersFiltersPatch.kt) | Opens the Players tab with the filters last used for each sport, such as the stats period and position, instead of the defaults. Also works with the Classic players list. |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

Before declaring support for a new app release, run its tests:

- MyFitnessPal: [runtime tests](tests/runtime/README.md)
- Yahoo Fantasy Sports: [compatibility check](tests/yahoofantasy/README.md)

## ⚠️ Disclaimer

These patches are provided as is, without warranty of any kind, for **educational and personal
use only**.

- **Use them only on apps you legally obtain.** They are for accessibility tweaks and personal
  customization of software you already own or that is free. They are not a piracy
  tool: do not use them to obtain paid apps, subscriptions or content you have not licensed, and
  do not redistribute patched copies of anyone's apps
- **No apps are distributed here.** This repository holds patch source code and the scripts that
  build it. It hosts no APKs
- **Non-commercial project.** There are no paid tiers, no ads and nothing for sale. Do not sell
  these patches or patched apps, and be wary of anyone who does
- **Use at your own risk.** Modifying apps can violate their terms of service and may lead to
  account restrictions, bans, data loss or apps that no longer work. The authors accept no
  liability for any consequence of using these patches and give no guarantee that they work on
  any particular app or version
- **No affiliation.** This project is not affiliated with, endorsed by or connected to Google,
  MyFitnessPal, Yahoo, Morphe, ReVanced or any app developer. All trademarks belong to their respective owners
- **Takedown requests.** If you are a rights holder and believe something here infringes your
  rights, open an issue naming the exact file or patch and describing the concern. It will be
  reviewed promptly and in good faith

## 📜 License

btraas's patches are licensed under the [GNU General Public License v3.0](LICENSE), with
additional conditions under GPLv3 Section 7 inherited from Morphe:

- **Attribution (7b):** all original notices and disclaimers are preserved.
- **Name & branding (7c & 7e):** the **"Morphe"** name, logos, and trademarks are not used to
  brand this project, which is a third-party bundle *for use with* Morphe.

See [NOTICE](NOTICE) for the full conditions.

Includes code from [Morphe Patches](https://github.com/MorpheApp/morphe-patches), based on prior
work by [ReVanced](https://github.com/ReVanced). Changes and their dates are recorded in the Git history.
