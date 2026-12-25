# IMDb

*IMDb — Movies & TV Shows ratings. Package `com.imdb.mobile`, target **9.3.8.109380300**
(versionCode 109380300, minSdk 30, Android 11+), the APKMirror APK (`arm64-v8a` and
`armeabi-v7a`, nodpi). Sources under `patches/.../imdb/`, extension under `extensions/imdb/`.
Ported from [JoFSlash/morphe-patches](https://github.com/JoFSlash/morphe-patches) (GPLv3,
upstream target 9.3.7.109370600), re-resolved for 9.3.8.109380300.*

IMDb is free and has no paid ad-removal tier (IMDbPro is a separate app), so the patches do not
unlock any paid feature; they only remove ads and stop third-party tracking. Browsing, search
and title pages need no account.

## How the app decides ads, tracking and sign-in

IMDb keeps its own class and method names (`com.imdb.*`) in 9.3.8.109380300; only some library
internals and lambdas are R8-renamed. All app-owned anchors below are therefore pinned by class
and method name and fail loudly when a future build renames one.

### Ads

- **Ad-network init** — `AmazonAdInitter.init()` sets `initialized = true` and calls
  `initializeAmazonPublisherService()`, which calls
  `AmazonPublisherServiceCoordinator.setupAmazonPublishingService(context)`. That method starts
  Amazon Publisher Services via `AdRegistration.getInstance(...)` and schedules Google Mobile Ads'
  `MobileAds.initialize`. `AmazonAdInitter.init()` is called from
  `ConsumerSpecificApplicationInitializer.doNowOnThisThread`.
- **Third-party eligibility gate** — `AmazonPublisherServiceCoordinator` holds a boolean
  `thirdPartyAdsEligible` (default `false`). The only writer is
  `updateThirdPartyAdsEligibility(Boolean)`, fed by the server's GraphQL
  `ThirdPartyAdsEligibilityQuery`. When it is false, `getGoogleAdFlow(...)` takes the app's own
  "Third party ads are not currently active" branch and returns `null`; `MultiSourceAdRequest`
  already skips null flows, so no ad view is built. This is the stock app's own server-disabled
  path.
- **IMDb's own ads** — the "Sponsored" banners on the home screen, title pages, search and the
  vertical video feed come from the GraphQL `DisplayAdsForApp` query, not from the ad networks.
  `ConsumerIMDbAdsZukoDataService.displayAdsForApp(...)` runs it. The IMDbPro implementation
  (`ProIMDbAdsZukoDataService`) returns `FlowKt.emptyFlow()` on 9.3.8.109380300, which every page
  already handles as "no ads"; the hook uses that same empty flow.
- **Video ads before trailers** — `IMDbAdsDataService.videoPlayback(String, AdParametersApp,
  boolean showPreroll, boolean includeCaptions, boolean includeRelatedNames)` forwards the
  request to the ads data service; `showPreroll` is the third argument overall, i.e. the first
  boolean argument.
- **Google Mobile Ads process start** — `com.google.android.gms.ads.MobileAdsInitProvider` is a
  manifest content provider that initialises GMA at every process start. `Hide ads` removes the
  provider from `AndroidManifest.xml`.

### Tracking

- **comScore** — `Comscore.notifyStart()V` builds a `PublisherConfiguration` and calls
  `Analytics.start(context)` (skipping Fire OS devices first).
- **Branch** — `BranchInjectable.initSessionWhenSafe(CoroutineScope, Continuation)` is the
  suspend entry that starts the Branch session. Returning `Unit` finishes the coroutine before
  any Branch session starts.
- **AWS Pinpoint** — `PinpointCoordinator.isActive()` returns
  `!featureRolloutsManager.isPinpointDisabled()`. The constructor coroutine only calls
  `awsMobileClient.get()` (building `AWSMobileClient` → `PinpointManager`) and
  `updatePinpointUserId` when it is true, and the public Pinpoint methods
  (`enableDefaultTopicSubscriptions`, `recordEvent`, `setAttribute`,
  `handleUserDataChange`, …) are behind the same guard. `getPinpointManager()` lazily returns
  the manager and is called by `getDeviceToken()` and `getEndpointId()`, which do not check
  `isActive()`; every internal caller already null-checks the result. `PinpointEventCoordinator.
  firstLaunch()` sends the first-launch event, and `PinpointCoordinator.
  reportSubscriptionMetrics()` records subscription metrics through Amazon Pmet independently
  of the Pinpoint SDK. Push notifications go through Braze over FCM and are separate.
- **Amazon clickstream** — `ClickStreamBufferImpl.add(ClickStreamInfo)V` appends every page view
  and event to an in-memory list; `ClickstreamTimer.start()V` schedules a periodic timer
  (`10000 ms` initial, `60000 ms` period) that dispatches the buffer.
- **Play install referrer** — `InstallReferrerRetriever.retrieve()V` connects to the Play
  install-referrer service once and sends the referrer to the clickstream.

### Braze (push, content cards, in-app messages)

`BrazeCoordinator.applyBrazeEligibility()` starts Braze when
`UserPrivacy.isBrazeAllowed()` (`isAdult() && isVendorAllowed(GDPR_VENDOR_BRAZE)`) is true, and
otherwise runs the app's own `disableBraze()` path: the SDK is disabled and Braze is marked not
eligible. Because disabling Braze also turns off Braze push notifications (and with *Block
tracking* on, IMDb then sends no push notifications at all), the patch is off by default.

### Google sign-in and push through MicroG-RE

Morphe re-signs the APK, so Google Play services rejects it. `GmsCore support` routes Google
sign-in and FCM push through [MicroG-RE](https://github.com/WSTxda/MicroG-RE)
(`app.revanced.android.gms`), the GmsCore build Morphe and ReVanced use:

- rewrite `AndroidManifest.xml` attributes that hold `com.google.android.c2dm` (to
  `app.revanced.android.c2dm`) or one of the GMS permission names (from `com.google…` to
  `app.revanced…`);
- add `<meta-data>` entries `app.revanced.android.gms.SPOOFED_PACKAGE_NAME`
  (`com.imdb.mobile`), `app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE` (IMDb's certificate
  SHA-1 `a773ecf7e3304a9482d4c3df40b12a49b7b2a002`) and
  `app.revanced.MICROG_PACKAGE_NAME` (`app.revanced.android.gms`), so MicroG-RE answers Google
  with IMDb's original package and certificate;
- append `app.revanced.android.gms` to the manifest's `<queries>` so Android 11+ package
  visibility finds MicroG-RE;
- replace matching Play services string constants in dex (`com.google`,
  `com.google.android.gms`, the GmsCore permission/action/authority lists and `content://`
  authority prefixes) with their `app.revanced` equivalents. On 9.3.8.109380300 this rewrote
  95 const-strings;
- make `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)I` return `0`
  (available) — this method is matched structurally because its class/method names are
  minified GMS internals: `public static (Context, int)I` plus the unique resource-missing log
  string;
- call `dev.hyzor.extension.imdb.GmsCoreCheck.check(Context)V` at the start of
  `IMDbApplication.onCreate()`, which warns once with a toast as soon as an activity is in the
  foreground and genuine MicroG-RE is not installed, and resets the warning flag when it is
  installed again. The check verifies the installed `app.revanced.android.gms` package is
  signed with MicroG-RE's certificate (SHA-256 `0b6c9515…43e7`), so a different package using
  the same name does not suppress the warning. Background starts do not consume the warning.

## What the patches change

| Patch | Group / default | Hook | Effect |
|---|---|---|---|
| Hide ads | Ads, on | Manifest provider `MobileAdsInitProvider`; `AmazonAdInitter.init()V`; `AmazonPublisherServiceCoordinator.updateThirdPartyAdsEligibility(Boolean)V`; `ConsumerIMDbAdsZukoDataService.displayAdsForApp(...)Flow`; `IMDbAdsDataService.videoPlayback(...)Flow` | Removes the GMA init provider; makes `init()` and the eligibility writer return at index 0 (APS and GMA never start, `thirdPartyAdsEligible` stays false); returns `FlowKt.emptyFlow()` from the consumer ads query; injects `const/16 p3, 0x0` so trailers are requested with `showPreroll = false`. |
| Block tracking | Privacy, on | `Comscore.notifyStart()V`; `BranchInjectable.initSessionWhenSafe(CoroutineScope, Continuation)Object`; `PinpointCoordinator.isActive()Z`; `PinpointCoordinator.getPinpointManager()PinpointManager`; `PinpointEventCoordinator.firstLaunch()V`; `PinpointCoordinator.reportSubscriptionMetrics()V`; `ClickStreamBufferImpl.add(ClickStreamInfo)V`; `ClickstreamTimer.start()V`; `InstallReferrerRetriever.retrieve()V` | `return-void` / `false` / `null` at index 0 for comScore, Pinpoint, clickstream and install-referrer; returns `Lkotlin/Unit;->INSTANCE` from the suspend Branch init. |
| Disable Braze | Privacy, **off** | `UserPrivacy.isBrazeAllowed()Z` | Returns `false`, taking the app's own Braze-disabled path. Also turns off Braze push, content cards and in-app messages. |
| Remove unneeded permissions | Privacy, on | `AndroidManifest.xml` `<uses-permission>` names | Removes `com.google.android.gms.permission.AD_ID` (and the `app.revanced.android.gms.permission.AD_ID` form GmsCore support renames it to when it runs first), `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `READ_PHONE_STATE` and `amazon.permission.COLLECT_METRICS`. Fails if none are present. |
| GmsCore support | App, on | `AndroidManifest.xml`; `replaceStrings` over all dex const-strings; `GooglePlayServicesAvailableFingerprint`; `IMDbApplication.onCreate()V` | Rewrites Play services manifest attributes and dex strings to MicroG-RE, adds the spoofing metadata and `<queries>` package, makes the Play services check return `0`, and inserts the `GmsCoreCheck.check(this)` call. Folded in as `extensions/imdb.mpe` via an internal extension patch. |
| Hide rating prompt | App, on | `RateAppDialog.shouldAlwaysShow()Z`; `RateAppDialog.wantToShow()Z` | Both return `false`, so `show()` takes its own "not now" branch (`onDismissed.invoke()`) and the remaining startup dialogs still run. |

## First-run onboarding

Applies to 9.3.8.109380300, recorded 2026-12-21 on a clean install on the `Pixel_9` emulator
(Android 16, API 36, `sdk_gphone64_x86_64` with arm64 translation):

1. The app opens on the **Welcome to IMDb** screen. On a clean install a bottom sheet titled
   **Select your preferences** sits over it with **Accept**, **Decline** and **Customize**:
   tap **Decline** at `[42,2046][1038,2172]` (1080×2400). Accepting is not needed for browsing.
2. The welcome screen shows "Sign in for the most personalized experience" with three feature
   rows and a **CONTINUE** button at `[168,1796][912,1943]`; tap **CONTINUE**.
3. The sign-in sheet opens with **Create an account**, **Sign in to an existing account** and
   **Not now** at `[146,1475][934,1617]`; tap **Not now**.
4. A notification opt-in card ("Never miss what's next" / "TURN ON NOTIFICATIONS" / "NOT NOW")
   appears; tap **NOT NOW** at `[42,1815][1038,1962]`.
5. The app lands on the **Home** screen ("Good evening", the yellow IMDb logo, the search bar,
   the hero trailer, "Best Of 2026" and "Featured today", with Home / Search / Profile at the
   bottom). No sign-in is required.

The **GmsCore support** toast ("Install MicroG-RE to sign in to IMDb with Google and get
notifications.") appears when the first activity comes to the foreground and MicroG-RE is not
installed. Its `hyzor_imdb_gmscore` preference remembers it was shown; a relaunch stays quiet
until MicroG-RE appears and disappears again, and a background start does not consume the
warning. A direct `HomeActivity` launch works once onboarding is complete,
but the clean-install flow above is the only route through the first-run prompts. There is no
account shortcut needed for the ad/tracking checks: all three (Home, Search, title page) work
logged out.

## Port notes

- **Upstream vs this target:** JoFSlash/morphe-patches supports IMDb 9.3.7.109370600. The
  APKMirror APK for 9.3.8.109380300 (`com.imdb.mobile_9.3.8.109380300-109380300_minAPI30(
  arm64-v8a,armeabi-v7a)(nodpi)_apkmirror.com.apk`) still carries every class and method the
  upstream 9.3.7 patches name, with the same descriptors: all 17 class/method anchors plus
  the structurally matched Play services check resolve, and `--validate` reports each
  fingerprint matched exactly once. The Play services
  check is still a public static `(Context, int)I` containing the same resource-missing log
  string.
- **Packaging:** IMDb ships one APK (not APKM/APKBundle) with both ARM ABIs and no x86/x86_64
  native code; `Compatibility` is `ApkFileType.APK` with `minSdk = 30` and versionCode
  `109380300`. The `versionName` is `9.3.8.109380300`.
- **Extension move:** the Java extension package is now `dev.hyzor.extension.imdb` (descriptor
  `Ldev/hyzor/extension/imdb/GmsCoreCheck;`), its preference file is `hyzor_imdb_gmscore`, and
  its failure catch logs with `Log.w` instead of being silent. Its build produces the same
  generated `R` and `org.intellij.lang.annotations` classes as the other extensions.
- **GMS string replacement:** the GmsCore support patch replaces 95 const-strings on this
  target. The default patch set made 70 of 91,190 classes mutable (71 with *Disable Braze*
  included), 0.08%, and only the classes holding a matching literal plus the hooked app
  classes are rewritten.
- **Permissions after patching:** `dumpsys package`/`aapt2` on the patched APK shows
  `app.revanced.android.c2dm.permission.RECEIVE` replacing the Google C2DM permission, no
  `AD_ID` (either package), no `ACCESS_ADSERVICES_*`, no install-referrer permission, no
  `READ_PHONE_STATE` and no `amazon.permission.COLLECT_METRICS`; the manifest keeps the
  `com.amazon.identity…` and `com.amazon.dcp…` permissions used by Amazon sign-in and DCP.
- **No premium hook:** IMDb is free; there is no license gate to patch. IMDbPro is a separate
  app and is not covered.

## Known issues and limits

- **ARM only.** The APK carries only `arm64-v8a` and `armeabi-v7a` native libraries
  (including comScore, Amazon weblab, Pryon, Crashlytics NDK). It runs on ARM phones; an x86_64
  emulator needs an ARM-translation image and may still hit native-library limits.
- **MicroG-RE is required for Google sign-in and push.** Without `app.revanced.android.gms`
  installed and a Google account added to it, the app shows the one-time missing-MicroG toast
  and Google sign-in/push do not work. Browsing, search and title pages work logged out.
  Signing in with IMDb credentials works on the re-signed build (verified 2026-12-21);
  Amazon sign-in may still refuse a re-signed build, and such a refusal is a login failure,
  not an account ban.
- **No server-side change.** `Hide ads` stops the client from requesting/rendering ads; it does
  not change anything on IMDb's servers. IMDb's own ad-free tier does not exist.
- **MicroG-RE is matched by package name when patched.** The redirects and manifest queries
  target `app.revanced.android.gms`, the standard Morphe/ReVanced convention; the startup
  warning checks that package's signer (SHA-256 `0b6c9515…43e7`), and only the official
  MicroG-RE release should be installed under that name.
- **Disable Braze turns off push** (and content cards/in-app messages). It is off by default for
  that reason.
- **GooglePlayServicesAvailableFingerprint is structural.** If a future GMS update changes the
  log string or the method shape, the patch fails validation instead of matching the wrong
  method; re-resolve it against the new APK.
- **`GmsCoreCheck` runs before `super.onCreate()`** in `IMDbApplication.onCreate()`. It only
  reads the application context and posts a toast; it is wrapped so it cannot break startup.

## Push registration on a re-signed build

The shared `spoofCertificateHeaderPatch` sends the stock certificate's SHA-1 in
`X-Android-Cert`, so re-signing alone should not make Firebase refuse the push registration
([why](../architecture.md#signing-and-what-it-breaks)). Here, every public patch depends on it,
including *GmsCore support*. Checked statically on 9.3.8.109380300 (2026-12-24): the default
patch set applies with `--validate` and the stock SHA-1 is in the patched DEX. Whether this
app's API key is restricted, and push delivery itself, were not tested.

## Verification

- **Build:** JDK 21 (`/usr/lib/jvm/java-21-temurin`), Gradle wrapper 9.9.4, Android SDK at
  `~/Android/Sdk`, `:patches:buildAndroid` (plugin `software.morphe.patches` 2.3.1, Morphe
  Patcher 2.9.0, smali `a68ae1212f`); `checkAndroidApi` passes. The extension module
  `:extensions:imdb` builds `extensions/imdb.mpe`.
- **Static:** `python3 tools/verify_fingerprints.py` on the stock APK: all 17 class/method
  anchors OK plus the GMS log-string anchor. `morphe patch` (Morphe Desktop v2.8.0) applied the
  default set (`Hide ads`, `Block tracking`, `Remove unneeded permissions`, `GmsCore support`,
  `Hide rating prompt`) with `--exclusive --validate`: result JSON `success: true`, log
  `Skipping disabled: Disable Braze (default)`, `Moved 95 Play services strings to MicroG-RE`,
  `Changed 70 of 91190 classes to mutable`. A separate all-six apply (including `Disable Braze`)
  also passed `--validate` and changed 71 classes; its artifacts are
  `out/imdb-9.3.8.109380300-patched-all.apk` and `out/apply-9.3.8.109380300-all.*`. Signer:
  `CN=Morphe`, certificate SHA-256
  `07c15a6321fd80eafe963933d590453d83ef28f64a7cb9cde65c421831ecc21a`.
- **Device:** emulator `Pixel_9` (`sdk_gphone64_x86_64`, Android 16 / API 36, arm64-v8a
  translation in `ro.product.cpu.abilist`), clean install of
  `.tmp/imdb/9.3.8.109380300/out/imdb-9.3.8.109380300-patched.apk` (2026-12-21). Cold start
  without a fatal exception; onboarding walked as recorded above; the MicroG-RE missing toast
  appeared on first launch (`08-microg-toast.png`, later changed to defer to foreground
  presentation in review) and did not appear on a relaunch
  (`09-relaunch-no-toast.png`); Home (`05-home-after-notifications.png`) showed no
  "Sponsored" banner; search for "Inception" returned the expected results
  (`06-search.png`); the Inception title page opened logged out (`07-title-page.png`) with no
  sponsored slot. `adb shell dumpsys package com.imdb.mobile` showed versionName
  `9.3.8.109380300`, the rewritten `app.revanced.android.c2dm.permission.RECEIVE` permission,
  `queriesPackages` containing `app.revanced.android.gms`, and none of `AD_ID`,
  `ACCESS_ADSERVICES_*`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `READ_PHONE_STATE` or
  `amazon.permission.COLLECT_METRICS`. The full logcat from launch through onboarding
  (`harness/logcat-onboarding.txt`, `logcat-final.txt`) has zero comScore, Branch, Pinpoint,
  ClickStream, install-referrer, Braze or Mobile Ads lines and no fatal exception/ANR.
  Screenshots are in `.tmp/imdb/9.3.8.109380300/screenshots/`. The emulator and the patched
  app were left running and installed.
- **Signed-in check (2026-12-21):** signed in with an **IMDb account** through the patched
  build. The Profile screen showed the signed-in account (Ratings, Watchlist and Watch
  history) and the signed-in Home feed loaded (`10-signed-in.png`, `11-signed-in-home.png`).
  Still zero fatal exceptions and zero comScore/Branch/Pinpoint/clickstream/install-referrer/
  Braze/Mobile Ads lines in `harness/logcat-signed-in.txt`.
- **Google sign-in via MicroG-RE (2026-12-21):** installed MicroG-RE 7.6.2 universal
  (`microg-7.6.2.apk`, signature SHA-256 `0b6c9515…43e7`, package
  `app.revanced.android.gms`) on the emulator. Tapping **Sign in with Google** in IMDb reached
  the MicroG account picker and `AskPermissionActivity` and returned to IMDb through
  `app.revanced.android.gms` without errors (`harness/logcat-google-signin.txt`). The test
  Google account has no IMDb account attached, so the flow stopped before a signed-in IMDb
  profile; an IMDb account backed by Google was not completed. The extension also checks the
  provider's signing certificate now, so a same-named package with another signer is treated
  as missing.
- **Patched output:** `.tmp/imdb/9.3.8.109380300/out/imdb-9.3.8.109380300-patched.apk` and
  `apply-9.3.8.109380300.json`; manifest checked with `apkanalyzer` (permissions removed,
  MicroG metadata/queries added, `MobileAdsInitProvider` gone); `dexdump` of the rebuilt dex
  confirms the injected prologues in all 18 hooked methods and the extension classes in
  `classes13.dex`.
- **Not exercised:** a completed Google-sign-in IMDb profile (MicroG-RE 7.6.2 handled the
  account picker and permission prompt and returned to IMDb, but the test Google account has
  no IMDb account), an Amazon-account sign-in, push-notification delivery through
  MicroG-RE/FCM, trailer playback past the title-page hero, *Disable Braze* on-device (applied
  and validated statically only; off by default), and *Hide rating prompt* end to end (the
  dialog's scheduling conditions were not reached in the short session; both predicates are
  no-oped in the patched dex).
