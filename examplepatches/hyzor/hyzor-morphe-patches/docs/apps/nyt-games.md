# NYT Games

Package `com.nytimes.crossword`, supported target `6.53.0` (versionCode `6428696`, APKM).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/nytgames/`](../../patches/src/main/kotlin/dev/hyzor/patches/nytgames/).

| Patch | Default | What it does |
|---|---|---|
| Unlock Subscription | on | Reports the account as an active Games subscriber (client-side only). |
| AMOLED Black | on | Native UI only: paints the app's own dark theme pure black (`#000000`). The games are WebViews and stay dark grey. |
| Disable tracking | on | Stops AppsFlyer attribution, Datadog, Firebase Analytics/Crashlytics/Performance/Sessions and the Google Mobile Ads SDK; removes the advertising-ID and install-referrer permissions. |

This is a port of [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches)'
6.33.0 patch. The newer build flattened the delegate chain that patch's fingerprint was
written against, so the hook had to be re-resolved; `Fingerprints.kt` documents how the
method was identified.

## Port notes

### 6.52.0 → 6.53.0

The subscription and theme hooks did not move, and the tracking fingerprints and manifest
targets all still resolve:

| Role | 6.48.0 | 6.50.0 | 6.51.0 | 6.52.0 | 6.53.0 |
|---|---|---|---|---|---|
| `isSubscribedForGames` | `P()` | `P()` | `P()` | `P()` | `P()` |
| `isSubscribedAndLinked` | `E()` | `D()` | `D()` | `D()` | `D()` |
| `isSubscribedViaGooglePlay` | `K()` | `J()` | `J()` | `J()` | `J()` |
| `hasUnlinkedSubscription` | `R()` | `R()` | `R()` | `R()` | `R()` |

The one code-shape change is `P()`: 6.52.0 had flattened it to a single `iget-boolean` of
`NYTUserState.f` plus `return` (15 code units), while 6.53.0 restored the delegate chain
(`SubauthEntitlementClientImpl.b` → `Subauth.e` → `SubauthComponent.c()` → `NYTUserImpl.d` →
`NYTUserState.f`, about 30 code units). It is still the only method in
`SubauthEntitlementClientImpl` that executes an `iget-boolean`, so the `IGET_BOOLEAN`
fingerprint still resolves uniquely and the patch (prefix `const/4 v0, 1` + `return v0`) is
unchanged.

`ExtendedColorsKt.<clinit>` still has exactly one `const-wide` each for `0xFF2A2A2A` and
`0xFF121212`; `res/values-night/colors.xml` and `res/values/colors.xml` keep every name
`AMOLED Black` rewrites, and `res/values-night/styles.xml` still has the `AppTheme` block.
Datadog's `b(ReleaseAppCrosswordApplication, Configuration)SdkCore`,
`DataCollectionArbiter.isAutomaticDataCollectionEnabled()Z`, AppsFlyer's
`AFb1tSDK.init`/`start`/`getAppsFlyerUID`, all five tracking permissions and the disabled
providers/services/receivers are unchanged. The target still declares `minSdkVersion 29`
(versionCode `6428696`).

The home archive UI changed shape in 6.53.0: each puzzle's home card is a horizontal carousel;
swipe left on The Crossword card row to reach the date cards and the **Archive** card, which
opens **The Crossword Archive** (`Dec 2026` calendar). `The Midi` has the same row below it.

### 6.51.0 → 6.52.0

The subscription and theme hooks did not move. `SubauthEntitlementClientImpl` kept its name
and every one-letter getter:

| Role | 6.48.0 | 6.50.0 | 6.51.0 | 6.52.0 |
|---|---|---|---|---|
| `isSubscribedForGames` | `P()` | `P()` | `P()` | `P()` |
| `isSubscribedAndLinked` | `E()` | `D()` | `D()` | `D()` |
| `isSubscribedViaGooglePlay` | `K()` | `J()` | `J()` | `J()` |
| `hasUnlinkedSubscription` | `R()` | `R()` | `R()` | `R()` |

`P()` is still exactly one `iget-boolean` of `NYTUserState.f` followed by `return` (15 code
units), and it is still the only `iget-boolean` in `SubauthEntitlementClientImpl` — the
`IGET_BOOLEAN` fingerprint filter does not drift onto the other getters. The `k()`
any-entitlement helper is still there; nothing uses it.

`ExtendedColorsKt.<clinit>` still builds both palettes from `const-wide` literals, and
`0xFF2A2A2A` and `0xFF121212` each occur exactly once as `const-wide` in `<clinit>` (the
other jadx sightings are register reuse), so the patch rewrites two constants.
`res/values-night/colors.xml` and `res/values/colors.xml` keep the same names and values,
and `res/values-night/styles.xml` still has the `AppTheme` block the patch appends its
`windowBackground`/`navigationBarColor` items to. The `#424242` and `#363636` palette
entries are still left grey on purpose. The APK still declares `minSdkVersion 29`.

The one hook that moved is Datadog's initializer, and it changed shape rather than name:

| | 6.51.0 | 6.52.0 |
|---|---|---|
| `Datadog.b` | `(Landroid/app/Application;Lcom/datadog/android/core/configuration/Configuration;)V` | `(Lcom/nytimes/games/core/ReleaseAppCrosswordApplication;Lcom/datadog/android/core/configuration/Configuration;)Lcom/datadog/android/api/SdkCore;` |

In 6.52.0 the method returns the `SdkCore` it creates (or the existing one, or `null` when
the site hash fails), and R8 narrowed the first parameter from `Application` to the app's
own `ReleaseAppCrosswordApplication` subclass. Its sole caller,
`DatadogModuleKt.c(ReleaseAppCrosswordApplication)`, now null-checks the result
(`move-result-object`, `if-nez`) and skips the rest of setup on null — the branch the SDK's
own hash-failure `return null` already exercised. So the hook becomes `returnEarlyNull()`
instead of `returnEarlyVoid()`; the effect is unchanged (the SDK core is never created and
every later `Datadog.a(name)` resolves to the no-op core). The other four tracking hooks
(Crashlytics' `DataCollectionArbiter`, AppsFlyer's `AFb1tSDK.init`/`start`/`getAppsFlyerUID`)
kept their signatures, and the manifest half needed no change: all five tracking
permissions and every provider/service/receiver the patch disables are still declared
(`SessionLifecycleService` is still absent and still best-effort).

### 6.50.0 → 6.51.0

Nothing moved (see the table above). One compatibility change: the target now declares
`minSdk = 29`. Morphe Desktop 2.5.0 rejects a target whose `minSdk` is below the APK's (a
missing one is treated as below), and 6.51.0 declares `minSdkVersion 29`. Without it the
apply still completes, but prints an `ERROR` line about the target and every device below
Android 10 is offered a build it cannot install.

### Earlier ports

6.50.0 kept the `P()` hook but renamed the neighbouring getters `E()`/`K()` → `D()`/`J()`.
6.48.0 was the first port in this tree; its `E()`/`K()` letters are in the table above.

## How the app decides you are a subscriber

The games code does not verify a receipt. The subauth library keeps a local user state
(`NYTUserState`) with three booleans — signed in, has an active entitlement, has a linked
entitlement — and `SubauthEntitlementClientImpl` exposes them:

| Method | Name (from the in-app developer settings) | Reads |
|---|---|---|
| `P()` | `isSubscribedForGames` | the active-entitlement bit |
| `D()` | `isSubscribedAndLinked` | `SubscriptionLevel` is *registered + subscribed + linked* |
| `J()` | `isSubscribedViaGooglePlay` | Play entitlements contain `Games` |
| `R()` | `hasUnlinkedSubscription` | `SubscriptionLevel` is an unlinked subscriber |

`P()` is the one the rest of the app treats as "subscribed":

- `AppEntitlementsImpl.e()` → `SubauthRxJavaClientImpl.i()` →
  `GamesSubauth2PurchaseClientImpl.d()` → `P()` → `UserEntitlements.statusFlow` →
  `EntitlementStatus`, which `GameAvailabilityCalculator`, the archive screens and the
  bonus-puzzle paywall read;
- `GamesHybridUserConfig.isSubscribed`, handed to the WebView games;
- ads, analytics and reporting targeting (`AppTargetingImpl`, `EventTrackerUserGeneratorImpl`,
  the Statsig Duolingo-acquisition flag, `BugReportingRepositoryImpl`).

The patch forces only `P()` to `true`. The signed-in and linked bits are left alone on
purpose: forcing them changes `NYTUserImpl.d()` to *registered + subscribed + linked*, and
the app then tries to load a profile for a session that does not exist — that is the
"Oops, something went wrong" Me-page bug noted in the reference patch.

## What the patch changes

| Patch | Hook | Effect |
|---|---|---|
| Unlock Subscription | `SubauthEntitlementClientImpl.P()Z` | Body is prefixed with `const/4 v0, 1` + `return v0`; the original `iget-boolean` remains unreachable. |
| AMOLED Black | `ExtendedColorsKt.<clinit>` | Each `const-wide` holding `0xFF2A2A2A` or `0xFF121212` becomes `0xFF000000`. |
| AMOLED Black (resources) | `res/values-night/colors.xml`, `res/values/colors.xml` | Page/sheet/toolbar/`wordlePrimary` and the `*AlwaysDark` colours become `#ff000000`. |
| AMOLED Black (theme) | `res/values-night/styles.xml` | `AppTheme` gets `android:windowBackground` and `android:navigationBarColor` = `#ff000000`. |
| Disable tracking | `Datadog.b(ReleaseAppCrosswordApplication, Configuration)SdkCore` | `Datadog.initialize` returns `null` before the SDK core exists (its caller `DatadogModuleKt.c` null-checks and skips setup); RUM, logs and the OkHttp tracing interceptor resolve to the SDK's no-op core. |
| Disable tracking | `DataCollectionArbiter.isAutomaticDataCollectionEnabled()Z` | Crashlytics' upload gate is forced to `false`. |
| Disable tracking | `AFb1tSDK.init(...)`, `start(Context)`, `getAppsFlyerUID(Context)` | AppsFlyer is never initialised, no session is sent, and the ID the app stores in ET2 is empty. |
| Disable tracking (manifest) | `AndroidManifest.xml` | Firebase flags pinned off; AD_ID/`ACCESS_ADSERVICES_*`/install-referrer permissions removed; GMA and Datadog auto-init providers, the analytics services/receiver and the install-referrer receiver disabled. |

The resource half is a non-listed helper patch (`name = null`) that `amoledBlackPatch`
depends on, so it never appears in the patch list.

## Third-party tracking

6.53.0 ships six third-party SDKs. `Disable tracking` removes the collection from five of
them and leaves the ones the app needs to function:

| SDK | Role in this app | Patch treatment |
|---|---|---|
| AppsFlyer | Install/session attribution. `CrosswordApplication.onCreate` inlines `subscribeForDeepLink` → `init` → `getAppsFlyerUID` → `start`, then sends the AppsFlyer ID to ET2 as `appsflyer-id`. | `init` returns null, `start(Context)` is a no-op, `getAppsFlyerUID` returns null. |
| Datadog | RUM, logs and an OkHttp tracing interceptor (`DatadogModule`, `DatadogGamesWebViewTracker`). | `Datadog.initialize` returns `null` (6.52.0 returns the `SdkCore`; the caller null-checks it and skips setup); the SDK's own no-op core is all the app ever sees. |
| Google Analytics for Firebase | Automatic `first_open`/`session_start`/screen events. `FirebaseAnalytics.logEvent` has no call site in the app. | Manifest flags (`firebase_analytics_collection_deactivated`, `google_analytics_adid/ssaid_collection_enabled`) plus the measurement service/receiver disabled. |
| Firebase Crashlytics | Crash reports. `onCreate` forces `setCrashlyticsCollectionEnabled(true)` on every start. | `DataCollectionArbiter.isAutomaticDataCollectionEnabled()` returns `false`, so reports and IDs are never collected or uploaded. |
| Firebase Performance / Sessions | Trace and session collection. | `firebase_performance_collection_*` and `firebase_sessions_enabled` pinned off. |
| Google Mobile Ads | Ad SDK; the games code makes no `MobileAds.initialize()` call (the subscription patch hides the ad surfaces). | `MobileAdsInitProvider` disabled, `AdService` disabled, and the AD_ID / `ACCESS_ADSERVICES_*` permissions removed. |

Also removed or disabled: the `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE`
permission, `com.nytimes.games.core.util.InstallReferrerReceiver` (it forwards the Play
referrer to ET2), and the Google Analytics `AppMeasurementReceiver`.

### What is deliberately left alone

- **Statsig** — its remote config is the app's feature-flag source (for example the Duolingo
  acquisition, Crossword family-week and Abra flags), so switching the SDK off is a functional
  change. The gateway is `https://www.nytimes.com/statsig`, i.e. the app's own host, and the
  user object carries the Android ID as a custom `agent_id` plus timezone and device type.
  This is the one remaining third-party collector; the patch does not touch it.
- **DataDome** — the subauth network stack routes every request through its bot-detection
  interceptor, and a challenge would break sign-in. It is a security control, not telemetry.
- **Iterate surveys** — loads only when the app decides to show a survey; a feature, not
  background collection.
- **Firebase Installations / Remote Config / Messaging** — push notifications and Remote
  Config depend on them, so `FirebaseInitProvider` stays enabled and the installation ID still
  exists. With Analytics/Crashlytics/Performance/Sessions off it is not used for measurement.
- **Amazon Ads** — the APS/DTB activities are declared but the games code has no initialisation
  or ad-request call site; the library is inert. Removing it would be a repackaging change,
  not a patch.

The Fides consent blocker (`tcf_blocker_*` strings, `TCFViewModel`) is **not** patched. It
still appears on first launch and records the user's choice, but the SDKs above stay silent
whichever choice is made.

## First-run onboarding

6.53.0 was verified as an in-place update over 6.51.0 with the account session retained, so
its clean-install onboarding was not re-walked. **FILL: NYT Games 6.53.0 clean-install
onboarding** — the next clean install must confirm the Welcome/terms/Fides dialogs and the
landing screen. In 6.53.0 the Games home still lands on the Play tab, the **Year In Games
2026** sheet appears over it (Back dismisses it), and the puzzle cards are horizontal
carousels: swipe left on The Crossword row to reach the date cards and the **Archive >**
card. The 6.52.0 clean-install path recorded below is the latest full walkthrough:

Clean-install tap path on 6.52.0 (transcribed 2026-12-12; screenshots in
`screenshots/6.52.0__stock_*.png` / `6.52.0__patched_*.png`):

1. Stock only: the **Welcome! Let's play.** sheet ("Subscribe now for 75% off" / **Log in** /
   **Play without an account**, plus a Close ✕). Tap **Play without an account** (or ✕). The
   patched build does not show this sheet — it cold-starts straight onto the home behind the
   terms dialog, because the upsell is gated on the subscription bit the patch forces.
2. **We've updated our terms.** dialog → **Continue**.
3. Fides privacy dialog ("Manage privacy preferences", "We and our 336 vendors…") → **Reject
   all** (or Accept all / Manage Preferences). The patch does not suppress this dialog; the
   SDKs stay silent whichever choice is made.
4. A **Year In Games 2026** sheet may appear over the home — dismiss with Back.
5. Lands on the Games home (Play tab). **Me** (bottom right) → gear icon (top right) opens
   Settings. No account is needed for the home, the puzzle screens, or the Me page, which
   renders anonymously ("Ready to unveil your stats and badges?").

Sign-in is only needed for the stats and archive checks, and it is started from **Me** — the
patched build does not sign in on the user's behalf. Cold start with a session already
established goes straight to the home screen.

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, every public patch depends on it.
Checked statically on 6.53.0 (2026-12-24): the default patch set applies with `--validate` and
the stock SHA-1 is in the patched DEX.

Device A/B on the Pixel 9 emulator (Android 16, 2026-12-24), both builds of 6.52.0 signed with the
project key and updated in place: the build without the fix logged `403 Forbidden`
(`PERMISSION_DENIED`, reason `ACCESS_DENIED`) from `firebaseinstallations.googleapis.com` on
every launch; with the fix, two launches logged no refusal. 6.52.0 is the
version that was installed, not the current target. Delivery of an actual push was not tested.

## On-device verification

### 6.53.0

Verified on the physical **Pixel 9, Android 17 (API 37), arm64-v8a, 1080x2424** on 2026-12-23,
as an in-place update from the project-key-signed 6.51.0 install. The free-account session and
the stored Fides choice were retained, so the account, stats, archive and bonus surfaces were
tested signed in; the stock 6.53.0 build was not installed or walked for A/B comparison.

Build and apply:

- bundle `patches-1.23.1-dev.1.mpp` built from this branch (JDK 21), applied with **Morphe CLI
  v2.8.0**;
- `--validate`, `--exclusive` for the three patches; all seven fingerprints matched exactly
  once and `5 of 41,510 classes` were made mutable, plus `3` decoded resource files;
- output signed with the project key
  (`07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`, verified with
  `apksigner`);
- static read-back of the patched DEX/APK: `Datadog.b(...)SdkCore` begins `const/4 v0, 0` +
  `return-object v0`; `SubauthEntitlementClientImpl.P()` begins `const/4 p0, 0x1` + `return p0`;
  `ExtendedColorsKt.<clinit>` has two `0xff000000` `const-wide` literals and no `0xff2a2a2a` /
  `0xff121212`; the night `colors.xml` / `styles.xml` edits and the manifest permission removals
  read back as expected.

| Surface | Patched 6.53.0 result |
|---|---|
| Cold start / home | Games home directly, **Year In Games 2026** sheet over it (Back dismisses); no Welcome/upsell sheet or sale banner, no Subscribe card |
| Bonus puzzles card | “Sixy Sudoku! December week 2 puzzles are here.”, **NEW PUZZLES AVAILABLE**, `0/5 PLAYED` |
| Bonus sheet | **December Week 4** list opens; *Wordle in 1* detail shows **Play** and the game loads its how-to-play sheet |
| Me page | signed-in stats render (“Hi, puzzle pro.”, Spelling Bee, Wordle, Connections); no “Oops, something went wrong” |
| Me → Settings | `NYT GAMES SUBSCRIBER` above the account email, no Subscribe row |
| Crossword archive | horizontal swipe on The Crossword card row reveals date cards and **Archive >**; **The Crossword Archive** opens the `Dec 2026` calendar with no paywall |
| AMOLED Black (dark mode) | Dark Mode screen and dark Play home sampled `srgba(0,0,0,1)` at (540,1200) and (540,300); native cards keep their own colours |

Tracking (`Disable tracking` applied, same patched install):

- `adb shell dumpsys package com.nytimes.crossword` lists none of `AD_ID`,
  `ACCESS_ADSERVICES_*` or `BIND_GET_INSTALL_REFERRER_SERVICE`;
- `logcat` shows `I FA: App measurement deactivated via the manifest`, zero `AppsFlyer` or
  `Datadog` lines, no `FATAL EXCEPTION`, and the `crash` buffer stays empty after cold start,
  bonus play, archive and dark-mode navigation.

Screenshots: `6.53.0/screenshots/01-coldstart.png` through `21-crossword-calendar.png` in
`.tmp/nyt_games/6.53.0/` (cold start, home, Me, Settings, dark-mode screen, dark home, bonus
sheet/detail/game, crossword detail/game/clues/menu, archive row/calendar).

**What was not exercised:** clean-install onboarding on 6.53.0 (update kept data); the stock
6.53.0 A/B comparison; the Play purchase/restore flow; one-time Game Packs; pushes; and the
WebView games' own dark theme.

### 6.52.0

Verified on the **API 36 x86_64 emulator** (`sdk_gphone64_x86_64`, ARM translation via
`libndk_translation`, so the arm64-v8a split runs) on 2026-12-12, first anonymous (no
account) on a clean install, then signed in to a free NYT account on the same patched
install. Stock 6.52.0 (`install-multiple` of base + arm64 + en + xxhdpi splits) was walked
first, then replaced by the patched build on the same emulator.

Build and apply:

- bundle `patches-1.22.2.mpp` built from this branch (JDK 21), applied with **Morphe CLI
  v2.6.3** (patcher 2.8.2);
- `--validate`, `--exclusive` for the three patches; all seven fingerprints matched exactly
  once and `5 of 41,228 classes` were made mutable, plus `3` decoded resource files;
- output signed with the project key
  (`07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`, verified with
  `apksigner`).
- Static read-back of the patched DEX: `Datadog.b(...)SdkCore` begins `const/4 v0, 0` +
  `return-object v0`; `SubauthEntitlementClientImpl.P()` begins `const/4 v0, 1` + `return`;
  `ExtendedColorsKt.<clinit>` holds two `0xff000000` `const-wide`s and no `0xff2a2a2a` /
  `0xff121212`; `aapt2 dump badging` lists none of the five tracking permissions.

| Surface | Stock 6.52.0 | Patched 6.52.0 |
|---|---|---|
| Cold start | Welcome upsell sheet over home | home directly (no Welcome sheet), terms dialog on top |
| Me → Settings header | `NOT SUBSCRIBED`, **Subscribe** row | `NYT GAMES SUBSCRIBER`, no Subscribe row |
| Play home | “Sale: Offer Won’t Last” banner, “Subscribe to Games” card | no sale banner, no Subscribe card |
| Bonus puzzles card | “Start solving for free” | “NEW PUZZLES AVAILABLE” |
| Bonus sheet | (not opened on stock) | “December Week 2” list; *Wordle in 1* detail shows a **Play** button |
| Crossword archive | (not opened on stock) | Dec 2026 calendar opens, no paywall |
| Me page (anonymous) | “Ready to unveil your stats and badges?” | same (the patch does not sign in) |

AMOLED Black, dark theme (`Settings → Dark Mode → Dark`, sampled from the screenshots with
ImageMagick): the Dark Mode screen background at (540,1200) is `#000000` (`srgba(0,0,0,1)`)
on patched, and the Play home top background is `#000000`. The stock 6.52.0 dark surfaces
were not sampled; the 6.51.0 record below has the stock `#2A2A2A` → patched `#000000` A/B
for the same palette, and the patched DEX read-back above shows the two greys rewritten.

Tracking (`Disable tracking` applied, same patched install):

- `adb shell dumpsys package com.nytimes.crossword` lists none of `AD_ID`,
  `ACCESS_ADSERVICES_*` or `BIND_GET_INSTALL_REFERRER_SERVICE` (stock lists all of them,
  granted).
- `logcat` shows `FA: App measurement deactivated via the manifest`; there are **zero**
  `AppsFlyer` or `Datadog` lines. (The `FA: Event not sent since app measurement is
  disabled` line seen on 6.51.0 did not appear in this capture; the deactivated line and the
  absent permissions are the recorded evidence here.)
- The Mini crossword game screen loads (timer `00:00`, intro sheet) with no
  `FATAL EXCEPTION`, and the `crash` logcat buffer stays empty — the patched
  `Datadog.initialize` returning `null` is exercised on every cold start through
  `DatadogModuleKt.c` without breaking startup or gameplay.

Signed in to a free account on the same patched install (later on 2026-12-12; account
details not recorded):

- the home greets with “Welcome back.” and the signed-in `0/4 PLAYED` card, with no sale
  banner;
- the Me page renders the stats and badges (“Hi, puzzle pro. Check out your
  achievements.”, Spelling Bee counts) and does **not** show the “Oops, something went
  wrong” profile error that forcing the signed-in and linked bits causes — `P()` is still
  the only bit the patch changes;
- Me → Settings reads `NYT GAMES SUBSCRIBER` above the account, with no Subscribe row and
  no Log In row;
- the bonus *Wordle in 1* detail still shows its **Play** button and the Crossword archive
  still opens the Dec 2026 calendar;
- `logcat` for the signed-in session still shows `FA: App measurement deactivated via the
  manifest` and zero `AppsFlyer`/`Datadog` lines, with no `FATAL EXCEPTION`.

Screenshots: `screenshots/6.52.0__stock_*.png`, `6.52.0__patched_*.png` and
`6.52.0__signedin_*.png` in `.tmp/nyt_games/6.52.0/` (welcome, terms, consent, home, Me,
Settings, dark-mode, bonus, archive, Mini game, and the signed-in Me/Settings/bonus/archive
captures).

**What was not exercised:** the Play purchase/restore flow, one-time Game Packs, pushes,
the stock archive/bonus paywalls on 6.52.0 (stock was only walked to Me → Settings), and the
WebView games' own dark theme (the web app's colours are outside the APK).

### 6.51.0 (previous target)

Verified on a physical **Pixel 9, Android 17 (API 37), arm64-v8a, 1080x2424**, on
2026-12-01, first with an **anonymous** install and later the same day signed in to a **free**
NYT account.

Build and apply:

- bundle `patches-1.13.0.mpp` built from this branch, applied with **Morphe Desktop v2.5.0**
  (patcher 2.6.0);
- `--validate`, `--exclusive` for the three patches; all seven fingerprints matched exactly
  once and `5 of 41,075 classes` were made mutable, plus `3` decoded resource files;
- output signed with the project key
  (`07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`).

The same APKM was installed as stock first (`adb install-multiple` of `base.apk` + the
arm64/xxhdpi/xxxhdpi/language splits) and its screens were captured before uninstalling it.
The two builds were exercised on the same device, the same day, with the same anonymous
state.

| Surface | Stock 6.51.0 | Patched 6.51.0 |
|---|---|---|
| Me → Settings header | `NOT SUBSCRIBED`, **Subscribe** row | `NYT GAMES SUBSCRIBER`, no Subscribe row |
| Play home | “Sale: Limited Time Offer” green banner, “Subscribe to Games”, locked tiles | no sale banner, no Subscribe card, no lock badges |
| Bonus puzzles card | “Starter set / Try these puzzles for free” | “November Week 4”, **NEW PUZZLES AVAILABLE** |
| Bonus sheet | Starter set + November Week 4 | November Week 4 with its puzzles; *Wordle in 1* opens a detail page with a **Play** button |
| Wordle archive | “Access all past Wordle puzzles.” + Subscribe | December 2026 calendar opens; no paywall |
| Me page (anonymous) | “Ready to unveil your stats and badges?” | same (the patch does not sign in) |

The same build was then signed in to the free account (`jesper.hansson.f@gmail.com`):

- Me → Settings reads `NYT GAMES SUBSCRIBER` above the account email, with no Subscribe row;
- the Me page renders the stats and badges (“Hi, puzzle pro.”, Spelling Bee counts) and does
  **not** show the “Oops, something went wrong” profile error that forcing the signed-in and
  linked bits causes — `P()` is the only bit the patch changes;
- the Wordle archive still opens the December 2026 calendar, and the bonus *Wordle in 1* page
  still shows its **Play** button;
- the home shows the signed-in cards (“Unfinished puzzle? Catch up in the Strands archive”,
  `0/4 PLAYED`) with no sale banner, and the AMOLED surfaces stay `#000000`.

AMOLED Black, dark theme (`Settings → Dark Mode → Dark`), sampled from the screenshots:

| Screen | Stock | Patched |
|---|---|---|
| Settings, Dark Mode screen | `#2A2A2A` (`srgba(42,42,42,1)`) | `#000000` (`srgba(0,0,0,1)`) |
| Play home page background | `#2A2A2A` | `#000000` |
| Bottom tab bar | black already | black |

Tracking (`Disable tracking` applied, same install updated over the previous patched build):

- `adb shell dumpsys package com.nytimes.crossword` lists none of `AD_ID`,
  `ACCESS_ADSERVICES_*` or `BIND_GET_INSTALL_REFERRER_SERVICE`.
- `logcat` shows `FA: App measurement deactivated via the manifest` and
  `FA: Event not sent since app measurement is disabled`; there are **zero** `AppsFlyer` or
  `Datadog` lines, matching the disabled `init`/`start` and the no-op Datadog core.
- Crashlytics still initialises locally (its registrar is part of `FirebaseInitProvider`), but
  its upload gate returns `false`; no crash report or ID collection is attempted. Firebase
  Installations still contacts Google for Remote Config/Messaging and **fails with a 403** on
  this re-signed build, so it is not a working reporting channel here either.
- The A/B screens above were captured before the tracking patch was added. After updating in
  place, Me → Settings still reports `NYT GAMES SUBSCRIBER`, the home still has no sale banner,
  and a Sudoku game (the hybrid WebView host) loads and starts a `0:09` timer without a crash.
- The signed-in session above was established after the tracking patch was installed; the
  `FA: Event not sent since app measurement is disabled` lines keep appearing as activities
  resume, and no `AppsFlyer`/`Datadog` lines appear. Sign-in, stats and the archive/bonus
  surfaces work with the tracking patch on.

Screenshots: `screenshots/6.51.0__stock_*.png`, `screenshots/6.51.0__patched_*.png` and
`screenshots/6.51.0__signedin_*.png` (onboarding/consent, home light and dark, Me, Settings,
archive, bonus, dark-mode screen, and the signed-in Me/Settings/archive/bonus captures).

The patched build cold-starts with no `FATAL EXCEPTION` and the `crash` logcat buffer stays
empty.

**Install history:** the previous 6.48.0 install was signed with `CN=NYT Games Test`, not the
project key, and that keystore is not available on this machine, so installing the patched
build meant uninstalling 6.48.0 and losing its session (user-approved); the account was signed
in again on 6.51.0 afterwards.

**What was not exercised:** the Play purchase/restore flow, one-time Game Packs, pushes, the
Fides consent blocker from a cleared data directory (the install kept the stored choice), and
the WebView games' own dark theme (the web app loaded light and this patch cannot reach it).

### 6.50.0 (previous target)

Verified on an Android 16 (API 36) x86_64 emulator through the NDK ARM translation with a
signed-in free account. Me → Settings reported `NYT GAMES SUBSCRIBER` with no Subscribe row,
the archive calendar opened, the bonus *Wordle in 1* showed **Play**, and the stock build
showed `NOT SUBSCRIBED` / the paywall on the same account. AMOLED surfaces measured
`#2A2A2A` → `#000000`. The 6.48.0 port had been verified end-to-end on this Pixel 9.

## Limitations

Only the client-side decision is changed. Anything the NYT backend decides for itself
(account/subscription pages, purchase and restore, pushes) still sees the real account
state, and an anonymous user stays anonymous — the patch reports *subscribed*, not
*signed in*. Game **Packs** are one-time purchases rather than a subscription and are not
covered by this patch.

`Disable tracking` does not cover everything in the APK: Statsig (feature flags), DataDome
(bot protection) and Firebase Installations/Remote Config/Messaging (push and flags) remain,
and the Fides consent blocker still runs. See [Third-party tracking](#third-party-tracking)
for why each is left.

## AMOLED Black (native UI only)

The games inside this app — Wordle, Connections, Strands, Spelling Bee, Sudoku, ... — are
**WebViews** (`GamesHybridHostActivity`). Their screens are a website rendered by the app, and
they keep the website's own dark theme (`#121213`), which this patch does not touch. Everything
the patch does cover is the app's **native** UI: home, Me, settings, archive sheets, tab bar,
dialogs, puzzle toolbars and the system bars.

The app's dark theme is dark grey, not black: pages and sheets are `#2A2A2A`, with `#121212`
on some of the darker cards. On an OLED panel those pixels still light up. The patch paints
them `#000000`, in both places the app gets its theme from:

- the Compose design system keeps its palette as plain ARGB constants in
  `ExtendedColorsKt.<clinit>` — one `const-wide` per colour, rewritten in place;
- the XML views (bottom tab bar, archive sheet, dialogs, puzzle toolbars) resolve
  `res/values-night/colors.xml`, plus the `*AlwaysDark` variants in the default file and
  the theme's window/navigation-bar colour.

Light mode is untouched: only the night configuration and the always-dark values change.
The calendar cells of the archive (`#363636`) and `backgroundTertiary` (`#424242`) are kept
slightly grey on purpose — pure black would make those small surfaces disappear.

**Not covered:** the games that run in a WebView (`GamesHybridHostActivity` — Wordle,
Connections, Strands, ...) draw their own dark theme from the web bundle (`#121213`), which
no resource or bytecode patch can reach. Those screens stay dark grey.

Injecting a stylesheet into the WebView is mechanically possible — the hybrid host funnels
every page through `WebViewClientProxy.onPageFinished`, and a wildcard test stylesheet does
repaint the page. It is not worth it here: the bundles are served from nytimes.com with
content-hashed filenames and hashed CSS-module class names, the puzzle framework applies its
dark colours from nested containers instead of a theme class on `html`/`body`, and the web
app ships independently of the APK. Any targeted rule would be guesswork that silently stops
working on the next web deploy.
