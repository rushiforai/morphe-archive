# Jooble patches

**App:** Jooble — Job Search App (`jooble.org`) · **version 1.49.0** · versionCode `264064` ·
minSdk 24 / targetSdk 36 · XAPK bundle (base + `config.arm64_v8a` (Flutter AOT) + `config.mdpi`
+ `config.en`).

**Signer (SHA-256):** `b04f1f3ee9399ec2a19a4d5dfe2d9bfe708726d1a0ad20ab3dd8464d0d66fd5f`.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Remove ads** | ✅ | Removes the AdMob `APPLICATION_ID` meta-data, disables any ad-SDK init provider, and strips the advertising-ID / ad-services / install-referrer permissions. **1.49.0 ships no MobileAds display SDK; Jooble's own promoted-vacancy content remains and needs a Dart AOT patch.** |
| **Disable AppsFlyer** | ✅ | No-ops `com.appsflyer.internal.AFa1uSDK`'s `start(...)` ×3 and `logEvent(...)` ×2 (the concrete `AppsFlyerLib`). |
| **Disable trackers** | ✅ | Disables the AppsFlyer referrer provider and the Facebook SDK provider/receivers, switches Facebook app-events + advertiser-ID collection off, adds the Firebase/Crashlytics/GA opt-out flags, and removes install-referrer. |

## Why Jooble is Java-side only

Jooble is a **Flutter** app: its UI and ad *slots* are Dart code compiled AOT into
`libapp.so` (in the `arm64_v8a` split), so nothing in the Dart layer can be edited by a
smali/resource patcher. Everything below the Dart layer is fair game:

- **Google Mobile Ads (AdMob)** — bundled (`APPLICATION_ID` meta-data, `com/google/android/gms/ads`).
  There is **no** `MobileAds.initialize` call in the dex; AdMob auto-initialises from the
  meta-data, which is exactly why removing it is the effective switch. Ad slots then fail to
  fill and stay empty.
- **AppsFlyer** (457 classes) — the concrete implementation is
  `com.appsflyer.internal.AFa1uSDK`, the only `AppsFlyerLib` subclass. The Flutter `appsflyer`
  plugin calls `start(...)`/`logEvent(...)` through `AppsFlyerLib.getInstance()`, so no-oping
  those five methods stops attribution and analytics while leaving the plugin callable.
- **Facebook SDK** — `flutter_facebook_auth` + `facebook_app_events`, initialised by
  `com.facebook.internal.FacebookInitProvider`. That provider is disabled and the SDK's
  `AutoLogAppEventsEnabled` / `AdvertiserIDCollectionEnabled` / `AutoInitEnabled` are set to
  `false`, so Facebook analytics stops. *(Side effect, harmless: the
  `GeneratedPluginRegistrant` logs `Error registering plugin facebook_app_events` — the plugin
  cannot register because the SDK is intentionally not initialised. The app continues normally.)*
- **Firebase Analytics + Crashlytics** — switched off with the official opt-out flags, plus any
  Google measurement component disabled. **FCM push** and **Freshchat** (support chat) are kept.
- Permissions removed: `AD_ID`, `ACCESS_ADSERVICES_{ATTRIBUTION,AD_ID,CUSTOM_AUDIENCE,TOPICS}`,
  `BIND_GET_INSTALL_REFERRER_SERVICE`.

## Premium

None. Jooble has no client-side paid tier; nothing to unlock (per the agreed scope, premium was
only to be touched where it is decided client-side).

## Verification

- **Static (independent re-patch + decode):** `appliedPatches` = the three patches,
  `failedPatches: []`; in the patched manifest the advertising-ID/ad-services/install-referrer
  permissions are gone (`0` matches), the AdMob `APPLICATION_ID` meta-data is gone, the
  opt-out + Facebook meta-data are present, and `FacebookInitProvider` is
  `android:enabled="false"`. Re-decoding `AFa1uSDK` shows all five `start`/`logEvent` bodies
  reduced to `return-void`.
- **Device (RootEmu, x86_64 Android 14):** installs, launches, `topResumedActivity` =
  `jooble.org/.MainActivity`, process alive, **0 `Fatal signal` / `FATAL EXCEPTION`**, and the
  full Flutter onboarding UI renders (screenshot verified).

## Independent 1.49.0 audit (2026-12-08)

Fresh base apktool output and the arm64 native libraries are retained at
`~/dev/work/audit/jooble/`.

### Correction: there is no MobileAds display SDK in this build

The entire `com/google/android/gms/ads` surface is five
`ads/identifier/AdvertisingIdClient*` classes. There is no `MobileAds` class, no
`MobileAds.initialize` call, and no Flutter Google-Mobile-Ads plugin. The manifest still
contains an AdMob-looking `APPLICATION_ID`, so removing it is harmless defense, but the
older statement that this patch empties AdMob slots is not supported by the fixture.

The actual ad-like surface is Jooble's own **promoted vacancy** content in
`libapp.so` (Dart SDK 3.9.2): `JdpPaidContentSection`, `JdpPaidPage`, `JdpPaidCubit`,
`isPaid`, `clickOnPaidVacancy`, `adunit_exposure`, and promoted-vacancy empty-state text.
This is first-party job inventory, not an AdMob placement. Removing it needs a separate,
explicit **Hide promoted vacancies** AOT patch so users do not mistake it for an ordinary
organic result. It should not be described as premium unlocking.

The Dart snapshot also contains `AdvertisingIdService`, `sendAdvertisingId`,
`tryUpdateAdvertisingId`, and `needToUpdateAdvertisingId`. Removing Android's AD_ID
permission prevents reading the current Google advertising ID, but does not prove that a
previously cached identifier cannot be sent to Jooble's own backend. Suppress that Dart
send path when the AOT patch is developed.

### Firebase Performance is an uncovered native/plugin path

The build registers Firebase Performance and includes
`FlutterFirebasePerformancePlugin`, including `setPerformanceCollectionEnabled`,
`startTrace`, `stopTrace`, `startHttpMetric`, and `stopHttpMetric`. The current opt-outs do
not include a performance-specific switch.

Add `firebase_performance_collection_enabled=false` to the manifest and verify the plugin
reports collection disabled. Do not remove the plugin registrar: the rest of the Flutter
Firebase plugin registry should remain intact.

### Recommended work

1. **Small resource patch now:** add the Firebase Performance opt-out and narrow the
   `Remove ads` description to what it actually does.
2. **Dart AOT patch next:** rebuild blutter for Dart 3.9.2, resolve
   `JdpPaidContentSection`/`JdpPaidCubit` and `AdvertisingIdService.sendAdvertisingId`,
   and patch only the promoted-content presentation and identifier-send path. Keep
   ordinary jobs, job-alert subscriptions, and the `JdpPaid` server API model intact.
3. **Do not add a premium unlock:** the `Subscription`/`ManageSubscriptions` symbols are
   job-alert subscriptions, and `JdpPaid` is promoted employer inventory, not a user
   premium tier.

The existing AppsFlyer, Facebook, Firebase Analytics/Crashlytics, Freshchat and FCM
boundaries remain as documented. These findings supplement them rather than replacing
those patches.
