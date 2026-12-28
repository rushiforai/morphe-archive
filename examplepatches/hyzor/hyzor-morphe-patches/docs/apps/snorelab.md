# SnoreLab

Package `com.snorelab.app`, supported target `2.34.1.8988` (versionCode 89880, minSdk 32,
targetSdk 36, XAPK).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/snorelab/`](../../patches/src/main/kotlin/dev/hyzor/patches/snorelab/).

*Enable Premium* and *Disable tracking* are on by default; *GmsCore support* is off.

## How the app decides you are premium

```
GoogleSnoreLabApp → Koin → zgc (base Application)
    wde   UserDataSharedPreferences     "remotePremiumActive" (Boolean pref)
                                        "remotePremiumExpirationDate" (LocalDateTime pref)
    sfc   cross-platform premium source implements us9
          d() = expiry != null && expiry.isAfter(now) && remotePremiumActive
    fgc/e81  premium repository: merges Play Billing and every us9 source
                 a projection step turns the merged state into igc (SnoreLabPremiumStatus)
    igc   c()/b()/j  derived "is premium" flags, plus the public fields the UI reads
```

- `us9` is the premium-source interface: `d()` answers "is premium", `a()` is its Kotlin
  default `!d()` ("is free"), `e()` clears the state, `f()` is the state flow.
- `yy9.onSubscriptionClicked` asks the injected source for `a()`
  (in `m46`) and opens the premium status screen when it is `false`, the purchase screen
  (`PurchaseActivity`) when it is `true`. That is why a source-level hook is needed: forcing
  only the status object still opens the paywall.
- `igc` is what the rest of the UI reads — 303 references, most of them direct field reads
  (`isPremium`, `legacyPremium`, the expiry, …), so overriding the derived getters alone would
  not be enough.

The preference getter was inlined by R8, so there is no `()Z` method left to force.

## What the patch changes

| Patch | Class → method | Effect |
|---|---|---|
| Enable Premium | `wde.<init>` (`UserDataSharedPreferences`) | Stores `remotePremiumActive = true` in the user-data preferences, the flag the local source reads. |
| Enable Premium | `wde.a()` (`getRemotePremiumExpirationDate`) | Returns "now + 10 years" instead of the stored date, satisfying the expiry half of `sfc.d()`. |
| Enable Premium | `igc.<init>` (`SnoreLabPremiumStatus`) | Constructs every status object with `subscriptionPremium`, `legacyPremium`, `legacyExtraFeaturesSubscriptionPremium` and `firebaseSubscription` set and both `…Expired` flags cleared; the constructor derives `isPremium` from them. |
| Disable tracking | manifest | Adds 14 Firebase/Google-Analytics flags (Analytics, Crashlytics, Performance, Sessions, ads storage/ID off), removes `AD_ID`, `ACCESS_ADSERVICES_*` and the Play install-referrer permission, and disables Google Analytics' upload services/receiver. |
| Disable tracking | `AFa1tSDK.init` | Returns `this` before the AppsFlyer SDK starts, so no session, no install referrer and no attribution is collected. |
| Disable tracking | `AFa1tSDK.start()/start(listener)` | No-ops; the app never calls them, but the SDK would start a session itself after `init`. |
| Disable tracking | `AFa1tSDK.logEvent(…, 3- and 4-arg)` | No-ops; the app's analytics facade (`y8e`) forwards every event to AppsFlyer through these. |
| Disable tracking | `AFa1tSDK.getAppsFlyerUID` | Returns `null`, so the app (`dw2`) has no AppsFlyer identifier to forward. |
| Disable tracking | `g53.<init>` (Customer.io `DataPipelinesModuleConfig`) | Clears `autoAddCustomerIODestination`, `trackApplicationLifecycleEvents` and `autoTrackDeviceAttributes`, so the bundled Segment data pipeline has nothing to send. |
| Disable tracking | `gee.<init>`, both shapes | Builds every user-data model with `permissionThirdPartyTracking = false`, so *Settings → Profile → Privacy → Third Party Tracking* reads off, the app's own consent payload reports the opt-out, and toggling it back on re-renders off. |

Fingerprint anchors worth remembering:

- `igc` is located through its `toString()` literal
  `SnoreLabPremiumStatus(subscriptionPremium=`; `toString` cannot be renamed and the literal is
  unique. Only the constructor's parameter *shapes* are pinned, so the obfuscated class name and
  the date/string types may move.
- `wde` is located through the `remotePremiumActive` preference key; its class had `up.h`,
  `vp.h`, `jnd` and now `wde` across releases without the anchor changing. The expiry getter is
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

`2.34.1.8988` bundles:

| SDK | Used for | Patched? |
|---|---|---|
| AppsFlyer | Install attribution, `onelink.me` deep links, purchase connector, event forwarding | SDK never starts; events are no-ops |
| Google Analytics for Firebase / Crashlytics / Performance / Sessions | Measurement, crash reports, tracing | Manifest flags off; GA upload components disabled |
| Customer.io (messaging push + in-app + Segment DataPipelines) | Push notifications, in-app messages, analytics pipeline | Analytics config off; push and in-app kept |
| Google Mobile Ads | Ads for free accounts | Permissions removed; no ad requests reach a free account once premium is unlocked |
| Firebase Messaging / Auth / Firestore / Remote Config | Push, sign-in, data sync, feature flags | Kept (functional) |

Deliberate functional losses:

- **AppsFlyer deep links stop resolving.** `onelink.me` / `snorelabtest.onelink.me` links that
  rely on the SDK's deferred deeplink handling no longer work.
- **Crash reports are no longer uploaded.** Crashes are not visible to the developer (which is
  the point of the patch, but worth stating).
- **Customer.io analytics stops, push keeps working.** The SDK has no single analytics switch, so the
  patch clears three config toggles. The SDK still downloads its project settings from `cdp-eu.customer.io` at
  startup (seen on 2.34.1.8988 as a `[CIO] SettingsFail` line on a network that blocks the host).
- **The app's own consent toggle is forced off.** `permissionThirdPartyTracking` defaults to `true`, and
  disabling the SDKs did not change it. Forcing it false also makes the audit payload the app sends to its
  backend report the opt-out.

## Known issues and limits

- **Server-side state is untouched.** The account, subscription and cloud sync on SnoreLab's
  backend still see the real account; the patch only changes what the client believes.
- **Play Integrity and Play Billing cannot vouch for a re-signed build.** The subscription screen no longer
  asks Play Billing anything, because the client already reports Premium.
- **The microphone permission resets on reinstall.** Without `RECORD_AUDIO` the app returns to the home
  screen when a session starts and shows no error; grant it as shown below.
- **Writing `remotePremiumActive` is a real preference change.** The app may clear it when a logged-in
  account's server state says otherwise; re-opening the app writes it again. The status object hook keeps
  the UI premium even then.

## First-run onboarding

The flow completes without an account. Skip the microphone prompt with:

```bash
adb shell pm grant com.snorelab.app android.permission.RECORD_AUDIO
```

The premium surface to check first is *Settings → Profile → Your Subscription*.

Page order on 2.34.0.8791 (2026-12-25), all by **Continue** unless noted: *Welcome to SnoreLab!*,
*Understand Your Snoring*, *Discover Solutions*, *What brings you to SnoreLab?*, *Chosen by over 15
million users*, *Tell us about yourself* (**Do This Later** is offered here), then the personal
questions (sex, birth year, height, weight, sleeping position, breathing, dry mouth, tiredness; all
have **Skip**, and birth year can't be continued while empty), *You're in the right place!*, *Set a
Reminder* (**Maybe Later**), *Device Placement* and *Let's set up your SnoreLab account* (**Continue
with Email**, **Continue with Google**, **Maybe Later**). The flow ends on the **Record** tab.

FILL: where the microphone prompt sits on 2.34.0.8791; the permission was already granted when the
pages were listed.

## Google sign-in through Morphe MicroG

Google refuses the re-signed app, so **Continue with Google** only returns to the account page
(`UNREGISTERED_ON_API_CONSOLE` in `logcat`). *GmsCore support* (off by default) sends it to Morphe
MicroG 8.0 or newer; the hooks are shared with Chess.com and explained on
[its page](chess-com.md#google-sign-in-through-morphe-microg).

- **Verified 2026-12-25** on 2.34.0.8791 on the `Pixel_9_20GB` emulator (Android 16, x86_64) with
  MicroG 8.0.0. The default set alone was refused as above. With the patch, MicroG's account sheet
  opened, Firebase Auth reported a signed-in user, and the app went on to its main screen.
- **Not exercised:** cloud sync, push notifications and purchases through MicroG, and Android 13
  and older.

## Push registration on a re-signed build

Every public patch depends on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)). Checked statically on 2026-12-24: the stock SHA-1 is
in the patched DEX. Whether the API key is restricted, and push delivery, were not tested.

## Verification

2.34.1.8988, built on top of `1.27.0-dev.1`, Morphe CLI 2.8.0, 2026-12-27. Default set applied with `--validate` (9 of
26,356 classes mutable). Updated in place from the patched 2.34.0.8791 on a physical Pixel 9 (Android 17):

- The app data and the microphone permission survived. Home, Results, Trends, Settings and Profile open without a fatal
  exception.
- A 40-second recording session started its foreground service and stopped again. The app doesn't keep a session that
  short, so Results still showed its demo data.
- **Your Subscription** reads "You're managing your snoring with SnoreLab Premium", and Playback Options still has the
  premium-only **Full** night mode selected.
- `dumpsys package` declares no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission.
- `logcat` shows `FA: App measurement deactivated via the manifest` and has no AppsFlyer output. With `log.tag.FA` and
  `log.tag.FirebaseCrashlytics` set to `VERBOSE` it also shows `Event not sent since app measurement is disabled`,
  Crashlytics' `automatic data collection DISABLED by … manifest flag` and `Sessions SDK disabled through data collection`.
- **Third Party Tracking** is off.

Checked on 2.34.0.8791 and not repeated: a clean install with onboarding, Discover, picking **Full** night mode, and
**Third Party Tracking** staying off when tapped.

Not exercised: a saved overnight session, a premium-only soundscape (`SoundscapeActivity` is not linked from any reachable
screen) and push delivery.

`tools/device_test.py` on a physical Pixel 9 (Android 17, 2026-12-27, the installed 2.34.1.8988 build) passes:
**Your Subscription** reports SnoreLab Premium, Analytics reports itself disabled and the ad permissions are
gone. The flow never starts a recording. The unpatched app was not rerun, because that would erase the app's
data.

## Port notes

Port of [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches)' 2.27.3.6291 patch.
2.34.0.8791 changed the structure: the merged status became the `SnoreLabPremiumStatus` data class the UI
reads directly, so the patch moved from "force two getters" to "write the preference, fake the expiry and
force the merged status". *Disable tracking* is original to this bundle.

2.34.1.8988 raised `minSdk` from 29 to 32 (Android 12L) and dropped the leftover Facebook and Fabric manifest entries.
All fingerprints matched as they were. *Enable Premium* and *Disable tracking* overwrite constructor arguments by
position and pick the date class's first `(J)` helper, so compare those bodies on every port: a matching fingerprint
doesn't prove the order is the same.
