# atvTools

Package `dev.vodik7.atvtools`, supported target `2.0.0` build `66` (versionCode `66`, plain APK,
minSdk 26, all four ABIs).
Source: [`patches/src/main/kotlin/dev/hyzor/patches/atvtools/`](../../patches/src/main/kotlin/dev/hyzor/patches/atvtools/).

| Patch | Default | What it does |
|---|---|---|
| Unlock Premium | on | Seeds the billing helper's purchases `StateFlow` with a synthetic Play Billing purchase, finishes the `PremiumActivity` upsell before it renders, disables the two native anti-tamper checks in `liba.so`, and spoofs the stock signing cert in the `X-Android-Cert` request header. |
| Disable tracking | on | Pins the Firebase/Google Analytics flags off, removes the advertising-ID and install-attribution permissions, disables the Analytics/Sessions/DataTransport upload components and the AdMob init provider, no-ops Google UMP consent and the AdMob/Crashlytics entry points, hides the app-open and native ad slots, and leaves the local-network and device tools untouched. |

## How the app decides you are premium

Premium is a client-side Play Billing check. `App.onCreate` constructs the billing helper
(`LN8/e;` in build 66) with the product list
(`["coffee_1", "coffee_with_dessert", "fastfood_1"]`) and exposes it through a singleton. The
helper holds:

```text
f9167a  final List                 product ids
f9168b  final MutableStateFlow     backing purchases flow, initially empty
f9169c  final StateFlow            public purchases flow, asStateFlow(f9168b)
f9177m  final BillingClient        Play Billing connection, started by d(true, true)
```

`I8.C0370l.c()` is the premium predicate: it returns
`!((Collection) ((N8.e) C0384o1.d().f48314b).f9169c.getValue()).isEmpty()`. Every Compose
screen that gates a feature collects `f9169c` and shows locked/paywalled UI when the list is
empty; the billing helper's own listener (`N8.b`, `b.java`) writes Play Billing results into
`f9168b`, and the restore path (`I8.C0427z1`) reads `f9169c` to show the restore toast.

`S8.p` is the Pro-feature enum (generic, install, upload, mirror, record, multi_file,
customize, apps, permissions, remote, no_ads, …). A locked feature opens

```text
Dev.m -> Intent(PremiumActivity).putExtra("pro_feature", S8.p.name())
```

`PremiumActivity.onCreate(Bundle)` reads `"pro_feature"`, builds the upsell Compose screen, and
in `onResume()` calls `N8.e.i()` to refresh the purchases.

The Play Billing `Purchase` model is `H4.j`: its constructor parses a JSON string into
`JSONObject c`, keeps the raw JSON in `a`, and its `toString()` returns `"Purchase. Json: " + a`.
The `Unlock Premium` patch creates `H4.j("{}", "morphe")` and puts it in a singleton list.

## Tracking, ads and permissions in 2.0.0 build 66

Build 66 bundles no third-party analytics SDKs other than Google's Firebase/AdMob stack (no
AppsFlyer, Adjust, Amplitude, Sentry, Datadog, Firebase Messaging, or ironSource classes were
found in the decompiled tree). The HTTP calls to GitHub's debloat lists and to the TV server on
port 15020 are user-facing functionality.

- **Firebase Analytics / Crashlytics / Sessions / Installations / DataTransport** — all are
  auto-initialised by `FirebaseInitProvider` and `ComponentDiscoveryService`; the stock manifest
  sets none of the `firebase_*` / `google_analytics_*` disable flags. App code never calls
  `FirebaseAnalytics.logEvent` itself, so the automatic `first_open` / `session_start` / screen
  reporting and advertising-ID collection are the collection source. Crashlytics is called
  explicitly from two app paths: `LI8/l;.b(Ljava/lang/Exception;)V` (the UMP error path) and the
  native-ad load catch block in `C3.m.d`. Both use
  `FirebaseCrashlytics component is not present.` as the missing-component error literal.
- **Google UMP consent** — `com.google.android.gms.internal.consent_sdk.Y0.c(...)` is the
  `requestConsentInfoUpdate` / consent-form entry. It is called from the Compose startup
  coroutine (`U8.U` → `C0346f`) on every launch, and from the Settings ad-privacy row
  (`H1` → `C0366k`). The request is made even before any ad runs, and the consent form is the
  only consent surface in the stock flow.
- **AdMob** — `LI8/j;.invokeSuspend` is the app's initialisation coroutine: it builds the
  adapter list from `6D3A016B65DB4EDF76645932523C39CB` and calls
  `MobileAds.a(context, listener)`. `MainActivity.n()` loads the app-open ad
  `ca-app-pub-1323206818029944/1991905103` when the consent state is `Initialized`, and the
  Compose native-ad slot `LS8/k;.e(Composer, Composer, int)` loads
  `ca-app-pub-1323206818029944/7002676903` through `C3.m.d`. The manifest also declares
  `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`,
  `ACCESS_ADSERVICES_TOPICS`, the Play install-referrer permission, `MobileAdsInitProvider`,
  `AdActivity`, `AdService`, `OutOfContextTestingActivity`, `NotificationHandlerActivity`, and
  the `com.google.android.gms.ads.APPLICATION_ID` meta-data.

The app's premium predicate already skips the consent flow when a purchase exists, which is why
`Unlock Premium` alone made the stock flow look consent-free; with `Disable tracking` the
Firebase/AdMob surfaces are disabled independently of entitlement.

## What the patch changes

| Patch | Class / file | Method / site | Effect |
|---|---|---|---|
| Unlock Premium | `LN8/e;` (billing helper) | `<init>(Ldev/vodik7/atvtools/App;Ljava/util/List;)V` | After the constructor's three flow field stores, replaces the `StateFlow` field (`f9169c`) with `StateFlowKt.MutableStateFlow(Collections.singletonList(new H4.j("{}", "morphe")))`. |
| Unlock Premium | `H4/j;` | `toString()Ljava/lang/String;` | Only used to resolve the Purchase class descriptor; its `"Purchase. Json: "` literal is the fingerprint anchor. |
| Unlock Premium | `dev.vodik7.atvtools.PremiumActivity` | `onCreate(Bundle)` | Inserts `finish(); return-void` right after the superclass `onCreate`, so the upsell screen never draws. |
| Unlock Premium | `lib/.../liba.so` | native `certificateComparison` + `runtimeIntegrityCheck` | `DisableSignatureCheckPatch` patches the exact decision bytes in the present ABI libraries (see below). |
| Unlock Premium | Firebase Installations request builder (`Lp7/c;`, obfuscated) | `X-Android-Cert` header write | `SpoofCertificateHeaderPatch` inserts `const-string` with the stock signer's SHA-1 (`0C60FB639390B7F5CFABE85F9873CE943DB7948D`) before the `addRequestProperty` call. |
| Disable tracking | `AndroidManifest.xml` | `<application>` meta-data, permissions, components | Adds/pins 14 Firebase and Google Analytics keys off (`firebase_data_collection_default_enabled`, `firebase_analytics_collection_enabled`/`_deactivated`, `firebase_crashlytics_collection_enabled`, `firebase_sessions_enabled`, the Firebase Performance keys, the GA storage/ad-id keys and automatic screen reporting); removes the five ad/install-referrer permissions; disables `AppMeasurementReceiver`, `AppMeasurementService`, `AppMeasurementJobService`, `SessionLifecycleService`, `JobInfoSchedulerService`, `AlarmManagerSchedulerBroadcastReceiver`, and `MobileAdsInitProvider`. |
| Disable tracking | `com.google.android.gms.internal.consent_sdk.Y0` | `c(Activity, …)V` (listener params R8-mapped, not pinned) | `return-void` at index 0, so startup does not request consent info and no UMP form is opened; the consent state stays `Loading`. |
| Disable tracking | `LI8/j;` | `invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;` | Replaced with `sget-object Kotlin/Unit.INSTANCE; return-object`, so `MobileAds` is never initialised. |
| Disable tracking | `LI8/l;` | `b(Ljava/lang/Exception;)V` | `return-void` at index 0, leaving the app's Crashlytics non-fatal reporter inert. |
| Disable tracking | `dev.vodik7.atvtools.MainActivity` | `n()V` | `return-void` at index 0, so the app-open ad is never loaded. |
| Disable tracking | `LS8/k;` | `e(...)V` (argument shape pinned by verification, not by fingerprint) | `return-void` at index 0, hiding the Compose native-ad slot and its loader. |

The fake purchases flow is independent of the original backing flow: the constructor's
`f9168b` is left in place for Play Billing to update, while `f9169c` stays on the synthetic
singleton list, so later billing callbacks cannot clear the premium state. Play Billing still
tries to connect; nothing is purchased.

### Native signature checks in `liba.so` (build 66)

`liba.so` is heavily obfuscated (control-flow flattening and opaque arithmetic), so the patch
matches instruction bytes rather than symbols. Version code 66 is checked at patch time and an
unknown build fails loudly. `DisableSignatureCheckPatch` patches every listed ABI library that
is present in the APK:

| ABI | library | `certificateComparison` | `runtimeIntegrityCheck` |
|---|---|---|---|
| armeabi-v7a | `lib/armeabi-v7a/liba.so` | `451112` — `mov r0,r8; it eq; addeq r0,r2,#1; blx strcmp@plt` (`blx` replaced with `movs r0,#0; nop`) | `477504` — prologue `push {r4-r7,lr}; add r7,sp,#12; push.w {r8-r11}; sub sp,#0x16c`; first instruction replaced with `bx lr`; the function is the one that calls `std::chrono::steady_clock::now@plt` |
| arm64-v8a | `lib/arm64-v8a/liba.so` | `8437f4` — `cmp w25,#0; csinc x0,x20,x21,ne; bl strcmp@plt` (`bl` replaced with `mov w0,#0`) | `86e074` — prologue saving x19–x28/x29/x30 and `sub sp,#0x330`; first instruction replaced with `ret`; calls `steady_clock::now@plt` |
| x86_64 | `lib/x86_64/liba.so` | `8012fa` — `cmovne rdi,rbx; lea rsi,[rip+…]; call strcmp@plt` (`call` replaced with `xor eax,eax; nop`) | `8256d0` — entry `sub rsp,#0x1f8`; first byte replaced with `ret`; calls `steady_clock::now@plt` |

The patterns include the surrounding instructions/next instruction needed to match exactly once
in the build 66 library. `lib/x86/liba.so` is not listed (upstream targets arm32, arm64 and
x86_64 only) and is left untouched.

`SpoofCertificateHeaderPatch` uses the patcher's `packageMetadata.signingCertificates` map
(v3 first, then v2) to read the stock certificate without the manual v3 block parser upstream
needs on older patchers.

## First-run onboarding

Applies to 2.0.0 build 66 on a clean install (verified 2026-12-24, Pixel 9 emulator, Android
16 / API 36, patched build):

1. The app opens directly on `MainActivity` with the **What's New** sheet for 2.0.0 (the long
   release-notes list) and a **Close** button at the bottom right. There is no welcome wizard,
   consent dialog, sign-in or permission prompt.
2. Tap **Close** → the main screen *Devices on this network* with the **Android TV** / **All** /
   **Saved** filter chips, the "No devices found" card and **Add device** at the bottom right.
   No premium banner or *Get premium* card is shown.
3. The top-right three-dot menu lists **Help**, **Changelog**, **Premium** and **About**. Tap
   **Premium** on the patched build: `PremiumActivity` finishes immediately and the app returns
   straight to the main screen instead of drawing the purchase sheet. Tapping **Premium** on the
   stock build shows the "atvTools Pro — Unlock every feature" screen.

With `Disable tracking` enabled, no Google UMP consent dialog appears at any point and the
Settings ad-privacy row triggers no request or dialog. The **What's New** sheet, **Close**,
main-screen chips and three-dot menu are unchanged.

Nothing in this flow needs a connected Android TV device or an account.

## Port notes

This is a port of the atvTools patches in
[hxreborn/morphe-patches](https://github.com/hxreborn/morphe-patches)
(`app.morphe.patches.atvtools.misc`, GPL-3.0-only), which supports 1.3.2 (build 49) and 2.0.0
(build 53). The Java-side fingerprints resolved unchanged for build 66; the class names are
R8-renamed again (`N8.e` and `H4.j` here), which is why they anchor on constructor
shape/strings and the `toString()` literal. The native patterns were re-resolved against build
66's `liba.so` for all three supported ABIs; the old build 53 bytes do not match. The
repository adds the shared signature/native-check helpers from the same upstream bundle
(`SpoofCertificateHeaderPatch`, `NativeCheck`) in local packages.

Upstream declares `ApkFileType.XAPK_REQUIRED`; the tested build 66 artifact is a plain universal
APK, so `Constants` declares `ApkFileType.APK`. All four ABIs are in the APK; only
arm32/arm64/x86_64 have targets. The project keeps one supported version per app, so only build
66 is listed in `targetsByVersionCode`.

`Disable tracking` is new work for this bundle, modeled on the repository's other "Disable
tracking" patches (manifest flags, permission removal, component disables, no-op entry points).
In build 66 the R8-renamed app classes are `LI8/j;` (MobileAds init), `LI8/l;` (Crashlytics
reporter) and `S8/k` (native-ad slot); the fingerprints for those anchor on string literals or
the exact argument shape, while `Y0.c` is the consent SDK's internal entry with its obfuscated
parameter types deliberately unpinned. The tracking hooks match exactly once under `--validate`.

## Known issues and limits

- **x86 ABI:** `lib/x86/liba.so` stays stock. An x86-only device would keep the app's native
  signature check; arm64-v8a, armeabi-v7a and x86_64 are patched.
- **Native byte patterns are build-specific:** building another 2.0.0 APK fails the patch with
  `expected 1 match, found 0`; re-resolve the three ABI tables against the new `liba.so`.
- **Client-side only:** the fake purchase is a local `StateFlow` entry; atvTools's server and
  anything it checks server-side are untouched. Play Billing still initialises and may log
  connection errors when Play is unavailable.
- **`X-Android-Cert`:** the patch only rewrites header writes matched by the `X-Android-Cert`
  literal plus an `addRequestProperty`/`setRequestProperty` call. A future SDK or app change
  that computes the header another way needs a new fingerprint.
- **`PremiumActivity`:** it always finishes immediately, so there is no in-app purchase or
  restore UI; the fake purchase makes the restore path report success (`restore_success`).
- **Tracking-only build and the native check:** `Disable tracking` alone changes the APK
  signature without disabling `liba.so`'s integrity check, so a re-signed tracking-only build
  is killed by the app's native anti-tamper check (SIGABRT) on launch. Keep `Unlock Premium`
  (which carries `DisableSignatureCheckPatch`) in the applied set; the default patch set
  includes both.
- **Firebase SDKs still initialise idle:** `FirebaseInitProvider` stays enabled (as on nzb360,
  removing it risks `FirebaseApp` lookups throwing), so Crashlytics/Sessions/Analytics log
  their initialisation lines; the collection gates are off via the manifest (`App measurement
  deactivated via the manifest`, `Sessions SDK disabled through data collection`, Crashlytics
  `automatic data collection DISABLED by firebase_crashlytics_collection_enabled manifest
  flag`). The consent state stays `Loading` and the ad surfaces are hidden, so no AdMob
  initialisation or ad request runs. `AdService`/`AdActivity` and the ads meta-data remain
  dormant in the manifest.
- **Consent state / ad-privacy row:** with `Y0.c` a no-op there is no consent form and no
  network request; the Settings ad-privacy action is therefore inert.
- **Local HTTP calls:** the GitHub debloat-list fetches and port 15020 TV-server requests are
  the app's own features and are left untouched.
- **Static-only tracking coverage:** the tracking-only APK could not be launched on the
  emulator because of the native signature check above; its bytecode and manifest were verified
  statically, and runtime behaviour was verified with the default set (`Unlock Premium` +
  `Disable tracking`).

## Verification

Build: `patches-1.24.1.mpp` (2026-12-24), Morphe Desktop CLI 2.8.0, applied with `--validate`
(default set: `Unlock Premium` + `Disable tracking`) to the stock 2.0.0 build 66 APK
(`atvTools_v2.0.0_66.apk`, 47 MB): both applied cleanly, 9 of 24,800 classes made mutable,
signed with the project key (`07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`).
The tracking-only application (`--exclusive -e "Disable tracking"`) also applied cleanly with
5 of 24,800 classes mutable, but is not device-runnable without the native anti-tamper patch
(see Known issues); its APK/manifest were checked statically in
`.tmp/atvTools/2.0.0_66/harness/`.

- `python3 tools/verify_fingerprints.py` resolves all eight method anchors (three premium, five
  tracking) and eight string anchors on the stock APK.
- Patched APK readback (`out/atvtools-2.0.0-patched.apk` and the tracking-only APK):
  `LN8/e;<init>` starts with the synthetic `H4/j("{}", "morphe")` singleton `MutableStateFlow`
  stored into `f9169c`; `PremiumActivity.onCreate` is `super.onCreate; finish; return-void`;
  the Firebase Installations header write is preceded by
  `const-string "0C60FB639390B7F5CFABE85F9873CE943DB7948D"`. The five tracking classes start
  with `return-void` (or `sget-object Kotlin/Unit.INSTANCE; return-object` for
  `LI8/j;.invokeSuspend`), and the patched manifest has the 14 Firebase/GA keys set off, the
  five ad/install-referrer permissions removed, and the seven upload/AdMob components marked
  `enabled=false`.
- Patched `liba.so` checks: all six patterns (three ABIs × certificate/runtime) are absent and
  their replacements present; `lib/x86/liba.so` is byte-identical to stock.
- Device: Pixel 9 emulator (`sdk_gphone64_x86_64`, Android 16 / API 36, google_apis_playstore
  image), in-place update to the combined patched APK (2026-12-24, x86_64 ABI):
  - cold start lands on `MainActivity` with no fatal exception; `dumpsys package
    dev.vodik7.atvtools` shows no `AD_ID`, `ACCESS_ADSERVICES_*` or install-referrer permission;
  - `logcat` shows `FA: App measurement deactivated via the manifest`,
    `Analytics storage consent denied; will not get app instance id`,
    `FirebaseSessions: Sessions SDK disabled through data collection. Events will not be sent.`,
    and (with `log.tag.FirebaseCrashlytics VERBOSE`) `Crashlytics automatic data collection
    DISABLED by firebase_crashlytics_collection_enabled manifest flag`; there are no
    `UserMessagingPlatform`, `MobileAds`, `AdService` or `com.google.android.gms.ads` request
    lines and no consent dialog;
  - Settings opens and scrolls; the three-dot **Premium** entry still finishes `PremiumActivity`
    and returns to `MainActivity` (screenshots in `.tmp/atvTools/2.0.0_66/screenshots/`,
    including `03-combined-main.png`);
  - the process stays alive with the patched x86_64 `liba.so`; no certificate/runtime kill or
    Java `FATAL EXCEPTION` in `logcat`.
- Not exercised: a connected Android TV/Fire TV device and opening a Pro tool (*Apps control*,
  *Screen mirror*, *Permissions*, …) end-to-end, the restore toast, opening the Settings
  ad-privacy action (it is a no-op by design), a fresh-install first-run with the tracking
  patch (the combined build was installed over the previously patched build), the tracking-only
  runtime (blocked by the native anti-tamper check), and the arm32/arm64 native paths on real
  hardware (those two ABI patches are verified statically from the rebuilt APK's `liba.so`
  bytes).
