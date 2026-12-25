# 1Weather

Package `com.handmark.expressweather`, supported target `13.2.0` (APK, versionCode
`130020`, minSdk 26).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/oneweather/`](../../patches/src/main/kotlin/dev/hyzor/patches/oneweather/).

| Patch | Default | What it does |
|---|---|---|
| Unlock Premium | on | Reports the persisted premium flag as true, feeds the UI a `flowOf(true)` premium state, short-circuits the purchase sync to `Result.success(true)` and returns the `LifetimePlan` singleton for the stored plan. The gold app badge and the "You're now a premium member!" sheet are part of that. |
| Hide Shorts | on | Removes the `SHORTS` key from the Today screen's remote-config card order, so the 1Weather Shorts card never lands in the feed. |
| Hide Skyla | on | Forces the Skyla AI assistant's remote-config switch off, hiding the assistant's prompts, its nav/home entries and the Summarize buttons. |
| Disable tracking | on | Kills every telemetry pipeline: AppsFlyer, Google's UMP consent flow (the startup dialog), the Blend/InMobi/CloudX ad stack, Firebase Analytics events and user properties, Crashlytics, MoEngage (events and user attributes; push untouched) and the app's own DataStore/Swish backend including its INSTALL beacon. Pins the Firebase manifest flags off and removes the advertising-ID and install-attribution permissions. |

## How the app decides you are premium

The entitlement is kept on the device, in two preference managers:

- `CommonPrefManager` (`com.oneweather.common.preference`) stores the boolean
  `"isPremiumUser"`. Its getter (13.2.0: the obfuscated `H2`) is the root check — the
  drawer badge, the premium icon sheet, ads gating and the widget read it — and the
  Compose UI collects the reactive `getBooleanFlow("isPremiumUser")` (13.2.0: `I2`).
  When the flag is unset the getter falls back to `"proGoogle"`, a second preference
  written by the Google-Billing path.
- `EntitlementsPrefManager` (`com.oneweather.premium.data.pref`) stores the plan
  (`"user_plan"`, a JSON blob of `UserPlan`) and exposes it through the no-arg
  `userPlan()` getter (13.2.0: `B`).

The server part is only reconciliation: `SyncPremiumDataUseCase` (13.2.0 method `b`,
`(Z, String, PurchaseTokenDetails, Continuation)Object`) takes a Play purchase token,
validates it and stores the resulting plan. 13.2.0's R8 pass renamed every
`CommonPrefManager`/`EntitlementsPrefManager` getter to a one-letter id, so those two
fingerprints anchor on the `"isPremiumUser"` / `"user_plan"` literals instead of names;
`SyncPremiumDataFingerprint` matches on the class plus its exact parameter list.

The patch forces all four decision points: the boolean getter returns true, the flow
emits `flowOf(true)`, the sync returns a boxed `Result.success(true)` without touching
billing, and the plan getter returns the `UserPlan.LifetimePlan` singleton (found at
patch time by its own-type static field, because the field id is not stable).

## What the patch changes

| Patch | Class | Method | Effect |
|---|---|---|---|
| Unlock Premium | `CommonPrefManager` | `"isPremiumUser"` getter (13.2.0 `H2`) | `return true` |
| Unlock Premium | `CommonPrefManager` | `"isPremiumUser"` Flow getter (13.2.0 `I2`) | `flowOf(true)` |
| Unlock Premium | `SyncPremiumDataUseCase` | `b(...)` | boxed `Result.success(true)` |
| Unlock Premium | `EntitlementsPrefManager` | `"user_plan"` getter (13.2.0 `B`) | returns `LifetimePlan` |
| Hide Shorts | `TodayCardsOderMap` | `getTodayCards()` | defensive copy without `"SHORTS"` |
| Hide Skyla | `SkylaRemoteConfig` | `isSkylaFeatureEnabled()` | `return false` |
| Disable tracking | `AppsFlyerSdk` | 13.2.0 `g(Context, CommonPrefManager, String, Z, AppsFlyerConversionListener, FlavourManager)` | `return-void` |
| Disable tracking | `GoogleMobileAdsConsentManager` | 13.2.0 `f(Activity, OnConsentGatheringCompleteListener)` | `return-void`; no UMP dialog, `canRequestAds()` stays false |
| Disable tracking | `BlendAdSdkManager` | 13.2.0 `F(Continuation)` | returns `Unit`; Blend/InMobi/CloudX never start |
| Disable tracking | `FirebaseAnalytics` | `logEvent` / `setUserProperty` / `setUserId` | `return-void` |
| Disable tracking | `MoEngageTracker` | `b(Event)` / `a(String, Object)` / `d(Map)` | `return-void` |
| Disable tracking | `MoEAnalyticsHelper` | `trackEvent(Context, String, Properties)` | `return-void`; also covers the SDK's internal lifecycle events |
| Disable tracking | `DataStoreInitiator` | `b()` | returns true without building the Swish `AnalyticsSDK`; no INSTALL beacon |
| Disable tracking | `DataStoreTracker` | `b(Event)` / `a` / `c` / `d` | `return-void` |
| Disable tracking | `CrashlyticsManager` | `d(String)` / `e(Throwable)` / `f(String, String)` / `g(String)` | `return-void`; Crashlytics never initialises |

The manifest half (an internal dependency patch) pins all the Firebase collection flags
off, disables `AppMeasurementService`/`AppMeasurementJobService`/`AppMeasurementReceiver`
and `SessionLifecycleService`, and removes the `AD_ID`,
`BIND_GET_INSTALL_REFERRER_SERVICE` and `ACCESS_ADSERVICES_*` permissions.

## First-run onboarding

Applies to 13.2.0 on a clean install (verified 2026-12-08, Pixel 9 emulator, Android
16/Play-Store image, patched build):

1. The app opens on the **1Weather — Own the day** welcome video with two enabled
   toggles (**Terms of Use**, **Location Permission**) and a **Get Started** button.
   Both toggles are on by default; grant or revoke the location runtime permission as
   desired.
2. Tap **Get Started** → a location-services explainer ("Enabling location services
   will provide you with accurate weather forecasts, important local alerts and
   relevant ads") with **Turn on Location Services** / **Set Location Manually**.
   With the runtime permission pre-granted, tapping either continues immediately.
3. The patched build shows the **"You're now a premium member!"** icon sheet →
   **Maybe Later** (it re-appears once after the next step; it is the app's premium-icon
   nudge, not consent).
4. The system **notifications** prompt appears → **Allow**.

There is no consent dialog anywhere in the patched flow — the stock build shows Google's
UMP ad-consent dialog ("223 partners") on the first home screen, which the Disable
tracking patch removes. The InMobi SingleHandshake consent activity still launches
transparently in the background and finishes without UI (kept deliberately — killing it
makes the app fall back to a fake-EEA "Your Privacy Matters" dialog; see Known issues).
The main screen loads with the gold premium badge next to the logo. There is no sign-in,
and no shortcut skips the flow (`am start` lands on the same welcome screen).

## Port notes

This is a port of the 1Weather patches in
[hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
(`app.morphe.patches.oneweather.misc`, written against 13.1.0/12.9.3), re-resolved for
13.2.0. The seven fingerprints resolved unchanged — same class structure, and the two
string-anchored getters still carry their `"isPremiumUser"`/`"user_plan"` literals.
Upstream declares `ApkFileType.APKS` (split bundles); this bundle targets the plain
13.2.0 APK, so `Constants` declares `ApkFileType.APK` — widen it if a bundle is ever
tested. Upstream organises the patches under `misc/{premium,shorts,skyla,telemetry}`;
this repo's layout puts them directly under `oneweather/`.

Known gap, present upstream and unchanged here: the editorial article pages render an
**"AI summary by Skyla"** card whenever the article's server-provided `summary` field
is non-empty (`EditorialActivityKt`), and that composable never consults
`isSkylaFeatureEnabled()` — so the Hide Skyla patch removes the assistant's interactive
surfaces (prompts, Summarize buttons, nav/home entries, chat launch) but not that
pre-rendered card. Hiding it would be new work beyond the port.

## Known issues and limits

- `CommonPrefManager` getters are R8-renamed; a future obfuscation pass will move the
  names pinned in `tools/verify_fingerprints.py` before the fingerprints themselves
  break (they match literals/shapes, not names).
- **InMobi SingleHandshake consent** — the app's own compliance flow still performs its
  handshake (two small `consent_api` calls) from a transparent `SingleConsentActivity`
  that finishes without UI when the region needs no consent. It is deliberately left
  running: no-oping it was tested on-device and makes the app fall back to a fake-EEA
  "Your Privacy Matters / Got It!" dialog, because the handshake response is what tells
  the app no consent UI is needed. The activity never blocks and never shows UI in a
  non-EEA region.
- **MoEngage push** — push notifications go through MoEngage's push helpers and keep
  working; only MoEngage's event/user-attribute tracking is disabled. MoEngage's SDK
  initialises (as the push backend) and may report its own session/install data to
  MoEngage servers.
- **Crashlytics' SDK** still initialises at the Firebase-component level for crash
  *handling*, but its collection flag is pinned off and the app's four reporting entry
  points are no-ops, so no crash data leaves the device.
- **Editorial "AI summary by Skyla"** — article pages render a server-provided summary
  card that never consults `isSkylaFeatureEnabled()`; hiding it would be new work beyond
  the port.
- **Server-side state is never changed**: the purchase sync is only ever short-circuited
  locally, and a future Play-purchase reconciliation would still be reported as
  success without contacting the app's backend.

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, every patch depends on it.
Checked statically on 13.2.0 (2026-12-24): the default patch set applies with `--validate` and
the stock SHA-1 is in the patched DEX. Whether this app's API key is restricted, and push
delivery itself, were not tested.

## Verification

Build: `patches-1.20.0.mpp` (2026-12-08), Morphe Desktop CLI 2.6.3, applied with
`--validate --exclusive` to the plain 13.2.0 APK (versionCode 130020): all four patches
applied, 14 of 134,850 classes made mutable (extended Disable tracking), signed with the
project key.

Device: Pixel 9 emulator (Android 16, google_apis_playstore image), clean installs
(2026-12-08, three rounds as the tracking patch grew).

- Cold start without a fatal exception; location resolves to Mountain View and the
  Today/Forecast/Radar/News tabs all render.
- Onboarding: premium icon sheet ("You're now a premium member!"); drawer shows the
  gold-badged **1Weather Premium** row; the Premium screen reports
  **Current Plan: Lifetime Plan** with Change Icon.
- **No consent dialog anywhere** in the patched flow (stock shows Google's UMP
  "223 partners" dialog): `UserMessagingPlatform`/`ConsentInformation` never log, and the
  fake-EEA fallback described in Known issues does not appear.
- Today and News feeds show no Shorts card and no ad banner; drawer has no Skyla
  entry.
- Tracking silence over the session: **zero** `AppsFlyer` lines, zero
  Swish/DataStore lines (the stock build's INSTALL beacon to `events.swishapps.ai` is
  gone), zero `FA-SVC` uploads, `App measurement deactivated via the manifest` present,
  `Analytics storage consent denied; will not get app instance id` present.
- An intermediate build that no-oped the SingleHandshake handshake was rejected
  on-device: it made the consent activity render a fake-EEA "Your Privacy Matters"
  dialog (see Known issues); the hook was reverted.
- Not exercised: a real Play purchase flow (the sync is short-circuited), the
  interactive Skyla chat (its launch surfaces are gone), widgets, MoEngage push delivery
  (notification permission granted; no push sent), and the stock build side-by-side for
  ad/Shorts comparison.
