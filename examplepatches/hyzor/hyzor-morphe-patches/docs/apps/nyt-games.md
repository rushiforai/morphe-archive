# NYT Games

Package `com.nytimes.crossword`, supported target `6.53.0` (versionCode `6428696`, APKM).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/nytgames/`](../../patches/src/main/kotlin/dev/hyzor/patches/nytgames/).

All three patches are on by default. This is a port of
[rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches)' 6.33.0 patch;
`Fingerprints.kt` documents how the hook was re-resolved for newer builds.

## Port notes

- **The hooks are stable.** `P()` has kept its letter since 6.48.0; only its neighbours moved (6.50.0
  renamed `E()`/`K()` to `D()`/`J()`). Its body changes shape between a single `iget-boolean` of
  `NYTUserState.f` (6.52.0) and a delegate chain (6.53.0: `SubauthEntitlementClientImpl.b` →
  `Subauth.e` → `SubauthComponent.c()` → `NYTUserImpl.d` → `NYTUserState.f`). It has always been the only
  method in the class that executes an `iget-boolean`, which is what the fingerprint matches.
- **Datadog's initializer changed shape in 6.52.0:** from `(Application, Configuration)V` to
  `(ReleaseAppCrosswordApplication, Configuration)SdkCore`. Its only caller,
  `DatadogModuleKt.c(...)`, null-checks the result, so the hook returns `null`.
- **The palette** has exactly one `const-wide` each for `0xFF2A2A2A` and `0xFF121212` in
  `ExtendedColorsKt.<clinit>`. Other sightings in jadx are register reuse.
- **The target declares `minSdk = 29`**, as the APK does. Without it the apply prints an `ERROR` line and
  devices below Android 10 are offered a build they can't install.
- `SessionLifecycleService` is absent, so disabling it is best-effort.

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

6.53.0 ships six third-party SDKs. `Disable tracking` stops their collection and leaves what the app needs
to function:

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

**FILL: NYT Games 6.53.0 clean-install onboarding.** 6.53.0 was only verified as an in-place update with
the session kept. It lands on the Play tab with the **Year In Games 2026** sheet over it (Back dismisses
it). The puzzle cards are horizontal carousels: swipe left on The Crossword row to reach the date cards and
**Archive >**.

The latest full walkthrough is a clean install of 6.52.0 (2026-12-12):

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

Every public patch depends on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)). Checked statically on 6.53.0 (2026-12-24): the
stock SHA-1 is in the patched DEX.

Device A/B on the Pixel 9 emulator (Android 16, 2026-12-24), both builds of 6.52.0 signed with the
project key and updated in place: the build without the fix logged `403 Forbidden`
(`PERMISSION_DENIED`, reason `ACCESS_DENIED`) from `firebaseinstallations.googleapis.com` on
every launch; with the fix, two launches logged no refusal. 6.52.0 is the
version that was installed, not the current target. Delivery of an actual push was not tested.

## On-device verification

### 6.53.0

Morphe CLI 2.8.0, all three patches applied with `--validate`, 5 of 41,510 classes mutable; every hook
confirmed in the patched APK. On a physical Pixel 9 (Android 17, arm64-v8a, 2026-12-23), updated in place
from 6.51.0 and signed in to a free account:

| Surface | Patched 6.53.0 result |
|---|---|
| Cold start / home | Games home directly; no Welcome/upsell sheet, sale banner or Subscribe card |
| Bonus puzzles | **NEW PUZZLES AVAILABLE**; *Wordle in 1* shows **Play** and the game loads |
| Me page | signed-in stats render; no “Oops, something went wrong” |
| Me → Settings | `NYT GAMES SUBSCRIBER` above the account email, no Subscribe row |
| Crossword archive | the `Dec 2026` calendar opens with no paywall |
| AMOLED Black (dark mode) | Dark Mode screen and Play home sample as pure black; native cards keep their own colours |
| Tracking | `App measurement deactivated via the manifest`, no `AppsFlyer`/`Datadog` lines, no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission, no fatal exception |

**Not exercised:** a clean install and a stock comparison on 6.53.0, Play purchase/restore, one-time Game
Packs, pushes, and the WebView games' own dark theme.

`tools/device_test.py` on a physical Pixel 9 (Android 17, 2026-12-27, the installed 6.53.0 build) passes: Settings
says **NYT GAMES SUBSCRIBER** on a free account, Analytics reports itself disabled and the ad permissions are gone. It
doesn't cover the archive or the puzzles. The unpatched app was not rerun, because that would erase the app's data; the
comparison below is the latest.

### Stock comparison (6.51.0 and 6.52.0)

| Surface | Stock | Patched |
|---|---|---|
| Cold start | Welcome upsell sheet over home | home directly, terms dialog on top |
| Me → Settings | `NOT SUBSCRIBED`, **Subscribe** row | `NYT GAMES SUBSCRIBER`, no Subscribe row |
| Play home | sale banner, “Subscribe to Games” card, locked tiles | none of them |
| Wordle archive | “Access all past Wordle puzzles.” + Subscribe | calendar opens |
| Dark page background | `#2A2A2A` | `#000000` |
| Me page (anonymous) | “Ready to unveil your stats and badges?” | same (the patch does not sign in) |

Crashlytics still initialises locally, because its registrar is part of `FirebaseInitProvider`, but its
upload gate returns `false`.

## Known limits

Only the client-side decision is changed. Anything the NYT backend decides for itself
(account/subscription pages, purchase and restore, pushes) still sees the real account
state, and an anonymous user stays anonymous — the patch reports *subscribed*, not
*signed in*. Game **Packs** are one-time purchases rather than a subscription and are not
covered by this patch.

**Google sign-in needs no patch.** It opens in the browser, so Google never checks the app's
certificate. Signing in with a Google account created an NYT account on the patched 6.53.0
(default set, `Pixel_9_20GB` emulator, Android 16, 2026-12-25).

`Disable tracking` leaves Statsig, DataDome and Firebase Installations/Remote Config/Messaging in place, and
the Fides consent blocker still runs. See [Third-party tracking](#third-party-tracking) for why.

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

Injecting a stylesheet into the WebView is mechanically possible (every page goes through
`WebViewClientProxy.onPageFinished`), but not worth it: the bundles come from nytimes.com with hashed file
and class names, the dark colours are applied from nested containers, and the web app ships independently of
the APK. Any targeted rule would silently stop working on the next web deploy.
