# Glassdoor patches

**App:** Glassdoor — Jobs & Careers (`com.glassdoor.app`) · **targets 13.18.1** (versionCode
`125682`, minSdk 32 / targetSdk 36) alongside 13.16.0 (125340) and 13.15.1 (125125) · XAPK
bundle (base + `config.arm64_v8a` + `config.en` + `config.mdpi` splits).

**Signer (SHA-256):** `417fbc259ee23a858641efaed3229cdca31cd9b514086c91fbe041b5c15fa952`.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Bypass PairIP** | ✅ | Neutralises the full-VM PairIP (licence/trial/native check + VM), restores the real `com.glassdoor.app.MainApplication`, removes `LicenseActivity`, **bakes the ~1.5k VM-held strings and the reflective-trampoline `Method` bindings**, and points the launcher at the AppCompat theme. |
| **Fix launcher theme (PairIP VM)** | (dependency) | Gives `MainActivity` `@style/AppTheme` instead of the splash theme whose runtime theme-swap lives in the VM. |
| **Remove ads** | ✅ | Strips the advertising-ID / ad-services / install-referrer permissions; disables any ad-SDK init provider. |
| **Disable AppsFlyer** | ✅ | No-ops `com.appsflyer.internal.AFa1uSDK` `start(...)` ×3 and `logEvent(...)` ×2 (the concrete `AppsFlyerLib` implementation). |
| **Disable tracker components** | ✅ | Disables the AppsFlyer install-referrer receiver/provider and any Google measurement component, adds the Crashlytics/Firebase-Analytics opt-out flags, removes install-referrer. Keeps FCM push. |

## Glassdoor's PairIP — what it is and what was recovered

Glassdoor ships the **full-VM** PairIP: `VMRunner` + `StartupLauncher` + `SignatureCheck` +
`VmDecryptor` + native `libpairipcore.so`. Two proven facts:

- the **original, Play-signed** app runs on the test emulator (it stops at the
  `com.pairip.licensecheck.LicenseActivity` paywall), so ARM translation is fine;
- an **unmodified merged + re-signed** APK dies with `Fatal signal 11 (SIGSEGV)` in the
  native layer → the VM cannot survive re-signing and must be neutralised.

Three distinct mechanisms were found in the dex, and **two of the three are fully recoverable
without the VM** — this is why Glassdoor gets much further than adidas:

1. **Reflective trampolines (recovered).** PairIP *extracts* a method: the real body stays in
   the dex under a renamed method (e.g. `MainActivity.y(Bundle)V` holds the real `onCreate`),
   and the original becomes a 3-instruction reflective shim
   (`sget-object <holder>;-><field>:Method` + `Method.invoke(null, [receiver,args])`).
   The `Method` the field must hold is exactly the **static synthetic bridge** in the same
   class:
   ```smali
   .method public static synthetic y$011(Lcom/…/MainActivity;Landroid/os/Bundle;)V
       invoke-virtual/range {p0 .. p1}, Lcom/…/MainActivity;->y(Landroid/os/Bundle;)V
   ```
   `tools/pairip/gd_methods.py` finds that bridge **from the dex alone** (matching signature,
   then verifying the bridge dispatches to a body that calls `invoke-super -><originalName>`),
   and `restorePairIpHolders` bakes a `<clinit>` that resolves it with
   `Class.getDeclaredMethod`. Six trampolines were found; **five resolved** (MainApplication
   and MainActivity `onCreate`/`onStart`/`onStop`/`onDestroy`). The sixth
   (`RevocationBoundService.onBind`) has no bridge and stays dead.
   *(Note: Android 14's `java.lang.reflect.Executable` no longer stores the method name, so
   the mapping cannot be read from a heap dump — it must come from the dex.)*
2. **VM-held strings (recovered).** `tools/pairip/gd_capture.py` parses a root `am dumpheap`
   of the **original signed** app (written against the AOSP `hprof.cc` writer: 13-byte roots,
   `u4` instance size, `0xfe`/`0x00` extensions) and extracts the static `String` values of
   the ~35 generated holder classes → baked into their `<clinit>`s (1457 strings).
3. **Direct `VMRunner.invoke(key, args)` (NOT recoverable).** Some methods — mostly
   receivers and `AsyncTask`s — call the native VM directly with an obfuscated key; their
   bodies are only in the encrypted VM programs (`assets/`), so they are no-ops (which is
   desirable for the *receivers*, e.g. AppsFlyer/Qualaroo/Iterable/work-manager, but also
   kills those `AsyncTask`s).

## Result / honest limits

- **Works:** no native `SIGSEGV`, no `NullPointerException`; the app boots through
  `MainApplication.onCreate` and `MainActivity.onCreate/onStart/onStop/onDestroy` and reaches
  the **real `com.glassdoor.app.presentation.ui.MainActivity`** with no crash (verified on
  RootEmu, x86_64 Android 14). This is further than adidas, whose build dies in
  `MainActivity`/`Application.onCreate`.
- **Limit:** the launcher theme swap (`heo.b()` → `setTheme(postSplashScreenTheme)`) and the
  `setContentView` path are **VM-only** (no dex body, no bridge), so the activity renders an
  **empty root view** — the UI content is never constructed and no API calls are made. Those
  remaining pieces need the VM programs decrypted (native reverse engineering) or a runtime
  capture on a device that can run the original VM.

So the patch set is complete and correct as far as static recovery goes; the residual is a
narrow, documented boundary rather than a fingerprint failure.

## Verification

- **Bytecode/resource (independent re-patch + decode):** `appliedPatches` = the four patches,
  `failedPatches: []`, `[killPairIpFull] callerMethods=20 cleared=20`; the patched manifest
  has `android:name="com.glassdoor.app.MainApplication"`, no `LicenseActivity`, the launcher
  `android:theme="@style/AppTheme"`, the opt-out meta-data, and no AD_ID/ads-services/
  install-referrer permissions.
- **Device (RootEmu):** installs, launches, `topResumedActivity` =
  `com.glassdoor.app/.presentation.ui.MainActivity`, process alive, **0 `Fatal signal`,
  0 `FATAL EXCEPTION`**; the empty content is the documented VM-only residual above.

## 13.18.1 target re-verification (2026-12-27)

`GLASSDOOR_COMPATIBILITY` adds 13.18.1 (versionCode 125682, minSdk 32) with the unchanged
Glassdoor signer (`417fbc25…5fa952`). Static apply of the 13.18.1 XAPK with the default patch
set succeeds: PairIP bypass (`callerMethods=20 cleared=20`), Disable AppsFlyer, Disable tracker
components, Morphe settings and Remove ads all apply with `failedPatches: []`.

### 13.18.1 crash root cause and fix (2026-12-28)

The prior static apply hid a runtime crash: R8 renames PairIP holder classes on every
release, and **13.18.1 shares zero holder types with the committed `glassdoor` capture**
(1531 strings / 3 method bindings). `restorePairIpHolders` fail-soft skipped every missing
holder, so the patched APK shipped with no baked `<clinit>`s. On a cold launch
`FirebaseInitProvider` touched `oqa.<init>` → `ahp.<clinit>`, which calls
`Pattern.compile(xXtqHqiKmyB.KrQmdfo)`; `KrQmdfo` was null and the process died with
`ExceptionInInitializerError` / `NullPointerException: pattern == null` before any UI.
The same crash occurred when opening the Morphe settings shortcut because the process was
still broken.

Capture and fix:

- Dumped the heap of the **original Play-signed 13.18.1 arm64** app (RootEmu) and captured
  its 35 real PairIP holders: **1549 String fields + 3 reflective Method bindings** (the
  three synthetic bridges: `MainApplication.onCreate$4hwIUwEG`,
  `MainActivity.z$4B70bQJY`, `MainActivity.A$LUAFiHur`; `RevocationBoundService.onBind`
  still has no bridge).
- The capture also found 18 holder fields whose value is the **empty string** (`""`);
  `gd_capture.py` had dropped zero-length primitive arrays, leaving those fields null and
  causing a second NPE in the URL parser (`mbc.h → fqf.w`) once the first crash was fixed.
  The 13.18.1 resource includes those `const-string ""` assignments.
- Added `patches/src/main/resources/glassdoor-13.18.1/` and version-scoped selection in
  `Bypass PairIP` (`glassdoorPairIpResourceDir`); legacy 13.16.0/13.15.1 targets keep the
  existing `glassdoor` capture and fail-soft behavior.
- 13.18.1 baking is **fail-closed** (`failOnMissingHolder = true`): a missing holder or
  pre-existing `<clinit>` now raises `PatchException` at patch time instead of producing a
  patched APK that crashes on first frame.
- Tests: resource integrity (35 holders, 1549 strings, 3 methods, `KrQmdfo` regex,
  volatile `""` fields), legacy/current holder disjointness, version selection, and an
  opt-in `GLASSDOOR_DECODED` fixture test for the real 13.18.1 smali.

### 13.18.1 device verification (2026-12-28)

Real ZTE phone (armeabi-v7a, Android user build), install `-r` preserving app data:

- **Before (old bundle):** `FATAL EXCEPTION: main` → `ExceptionInInitializerError` at
  `oqa.<init>` / `FirebaseInitProvider.onCreate` → `NullPointerException: pattern == null`
  at `Pattern.compile` / `ahp.<clinit>`; `evidence/before-logcat.txt`,
  `evidence/before-screen.png`.
- **After (this fix):** cold launch reaches `topResumedActivity =
  com.glassdoor.app/.presentation.ui.MainActivity`, process alive, **0 `FATAL EXCEPTION`,
  0 `ExceptionInInitializerError`, 0 `pattern == null`, 0 `Fatal signal`**;
  `evidence/after-logcat.txt`, `evidence/after-activity.txt`, `evidence/after-screen.png`.
  The launcher long-press **Morphe settings** shortcut opens
  `HostMorpheSettingsActivity` with no crash (`evidence/morphe-settings-ui.xml`,
  `evidence/morphe-settings-screen.png`).
- **Remaining honest limit:** `MainActivity`'s `setContentView`/UI construction is still
  in the PairIP VM-only program (the bridge body only does `super.onCreate` + splash), so
  the app main screen is the documented empty dark root view; the Morphe settings screen
  is usable, but job content does not render until the VM `setContentView` program is
  captured/recovered. This is the same residual recorded for 13.16.0 above, not a new
  regression.

## Independent 13.16.0 audit (2026-12-08)

Fresh apktool output is retained at `~/dev/work/audit/glassdoor/apktool`.

### Release priority: the empty UI is still the blocker

The current patch reaches a live activity but not a usable job-search app. New feature
work should not be described as device-useful until content is rendered and navigation,
sign-in and API calls work.

A new lead exists in 13.16.0: `MainActivity.smali:536-542` declares
`setContentView$015(Lvq0;I)V`, which calls the AppCompat implementation. However, the
restored `y(Bundle)` body at 2356-2379 still contains only `super.onCreate` and splash
setup. The missing layout id and the rest of the VM-side UI construction are not in that
body. Capture the original VM's `setContentView` argument and subsequent calls before
attempting a reconstruction; the bridge alone does not fix the blank screen.

### Additional telemetry patches

| Priority | Path | Exact safe seam | Boundary |
|---|---|---|---|
| P1 | **Glassdoor first-party event upload** | `com.glassdoor.analytics.internal.worker.UploadEventsWorker.f(Lx15;)Ljava/lang/Object;` schedules the upload coroutine. Return WorkManager success immediately using the existing `Lkhf;->a()Ljhf;` result, instead of executing `fej.l(...)`. | Suppresses upload while leaving ordinary job APIs and local history alone. If long-term local queue growth matters, separately stop event insertion after the UI is usable. |
| P1 | **RudderStack event pipeline** | `Low9;->b(Lf4m;)V` (`smali/ow9.smali:1204-1231`) is the central queue entry used by Rudder identify/track messages. Return void before its executor task is scheduled. `glassdoor-dataplane.rudderstack.com` is configured in `mo5.smali:13366`. | This drops event delivery without enumerating feature modules. Rudder source-config download may still occur; block it separately only if zero Rudder traffic is required. |
| P1 | **Datadog RUM/trace upload** | `com.datadog.android.core.UploadWorker.f()Lkhf;` performs all upload tasks and returns `Lkhf;->a()Ljhf;` on success. Return that same success object at method entry. | Do not rely on disabling `DdRumContentProvider`: its `onCreate` only records process importance and does not stop the RUM monitor. This patch targets the actual upload worker. |
| P2 | **Qualaroo surveys** | `smali_classes3/pck.smali:222-325` initializes Qualaroo with an API key and calls `Builder.init()`. Suppress this coroutine body's initialization path, preserving its `Unit` completion; also guard direct `showSurvey` calls if any remain. | Surveys are optional engagement UI, not job-search functionality. Do not touch Iterable/FCM push as part of this patch. |

Amplitude Experiment is present as a feature-flag service (`api.lab.amplitude.com`,
`flag.lab.amplitude.com`). Do not kill it merely because of its name: experiment
assignment may be needed for app behavior. Separate event analytics from feature flags
when the app is usable enough to A/B them.

Iterable is still the push/inbox provider. Keep its token registration and notification
routing; only evaluate its event analytics separately.

### Verification required

- Inspect the patched DEX to prove the three upload/queue methods return before any
  network or executor work and Qualaroo never initializes.
- After UI recovery, capture traffic during startup and ordinary use to verify no Rudder,
  Datadog, first-party analytics or Qualaroo requests while job search, login and push
  continue to work.
- Do not mark the overall app verified merely because it reaches `MainActivity`; require
  visible content, working navigation and successful authenticated API calls.

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Glassdoor 13.16.0

Fixture: `Glassdoor 13.16.0` (`com.glassdoor.app`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 69, 1 match: 1, 2+ matches: 1, renamed-name anchors: 19</summary>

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
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 4 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 69, 1 match: 1, 2+ matches: 1, renamed-name anchors: 19

</details>
