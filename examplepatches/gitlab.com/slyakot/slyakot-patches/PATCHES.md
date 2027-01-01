# Patches

> Generated from `patches-list.json` — **v1.12.0** (`main`) · **149 patches** across **14 apps** · back to [README](README.md)

---

## CBC Gem (Android TV) (ca.cbc.android.cbctv)

**Supported versions:** `11.56.0.253300`

| Patch | Details |
|---|---|
| **Block third-party trackers** | Stops CBC Gem from reporting to Facebook, Kochava, Comscore, Adobe Analytics, Conductrics, Firebase Analytics and Crashlytics, keeps Google's ad library from starting, and removes access to the advertising ID. Sign-in, watch history, resume position, favourites and notifications use CBC's own services and Airship, which are not blocked. |
| **Clean up the home screen** | Hides the large rotating carousel at the top of CBC Gem's home screen, and lets you hide other rows or open the app on My Gem. Choose what to hide in the app: My Gem, Settings, Patch settings. On Android TV: My Gem (or Sign in), Patch settings. |
| **Custom skip lengths** | Changes how far CBC Gem's rewind and fast-forward buttons jump, and the number shown on them. On Android TV, changes the left and right buttons on the seek bar and the remote's rewind and fast-forward buttons. 10 seconds back and 30 seconds ahead until you choose otherwise in the app: My Gem, Settings, Patch settings. On Android TV: My Gem (or Sign in), Patch settings. |
| **Hide Premium promotions** | Hides CBC Gem's promo banners and the Premium buttons in home screen rows and the carousel. Premium programmes keep their Premium label, and you can still subscribe from My Gem. |
| **Hide the privacy notice** | Answers CBC Gem's privacy notice with "no" to every optional use of your data instead of showing it. A choice you already made is kept, and you can still change it in the app's privacy settings. The phone app normally asks to send notifications right after the notice, so turn them on in Android's settings if you want them. |
| **No nags** | Stops CBC Gem's rating requests, tip bubbles and reminders about optional updates. An update that CBC makes mandatory is still announced. |
| **Playback speed** | Adds a speed button (0.5x to 2x) next to the Cast button on the CBC Gem player. The chosen speed is kept for the next episodes until the app is closed. Live streams always play at normal speed and do not show the button. On Android TV, press up while the player controls are showing. |
| **Remove "Are you still watching?"** | Lets CBC Gem keep playing the next episode without stopping to ask if you are still watching. The Autoplay switch in the settings still works. |
| **Remove ads** | Removes video ads in CBC Gem: ads before, during and after programmes, live TV, live events and clips, and pause ads. Each item plays from its original address. A free CBC account is still required to watch. Live streams may still contain the ads that are part of the broadcast itself. |
| **True black OLED** | Uses pure black (#000000) for CBC Gem's page backgrounds, top and bottom bars, show and episode lists, search, settings and splash screen instead of dark grey. Cards, dialogs and text fields stay dark grey so they remain visible. |
| **Unlock 1080p and CBC News Network** | Offers the High (1080p) video quality to free accounts and removes the app's own Premium lock from CBC News Network and other Premium programmes. A free CBC account is still required to watch. CBC's servers make the final decision and may still refuse a Premium programme. The Android TV app has no quality list, so there only the lock changes. |

---

## CBC Gem: Movies, TV & Live (ca.cbc.android.cbctv)

**Supported versions:** `11.56.0.253300`

| Patch | Details |
|---|---|
| **Allow screen rotation** | Lets all of CBC Gem rotate with the phone, not only the player. Your phone's rotation lock still applies. |
| **Block third-party trackers** | Stops CBC Gem from reporting to Facebook, Kochava, Comscore, Adobe Analytics, Conductrics, Firebase Analytics and Crashlytics, keeps Google's ad library from starting, and removes access to the advertising ID. Sign-in, watch history, resume position, favourites and notifications use CBC's own services and Airship, which are not blocked. |
| **Clean up the home screen** | Hides the large rotating carousel at the top of CBC Gem's home screen, and lets you hide other rows or open the app on My Gem. Choose what to hide in the app: My Gem, Settings, Patch settings. On Android TV: My Gem (or Sign in), Patch settings. |
| **Custom skip lengths** | Changes how far CBC Gem's rewind and fast-forward buttons jump, and the number shown on them. On Android TV, changes the left and right buttons on the seek bar and the remote's rewind and fast-forward buttons. 10 seconds back and 30 seconds ahead until you choose otherwise in the app: My Gem, Settings, Patch settings. On Android TV: My Gem (or Sign in), Patch settings. |
| **Hide Premium promotions** | Hides CBC Gem's promo banners and the Premium buttons in home screen rows and the carousel. Premium programmes keep their Premium label, and you can still subscribe from My Gem. |
| **Hide the privacy notice** | Answers CBC Gem's privacy notice with "no" to every optional use of your data instead of showing it. A choice you already made is kept, and you can still change it in the app's privacy settings. The phone app normally asks to send notifications right after the notice, so turn them on in Android's settings if you want them. |
| **No nags** | Stops CBC Gem's rating requests, tip bubbles and reminders about optional updates. An update that CBC makes mandatory is still announced. |
| **Picture-in-picture** | Keeps a playing CBC Gem video in a small floating window, with a play/pause button, when you leave the app. Close the window to stop the video. Needs Android 8 or newer. |
| **Playback speed** | Adds a speed button (0.5x to 2x) next to the Cast button on the CBC Gem player. The chosen speed is kept for the next episodes until the app is closed. Live streams always play at normal speed and do not show the button. On Android TV, press up while the player controls are showing. |
| **Remember video quality** | Remembers the quality chosen in CBC Gem's player settings separately for Wi-Fi and mobile data. On Wi-Fi a chosen quality is used from the first second instead of starting blurry and ramping up; pick Automatic if your connection cannot keep up. The 1080p (High) quality appears in the list only with the separate Unlock 1080p and CBC News Network patch. |
| **Remove "Are you still watching?"** | Lets CBC Gem keep playing the next episode without stopping to ask if you are still watching. The Autoplay switch in the settings still works. |
| **Remove ads** | Removes video ads in CBC Gem: ads before, during and after programmes, live TV, live events and clips, and pause ads. Each item plays from its original address. A free CBC account is still required to watch. Live streams may still contain the ads that are part of the broadcast itself. |
| **True black OLED** | Uses pure black (#000000) for CBC Gem's page backgrounds, top and bottom bars, show and episode lists, search, settings and splash screen instead of dark grey. Cards, dialogs and text fields stay dark grey so they remain visible. |
| **Unlock 1080p and CBC News Network** | Offers the High (1080p) video quality to free accounts and removes the app's own Premium lock from CBC News Network and other Premium programmes. A free CBC account is still required to watch. CBC's servers make the final decision and may still refuse a Premium programme. The Android TV app has no quality list, so there only the lock changes. |
| **Unlock the developer menu** | Opens CBC Gem's hidden developer menu when you tap the version number at the bottom of the settings. For the curious: some of its tools clear settings, sign you out, switch servers or crash the app on purpose. |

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

## The Weather Network (com.pelmorex.WeatherEyeAndroid)

**Supported versions:** `7.18.1.11215` `8.0.0.12544`

| Patch | Details |
|---|---|
| **Disable telemetry &amp; tracking** | Disables telemetry, crash reporting, analytics, attribution and ad SDKs in The Weather Network 7.18.1.11215 and 8.0.0.12544: Firebase Analytics, Performance, Crashlytics and In-App Messaging, Microsoft Clarity, comScore, Kochava, location breadcrumbs, Embrace, Marfeel Compass, Amazon APS, Prebid, Nimbus, Google Mobile Ads / AdServices and the app's own GA4/telemetry reporters; removes the advertising ID/AdsServices permissions, tracking components and meta-data. Remote Config, FCM notifications, weather, maps and news/video playback are kept. |
| **Hide subscription &amp; paywall** | Removes the Remove Ads / subscription entry points and blocks RevenueCat paywalls and the customer center in The Weather Network 7.18.1.11215 and 8.0.0.12544. In 7.18 the drawer's Remove Ads row and ad-free banner are hidden and RevenueCat is not configured. In 8.0 the settings Remove Ads row and ad-free callouts are hidden, paywall/customer-center activities close immediately, and the React Native paywall methods report NOT_PRESENTED without showing UI. Existing purchases are not granted or faked; in 7.18 RevenueCat is disabled, so use Remove ads to keep the ad-free entitlement. |
| **No nags** | Never shows The Weather Network's in-app review/rate prompt, survey prompt, favourites primer, What's New sheet or Google Play update snackbar. In 8.0 the Rate the App, What's New, survey and favourites-primer hooks are patched directly in the Hermes bundle; marketing in-app messages are additionally disabled by "Disable telemetry &amp; tracking". |
| **Patch settings** | Adds a "Patch settings" entry to the Weather Network Settings screen with in-app toggles for Weather-only mode (hide the News and Video tabs/surfaces and open Weather for their links; off by default), True black OLED (force dark mode and pure black backgrounds while keeping alert colours; off by default), Dark grey tiles (keep tiles visible on the black background, or turn off for pure black tiles; on by default) and, on 8.0, Sky on the home page (show the sky fading into black at the top of the home page; off by default). Toggles are saved locally and apply after tapping Restart app. |
| **Remove ads** | Removes ads in The Weather Network 7.18.1.11215 and 8.0.0.12544: the home-screen banner, "Test Ad" and "Ad-Free" upsell, by reporting the RevenueCat "ad-free" entitlement as active. Also removes the PairIP packaging protection that otherwise stops a re-signed build from starting, and restores the app's hidden strings and native libraries. |
| **Skip privacy consent prompt** | Skips the Didomi privacy consent notice and, when no choice is stored yet, records "disagree to all" for optional purposes so no tracking vendors are enabled. Existing choices (including changes made in the app's privacy settings) are kept. |
| **Skip splash delay** | Opens The Weather Network 8.0.0.12544 as soon as it has loaded instead of always showing the logo for at least 1.7 seconds. Works best with "Remove ads", because the splash screen otherwise still waits for an ad. Does nothing on 7.18.1.11215. |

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

**Supported versions:** `43.0.1` `40.0`

| Patch | Details |
|---|---|
| **Block telemetry &amp; tracking** | Disables TuneIn's event, metric, listening-time, stream-status, and attribution reporting; disables third-party analytics, crash, consent, attribution, ad-verification, and ad SDKs (Comscore, Bugsnag, Crashlytics, Firebase Analytics &amp; Sessions, Braze, Branch.io, Lotame, OneTrust CMP, OM SDK, AdSwizz, Amazon APS, AppLovin MAX, MobileFuse, Google Mobile Ads, Facebook SDK, AdServices Measurement); and strips Advertising ID and ad-targeting parameters while keeping location (latlon) intact for Local Radio. |
| **Hide Home rows** | Adds a "Hide Home rows" list to Settings → Patch settings. Tick any row seen on the Home tabs (banners, collections, recommendations) to remove it from Home. |
| **Keep screen on in player** | Adds a "Keep screen on in player" switch (off by default) to Settings → Patch settings. It stops the screen from turning off while the full-screen player is open. |
| **Skip walls &amp; prompts** | Skips unprompted sign-in registration walls (startup, play, and favorite prompts) while keeping Profile → LOGIN / SIGN UP working, disables TuneIn's in-app update prompts so the supported versions keep working, never shows the rate-this-app prompt, removes the splash delay, and auto-plays the last station immediately in the background on launch with no continue-listening card (respects the Autoplay toggle in Settings). |
| **Sleep timer options** | Adds a "Custom…" length to the sleep timer list, and a "Sleep timer fade-out" switch (off by default) to Settings → Patch settings that lowers the volume gradually over the timer's last minute. |
| **Start tab** | Adds a "Start tab" option to Settings → Patch settings that opens TuneIn on Library, Radio or Search instead of Home. |
| **Station home shortcuts** | Adds an "Add to Home screen" entry to the Now Playing overflow menu that pins a home-screen shortcut with the station's artwork icon; tapping it opens TuneIn already tuned to that station. |
| **True black OLED** | Uses pure black (#000000) for TuneIn's dark-theme background, toolbar, bottom navigation bar, surfaces and splash screen instead of dark navy, and defaults Display to follow the device's Light/Dark setting (still configurable in Settings). Settings → Patch settings has a switch back to the original dark navy. |
| **Unlock Premium** | Unlocks TuneIn Premium on 43.0.1 and 40.0 (ad-free listening and premium content/features the app gates with its subscription check) by making the app report an active subscription, hides premium upsell screens, the Home premium banner, the PREMIUM tab and premium-only browse sections, strips TuneIn's server-side pre-roll streams, and avoids broadcaster AdSwizz AIS / SSAI pre-rolls on Leanstream and related relays. Premium streams verified by TuneIn's servers and live on-air commercial breaks remain controlled server-side. |
| **Unlock developer settings** | Adds a "Developer settings" switch (off by default) to Settings → Patch settings. It shows TuneIn's hidden Developer Settings section at the bottom of Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API monitor, partner-setting overrides, and stream/device diagnostics). |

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
