# Patches

> Generated from `patches-list.json` — **v1.9.0-dev.9** (`dev`) · **112 patches** across **11 apps** · back to [README](README.md)

---

## Child Growth Tracker (com.abqappsource.childgrowthtracker)

**Supported versions:** `A.2026.12.15` `A.2026.11.12` `A.2026.11.07`

| Patch | Details |
|---|---|
| **Disable telemetry** | Keeps app analytics and crash reports switched off (both are on by default) and removes the advertising ID and ad measurement permissions. |
| **Fix unexpected logouts** | Keeps you signed in when the app's login check is interrupted, for example by closing the widget settings quickly. You are still signed out if the account itself is no longer valid. |
| **MicroG sign-in support** | Routes Google Play services and Credential Manager Google sign-in to Morphe MicroG (app.morphe.android.gms). Install MicroG 8.0+ and open it once before signing in. MicroG RE 7 and older no longer work with this patch. Keep the Clone app patch enabled if you want to keep the original app installed. |
| **Skip review prompt** | Never asks how you like the app or to rate it on Google Play. |
| **True black OLED** | Uses pure black (#000000) for dark-theme backgrounds, surfaces, containers, top and bottom bars, home screen widgets and the dark splash screen instead of dark blue-grey. |
| **Unlock paid features** | Unlocks Ad-Free, Premium, Premium+ and Unlimited (all growth curves, PDF reports, cloud limits, home screen widgets and no ads), marks every tier as owned, hides the Play Billing upgrade catalog, and bypasses the app's Play license and signature checks. |

---

## Codewords (net.lrstudios.codewords)

**Supported versions:** `4.12`

| Patch | Details |
|---|---|
| **Remove ads** | Removes all ads in Codewords 4.12: the main-screen and puzzle-list banners, full-screen interstitials between games and app-open ads. Makes the app report the "remove_all_ads" purchase as owned, which is the state its ad manager checks before loading or showing any ad. |
| **True black OLED** | Adds a "True Black OLED" theme to Settings → Theme: the app's dark Nightlife theme with pure black (#000000) window, main-screen, puzzle and letter-pad backgrounds and light text instead of dark purple/white, for OLED screens. Select it in Settings → Theme; it applies immediately like the built-in themes. |
| **Unlock all puzzles** | Unlocks all 7,100 puzzles in Codewords 4.12 (Volumes 1-4, including every extension pack). The first pack of each volume is free and bundled with the app; the remaining packs are in-app purchases whose puzzle data is downloaded from the developer's public pack server when first opened, so this makes the app treat every pack as purchased and the downloads proceed as normal. |

---

## LogicGames (com.andreasabbatini.logicgamestk)

**Supported versions:** `1.2.4.2`

| Patch | Details |
|---|---|
| **Backup and restore progress** | Exports and restores solved levels and saved boards in Settings using the Android file picker. |
| **Compact board layout** | Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available. |
| **Hide timer and move counter** | Starts with both counters hidden. Change them anytime in Settings → Counters. |
| **Next unsolved level** | Offers the next unfinished level on the Solved screen, wrapping around at the end. |
| **Puzzle favorites and search** | Search puzzle names and keep a list of favorites on the puzzle list. |
| **Puzzle page navigation** | Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page. |
| **QoL tweaks** | Quality-of-life tweaks for the LogicGames family of apps: unlocks all puzzle sets without sharing, reviewing or installing other games; removes review prompts, the "More Free Logic Games" promo and other-game promo pages, the "More free apps" section at the bottom of the puzzle list, and the staggered tile-by-tile reveal animation on puzzle level pages; removes Play Games Services (settings row and sign-in); hides the dead "Upgrade to Remove Ads" and other-games settings rows; stops config downloads from the developer's server; makes the puzzle list, Settings and Game Services pages follow the dark theme; makes Instructions text fully visible instead of truncated lines with a toast; removes the empty ad-slot border on board pages; adds "Hint wait" and "Counters" settings; lets boards open without downloaded configuration; fixes buttons that ignored the first tap after an app update; and stops offering Resume for solved levels. |
| **Remove ads** | Blocks all ads in the LogicGames family of apps (LogicGames, LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile Ads SDK and the in-app promotional banner by neutralising the banner, interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes the first-visit help labels that sit in the ad slot and the share/email buttons on the main page, fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, and disables the Mobile Ads auto-initialisation provider. |
| **Resume last puzzle** | Automatically opens the last unfinished board on a fresh launch. Back returns to the menu. |
| **Skip puzzle loading animation** | Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon. |
| **Skip startup animations** | Shows the home screen immediately, keeping the first-launch instructions. |
| **True black OLED** | Uses pure black (#000000) as the window background instead of the Holo theme gradient, so pages that do not paint their own background (such as the first-launch info page) are fully black on OLED screens. The main and board pages already use pure black from the app's dark theme. |

---

## LogicGames2 (com.andreasabbatini.logicgames2tk)

**Supported versions:** `1.0.6.8`

| Patch | Details |
|---|---|
| **Backup and restore progress** | Exports and restores solved levels and saved boards in Settings using the Android file picker. |
| **Compact board layout** | Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available. |
| **Hide timer and move counter** | Starts with both counters hidden. Change them anytime in Settings → Counters. |
| **Next unsolved level** | Offers the next unfinished level on the Solved screen, wrapping around at the end. |
| **Puzzle favorites and search** | Search puzzle names and keep a list of favorites on the puzzle list. |
| **Puzzle page navigation** | Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page. |
| **QoL tweaks** | Quality-of-life tweaks for the LogicGames family of apps: unlocks all puzzle sets without sharing, reviewing or installing other games; removes review prompts, the "More Free Logic Games" promo and other-game promo pages, the "More free apps" section at the bottom of the puzzle list, and the staggered tile-by-tile reveal animation on puzzle level pages; removes Play Games Services (settings row and sign-in); hides the dead "Upgrade to Remove Ads" and other-games settings rows; stops config downloads from the developer's server; makes the puzzle list, Settings and Game Services pages follow the dark theme; makes Instructions text fully visible instead of truncated lines with a toast; removes the empty ad-slot border on board pages; adds "Hint wait" and "Counters" settings; lets boards open without downloaded configuration; fixes buttons that ignored the first tap after an app update; and stops offering Resume for solved levels. |
| **Remove ads** | Blocks all ads in the LogicGames family of apps (LogicGames, LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile Ads SDK and the in-app promotional banner by neutralising the banner, interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes the first-visit help labels that sit in the ad slot and the share/email buttons on the main page, fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, and disables the Mobile Ads auto-initialisation provider. |
| **Resume last puzzle** | Automatically opens the last unfinished board on a fresh launch. Back returns to the menu. |
| **Skip puzzle loading animation** | Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon. |
| **Skip startup animations** | Shows the home screen immediately, keeping the first-launch instructions. |
| **True black OLED** | Uses pure black (#000000) as the window background instead of the Holo theme gradient, so pages that do not paint their own background (such as the first-launch info page) are fully black on OLED screens. The main and board pages already use pure black from the app's dark theme. |

---

## LogicGames3 (com.andreasabbatini.logicgames3tk)

**Supported versions:** `1.0.4.1`

| Patch | Details |
|---|---|
| **Backup and restore progress** | Exports and restores solved levels and saved boards in Settings using the Android file picker. |
| **Compact board layout** | Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available. |
| **Hide timer and move counter** | Starts with both counters hidden. Change them anytime in Settings → Counters. |
| **Next unsolved level** | Offers the next unfinished level on the Solved screen, wrapping around at the end. |
| **Puzzle favorites and search** | Search puzzle names and keep a list of favorites on the puzzle list. |
| **Puzzle page navigation** | Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page. |
| **QoL tweaks** | Quality-of-life tweaks for the LogicGames family of apps: unlocks all puzzle sets without sharing, reviewing or installing other games; removes review prompts, the "More Free Logic Games" promo and other-game promo pages, the "More free apps" section at the bottom of the puzzle list, and the staggered tile-by-tile reveal animation on puzzle level pages; removes Play Games Services (settings row and sign-in); hides the dead "Upgrade to Remove Ads" and other-games settings rows; stops config downloads from the developer's server; makes the puzzle list, Settings and Game Services pages follow the dark theme; makes Instructions text fully visible instead of truncated lines with a toast; removes the empty ad-slot border on board pages; adds "Hint wait" and "Counters" settings; lets boards open without downloaded configuration; fixes buttons that ignored the first tap after an app update; and stops offering Resume for solved levels. |
| **Remove ads** | Blocks all ads in the LogicGames family of apps (LogicGames, LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile Ads SDK and the in-app promotional banner by neutralising the banner, interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes the first-visit help labels that sit in the ad slot and the share/email buttons on the main page, fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, and disables the Mobile Ads auto-initialisation provider. |
| **Resume last puzzle** | Automatically opens the last unfinished board on a fresh launch. Back returns to the menu. |
| **Skip puzzle loading animation** | Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon. |
| **Skip startup animations** | Shows the home screen immediately, keeping the first-launch instructions. |
| **True black OLED** | Uses pure black (#000000) as the window background instead of the Holo theme gradient, so pages that do not paint their own background (such as the first-launch info page) are fully black on OLED screens. The main and board pages already use pure black from the app's dark theme. |

---

## LogicGames4 (com.andreasabbatini.logicgames4tk)

**Supported versions:** `1.0.4.1`

| Patch | Details |
|---|---|
| **Backup and restore progress** | Exports and restores solved levels and saved boards in Settings using the Android file picker. |
| **Compact board layout** | Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available. |
| **Hide timer and move counter** | Starts with both counters hidden. Change them anytime in Settings → Counters. |
| **Next unsolved level** | Offers the next unfinished level on the Solved screen, wrapping around at the end. |
| **Puzzle favorites and search** | Search puzzle names and keep a list of favorites on the puzzle list. |
| **Puzzle page navigation** | Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page. |
| **QoL tweaks** | Quality-of-life tweaks for the LogicGames family of apps: unlocks all puzzle sets without sharing, reviewing or installing other games; removes review prompts, the "More Free Logic Games" promo and other-game promo pages, the "More free apps" section at the bottom of the puzzle list, and the staggered tile-by-tile reveal animation on puzzle level pages; removes Play Games Services (settings row and sign-in); hides the dead "Upgrade to Remove Ads" and other-games settings rows; stops config downloads from the developer's server; makes the puzzle list, Settings and Game Services pages follow the dark theme; makes Instructions text fully visible instead of truncated lines with a toast; removes the empty ad-slot border on board pages; adds "Hint wait" and "Counters" settings; lets boards open without downloaded configuration; fixes buttons that ignored the first tap after an app update; and stops offering Resume for solved levels. |
| **Remove ads** | Blocks all ads in the LogicGames family of apps (LogicGames, LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile Ads SDK and the in-app promotional banner by neutralising the banner, interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes the first-visit help labels that sit in the ad slot and the share/email buttons on the main page, fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, and disables the Mobile Ads auto-initialisation provider. |
| **Resume last puzzle** | Automatically opens the last unfinished board on a fresh launch. Back returns to the menu. |
| **Skip puzzle loading animation** | Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon. |
| **Skip startup animations** | Shows the home screen immediately, keeping the first-launch instructions. |
| **True black OLED** | Uses pure black (#000000) as the window background instead of the Holo theme gradient, so pages that do not paint their own background (such as the first-launch info page) are fully black on OLED screens. The main and board pages already use pure black from the app's dark theme. |

---

## LogicGames5 (com.andreasabbatini.logicgames5tk)

**Supported versions:** `1.0.3.9`

| Patch | Details |
|---|---|
| **Backup and restore progress** | Exports and restores solved levels and saved boards in Settings using the Android file picker. |
| **Compact board layout** | Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available. |
| **Hide timer and move counter** | Starts with both counters hidden. Change them anytime in Settings → Counters. |
| **Next unsolved level** | Offers the next unfinished level on the Solved screen, wrapping around at the end. |
| **Puzzle favorites and search** | Search puzzle names and keep a list of favorites on the puzzle list. |
| **Puzzle page navigation** | Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page. |
| **QoL tweaks** | Quality-of-life tweaks for the LogicGames family of apps: unlocks all puzzle sets without sharing, reviewing or installing other games; removes review prompts, the "More Free Logic Games" promo and other-game promo pages, the "More free apps" section at the bottom of the puzzle list, and the staggered tile-by-tile reveal animation on puzzle level pages; removes Play Games Services (settings row and sign-in); hides the dead "Upgrade to Remove Ads" and other-games settings rows; stops config downloads from the developer's server; makes the puzzle list, Settings and Game Services pages follow the dark theme; makes Instructions text fully visible instead of truncated lines with a toast; removes the empty ad-slot border on board pages; adds "Hint wait" and "Counters" settings; lets boards open without downloaded configuration; fixes buttons that ignored the first tap after an app update; and stops offering Resume for solved levels. |
| **Remove ads** | Blocks all ads in the LogicGames family of apps (LogicGames, LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile Ads SDK and the in-app promotional banner by neutralising the banner, interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes the first-visit help labels that sit in the ad slot and the share/email buttons on the main page, fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, and disables the Mobile Ads auto-initialisation provider. |
| **Resume last puzzle** | Automatically opens the last unfinished board on a fresh launch. Back returns to the menu. |
| **Skip puzzle loading animation** | Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon. |
| **Skip startup animations** | Shows the home screen immediately, keeping the first-launch instructions. |
| **True black OLED** | Uses pure black (#000000) as the window background instead of the Holo theme gradient, so pages that do not paint their own background (such as the first-launch info page) are fully black on OLED screens. The main and board pages already use pure black from the app's dark theme. |

---

## Parks: Seasons (com.andreasabbatini.parksseasons)

**Supported versions:** `1.0.9.4`

| Patch | Details |
|---|---|
| **Backup and restore progress** | Exports and restores solved levels and saved boards in Settings using the Android file picker. |
| **Compact board layout** | Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available. |
| **Hide timer and move counter** | Starts with both counters hidden. Change them anytime in Settings → Counters. |
| **Next unsolved level** | Offers the next unfinished level on the Solved screen, wrapping around at the end. |
| **Puzzle favorites and search** | Search puzzle names and keep a list of favorites on the puzzle list. |
| **Puzzle page navigation** | Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page. |
| **QoL tweaks** | Quality-of-life tweaks for the LogicGames family of apps: unlocks all puzzle sets without sharing, reviewing or installing other games; removes review prompts, the "More Free Logic Games" promo and other-game promo pages, the "More free apps" section at the bottom of the puzzle list, and the staggered tile-by-tile reveal animation on puzzle level pages; removes Play Games Services (settings row and sign-in); hides the dead "Upgrade to Remove Ads" and other-games settings rows; stops config downloads from the developer's server; makes the puzzle list, Settings and Game Services pages follow the dark theme; makes Instructions text fully visible instead of truncated lines with a toast; removes the empty ad-slot border on board pages; adds "Hint wait" and "Counters" settings; lets boards open without downloaded configuration; fixes buttons that ignored the first tap after an app update; and stops offering Resume for solved levels. |
| **Remove ads** | Blocks all ads in the LogicGames family of apps (LogicGames, LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile Ads SDK and the in-app promotional banner by neutralising the banner, interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes the first-visit help labels that sit in the ad slot and the share/email buttons on the main page, fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, and disables the Mobile Ads auto-initialisation provider. |
| **Resume last puzzle** | Automatically opens the last unfinished board on a fresh launch. Back returns to the menu. |
| **Skip puzzle loading animation** | Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon. |
| **Skip startup animations** | Shows the home screen immediately, keeping the first-launch instructions. |
| **True black OLED** | Uses pure black (#000000) as the window background instead of the Holo theme gradient, so pages that do not paint their own background (such as the first-launch info page) are fully black on OLED screens. The main and board pages already use pure black from the app's dark theme. |

---

## Town and Country (com.andreasabbatini.townandcountry)

**Supported versions:** `1.6.0.9`

| Patch | Details |
|---|---|
| **Backup and restore progress** | Exports and restores solved levels and saved boards in Settings using the Android file picker. |
| **Compact board layout** | Moves the board controls closer to the puzzle when the banner area is empty. Keeps quick input available. |
| **Hide timer and move counter** | Starts with both counters hidden. Change them anytime in Settings → Counters. |
| **Next unsolved level** | Offers the next unfinished level on the Solved screen, wrapping around at the end. |
| **Puzzle favorites and search** | Search puzzle names and keep a list of favorites on the puzzle list. |
| **Puzzle page navigation** | Replaces the More button on the level pages with previous and next buttons and a menu to jump to any page. |
| **QoL tweaks** | Quality-of-life tweaks for the LogicGames family of apps: unlocks all puzzle sets without sharing, reviewing or installing other games; removes review prompts, the "More Free Logic Games" promo and other-game promo pages, the "More free apps" section at the bottom of the puzzle list, and the staggered tile-by-tile reveal animation on puzzle level pages; removes Play Games Services (settings row and sign-in); hides the dead "Upgrade to Remove Ads" and other-games settings rows; stops config downloads from the developer's server; makes the puzzle list, Settings and Game Services pages follow the dark theme; makes Instructions text fully visible instead of truncated lines with a toast; removes the empty ad-slot border on board pages; adds "Hint wait" and "Counters" settings; lets boards open without downloaded configuration; fixes buttons that ignored the first tap after an app update; and stops offering Resume for solved levels. |
| **Remove ads** | Blocks all ads in the LogicGames family of apps (LogicGames, LogicGames2-5, Parks: Seasons, Town and Country): disables the Google Mobile Ads SDK and the in-app promotional banner by neutralising the banner, interstitial, rewarded and SDK initialisation paths in the app's managed DLL, removes the first-visit help labels that sit in the ad slot and the share/email buttons on the main page, fixes bottom-anchored content (board buttons, level-list and main-page buttons) being cut off at the bottom edge on modern Android, and disables the Mobile Ads auto-initialisation provider. |
| **Resume last puzzle** | Automatically opens the last unfinished board on a fresh launch. Back returns to the menu. |
| **Skip puzzle loading animation** | Opens puzzles immediately instead of revealing the board tile by tile behind a loading icon. |
| **Skip startup animations** | Shows the home screen immediately, keeping the first-launch instructions. |
| **True black OLED** | Uses pure black (#000000) as the window background instead of the Holo theme gradient, so pages that do not paint their own background (such as the first-launch info page) are fully black on OLED screens. The main and board pages already use pure black from the app's dark theme. |

---

## TuneIn Radio: Music & Sports (tunein.player)

**Supported versions:** `40.0`

| Patch | Details |
|---|---|
| **Block telemetry &amp; tracking** | Disables TuneIn's event, metric, listening-time, stream-status, and attribution reporting; disables third-party analytics, crash, consent, attribution, ad-verification, and ad SDKs (Comscore, Bugsnag, Crashlytics, Firebase Analytics &amp; Sessions, Braze, Branch.io, Lotame, OneTrust CMP, OM SDK, AdSwizz, Amazon APS, AppLovin MAX, Google Mobile Ads, Facebook SDK, AdServices Measurement); and strips Advertising ID and ad-targeting parameters while keeping location (latlon) intact for Local Radio. |
| **Skip walls &amp; prompts** | Skips unprompted sign-in registration walls (startup, play, and favorite prompts) while keeping Profile → LOGIN / SIGN UP working, disables TuneIn's in-app update prompts so this older version keeps working, never shows the rate-this-app prompt, removes the splash delay, and auto-plays the last station immediately in the background on launch with no continue-listening card (respects the Autoplay toggle in Settings). |
| **Station home shortcuts** | Adds an "Add to Home screen" entry to the Now Playing overflow menu that pins a home-screen shortcut with the station's artwork icon; tapping it opens TuneIn already tuned to that station. |
| **True black OLED** | Uses pure black (#000000) for TuneIn's dark-theme background, toolbar, bottom navigation bar, surfaces and splash screen instead of dark navy, and defaults Display to follow the device's Light/Dark setting (still configurable in Settings). |
| **Unlock Premium** | Unlocks TuneIn Premium on 40.0 (ad-free listening and premium content/features the app gates with its subscription check) by making the app report an active subscription, hides premium upsell screens, the Home premium banner, the PREMIUM tab and premium-only browse sections, strips TuneIn's server-side pre-roll streams, and avoids broadcaster AdSwizz AIS / SSAI pre-rolls on Leanstream and related relays. Newer TuneIn versions (41+) are not supported: their native PairIP check prevents re-signed builds from starting. Premium streams verified by TuneIn's servers and live on-air commercial breaks remain controlled server-side. |
| **Unlock developer settings** | Unlocks TuneIn's hidden Developer Settings section at the bottom of Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API monitor, partner-setting overrides, and stream/device diagnostics). |

---

## Unolingo (com.equazi.unolingo)

**Supported versions:** `1.9.8`

| Patch | Details |
|---|---|
| **Autosave progress** | Saves each move, deletion, hint and audit, including replay progress, without waiting for the game to close. |
| **Backup and restore progress** | Adds export and restore to Settings. Save puzzle progress and replay history as a local JSON file using the Android file picker. |
| **Dark theme** | Uses dark slate backgrounds, high-contrast puzzle squares and light lettering, with separate alternate hint colors. |
| **Disable telemetry** | Disables Firebase Analytics, Crashlytics and Performance Monitoring initialization and Unolingo event reporting. |
| **Fix next puzzle navigation** | Wraps around to unfinished puzzles, preferring the same difficulty before moving to another level. |
| **Hide shop and purchase prompts** | Hides Shop and Get more puzzles buttons and removes the store prompt at the end of the puzzle list. |
| **Puzzle filters** | Filters the puzzle list by series, introductory or bonus pack, and progress including completed puzzles. |
| **Random puzzle** | Adds a random unfinished puzzle picker to the difficulty list. Choose any difficulty or a specific star rating. |
| **Remove promotional content** | Hides the Facebook and referral buttons, Other applications in Settings, and automatic rating reminders. |
| **Skip confirmation dialogs** | Applies Hint and Audit immediately. Their normal time penalties still apply. Reset and other confirmations are unchanged. |
| **Skip introductory screens** | Skips release announcements and the difficulty, gameplay and shop tutorials. Manual help stays available. |
| **Undo and redo** | Adds Undo and Redo above the board for the current play session. Hint and audit penalties are retained. |
| **Unlock all puzzles** | Unlocks all 1,472 puzzles in Unolingo 1.9.8 (Series 1-9 and the bonus puzzles). The app already bundles every puzzle in its internal catalog but only copies a pack into the playable puzzle list after it is bought, so this marks every pack as purchased and makes every catalog puzzle playable. Existing puzzle progress is kept. |

---
