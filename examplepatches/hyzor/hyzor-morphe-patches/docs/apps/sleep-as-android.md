# Sleep as Android

Package `com.urbandroid.sleep`, supported target `20261125` (versionCode 2311741, minSdk 24,
targetSdk 36, single APK for `arm64-v8a` + `armeabi-v7a`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/sleep/`](../../patches/src/main/kotlin/dev/hyzor/patches/sleep/).

| Patch | Default | What it does |
|---|---|---|
| Enable Premium | on | Unlocks the in-app premium features. |
| Enable Cloud Premium | off | Reports the Sleep Cloud subscription as active (client-side only). |
| Disable tracking | on | Stops Google Analytics for Firebase and the Facebook Audience Network opt-ins, and removes the advertising-ID and Play install-referrer permissions. |

This is a port of [Entree3k/Morning-Entree-Patches](https://github.com/Entree3k/Morning-Entree-Patches)
(GPLv3); the 20261125 target, the two extra premium fingerprint hooks and the cloud patch are
new here, and **Disable tracking is new in this repository**.

`20261125` is the build the fingerprints and register counts were verified against.

## How the app decides you are premium

Sleep as Android validates in-app purchases entirely on-device:

1. Play Billing returns a purchase; the app verifies Play's signature over it with an
   RSA key embedded in `classes4.dex` (`Billing.verify`, `SHA1withRSA`).
2. On success it writes `BS = 42` into the `TVF` SharedPreferences file — a plain
   `long`, no MAC, no Keystore wrapping.
3. `TrialFilter.refresh()` maps that to `isTrial = false`, which 64 call sites read.

There is no server-issued license. The patches therefore rewrite the decision
(`isTrial`, `hasUnlock`, `isUnlockAcked`) rather than trying to forge a receipt, and
additionally clear the two tamper signals a re-signed sideload triggers
(`isOurSignature`, `isUnknownSource`).

The genuine paid unlocker (`com.urbandroid.sleep.full.key`) is *not* required and does **not**
work alongside these patches — Morphe re-signs the app, so the `checkSignatures()` comparison
between the two packages no longer matches.

## How the app decides to collect analytics

The telemetry is Google Analytics for Firebase, and the app has a single gate for its own
events:

```
GlobalInitializator.initializeOnMainProcessOnly()
    FirebaseAnalytics.getInstance(context)
        .setAnalyticsCollectionEnabled(FirebaseAnalyticsManager.canEnableAnalyticsGlobally(context))

FirebaseAnalyticsManager.LogEventTemplate.send()
    if (canEnableAnalyticsGlobally(context)) { settings.addAnalyticsEvent(); doSend(); }

canEnableAnalyticsGlobally(context)
    Experiments.isAnalyticsAlwaysEnabled() -> true
    Settings.isFirstUsage()                 -> true
    Settings.isOptOutAnalytics()            -> false
    !Settings.isEuCountry() || isUserAnalyticsAgreed() -> true
```

- `send()` wraps every event the app reports: `Sleep_record`, `Alarm_set`, `Alarm_rings`,
  `Settings_logged`, `Install_attribution`, the marketing segment events, the ad events and the
  plain-event helper. `FirebaseAnalytics.logEvent` is called nowhere else outside
  `FirebaseAnalyticsManager`.
- Outside the EU the gate returns `true` on the first run, so the stock build enables collection
  at startup. In the EU the `AlarmClock` consent snackbar (`lambda$showEuConsent$9`) calls
  `setAnalyticsCollectionEnabled(true)` when the user agrees.
- `20261125` already declares `firebase_analytics_collection_enabled=false`,
  `google_analytics_ssaid_collection_enabled=false` and
  `google_analytics_default_allow_ad_personalization_signals=false`, but the runtime call above
  overrides the first one.

The app also bundles the Facebook Audience Network and Google Mobile Ads SDKs for trial users,
and `ReferrerCheck` reads the Play install referrer for `Install_attribution`. It does **not**
bundle Crashlytics, Firebase Performance, Firebase Sessions, AppsFlyer, Amplitude, Sentry,
Datadog, Segment, Adjust, Braze or Mixpanel. Firebase Installations and App Check are present
and stay enabled; App Check protects the Firebase AI calls.

## What the patches change

| Patch | Class → method | Effect |
|---|---|---|
| Enable Premium | `TrialFilter.isTrial()` | Returns `false`; the paywall and `isTrialExpired()` follow. |
| Enable Premium | `TrialFilter.hasUnlock()` | Returns `true`; the drawer/unlock UI reads it. |
| Enable Premium | `PreferencesUtils.isUnlockAcked(Context)` | Returns `true`; skips the periodic Play re-query. |
| Enable Premium | `TrialFilter.isOurSignature()` | Returns `true`; no “unknown signature” warning strip. |
| Enable Premium | `TrialFilter.isUnknownSource()` | Returns `false`; no pirate icon and the AI assistant is not blocked. |
| Enable Cloud Premium | `PreferencesUtils.isCloudPremiumStatus(Context)` | Returns `true`. |
| Enable Cloud Premium | `PreferencesUtils.isCloudPremiumStatusUnknown(Context)` | Returns `false`. |
| Disable tracking | `FirebaseAnalyticsManager.canEnableAnalyticsGlobally(Context)` | Returns `false`; every `LogEventTemplate.send()` skips `doSend()` and startup passes `false` to the SDK. |
| Disable tracking | `FirebaseAnalytics.setAnalyticsCollectionEnabled(boolean)` | No-op, so the EU-consent “Agree” handler cannot re-enable collection and the SDK's automatic `first_open`/`session_start`/engagement reporting stays off. |
| Disable tracking | manifest | Pins 14 Firebase/Google Analytics flags off, turns the three Facebook SDK opt-ins off, removes `AD_ID`, `ACCESS_ADSERVICES_*` and the Play install-referrer permissions, and disables `AppMeasurementService`, `AppMeasurementJobService` and `AppMeasurementReceiver`. |

Fingerprint anchors worth remembering:

- All seven premium/cloud fingerprints are exact class descriptors plus method names. Neither
  the licensing class nor `TrialFilter` is obfuscated in this build.
- `FirebaseAnalyticsManager` and the Firebase SDK are unobfuscated, so the tracking hooks can
  stay name-based. The SDK method is the collection switch, not `logEvent`: the manifest default
  is `false`, and the only way the app can turn collection back on is this method.
- `canEnableAnalyticsGlobally` must stay a real `(Context)Z` static method. If R8 ever inlines it
  or changes the name, re-resolve the gate before trusting the patch: a matching
  `setAnalyticsCollectionEnabled` no-op alone would still stop the SDK, but the app's own event
  queue would keep calling `logEvent`.

## Port notes

- `20261006` (2311725) → `20261016` (2311729): no premium/cloud fingerprint changes.
- `20261016` → `20261125` (2311741): all seven premium/cloud fingerprints resolved on the first
  `tools/verify_fingerprints.py` run. `TrialFilter` and `PreferencesUtils` still expose the same
  getters, and the `TVF` keys (`BS`, `UNLKACK`, `CP`) are unchanged. Morphe applied the two
  default patches with `--validate`: each fingerprint matched exactly once and only
  `TrialFilter`, `PreferencesUtils`, `FirebaseAnalyticsManager` and `FirebaseAnalytics` were
  made mutable (`Changed 4 of 35884 classes to mutable`).
- **Disable tracking is new in 20261125.** It follows the FolderSync/NYT/Trakt/SnoreLab
  “Disable tracking” patches in this repository (manifest flags + permission removal), and adds
  a hook on the app's own analytics gate rather than only the SDK.
- The retained `20261016` and `20261006` directories are the rollback copies for this app.

## Known issues and limits

- **Client-side only.** Anything that authenticates against Urbandroid's backend still sees the
  real account. Sleep Cloud Premium is reported as active locally; the cloud service may still
  refuse requests.
- **The EU analytics consent screen still appears.** Tapping *Agree* now has no effect: the
  patched `setAnalyticsCollectionEnabled` is a no-op and collection stays at the manifest
  default `false`. This is intentional; removing the screen would need a separate UI patch.
- **Firebase Installations and App Check stay enabled.** App Check uses Play Integrity and is
  not a measurement pipeline. The installation ID still exists, but Analytics, Crashlytics and
  Sessions (the latter two are not bundled) cannot report through it.
- **Ads stay functional for free users**, but non-personalised: the ad SDKs cannot read the
  advertising ID and the install referrer. A premium build shows no ads at all.
- **The 6-digit `full.key` unlocker is not compatible** with a re-signed build; see above.
- **Installing over a stock build loses app data.** The project signing key is different from
  Urbandroid's; uninstall the stock app first.

## First-run onboarding

Not recorded for `20261125`.

FILL: walk a clean install and write down, in order, the first screen, each button or row
tapped (including any permission or analytics-consent prompt and its exact wording, and whether
the patched build still shows it), and the screen the flow ends on. Note any `am start`/`pm
grant` shortcut that bypasses it — Sleep's first run is the one app in the bundle where the
consent prompt is part of what the patch changes.

## Verification

Build and apply, 2026-12-02:

- `tools/verify_fingerprints.py` resolves all nine Sleep anchors against the stock APK.
- `morphe patch --validate` with `Enable Premium` + `Disable tracking`: every fingerprint
  matched exactly once, `Changed 4 of 35884 classes to mutable`. The Cloud variant (all three
  patches) also applied with `--validate`.
- Patched signer: project key `07c15a63…` (`CN=Morphe`).
- The patched manifest declares no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer
  permission, and `AppMeasurementService`, `AppMeasurementJobService` and
  `AppMeasurementReceiver` are `android:enabled="false"`.

Runtime, Pixel 9 (Android 17, build `CP3A.261005.005`, API 37), clean install:

- Cold start through the first-use tour, Terms and the analytics consent screen, with no fatal
  exception. The analytics consent was answered **Agree** on purpose; `logcat` still reports
  `FA: App measurement deactivated via the manifest`,
  `FA: Setting storage consent(FE): source=MANIFEST,ad_storage=denied,analytics_storage=denied`
  and, when the SDK tries to flush engagement, `FA: Event not sent since app measurement is
  disabled`. That is the runtime proof that the consent handler could not re-enable collection.
- The navigation drawer header reads **“Sleep as Android”** with the crown badge, and there is
  no “SALE 50% OFF” or “Premium trial … day(s) left” banner on the home screen
  (`screenshots/14-home-final.png`, `screenshots/12-drawer.png`).
- The premium-only **Graphs** screen opens directly (`GraphActivity`) instead of a
  subscription page (`screenshots/13-graphs.png`).
- No “This version is unofficial and may not work properly” strip is present; the re-signed
  build still logs `TrialFilter: Package: unknown`, which is the patched `isOurSignature()`
  path.
- `dumpsys package com.urbandroid.sleep` shows `versionName=20261125`, `versionCode=2311741`,
  and none of the removed ad permissions.
- The Cloud Premium variant was checked statically only (the device build did not include it):
  in the emitted DEX `isCloudPremiumStatus` starts `const/4 v0, 1; return v0` and
  `isCloudPremiumStatusUnknown` starts `const/4 v0, 0; return v0`.

Not exercised: an actual sleep-tracking session with sensors and audio, a Sleep Cloud upload
against the backend, the purchase/restore flow, premium-only lullabies or charts with real
data, ads on a free (non-premium) build, and push/App Check traffic.
