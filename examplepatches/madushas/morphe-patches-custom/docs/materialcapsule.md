# Material Capsule (`com.pryshedko.mtisland`)

Morphe patches for **Material Capsule** — a Material-You capsule/status-bar
customisation tool (accessibility overlay service, notification listener, gesture
widgets, `WRITE_SECURE_SETTINGS`, `QUERY_ALL_PACKAGES`).

Verified target: **20.9** (versionCode **209**) alongside **20.5** (versionCode **205**), minSdk 32, targetSdk 36 — an XAPK
(`apkFileType = ApkFileType.APKS`): base `com.pryshedko.mtisland.apk` plus
`config.arm64_v8a` / `config.armeabi_v7a` (native, four androidx `.so` files each),
13 language splits (`ar` `be` `cs` `de` `en` `es` `fr` `in` `it` `iw` `ja` `pl` `pt`
`tr`) and three density splits (`xhdpi` `xxhdpi` `xxxhdpi`). 17.3 (versionCode 173,
arm64-only) stays supported.

Base-APK signer (Play): `63e05db5ac02a4147a134b5209edca396cce8c46a9edb09b3173d3d5c821341e`
(`CN=Android, O=Google Inc.`) — unchanged across 17.3 → 20.9.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Mock Pro (client-side)** | ✅ | Forces the client-side Pro entitlement (custom colors, card/anim controls, full-size player, app search, widgets, gestures). See *Premium mechanism* below. |
| **Bypass PairIP license check** | ✅ | Material Capsule ships the *license-check-only* PairIP variant (no `VMRunner`/`SignatureCheck`/`StartupLauncher`, no `libpairipcore.so`). Replaces `com.pairip.application.Application` with the real `com.pryshedko.mtisland.App`, removes `LicenseActivity` + `CHECK_LICENSE`, and no-ops `LicenseClient`. |
| **Remove ads** | ✅ | The app ships **no ad SDK and no ad placement** (see findings). The patch additionally disables any ad-SDK init provider and strips the advertising-ID / ad-services permissions. |
| **Disable trackers** | ✅ | Disables Google Analytics for Firebase (measurement receiver/services) and forces all documented Firebase Analytics / AdID collection flags off. |

## Premium mechanism — client-gated, no server entitlement

Recon of the single `classes.dex` (10.4 MB, fully R8-obfuscated) shows the entitlement
is entirely on-device:

- The billing repository (`u40`) holds the Play product IDs
  (`sku_five_dollars`, `sku_extra_option_one/two/three` in-app;
  `sku_one_dollar_with_trial`, `sku_one_half_dollars` subscriptions) and
  `u40.b(...)` = **"the account owns any purchase"** via `queryPurchasesAsync`.
- That boolean is encrypted with an **AndroidKeyStore** AES key (alias
  `pro_version_key`) and persisted in DataStore under `SECURE_DATA` by `uu1.e(Z, …)`.
- Every consumer reads it back by decrypting `SECURE_DATA` with
  `uu1.a(String, SecretKey)` and comparing the plaintext to `"yes"` — both the
  one-shot read `uu1.c(Continuation)Object` and the `uu1`-backed Flow `qu1`
  (`qu1.a(collector, Continuation)`), which feeds the main `wt4.i` pro flow the
  Compose UI collects.

There is **no** server entitlement call. The only network check in this area is Play
Integrity (anti-tamper, `uv3`/`nv3` → `/integrity/nonce` + `/integrity/verify`), which
merely forces the *local* pro read to `false` on devices that fail verification; it
never re-issues or validates the subscription. **So the whole premium set opens
client-side.**

The patch forces both read paths true plus the purchase predicate:
`uu1.c` → `Boolean.TRUE`; `qu1.a` → emit `Boolean.TRUE` downstream; `u40.b` →
`Boolean.TRUE` (so the app's own refresh also persists `"yes"`). Nothing is faked
against Google Play — no purchase is fabricated and Restore-purchase still works.

### Fingerprints / anchors

The app renames every class on each release, so the anchors are **string literals**,
and the pro store / flow classes are then located by **shape**:

- `ProStoreDecryptFingerprint` — static `(String, SecretKey)String` whose body contains
  `AES/CBC/PKCS7Padding`. The matched class is the secure pro store.
- `BillingProductsFingerprint` — the ordered product-ID literals
  `sku_five_dollars` then `sku_one_dollar_with_trial` (two literals because
  `sku_one_dollar_with_trial` alone also appears in the paywall view-model `tz7`).
- The Flow class is found structurally: a class holding a field of the pro-store type
  whose `(collector-interface, Continuation)Object` method collects from a
  FlowCollector-style interface. (`pu1.d` — the mapper's emit — could not be used: its
  `.locals 16` frame pushes `p0/p1` past `v15`, where the inline-smali compiler drops
  references, so the small `.locals 11` flow source `qu1.a` is patched instead.)

Verified anchors on 17.3: `uu1.a`, `uu1.c`, `qu1.a`, `pu1.d`, `u40.<init>`, `u40.b`.

Verified anchors on **20.5** (class names reshuffled by R8, anchors held):
`e42.a` (decrypt), `e42.c` (one-shot read → patched to `Boolean.TRUE`),
`a42.a` (flow source, `.locals 11`, collects via `Lx23;->b`), `p30.<init>`
(billing products), `p30.b` (purchase predicate → `Boolean.TRUE`). The
`qu1`/`pu1`/`z32`-style suspend-lambda frame of 17.3 is now `z32`/`w32`/`d42`
(unchanged role), and the Continuation interface chain is `kq1` / `jq1`.

## Findings — ads, telemetry, protections

- **Ads:** none — on 20.5 even more so than 17.3: no `com.google.android.gms.ads`,
  AppLovin, Unity, ironSource, Vungle, Pangle, … classes; no `MobileAdsInitProvider`,
  ad views, or ad-unit IDs; and the `AD_ID` / `ACCESS_ADSERVICES*` permissions that
  17.3 carried are gone from the manifest too (no Firebase measurement to read them).
- **Telemetry:** **none in 20.5.** Firebase Analytics for Firebase (measurement),
  Installations and RemoteConfig — the 17.3 findings — were removed entirely: no
  `com/google/firebase/**` classes remain in the dex, no `AppMeasurement*` manifest
  components, no `firebase_*` meta-data, and no
  `BIND_GET_INSTALL_REFERRER_SERVICE` permission. The *Remove ads* / *Disable
  trackers* patches stay (they are defensive: they no-op on the current build and
  still neutralise any ad SDK or measurement component a future build re-adds).
  Remaining telemetry-adjacent infra is Google Play Billing and the app's own
  `integrity/nonce` + `integrity/verify` service (see the 17.3 audit section).
- **Protections:** PairIP (license-check-only, now with a trial API — see the 20.5
  audit section) + Play Billing + Play Integrity (anti-tamper, informational). No
  root/hook/emulator checks, no SSL pinning.

## Verified build

Two builds are verified:

- **17.3:** `material-capsule-17-3.xapk` → `work/mc_patched.apks` (all 4 patches,
  bytecode mode FULL). The patched base was re-signed with a local test keystore and
  installed with the three config splits on `emulator-5554` (x86_64, Android 14,
  `libndk_translation`).
- **20.5:** `material-capsule-20-5.xapk` → `patches-1.1.0.mpp` →
  `/tmp/opencode/mcapsule_out.apk`, bytecode mode FULL, **all 4 patches "Applied",
  0 failures** (`[killPairIpFull] callerMethods=0` — expected, license-check-only:
  there is no PairIP VM to clear). Verified in the patched APK:
  `aapt2`/apktool show `android:name="com.pryshedko.mtisland.App"`, zero
  `pairip`/`LicenseActivity`/`CHECK_LICENSE` entries, and the five Firebase
  opt-out meta-data flags present. In the patched dex:
  `e42.c` → `sget Boolean;TRUE; return-object`; `a42.a` → emit
  `invoke-interface {p1, v0, p2}, Lx23;->b(...)Ljava/lang/Object;`;
  `p30.b` → `Boolean.TRUE`; `LicenseClient.checkLicense` / `processResponse` /
  `startPaywallActivity` → `return-void`; `initializeLicenseCheck` → sets
  `LOCAL_CHECK_OK`; `<clinit>` sets `repeatedCheckEnabled` false.

Device evidence:

- **Installs & launches** — `adb install-multiple` → `Success`; `MainAppActivity`
  becomes `topResumedActivity`, process alive, **no** `FATAL`/`VerifyError`/
  `UnsatisfiedLinkError` in logcat. The app completes its onboarding to the
  *Capsule settings* screen.
- **Premium — control vs. patched:**
  - *Control* build (PairIP + trackers + ads only, **Mock Pro disabled**): the home
    screen shows an **"Unlock Pro"** button; tapping it opens the **"Unlock Premium
    features"** paywall ("Custom colors", "Various cards", "App widgets", 3-day trial,
    Restore purchase).
  - *Patched* build (Mock Pro enabled): the **"Unlock Pro"** button is **gone**, and
    the Pro **"Capsule color"** editor (Outline & shadow, Cutout gradient, Night color,
    Transparency) opens with **no** paywall.
- **Manifest (patched APK, `aapt2 dump xmltree`):** `android:name="com.pryshedko.mtisland.App"`;
  zero occurrences of `LicenseActivity` / `CHECK_LICENSE` / `licensecheck`; zero of
  `AD_ID` / `ACCESS_ADSERVICES` / `BIND_GET_INSTALL_REFERRER_SERVICE`; the three
  `AppMeasurement*` components are `enabled=false`; and
  `firebase_analytics_collection_enabled=false`, `…_deactivated=true`,
  `firebase_data_collection_default_enabled=false`,
  `google_analytics_adid_collection_enabled=false`,
  `google_analytics_default_allow_ad_personalization_signals=false`.

## Known limitation

The XAPK ships **arm64-v8a native code only** (`config.arm64_v8a.apk` carries the four
`.so`s; the base APK has none). On an x86_64 emulator they load only through ARM
translation — the test emulator has `libndk_translation.so`, so the app ran. On a
translation-less x86_64 emulator the app will `UnsatisfiedLinkError` on the first
`System.loadLibrary` of an androidx/mlkit native lib.

## Independent 17.3 audit (2026-12-08)

The real `com.pryshedko.mtisland.apk` was re-decoded at
`~/dev/work/audit/materialcapsule/apktool`. The previous Pro A/B, PairIP and Firebase
Analytics findings still match this fixture.

### No additional Pro/ad/analytics patch is justified

- The Pro surface remains the local Play-purchase predicate + AES-encrypted DataStore
  described above. There is no second server-issued subscription system to unlock.
- No additional display-ad SDK, Crashlytics, Firebase Performance, AppsFlyer, Sentry,
  Amplitude, or other telemetry SDK was found. Do not add filler no-ops for absent SDKs.
- `SettingsBackupRestore`, `guide_pro_features`, `UNLOCK_PRO_CARD`, and trial/subscription
  product strings are UI/billing resources, not evidence of another entitlement gate.

### Separate integrity service (not required for the current Pro unlock)

`nv3.smali` calls app-owned `integrity/nonce` and `integrity/verify`, and `uv3.smali`
drives that exchange plus the Play Integrity token flow. This is a distinct
integrity/anti-tamper service, not the subscription issuer. It may record integrity status
and installation/device data even though the local Pro A/B already succeeds.

A future privacy patch can investigate suppressing that reporting, but it must not be
sold as a Play Integrity bypass or as necessary for Pro. The correct work is to trace the
`vv3`/`bw3` result and every integrity-status consumer first, then A/B app startup,
widgets and Pro separately. Returning a fabricated result without that analysis risks
fail-closed behavior; removing the integrity service outright is not justified by the
current evidence.

## 20.5 re-anchor audit (2026-12-18)

`material-capsule-20-5.xapk` (base + 19 config splits; sha256-signer unchanged) was
extracted and apktool-decoded from scratch — nothing above is carried over on trust.
`grep` anchors were re-checked against the new `smali/` tree, and every anchor the
patch sources actually use was re-verified by the new test suite
(`MaterialCapsuleTargetsTest`, fixture mode via `MATERIAL_CAPSULE_DECODED`).

### What drifted

- **R8 reshuffle (expected, anchored out):** `uu1`→`e42` (pro store, same member
  names `a`/`c`/`e`), `u40`→`p30` (billing), `qu1`→`a42` (flow source, still
  `.locals 11`), continuation/interface chain now `x23` (collector), `jq1`/`kq1`
  (Continuation), `wt4`-class VM is `ix0`, the suspend-lambda wrappers of the old
  `pu1.d` path are now `z32`/`w32`/`d42`. Every patch anchor is a string literal
  or a shape, so all four patches applied unchanged.
- **PairIP gained a trial API:** `TrialClient`, `TrialStatus`, `checkTrialStatus()`,
  `handleTrialEnd()`, `stopTrial(Context)` in `LicenseClient`. Still the
  *license-check-only* variant — no `VMRunner`/`SignatureCheck`/`StartupLauncher`,
  no `libpairipcore.so` in any split, and **no caller of the trial API outside
  `com.pairip.**` (verified by dex-wide grep). It is reached only from the
  licensing-service callbacks that `killPairIpFull` already no-ops.
- **Firebase removed entirely:** measurement/Installations/RemoteConfig classes and
  manifest entries, `AD_ID` / `ACCESS_ADSERVICES*` permissions and
  `BIND_GET_INSTALL_REFERRER_SERVICE` are all gone from the 20.5 build. The two
  resource patches therefore execute cleanly with nothing to disable (they add the
  five opt-out meta-data flags, which stay correct if Firebase returns).

### Device verification

Not performed for 20.5: the developer phone (the test device) was not
connected to adb during this session, and the only attached device
(`onntv.lan:5555`) is a different, in-use machine. No existing install was touched
(`com.pryshedko.mtisland` is not installed on any reachable device — package-name
check is therefore still clear for a later run).

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Material Capsule 17.3

Fixture: `Material Capsule 17.3` (`com.pryshedko.mtisland`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 67, 1 match: 3, 2+ matches: 1, renamed-name anchors: 19</summary>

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
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 0 | no | strings |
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
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 0 | no | class-name |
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
| `Fingerprint(filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(filters=[StringFilter]) (#2)` | 0 | no | filters |
| `Fingerprint(name=invoke, returnType=Ljava/lang/Object;, parameters=[], strings=[visitPopupDate, visitPopupCount])` | 0 | no | strings |
| `Fingerprint(returnType=Ljava/lang/String;, custom)` | 0 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/lang/String;, strings=[securityLevel])` | 0 | no | strings |
| `Fingerprint(returnType=V, filters=[StringFilter, StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=V, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(returnType=Z, filters=[StringFilter])` | 0 | no | filters |
| `Fingerprint(strings=[edef8ba9-79d6-4ace-a3c8-27dcd51d21ed])` | 0 | no | strings |
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 4 | no | behavioural/other |
| `Fingerprint(filters=[StringFilter, StringFilter])` | 1 | no | filters |
| `Fingerprint(returnType=Ljava/lang/String;, parameters=[Ljava/lang/String;, Ljavax/crypto/SecretKey;], filters=[StringFilter])` | 1 | no | filters |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 67, 1 match: 3, 2+ matches: 1, renamed-name anchors: 19

</details>
