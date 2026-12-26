# Handoff

Project **state** as of **2026-12-25**. Rules, build and architecture are in [CLAUDE.md](CLAUDE.md).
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
| Latest release | Stable **v1.7.0** (2026-12-25, Actions; `main` fast-forwarded to `dev`): Discovery as pixiv's second home tab, sort and search in lists, bookmark count on profiles. Before: v1.6.0 (2026-12-25): Piracola's pixiv patches with the reworked AI flagger, AI works in bookmarks, double-tap to bookmark everywhere, pixiv 6.207.0. Before: v1.5.0 (2026-12-06), v1.4.0 (2026-11-16), v1.3.0, v1.0.0 |
| Add to Morphe | `https://morphe.software/add-source?github=SledgeSune/morphe-patches` |
| Tested APKs | pixiv **6.207.0** (single universal `.apk`, in the parent folder). APKMirror `.apkm`: Waze **5.27.0.1** (stable, build 1030748) **and** 5.27.4.900 (beta, 1030749) — same obfuscation mapping, all fingerprints verified on both (in the parent folder). Sync.ME 4.71.2.1 (kept outside the repo). CP 2.3.0: single `.apk` ("antisplit") in the parent folder |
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
| **Trip history** (`history/`) | **Recording** (SharedPreferences `sledgesune_trips_v2`, JSON; old `sledgesune_trip_history` is cleared): start = `onNavigationStateChangedJNI(true)`, end = `NativeManagerBase.onReachedDestinationJNI` or navigation stop (killed app → last heartbeat, shown with `~`). Distance = GPS fixes summed by the extension's own `LocationManager` listener; fallback = drop in `onEtaDistanceChangedJNI` remaining meters. Destination from `onRoutingDestinationChangedJNI` (GenericPlace proto, parsed by reflection). Drives < 2 km (or < 3 min when distance is unknown) are dropped and hidden (route previews, traffic checks). **Recent rows**: in the "Where to?" builder (`Lcom/waze/search/h/au;`, string `…SearchEmptyStateListBuilder.Item.GenericPlaceListItem`) each Recent cell goes through `decorateRecentCell`, which sets DestinationCell `trailingText` (PlainText, duration) and `secondaryTrailingText` (Text, km) by reflection; field/class names come from their `toString()` strings, written into extension stubs at patch time. Match: venue id, then coordinates ±1500 µdeg, then title. **Side menu**: one more call to the menu-row Compose function after "Shut off" in `MainMenuActions` (`Lcom/waze/ui/n/ae;->c`, trace string `com.waze.ui.main_menu.MainMenuActions (`), icon `history_outline_24px`, click = a `Proxy` of the app's Function0 → full-screen Inbox-style page (header ← / title / ✕, insets handled) listing phone drives + Copy CSV. **waze.com**: no merging. "Drives on waze.com ›" opens the `CONFIG_VALUE_PRIVACY_DRIVE_HISTORY_URL` page in a WebView with the app's `X-Waze-Mobile-*` headers (`Lcom/waze/sharedui/web/g;->a(II)`), exactly how Waze's own page signs in (`com.waze.sharedui.web.c.loadUrl`, after `MyWazeNativeManager.isVerifiedUrl`). The old `Descartes/app/Archive/List` call needed a waze.com web login (Google blocks sign-in inside WebViews) and was removed. **Manual stop timer** (option `manualStop`, default on): Waze detects arrival early (`onReachedDestinationJNI`) and tears navigation down, cutting the recorded time short. With the option on, `onNavigationStateChangedJNI(false)` (the drive ending — the reliable trigger, since `onReachedDestinationJNI`/`onArrived()` can fire after it or not at all) keeps the trip open instead of finalising (`arrivedAt = now` if unset), GPS keeps running and a floating "Timing … · tap to stop" chip (Waze-blue `GradientDrawable`, added near the top of the activity's `android.R.id.content` so it clears Waze's arrival bottom sheet, ticks every 30 s) lets the user end the drive at the real finish time. The chip sits under the status bar and Waze's own top bar (`navbarInMainScreen`, whose height changes), re-placed on every layout; if Waze was in the background at the end it appears on resume. A drive nobody stops (new navigation, app killed, 2 h since arrival) ends **at its arrival**, with the distance up to then. No new fingerprints — reuses the existing arrival hook, activity tracking and GPS loop. | Owner tested 2026-11-11: recording, Recent rows and the side-menu row work; Inbox-style list confirmed working (v1.2.0). "Drives on waze.com ›" page and the **manual stop timer / Stop chip + fallbacks untested** |
| **Keep Waze alive** (`keepalive/`) | Option `minutes` (default 60) is written into the extension stub `minutes()`. After every config sync (`ConfigManager.onConfigSyncedFromServer` / `onConfigSyncedToServer`, shared helper `waze/shared/ConfigSyncFingerprints.kt`) the extension sets configs 858/859 `CONFIG_VALUE_POWER_BACKGROUND_TIMEOUT[_NEAR_DESTINATION]_MS` through `ConfigManager.setConfigValueLong` (native store; only Java reference is the debug list `com.waze.config.cx`). | Untested. Native code wasn't traced, so a hidden cap or a server lock may override it |
| **Remove ads** (`ads/`) | `AdsNativeManagerBase.showAdvertisementTakeoverJNI([B)` → `return-void` (full-screen ad when stopped). After every config sync, `WazeConfig` sets GOOGLE_ADS_{FEATURE,IN_CAR,DISCOVERY_PINS}_ENABLED, SEARCH_ADS{,_IN_CAR}_FEATURE_ENABLED, ADS_INVENTORY_PREDICTION_ENABLED, AD_EVENTS_FEATURE_ENABLED = false, GOOGLE_ADS_{,IN_CAR_}MAX_CONCURRENT_PINS = 0, ZSPEED_MIN_TAKEOVER_REQUEST_INTERVAL_SEC = 1e9, APP_LAUNCH_DYNAMIC_SPLASH_SCREEN_SHOW_FREQUENCY = "OFF". `WazeConfig` only writes when the value differs (a write may trigger another sync). | Untested |

Compared with Forsigh/waze-patches (GPLv3, 2026-11-11): their patches only fake the **Java** config getters, but most ad and timeout keys are read only by `libwaze.so`, so ours write into the native config store instead. Their native-write helper skips every write (`if-nez` after `getInstance()`).

### CP 2.3.0 — `patches/.../cp/` (Flutter: UI is compiled Dart in `libapp.so`; only the Java shell is patchable)

| Patch | Hook | Status |
|---|---|---|
| **Allow sideloading** (`sideload/`) | The app is wrapped by **PairIP** (Google Play protection; `com.pairip.*`, real names kept). `Application.attachBaseContext` calls `LicenseClient.checkLicense(Context)`, which checks the install came from Play and, on a sideloaded/re-signed build, opens `LicenseActivity` → Play Store. Patch: `checkLicense` → `return-void`. Without it, no patched build opens. The simpler non-patch fix is Morphe Manager's **Install as Play Store** (installer = `com.android.vending`). | Untested |
| **Dark mode** (`darkmode/`) | The app has no dark theme, so the window is colour-inverted. `FlutterFragmentActivity.onCreate` (`Lq5/k;->onCreate`, strings `cached_engine_id` + `Could not instantiate FlutterFragment subclass (`) calls the background-mode getter (`Lq5/k;->i()I`, string `background_mode`) 3 times; the 3rd result becomes the render mode and is forced to 2 = texture (a SurfaceView can't be filtered). Index 0 of onCreate → `DarkModePatch.onActivityCreate` posts a hardware layer with a ColorMatrix (invert, hue +180°, black lifted to grey 18) on the decor view, and re-applies on config changes (MainActivity handles `uiMode` itself). Flutter's `decodeSystemUiOverlayStyle(JSONObject)` (`Ls2/F;->e`, strings `statusBarIconBrightness` + `systemNavigationBarIconBrightness`) → `adjustSystemBars` converts bar colours and swaps icon brightness. Follows the phone's dark theme; option "Always dark". | Untested. Photos/maps/QR codes come out inverted; the texture renderer may be slightly slower |

### pixiv 6.207.0 (6.203.0 dropped 2026-12-25, owner's call: don't check it any more) — `patches/.../pixiv/` (since 2026-12-25 includes Piracola/Pixiv-Patched; must not be applied together with that bundle)

| Patch | Hook | Status |
|---|---|---|
| **Discovery feed** (`discovery/`) | **Since v1.7.0-dev.1 it is a fifth home tab, not a Dialog** (`HomeTab.kt`): the pager adapter (the class creating `StreetFragment` in `onBindViewHolder`) gets `getItemCount` = 5, `containsItem` < 5 and `DiscoveryFragment` in its else branch; the tab-name method's else branch returns `tabTitle()`; `onPageSelected` skips index 4 (`onTab`), so pixiv saves and maps only 0-3; the first `setCurrentItem` goes through `startTab`/`savedTab`, so the tab survives switching bottom-bar screens (not an app restart). The drawer row runs pixiv's Home row, then clicks the tab. Pictures are pixiv's own `ThumbnailView` (`NativeWork.java`): website JSON → app-API JSON → `PixivIllustApiModel` filled by field name (kept in both versions; `Unsafe.allocateInstance`) → pixiv's converter (class name injected by the patch); any failure falls back to the old plain cell. Long press = pixiv's menu via `IllustItemViewHolder.bind$lambda$1`, with the full work from `v1/illust/detail` so Save has the originals. `DiscoveryFragment` may only use Fragment members R8 kept (`<init>`, `onCreateView`, `onDestroyView`). Lists are kept while the process lives. Not done: swiping between works from this tab (the list has no original files). **v1.7.0-dev.2:** the tab is second, so every tab number between the pager and pixiv is translated (`HomeTabs`: shown 0-4, pixiv 0-3): page choice `pixivTab`, names `tabName`, saving `onTab`, start `startTab`, and 6.207.0's analytics screen name `screenTab` ("Unknown home tab" throws there on any other number; dev.1 missed it). When updating pixiv, list every reader of the home pager's `getCurrentItem`. Buttons: list (Discovery / New) + rating (All / Safe / R-18). *Older notes:* The app's home feed (`POST /v1/home/all` "Street", and `/v1/illust/recommended?filter=for_android`) is filtered server-side, no R-18 parameter. Patch: index 0 of `NavigationView.setNavigationItemSelectedListener` (Material library, real name; Piracola hooks the same method, both inserts run) → extension adds a "Discovery (R-18)" row (only to menus that have `drawer_menu_home`) with its own `OnMenuItemClickListener` (runs before pixiv's drawer listener). Page: full-screen Dialog, All/R-18/Safe tabs, 3-column grid from `www.pixiv.net/ajax/discovery/artworks?mode=…&limit=60` (`body.thumbnails.illust`, needs the web `PHPSESSID` — 401 without), endless scroll, tap → `https://www.pixiv.net/artworks/<id>` with `setPackage` (pixiv's `IntentFilterActivity`). Sign-in: WebView on accounts.pixiv.net (CookieManager), or paste a PHPSESSID; sign out expires it. **dev.5:** grid copies pixiv's `feature_commonlist_view_thumbnail` (2 columns, 4dp gaps, app drawables `feature_component_ic_button_like[d]` / `feature_commonlist_ic_thumbnail_multiple`, `colorCharcoal*` theme attrs); heart = **app API** since dev.8 (`POST app-api.pixiv.net/v2/illust/bookmark/add` `illust_id&restrict=public`, `v1/illust/bookmark/delete` `illust_id`) with `Bearer` = `AccountManager.peekAuthToken(account of type net.pixiv, "unlimited")` + App-OS/App-Version/PixivAndroidApp UA; the web route (`/ajax/illusts/bookmarks/add` + scraped CSRF) got HTTP 403 on the phone. Token can be stale (app refreshes it on its own requests) → error toast says to open a work first; tap = explicit `IllustDetailSingleActivity` + long extra `ILLUST_ID` (the `/artworks/` link went through the splash screen). **dev.6:** row moved below Home (reflection: every `ArrayList` field of the menu that holds both items, then `setVisible` false/true to rebuild); horizontal swipe on the grid (`SwipeFrame`) switches All/R-18/Safe. **dev.7:** one `Feed` per tab (list, seen ids, scroll position) kept while the page is open; tapping the shown tab scrolls to top; pull down at the top (spinner in `SwipeFrame`) or ⋮ → Refresh fetches a new batch and swaps it in. | dev.4–dev.6 confirmed by owner 2026-12-05 (feed, look, direct open, drawer order, swipe). dev.7–dev.8 confirmed (grid heart works via app API). **dev.9–10:** tabs "New · All / R-18 / Safe" (modes `unfollowed`, `unfollowed_r18`, `unfollowed_safe`) = `mode=all` minus artists you follow: `GET /ajax/user/<self>/following?offset&limit=100&rest=show|hide` (self id = digits before `_` in PHPSESSID), cached in memory 1 h / refetched on pull-to-refresh of that tab; batches adding < 12 visible works chain another load. Works (owner, 2026-12-06). Home tab: owner confirmed v1.7.0-dev.2 ("all working").** |
| **Double-tap to bookmark** (`doubletap/`) | `Pixiv.onCreate` index 0 registers activity callbacks; every `jp.pxv.*` activity gets its `Window.Callback` wrapped in a Proxy on start. **Work page and lists:** a DOWN on a picture is held; a second DOWN within the double-tap time presses the picture's heart (`floating_like_button` on the work page, the one `LikeButton` in the same card in lists, never crossing a scroll container), else the events are replayed unchanged. Touches on a gliding list, hearts, avatars and icons (< 56 dp) pass straight through. **Home feed** (Compose, no view per picture): the tap goes through, `d94.a` (6.203: `a54.a`, matched by strings) records the work, and `Fragment.startActivity(Intent)` waits for the double-tap time; a second tap on the same work likes it through a throwaway `LikeButton.setWork(work)` + `performClick()`. **Discovery page:** same wait, then its own bookmark call. Never unlikes: liked state = `isBookmarked=` in `toString()` of the work held by the button. Not covered: full-screen viewer (double-tap zooms there), novels on the home feed, pictures with no heart in their card | Work page works (owner, 2026-12-06, dev.11). Lists, home feed, Discovery: "confirmed working" (owner, 2026-12-25, v1.6.0-dev.4) |
| **Sort and search lists** (`listsort/`, v1.7.0-dev.3) | pixiv's API can't sort or search these, so an OkHttp interceptor (`ListSort`, installed in `OkHttpClient.<init>`) reads the whole list, arranges it and answers the app's own request 30 works at a time with made-up `next_url`s (`sledgesune_list`/`sledgesune_from`, answered without network). Requests: `/v1/user/illusts`, `/v1/user/novels`, `/v1/user/bookmarks/illust\|novel` (profile preview, other people's) and **`/v1/search/bookmark/illust\|novel` (your own bookmarks page; no `user_id`, has `total`)**. pixiv's client has a 60 s limit per call and no read limit, so `RealCall.timeoutEarlyExit` (by reflection) plus 20 s per page replaces it. `ListSortScreens` (activity callbacks from `Pixiv.onCreate`) adds the floating button to the profile, work-list and bookmark activities; applying opens the same activity again with its `WORK_TYPE`; your own bookmarks page is refreshed through its pull-to-refresh listener instead (v1.7.1-dev.1, **untested on a phone**), because reopening forgot Public/Private and its filters. A list cut short by an error is shown but never cached, and only IOExceptions may leave the interceptor (anything else crashes the app). Choices last until the last such screen closes. Nothing obfuscated is matched. Works (owner, dev.3). **Bookmark count (works, owner, dev.4):** the app drops `total_illust_bookmarks_public`, so `showBookmarkCount` asks `v1/user/detail` once per profile and writes "N works" over "All", finding the heading by its text and `read_more_text_view` on every layout. No such total for novels or private bookmarks. |
| **Pixiv AI Work Flagger** (`aiflag/`) | Piracola's, largely rewritten. Hooks: `ThumbnailView.d`, `DetailBottomBarView.setWork`, `DetailImageViewHolder.bind` (work and page index taken from its own first two field reads), `OkHttpClient.<init>(Builder)`, `Pixiv.onCreate`. **Fields are read from the model's `toString()`**, which keeps the real names (`WorkInfo.kt`): R8 renames them every release (illustAiType was `w` in 6.203, `x` in 6.207), which had silently broken the label. `AiRules.kt` decides (label, tag, artist list, trusted artists); only pixiv's own label adds an artist to the list. Changes redraw what is on screen (`AiUiHelper.refresh`). The home feed is Compose, so it can only be filtered, in "hide" mode, from the `/v1/home/all` answer (`AiHomeFilter.kt`). Discovery uses the same rules | Unit-tested, applies to both versions; **not run on a phone** |
| ↳ AI works in your bookmarks (`AiBookmarksPage.kt`) | Page opened from the AI settings. Reads `v1/user/bookmarks/illust` (public, then private) with the app's own token and the account's `userId` user data, lists what `AiFilterConfig.check` flags, removes ticked ones with `v1/illust/bookmark/delete`. Only pixiv's own label is ticked by default. 0.4 s between requests, waits 30 s on a rate limit. Novels aren't covered | Scan confirmed on phone; removing not yet |
| Adblocker, Bookmark Threshold, Browsing History, Downloader, Enhanced Viewer, Novel Text Copy, OLED Dark Theme, Popular Search Trial / Unlock, Premium Features, Search Ranking, Drawer Entry | Copied from Pixiv-Patched v1.9.4 (reference clone in the parent folder), packages renamed. Only change: Enhanced Viewer reads page addresses from `toString()` (its `u` field moved in 6.207) | Apply to both versions; our build **not run on a phone** |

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
2. In Sync.ME, CP and Waze, the rows marked untested still are. Ask the owner before building on them.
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

- **2026-12-25** — Whole-repo audit (11 findings), owner: "fix all", plus "the stop timer button is below the top bar" in
  Waze. Waze: button under the top bar, shown on resume, forgotten drives end at arrival. pixiv: search page memory keyed
  on every filter, reopened novels move up in history, shared helpers in `Shared.kt`, one OkHttp hook. CP: one theme
  listener. `release.yml` runs the unit tests first and pins the release action; the hand-release skill is gone.
- **2026-12-25** — Review of v1.6.0..v1.7.0, owner: "fix all". Sort and search: dropped connection or garbled page keeps what was
  read, partial lists not cached, private bookmarks stay selected, loading test added. Shipped as v1.7.1-dev.1.
- **2026-12-25** — Owner on v1.7.0-dev.4: "working, make it a full release", and drop 6.203.0. Released as v1.7.0.
- **2026-12-25** — Owner on v1.7.0-dev.3: "working". Asked for the number of bookmarks beside "Illust/Manga bookmarks" on
  profiles (row above). Shipped as v1.7.0-dev.4; awaiting the phone test.
- **2026-12-25** — Owner on v1.7.0-dev.2: "all working". Asked for sorting (date, bookmark count) and search in profiles and
  bookmark lists: new "Sort and search lists" patch (row above). 16/16 patches apply to 6.207.0 and 6.203.0, hooks
  inspected, 35 unit tests pass. Shipped as v1.7.0-dev.3; awaiting the phone test.
- **2026-12-25** — Owner: make Discovery the second tab and condense its six buttons into Discovery/New x All/Safe/R-18.
  Done, plus a fix for a likely crash in dev.1 on 6.207.0 (screen name, row above). Shipped as v1.7.0-dev.2.
- **2026-12-25** — Owner: the Discovery page "feels just like an external app"; wanted it part of pixiv, design left to
  us. Moved it into a fifth home tab with pixiv's own thumbnails and long-press menu (row above). 15/15 patches apply to
  6.207.0 and 6.203.0, patched code inspected, unit tests pass. Shipped as v1.7.0-dev.1; awaiting the phone test.
- **2026-12-25** — Owner: "implement double tap to bookmark everywhere". Extended the patch to lists, the home feed and
  the Discovery page (row above); v1.6.0-dev.4. Owner: "double tapping confirmed working".
- **2026-12-25** — Owner on v1.6.0-dev.1: "looking good". Asked for a way to check and remove bookmarked AI works: added
  the bookmarks page above (v1.6.0-dev.2). Their phone test: the scan works (11 found in 1654), but the page sat under
  the system bars; `PageHost.keepClearOfBars` now pads every Pixiv-Patched page (v1.6.0-dev.3). Owner: both the bar fix and removing work.
- **2026-12-25** — Owner: "copy all of their patches to our repo; priority is fixing and improving the AI flagger and
  blocker". Copied Pixiv-Patched v1.9.4, moved the pixiv Java files to `extensions/pixiv`, reworked the flagger, added
  6.207.0, and added `gradlew tryPatches`: 15/15 patches apply to 6.207.0 and to 6.203.0 (its dex files inside the
  6.207.0 APK). Shipped as the next v1.6.0 pre-release. Awaiting the owner's phone test.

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
