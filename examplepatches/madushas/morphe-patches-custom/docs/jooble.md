# Jooble patches

**App:** Jooble — Job Search App (`jooble.org`) · **targets 1.51.0** (versionCode `295879`,
minSdk 24 / targetSdk 36) alongside 1.49.0 (264064) and 1.47.0 (247611) · XAPK bundle (base +
`config.arm64_v8a` (Flutter AOT) + `config.mdpi` + `config.en`).

**Signer (SHA-256):** `b04f1f3ee9399ec2a19a4d5dfe2d9bfe708726d1a0ad20ab3dd8464d0d66fd5f`.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Remove ads** | ✅ | Removes the AdMob `APPLICATION_ID` meta-data, disables any ad-SDK init provider, and strips the advertising-ID / ad-services / install-referrer permissions. **1.49.0 ships no MobileAds display SDK; Jooble's own promoted-vacancy content remains and needs a Dart AOT patch.** |
| **Disable AppsFlyer** | ✅ | No-ops `com.appsflyer.internal.AFa1uSDK`'s `start(...)` ×3 and `logEvent(...)` ×2 (the concrete `AppsFlyerLib`). |
| **Disable trackers** | ✅ | Disables the AppsFlyer referrer provider and the Facebook SDK provider/receivers, switches Facebook app-events + advertiser-ID collection off, adds the Firebase/Crashlytics/GA opt-out flags, and removes install-referrer. |

## 1.51.0 target re-verification (2026-12-27)

`JOOBLE_COMPATIBILITY` adds 1.51.0 (versionCode 295879, minSdk 24) with the unchanged Jooble
signer (`b04f1f3e…0d66fd5f`). Static apply of the 1.51.0 XAPK with the default patch set
succeeds: Remove ads, Disable AppsFlyer, Disable trackers and Morphe settings all apply with
`failedPatches: []`. The patch scope and Flutter/Dart boundaries below are unchanged; no device
verification is claimed for 1.51.0.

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

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Jooble 1.49.0

Fixture: `Jooble 1.49.0` (`jooble.org`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 65, 1 match: 5, 2+ matches: 1, renamed-name anchors: 19</summary>

| Fingerprint | Matches | Renamed-name anchor | Anchor kind |
|---|---:|---|---|
| `Fingerprint(definingClass=LE4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LF4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LG4/a;, name=c, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LH4/a;, name=a, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LI4/c;, name=b, returnType=Ljava/util/Map;, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=LI4/c;, name=c, returnType=Z, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/ActivityLifecycleCallback;, name=b, returnType=V, parameters=[Landroid/app/Application;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/network/api/CtApi;, name=h, returnType=Ljava/lang/String;, parameters=[Z])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/clevertap/react/CleverTapRnAPI;, name=a, returnType=V, parameters=[Landroid/content/Context;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/facebook/appevents/AppEventQueue;, name=h, returnType=V, parameters=[Lcom/facebook/appevents/AccessTokenAppIdPair;, Lcom/facebook` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/facebook/internal/FetchedAppSettingsManager;, name=i, returnType=V, parameters=[Landroid/content/Context;, Ljava/lang/String;, Lj` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/application/FirebaseUserUpdater;, name=a, returnType=V, parameters=[Lcom/skillshare/skillshareapi/api/model` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/util/analytics/mixpanel/MixpanelTracker;, name=a, returnType=V, parameters=[Lcom/skillshare/Skillshare/util` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/toyberman/RNSslPinningModule$2;, name=c, returnType=V, parameters=[Lcom/facebook/react/bridge/WritableMap;, Ljava/lang/String;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lio/sentry/android/core/SentryAndroid;, name=b, returnType=V, parameters=[Landroid/content/Context;, Lio/sentry/android/core/AndroidLo` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=a2, returnType=V, parameters=[Z])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=c2, returnType=V, parameters=[])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/CustomCertificatePinner;, name=d, returnType=V, parameters=[[Ljava/security/cert/X509Certificate;])` | 0 | yes | renamed-name |
| `Fingerprint(definingClass=Lpa1;, name=a, returnType=V, parameters=[Ljava/lang/String;, Ljava/util/Map;])` | 0 | yes | renamed-name |
| `EntitlementInfosMapperFingerprint` | 0 | no | class-name |
| `ExpoFetchTextResponseFingerprint` | 0 | no | behavioural/other |
| `ExpoUpdatesEnabledFingerprint` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[This should never happen., MetadataValueReader, com.google.android.gms])` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[com.google.android.gms.version, com.google.app.id])` | 0 | no | strings |
| `Fingerprint(accessFlags=public, returnType=V, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(accessFlags=static constructor, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#2)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#3)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#4)` | 0 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/adobe/marketing/mobile/MobileCore;, name=registerExtensions, returnType=V, parameters=[Ljava/util/List;, Lcom/adobe/marketing/mob` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/appsflyer/reactnative/RNAppsFlyerModule;, name=callSdkInternal, returnType=Ljava/lang/String;, parameters=[Lcom/facebook/react/br` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=initialize, returnType=V, parameters=[Lcom/blueshift/model/Configuration;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=trackAppOpen, returnType=V, parameters=[Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/CleverTapAPI;, name=H2, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDebuggedMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDevelopmentSettingsMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/learnium/RNDeviceInfo/RNDeviceModule;, name=isEmulatorSync, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/nike/mpe/capability/design/implementation/internal/DefaultDesignManager;, name=useDarkMode, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/singular/sdk/Singular;, name=init, returnType=Z, parameters=[Landroid/content/Context;, Lcom/singular/sdk/SingularConfig;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/VideoMetadata;, name=isLocked, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/user/AppUser;, name=isMember, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/sslpublickeypinning/SslPublicKeyPinningModule;, name=initializeCertificatePinner, returnType=V, parameters=[Lcom/facebook/react/b` | 0 | no | class-name |
| `Fingerprint(definingClass=Ljd1;, name=onCreate, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=A1, returnType=V, parameters=[I])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=B1, returnType=V, parameters=[I, Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/MainActivity;, name=Z1, returnType=V, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=isSSLPinningBypassed, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=performComprehensiveSecurityCheck, returnType=Z, parameters=[Landroid/content/Con` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityManager;, name=verifyAppSignature, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/security/SecurityValidator;, name=isSecure, returnType=Z, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lnet/omobio/dialogsc/utils/NativeUtilsModule;, name=verifyInstallerId, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/App;, name=attachBaseContext, returnType=V, parameters=[Landroid/content/Context;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/HomeActivity;, name=onCreate, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lpdb/app/tweak/TweaksActivity$a;, name=onSharedPreferenceChanged, returnType=V, parameters=[Landroid/content/SharedPreferences;, Ljava` | 0 | no | class-name |
| `Fingerprint(filters=[StringFilter, StringFilter])` | 0 | no | filters |
| `Fingerprint(filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(filters=[StringFilter]) (#2)` | 0 | no | filters |
| `Fingerprint(name=invoke, returnType=Ljava/lang/Object;, parameters=[], strings=[visitPopupDate, visitPopupCount])` | 0 | no | strings |
| `Fingerprint(returnType=Ljava/lang/String;, parameters=[Ljava/lang/String;, Ljavax/crypto/SecretKey;], filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Ljava/lang/String;, strings=[securityLevel])` | 0 | no | strings |
| `Fingerprint(returnType=V, filters=[StringFilter, StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=V, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Z, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(strings=[edef8ba9-79d6-4ace-a3c8-27dcd51d21ed])` | 0 | no | strings |
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 11 | no | behavioural/other |
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 1 | no | strings |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 1 | no | class-name |
| `Fingerprint(returnType=Ljava/lang/String;, custom)` | 1 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 65, 1 match: 5, 2+ matches: 1, renamed-name anchors: 19

</details>
