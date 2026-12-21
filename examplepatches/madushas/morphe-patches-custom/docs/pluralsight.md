# Pluralsight patches

**App:** Pluralsight (`com.pluralsight`) · **target 2026.11.05**
(versionCode 903935, minSdk 32, targetSdk 37) · split bundle `.apks`
(Play-signed, SHA-256 `8f7fc4fb…ae31bcf`).

Full static recon: `docs/phase2-analysis.md`; failures and fixes:
`docs/phase2-devlog.md`.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Bypass PairIP license check** | ✅ | lite-variant PairIP launch gate, including this build's custom-trial re-arm. |
| **Disable trackers** | ✅ | No-ops `pa1.a(String, Map)V` — the app's own Firebase Analytics event sink. |
| **Disable tracker components** | ✅ | Disables Heap's two auto-init ContentProviders and **creates** the Firebase opt-outs. |

There is deliberately **no ads patch** (no ad SDK ships — the lone `gms/ads` class is the
deprecated `AdvertisingIdClient` identifier, covered by nothing here because the ad-ID is
not exposed by these patches) and deliberately **no premium patch**: Pluralsight's
entitlement is server-authoritative.

## Protection: PairIP + a separate entitlement layer

PairIP is the standard lite variant (`com/pairip/application/` + `licensecheck/` only, no
`VMRunner`/`StartupLauncher`/`libpairipcore.so`), and the gate is a *subclass*:
`com/pairip/application/Application .super Lcom/pluralsight/KMPApplication;`, so the
manifest `android:name` is left alone and `LicenseClient.checkLicense` is the choke point.

What `killPairIpFull` + the extras neutralise (measured on the target APK):

| Method | Instrs before → after |
|---|---|
| `initializeLicenseCheck()` | 29 → 3 (forces `LOCAL_CHECK_OK`) |
| `processResponse(I, Bundle)` | 54 → 1 |
| `performLocalInstallerCheck()` | 53 → 2 (→ true) |
| `startPaywallActivity(PendingIntent)` | 11 → 1 |
| `handleTrialEnd()` | 26 → 1 (custom-trial re-arm) |
| `startErrorDialogActivity()` | 9 → 1 |
| `handleError(LicenseCheckException)` | 5 → 1 |
| `scheduleAppShutdown()` | 7 → 1 |
| `initiateFreshLicensingServiceConnection(Z)` | 3 → 1 |

`handleTrialEnd` matters: it sets `customTrialEndTriggered = true` **and**
`licenseCheckState = CHECK_REQUIRED`, re-arming a real network check — the same extension
We Love Deals has and OferHub does not.

## Premium is out of reach (honest classification)

- Subscription state: `GET /v1/subscription` → `SubscriptionInfo` Room row
  (`slices`, `trial`, `subscriptionStatus`, `isPendingVerification`) → paywall chrome only.
- Course access: `GET /v2/user/courses` → `CourseAccessResponseDto(viewableModules,
  mayDownload, isEmbargoed)` → `CourseAccess` / `ViewableModule` Room tables.
- Media: `VideoResponseDto(url, rankedOptions, sessionId)` — the `url` is **issued by the
  server**, over authenticated endpoints `/v2/library/videos/offline` and
  `/v2/library/videos/offline/viewreporting`. Downloads are decrypted locally, but their
  source URLs come from the server data source, so local decryption is not a leverage
  point.

A client patch can only strip paywall chrome; it cannot mint playable or downloadable
media. That is why no premium patch exists here.

## Telemetry: what was reachable and what was not

| SDK | Anchor used | Outcome |
|---|---|---|
| **Firebase Analytics** | `Lpa1;->a(Ljava/lang/String;Ljava/util/Map;)V` — app-owned wrapper, the single public method; sets the analytics user-id then forwards events | no-op |
| **Heap** (session recording) | two manifest ContentProviders, `initOrder` 1 and 2 | disabled |
| **Firebase Remote Config / FCM** | — | **kept** — configuration and push delivery |
| **Firebase Crashlytics** | `firebase_data_collection_default_enabled=false` | indirectly suppressed by the global collection default; an explicit Crashlytics opt-out is recommended below |
| **Firebase Performance** | `firebase_performance_collection_enabled=true` | **still enabled** — the explicit value overrides the generic default-off assumption |
| **Mux** (video analytics) | — | **deliberately not patched** |

The premium-wall string `0x7f110108` is **not** used as a fingerprint: it has no DEX
constant reference, only the generated `R` field.

### Why Mux is left alone (evidence, not caution-for-its-own-sake)

- The app's only Mux coupling is the R8-renamed `…datasourceImpl.b`
  (`MuxAnalyticsRemoteDataSourceImpl`). Its whole Mux call surface is
  `CustomerPlayerData`/`CustomerData`/`CustomData` **model setters** — no send method.
- All three public methods of that class are **suspend** functions (`(…)Ljava/lang/Object;`).
  The repo's `MutableMethod.clearBody()` notes forbid rewriting suspend wrappers, and a
  survivable injected `sget-object …Lkotlin/Unit;` is what actually breaks on device.
- The SDK-level entry (`CustomerPlayerData.setEnvironmentKey(Ljava/lang/String;)V`) is
  shared with Mux's own `MuxDataSdk` internal call path — no-op'ing it is unsafe.
- There is no Mux ContentProvider and no `Lcom/mux/streamee` usage anywhere, so there is no
  clean component-level switch either.

## Verification (2026-11-20, Morphe CLI on the real 2026.11.05 base APK)

All three patches applied together with `--exclusive`:
- `pa1.a` body contains **0** instructions (`invoke-`/`iget`) — neutralised.
- Both Heap providers gained `android:enabled="false"` and `android:exported="false"`.
- `firebase_analytics_collection_enabled=false`, `firebase_analytics_collection_deactivated=true`,
  `firebase_data_collection_default_enabled=false` (+ two more) were **created** in the
  manifest — none existed before, which is exactly why the patch creates them.
- PairIP instruction counts as tabulated above.
- DEX verifier (`--verify-with-sdk`) clean for the classes these patches touch.

## Known gaps

1. **Mux video analytics remains active** — see the evidence above; it is the one
   telemetry surface this bundle does not disable.
2. **Ads/telemetry at the SDK level** (Firebase's own auto-collection) is covered only by
   opt-outs + the app's wrapper; a future build wiring Firebase Analytics directly rather
   than through the wrapper would need re-auditing.

## Independent 2026.11.05 audit (2026-12-08)

Fresh apktool output is retained at `~/dev/work/audit/pluralsight/apktool`. The
server-authoritative premium/media classification above remains unchanged.

### Mux now has a safe, coroutine-preserving patch seam

The older statement that Mux is reachable only through model setters is incorrect. The
full path is present in
`framework/data/repositoriesImpl/remote/datasourceImpl/MuxAnalyticsRemoteDataSourceImpl$initialize$3.smali:175-253`:

1. `initialize$1` creates `CustomerData` and awaits a MediaController.
2. `initialize$3.invokeSuspend` calls
   `PlayerExtKt.monitorWithMuxData$default(...)` with environment key
   `lqrjhpre582auf377f2rh0rkt`.
3. The returned `MuxStatsSdkMedia3` is stored in `b`.
4. `logEvent$3` and `release$2` already tolerate that field being null.

**Recommended patch:** replace the body of `initialize$3.invokeSuspend` with
`sget-object Lqg4;->a:Lqg4; return-object`, preserving the coroutine's `Unit` result.
Do **not** clear the outer suspend wrapper or return null from a non-null SDK factory.
This prevents Mux from ever attaching to the player, so its HTTP client and beacon batch
tracker never start. Playback itself is untouched.

This supersedes the "Mux cannot be patched safely" rationale; it still needs the usual
fixture DEX verification and an online/offline playback device A/B before being marked
verified.

### Firebase Performance and Crashlytics

- The manifest explicitly sets `firebase_performance_collection_enabled=true`
  (`AndroidManifest.xml:33`). Flip this to `false` in `Disable tracker components`.
  The existing generic `firebase_data_collection_default_enabled=false` should not be
  relied on to override an explicit feature-specific true value.
- Crashlytics has active code (`setUserId`, custom keys, playback logs and exceptions),
  but its `DataCollectionArbiter.isAutomaticDataCollectionEnabled()` falls back to the
  Firebase global default when no Crashlytics-specific flag is present. The current
  patch's global false therefore should already suppress collection. Add
  `firebase_crashlytics_collection_enabled=false` explicitly and, if a belt-and-suspenders
  bytecode patch is wanted, force `isAutomaticDataCollectionEnabled()Z` false rather than
  removing `CrashlyticsRegistrar` and breaking component lookup.

### Do not add

- No subscription/course-access spoof is proposed. `SubscriptionInfo`,
  `CourseAccess.viewableModules`, `mayDownload`, `isEmbargoed`, and media URLs are
  server-issued; a client-only flag change would be a UI experiment, not premium access.
- No display-ad patch is justified by Media3's `source/ads` or privacy-sandbox model
  classes. There is still no display-ad network in this build.

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Pluralsight 2026.11.05

Fixture: `Pluralsight 2026.11.05` (`com.pluralsight`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 63, 1 match: 7, 2+ matches: 1, renamed-name anchors: 19</summary>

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
| `EntitlementInfosMapperFingerprint` | 0 | no | class-name |
| `ExpoFetchTextResponseFingerprint` | 0 | no | behavioural/other |
| `ExpoUpdatesEnabledFingerprint` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[This should never happen., MetadataValueReader, com.google.android.gms])` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[com.google.android.gms.version, com.google.app.id])` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 0 | no | strings |
| `Fingerprint(accessFlags=static constructor, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#2)` | 0 | no | behavioural/other |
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
| `Fingerprint(returnType=Ljava/lang/String;, custom)` | 0 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/lang/String;, parameters=[Ljava/lang/String;, Ljavax/crypto/SecretKey;], filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Ljava/lang/String;, strings=[securityLevel])` | 0 | no | strings |
| `Fingerprint(returnType=V, filters=[StringFilter, StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=V, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Z, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(strings=[edef8ba9-79d6-4ace-a3c8-27dcd51d21ed])` | 0 | no | strings |
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 16 | no | behavioural/other |
| `Fingerprint(definingClass=Lpa1;, name=a, returnType=V, parameters=[Ljava/lang/String;, Ljava/util/Map;])` | 1 | yes | renamed-name |
| `Fingerprint(accessFlags=public, returnType=V, parameters=[], custom)` | 1 | no | behavioural/other |
| `Fingerprint(custom) (#3)` | 1 | no | behavioural/other |
| `Fingerprint(custom) (#4)` | 1 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 1 | no | class-name |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 63, 1 match: 7, 2+ matches: 1, renamed-name anchors: 19

</details>
