# Slyakot Patches

A personal [Morphe](https://morphe.software/) patch bundle covering several Android apps. Add this repository as a patch source in Morphe and the patches for every supported app appear together.

<a href="https://morphe.software/add-source?gitlab=slyakot/slyakot-patches">
  <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> This is an unofficial community project. It is not affiliated with or endorsed by Morphe, or by any of the app developers below, or by Google.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.9.0-dev.9](https://gitlab.com/slyakot/slyakot-patches/-/releases/v1.9.0-dev.9)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**112 patches** across **11 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Child Growth Tracker**](PATCHES.md#child-growth-tracker-comabqappsourcechildgrowthtracker) | 6 | `A.2026.12.15`, `A.2026.11.12`, `A.2026.11.07` | [`com.abqappsource.childgrowthtracker`](https://play.google.com/store/apps/details?id=com.abqappsource.childgrowthtracker) |
| 2 | [**Codewords**](PATCHES.md#codewords-netlrstudioscodewords) | 3 | `4.12` | [`net.lrstudios.codewords`](https://play.google.com/store/apps/details?id=net.lrstudios.codewords) |
| 3 | [**LogicGames**](PATCHES.md#logicgames-comandreasabbatinilogicgamestk) | 12 | `1.2.4.2` | [`com.andreasabbatini.logicgamestk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgamestk) |
| 4 | [**LogicGames2**](PATCHES.md#logicgames2-comandreasabbatinilogicgames2tk) | 12 | `1.0.6.8` | [`com.andreasabbatini.logicgames2tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames2tk) |
| 5 | [**LogicGames3**](PATCHES.md#logicgames3-comandreasabbatinilogicgames3tk) | 12 | `1.0.4.1` | [`com.andreasabbatini.logicgames3tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames3tk) |
| 6 | [**LogicGames4**](PATCHES.md#logicgames4-comandreasabbatinilogicgames4tk) | 12 | `1.0.4.1` | [`com.andreasabbatini.logicgames4tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames4tk) |
| 7 | [**LogicGames5**](PATCHES.md#logicgames5-comandreasabbatinilogicgames5tk) | 12 | `1.0.3.9` | [`com.andreasabbatini.logicgames5tk`](https://play.google.com/store/apps/details?id=com.andreasabbatini.logicgames5tk) |
| 8 | [**Parks: Seasons**](PATCHES.md#parks-seasons-comandreasabbatiniparksseasons) | 12 | `1.0.9.4` | [`com.andreasabbatini.parksseasons`](https://play.google.com/store/apps/details?id=com.andreasabbatini.parksseasons) |
| 9 | [**Town and Country**](PATCHES.md#town-and-country-comandreasabbatinitownandcountry) | 12 | `1.6.0.9` | [`com.andreasabbatini.townandcountry`](https://play.google.com/store/apps/details?id=com.andreasabbatini.townandcountry) |
| 10 | [**TuneIn Radio: Music &amp; Sports**](PATCHES.md#tunein-radio-music--sports-tuneinplayer) | 6 | `40.0` | [`tunein.player`](https://play.google.com/store/apps/details?id=tunein.player) |
| 11 | [**Unolingo**](PATCHES.md#unolingo-comequaziunolingo) | 13 | `1.9.8` | [`com.equazi.unolingo`](https://play.google.com/store/apps/details?id=com.equazi.unolingo) |
<!-- PATCHES_END -->

## 🚀 Getting started

You need [Morphe Manager](https://morphe.software/) (on your phone) or Morphe Desktop (on your computer), plus the original APK of the app you want to patch (a supported version — see the table below).

1. **Add this patch source** using the button above, or in Morphe Manager add `https://gitlab.com/slyakot/slyakot-patches` as a patch source. You can also download the `.mpp` bundle from the [latest release](https://gitlab.com/slyakot/slyakot-patches/-/releases) and import it manually.
2. **Select your app's APK** in Morphe and enable the patches listed for that app below. The official **Clone app** patch is optional — enable it if you want the patched build installed alongside the original app instead of replacing it.
3. **Apply the patches and install** the APK Morphe produces.

Notes that apply to every app:

- Morphe accepts `.apk`, `.xapk`, `.apks` and `.apkm` files as input. A `.apk+` bundle is not recognised directly; repack its `base.apk` and splits into an `.xapk` first.
- A patched APK is signed with a different key than the Play Store build, so it will not install over the original app. Uninstall the original first — or use **Clone app** to keep both. To update a patched install later, patch with the same signing key (Morphe Manager reuses its key automatically).
- Only use supported app versions (table below). A newer app version may not be patchable yet until the patches are updated.

With Morphe Desktop, the same applies from the command line, for example:

```bash
java -jar morphe-desktop.jar patch \
  -p patches-<version>.mpp -e "Unlock all puzzles" \
  -o=Unolingo_1.9.8_patched.apk \
  Unolingo_1.9.8.apk
```

## 📱 Supported patches

### Child Growth Tracker (`com.abqappsource.childgrowthtracker`)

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

### Codewords (`net.lrstudios.codewords`)

Supported versions: `4.12`

- **`Unlock all puzzles`** — every puzzle pack in Volumes 1–4 (7,100 puzzles in total, including all extension packs) is immediately available to play, with no purchases needed. Extension-pack puzzle data is downloaded from the developer's public pack server the first time a pack is opened, as it is for paying users. Existing puzzle progress is kept.
- **`Remove ads`** — removes the main-screen and puzzle-list banners, full-screen interstitials between games, and app-open ads, by making the app report the "Remove Ads" purchase as owned.
- **`True black OLED`** — adds a **True Black OLED** theme to Settings → Theme: the dark Nightlife theme with pure-black (`#000000`) window, puzzle and letter-pad backgrounds for OLED screens. Select it in Settings → Theme to turn it on (applies immediately, like the built-in themes); pick any other theme to turn it off. Off by default until selected.

### LogicGames family (`com.andreasabbatini.*`)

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

### TuneIn Radio: Music & Sports (`tunein.player`)

Supported versions: `40.0`

- **`Unlock Premium`** — makes the app report an active Premium subscription: premium UI, no upsells, and ad gating based on the subscribed state (including disabling `AdRanker` banner/interstitial rankings even without the telemetry patch), strips TuneIn's server-side `is_preroll` audio ad streams from tune and preload responses, and avoids broadcaster AdSwizz AIS / SSAI pre-roll stitching on `*.leanstream.co` and related relays. Device-tested on 40.0: no preroll or banner ads on free stations, premium upsell screens (first-play splash, pay pages) are suppressed, the Home premium banner (a server-driven compact prompt cell) and the PREMIUM bottom-navigation tab are hidden, and premium-only browse sections (whose items all require a subscription) are removed. Premium streams (and live on-air radio commercial breaks) are controlled server-side regardless of the client-side unlock.
- **`True black OLED`** — pure-black (`#000000`) dark-theme background, toolbar, bottom navigation, surfaces and splash screen instead of TuneIn's dark navy, and defaults **Settings → Display** to follow the device's Light/Dark setting so dark-mode phones get OLED black out of the box (still configurable in Settings).
- **`Station home shortcuts`** — adds "Add to Home screen" to the Now Playing overflow menu; it pins a home-screen shortcut (Android 8+) with the station's artwork composited cleanly inside the adaptive icon safe zone that opens TuneIn already tuned to the playing station.
- **`Skip walls & prompts`** — skips unprompted sign-in registration walls (startup onboarding, play, and favorite prompts) while keeping **Profile → LOGIN / SIGN UP** working for manual sign-in, disables TuneIn's in-app update prompts so this older version keeps working, never shows the rate-this-app prompt, removes the splash delay, and auto-plays the last station immediately in the background on launch with no continue-listening card (respects the Autoplay toggle in Settings).
- **`Block telemetry & tracking`** — disables TuneIn's own event, metric, listening-time, stream-status, and attribution reporting; disables third-party analytics, crash, consent, attribution, ad-verification, and ad SDKs (Comscore, Bugsnag, Crashlytics, Firebase Analytics & Sessions, Braze, Branch.io, Lotame, OneTrust CMP, OM SDK, AdSwizz, Amazon APS, AppLovin MAX, Google Mobile Ads, Facebook SDK / App Events, AdServices Measurement); disables ad/crash/measurement auto-init components in the manifest; and strips Advertising ID and ad-targeting parameters (`gaid`, `is_lat=1`, `paln`, `ppid`, `ads.targeting.idl`) while keeping location (`latlon`) intact for Local Radio.
- **`Unlock developer settings`** (optional, off by default) — exposes TuneIn's hidden Developer Settings section at the bottom of Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API monitor, partner-setting overrides, and stream/device diagnostics) without changing production endpoints or debug crash behaviour.

> ⚠️ **Newer TuneIn versions (41+) are not supported.** From 41.0 on, TuneIn's native PairIP component (`libpairipcore.so`) prevents re-signed builds from starting at all, so patching them does not produce a working app — we don't offer a patch for them. Only 40.0 (the last pre-PairIP release) is supported; note TuneIn's servers may still refuse the older client, and premium streams that the servers verify (e.g. some commercial-free sports/audiobook streams) may be refused regardless.

### Unolingo (`com.equazi.unolingo`)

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

## 📋 Supported versions

Patches are matched to specific app versions (an app update can rename the code a patch relies on), so each app lists every version that has been tested:

| App | Supported versions (version code) | Input |
| --- | --- | --- |
| Child Growth Tracker | `A.2026.12.15` (474), `A.2026.11.12` (463), `A.2026.11.07` (462) | APK/XAPK/APKM — arm64-v8a XAPK for `A.2026.12.15`; arm64-v8a bundle recommended for `A.2026.11.12` (APKPure XAPK is x86-only); `A.2026.11.07` XAPK is armeabi-v7a |
| Codewords | `4.12` (101) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames | `1.2.4.2` (1242) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames2 | `1.0.6.8` (1068) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames3 | `1.0.4.1` (1041) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames4 | `1.0.4.1` (1041) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| LogicGames5 | `1.0.3.9` (1039) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| Parks: Seasons | `1.0.9.4` (1094) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| Town and Country | `1.6.0.9` (1609) | `.apk+` bundle (arm64-v8a splits) repacked as `.xapk` |
| TuneIn Radio | `40.0` (285026) | APKMirror `.apkm` (arm64) — newer versions are not supported, see above |
| Unolingo | `1.9.8` (85) | Plain APK |

All Child Growth Tracker bundles sampled carry the developer signature `6052F40276DBF50187AA2413E01BDABC5CAD43A4` (`CN=Tyler Voskuilen, O=ABQ App Source`). LogicGames 1.2.4.2 carries `CC20E9E74030AC7A72A9483E531E77271DDBAC6B` (`CN=Andrea Sabbatini`).

## ⚠️ Notes and limitations

- These patches change the app's local behaviour only. Features that a developer's server verifies (for example cloud-sync entitlements, some premium streams, or Play Integrity / Firebase App Check) may still be limited or fail on a re-signed or cloned build.
- Google Play Billing purchases cannot complete in patched builds; the patches do not need them.
- Please don't redistribute patched APKs — share this patch bundle/source instead.
- Only use this where it is legal for you and consistent with each app's terms.

## 🧑‍💻 Maintainers

Building new patches, updating them for new app releases, and the daily update-checker setup are documented in [UPDATE.md](UPDATE.md).

## 📜 License

Slyakot Patches are licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
