# Sleep as Android

Package `com.urbandroid.sleep`, supported target `20261226` (versionCode 2311777, minSdk 24,
targetSdk 36, single APK for `arm64-v8a` + `armeabi-v7a`).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/sleep/`](../../patches/src/main/kotlin/dev/hyzor/patches/sleep/).

*Enable Premium* and *Disable tracking* are on by default; *Enable Cloud Premium* is off.

The premium patch is a port of
[Entree3k/Morning-Entree-Patches](https://github.com/Entree3k/Morning-Entree-Patches) (GPLv3). Two extra
premium hooks, the cloud patch and *Disable tracking* are new here.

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
- `20261226` already declares `firebase_analytics_collection_enabled=false`,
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

The premium and cloud fingerprints have resolved unchanged since `20261006`, and the tracking ones since
they were added in `20261125`. `TrialFilter`, `PreferencesUtils` and the `TVF` keys (`BS`, `UNLKACK`, `CP`)
are the same in `20261226`, and its manifest has the same tracking surface.

## Known issues and limits

- **Client-side only.** Anything that authenticates against Urbandroid's backend still sees the
  real account. Sleep Cloud Premium is reported as active locally; the cloud service may still
  refuse requests.
- **The analytics consent screen still appears.** In `20261226` a clean install shows it as the
  *Analytics* page of the onboarding carousel (also on a US-default emulator, not only in the
  EU). Tapping *Agree* now has no effect: the patched `setAnalyticsCollectionEnabled` is a
  no-op and collection stays at the manifest default `false`. This is intentional; removing the
  screen would need a separate UI patch.
- **Firebase Installations and App Check stay enabled.** App Check uses Play Integrity and is not a
  measurement pipeline.
- **Ads stay functional for free users**, but cannot read the advertising ID or the install referrer. A
  premium build shows no ads.

## First-run onboarding

Recorded for `20261206` (clean install, emulator, 2026-12-12); the fast path was re-verified on
`20261226` (clean install, emulator, 2026-12-30). The flow is the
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

Fast path (verified 2026-12-12 on `20261206`, and 2026-12-30 on `20261226`): *Skip* on page 1 → “Really want to skip the tutorial?” →
*I know the app* jumps straight to the Terms page (step 10); *Agree* → *Agree* (Analytics) →
*Wait, I already paid!* lands on `AlarmClock`. Granting the three runtime permissions up front
means the fast path needs no system dialogs (verified), and the full-walk pages that prompt for
them find the permission already granted:

```bash
adb shell pm grant com.urbandroid.sleep android.permission.POST_NOTIFICATIONS
adb shell pm grant com.urbandroid.sleep android.permission.ACTIVITY_RECOGNITION
adb shell pm grant com.urbandroid.sleep android.permission.RECORD_AUDIO
```

On a physical Pixel 9 (2026-12-27), **Don't allow** on the Analytics page opened "Are you sure?" on the patched build;
tap **Don't allow** again. The stock build also reaches `AlarmClock`, with a sale and trial card on it.

No sign-in is required to reach the patched surfaces. `AlarmClock` itself also starts directly
with `am start -n com.urbandroid.sleep/com.urbandroid.sleep.alarmclock.AlarmClock` once
onboarding has completed once.

## Verification

`tools/device_test.py` (2026-12-30, Android 16 emulator, x86_64, clean install): the patched build passes
every check, and the same flow passes after installing the Cloud variant over it. The stock build keeps the
sale/trial card, Analytics and the ad permissions, so the flow fails without the patch.

`20261226` (2026-12-30), Morphe Desktop CLI v2.9.0 (Patcher 2.9.0), bundle `patches-1.28.4-dev.1.mpp`. The
default set and the Cloud variant both applied with `--validate` (4 of 35,959 classes mutable), and the four
hooked class names are the same as `20261206`. Clean install on an Android 16 emulator (API 36, x86_64):

- The onboarding fast path ends on `AlarmClock` with no fatal exception.
- With the analytics consent answered **Don't allow**, a cold start still logs `FA: App measurement
  deactivated via the manifest`; no fatal exception appears in `logcat`.
- `dumpsys package` shows none of the removed ad permissions, and the home screen has no sale or trial card.
- **Not exercised on `20261226`:** the full onboarding walk (last run on `20261206`, 2026-12-12), the drawer
  crown badge, **Graphs**, a real sleep-tracking session, a Sleep Cloud upload (the Cloud variant is
  static-only), the purchase/restore flow, premium lullabies or charts with real data, ads on a free build,
  and push/App Check traffic.
