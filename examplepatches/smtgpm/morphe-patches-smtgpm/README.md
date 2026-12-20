# 🧩 smtgpm patches

Patches for card games, Doctolib, WeatherPro and Le Monde, for use with [Morphe](https://morphe.software).

<a href="https://morphe.software/add-source?github=smtgpm/morphe-patches-smtgpm">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add `https://github.com/smtgpm/morphe-patches-smtgpm` as a patch source in Morphe Manager.
The patched app is signed differently, so **uninstall the original first**.

## 🎮 Patched apps

| App | Package | Tested version | Get the APK |
|---|---|---|---|
| **Belote.com** (GameDuell) | `com.gameduell.mobile.belote` | 2.12.9 (arm64-v8a) | APKMirror `.apkm` |
| **French Tarot** (Eryod Soft) | `com.eryodsoft.android.cards.tarot.lite` | 3.3.2 (arm64-v8a) | [APKPure](https://apkpure.com/french-tarot/com.eryodsoft.android.cards.tarot.lite) |
| **Doctolib** | `fr.doctolib.www` | 5.21.0 | [APKMirror](https://www.apkmirror.com/apk/doctolib/doctolib-prise-de-rendez-vous-en-ligne/doctolib-your-health-partner-5-21-0-release/) `.apkm` |
| **WeatherPro** (MeteoGroup) | `com.mg.android` | 5.6.14 | APKMirror `.apkm` |
| **Le Monde** | `com.lemonde.androidapp` | 9.30 (arm64-v8a) | APKMirror `.apkm` |
| **Balatro** ⚠️ cracked AN1 build only | `com.playstack.balatro.android` | 1.9 (AN1 repack) | [pirated build](https://an1.com/7388-balatro-apk.html), see the warnings below. Patches make apk safe, see [security audit](docs/balatro-security-audit.md) |

Newer versions can be patched as experimental. A patch that can't find its target stops with
the reason instead of changing the wrong code.

<details>
<summary><img src=".github/assets/icons/belote.png" alt="" height="36" align="center">&nbsp; <b>Belote.com</b> · 9 patches</summary>

| Patch | What it does |
|---|---|
| Claim rewards automatically | Claims the free daily wheel spin, opens every unopened card pack fast, and claims daily missions as soon as they are done. |
| Remove full-screen ads | Removes full-screen ads. Optional reward videos stay. |
| Speed up the game | Stops the loading screen from hanging when a download stalls (e.g. behind a VPN), and shows the result screen right after the last trick. |
| Show win rates at the table | Shows each player's win rate in a small box above their name, without opening their profile. |
| Browse the tricks of the round | Arrows under the "Last trick" panel to look back at every trick of the round. |
| Keep the game connection in the background | Switching to another app for a few minutes, e.g. to read a message, no longer drops you from the table. |
| Disable analytics and tracking | Turns off Firebase Analytics, Adjust, Braze and the Facebook SDK's tracking, and hides the advertising ID. |
| Rotate in both landscape directions | Turns with the phone when it is held upside down. |
| MicroG-RE support | Allows Google sign-in through MicroG-RE. |

**Before patching:** install [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) and
sign in there, and link your progress to Google or Facebook before uninstalling the original.
Input is the split APK as an `.apkm`; to build one from a phone:

```bash
adb shell pm path com.gameduell.mobile.belote
adb pull <path>/base.apk && adb pull <path>/split_config.arm64_v8a.apk
zip -0 belote-2.12.9.apkm base.apk split_config.arm64_v8a.apk
```

Details: [docs/belote.md](docs/belote.md) · New game version: [docs/UPDATING.md](docs/UPDATING.md)

</details>

<details>
<summary><img src=".github/assets/icons/tarot.png" alt="" height="36" align="center">&nbsp; <b>French Tarot</b> · 2 patches</summary>

| Patch | What it does |
|---|---|
| Remove ads | Removes all ads, like the paid version. The ads consent ("cookies") screen goes with them. |
| Disable analytics and crash reports | Turns off Firebase Analytics, crash reports and the advertising ID. |

Input is the single APK from APKPure. Game statistics stay on the phone and are lost when the
original is uninstalled.

Details: [docs/tarot.md](docs/tarot.md)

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
| Log network requests (off by default) | For development: writes the app's requests and responses, which contain your personal and health data, to the system log. |

Patches "off by default" can only be selected with **Expert mode** turned on in Morphe Manager's
settings.

**Doctolib assistant:** a companion app that searches Doctolib for free slots, with each
practitioner's next one, and notifies you when one of the practitioners you picked has a free slot
in the period you chose. Patch Doctolib (**Allow Doctolib assistant** is on by default) and install
the app from its [releases](https://github.com/smtgpm/doctolib-alerts/releases/latest): the app sends
no request of its own, everything goes through Doctolib, with your session when you are signed in.
I have no idea whether this can affect your Doctolib account: use it at your own risk. Step-by-step guide:
[doctolib-alerts](https://github.com/smtgpm/doctolib-alerts#installation).

Input is the `.apkm` bundle from APKMirror. The patched app no longer updates from the Play Store;
patch a newer version to update.

Details: [docs/doctolib.md](docs/doctolib.md) · New Doctolib version: [docs/UPDATING-doctolib.md](docs/UPDATING-doctolib.md)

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

Details: [docs/weatherpro.md](docs/weatherpro.md)

</details>

<details>
<summary><img src=".github/assets/icons/lemonde.png" alt="" height="36" align="center">&nbsp; <b>Le Monde</b> · 4 patches</summary>

| Patch | What it does |
|---|---|
| Remove ads | Removes the ads and sponsored content from the home page, the sections and the articles, and the full screen ad at launch. |
| Disable analytics and tracking | Turns off Amplitude, AppsFlyer, Piano, Firebase Analytics and Le Monde's own tracking, in the app and in the articles, and hides the advertising ID. |
| Add link to read full article under paywalls | Adds a button under the paywall of articles for subscribers that opens the article on archive.is. |
| Disable cookie notice | Never shows the cookie and consent notice. |

Subscriber-only articles stay locked; breaking news notifications still work. Input is the
`.apkm` bundle from APKMirror.

Details: [docs/lemonde.md](docs/lemonde.md)

</details>

<details>
<summary><img src=".github/assets/icons/balatro.png" alt="" height="36" align="center">&nbsp; <b>Balatro</b> (⚠️ AN1 cracked build only) · 5 patches</summary>

> [!CAUTION]
> **These patches only apply to the [cracked AN1 repack](https://an1.com/7388-balatro-apk.html) of Balatro**, not to the Play Store app:
> `balatro_1.9-an1.com.apk`, version 1.9 (build 48), signed `CN=A1, L=Lazyland, C=RU`,
> sha256 `1069415b3c419eff2593734df2ed4368979ff6c54298c77e12fcdc01edc819df`.
> No other file has been checked.

> [!WARNING]
> - **The AN1 build is pirated.** AN1 removed Google's anti-piracy protection (PairIP) and
>   re-signed the game. These patches don't undo that. Balatro is a paid game: buy it from
>   Playstack on Google Play.
> - The patches remove any trace of pirated source, and sandboxes the app from anything else 
>   (no internet acces, no permissions).
> - **It comes from an anonymous source.** The [security audit](docs/balatro-security-audit.md)
>   covers this exact file only. Any other download, even with the same name, may contain
>   something else.
> - **Your progress doesn't carry over.** The patched game never uses Google sign-in or cloud
>   saves. Saves exist only on the phone, and uninstalling the Play Store version to install
>   this one deletes its local data.
> - **No support.** These patches are not part of any release and won't be.

| Patch | What it does |
|---|---|
| Remove AN1 additions | Removes AN1's update checker, pop-up and string encryption. |
| Play offline without Google sign-in | No Play Games sign-in or cloud saves; saves stay on the phone. |
| Skip intro animation | Opens straight on the main menu. |
| Fast-forward scoring | A button that skips to the end of the scoring animation. |
| Sandbox (no network, no permissions) | Removes every permission but vibration, so the app cannot connect to anything. |

Details: [docs/balatro.md](docs/balatro.md) · Security audit: [docs/balatro-security-audit.md](docs/balatro-security-audit.md)

</details>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.11.0](https://github.com/smtgpm/morphe-patches-smtgpm/releases/tag/v1.11.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**30 patches** across **6 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Balatro (AN1 build)**](PATCHES.md#balatro-an1-build-complaystackbalatroandroid) | 5 | `1.9` | [`com.playstack.balatro.android`](https://play.google.com/store/apps/details?id=com.playstack.balatro.android) |
| 2 | [**Belote.com**](PATCHES.md#belotecom-comgameduellmobilebelote) | 9 | `2.12.9` | [`com.gameduell.mobile.belote`](https://play.google.com/store/apps/details?id=com.gameduell.mobile.belote) |
| 3 | [**Doctolib**](PATCHES.md#doctolib-frdoctolibwww) | 6 | `5.21.0` | [`fr.doctolib.www`](https://play.google.com/store/apps/details?id=fr.doctolib.www) |
| 4 | [**French Tarot**](PATCHES.md#french-tarot-comeryodsoftandroidcardstarotlite) | 2 | `3.3.2` | [`com.eryodsoft.android.cards.tarot.lite`](https://play.google.com/store/apps/details?id=com.eryodsoft.android.cards.tarot.lite) |
| 5 | [**Le Monde**](PATCHES.md#le-monde-comlemondeandroidapp) | 4 | `9.30` | [`com.lemonde.androidapp`](https://play.google.com/store/apps/details?id=com.lemonde.androidapp) |
| 6 | [**WeatherPro**](PATCHES.md#weatherpro-commgandroid) | 4 | `5.6.14` | [`com.mg.android`](https://play.google.com/store/apps/details?id=com.mg.android) |
<!-- PATCHES_END -->

> [!CAUTION]
> **Balatro: only the cracked AN1 repack** (`balatro_1.9-an1.com.apk`, sha256 `1069415b…c0df`), not
> the Play Store app the package link points to. The AN1 build is pirated and comes from an
> anonymous source: read the [warnings](#-patched-apps) in the Balatro section first.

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

## ⚠️ Disclaimer

Not affiliated with GameDuell, Eryod Soft, Doctolib or the Morphe project. Patching changes the
app and may break its terms of service. Use at your own risk.

With **Allow Doctolib assistant**, the Doctolib assistant app makes its checks through your Doctolib
app, with its session: while you are signed in, they are made as your account. I have no idea
whether Doctolib can notice them, or whether they can affect your account.

Licensed under the [GNU General Public License v3.0](LICENSE).
