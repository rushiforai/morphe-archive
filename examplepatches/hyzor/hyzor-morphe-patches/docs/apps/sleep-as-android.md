# Sleep as Android

Package `com.urbandroid.sleep`, supported target `20261206` (versionCode 2311760, minSdk 24,
targetSdk 36, single APK for `arm64-v8a` + `armeabi-v7a`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/sleep/`](../../patches/src/main/kotlin/dev/hyzor/patches/sleep/).

| Patch | Default | What it does |
|---|---|---|
| Enable Premium | on | Unlocks the in-app premium features. |
| Enable Cloud Premium | off | Reports the Sleep Cloud subscription as active (client-side only). |
| Disable tracking | on | Stops Google Analytics for Firebase and the Facebook Audience Network opt-ins, and removes the advertising-ID and Play install-referrer permissions. |

This is a port of [Entree3k/Morning-Entree-Patches](https://github.com/Entree3k/Morning-Entree-Patches)
(GPLv3); the 20261206 target, the two extra premium fingerprint hooks and the cloud patch are
new here, and **Disable tracking is new in this repository**.

`20261206` is the build the fingerprints and register counts were verified against.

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
- `20261206` already declares `firebase_analytics_collection_enabled=false`,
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
- `20261125` → `20261206` (2311760): all nine fingerprints resolved on the first
  `tools/verify_fingerprints.py` run, with no fingerprint changes. Jadx single-class dumps of
  `TrialFilter`, `PreferencesUtils` and `FirebaseAnalytics` are identical to 20261125;
  `FirebaseAnalyticsManager` differs only in the marketing segmentation class
  (`MonetizationSegmentation06` → `07`, inside the `doSend` analytics path the patch already
  gates off) and the event bundle's `"build"` value. Invoke counts over all dexes are unchanged
  (`isTrial` 71, `hasUnlock` 5, `canEnableAnalyticsGlobally` 2, …). The manifest's tracking
  surface is identical — same three GA meta-data flags off, `AD_ID` /
  `ACCESS_ADSERVICES_AD_ID` / install-referrer declared, measurement components present — and no
  new telemetry SDK appears. Other manifest changes: three new captcha activities
  (`JetpackSheepCaptcha`, `PianoCaptcha`, `PuzzleCaptcha`) and the Spotify
  `RedirectUriReceiverActivity` is gone; total classes 35884 → 35915. Morphe applied both the
  default set and the Cloud variant with `--validate` (`Changed 4 of 35915 classes`).
- The retained `20261125` and `20261016` directories are the rollback copies for this app
  (`20261006` was dropped when `20261206` landed).

## Known issues and limits

- **Client-side only.** Anything that authenticates against Urbandroid's backend still sees the
  real account. Sleep Cloud Premium is reported as active locally; the cloud service may still
  refuse requests.
- **The analytics consent screen still appears.** In `20261206` a clean install shows it as the
  *Analytics* page of the onboarding carousel (also on a US-default emulator, not only in the
  EU). Tapping *Agree* now has no effect: the patched `setAnalyticsCollectionEnabled` is a
  no-op and collection stays at the manifest default `false`. This is intentional; removing the
  screen would need a separate UI patch.
- **Firebase Installations and App Check stay enabled.** App Check uses Play Integrity and is
  not a measurement pipeline. The installation ID still exists, but Analytics, Crashlytics and
  Sessions (the latter two are not bundled) cannot report through it.
- **Ads stay functional for free users**, but non-personalised: the ad SDKs cannot read the
  advertising ID and the install referrer. A premium build shows no ads at all.
- **The 6-digit `full.key` unlocker is not compatible** with a re-signed build; see above.
- **Installing over a stock build loses app data.** The project signing key is different from
  Urbandroid's; uninstall the stock app first.

## First-run onboarding

Recorded for `20261206` (clean install, emulator, 2026-12-12). The flow is the
`FirstUsePreviewActivity` carousel; every carousel page has *Skip* (bottom-left) and either
*Next* or *I like it* / *Not interested* (bottom-right).

Full walk, in order:

1. Welcome page (“33M Users · 16 Years · Editor's Choice”, *Skip* / *Next*).
2. Two sleep-goal checkbox pages (*Stop staying up late* …, then *Fast fall asleep* …), *Next*.
3. *Smart wake up* explainer, *Next*.
4. *Bedtime notification* page — the primary button reads *No permission*; tapping it opens the
   system dialog “Allow Sleep to send you notifications?” (*Allow* / *Don’t allow*).
5. *Fast fall asleep* lullabies page (*Not interested* / *I like it*).
6. *Start sleep tracking* page — *No permission* again, opening “Allow Sleep to access your
   physical activity?” (*Allow* / *Don’t allow*).
7. *Sonar*, *Use wearables* (radio list, *Next* with nothing selected), sleep-score explainer
   and *Sleep noise analysis* pages.
8. Before the *Anti-snoring* page the system RECORD_AUDIO dialog appears: “Allow Sleep to
   record audio?” (*While using the app* / *Only this time* / *Don’t allow*).
9. *Anti-snoring*, *Gentle wake up*, *CAPTCHA*, *Goal*, *Use smartlight*, *Integrations*,
   *Support* and testimonials pages.
10. *Privacy policy / Terms of use* page — *Agree* (bottom-right; *Read more* opens the text).
11. *Analytics* page (“Anonymous stats, better apps… You can change your mind later in
    Settings - Personalize - Privacy.”) — *Don’t allow* / *Agree*. On the patched build
    *Agree* has no effect (see Known issues); tap either, the flow continues.
12. *Premium upgrade* comparison page (Free vs Premium rows) — *Unlock premium features* /
    *Wait, I already paid!* Tap **Wait, I already paid!**; the patched build lands on the
    `AlarmClock` home screen instead of looping the paywall.
13. Home screen: `AlarmClock` dashboard with a first-run spotlight over *Set alarm* and a
    *Finish app setup* card. Tapping the spotlight opens the Alarms tab (default 8:30 / 9:00
    alarms). The navigation drawer opens from the top-left *Navigate up* button — an
    edge-swipe triggers the system back gesture instead. Drawer header reads “Sleep as
    Android” with the crown badge; *Graphs* opens the premium graphs screen directly.

Fast path (verified 2026-12-12): *Skip* on page 1 → “Really want to skip the tutorial?” →
*I know the app* jumps straight to the Terms page (step 10); *Agree* → *Agree* (Analytics) →
*Wait, I already paid!* lands on `AlarmClock`. Granting the three runtime permissions up front
means the fast path needs no system dialogs (verified), and the full-walk pages that prompt for
them find the permission already granted:

```bash
adb shell pm grant com.urbandroid.sleep android.permission.POST_NOTIFICATIONS
adb shell pm grant com.urbandroid.sleep android.permission.ACTIVITY_RECOGNITION
adb shell pm grant com.urbandroid.sleep android.permission.RECORD_AUDIO
```

No sign-in is required to reach the patched surfaces. `AlarmClock` itself also starts directly
with `am start -n com.urbandroid.sleep/com.urbandroid.sleep.alarmclock.AlarmClock` once
onboarding has completed once.

## Verification

Build and apply, 2026-12-12 (`20261206`, Morphe Desktop v2.6.3, bundle `patches-1.22.2.mpp`):

- `tools/verify_fingerprints.py` resolves all nine Sleep anchors against the stock APK.
- `morphe patch --validate` with `Enable Premium` + `Disable tracking`: every fingerprint
  matched exactly once, `Changed 4 of 35915 classes to mutable`. The Cloud variant (all three
  patches) also applied with `--validate`.
- Patched signer: project key `07c15a63…` (`CN=Morphe`) on both variants.
- The patched manifest declares no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer
  permission, `AppMeasurementService`, `AppMeasurementJobService` and
  `AppMeasurementReceiver` are `android:enabled="false"`, and all 14 force-off meta-data flags
  are present.
- Static DEX check of the emitted `classes6.dex`: `TrialFilter.isTrial` starts
  `const/4 v0, 0; return v0`, `hasUnlock`/`isOurSignature`/`isUnlockAcked` return 1,
  `isUnknownSource`/`canEnableAnalyticsGlobally` return 0,
  `setAnalyticsCollectionEnabled` starts `return-void`; the Cloud variant additionally has
  `isCloudPremiumStatus` returning 1 and `isCloudPremiumStatusUnknown` returning 0 (the
  default build keeps their original bodies).

Runtime, emulator (`sdk_gphone64_x86_64`, Android 16/API 36), clean install, 2026-12-12:

- Full first-run onboarding walked (see above): no fatal exception; on the *Premium upgrade*
  page *Wait, I already paid!* lands on the `AlarmClock` home screen. The analytics consent
  was answered **Agree** on purpose; cold-start `logcat` still reports
  `FA: App measurement deactivated via the manifest` (and no FA event/upload lines), i.e. the
  consent handler could not re-enable collection. The Skip fast path was re-verified after
  `pm clear` + `pm grant` (Terms *Agree* → Analytics *Agree* → *Wait, I already paid!* →
  home).
- The navigation drawer header reads “Sleep as Android” with the crown badge and no pirate
  icon (`screenshots/32-drawer.png`); the home screen shows no “SALE” or trial-days banner
  (`screenshots/26-home.png`).
- The premium-only **Graphs** screen opens directly (`GraphActivity`, “No sleep data /
  Get started with sleep tracking”) instead of a subscription page
  (`screenshots/33-graphs.png`).
- `logcat` still logs `TrialFilter: Package: unknown` (the re-signed build) with no
  unknown-signature strip on the home screen — the patched `isOurSignature()` path.
- `dumpsys package com.urbandroid.sleep` shows `versionName=20261206`,
  `versionCode=2311760`, and none of the removed ad permissions.
- Not exercised on the emulator: an actual sleep-tracking session with sensors and audio,
  a Sleep Cloud upload against the backend (Cloud variant static-only,
  as on the previous target), the purchase/restore flow, premium-only lullabies or charts
  with real data, ads on a free (non-premium) build, and push/App Check traffic.

Previous target `20261125`, build and apply, 2026-12-02:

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
