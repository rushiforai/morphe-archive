# 🧩 smtgpm patches

Patches for card games, Doctolib, WeatherPro and Le Monde, for use with [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=smtgpm/morphe-patches-smtgpm">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

1. Use the button above or add `https://github.com/smtgpm/morphe-patches-smtgpm` as a source in Morphe Manager.
2. Choose the APK or APKM for your app. Expand its section below to see the patches.
3. Pick your patches, build and install. If an optional patch is hidden, check **Settings → Expert mode**.

**Back up your data first.** Android may ask you to uninstall the original app because the signatures differ. Uninstalling deletes local data.

[Balatro setup](docs/balatro.md) · [Mod list and screenshots](docs/balatro-mods.md) · [All patches](PATCHES.md)

## 🎮 Patched apps

| App | Package | Tested version | Input |
|---|---|---|---|
| **Belote.com** (GameDuell) | `com.gameduell.mobile.belote` | 2.12.9 (arm64-v8a) | APKMirror `.apkm` |
| [**Exoty Belote**](docs/exoty.md) | `com.gampark.belote` | 7.6.0 (arm64-v8a, patcher tests only) | APKPure `.xapk` |
| **French Tarot** (Eryod Soft) | `com.eryodsoft.android.cards.tarot.lite` | 3.3.2 (arm64-v8a) | [APKPure](https://apkpure.com/french-tarot/com.eryodsoft.android.cards.tarot.lite) |
| **French Coinche** (Eryod Soft) | `com.eryodsoft.android.cards.coinche.lite` | 3.3.3 (arm64-v8a) | APKPure `.apk` |
| **Doctolib** | `fr.doctolib.www` | 5.21.0 | [APKMirror](https://www.apkmirror.com/apk/doctolib/doctolib-prise-de-rendez-vous-en-ligne/doctolib-your-health-partner-5-21-0-release/) `.apkm` |
| **WeatherPro** (MeteoGroup) | `com.mg.android` | 5.6.14 | APKMirror `.apkm` |
| **Le Monde** | `com.lemonde.androidapp` | 9.31.1 (arm64-v8a) | APKMirror `.apkm` |
| **Balatro** ⚠️ | `com.playstack.balatro.android` | 1.9 build 48 | [AN1 or APKVision · setup guide](docs/balatro.md) |

Some apps also accept newer versions as experimental. Balatro requires one of the two builds listed in its guide.

<details>
<summary><img src=".github/assets/icons/belote.png" alt="" height="36" align="center">&nbsp; <b>Belote.com</b> · 9 patches</summary>

| Patch | What it does |
|---|---|
| Claim rewards automatically | Spins the daily wheel, opens unopened packs and claims completed daily missions. |
| Remove full-screen ads | Removes full-screen ads. Optional reward videos stay. |
| Speed up the game | Stops the loading screen from hanging when a download stalls (e.g. behind a VPN), and shows the result screen right after the last trick. |
| Show win rates at the table | Shows each player's win rate in a small box above their name, without opening their profile. |
| Browse the tricks of the round | Arrows under the "Last trick" panel to look back at every trick of the round. |
| Keep the game connection in the background | Switching to another app for a few minutes, e.g. to read a message, no longer drops you from the table. |
| Disable analytics and tracking | Turns off Firebase Analytics, Adjust, Braze and the Facebook SDK's tracking, and hides the advertising ID. |
| Rotate in both landscape directions | Turns with the phone when it is held upside down. |
| MicroG support | Allows Google sign-in through MicroG-Morphe 8+ or MicroG-RE 7.6. |

Link your progress to Google or Facebook before uninstalling. For Google sign-in, install [MicroG](https://github.com/MorpheApp/MicroG-RE/releases) and sign in there first. Both card games default to MicroG-Morphe 8+ when the patch is enabled. For MicroG-RE 7.6, select it under **MicroG provider** before patching.

To build an APKM from your phone, use the paths printed by the first command in the two `adb pull` commands.

```bash
adb shell pm path com.gameduell.mobile.belote
adb pull <path>/base.apk && adb pull <path>/split_config.arm64_v8a.apk
zip -0 belote-2.12.9.apkm base.apk split_config.arm64_v8a.apk
```

[Belote guide](docs/belote.md) · [Updating Belote](docs/UPDATING.md)

</details>

<details>
<summary><img src=".github/assets/icons/exoty.png" alt="" height="36" align="center">&nbsp; <b>Exoty Belote</b> · 11 patches</summary>

| Patch | What it does |
|---|---|
| Hide purchase promotions | Hides automatic sales popups, post-game offers, six lobby widgets and the shop promotion badge. |
| Skip first-run tutorial | Skips the welcome cinematic and guided game to open the lobby. |
| Claim daily login automatically | Collects the standard daily reward when available, before you can choose a video multiplier. |
| Claim completed quests automatically | Requests the standard reward when the game reports a newly completed quest. |
| Speed up reward animations | Shortens two reward counters to a quarter second. |
| Remove full-screen ads | Blocks interstitial ads while keeping optional videos available. |
| Disable rewarded videos | Optionally blocks video ads and their bonuses. |
| Disable analytics and tracking | Limits Adjust, GameAnalytics, Firebase and Facebook tracking and removes advertising ID permissions. |
| Rotate in both landscape directions | Lets the game follow the phone in landscape. |
| Keep the game connection in the background | Runs a foreground service for up to five minutes while you switch apps. |
| MicroG support | Optionally enables Google sign-in through MicroG-Morphe 8+ or MicroG-RE 7.6. |

Use the full ARM64 XAPK from APKPure. Tested with the patcher only.

[Patch details and update checks](docs/exoty.md)

</details>

<details>
<summary><img src=".github/assets/icons/tarot.png" alt="" height="36" align="center">&nbsp; <b>French Tarot</b> · 2 patches</summary>

| Patch | What it does |
|---|---|
| Remove ads | Removes all ads, like the paid version. The ads consent ("cookies") screen goes with them. |
| Disable analytics and crash reports | Turns off Firebase Analytics, crash reports and the advertising ID. |

Use the single APK from APKPure. Uninstalling the original deletes your local statistics.

[Patch details](docs/tarot.md)

</details>

<details>
<summary><img src=".github/assets/icons/coinche.png" alt="" height="36" align="center">&nbsp; <b>French Coinche</b> · 2 patches</summary>

| Patch | What it does |
|---|---|
| Remove ads | Skips banners, full-screen ads, reward videos and the ad consent form. |
| Disable analytics and crash reports | Disables Firebase Analytics and automatic Crashlytics reporting, and removes advertising ID permissions. |

Use the single APK from APKPure (version code 50000032). Both patches share the
[French Tarot implementation](patches/src/main/kotlin/app/smtgpm/patches/tarot).

</details>

<details>
<summary><img src=".github/assets/icons/doctolib.png" alt="" height="36" align="center">&nbsp; <b>Doctolib</b> · 6 patches</summary>

| Patch | What it does |
|---|---|
| Disable analytics and tracking | Turns off Adjust, Datadog, Sentry, Screeb and Doctolib's own analytics, and hides the advertising ID. |
| Refuse cookies and consent | Refuses all cookies and data sharing purposes automatically, without showing the consent notice. |
| Disable AI features | Hides the AI assistant chat, its suggestions and its consent screen. |
| Disable over-the-air updates | Keeps the app's built-in interface code instead of downloading newer code from Doctolib, so the patched app does not change behind your back. |
| Allow Doctolib assistant | Lets the [Doctolib assistant](https://github.com/smtgpm/doctolib-alerts) app search for appointments and watch for free slots through Doctolib, even while it is closed, and notify you. Does nothing until that app is installed. |
| Log network requests (off by default) | Writes requests and responses to the system log. These can contain personal and health data. |

For appointment alerts, keep **Allow Doctolib assistant** enabled and [install the companion app](https://github.com/smtgpm/doctolib-alerts#installation). It checks availability through your Doctolib session. Leave **Log network requests** off during normal use.

Use the APKMirror `.apkm`. To update, patch a newer version. The Play Store cannot update the patched app.

[Doctolib guide](docs/doctolib.md) · [Updating Doctolib](docs/UPDATING-doctolib.md)

</details>

<details>
<summary><img src=".github/assets/icons/weatherpro.png" alt="" height="36" align="center">&nbsp; <b>WeatherPro</b> · 4 patches</summary>

| Patch | What it does |
|---|---|
| Remove ads | Removes the banner and the ad cards, and the consent form that comes with them. |
| Disable analytics and tracking | Turns off Microsoft Clarity, Firebase Analytics, Crashlytics, Teragence and hides the advertising ID. |
| Hide Go Premium promotions | Removes the Go Premium page at the end of the welcome pages and the promotion cards of the home screen. |
| Skip welcome pages | Skips the "Welcome to the brand-new WeatherPro app!" and "Fresh Interface and Modern Maps" pages of the first launch. |

Premium features stay locked. Input is the `.apkm` bundle from APKMirror.

[Patch details](docs/weatherpro.md)

</details>

<details>
<summary><img src=".github/assets/icons/lemonde.png" alt="" height="36" align="center">&nbsp; <b>Le Monde</b> · 4 patches</summary>

| Patch | What it does |
|---|---|
| Remove ads | Removes the ads and sponsored content from the home page, the sections and the articles, and the full screen ad at launch. |
| Disable analytics and tracking | Turns off Amplitude, AppsFlyer, Piano, Firebase Analytics and Le Monde's own tracking, in the app and in the articles, and hides the advertising ID. |
| Add link to read full article under paywalls | Adds a button under the paywall of articles for subscribers that opens the article on archive.is. |
| Disable cookie notice | Never shows the cookie and consent notice. |

Use the APKMirror `.apkm`. Breaking news alerts still work. Subscriber-only articles stay locked.

[Patch details](docs/lemonde.md)

</details>

<details>
<summary><img src=".github/assets/icons/balatro.png" alt="" height="36" align="center">&nbsp; <b>Balatro</b> (AN1 or APKVision) · 5 patches</summary>

**Balatro 1.9, build 48, ARM64 only.** These are third-party repacks. Cleanup removes known additions but cannot guarantee the APK is safe.

| Patch | What it does |
|---|---|
| Remove potential malicious code (AN1 or APKVision) | Removes the AN1 updater and pop-up or the APKVision startup loader, plus the shared string library. |
| Offline sandbox | Blocks network access, Google sign-in and cloud saves. Progress stays on your device. |
| Skip intro animation | Takes you straight to the main menu. |
| In-game mods | Adds **Mods** to the title screen and settings. Includes 16 mods and Pocket Grove. |
| Pokermon (experimental) | Adds Pokermon to the catalog. Morphe downloads about 55 MB the first time you patch. |

[Setup and saves](docs/balatro.md) · [Mod settings and screenshots](docs/balatro-mods.md) · [Pokermon](tools/pokermon/README.md) · [Cleanup findings](docs/balatro-cleanup.md)

### Balatro credits

- **Balatro** was created by LocalThunk and published by Playstack.
- **[Pokermon](https://github.com/InertSteak/Pokermon)** is led by InertSteak. See the [team credits](tools/pokermon/README.md#credits) for development, artwork, sound, testing and localization.
- **[Steamodded](https://github.com/Steamodded/smods)** provides the mod loader and game APIs. **[Lovely](https://github.com/ethangreen-dev/lovely-injector)** by Ethan Green and contributors defines the patch format used by the Android build tool.

</details>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.14.0](https://github.com/smtgpm/morphe-patches-smtgpm/releases/tag/v1.14.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**43 patches** across **8 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Balatro (AN1 or APKVision)**](PATCHES.md#balatro-an1-or-apkvision-complaystackbalatroandroid) | 5 | `1.9` | [`com.playstack.balatro.android`](https://play.google.com/store/apps/details?id=com.playstack.balatro.android) |
| 2 | [**Belote.com**](PATCHES.md#belotecom-comgameduellmobilebelote) | 9 | `2.12.9` | [`com.gameduell.mobile.belote`](https://play.google.com/store/apps/details?id=com.gameduell.mobile.belote) |
| 3 | [**Doctolib**](PATCHES.md#doctolib-frdoctolibwww) | 6 | `5.21.0` | [`fr.doctolib.www`](https://play.google.com/store/apps/details?id=fr.doctolib.www) |
| 4 | [**Exoty Belote**](PATCHES.md#exoty-belote-comgamparkbelote) | 11 | `7.6.0` | [`com.gampark.belote`](https://play.google.com/store/apps/details?id=com.gampark.belote) |
| 5 | [**French Coinche**](PATCHES.md#french-coinche-comeryodsoftandroidcardscoinchelite) | 2 | `3.3.3` | [`com.eryodsoft.android.cards.coinche.lite`](https://play.google.com/store/apps/details?id=com.eryodsoft.android.cards.coinche.lite) |
| 6 | [**French Tarot**](PATCHES.md#french-tarot-comeryodsoftandroidcardstarotlite) | 2 | `3.3.2` | [`com.eryodsoft.android.cards.tarot.lite`](https://play.google.com/store/apps/details?id=com.eryodsoft.android.cards.tarot.lite) |
| 7 | [**Le Monde**](PATCHES.md#le-monde-comlemondeandroidapp) | 4 | `9.31.1` | [`com.lemonde.androidapp`](https://play.google.com/store/apps/details?id=com.lemonde.androidapp) |
| 8 | [**WeatherPro**](PATCHES.md#weatherpro-commgandroid) | 4 | `5.6.14` | [`com.mg.android`](https://play.google.com/store/apps/details?id=com.mg.android) |
<!-- PATCHES_END -->

<details>
<summary><b>🛠️ Building and releases</b></summary>

- `./gradlew buildAndroid` writes the bundle to `patches/build/libs/patches-*.mpp`.
- `python3 tools/check_game_updates.py` checks Google Play and APKPure for newer game versions
  (exit code 1 = update found).
- Belote's native hook code is in [native/belote](native/belote); after changing it, run
  `python3 native/belote/build.py` and commit the regenerated `NativeData.kt`.
- Work happens on `dev` with [semantic commits](https://www.conventionalcommits.org/). `feat:`
  and `fix:` publish a pre-release; merging into `main` publishes a stable release.

</details>

## Testing

[Run the release checks or test a single patch against a local APK](docs/testing.md).

## ⚠️ Disclaimer

Not affiliated with GameDuell, Eryod Soft, Doctolib or the Morphe project. Patching changes the
app and may break its terms of service. Use at your own risk.

When you’re signed in, Doctolib assistant checks availability under your account. The impact on your account is unknown.

Licensed under the [GNU General Public License v3.0](LICENSE).
