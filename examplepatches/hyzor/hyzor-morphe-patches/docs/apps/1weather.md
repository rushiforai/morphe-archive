# 1Weather

Package `com.handmark.expressweather`, supported target `13.2.0` (APK, versionCode
`130020`, minSdk 26).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/oneweather/`](../../patches/src/main/kotlin/dev/hyzor/patches/oneweather/).

All four patches are on by default.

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
`(Z, String, PurchaseTokenDetails, Continuation)Object`) validates a Play purchase token and
stores the resulting plan. The preference getters are one-letter R8 names, so their fingerprints
anchor on the `"isPremiumUser"` / `"user_plan"` literals; `SyncPremiumDataFingerprint` matches on
the class plus its exact parameter list. The `LifetimePlan` singleton is found at patch time by its
own-type static field, because the field id is not stable.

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

Applies to 13.2.0 on a clean install. The first screen differs between devices or installs.

On a physical Pixel 9 (Android 17, 2026-12-27) it is one page with a checkbox for the terms:

1. Tick **I accept Terms of Use & Privacy Policy**. The two buttons do nothing before that.
2. **Set Location Manually** opens a city search, so the app needs no location permission.
3. Pick a city, then answer the **notifications** prompt. The patched build shows the premium icon sheet described
   below; the stock build shows the ad-consent dialog.
4. On the second start, the app asks the launcher to add a widget. Tap **Cancel**.

On a Pixel 9 emulator (Android 16, Play Store image, 2026-12-08):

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

There is no consent dialog, sign-in or shortcut that skips the flow. The main screen loads with the
gold premium badge next to the logo. The stock build shows Google's UMP ad-consent dialog ("223
partners") on the first home screen.

## Port notes

Port of the 1Weather patches in [hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
(`app.morphe.patches.oneweather.misc`, written against 13.1.0/12.9.3). All seven fingerprints resolved
unchanged on 13.2.0. Upstream declares `ApkFileType.APKS`; this bundle targets the plain APK, so
`Constants` declares `ApkFileType.APK`. Widen it if a bundle is ever tested.

## Known issues and limits

- `CommonPrefManager` getters are R8-renamed; a future obfuscation pass will move the names pinned in
  `tools/verify_fingerprints.py` before the fingerprints themselves break.
- **InMobi SingleHandshake consent** still makes its two small `consent_api` calls from a transparent
  `SingleConsentActivity` that finishes without UI when the region needs no consent. It is left running
  on purpose: no-oping it was tested on a device and makes the app fall back to a fake-EEA "Your
  Privacy Matters / Got It!" dialog, because the handshake response tells the app no consent UI is
  needed.
- **MoEngage push** keeps working; only its event and user-attribute tracking is disabled. The SDK
  still initialises and may report its own session/install data to MoEngage.
- **Crashlytics' SDK** still initialises at the Firebase-component level, but its collection flag is
  pinned off and the app's four reporting entry points are no-ops, so no crash data leaves the device.
- **"AI summary by Skyla"** cards still show on editorial article pages whenever the server sends a
  non-empty `summary`: that composable (`EditorialActivityKt`) never consults
  `isSkylaFeatureEnabled()`. Upstream has the same gap.

## Push registration on a re-signed build

Every patch depends on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)). Checked statically on 2026-12-24: the stock
SHA-1 is in the patched DEX. Whether the API key is restricted, and push delivery, were not tested.

## Verification

`tools/device_test.py` (2026-12-27, physical Pixel 9, Android 17, clean installs): the patched build passes every
check, and the Premium screen shows **Lifetime Plan**. The stock build fails the consent, Analytics and ad permission
checks. The flow stops at the consent dialog there, so the plan check has not run on the stock build. The flow doesn't
cover the News feed, Shorts or ad banners.

`patches-1.20.0.mpp` (2026-12-08), all four patches applied with `--validate`, 14 of 134,850 classes
mutable. Clean installs on a Pixel 9 emulator (Android 16, Play Store image):

- Cold start without a fatal exception; Today/Forecast/Radar/News all render.
- The drawer shows the gold-badged **1Weather Premium** row and the Premium screen reports
  **Current Plan: Lifetime Plan**.
- No consent dialog, Shorts card, ad banner or Skyla drawer entry.
- `logcat` has no `AppsFlyer`, Swish/DataStore (including the INSTALL beacon to
  `events.swishapps.ai`) or `FA-SVC` upload lines, and shows
  `App measurement deactivated via the manifest`.
- Not exercised: a real Play purchase, widgets, MoEngage push delivery, and a side-by-side with the
  stock build for ads and Shorts.
