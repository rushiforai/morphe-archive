# Handoff

Project **state** as of **2026-11-10**. Rules, build and architecture are in [CLAUDE.md](CLAUDE.md).
Update this file at the end of every session (`morphe-handoff` skill).

## Owner decisions (don't reopen)

- Commits as work happens, one per patch on `dev`; release only when they say so.
- Repo stays **public** (Morphe Manager needs it), with the "MADE BY AI, NOT BY ME" / personal-use warning on top of the README.
- One repo for every patch they make; new apps get a new folder.

## Where things are

| What | Where |
|---|---|
| Repo | https://github.com/SledgeSune/morphe-patches (`dev` = work, `main` = releases) |
| Local checkout | `C:\Programs\Claude\Morphe-Patches\morphe-patches` (template reference clone next to it) |
| Latest release | Pre-release **v1.5.0-dev.11** (2026-12-06, double-tap really likes). v1.5.0-dev.10 (2026-12-06, Actions: New · R-18 / Safe tabs). v1.5.0-dev.9 (2026-12-05, Actions: Discovery "New artists" tab). v1.5.0-dev.8 (2026-12-05, Actions: Discovery heart via the app API). v1.5.0-dev.7 (2026-12-05, Actions: Discovery tabs keep their place, tap-to-top, pull to refresh). v1.5.0-dev.6 (2026-12-05, Actions: Discovery under Home + swipe, Double-tap to bookmark). v1.5.0-dev.5 (2026-12-05, released by Actions: pixiv Discovery look + direct open). v1.5.0-dev.4 (2026-12-05, adds pixiv "Discovery feed"). v1.5.0-dev.3 (2026-11-17, stop-timer button fix). Stable **v1.4.0** (2026-11-16), 11 patches (3 apps: Waze, Sync.ME, CP). v1.3.0 (2026-11-11), v1.0.0 (2026-11-08) |
| Add to Morphe | `https://morphe.software/add-source?github=SledgeSune/morphe-patches` |
| Tested APKs | pixiv **6.203.0** (APKMirror single universal `.apk`, kept outside the repo). APKMirror `.apkm`: Waze **5.27.0.1** (stable, build 1030748) **and** 5.27.4.900 (beta, 1030749) — same obfuscation mapping, all fingerprints verified on both (in the parent folder). Sync.ME 4.71.2.1 (kept outside the repo). CP 2.3.0: single `.apk` ("antisplit") in the parent folder |
| Tools | JDK 21 (Temurin), Android SDK + dexdump, jadx 1.5.6 (GUI jar only: `java -cp <jar> jadx.cli.JadxCLI`), Python 3.14, `gh` signed in as SledgeSune |

Decompiled sources from earlier sessions are gone; recreate them with the `new-morphe-patch` skill.

## Patches

Obfuscated names are for the tested version only; fingerprints don't depend on them.

### Sync.ME 4.71.2.1 — `patches/.../syncme/`

| Patch | Hook | Status |
|---|---|---|
| **Hide ads** (`ads/`) | `PremiumAccess.isAdFree()` (`Lcvc;->j()Z`) → `return true`. Matched by reads of `BillingProduct.GIFT_NO_ADS` then `NO_ADS` + `EnumSet.of`. Every ad surface and the ads SDK bridge (`e.a.f()`) check it. | **Works** (owner's phone) |
| **Hide upgrade prompts** (`promotions/`) | Onboarding paywall (`"the trial screen"`) jumps to onboarding-complete; `PromotionalHeaderManager.getActivePromotion` → null; `AfterSmsPromoPolicy.shouldShowPromoOnClose` → false; `PromoNotificationWorker.execute` → `Result.success()`; extension filters `UPGRADE_PRO`, `REMOVE_ADS`, `FREE_GIFT`, `ENABLE_SMS_FRAUD` from `getFilteredPromoBanners`. | Untested |
| **Skip app promotions** (`promotions/`) | `AppPromotionManager$Companion.prepareIntentForAppBannerAd` → null; `FreeGiftChecker.isToShow` → false. Mostly covered by Hide ads already. | Untested |
| **Keep navigation bar** (`navbar/`) | `AggressiveManager` (`Lzr;->a(Activity)V`, string `"is_enable_aggressive_mode_for_premium"`) → `return-void`. | Untested |
| **Disable tracking** (`tracking/`) | `com.syncme.utils.analytics.Analytics` init/track/identify/userProperty/flush → no-op (init turns off Firebase + Facebook collection by reflection); `SingularAnalytics.initOrSchedule` and the Facebook initializer (`Lu86;->a(Application)`, fingerprint excludes `Lcom/facebook/`) → no-op. Crashlytics left on. | Untested |

### Waze 5.27.0.1 — `patches/.../waze/`

| Patch | Hook | Status |
|---|---|---|
| **Disable reroute auto-accept** (`reroute/`) | In the AlerterInfo converter (`Lcom/b/b/a/u;->d(AlerterInfo)`), `getTimerType()` goes through the extension: for provider `"RerouteSuggestion"` it returns `UNRECOGNIZED` (no countdown) and raises config 758 (`CONFIG_VALUE_REROUTE_SUGGESTION_FALLBACK_TIMER_SECONDS`, the native fallback timer in `libwaze.so`) to 24 h. | Untested; may fail if the server locks config 758 |
| **Trip history** (`history/`) | **Recording** (SharedPreferences `sledgesune_trips_v2`, JSON; old `sledgesune_trip_history` is cleared): start = `onNavigationStateChangedJNI(true)`, end = `NativeManagerBase.onReachedDestinationJNI` or navigation stop (killed app → last heartbeat, shown with `~`). Distance = GPS fixes summed by the extension's own `LocationManager` listener; fallback = drop in `onEtaDistanceChangedJNI` remaining meters. Destination from `onRoutingDestinationChangedJNI` (GenericPlace proto, parsed by reflection). Drives < 2 km (or < 3 min when distance is unknown) are dropped and hidden (route previews, traffic checks). **Recent rows**: in the "Where to?" builder (`Lcom/waze/search/h/au;`, string `…SearchEmptyStateListBuilder.Item.GenericPlaceListItem`) each Recent cell goes through `decorateRecentCell`, which sets DestinationCell `trailingText` (PlainText, duration) and `secondaryTrailingText` (Text, km) by reflection; field/class names come from their `toString()` strings, written into extension stubs at patch time. Match: venue id, then coordinates ±1500 µdeg, then title. **Side menu**: one more call to the menu-row Compose function after "Shut off" in `MainMenuActions` (`Lcom/waze/ui/n/ae;->c`, trace string `com.waze.ui.main_menu.MainMenuActions (`), icon `history_outline_24px`, click = a `Proxy` of the app's Function0 → full-screen Inbox-style page (header ← / title / ✕, insets handled) listing phone drives + Copy CSV. **waze.com**: no merging. "Drives on waze.com ›" opens the `CONFIG_VALUE_PRIVACY_DRIVE_HISTORY_URL` page in a WebView with the app's `X-Waze-Mobile-*` headers (`Lcom/waze/sharedui/web/g;->a(II)`), exactly how Waze's own page signs in (`com.waze.sharedui.web.c.loadUrl`, after `MyWazeNativeManager.isVerifiedUrl`). The page's request URLs are logged (tag `TripHistoryPatch`) to find its drive-list API later. The old `Descartes/app/Archive/List` call needed a waze.com web login (Google blocks sign-in inside WebViews) and was removed. **Manual stop timer** (option `manualStop`, default on): Waze detects arrival early (`onReachedDestinationJNI`) and tears navigation down, cutting the recorded time short. With the option on, `onNavigationStateChangedJNI(false)` (the drive ending — the reliable trigger, since `onReachedDestinationJNI`/`onArrived()` can fire after it or not at all) keeps the trip open instead of finalising (`arrivedAt = now` if unset), GPS keeps running and a floating "Timing … · tap to stop" chip (Waze-blue `GradientDrawable`, added near the top of the activity's `android.R.id.content` so it clears Waze's arrival bottom sheet, ticks every 30 s) lets the user end the drive at the real finish time. Fallbacks: a new navigation closes the previous open drive first; app kill → last `lastSeen` (now refreshed from every GPS fix); and a 2 h cap since arrival auto-finalises (estimated). No new fingerprints — reuses the existing arrival hook, activity tracking and GPS loop. | Owner tested 2026-11-11: recording, Recent rows and the side-menu row work; Inbox-style list confirmed working (v1.2.0). "Drives on waze.com ›" page and the **manual stop timer / Stop chip + fallbacks untested** |
| **Keep Waze alive** (`keepalive/`) | Option `minutes` (default 60) is written into the extension stub `minutes()`. After every config sync (`ConfigManager.onConfigSyncedFromServer` / `onConfigSyncedToServer`, shared helper `waze/shared/ConfigSyncFingerprints.kt`) the extension sets configs 858/859 `CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT[_NEAR_DESTINATION]_MS` through `ConfigManager.setConfigValueLong` (native store; only Java reference is the debug list `com.waze.config.cx`). | Untested. Native code wasn't traced, so a hidden cap or a server lock may override it |
| **Remove ads** (`ads/`) | `AdsNativeManagerBase.showAdvertisementTakeoverJNI([B)` → `return-void` (full-screen ad when stopped). After every config sync, `WazeConfig` sets GOOGLE_ADS_{FEATURE,IN_CAR,DISCOVERY_PINS}_ENABLED, SEARCH_ADS{,_IN_CAR}_FEATURE_ENABLED, ADS_INVENTORY_PREDICTION_ENABLED, AD_EVENTS_FEATURE_ENABLED = false, GOOGLE_ADS_{,IN_CAR_}MAX_CONCURRENT_PINS = 0, ZSPEED_MIN_TAKEOVER_REQUEST_INTERVAL_SEC = 1e9, APP_LAUNCH_DYNAMIC_SPLASH_SCREEN_SHOW_FREQUENCY = "OFF". `WazeConfig` only writes when the value differs (a write may trigger another sync). | Untested |

Compared with Forsigh/waze-patches (GPLv3, 2026-11-11): their patches only fake the **Java** config getters, but most ad and timeout keys are read only by `libwaze.so`, so ours write into the native config store instead. Their native-write helper skips every write (`if-nez` after `getInstance()`).

### CP 2.3.0 — `patches/.../cp/` (Flutter: UI is compiled Dart in `libapp.so`; only the Java shell is patchable)

| Patch | Hook | Status |
|---|---|---|
| **Allow sideloading** (`sideload/`) | The app is wrapped by **PairIP** (Google Play protection; `com.pairip.*`, real names kept). `Application.attachBaseContext` calls `LicenseClient.checkLicense(Context)`, which checks the install came from Play and, on a sideloaded/re-signed build, opens `LicenseActivity` → Play Store. Patch: `checkLicense` → `return-void`. Without it, no patched build opens. The simpler non-patch fix is Morphe Manager's **Install as Play Store** (installer = `com.android.vending`). | Untested |
| **Dark mode** (`darkmode/`) | The app has no dark theme, so the window is colour-inverted. `FlutterFragmentActivity.onCreate` (`Lq5/k;->onCreate`, strings `cached_engine_id` + `Could not instantiate FlutterFragment subclass (`) calls the background-mode getter (`Lq5/k;->i()I`, string `background_mode`) 3 times; the 3rd result becomes the render mode and is forced to 2 = texture (a SurfaceView can't be filtered). Index 0 of onCreate → `DarkModePatch.onActivityCreate` posts a hardware layer with a ColorMatrix (invert, hue +180°, black lifted to grey 18) on the decor view, and re-applies on config changes (MainActivity handles `uiMode` itself). Flutter's `decodeSystemUiOverlayStyle(JSONObject)` (`Ls2/F;->e`, strings `statusBarIconBrightness` + `systemNavigationBarIconBrightness`) → `adjustSystemBars` converts bar colours and swaps icon brightness. Follows the phone's dark theme; option "Always dark". | Untested. Photos/maps/QR codes come out inverted; the texture renderer may be slightly slower |

### pixiv 6.203.0 — `patches/.../pixiv/` (APKMirror single universal `.apk`; owner also applies Piracola/Pixiv-Patched)

| Patch | Hook | Status |
|---|---|---|
| **Discovery feed** (`discovery/`) | The app's home feed (`POST /v1/home/all` "Street", and `/v1/illust/recommended?filter=for_android`) is filtered server-side, no R-18 parameter. Patch: index 0 of `NavigationView.setNavigationItemSelectedListener` (Material library, real name; Piracola hooks the same method, both inserts run) → extension adds a "Discovery (R-18)" row (only to menus that have `drawer_menu_home`) with its own `OnMenuItemClickListener` (runs before pixiv's drawer listener). Page: full-screen Dialog, All/R-18/Safe tabs, 3-column grid from `www.pixiv.net/ajax/discovery/artworks?mode=…&limit=60` (`body.thumbnails.illust`, needs the web `PHPSESSID` — 401 without), endless scroll, tap → `https://www.pixiv.net/artworks/<id>` with `setPackage` (pixiv's `IntentFilterActivity`). Sign-in: WebView on accounts.pixiv.net (CookieManager), or paste a PHPSESSID; sign out expires it. **dev.5:** grid copies pixiv's `feature_commonlist_view_thumbnail` (2 columns, 4dp gaps, app drawables `feature_component_ic_button_like[d]` / `feature_commonlist_ic_thumbnail_multiple`, `colorCharcoal*` theme attrs); heart = **app API** since dev.8 (`POST app-api.pixiv.net/v2/illust/bookmark/add` `illust_id&restrict=public`, `v1/illust/bookmark/delete` `illust_id`) with `Bearer` = `AccountManager.peekAuthToken(account of type net.pixiv, "unlimited")` + App-OS/App-Version/PixivAndroidApp UA; the web route (`/ajax/illusts/bookmarks/add` + scraped CSRF) got HTTP 403 on the phone. Token can be stale (app refreshes it on its own requests) → error toast says to open a work first; tap = explicit `IllustDetailSingleActivity` + long extra `ILLUST_ID` (the `/artworks/` link went through the splash screen). **dev.6:** row moved below Home (reflection: every `ArrayList` field of the menu that holds both items, then `setVisible` false/true to rebuild); horizontal swipe on the grid (`SwipeFrame`) switches All/R-18/Safe. **dev.7:** one `Feed` per tab (list, seen ids, scroll position) kept while the page is open; tapping the shown tab scrolls to top; pull down at the top (spinner in `SwipeFrame`) or ⋮ → Refresh fetches a new batch and swaps it in. | dev.4–dev.6 confirmed by owner 2026-12-05 (feed, look, direct open, drawer order, swipe). dev.7–dev.8 confirmed (grid heart works via app API). **dev.9–10:** tabs "New · All / R-18 / Safe" (modes `unfollowed`, `unfollowed_r18`, `unfollowed_safe`) = `mode=all` minus artists you follow: `GET /ajax/user/<self>/following?offset&limit=100&rest=show|hide` (self id = digits before `_` in PHPSESSID), cached in memory 1 h / refetched on pull-to-refresh of that tab; batches adding < 12 visible works chain another load. Works (owner, 2026-12-06) |
| **Double-tap to bookmark** (`doubletap/`) | Index 0 of `onCreate(Bundle)` in `IllustDetailSingleActivity` and `IllustDetailPagerActivity` (real names) → extension wraps the `Window.Callback` in a Proxy. A DOWN on an `image_view` whose parent also holds `illust_detail_restricted_view` (the work-page list item) is held; second DOWN within the double-tap timeout/slop = like via the page's `floating_like_button` `performClick()` (only if its drawable is `feature_component_ic_fab_like`, so it never unlikes) + heart pop on the decor view. Single tap / drag / long press / 2nd finger: held events are replayed unchanged. Single tap now opens the viewer ~300 ms later. Liked state = `isBookmarked=` in `toString()` of the work object held in a field of the button (dev.11; the drawable ConstantState check never matched because the FAB wraps its drawable, so likes were skipped). | Works (owner, 2026-12-06, dev.11) |

- **2026-11-16** — Verified all Waze patches against stable 5.27.0.1 (same mapping as the 5.27.4.900 beta they
  were built on); added it as the primary supported version. Released as stable v1.4.0 (2026-11-16).
- **2026-11-16** — CP dark mode iterated (dev.2, dev.3): confirmed on phone (opens, no Store redirect, dark applies). Owner feedback: whole-screen **inversion flips the dark CP brand green to pastel and shadows to a white glow — inherent, not fixable with a global ColorMatrix** (sim: logo green ~#2E8B3D -> ~#AEC6AE; max saturation only reaches ~#88A888). App has no built-in dark theme (a single ThemeMode reference) so there is nothing to flip. Chosen (AskUserQuestion): keep tuned inversion + a **Light/Dark/Auto** Manager option (no in-menu toggle: menu is Flutter-drawn, cannot inject a widget). dev.3 = mode option, SAT 1.5, LIGHT_CEIL 175 (dimmer glow), DARK_FLOOR 40.

## Open issues

1. **GitHub Actions works again (since 2026-12-05).** Every push to `dev` now runs `release.yml` (semantic-release),
   so **don't cut releases by hand any more**: push the `feat`/`fix` commit and let the Action publish `vX.Y.Z-dev.N`.
   On 2026-12-05 a hand release (dev.4) raced the Action, which ignored hand-made tags (they lacked semantic-release's
   channel notes), computed dev.1 again, pointed `patches-bundle.json` at the old dev.1 bundle and failed on the
   existing tag; the owner's Manager downloaded that old bundle. Fixed by pushing notes
   `refs/notes/semantic-release-<tag>` = `{"channels":["dev"]}` for v1.5.0-dev.1..4 **on the tag's commit**
   (`git notes --ref semantic-release-<tag> add -f -m '{"channels":["dev"]}' <tag>^{commit}` — our tags are annotated,
   and a note on the tag object is invisible to semantic-release) and reverting the bot commits with `[skip ci]`.
   If a hand release is ever needed again, do the same. `workflow_dispatch` runs of release.yml fail resolving the
   `app.morphe.patches` Gradle plugin; only push runs work.
2. **Only "Hide ads" is confirmed** on a phone. Ask the owner about the others before building on them.
3. Issues are still enabled on the repo although the owner offers no support.
4. ~~Waze patches were built against a beta.~~ **Resolved 2026-11-16:** verified against stable 5.27.0.1 (build
   1030748), which shares the beta's exact obfuscation mapping (`ui/n/ae->c` 33 regs/5 ins, `search/e/s`,
   `search/h/au` all identical) — every patch matches unchanged. `COMPATIBILITY_WAZE` lists 5.27.0.1 and the
   experimental target; the 5.27.4.900 beta was dropped from the list on 2026-11-17 (v1.5.0-dev.2). Still untested on a phone.

## Ideas not started

- Waze: record drives without a destination (needs a driving/location signal).
- Waze: export trip history to a file instead of the clipboard.
- Waze: show waze.com drives in Recent rows too (the drive list has no destination, so they can't be matched now).

## Session log

- **2026-12-05** — Added pixiv (6.203.0) with the "Discovery feed" patch (R-18 recommendations from pixiv.net/discovery). Builds; hook method exists once in the APK; never applied to the real APK or run on a phone.

- **2026-11-17** — Owner tested dev.2 manual stop: the drive ended at arrival (19:03) and no button appeared.
  Root cause: the Stop chip was tied to `onReachedDestinationJNI` (`onArrived()`), which can fire after navigation
  ends or not at all, so `onNavigationStateChanged(false)` finalised the trip first. Fix: trigger the chip and the
  keep-running timer on `onNavigationStateChanged(false)` itself (set `arrivedAt = now` if unset), and move the chip
  to the top (Waze's arrival screen is a bottom sheet). Shipped as **pre-release v1.5.0-dev.3**. Still phone-untested.
- **2026-11-17** — Owner: "remove beta support". Dropped the Waze 5.27.4.900 beta `AppTarget` from
  `COMPATIBILITY_WAZE` (stable 5.27.0.1 + experimental remain). Shipped as **pre-release v1.5.0-dev.2** off `dev`
  (feature + this fix, `main` still v1.4.0).
- **2026-11-17** — Owner: Waze ends the drive as soon as it thinks you've arrived, cutting the timer short. They
  wanted a button to stop the timer by hand instead of fighting Waze's native arrival. Added a **manual stop timer**
  to Trip history (option `manualStop`, default on): keep the drive open past arrival, show a floating Stop chip,
  and finalise on tap / new drive / app kill / 2 h cap. Extension-only + one boolean option, no new fingerprints;
  build clean, "Trip history" still listed. Shipped as **pre-release v1.5.0-dev.1** off `dev` (by hand: Actions
  still failing; tag + `gh release create --prerelease`, `main` left at v1.4.0). Owner installs via Manager's
  pre-release channel. The Stop chip and fallbacks are untested on a phone — awaiting the owner's drive test.
- **2026-11-08** — Tools installed; Sync.ME patches (5); repo made public; v1.0.0 released by hand.
- **2026-11-10** — Waze patches (reroute, trip history); v1.1.0 released by hand; skills and handoff added.
- **2026-11-10** — New local checkout `Morphe-Patches/morphe-patches`; CLAUDE.md, HANDOFF.md and skills condensed.
- **2026-11-11** — Owner tested v1.1.0 Waze: both patches apply; Trip history v1 showed a 0-min "drive" (a route
  preview) and waze.com said "not signed in" although they were. Trip history reworked: Recent-row duration/km,
  side-menu list, GPS distance, waze.com session via the history page. Not released; test bundle sent.
  Owner tested it: drives recorded well. Then: Inbox-style screen, 2 km minimum, waze.com merge dropped in favour
  of opening Waze's own drive-history page signed in. Owner approved the list; released as v1.2.0.
- **2026-11-16** — New app CP 2.3.0 (Flutter, PairIP-wrapped): "Dark mode" by colour inversion, plus "Allow sideloading" (no-op the PairIP Play-install check that redirected to the Store on startup). Shipped as **pre-release v1.4.0-dev.1** (by
  hand: Actions is blocked, so the normal `dev` auto-prerelease never runs; built off `dev`, tag `v1.4.0-dev.1`,
  `gh release create --prerelease`, `main` left alone). A full release would be the next `v1.4.0` off `main`.
- **2026-11-11** — Reviewed Forsigh/waze-patches; added "Keep Waze alive" and "Remove ads"; owner approved, released as v1.3.0 (no phone test
  reported yet). Lead for trip history: `libwaze.so` contains `https://www.waze.com/_user/trips/`.
