# Patches

> Generated from `patches-list.json` — **v1.30.0** (`main`) · **85 patches** across **19 apps** · back to [README](README.md)

---

## 1Weather (com.handmark.expressweather)

<img src="https://publicmetadata.co.uk/com.handmark.expressweather" width="48" height="48" alt="">

**Supported versions:** `13.2.0`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops AppsFlyer attribution, Google Analytics for Firebase, Crashlytics, MoEngage and the app's own DataStore/Swish analytics pipeline, skips Google's consent flow and dialog, and removes the advertising-ID and install-attribution permissions. Weather and push notifications keep working. |
| **Hide Shorts** | Hides the 1Weather Shorts card from the Today screen. |
| **Hide Skyla** | Hides the Skyla AI assistant, its prompts and the Summarize buttons. |
| **Unlock Premium** | Unlocks premium and removes ads. |

---

## atvTools (dev.vodik7.atvtools)

<img src="https://publicmetadata.co.uk/dev.vodik7.atvtools" width="48" height="48" alt="">

**Supported versions:** `2.0.0`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops Firebase Analytics, Crashlytics and Sessions, skips Google's UMP consent flow and AdMob initialisation, hides the app-open and native ad slots, and removes the advertising-ID and install-attribution permissions. Remote and device tools keep working. |
| **Unlock Premium** | Unlocks all features and removes the ads. |

---

## Calm (com.calm.android)

<img src="https://publicmetadata.co.uk/com.calm.android" width="48" height="48" alt="">

**Supported versions:** `7.8`

| Patch | Details |
|---|---|
| **Unlock Premium** | Unlocks Calm Premium: removes subscription gates, upsell banners, video session locks and content locks. Server-side entitlements and CDN checks are unchanged, so some media (for example Daily Move) can still return HTTP 401. |

---

## Chess.com (com.chess)

<img src="https://publicmetadata.co.uk/com.chess" width="48" height="48" alt="">

**Supported versions:** `4.10.42-googleplay`

| Patch | Details |
|---|---|
| **AMOLED black** | Pure black backgrounds instead of chess.com's dark grey, in the newer and the older screens. Switch it in hyzor's Patches (then restart the app). |
| **Accent color** | Your own colour in place of chess.com's green, chosen in hyzor's Patches → Accent color: buttons, highlights, icons and text of the app. |
| **All-square coordinates** | Adds an All-square coordinates switch in hyzor's Patches (off by default) that shows subtle a1–h8 notation in the bottom-left corner of every square, under the pieces. |
| **Arcade animations** | Adds the chess.com website's Arcade piece animations to the classic board (live games and the Puzzle Rush, Puzzle Battle, Learning and Review puzzle modes): light trails, bursts when a piece is picked up, dropped or captured, a flash on check, outlined last-move squares and animated move hints. The newer board used by bot games, the Daily Puzzle, Solve Puzzles and Lichess Puzzles is not covered yet. Switch it in hyzor's Patches. |
| **Arrows in games** | Adds Arrows and Clear buttons to game and puzzle bars (live, daily, bots, coach, puzzles and pass and play). While Arrows is on, dragging on the board draws an arrow and tapping marks a square, as on the website, and pieces don't move. |
| **Arrows in reviews** | Adds Arrows and Clear to Game Review's bottom bar. While Arrows is on, dragging on the board draws an arrow and tapping marks a square, as on the website, and pieces don't move. Clear joins Arrows while drawing and folds away when it is switched off, so the bar keeps its space. |
| **Board colors** | Choose the board's square colours: your own, or one of chess.com's colour themes, on every board of the app. Switch it off to use the app's own boards (More → Theme → Board). In hyzor's Patches → Board colors. |
| **Clone Chess.com** | Renames the app to com.chess.hyzor so it installs next to the real Chess.com app instead of over it. Leave it off to keep updating your current install. |
| **Customize Home screen** | Choose which tiles and sections the Home screen shows, and the order of the tiles. |
| **Customize bottom bar** | Choose the tabs between Home and More (Puzzles, Learn, Watch, Bots, Train) and their order, in hyzor's Patches → Bottom bar. |
| **Disable FLAG_SECURE** | Allows screenshots, screen recording and screen sharing, including while a live game is open. Switch it on or off in hyzor's Patches. |
| **Disable tracking** | Stops Chess.com's own usage analytics and game metrics, Crashlytics crash reports, AppsFlyer attribution, the UID2 advertising identity, chess engine log uploads and the Firebase and Facebook collection defaults, and removes the advertising-ID and install-referrer permissions. |
| **GmsCore support** | Makes signing in with Google work through Morphe MicroG instead of Google Play services, which refuse a patched app. Needs Morphe MicroG 8.0 or newer (app.morphe.android.gms) installed, with your Google account added to it. |
| **Hide Premium-only content** | Free accounts no longer see what only Premium members can use: Premium-only bots are not listed, and the Premium toolbar button, the Home and More banners and the Settings Upgrade row, the Home diamond, the sale banner and More's Membership row are gone. Nothing is unlocked. |
| **Lichess Puzzles** | Puzzles from Lichess becomes the Puzzles tab's big button, with chess.com's Solve Puzzles above it. Lichess's puzzles play in chess.com's own puzzle screen (board, coach, sounds), rated on the phone the way Lichess rates them; nothing is sent to chess.com. |
| **Limits as toasts** | When a free limit is reached (Game Review, puzzles, lessons, drills, videos…) a short toast says so instead of a full-screen Premium offer, and promotional pop-ups are not shown. Nothing is unlocked: the limits stay exactly as they are. |
| **No ads** | Banner, full-screen and game-over ads are not loaded or shown, and neither are their Remove Ads links: the app's own "ads enabled" state and the account's show-ads flag, which are off for members, stay off. |
| **No rating prompts** | The app doesn't ask you to rate it on Google Play. Switch it in hyzor's Patches. |
| **Prefer IPv4** | Tries IPv4 before IPv6 (keeping IPv6 as fallback) in OkHttp's system DNS lookup and Lichess requests. Prevents 10-50 second loading stalls on networks with broken IPv6 routes. Off by default in hyzor's Patches; it changes network behavior. |
| **Stockfish analysis** | Stockfish 19 on your phone, offline (arm64-v8a, armeabi-v7a and x86_64): best-move arrows on finished games, the analysis boards, the game explorer and Game Review (in a Lichess review, on the moves Lichess didn't mark), and an eval bar where chess.com has none of its own. It never shows while a game is being played or in puzzles. Patching downloads Stockfish 19 (80 MB per engine) while it runs, so it needs internet.<br><sub>Options: Engine build, Downloaded Stockfish archive</sub> |
| **Time controls under a minute** | The custom time slider goes below one minute: 10, 15, 20, 30 and 45 seconds, with or without increment, the way the website allows. Labels read "30 sec" and "0:30+1". |
| **Unlimited Game Review** | Game Review asks who reviews the game: chess.com, Lichess's servers (online, with your Lichess account) or, with the Stockfish analysis patch, Stockfish on your phone (offline, no daily limit). A Lichess or phone review is scored the Lichess way (accuracy, centipawn loss, and inaccuracies, mistakes and blunders) and shown in chess.com's own review screen. Finished games only; a live game on screen is never analysed. |
| **Unlimited Play Coach** | Removes the one-free-game-per-day limit on Play Coach, a bot-only practice mode. |
| **Unlock Premium content** | The app's own premium-tier check always answers with the top tier, so content gated on it (lessons, drills, insights, themes, puzzle-rush extras and anything else that reads the account's tier) treats the account as a member. The server still decides what you may actually play online. |
| **Unlock all bots** | Every bot in Versus Bots can be played, including ones only Premium members may play. |
| **Unlock all themes** | Every board theme, piece set and sound set in More → Theme can be selected, including the ones chess.com locks behind awards and memberships. |
| **hyzor's Patches settings** | Adds a hyzor's Patches row at the top of the More tab, where the other patches of this bundle are switched on and off. Patches you did not select do not show up there. |

---

## Duolingo (com.duolingo)

<img src="https://publicmetadata.co.uk/com.duolingo" width="48" height="48" alt="">

**Supported versions:** `6.110.2` `6.109.5`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Replaces the dark theme background with pure black. |
| **Disable dynamic app icon** | Prevents Duolingo from changing the app icon. Only the default icon will be available. |
| **Disable tracking** | Stops third-party tracking at the source: Sentry crash reporting, performance tracing and session replay, Adjust install attribution, Google Analytics for Firebase, and the ad SDKs' advertising-ID collection. Removes the advertising-ID and install-referrer permissions. Push notifications and sign-in keep working. |
| **Enable Premium** | Enables app features locked behind the subscription paywall. Some features like AI video calls may not work.<br><sub>Options: Type</sub> |
| **Enable debug mode** | Enables hidden debug menu in settings. |
| **GmsCore support** | Makes signing in with Google work through Morphe MicroG instead of Google Play services, which refuse a patched app. Needs Morphe MicroG 8.0 or newer (app.morphe.android.gms) installed, with your Google account added to it. |
| **Unlimited RampUp time** | The timer for RampUp challenges will never decrease. |

---

## FolderSync (dk.tacit.android.foldersync.lite)

<img src="https://publicmetadata.co.uk/dk.tacit.android.foldersync.lite" width="48" height="48" alt="">

**Supported versions:** `4.17.0`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops FolderSync's Firebase Analytics, Crashlytics and Sentry reporting, removes the advertising-ID and install-referrer permissions, and skips the Google ad-consent form and ad requests. |
| **Unlock Premium** | Unlocks FolderSync's premium without the in-app purchase and removes the ads, enabling the webhook and automation options. |

---

## IMDb (com.imdb.mobile)

<img src="https://publicmetadata.co.uk/com.imdb.mobile" width="48" height="48" alt="">

**Supported versions:** `9.3.8.109380300`

| Patch | Details |
|---|---|
| **Block tracking** | Stops the third-party trackers: comScore audience measurement, Branch attribution, the AWS Pinpoint analytics and endpoint SDK, the Amazon clickstream and the Play install-referrer lookup. Push notifications still come through Braze. Browsing, search and your watchlist aren't touched. |
| **Disable Braze** | Stops the Braze (Appboy) marketing SDK from starting. This also turns off Braze push notifications (with Block tracking on, IMDb then sends no push notifications at all), content cards and in-app messages, so it is off by default; turn it on only if you don't want Braze at all. |
| **GmsCore support** | Makes signing in with Google (and push notifications) work through Morphe MicroG instead of Google Play services. A patched app can't use Play services, because it is no longer signed by IMDb. Needs Morphe MicroG 8.0 or newer (app.morphe.android.gms) installed, with your Google account added to it; without it the app says once that Morphe MicroG is missing. |
| **Hide ads** | Hides IMDb's own "Sponsored" banners (on the home screen, title pages, search and the video feed) and the video ads before trailers, and doesn't start the ad networks (Amazon Publisher Services and Google Ad Manager). IMDb is free with no paid ad-removal tier, so nothing you pay for is unlocked. |
| **Hide rating prompt** | Hides the "Like the IMDb app?" dialog that asks you to rate the app on Google Play. |
| **Remove unneeded permissions** | Removes the permissions that only serve advertising and tracking: the advertising ID, Android's ad services (ad ID, attribution and topics), the Play install referrer, the phone-state read and Amazon's metrics collection. With the ad and tracking patches on, nothing in the app uses them. |

---

## Notesnook (com.streetwriters.notesnook)

<img src="https://publicmetadata.co.uk/com.streetwriters.notesnook" width="48" height="48" alt="">

**Supported versions:** `3.4.19`

| Patch | Details |
|---|---|
| **Material You theme** | Applies the system accent colours to the default light and dark themes. Colours refresh when the app restarts, and start from the second launch. Requires Android 12 or later. |
| **Unlock Pro** | Unlocks task lists, callouts, app lock, and the notebook, tag, colour and reminder limits. Requires a signed-in account. The server still enforces storage, attachment size, monographs and SMS 2FA. |

---

## Nova Launcher (com.teslacoilsw.launcher)

<img src="https://publicmetadata.co.uk/com.teslacoilsw.launcher" width="48" height="48" alt="">

**Supported versions:** `90900 (9.0.9)`

| Patch | Details |
|---|---|
| **Disable telemetry** | Stops Nova's telemetry and ad traffic at the source: the analytics consent gate that re-enables Firebase Analytics and Crashlytics, Amplitude (including Session Replay), the Novalytics usage recorder and its upload, and the ad-mediation configuration fetch. Nothing the launcher does changes; for a fully offline launcher use the internet patch. |
| **Enable Prime** | Unlocks Nova Launcher Prime by starting the app in the prime state and reporting an active subscription, so the settings and features gated on Prime are available. |
| **Remove AI and promotions** | Removes what is not part of a launcher: Nova AI, Nova Agents, Quick Actions, Nova Mobile, rewards, the beta program, Nova Plus offers, rating prompts and win-back notifications. |
| **Remove internet &amp; tracking permissions** | Removes the INTERNET permission for an OS-enforced offline mode, together with the ad-tracking and licence-check permissions, and disables the Branch Search, Audience Network, FCM and Google Play Services measurement components. |
| **Remove location permissions** | Removes Nova's approximate and precise location permissions, preventing it from accessing device location. Location-based features that require these permissions stop working. |

---

## NYT Games (com.nytimes.crossword)

<img src="https://publicmetadata.co.uk/com.nytimes.crossword" width="48" height="48" alt="">

**Supported versions:** `6.53.0`

| Patch | Details |
|---|---|
| **AMOLED Black** | Paints the app's own dark theme pure black (#000000) instead of dark grey, for OLED screens. Native UI only: the games themselves are WebViews with their own web CSS and stay dark grey. |
| **Disable tracking** | Stops third-party tracking at the source: AppsFlyer install attribution, Datadog RUM/logs/tracing, Google Analytics for Firebase, Crashlytics, Firebase Performance and Sessions, and the Google Mobile Ads SDK. Removes the advertising-ID and install-referrer permissions. Feature flags, push notifications and sign-in keep working. |
| **Unlock Subscription** | Reports the account as an active Games subscriber, unlocking subscriber-only archives and bonus puzzles. Client side only; the backend may still refuse some content. |

---

## nzb360 (com.kevinforeman.nzb360)

<img src="https://publicmetadata.co.uk/com.kevinforeman.nzb360" width="48" height="48" alt="">

**Supported versions:** `25.5.1`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops nzb360's Firebase Analytics event reporting and turns off Google Analytics, Crashlytics and Firebase Sessions collection. Removes the advertising-ID and Play installer-attribution permissions. Billing, shortcuts and the rest of the app keep working. |
| **Unlock All Access** | Unlocks All Access without the in-app purchase, so every service module and the Upgrade Center behave as if the subscription is active. |

---

## Projectivy Launcher (Android TV) (com.spocky.projengmenu)

<img src="https://publicmetadata.co.uk/com.spocky.projengmenu" width="48" height="48" alt="">

**Supported versions:** `4.74`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops Projectivy's analytics events, Firebase Performance configuration, advertising-ID lookup and the Firebase Installations and Crashlytics settings requests. |
| **Unlock Premium** | Unlocks Projectivy Launcher's premium features by starting the app in its registered state, so the purchase prompts and feature locks are gone. |

---

## Sleep as Android (com.urbandroid.sleep)

<img src="https://publicmetadata.co.uk/com.urbandroid.sleep" width="48" height="48" alt="">

**Supported versions:** `20261226`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops Google Analytics for Firebase and the Facebook Audience Network opt-ins, and removes the advertising-ID and Play install-referrer permissions. Ads, Sleep Cloud sync and crash-email reporting keep working. |
| **Enable Cloud Premium** | Reports the Sleep Cloud subscription as active. Client side only; the backend may still refuse. |
| **Enable Premium** | Unlocks Sleep as Android Premium. Tap "Wait I already Paid" when prompted. |

---

## SnoreLab (com.snorelab.app)

<img src="https://publicmetadata.co.uk/com.snorelab.app" width="48" height="48" alt="">

**Supported versions:** `2.34.1.8988`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops AppsFlyer attribution and events, Google Analytics for Firebase, Crashlytics, Firebase Performance and Sessions, and Customer.io's analytics pipeline. Removes the advertising-ID and install-referrer permissions. Push notifications and sign-in keep working. |
| **Enable Premium** | Enables app features locked behind the subscription paywall. |
| **GmsCore support** | Makes signing in with Google work through Morphe MicroG instead of Google Play services, which refuse a patched app. Needs Morphe MicroG 8.0 or newer (app.morphe.android.gms) installed, with your Google account added to it. |

---

## Solid Explorer (pl.solidexplorer2)

<img src="https://publicmetadata.co.uk/pl.solidexplorer2" width="48" height="48" alt="">

**Supported versions:** `3.7.3b` `3.6.9`

| Patch | Details |
|---|---|
| **Disable telemetry** | Stops Solid Explorer's Firebase Analytics and Crashlytics collection, both at the app's own analytics switch and through the SDK manifest flags. |
| **Enable Pro** | Enables the features locked behind the Pro subscription. |

---

## Sparkle TV (Android TV) (se.hedekonsult.sparkle)

<img src="https://publicmetadata.co.uk/se.hedekonsult.sparkle" width="48" height="48" alt="">

**Supported versions:** `2.4.1`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops Sparkle's Google Analytics for Firebase event reporting, keeps Crashlytics and Firebase Sessions collection off even when "Send diagnostic information" is enabled, and removes the advertising-ID and Play installer-attribution permissions. Playback, EPG, billing and the rest of the app keep working. |
| **Enable Plus** | Unlocks the Plus subscription features, including DVR, timeshift, multiview, VOD (movies &amp; series), multi-source setup and channel/category editing. |

---

## Symfonium (Android TV) (app.symfonik.music.player)

<img src="https://publicmetadata.co.uk/app.symfonik.music.player" width="48" height="48" alt="">

**Supported versions:** `16.0.0 TV`

| Patch | Details |
|---|---|
| **Unlock Premium** | Unlocks all premium features. |

---

## Trakt (tv.trakt.trakt)

<img src="https://publicmetadata.co.uk/tv.trakt.trakt" width="48" height="48" alt="">

**Supported versions:** `3.34.3`

| Patch | Details |
|---|---|
| **Disable tracking** | Stops the app's Firebase Analytics event reporting and turns off Google Analytics, Crashlytics and Firebase Sessions collection. Removes the advertising-ID and Play installer-attribution permissions. Push notifications, Remote Config and the optional streaming-service connector keep working. |
| **Fix sign-in** | Signs in through a regular browser tab so the OAuth callback can return to a re-signed build. If the browser offers to open Trakt, choose it. |
| **Unlock VIP** | Reports the signed-in account as VIP to the app's own checks, unlocking the local VIP gates (the recap screens, the VIP badge and the other surfaces gated on that flag). Client side only: limits and perks the Trakt API enforces server-side still follow the real account tier. |

---

## Yahoo Finance (com.yahoo.mobile.client.android.finance)

<img src="https://publicmetadata.co.uk/com.yahoo.mobile.client.android.finance" width="48" height="48" alt="">

**Supported versions:** `26.25.1`

| Patch | Details |
|---|---|
| **Block Yahoo Finance analytics &amp; tracking** | Stops the app's analytics, ad measurement, and marketing services. |
| **Disable AI** | Removes Yahoo Scout and its entry points, Ask AI on selected text, the AI Analyst, the AI insight cards, and the AI-written daily brief. |
| **Disable default watchlist** | Stops the app from creating and seeding its default watchlist on new or empty accounts. |
| **GmsCore support** | Makes signing in with Google (and push notifications) work through Morphe MicroG instead of Google Play services, which refuse a patched app. Needs Morphe MicroG 8.0 or newer (app.morphe.android.gms) installed, with your Google account added to it. |
| **Hide Plus upsells** | Removes the Yahoo Finance Plus banners, sheets, and cards, and the Coinbase referral button. Locked features still show the paywall when tapped. |
| **Hide prompts and pop-ups** | Hides the prompts and pop-ups you choose in the patch options.<br><sub>Options: Pop-ups</sub> |
| **Route traffic through a proxy** | Sends the app's network traffic through a proxy you choose, such as Orbot or a VPN service's SOCKS5 server.<br><sub>Options: Proxy</sub> |
| **Skip ads** | Removes the ads on Home, Markets, quote pages, and news, and the ads in videos. |

---
