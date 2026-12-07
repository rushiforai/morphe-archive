<h1>
  🧩 rimixyz Morphe Patches
  <a href="README.pt-BR.md"><img align="right" src="https://img.shields.io/badge/Portugu%C3%AAs%20(BR)-009C3B?style=flat-square" alt="Português (BR)"></a>
</h1>

<p align="left">
  <a href="https://github.com/rimixyz/morphe-patches/releases/latest">
    <img src="https://img.shields.io/github/v/release/rimixyz/morphe-patches?label=latest&color=2962FF&style=flat-square" alt="Latest Release">
  </a>
  <a href="https://github.com/rimixyz/morphe-patches/blob/main/LICENSE">
    <img src="https://img.shields.io/github/license/rimixyz/morphe-patches?color=0F9D58&style=flat-square" alt="License">
  </a>
  <img src="https://img.shields.io/badge/Made%20in-Brazil-009C3B?style=flat-square" alt="Made in Brazil">
</p>

Personal collection of patches for [Morphe](https://morphe.software).

## ❓ About

**Made for myself, shared for everyone:** Everything here starts as something I wanted for my own phone — daily apps I use and games I'm playing or revisiting. If it helps you too, enjoy! Updates happen whenever I feel like it, with no fixed schedules or guarantees.

> [!NOTE]
> **100% AI-crafted & tested before release:** Every patch in this repository is 100% created with AI, and is tested on a real device until it works properly before being released to `main`.

## 📲 How to use

Click the button below to add this source directly in **Morphe Manager**, or paste the repository URL manually: `https://github.com/rimixyz/morphe-patches`

<a href="https://morphe.software/add-source?github=rimixyz/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

**Release channels:**
- **`main` (Stable):** patches tested on a real device and ready for everyday use.
- **`dev` (Pre-release):** work-in-progress updates or larger changes being tested before promoting to `main`.
- **🧪 Experimental:** app targets still under investigation — may be incomplete, unstable, or removed at any time.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.11.0](https://github.com/rimixyz/morphe-patches/releases/tag/v1.11.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;54 patches total
<details>
<summary>📦 HabitNow&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.habitnow`

**🎯 Supported versions:**

| 2.5.5 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass PairIP protection](#bypass-pairip-protection) | Restores the obfuscated runtime values and disables the PairIP virtual machine. |  |
| [Disable analytics and tracking](#disable-analytics-and-tracking) | Disables Firebase Analytics and Crashlytics collection and removes advertising ID permissions. |  |
| [Unlock premium](#unlock-premium) | Grants the local premium state the app reads for its paid features. |  |

</details>

<details>
<summary>📦 New Star Soccer&nbsp;&nbsp;•&nbsp;&nbsp;11 patches</summary>
<br>

**Package name:** `com.newstargames.newstarsoccer`

**🎯 Supported versions:**

| 4.34 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Convert IAP items to Star Bux](#convert-iap-items-to-star-bux) | Converts real-money boots, Super NRG drinks, and Pro/Expert agents and trainers into Star Bux purchases in both modern and classic UI, and replaces the dead Buy Bux redirect with an in-game insufficient-funds banner. |  |
| [Disable Google Play Games](#disable-google-play-games) | Disables broken Google Play Games auto-sign-in on re-signed APKs and hides the dead Play Games button on the Career screen (modern and classic UI). |  |
| [Disable ads](#disable-ads) | Blocks AdMob and DT Exchange/Fyber interstitial ads, removes the built-in promo interstitial, and hides the promotional "Games we like" button while keeping opt-in rewarded videos. |  |
| [Disable analytics and tracking](#disable-analytics-and-tracking) | Disables Firebase Analytics, Flurry analytics and startup measurement, and removes Advertising ID permissions. |  |
| [Disable remote config and cloud overrides](#disable-remote-config-and-cloud-overrides) | Freezes the in-game Cloud/DLC/Cohort override system so remote updates and cached DLC files can never overwrite local patched assets or TweakValues, and speeds up startup. |  |
| [Disable retention notifications](#disable-retention-notifications) | Prevents the game from scheduling local "come back and play" reminder notifications whenever it goes to the background. |  |
| [Enhanced replays and MP4/GIF export](#enhanced-replays-and-mp4-gif-export) | Adds a Replay Studio button during goal replays to customize playback speed, loop, slow-mo overlays, all-chance replays, and export clean HUD-free MP4 videos or animated GIFs. |  |
| [Fix text input backspace](#fix-text-input-backspace) | Fixes backspace when typing names in the game by using the in-game keyboard, which has a working delete button. |  |
| [Retro season selector](#retro-season-selector) | Prompts to choose a historical club database (2011–2026) bundled in the APK whenever you start a new career. Existing careers are unaffected. |  |
| [Save backup and restore](#save-backup-and-restore) | Adds a Backup button to the Career screen (modern and classic UI) to export and restore your full save via the system file picker, with automatic rollback protection. |  |
| [Unlock Pro features](#unlock-pro-features) | Unlocks the Pro license, ad removal, pitches/weather and special balls by setting the local license flags the game checks. |  |

</details>

<details>
<summary>📦 CleanX&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.xstudios.cleanx`

**🎯 Supported versions:**

| 1.0.10 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable PairIP license check](#disable-pairip-license-check) | Neutralizes the PairIP license check so the re-signed APK can start, without removing its components. |  |
| [Hide trial banner](#hide-trial-banner) | Hides the free-trial upsell pill on the home screen and the pro card in Settings. |  |
| [Unlock premium](#unlock-premium) | Grants the local premium state the app reads for its paywall and gated features (deleting photos, videos, apps, contacts and emails, swipe clean, video compression). |  |

</details>

<details>
<summary>📦 MyTherapy&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**Package name:** `eu.smartpatient.mytherapy`

**🎯 Supported versions:**

| 4.18.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable PairIP license check](#disable-pairip-license-check) | Neutralizes the PairIP license check so the re-signed APK can start, without removing its components. |  |
| [Disable all ads](#disable-all-ads) | Blocks all ad formats (banner, native, interstitial and rewarded), stops Mobile Ads/mediation SDK initialization, and skips UMP ad consent prompts. |  |
| [Disable analytics and tracking](#disable-analytics-and-tracking) | Disables Firebase Analytics, AppsFlyer attribution, Sentry diagnostics, internal analytics tracking, and removes Advertising ID permissions. |  |
| [Local backup and restore](#local-backup-and-restore) | Adds a Local Backup & Restore item to Settings to export/restore local .zip backups (with automatic rollback) and import official MyTherapy Archive CSV history. |  |
| [Unlock Plus benefits](#unlock-plus-benefits) | Grants the local Plus state the app reads for ad-free access, extra calendar days and the PDF entry point. |  |

</details>

<details>
<summary>📦 Recover Deleted Messages&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `recover.deleted.messages.business.messagerecovery`

**🎯 Supported versions:**

| 1.0.30 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable PairIP license check](#disable-pairip-license-check) | Neutralizes the PairIP license check so the re-signed APK can start, without removing its components. |  |
| [Unlock premium](#unlock-premium) | Grants the local premium state the app reads for the VIP paywall and the paid remove-ads entitlement. |  |

</details>

<details>
<summary>📦 XRecorder&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**Package name:** `videoeditor.videorecorder.screenrecorder`

**🎯 Supported versions:**

| 2.5.6.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads](#disable-ads) | Blocks ads that appear when opening XRecorder. |  |
| [Disable analytics and tracking](#disable-analytics-and-tracking) | Disables Firebase Analytics, Crashlytics, and advertising ID permissions. |  |
| [Disable receipt upload](#disable-receipt-upload) | Blocks subscription token uploads. Server-side entitlements stay unchanged. |  |
| [Disable remote config](#disable-remote-config) | Blocks Firebase Remote Config overrides for ads and the server address. |  |
| [Unlock Pro](#unlock-pro) | Unlocks local Pro tools and ad-free mode. AI and credits still require server validation. Known issue: the Edit tab closed during testing on a Galaxy A15. |  |

</details>

<details>
<summary>📦 Auto Clicker&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.truedevelopersstudio.automatictap.autoclicker`

**🎯 Supported versions:**

| 2.3.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads and tracking](#disable-ads-and-tracking) | Blocks ads, analytics, crash reporting, and advertising ID access. Auto Clicker requires Accessibility. |  |
| [Unlock Pro](#unlock-pro) | Unlocks local Pro features and removes ads. Enable Auto Clicker in Accessibility. On Android 17, use Allow restricted settings in the app info menu first if needed. |  |

</details>

<details>
<summary>📦 Notisave&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**Package name:** `com.tenqube.notisave`

**🎯 Supported versions:**

| 274.1.3.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads and tracking](#disable-ads-and-tracking) | Blocks ads, disables Blytics, Singular, Firebase Analytics and AppMetrica activation, and prevents Advertising ID lookups. |  |
| [Translate to Brazilian Portuguese](#translate-to-brazilian-portuguese) | Adds Brazilian Portuguese translations for Notisave when the device language is Portuguese (Brazil). |  |
| [Unlock premium](#unlock-premium) | Grants the local premium state the app reads for its paywall, VIP support, settings locks and ad-free UI. |  |

</details>

<details>
<summary>📦 17TRACK&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `yqtrack.app`

**🎯 Supported versions:**

| 3.1.6896.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable ads and tracking](#disable-ads-and-tracking) | Blocks all AdMob and Flutter Google Mobile Ads formats, hides the 'Deals' tab and campaign promos, disables Firebase Analytics, Crashlytics, and Facebook SDK auto-tracking, and removes Advertising ID permissions. |  |
| [Fix Firebase after re-signing](#fix-firebase-after-re-signing) | Restores the original certificate SHA-1 so Firebase Auth (Google login) and push notifications keep working after the APK is re-signed. |  |

</details>

<details>
<summary>📦 Auto Clicker (for Games)&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `autoclicker.clicker.autoclickerapp.autoclickerforgames`

**🎯 Supported versions:**

| 1.4.9 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable integrity check](#disable-integrity-check) | Prevents the splash-screen integrity dialog ("corrupted file") on patched builds. |  |
| [Remove Ads](#remove-ads) | Grants the paid remove-ads entitlement the app reads locally (no purchase required). |  |

</details>

<details>
<summary>📦 POCO Launcher&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `com.mi.android.globallauncher`

**🎯 Supported versions:**

| RELEASE-7.50.06.2599-10091027 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Enable non-Xiaomi device compatibility](#enable-non-xiaomi-device-compatibility) | Enables rootless POCO Launcher on non-Xiaomi Android 14+ devices with native widgets, badges, hidden apps, gestures, icon/label customization, double-tap to lock, and battery optimization. |  |

</details>

<details>
<summary>📦 YourLife Simulator&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**Package name:** `com.holandastudios.yourlife`

**🎯 Supported versions:**

| 1.1.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Free store](#free-store) | Makes every store item free: Play purchases are granted locally without a real purchase, and diamond-priced items skip the balance check and server confirmation. Do not combine with Remove paid content — choose one profile. |  |
| [Remove login](#remove-login) | Skips the account sign-in gate so the game opens without a Firebase account (intro and character creation entry are bypassed too; cloud save by account will not resolve). |  |
| [Remove paid content](#remove-paid-content) | Raw game: empties the store, disables Play and diamond purchases, and stops rewarded ads. Paid content stays locked instead of being granted. Do not combine with Unlock premium or Free store. |  |
| [Unlock all trips](#unlock-all-trips) | Counts every trip as owned, raising the passport stamps and the shop prestige travel score. Do not combine with Remove paid content. |  |
| [Unlock premium](#unlock-premium) | Unlocks the paid states the app checks locally: ad-free and rewarded ads (no-ads product and forever pass), double speed forever, and owned fin packs. Do not combine with Remove paid content — choose one profile. |  |

</details>

<details>
<summary>📦 The Couple (Days in Love)&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.ibillstudio.thedaycouple`

**🎯 Supported versions:**

| v4.0.11 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide trial dialog](#hide-trial-dialog) | Hides the subscription free-trial dialog shown when entering the app. |  |
| [Unlock premium](#unlock-premium) | Unlocks the Premium and Premium Plus states the app checks locally, including legacy feature gates and the digital album quota. |  |

</details>

<details>
<summary>📦 Wrestling Revolution&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `air.WRCareer`

**🎯 Supported versions:**

| 2.150.64 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Remove Yodo1 ads and analytics](#remove-yodo1-ads-and-analytics) | Suppresses Yodo1 MAS banners, interstitials, rewarded videos, app-open ads (including SDK init preloads), and stops the bundled ThinkingData analytics tracker (c1.yodo1.com). Rewarded flows still grant their in-game reward. |  |
| [Unlock Pro](#unlock-pro) | Grants the Pro license locally by injecting a synthetic purchase into the Distriqt billing events. Unlocks the editor and the full career content. |  |

</details>

<details>
<summary>📦 The Day Before&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `com.aboutjsp.thedaybefore`

**🎯 Supported versions:**

| v5.3.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Remove ads](#remove-ads) | Removes ads by forcing the local remove-ads state that the app checks (sold separately as a one-time purchase). |  |
| [Unlock premium](#unlock-premium) | Unlocks the premium subscription state (basic entitlement) the app checks through RevenueCat. |  |

</details>

<details>
<summary>📦 Libra Weight Manager&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `net.cachapa.libra`

**🎯 Supported versions:**

| 4.9.17 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro](#unlock-pro) | Grants the Pro entitlement locally (including ad-free) by marking the RevenueCat entitlements as active. |  |

</details>

<details>
<summary>📦 Daylio&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `net.daylio`

**🎯 Supported versions:**

| 1.72.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock premium](#unlock-premium) | Unlocks all premium features in Daylio by forcing the local premium state the app checks. |  |

</details>

<details>
<summary>📦 Video Downloader&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**Package name:** `video.downloader.videodownloader.tube`

**🎯 Supported versions:**

| 1.49.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock premium](#unlock-premium) | Grants the local premium/ad-free entitlement state the app reads (VIP banner locked until payment). |  |

</details>

<details>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Spoof install source](#spoof-install-source) | Makes the app think it was installed from Google Play. Useful when an app blocks features because it detects a sideloaded install. | • Store to impersonate |

</details>

<!-- PATCHES_END -->

<details>
<summary>🛠️ Building locally (for developers)</summary>
<br>

- Requires **Java 21** and GitHub Packages credentials with `read:packages` scope:
  - Set `GITHUB_ACTOR` and `GITHUB_TOKEN` environment variables, **or**
  - Add `gpr.user=<username>` and `gpr.key=<token>` to your user-level `~/.gradle/gradle.properties` (never commit tokens to the repository's `gradle.properties`).
- Run `./gradlew buildAndroid`
- The built `.mpp` bundle is generated at `patches/build/libs/patches-*.mpp`
- Patch using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

</details>

## 📜 License

rimixyz Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE).
