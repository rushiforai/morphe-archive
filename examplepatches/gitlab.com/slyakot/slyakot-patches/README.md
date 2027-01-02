# Slyakot Patches

A personal [Morphe](https://morphe.software/) patch bundle covering several Android apps. Add this repository as a patch source in Morphe and the patches for every supported app appear together.

<a href="https://morphe.software/add-source?gitlab=slyakot/slyakot-patches">
  <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

[Getting started](#-getting-started) · [Supported patches](#-supported-patches) · [Report a problem or request a patch](#-report-a-problem-or-request-a-patch)

> This is an unofficial community project. It is not affiliated with or endorsed by Morphe, or by any of the app developers below, or by Google.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.12.0](https://gitlab.com/slyakot/slyakot-patches/-/releases/v1.12.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**149 patches** across **14 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**CBC Gem (Android TV)**](PATCHES.md#cbc-gem-android-tv-cacbcandroidcbctv) | 11 | `11.56.0.253300` | [`ca.cbc.android.cbctv`](https://play.google.com/store/apps/details?id=ca.cbc.android.cbctv) |
| 2 | [**CBC Gem: Movies, TV &amp; Live**](PATCHES.md#cbc-gem-movies-tv--live-cacbcandroidcbctv) | 15 | `11.56.0.253300` | [`ca.cbc.android.cbctv`](https://play.google.com/store/apps/details?id=ca.cbc.android.cbctv) |
| 3 | [**Child Growth Tracker**](PATCHES.md#child-growth-tracker-comabqappsourcechildgrowthtracker) | 6 | `A.2026.12.15`, `A.2026.11.12`, `A.2026.11.07` | [`com.abqappsource.childgrowthtracker`](https://play.google.com/store/apps/details?id=com.abqappsource.childgrowthtracker) |
| 4 | [**Codewords**](PATCHES.md#codewords-netlrstudioscodewords) | 3 | `4.12` | [`net.lrstudios.codewords`](https://play.google.com/store/apps/details?id=net.lrstudios.codewords) |
| 5 | [**LogicGames**](PATCHES.md#logicgames-comandreasabbatinilogicgamestk) | 12 | `1.2.4.2` | [`com.andreasabbatini.logicgamestk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgamestk) |
| 6 | [**LogicGames2**](PATCHES.md#logicgames2-comandreasabbatinilogicgames2tk) | 12 | `1.0.6.8` | [`com.andreasabbatini.logicgames2tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames2tk) |
| 7 | [**LogicGames3**](PATCHES.md#logicgames3-comandreasabbatinilogicgames3tk) | 12 | `1.0.4.1` | [`com.andreasabbatini.logicgames3tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames3tk) |
| 8 | [**LogicGames4**](PATCHES.md#logicgames4-comandreasabbatinilogicgames4tk) | 12 | `1.0.4.1` | [`com.andreasabbatini.logicgames4tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames4tk) |
| 9 | [**LogicGames5**](PATCHES.md#logicgames5-comandreasabbatinilogicgames5tk) | 12 | `1.0.3.9` | [`com.andreasabbatini.logicgames5tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames5tk) |
| 10 | [**Parks: Seasons**](PATCHES.md#parks-seasons-comandreasabbatiniparksseasons) | 12 | `1.0.9.4` | [`com.andreasabbatini.parksseasons`](https://play.google.com/store/apps/details?id=com.andreasabbatini.parksseasons) |
| 11 | [**The Weather Network**](PATCHES.md#the-weather-network-compelmorexweathereyeandroid) | 7 | `7.18.1.11215`, `8.0.0.12544` | [`com.pelmorex.WeatherEyeAndroid`](https://play.google.com/store/apps/details?id=com.pelmorex.WeatherEyeAndroid) |
| 12 | [**Town and Country**](PATCHES.md#town-and-country-comandreasabbatinitownandcountry) | 12 | `1.6.0.9` | [`com.andreasabbatini.townandcountry`](https://play.google.com/store/apps/details?id=com.andreasabbatini.townandcountry) |
| 13 | [**TuneIn Radio: Music &amp; Sports**](PATCHES.md#tunein-radio-music--sports-tuneinplayer) | 10 | `43.0.1`, `40.0` | [`tunein.player`](https://play.google.com/store/apps/details?id=tunein.player) |
| 14 | [**Unolingo**](PATCHES.md#unolingo-comequaziunolingo) | 13 | `1.9.8` | [`com.equazi.unolingo`](https://play.google.com/store/apps/details?id=com.equazi.unolingo) |
<!-- PATCHES_END -->

## 🚀 Getting started

You need [Morphe Manager](https://morphe.software/) (on your phone) or Morphe Desktop (on your computer), plus the original APK of the app you want to patch (a [supported version](#-supported-versions)).

1. **Add this patch source** using the button above, or in Morphe Manager add `https://gitlab.com/slyakot/slyakot-patches` as a patch source. You can also download the `.mpp` bundle from the [latest release](https://gitlab.com/slyakot/slyakot-patches/-/releases) and import it manually.
2. **Select your app's APK** in Morphe and enable the patches listed for that app below. The official **Clone app** patch is optional — enable it if you want the patched build installed alongside the original app instead of replacing it.
3. **Apply the patches and install** the APK Morphe produces.

Notes that apply to every app:

- Morphe accepts `.apk`, `.xapk`, `.apks` and `.apkm` files as input. A `.apk+` bundle is not recognised directly; repack its `base.apk` and splits into an `.xapk` first.
- A patched APK is signed with a different key than the Play Store build, so it will not install over the original app. Uninstall the original first — or use **Clone app** to keep both. To update a patched install later, patch with the same signing key (Morphe Manager reuses its key automatically).
- Only use [supported app versions](#-supported-versions). A newer app version may not be patchable yet until the patches are updated.

<details>
<summary><b>Morphe Desktop command line example</b></summary>

```bash
java -jar morphe-desktop.jar patch \
  -p patches-<version>.mpp -e "Unlock all puzzles" \
  -o=Unolingo_1.9.8_patched.apk \
  Unolingo_1.9.8.apk
```

</details>

## 📱 Supported patches

Tap an app to see its patches.

<details>
<summary><b>CBC Gem: Movies, TV &amp; Live</b> (<code>ca.cbc.android.cbctv</code>)</summary>

Supported versions: `11.56.0.253300`

- **`Remove ads`** — removes the video ads CBC Gem adds to programmes, clips, live TV and live events, and the ads shown when you pause. Ads that are part of a live broadcast itself remain. A free CBC account is still required to watch.
- **`Unlock 1080p and CBC News Network`** — offers the High (1080p) quality to free accounts, and removes the app's own Premium lock from CBC News Network and other Premium programmes. CBC's servers make the final decision for those programmes and may still refuse them; you then see CBC's Premium message. The 1080p quality does not depend on that decision.
- **`True black OLED`** — pure black (`#000000`) page backgrounds, top and bottom bars, show and episode lists, search, settings and splash screen instead of dark grey. Cards, dialogs and text fields stay dark grey so they remain visible.
- **`Block third-party trackers`** — stops Facebook, Google advertising, Kochava, Comscore, Conductrics, Adobe Analytics, Firebase Analytics and Crashlytics, and removes access to the advertising ID. Sign-in, watch history, resume position, favourites and notifications use CBC's own services and Airship, which are not blocked.
- **`Playback speed`** — adds a speed button (0.5x to 2x) next to the Cast button. Live streams always play at normal speed. On Android TV, press up while the player controls are showing.
- **`Picture-in-picture`** — a playing video keeps going in a small floating window, with a play/pause button, when you leave the app. Paused videos do not float.
- **`Remember video quality`** — remembers the quality you pick in the player separately for Wi-Fi and mobile data, and on Wi-Fi uses it from the start instead of building up to it. High (1080p) appears in the quality list only with the Unlock 1080p and CBC News Network patch.
- **`Remove "Are you still watching?"`** — the next episode keeps playing without the inactivity check.
- **`Custom skip lengths`** — rewind 10 seconds and skip ahead 30 seconds instead of 15. Choose other lengths (5 to 60 seconds) in [Patch settings](#patch-settings-in-cbc-gem). The number on the buttons changes too. On Android TV this sets the left and right buttons on the seek bar, and the remote's rewind and fast-forward buttons.
- **`Clean up the home screen`** — hides the large rotating carousel on Home. In [Patch settings](#patch-settings-in-cbc-gem) you can bring it back, hide any other row, or open the app on My Gem. Category pages keep their carousels.
- **`Hide Premium promotions`** — hides promo banners and Premium buttons. Premium programmes keep their Premium label, and you can still subscribe from My Gem.
- **`Hide the privacy notice`** — answers CBC's privacy notice with "no" to every optional use of your data (personalized content and advertising) instead of showing it. A choice you already made is kept, and you can change it any time under Privacy Preferences in the app. The phone app normally asks to send notifications right after the notice, so turn them on in Android's settings if you want them.
- **`No nags`** — no rating requests, tip bubbles or optional update reminders. A mandatory update still shows.
- **`Allow screen rotation`** — the whole app rotates, not only the player.
- **`Unlock the developer menu`** (off by default) — tap the version number at the bottom of Settings. Leave its server settings alone unless you know what they do. See the [developer menu reference](docs/cbcgem-developer-menu.md).

#### CBC Gem on Android TV

All patches above also support the Android TV app, except `Picture-in-picture`,
`Remember video quality`, `Allow screen rotation` and `Unlock the developer menu`.
`Unlock 1080p and CBC News Network` only unlocks News Network there, because the TV app has no quality
list. It is a different APK from the phone app, with the same version number.

**Morphe Manager's download link leads to the phone app, even on a TV.** To patch the TV app, use
Morphe Manager on the TV:

1. Install CBC Gem from Google Play on the TV.
2. In Morphe Manager, tap **Select other apps** at the top (not the CBC Gem card), then
   **Use installed app**, and pick CBC Gem. If you have the TV app's APK file, choose **Open APK file**
   instead.
3. Check that it says **11 patches**. A higher number means it is the phone app.
4. Uninstall the Google Play copy when asked, because the patched app has a different signature.

#### Patch settings in CBC Gem

Open **My Gem**, tap the settings gear, then **Patch settings**. On Android TV, open **My Gem** (or
**Sign in**) at the top and choose **Patch settings** at the top of the list. Every row that Home currently
offers has its own switch, so there is nothing to type. Changes apply straight away. The page
appears with either `Custom skip lengths` or `Clean up the home screen`.

</details>

<details>
<summary><b>Child Growth Tracker</b> (<code>com.abqappsource.childgrowthtracker</code>)</summary>

Supported versions: `A.2026.12.15`, `A.2026.11.12`, `A.2026.11.07`

- **`Unlock paid features`** — unlocks Ad-Free, Premium, Premium+ and Unlimited: unlimited plan limits, all growth curves, PDF reports, any number of home screen widgets (`A.2026.12.15`) and no ads. Every tier shows as owned, and the in-app upgrade store section is hidden (Play Billing cannot complete purchases in a re-signed build, so it would otherwise spin forever). Also skips the app's own signature check, which reports re-signed installs to the developer and can switch them to a trial mode limited to 1 child and 3 measurements.
- **`True black OLED`** — pure black (`#000000`) backgrounds in the dark theme and on home screen widgets, for OLED screens.
- **`Disable telemetry`** — keeps app analytics and crash reports off (both are on by default) and removes the advertising ID and ad measurement permissions. The two switches in Settings → Privacy settings stay off while this patch is applied.
- **`Skip review prompt`** — never asks how you like the app or to rate it on Google Play.
- **`Fix unexpected logouts`** — stops the app signing you out when its login check is interrupted, for example by closing the widget settings quickly.
- **`MicroG sign-in support`** (optional) — only needed if you sign in with Google through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) instead of Google Play services. The patched sign-in flow goes through MicroG, because a re-signed or cloned build fails Google's own sign-in with `[16] Account reauth failed`. To use it:
  1. Install MicroG 8.0.0 or newer (use the `arm64-v8a` APK on ARM64 phones) and open it once. It installs as a separate app, and MicroG RE 7 no longer works with this patch. If you have MicroG RE 7, keep it until MicroG 8 has copied your accounts and no other patched app needs it.
  2. Patch the app with **Clone app** (optional, from the official Morphe patches) + **Unlock paid features** + **MicroG sign-in support**.
  3. In the app, use **Account → Sign in with Google**; MicroG provides the account picker.
  4. If MicroG is not offered, enable its Google ID provider under Android Settings → Passwords & accounts → Preferred services, then reopen the app.
  5. Fallback: **Sign in with Email** (with “Forgot password” if your account was created with Google) works without MicroG.

</details>

<details>
<summary><b>Codewords</b> (<code>net.lrstudios.codewords</code>)</summary>

Supported versions: `4.12`

- **`Unlock all puzzles`** — every puzzle pack in Volumes 1–4 (7,100 puzzles in total, including all extension packs) is immediately available to play, with no purchases needed. Extension-pack puzzle data is downloaded from the developer's public pack server the first time a pack is opened, as it is for paying users. Existing puzzle progress is kept.
- **`Remove ads`** — removes the main-screen and puzzle-list banners, full-screen interstitials between games, and app-open ads, by making the app report the "Remove Ads" purchase as owned.
- **`True black OLED`** — adds a **True Black OLED** theme to Settings → Theme: the dark Nightlife theme with pure-black (`#000000`) window, puzzle and letter-pad backgrounds for OLED screens. Select it in Settings → Theme to turn it on (applies immediately, like the built-in themes); pick any other theme to turn it off. Off by default until selected.

</details>

<details>
<summary><b>LogicGames family</b> (<code>com.andreasabbatini.*</code>)</summary>

The same twelve patches apply to all seven apps:

- LogicGames (`com.andreasabbatini.logicgamestk`) — `1.2.4.2`
- LogicGames2 (`com.andreasabbatini.logicgames2tk`) — `1.0.6.8`
- LogicGames3 (`com.andreasabbatini.logicgames3tk`) — `1.0.4.1`
- LogicGames4 (`com.andreasabbatini.logicgames4tk`) — `1.0.4.1`
- LogicGames5 (`com.andreasabbatini.logicgames5tk`) — `1.0.3.9`
- Parks: Seasons (`com.andreasabbatini.parksseasons`) — `1.0.9.4`
- Town and Country (`com.andreasabbatini.townandcountry`) — `1.6.0.9`

- **`Remove ads`** — removes all ads (published on Google Play as *100 Logic Games - Time Killers*): disables Google Mobile Ads SDK initialisation, neutralises the banner, interstitial and rewarded and house-promo loading/showing paths, and disables the Mobile Ads auto-initialisation provider. It also removes the share/email buttons (and “Please share me!” text) from the main page, removes the first-visit “Tap … for Rules / for Hint” help labels that would otherwise stay in the empty ad slot, and fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, including lifting the first-launch page's button clear of the gesture bar.
- **`QoL tweaks`** — unlocks all puzzle sets and levels, removes review prompts, cross-promotions, cached news, Play Games sign-in, unused settings and level reveal delays, and stops configuration downloads. It also fixes dark backgrounds, clipped instructions, the ad-slot border, levels that relied on a downloaded configuration, buttons that ignored the first tap after an app update, and a Resume link that offered solved boards. **Settings → Hint wait** lets you choose instant hints (the default) or a delay of 1–8 minutes, independently of tap sounds. **Settings → Counters** shows or hides the timer and move counter. The game remembers both.
- **`True black OLED`** — pure black (`#000000`) window background instead of the Holo theme gradient found behind pages that do not paint their own background (such as the first-launch info page). The main and board pages already use pure black from the app's dark theme.
- **`Puzzle favorites and search`** — open the puzzle list (the grid button on a level page), search by name and tap a star to save a favorite.
- **`Next unsolved level`** — after solving a level, choose **Back** or **Next unsolved** below the board. The shortcut skips completed levels, wraps around and disappears when the set is complete. Includes **QoL tweaks**.
- **`Skip startup animations`** — positions the logo and menu buttons immediately and keeps the first-launch instructions.
- **`Skip puzzle loading animation`** — opens puzzles immediately. The game normally reveals the finished board tile by tile behind a loading icon, which takes seconds on larger boards.
- **`Puzzle page navigation`** — replaces **More** on the level pages with previous and next buttons, which wrap around. Tap the range between them (for example *37–72 of 220*) to jump to any page.
- **`Backup and restore progress`** — use **Settings → Progress** to export a ZIP of saved boards, solved levels, favorites and totals. Restore replaces progress after confirmation. Reopen the game and choose a level to continue. A backup only restores to the same app and version. Preferences such as sounds and hint timing stay on the device.
- **`Resume last puzzle`** (opt-in) — opens the last unfinished board on a cold start when the game offers Resume.
- **`Compact board layout`** (opt-in) — closes the empty space between the puzzle and controls while keeping quick input available. Includes **Remove ads**.
- **`Hide timer and move counter`** (opt-in) — starts with both counters hidden. **Settings → Counters** overrides this default without repatching. Hints stay visible and the game continues tracking time and moves.

</details>

<details>
<summary><b>The Weather Network</b> (<code>com.pelmorex.WeatherEyeAndroid</code>)</summary>

Supported versions: `7.18.1.11215`, `8.0.0.12544`

- **`Remove ads`** — removes the home-screen banner, the "Test Ad" ad slot and the "Ad-Free" upsell by reporting the app's RevenueCat `ad-free` entitlement as active. This patch also strips the PairIP packaging protection so the re-signed build can start.
  - **7.18.1.11215 (native):** replaces `libpairipcore.so` with a no-op stub, decrypts and relocates `libcomScore.so`, `libembrace-native.so` and `libquickjs.so`, restores the 1,462 PairIP-hidden strings at launch, and restores the app/SDK methods PairIP virtualized.
  - **8.0.0.12544 (React Native):** replaces `libpairipcore.so` with a no-op stub, applies the recovered `.data` plaintext patches to `libreactnative.so` and `libhermesvm.so`, restores the 1,464 PairIP-hidden strings at launch, and restores the 10 hidden-dex reflection trampolines and 20 `VMRunner` methods.
- **`Disable telemetry & tracking`** — disables the app's own telemetry reporters, Firebase Analytics, Performance, Crashlytics and In-App Messaging, Microsoft Clarity, comScore, Kochava, location breadcrumbs, Embrace, Marfeel Compass, Amazon APS, Prebid, Nimbus, Google Mobile Ads / AdServices, install-referrer lookups and (in 8.0) native diagnostic log uploads. Removes the advertising ID/AdsServices permissions and config, disables tracking providers/services/receivers and tracking widgets/Google Tag Manager in the manifest, and writes opt-out meta-data. Remote Config, FCM notifications, weather, maps and news/video playback are kept.
- **`Hide subscription & paywall`** — removes Remove Ads / subscription entry points and blocks RevenueCat paywalls and the Customer Center without granting or faking purchases. In 7.18 the drawer's Remove Ads row and ad-free banner are hidden and RevenueCat is not configured (pair with **`Remove ads`** to keep the ad-free entitlement); in 8.0 the Settings Remove Ads row and ad-free callouts are hidden, the paywall/customer-center activities close immediately, and the React Native paywall methods report `NOT_PRESENTED`.
- **`No nags`** — never shows the in-app review / Rate the App prompt, survey prompt, favourites primer, What's New sheet or Google Play update snackbar. In 8.0 the prompt hooks are patched directly in the Hermes bundle; marketing in-app messages are also disabled by **`Disable telemetry & tracking`**.
- **`Skip splash delay`** — 8.0 only: opens the app as soon as it has loaded instead of always showing the logo for at least 1.7 seconds.
- **`Skip privacy consent prompt`** — skips the Didomi privacy consent notice and, when no choice is stored yet, records "disagree to all" for optional purposes so no tracking vendors are enabled. Existing choices (including changes made in the app's privacy settings) are kept.
- **`Patch settings`** — adds a **Patch settings** entry to the app's Settings screen with in-app toggles (saved locally, applied after tapping **Restart app**):
  - **Weather-only mode** (off by default) — hides the News and Video tabs and the home News card, and opens Weather for News/Video deep links.
  - **True black OLED** (off by default) — forces dark mode and pure black backgrounds while keeping alert and weather-status colours.
  - **Dark grey tiles** (on by default, used with True black OLED) — keeps tiles dark grey so they stand out from the black background. Turn it off for pure black tiles. In 7.18 the current-conditions and Monthly cards are always black.
  - **Sky on the home page** (8.0 only, off by default, used with True black OLED) — shows the sky at the top of the home page, fading into black.

> ℹ️ 8.0 ships arm64-v8a native libraries only; use the arm64-v8a APKPure `.xapk`. x86_64 emulators need arm64 translation and an ABI workaround to load it.

</details>

<details>
<summary><b>TuneIn Radio: Music &amp; Sports</b> (<code>tunein.player</code>)</summary>

Supported versions: `43.0.1`, `40.0`

- **`Unlock Premium`** — makes the app report an active Premium subscription: premium UI, no upsells, and ad gating based on the subscribed state (including disabling `AdRanker` banner/interstitial rankings even without the telemetry patch), strips TuneIn's server-side `is_preroll` audio ad streams from tune and preload responses, and avoids broadcaster AdSwizz AIS / SSAI pre-roll stitching on `*.leanstream.co` and related relays. Works on 43.0.1 and 40.0. On 43.0.1: the PREMIUM bottom-navigation tab, Home premium/upsell prompts, premium upsell screens and premium-only browse sections are hidden/removed. On 40.0: device-tested with no preroll or banner ads on free stations. Premium streams (and live on-air radio commercial breaks) are controlled server-side regardless of the client-side unlock.
- **`True black OLED`** — pure-black (`#000000`) dark-theme background, toolbar, bottom navigation, surfaces and splash screen instead of TuneIn's dark navy, and defaults **Settings → Display** to follow the device's Light/Dark setting so dark-mode phones get OLED black out of the box (still configurable in Settings). **Settings → Patch settings → True black OLED** switches between pure black (default) and TuneIn's original dark navy.
- **`Station home shortcuts`** — adds "Add to Home screen" to the Now Playing overflow menu; it pins a home-screen shortcut (Android 8+) with the station's artwork composited cleanly inside the adaptive icon safe zone that opens TuneIn already tuned to the playing station.
- **`Skip walls & prompts`** — skips unprompted sign-in registration walls (startup onboarding, play, and favorite prompts) while keeping **Profile → LOGIN / SIGN UP** working for manual sign-in, disables TuneIn's in-app update prompts so the supported versions keep working, never shows the rate-this-app prompt, removes the splash delay, and auto-plays the last station immediately in the background on launch with no continue-listening card (respects the Autoplay toggle in Settings).
- **`Block telemetry & tracking`** — disables TuneIn's own event, metric, listening-time, stream-status, and attribution reporting; disables third-party analytics, crash, consent, attribution, ad-verification, and ad SDKs (Comscore, Bugsnag, Crashlytics, Firebase Analytics & Sessions, Braze, Branch.io, Lotame, OneTrust CMP, OM SDK, AdSwizz, Amazon APS, AppLovin MAX, MobileFuse, Google Mobile Ads, Facebook SDK / App Events, AdServices Measurement); disables ad/crash/measurement auto-init components in the manifest; and strips Advertising ID and ad-targeting parameters (`gaid`, `is_lat=1`, `paln`, `ppid`, `ads.targeting.idl`) while keeping location (`latlon`) intact for Local Radio.
- **`Unlock developer settings`** — adds a **Developer settings** switch (off by default) to **Settings → Patch settings**. Turning it on shows TuneIn's hidden Developer Settings section at the bottom of Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API monitor, partner-setting overrides, and stream/device diagnostics) without changing production endpoints or debug crash behaviour.
- **`Start tab`** — **Settings → Patch settings → Start tab** opens TuneIn on Library, Radio or Search instead of Home (default). Back still leads to Home.
- **`Hide Home rows`** — **Settings → Patch settings → Hide Home rows** lists the rows of each Home tab; ticked rows (for example the big banners) are removed from Home.
- **`Keep screen on in player`** — adds a switch (off by default) that stops the screen from turning off while the full-screen player is open.
- **`Sleep timer options`** — adds a "Custom…" length, from 1 minute to almost 13 hours, to the sleep timer list, and a **Sleep timer fade-out** switch (off by default) in **Settings → Patch settings** that lowers the volume gradually over the timer's last minute without changing the phone's volume.

> ℹ️ **About 43.0.1 and PairIP.** TuneIn 43.0.1 ships wrapped in PairIP, which normally stops a re-signed APK from starting. The bundle's internal PairIP handling neutralises TuneIn's startup/license checks, restores the 1,495 hidden strings, reconstructs application initialisation and replaces the virtualised wrappers, so a re-signed 43.0.1 starts and runs normally. `43.0.1` and `40.0` are the supported versions; later 41+ releases are not tested. TuneIn's servers may still refuse older clients, and premium streams that the servers verify (e.g. some commercial-free sports/audiobook streams) may be refused regardless.

</details>

<details>
<summary><b>Unolingo</b> (<code>com.equazi.unolingo</code>)</summary>

Supported versions: `1.9.8`

Enabled by default

- **`Unlock all puzzles`** — makes all 1,472 bundled puzzles available, including the introduction, Series 1–9 and bonus packs. Existing progress is preserved. Launches skip catalog writes once everything is available.
- **`Fix next puzzle navigation`** — continues with an unfinished puzzle at the same difficulty, wrapping around before looking at other levels.
- **`Autosave progress`** — saves after moves, deletions, hints and audits, including during replays.
- **`Hide shop and purchase prompts`** — removes Shop and Get more puzzles buttons and the end-of-list purchase prompt.
- **`Remove promotional content`** — hides the Facebook, referral and Other applications buttons and suppresses rating reminders.
- **`Disable telemetry`** — stops Unolingo event reporting and Firebase Analytics, Crashlytics and Performance Monitoring initialization.

Optional patches

- **`Dark theme`** — applies slate backgrounds and high-contrast board, keyboard and hint colors.
- **`Random puzzle`** — opens a random unfinished puzzle from the difficulty screen, with a choice of star rating.
- **`Puzzle filters`** — selects a series, intro or bonus pack and a progress state above each puzzle list. An explicit progress filter overrides Hide completed.
- **`Undo and redo`** — keeps up to 100 board edits for the current play session. Hint and audit time penalties remain.
- **`Skip confirmation dialogs`** — applies Hint and Audit immediately, retaining reset confirmation.
- **`Backup and restore progress`** — use **Settings → Export progress** to save a JSON file with puzzle history and replays. **Restore progress** replaces progress for the puzzles in that file after confirmation. Other puzzles are kept. Export before uninstalling or changing signing keys.
- **`Skip introductory screens`** — skips release announcements and automatic tutorials while keeping Info available.

</details>

## 📋 Supported versions

Patches are matched to specific app versions (an app update can rename the code a patch relies on), so each app lists every version that has been tested:

<details>
<summary><b>Show versions, version codes and APK types</b></summary>

| App | Supported versions (version code) | Input |
| --- | --- | --- |
| CBC Gem | `11.56.0.253300` (220253300) | APKPure `.xapk` (arm64-v8a splits) |
| Child Growth Tracker | `A.2026.12.15` (474), `A.2026.11.12` (463), `A.2026.11.07` (462) | APK/XAPK/APKM — arm64-v8a XAPK for `A.2026.12.15`; arm64-v8a bundle recommended for `A.2026.11.12` (APKPure XAPK is x86-only); `A.2026.11.07` XAPK is armeabi-v7a |
| Codewords | `4.12` (101) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames | `1.2.4.2` (1242) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames2 | `1.0.6.8` (1068) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames3 | `1.0.4.1` (1041) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames4 | `1.0.4.1` (1041) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames5 | `1.0.3.9` (1039) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| Parks: Seasons | `1.0.9.4` (1094) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| Town and Country | `1.6.0.9` (1609) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| The Weather Network | `7.18.1.11215` (11215), `8.0.0.12544` (12544) | APKPure `.xapk` (arm64-v8a splits) |
| TuneIn Radio | `43.0.1` (292431), `40.0` (285026) | `43.0.1` `.xapk` (arm64-v8a; x86_64 also tested) — `40.0` APKMirror `.apkm` (arm64) |
| Unolingo | `1.9.8` (85) | Plain APK |

All Child Growth Tracker bundles sampled carry the developer signature `6052F40276DBF50187AA2413E01BDABC5CAD43A4` (`CN=Tyler Voskuilen, O=ABQ App Source`). LogicGames 1.2.4.2 carries `CC20E9E74030AC7A72A9483E531E77271DDBAC6B` (`CN=Andrea Sabbatini`). CBC Gem 11.56.0.253300 carries `A5BB3D1602F847D0937AA32D409536FB5B5D7899` (`CN=CBC Mobile, OU=DP, O=MOT, L=Toronto, ST=ON, C=CA`).

</details>

## ⚠️ Notes and limitations

- These patches change the app's local behaviour only. Features that a developer's server verifies (for example cloud-sync entitlements, some premium streams, or Play Integrity / Firebase App Check) may still be limited or fail on a re-signed or cloned build.
- Google Play Billing purchases cannot complete in patched builds; the patches do not need them.
- Please don't redistribute patched APKs — share this patch bundle/source instead.
- Only use this where it is legal for you and consistent with each app's terms.

## 🐛 Report a problem or request a patch

Search the [existing issues](https://gitlab.com/slyakot/slyakot-patches/-/work_items) first, then open a new one with the template that fits. You need a free GitLab account.

- **[Report a bug](https://gitlab.com/slyakot/slyakot-patches/-/work_items/new?description_template=Bug%20report)**: a patch fails to apply, or the patched app misbehaves.
- **[Request a patch](https://gitlab.com/slyakot/slyakot-patches/-/work_items/new?description_template=Patch%20request)**: a new patch or option for a supported app.
- **[Request an app](https://gitlab.com/slyakot/slyakot-patches/-/work_items/new?description_template=App%20request)**: patches for an app that is not listed here.

For bugs, include the app version, the patch bundle version, your Android version and the Morphe log if patching failed. Issues are public, so remove personal details from logs and screenshots, and do not attach APK files.

New versions of supported apps are checked for daily, so you do not need to report them.

## 🧑‍💻 Maintainers

Building new patches, updating them for new app releases, and the daily update-checker setup are documented in [UPDATE.md](UPDATE.md).

## 📜 License

Slyakot Patches are licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
