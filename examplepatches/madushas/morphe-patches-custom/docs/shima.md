# Shima+ patches

**App:** Shima+ Dynamic Island (`com.piyush.island`) · **version 0.5.1** · versionCode `9`
· minSdk 32 / targetSdk 36 · XAPK bundle (base + `config.mdpi`, **no ABI splits — the app
has no native libraries at all**, single dex).

**Signer (SHA-256):** `eebb863d29141f9157d3c50b47d05d1eb8a734d0c46781b9e3d015b71b751d1d`.

## Patches

| Patch | Default | Toggle key | What it does |
|---|---|---|---|
| **Bypass PairIP** | ✅ | — | Restores the real `com.piyush.island.App` Application, drops `LicenseActivity`/`CHECK_LICENSE`, kills the licence **and trial** checks. |
| **Unlock Pro** | ✅ | `shimaUnlockPro` | Forces every `pro_unlock` entitlement check to `true` (10 sites). |
| **Remove ads** | ✅ | — | Defensive: no ad SDK ships; disables any ad-init provider and strips ad/attribution permissions should one appear. |
| **Disable trackers** | ✅ | — | Defensive: no telemetry SDK ships; adds the official opt-out flags and strips install-referrer. |

## Protection map (recon of 0.5.1)

- **PairIP "lite"**: `com.pairip.application.Application` wraps the real
  `com.piyush.island.App`, and the `com.pairip.licensecheck` package is bundled
  (`LicenseClient` + `TrialClient` + `LicenseContentProvider` + `LicenseActivity`).
  There is **no** `VMRunner`/`SignatureCheck`/`StartupLauncher` and **no**
  `libpairipcore.so` — nothing virtualized, so `killPairIpFull()` (which skips the
  absent VM classes) fully neutralises it. `TrialClient.checkTrialStatus` is only
  reachable through `LicenseClient`, so killing the licence client kills the trial gate.
- **Premium (`pro_unlock`)**: a single Pro product. The owned state is persisted in
  SharedPreferences file `"island_pro"` as a purchase JSON **plus an HMAC-SHA256
  signature** (AndroidKeyStore device key — see `eۭ.à(Lе̱;)`), so the store cannot be
  forged by editing prefs. Every "is Pro?" decision in the app is a **membership test**:

  ```smali
  const-string vX, "pro_unlock"
  invoke-… {…}, L…;->contains(Ljava/lang/Object;)Z   # Purchase.products or parsed JSON list
  move-result vX
  if-eqz vX, :paywall
  ```

  run both on **live Billing purchases** (`Purchase.products` iteration, e.g. `ϲ̈`) and
  on the **signed persisted JSON** (`е̱.á(JSONObject)` → products list, e.g. `аۢ`/`а͈`).

## Unlock Pro — what the patch does

Instead of forging the signed store blob, the patch finds every
`contains("pro_unlock")` boolean result in the dex (a scan anchored on the
`const-string "pro_unlock"` marker followed by `…contains(...)` + `move-result` within a
few instructions) and replaces the `move-result` with `const/4 vX, 0x1` — **10 sites
forced** in 0.5.1. All client-side Pro gates (features, paywall suppression) then open
coherently, whether the check read the live purchases or the signed store.

Because the store itself is untouched, no signature forgery is involved; and the patch
does not fabricate a *server-validated* entitlement (there is none — entitlement is fully
client-side in this app).

## Ads / telemetry

Shima+ ships **no ad SDK and no telemetry SDK** (single dex; no
`com.google.android.gms.ads`, AppLovin, Unity, ironSource, Vungle, Pangle, ByteDance; no
Firebase/Crashlytics/AppsFlyer/Sentry; no `AD_ID`/`ADSERVICES`/install-referrer
permissions declared). The two manifest patches are therefore defensive: they disable the
standard ad-init providers, strip the advertising/attribution permissions and add the
official Firebase/Google-Analytics opt-out flags so nothing can start reporting if a
future build adds it.

## Verification

- **Bytecode (independent re-decode of the patched APK):** all 10 `pro_unlock`
  membership tests now `const/4 vX, 0x1`; manifest `application` is
  `com.piyush.island.App`; `LicenseActivity` and `CHECK_LICENSE` are gone (0 matches);
  opt-out meta-data present.
- **Device (RootEmu, x86_64 Android 14):** `adb install -r -g` → Success; launches to
  `com.piyush.island/.MainActivity` (onboarding renders, including the island preview);
  process alive; **no `Fatal signal`, no `FATAL EXCEPTION`**.

## Fixture warning / independent-audit status (2026-12-08)

The file `pdb_patch-host-verification/fixtures/shima-0.5.1-partial.xapk` is **not Shima**.
Its `base.apk` is `com.fitbit.FitbitMobile`
`5.11.1.health-mobile-1104134730-1009077909` (versionCode 1104134730, SHA-256
`c3ae85c5a5252e49f159a47ea8d4a1ef9a213551d03ddc89b468d99eb67404a9`). The matching
host-verification JSON also reports `com.fitbit.FitbitMobile`, confirming this is a
mislabeled fixture rather than a package-alias issue.

Do not use that file to validate Shima or to infer Shima dex counts, telemetry, or Pro
gates. No genuine Shima APK was present in the current fixture locations, so no new
independent Shima finding is claimed in this pass. The previous Shima verification above
is retained as historical evidence, not revalidated here.

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Shima+ 0.5.1 (partial fixture)

Fixture: `Shima+ 0.5.1 (partial fixture)` (`com.piyush.island`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 64, 1 match: 6, 2+ matches: 1, renamed-name anchors: 19</summary>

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
| `Fingerprint(accessFlags=public, returnType=V, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(accessFlags=static constructor, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#2)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#3)` | 0 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/adobe/marketing/mobile/MobileCore;, name=registerExtensions, returnType=V, parameters=[Ljava/util/List;, Lcom/adobe/marketing/mob` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/appsflyer/reactnative/RNAppsFlyerModule;, name=callSdkInternal, returnType=Ljava/lang/String;, parameters=[Lcom/facebook/react/br` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=initialize, returnType=V, parameters=[Lcom/blueshift/model/Configuration;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=trackAppOpen, returnType=V, parameters=[Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/CleverTapAPI;, name=H2, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDebuggedMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDevelopmentSettingsMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 0 | no | class-name |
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
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 62 | no | behavioural/other |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[This should never happen., MetadataValueReader, com.google.android.gms])` | 1 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[com.google.android.gms.version, com.google.app.id])` | 1 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 1 | no | strings |
| `Fingerprint(custom) (#4)` | 1 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 1 | no | class-name |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 64, 1 match: 6, 2+ matches: 1, renamed-name anchors: 19

</details>
