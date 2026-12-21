# Nike Run Club patches

**App:** Nike Run Club (`com.nike.plusgps`) · **versions 4.80.0 (vc 1717895889) and
4.80.1 (vc 1717921629)** · minSdk 29 / targetSdk 36 · universal APK (arm64-v8a,
armeabi-v7a, x86, x86_64).

**Signer (SHA-256):** `25512576dacc619bd925d1ea05a3e140311d31b0b853183abe1d9da8fd3f240f`.

NRC is a large native Kotlin/Compose app (16 dex) built on Nike's own
`com.nike.mpe.*` platform modules. Unlike the fully-obfuscated consumer apps, the
platform-module class/method names are **kept** (Nike ships keep rules for its
plugin surface), so the fingerprints below use real dex names.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Enable dark mode** | ✅ | Turns on NRC's built-in dark theme. |
| **Remove ads** | ✅ | No ad SDK ships; disables any ad-init provider and strips the ad-ID / ad-services / install-referrer permissions. |
| **Disable trackers** | ✅ | Stops Adobe (Omniture) analytics (extension registration) + disables Adobe messaging components and sets Firebase collection opt-outs. |
| **Nike obfuscator access-gate bypass** | ✅ | Forces `libnike-obfuscator.so`'s signing-certificate gate to allow, so the obfuscated OIDC client id decrypts on a re-signed build (fixes the `accounts.nike.com` HTTP 500 on sign-in). |
| **App-wide dark theme** | ✅ | Copies the dark View-theme visual items while retaining the light theme's identity to avoid the startup relaunch loop. Compose dark mode remains a separate patch. |

## Dark mode

NRC already ships a complete dark theme (`OneNikeDarkTheme` plus a dark Compose
colour mode) but keeps it switched off. The single gate is
`com.nike.mpe.capability.design.implementation.internal.DefaultDesignManager.useDarkMode()`:

```
allowDarkMode && (forceDarkMode || systemDarkMode)
```

- `allowDarkMode` — set from a **remote configuration flag** (off in the shipping build),
- `forceDarkMode` — user/forced override,
- `systemDarkMode` — mirrors the system `uiMode`.

`getColorMode()` returns `ColorMode.Dark` when this is `true`, and every Compose
design provider reads that static colour mode. The patch forces `useDarkMode()` to
`true`, so the Compose surface renders dark regardless of the system setting.

**Status:** bytecode-verified (`useDarkMode()` now starts `const/4 v0, 1; return v0`)
and the app launches cleanly on a patched build. The on-device *visual* confirmation
is pending — NRC gates its themed UI behind sign-in (`AuthorizedActivity`), and the
Welcome screen is a full-bleed photo, so the dark theme can only be seen after
logging in. Older View-based screens keep the light app theme; the modern UI is
Compose.

## Ads

NRC declares **no ad SDK** — the `com.google.android.gms.ads` classes in the dex are
an unused transitive dependency (no `MobileAdsInitProvider`, no App-ID meta-data, no
ad surface). The patch keeps the standard ad-init providers disabled defensively and
strips `AD_ID`, `ACCESS_ADSERVICES_*` and the install-referrer permission.

## Telemetry

- **Adobe Experience Platform (Omniture)** is NRC's usage/event telemetry
  (`com.nike.plusgps.core.analytics.AdobeRunningAnalytics` / `NikeOmnitureImpl` →
  `com.adobe.marketing.mobile.*`). Every Adobe extension is registered through a
  single `MobileCore.registerExtensions(List, AdobeCallback)` call; the patch no-ops
  that method, so no Adobe extension ever registers and no event/identity/optimisation
  payload is built or sent. Adobe APIs are null-safe when uninitialised, so the app
  keeps running.
- The Adobe manifest components are also disabled: `ExtensionDiscoveryService`,
  `AssuranceActivity`, `com.adobe.mobile.MessageFullScreenActivity`.
- Firebase collection opt-out meta-data is set defensively (NRC ships only FCM +
  Installations, no Firebase Analytics extension).
- **Left intact on purpose:** Urban Airship / FCM **push** (the user asked push to keep
  working) and Nike's own first-party telemetry module.

## OIDC login — the `accounts.nike.com` 500

**Symptom:** on a patched build the app launches fine, but tapping *Sign in* makes
Nike's authorize endpoint answer **HTTP 500**. The base app loads normally in the same
browser, so the rejection is about the request the app sends, not about the network.

**Root cause (confirmed statically and in an offline native harness):** NRC obfuscates its
client configuration with `libnike-obfuscator.so`. The library has two layers — a keyed
transform (`x`) and an **access gate** (`a`). Before every transform the gate asks Android
for the APK's own signing certificate
(`PackageManager.getPackageInfo(..., GET_SIGNATURES)` → `PackageInfo.signatures[0]`) and
compares it against Nike's Play certificate, which is baked into the library. The expected
certificate length is compiled into the gate as the immediate `0x332` = **818 bytes**, which
is exactly the length of Nike's `NIKEBOOM` certificate (verified: 818-byte DER, SHA-256
`25512576…f240f`, the same signer the bundle already declares).

On the Play-signed build the comparison succeeds. On a **re-signed** build it fails, the
gate refuses, and the transform returns the literal string
`Invalid Access: Device info reported to Nike.` instead of the configuration value. The
OIDC `client_id` is one of those values: `res/values/strings.xml` holds it as a 408-char
base64 ciphertext (`oauth_oidc_app_id`), and
`com.nike.plusgps.componets.oidc.OIDCComponentModule` (note the misspelled package)
decrypts it at runtime with
`obfuscator.decrypt(application.getString(R.string.oauth_oidc_app_id))`. So the authorize
request on a patched build carries the error string instead of the client id — and Nike's
endpoint answers 500.

**Proof (offline harness: pristine `.so` loaded into the JVM behind a mocked
`Context`/`PackageManager`/`PackageInfo`/`Signature`, real JNI call):**

| library | certificate | `decrypt(oauth_oidc_app_id)` |
|---|---|---|
| pristine | genuine Play cert (818 B) | `cdaf4dbcc130faa860b8860aa771b9db` (the real client id) |
| pristine | foreign cert (804 B) | `Invalid Access: Device info reported to Nike.` |
| pristine | Play cert with **one byte flipped** (818 B) | `Invalid Access: Device info reported to Nike.` |
| patched (taken from the real patched APK) | foreign cert | `cdaf4dbcc130faa860b8860aa771b9db` |

The third row matters: the tampered certificate is the *same length* as the genuine one and
still fails, so the gate compares certificate **content**, not size.

**The patch** (`patches/.../nikerunclub/oidc/NikeObfuscatorGateBypassPatch.kt`) replaces the
body of the gate with an unconditional "allowed" (`return 1`) in every shipped ABI:

| ABI | gate offset | stub |
|---|---|---|
| arm64-v8a | `0x4098` | `mov w0, #1` / `ret` (`20 00 80 52 c0 03 5f d6`) |
| armeabi-v7a | `0x3238` | `movs r0, #1` / `bx lr` (`01 20 70 47`) |
| x86 | `0x3fd0` | `mov eax, #1` / `ret` (`b8 01 00 00 00 c3`) |
| x86_64 | `0x4000` | `mov eax, #1` / `ret` (`b8 01 00 00 00 c3`) |

The keyed transform is untouched, so the configuration decrypts exactly as on the
Play-signed build. Each stub is applied through the repo's existing
`rawResourcePatch` + `Replacement` primitive, anchored on the unique function prologue of
the gate in that ABI, so a future Nike release that moves the gate fails loudly instead of
silently shipping a broken login.

**Status:** static + offline-native verified end-to-end (bundle → real 4.80.1 APK →
patched library → correct OIDC client id with a foreign certificate). Device confirmation
of the actual sign-in is still pending.

## Verification (2026-11-08)

Build: all four patches apply cleanly (`Applied: Disable tracker components /
Disable trackers / Enable dark mode / Remove ads`, `failedPatches: []`).

Bytecode spot-checks on the patched dex:
- `DefaultDesignManager.useDarkMode()Z` → `const/4 v0, #int 1 / return v0`.
- `MobileCore.registerExtensions(List, AdobeCallback)V` → `return-void` (no-ops the
  `MobileCoreInitializer.registerExtensions` call).

Manifest (`aapt2 dump xmltree`): Adobe `ExtensionDiscoveryService`, `AssuranceActivity`
and `MessageFullScreenActivity` all `android:enabled="false"`; `firebase_*` /
`google_analytics_*` opt-out meta-data present and `false`; `AD_ID` /
`ACCESS_ADSERVICES_*` / `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE`
removed.

Device: patched APK installs and launches to `WelcomeActivity` with no
`FATAL`/`VerifyError`/`UnsatisfiedLinkError`.

> Note: a stray bare `BIND_GET_INSTALL_REFERRER_SERVICE` permission (no package
> prefix — a malformed declaration) remains in the manifest; it is inert.

## Verification (2026-11-19) — obfuscator gate bypass

- Bundle: `./gradlew :patches:assemble` → `patches/build/libs/patches-0.7.1.mpp`;
  `morphe list-patches` shows `Nike obfuscator access-gate bypass`, `Enabled: true`.
- Applied to the real 4.80.1 campaign APK with that patch alone:
  `Applied: Nike obfuscator access-gate bypass`, `failedPatches: []`, APK rebuilt,
  aligned and signed in 13.4 s.
- Library bytes in the patched APK (extracted back out of the output APK):

  | ABI | gate bytes after patching | stub present | prologue tail preserved |
  |---|---|---|---|
  | arm64-v8a | `20 00 80 52 c0 03 5f d6 fa 67 02 a9 …` | ✅ | ✅ |
  | armeabi-v7a | `01 20 70 47 2d e9 00 0f 87 b0 83 46 …` | ✅ | ✅ |
  | x86 | `b8 01 00 00 00 c3 83 ec 2c e8 00 00 00 00 …` | ✅ | ✅ |
  | x86_64 | `b8 01 00 00 00 c3 41 56 41 55 41 54 53 …` | ✅ | ✅ |

  (The repo's `Replacement` pads a short replacement with zeroes, which would have
  clobbered the rest of the prologue — the patch therefore builds an equal-length
  replacement: stub + untouched prologue tail.)
- Functional proof with the patched x86_64 library taken from that output APK:
  `decrypt(oauth_oidc_app_id)` → `cdaf4dbcc130faa860b8860aa771b9db` with a **foreign**
  certificate (pristine library + foreign certificate → `Invalid Access: Device info
  reported to Nike.`).
- Output APK: `apksigner verify` → **Verifies** (v2 scheme, signer `CN=Morphe`);
  `zipalign -c -v 4` → `Verification succesful`; native libraries remain deflated and
  `android:extractNativeLibs="true"`, so the patched `.so` is extracted at install time
  and no zip-alignment constraint applies to it.

## Independent 4.80.1 audit (2026-12-08)

This pass used `~/dev/work/nrc/apk_out` directly. The older statement that the
obfuscator login fix had no device confirmation is historical: the later DEVLOG
records a user-confirmed login on 2026-11-28. This audit did not repeat that sign-in.

### Premium workout lead rejected

`PremiumProviderImpl.isSubscribed()` already returns `true` in the unmodified app
(`smali_classes3/com/nike/plusgps/features/programs/di/PremiumProviderImpl.smali:61-89`).
The NTC `/cap/ntc_premium_exp/*` endpoints and `pd_is_premium` content field are
therefore not evidence of a missing unlock patch. `pd_is_premium` describes a
workout payload, not the local account's entitlement. Do not add a redundant
premium spoof.

### Additional tracker patches (static anchors verified)

The current `Disable trackers` patch covers Adobe extension registration only.
These independent paths remain:

| Priority | Uncovered path | Exact anchor and safe form | Feature boundary |
|---|---|---|---|
| P1 | **Nike first-party event pipeline** | Both `smali_classes11/com/nike/analytics/implementation/internal/AnalyticsImpl.smali:715-750` and `smali_classes15/com/nike/mpe/capability/analytics/implementation/internal/AnalyticsImpl.smali:506-541` have a private `sendEvent(Map)` that iterates destination plugins. Return before that dispatch to suppress their screen/track/action events before Adobe, `analytics.nike.com/v1/batch`, and other destinations receive them. | Do not disable remote configuration or content APIs. This is the central first-party event sink, not a broad network block. |
| P1 | **New Relic crash/performance telemetry** | `TelemetryModule.smali:497` calls `NewRelic.start(Context)`, and `NewRelicMonitoring.smali:632` starts the same static SDK. No-op `NewRelic.start(Context)` so crash, breadcrumb, handled-exception and HTTP-transaction collection never starts. | This is the first-party Crashlytics-style module deliberately left active by the old patch. It is not needed for run recording or sync. |
| P1 | **Singular attribution/events** | `SingularWrapperImpl.smali:255` calls `Singular.init`, and `SingularAttributionTrackService$trackEvent$2.smali:230` calls `Singular.eventJSON`. The app also ships `sdk-api-v1.singular.net` and `s2s.singular.net`. | Suppress initialization/event delivery, but preserve the Singular-link navigation callback in `SingularWrapperImpl` (the `p7` callback at 266-271). Test deferred deep links separately rather than returning false blindly and losing them. |
| P2 | **Optimizely impression/conversion upload** | `com/optimizely/ab/event/ForwardingEventProcessor.smali:52-89` creates and dispatches a LogEvent to `https://logx.optimizely.com/v1/events`. Return before `EventFactory.createLogEvent` / `dispatchEvent`. | Experiment activation and variation lookup can continue; only the upload processor is suppressed. |
| P2 | **Urban Airship analytics (not push)** | `com/urbanairship/analytics/Analytics` queues and uploads events through `uploadEvents()`. Suppress the analytics upload method, not `UAirship`, `PushManager`, FCM, or channel registration. | Push must remain working as requested. Verify notification delivery after the change. |

The first-party `sendEvent` patch is the highest-value addition because many MPE
modules call `AnalyticsProvider.record`, which reaches this dispatch. It is better
than enumerating hundreds of feature-module event call sites.

### Verification required

- Prove both `sendEvent` bodies return before `EventDestinationPlugin.didReceive`.
- Capture startup and ordinary usage to show no `analytics.nike.com/v1/batch`,
  Singular, Optimizely, New Relic, or Urban Airship analytics upload while login,
  run sync, remote config, and push still work.
- Test Singular deferred/deep links independently of attribution suppression.
- Keep the existing Adobe extension-registration no-op; these patches close other
  SDKs rather than replacing it.

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Nike Run Club 4.80.1

Fixture: `Nike Run Club 4.80.1` (`com.nike.plusgps`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 60, 1 match: 7, 2+ matches: 4, renamed-name anchors: 19</summary>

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
| `Fingerprint(accessFlags=static constructor, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#2)` | 0 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/appsflyer/reactnative/RNAppsFlyerModule;, name=callSdkInternal, returnType=Ljava/lang/String;, parameters=[Lcom/facebook/react/br` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=initialize, returnType=V, parameters=[Lcom/blueshift/model/Configuration;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=trackAppOpen, returnType=V, parameters=[Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/CleverTapAPI;, name=H2, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDebuggedMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDevelopmentSettingsMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/learnium/RNDeviceInfo/RNDeviceModule;, name=isEmulatorSync, returnType=Z, parameters=[])` | 0 | no | class-name |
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
| `Fingerprint(accessFlags=public, returnType=V, parameters=[], custom)` | 2 | no | behavioural/other |
| `Fingerprint(custom) (#3)` | 2 | no | behavioural/other |
| `Fingerprint(custom) (#4)` | 4 | no | behavioural/other |
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 239 | no | behavioural/other |
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 1 | no | strings |
| `Fingerprint(definingClass=Lcom/adobe/marketing/mobile/MobileCore;, name=registerExtensions, returnType=V, parameters=[Ljava/util/List;, Lcom/adobe/marketing/mob` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/nike/mpe/capability/design/implementation/internal/DefaultDesignManager;, name=useDarkMode, returnType=Z, parameters=[])` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/singular/sdk/Singular;, name=init, returnType=Z, parameters=[Landroid/content/Context;, Lcom/singular/sdk/SingularConfig;])` | 1 | no | class-name |
| `Fingerprint(returnType=Ljava/lang/String;, custom)` | 1 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 60, 1 match: 7, 2+ matches: 4, renamed-name anchors: 19

</details>
