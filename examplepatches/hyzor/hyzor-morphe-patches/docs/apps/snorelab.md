# SnoreLab

Package `com.snorelab.app`, supported target `2.34.0.8791` (versionCode 87910, minSdk 29,
targetSdk 36, XAPK).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/snorelab/`](../../patches/src/main/kotlin/dev/hyzor/patches/snorelab/).

| Patch | Default | What it does |
|---|---|---|
| Enable Premium | on | Unlocks the in-app premium features. |
| Disable tracking | on | Stops AppsFlyer, Google Analytics for Firebase, Crashlytics, Performance/Sessions and Customer.io's analytics pipeline; removes the advertising-ID and install-referrer permissions. |

## How the app decides you are premium

2.34.0 removed the two hooks the 2.33.x patch used, so the decision path is worth writing down
in full:

```
GoogleSnoreLabApp → Koin → bvb (base Application)
    jnd   UserDataSharedPreferences     "remotePremiumActive" (Boolean pref)
                                        "remotePremiumExpirationDate" (LocalDateTime pref)
    utb   cross-platform premium source implements lg9
          d() = expiry != null && expiry.isAfter(now) && remotePremiumActive
    hub/f31  premium repository: merges Play Billing and every lg9 source
    x51.s(yf9)  projects the merged state into kub (SnoreLabPremiumStatus)
    kub   c()/b()/j  derived "is premium" flags, plus the public fields the UI reads
```

- `lg9` is the premium-source interface: `d()` answers "is premium", `a()` is its Kotlin
  default `!d()` ("is free"), `e()` clears the state, `f()` is the state flow.
- `mm9.onSubscriptionClicked` asks the injected source for `a()`
  (`x46` case 27) and opens the premium status screen when it is `false`, the purchase screen
  (`PurchaseActivity`) when it is `true`. That is why a source-level hook is needed: forcing
  only the status object still opens the paywall.
- `kub` is what the rest of the UI reads — 303 references, most of them direct field reads
  (`isPremium`, `legacyPremium`, the expiry, …), so overriding the derived getters alone would
  not be enough.

The 2.33.x patch forced `up.h.q()` (`remotePremiumActive` getter) and `mp.d.p(...)` (expiry
check). In 2.34.0 the delegated-property getter was inlined away by R8 — there is no `()Z`
method left — and `mp.d` became `utb` with the check inline in its suspend `d()`.

## What the patch changes

| Patch | Class → method | Effect |
|---|---|---|
| Enable Premium | `jnd.<init>` (`UserDataSharedPreferences`) | Stores `remotePremiumActive = true` in the user-data preferences, the flag the local source reads. |
| Enable Premium | `jnd.a()` (`getRemotePremiumExpirationDate`) | Returns "now + 10 years" instead of the stored date, satisfying the expiry half of `utb.d()`. |
| Enable Premium | `kub.<init>` (`SnoreLabPremiumStatus`) | Constructs every status object with `subscriptionPremium`, `legacyPremium`, `legacyExtraFeaturesSubscriptionPremium` and `firebaseSubscription` set and both `…Expired` flags cleared; the constructor derives `isPremium` from them. |
| Disable tracking | manifest | Adds 14 Firebase/Google-Analytics flags (Analytics, Crashlytics, Performance, Sessions, ads storage/ID off), removes `AD_ID`, `ACCESS_ADSERVICES_*` and the Play install-referrer permission, disables Google Analytics' upload services/receiver, and turns the inert Facebook SDK flags off. |
| Disable tracking | `AFa1tSDK.init` | Returns `this` before the AppsFlyer SDK starts, so no session, no install referrer and no attribution is collected. |
| Disable tracking | `AFa1tSDK.start()/start(listener)` | No-ops; the app never calls them, but the SDK would start a session itself after `init`. |
| Disable tracking | `AFa1tSDK.logEvent(…, 3- and 4-arg)` | No-ops; the app's analytics facade (`nid.c`) forwards every event to AppsFlyer through these. |
| Disable tracking | `AFa1tSDK.getAppsFlyerUID` | Returns `null`, so the app (`eq2`) has no AppsFlyer identifier to forward. |
| Disable tracking | `ez2.<init>` (Customer.io `DataPipelinesModuleConfig`) | Clears `autoAddCustomerIODestination`, `trackApplicationLifecycleEvents` and `autoTrackDeviceAttributes`, so the bundled Segment data pipeline has nothing to send. |
| Disable tracking | `und.<init>`, both shapes | Builds every user-data model with `permissionThirdPartyTracking = false`, so *Settings → Profile → Privacy → Third Party Tracking* reads off, the app's own consent payload reports the opt-out, and toggling it back on re-renders off. |

Fingerprint anchors worth remembering:

- `kub` is located through its `toString()` literal
  `SnoreLabPremiumStatus(subscriptionPremium=`; `toString` cannot be renamed and the literal is
  unique. Only the constructor's parameter *shapes* are pinned, so the obfuscated class name and
  the date/string types may move.
- `jnd` is located through the `remotePremiumActive` preference key; its class had `up.h`,
  `vp.h` and now `jnd` across releases without the anchor changing. The expiry getter is
  distinguished from the class's other reference-returning getter by its body: it is the one
  that calls the property delegate's `getValue`.
- The AppsFlyer hooks anchor on `superclass = Lcom/appsflyer/AppsFlyerLib;`, because the SDK
  implementation class is renamed on every release (`AFa1tSDK` in this build). The DEX types
  for the listeners are the typealias targets
  (`com.appsflyer.share.AppsFlyerConversionListener`,
  `com.appsflyer.share.attribution.AppsFlyerRequestListener`).
- Customer.io's config class is located through its `toString()`
  (`DataPipelinesModuleConfig(cdpApiKey='[Redacted]', flushAt=`).

## Tracking: what is shipped and what is left alone

`2.34.0.8791` bundles:

| SDK | Used for | Patched? |
|---|---|---|
| AppsFlyer | Install attribution, `onelink.me` deep links, purchase connector, event forwarding | SDK never starts; events are no-ops |
| Google Analytics for Firebase / Crashlytics / Performance / Sessions | Measurement, crash reports, tracing | Manifest flags off; GA upload components disabled |
| Customer.io (messaging push + in-app + Segment DataPipelines) | Push notifications, in-app messages, analytics pipeline | Analytics config off; push and in-app kept |
| Google Mobile Ads | Ads for free accounts | Permissions removed; no ad requests reach a free account once premium is unlocked |
| Firebase Messaging / Auth / Firestore / Remote Config | Push, sign-in, data sync, feature flags | Kept (functional) |
| Facebook SDK, `io.fabric.ApiKey` | Nothing — only stale manifest meta-data, no classes | Meta-data flags set to `false`; the key is inert |

Deliberate functional losses:

- **AppsFlyer deep links stop resolving.** `onelink.me` / `snorelabtest.onelink.me` links that
  rely on the SDK's deferred deeplink handling no longer work.
- **Crash reports are no longer uploaded.** Crashes are not visible to the developer (which is
  the point of the patch, but worth stating).
- **Customer.io analytics stops, push keeps working.** The SDK has no single analytics switch;
  the three config toggles are what the app's (non-existent) explicit tracking would otherwise
  use.
- **The app's own consent toggle is forced off.** *Profile → Privacy → Third Party Tracking* is
  the `permissionThirdPartyTracking` field of the `und` user-data model, defaulting to `true` in
  both constructors; disabling the SDKs did not change it. Forcing it false also makes the
  audit payload the app sends to its backend report the opt-out. The other privacy rows
  (`Personalized Content`, `Email Notifications`) are left alone.

## Known issues and limits

- **Server-side state is untouched.** The account, subscription and cloud sync on SnoreLab's
  backend still see the real account; the patch only changes what the client believes.
- **Re-signing breaks Play features.** Play Integrity/Play Billing cannot vouch for a re-signed
  build; the subscription screen now never asks Play Billing anything because the client
  already reports Premium.
- **The microphone permission resets on reinstall.** Without `RECORD_AUDIO` the app returns to
  the home screen when a session starts and shows no error:
  `adb shell pm grant com.snorelab.app android.permission.RECORD_AUDIO`.
- **Writing `remotePremiumActive` is a real preference change.** The app may clear it when a
  logged-in account's server state says otherwise; in that case re-open the app (the constructor
  re-writes it) or use a fresh profile. The status object hook keeps the UI premium even then.
- **The 2.33.x `.tmp` directory is the rollback copy.** It contains the stock XAPK and the
  known-good patched build for 2.33.7.7953.

## First-run onboarding

The onboarding flow (welcome pages, then the permission prompts) completes without an account;
the verification record walked it on a fresh install before starting a session.

Two shortcuts make the round faster:

```bash
adb shell pm grant com.snorelab.app android.permission.RECORD_AUDIO   # skips the mic prompt
```

and the premium surface to check first is *Settings → Profile → Your Subscription*, which
reports "You're managing your snoring with SnoreLab Premium" without touching the wizard.

FILL: the individual welcome pages were not recorded by title on 2.34.0.8791; the next clean
install should list them and note where the microphone prompt sits.

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, every public patch depends on it.
Checked statically on 2.34.0.8791 (2026-12-24): the default patch set applies with `--validate`
and the stock SHA-1 is in the patched DEX. Whether this app's API key is restricted, and push
delivery itself, were not tested.

## Verification

Build and apply, 2026-12-01:

- `tools/verify_fingerprints.py` resolves all seven SnoreLab anchors against the stock XAPK.
- `morphe patch --validate` with `Enable Premium` + `Disable tracking`: each fingerprint matched
  exactly once, `Changed 4 of 25611 classes to mutable` (premium: `jnd`, `kub`; tracking:
  `AFa1tSDK`, `ez2`).
- Patched signer: project key `07c15a63…` (`CN=Morphe`).

Runtime, Pixel 9 (Android 17, build `CP3A.261005.005`, API 37), clean install:

- Onboarding completed; a recording session started and stopped; Results, Trends (demo data),
  Discover and Settings all open without a fatal exception.
- `Settings → Profile → Your Subscription` reports **“You're managing your snoring with
  SnoreLab Premium”** instead of the purchase screen
  (`screenshots/11-final-verified.png`).
- Playback Options accepts **Full** night playback (premium-only) and shows the full-night
  description instead of a paywall.
- `dumpsys package com.snorelab.app` declares no `AD_ID`, `ACCESS_ADSERVICES_*` or
  install-referrer permission.
- `logcat` reports `FA: App measurement deactivated via the manifest`,
  `Event not sent since app measurement is disabled`,
  `User property not set since app measurement is disabled`, and
  `FirebaseCrashlytics: automatic data collection DISABLED by the
  firebase_crashlytics_collection_enabled manifest flag`.
- `logcat` contains no AppsFlyer output at all (the SDK never initialises), and the app cold
  starts and navigates normally with the SDK short-circuited.
- *Settings → Profile → Privacy* shows **Third Party Tracking** off while `Personalized
  Content` stays on, and tapping the row leaves it off
  (`screenshots/14-toggle-final.png`).

Not exercised:

- A premium-only soundscape: `SoundscapeActivity` is still not linked from any screen reachable
  in this build, so the soundscape playback check could not be repeated.
- Push notifications: Firebase Messaging is left enabled but no message was delivered during
  the test.
- The Customer.io analytics pipeline is verified statically (patched constructor bytecode) and
  by the absence of SDK traffic; there is no debug log line that proves it on a release build.

## Port notes

This is a port of [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches)'
2.27.3.6291 patch. The premium side has been re-resolved for every target since:

- **2.33.5.7814 → 2.33.7.7953** needed no fingerprint changes; only the pinned class name moved
  (`vp.h` → `up.h`).
- **2.33.7.7953 → 2.34.0.8791** is a structural change. The `remotePremiumActive` getter no
  longer exists (R8 inlined the delegated property), the local source was renamed and moved its
  expiry check inline, and the merged status became the `SnoreLabPremiumStatus` data class the
  UI reads directly. The patch therefore moved from "force two getters" to "write the
  preference + fake the expiry + force the merged status".
- **Disable tracking is new in 2.34.0.8791.** It follows the FolderSync/NYT/Trakt patches in
  this repository (manifest flags + SDK-level no-ops) and adds the Customer.io config hook,
  which no other app here needs because Customer.io is bundled only with SnoreLab.
