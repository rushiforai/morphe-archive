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

### Google sign-in and push through Morphe MicroG

Morphe re-signs the APK, so Google Play services rejects it. `GmsCore support` routes Google
sign-in and FCM push through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) 8.0 or newer
(`app.morphe.android.gms`). Version 7 and older were called MicroG-RE and used
`app.revanced.android.gms`; see [MicroG 8 migration](#microg-8-migration). The rewrite lives in
`shared/gms/` and is shared with Chess.com. The patch does this:

- rewrite `AndroidManifest.xml` attributes that hold `com.google.android.c2dm` (to
  `app.morphe.android.c2dm`) or one of the GMS permission names (from `com.google…` to
  `app.morphe…`);
- add `<meta-data>` entries `app.morphe.android.gms.SPOOFED_PACKAGE_NAME`
  (`com.imdb.mobile`), `app.morphe.android.gms.SPOOFED_PACKAGE_SIGNATURE` (IMDb's certificate
  SHA-1 `a773ecf7e3304a9482d4c3df40b12a49b7b2a002`) and
  `app.revanced.MICROG_PACKAGE_NAME` (`app.morphe.android.gms`), so Morphe MicroG answers Google
  with IMDb's original package and certificate;
- append `app.morphe.android.gms` to the manifest's `<queries>` so Android 11+ package
  visibility finds Morphe MicroG;
- replace matching Play services string constants in dex (`com.google`,
  `com.google.android.gms`, the GmsCore permission/action/authority lists and `content://`
  authority prefixes) with their `app.morphe` equivalents. On 9.3.8.109380300 this rewrote
  95 const-strings;
- make `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)I` return `0`
  (available). Its names are minified GMS internals, so it is matched structurally:
  `public static (Context, int)I` plus the unique invalid-signature log string;
- call `dev.hyzor.extension.imdb.GmsCoreCheck.check(Context)V` at the start of
  `IMDbApplication.onCreate()`. It shows one toast when an activity is in the foreground and Morphe
  MicroG is missing, and resets once MicroG is installed. It checks the package's certificate
  (SHA-256 `0b6c9515…43e7`), so a different package using the same name does not suppress the
  warning.

### MicroG 8 migration

MicroG-RE was renamed to Morphe MicroG in 8.0 (2026-12-25), with the package
`app.morphe.android.gms`
([issue #212](https://github.com/hyzor/hyzor-morphe-patches/issues/212)). Android installs it next
to version 7, and it copies the accounts from there on first use.

- **Only the new package is supported**, as in Morphe's own patches. The provider's name is written
  into the manifest and the dex strings, so one patched APK can't use both. Users must re-patch
  and install Morphe MicroG 8; an IMDb patched before this keeps using MicroG 7.
- **The signing certificate did not change** (SHA-256 `0b6c9515…43e7`), checked on the 8.0.0 APK.
- **Apart from the package prefix, the manifest is the same.** A diff of the vendor names in the
  7.6.2 and 8.0.0 manifests shows only two added services, so the `GmsCoreLists` still apply.
- **`app.revanced.MICROG_PACKAGE_NAME` keeps its old name.** MicroG 8 reads that entry
  (`LegacyMicroG.usesOldMicroG`) to see which apps still need version 7 before it offers to
  uninstall it. Don't rename it with the vendor prefix.

## What the patches change

| Patch | Group / default | Hook | Effect |
|---|---|---|---|
| Hide ads | Ads, on | Manifest provider `MobileAdsInitProvider`; `AmazonAdInitter.init()V`; `AmazonPublisherServiceCoordinator.updateThirdPartyAdsEligibility(Boolean)V`; `ConsumerIMDbAdsZukoDataService.displayAdsForApp(...)Flow`; `IMDbAdsDataService.videoPlayback(...)Flow` | Removes the GMA init provider; makes `init()` and the eligibility writer return at index 0 (APS and GMA never start, `thirdPartyAdsEligible` stays false); returns `FlowKt.emptyFlow()` from the consumer ads query; injects `const/16 p3, 0x0` so trailers are requested with `showPreroll = false`. |
| Block tracking | Privacy, on | `Comscore.notifyStart()V`; `BranchInjectable.initSessionWhenSafe(CoroutineScope, Continuation)Object`; `PinpointCoordinator.isActive()Z`; `PinpointCoordinator.getPinpointManager()PinpointManager`; `PinpointEventCoordinator.firstLaunch()V`; `PinpointCoordinator.reportSubscriptionMetrics()V`; `ClickStreamBufferImpl.add(ClickStreamInfo)V`; `ClickstreamTimer.start()V`; `InstallReferrerRetriever.retrieve()V` | `return-void` / `false` / `null` at index 0 for comScore, Pinpoint, clickstream and install-referrer; returns `Lkotlin/Unit;->INSTANCE` from the suspend Branch init. |
| Disable Braze | Privacy, **off** | `UserPrivacy.isBrazeAllowed()Z` | Returns `false`, taking the app's own Braze-disabled path. Also turns off Braze push, content cards and in-app messages. |
| Remove unneeded permissions | Privacy, on | `AndroidManifest.xml` `<uses-permission>` names | Removes `com.google.android.gms.permission.AD_ID` (and the `app.morphe.android.gms.permission.AD_ID` form GmsCore support renames it to when it runs first), `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `READ_PHONE_STATE` and `amazon.permission.COLLECT_METRICS`. Fails if none are present. |
| GmsCore support | App, on | `AndroidManifest.xml`; `replaceStrings` over all dex const-strings; `GooglePlayServicesAvailableFingerprint`; `IMDbApplication.onCreate()V` | Rewrites Play services manifest attributes and dex strings to Morphe MicroG, adds the spoofing metadata and `<queries>` package, makes the Play services check return `0`, and inserts the `GmsCoreCheck.check(this)` call. Folded in as `extensions/imdb.mpe` via an internal extension patch. |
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

On a build with *GmsCore support* and no Morphe MicroG, a one-time toast also appears ("Install Morphe
MicroG 8 to sign in to IMDb with Google and get notifications."). Its `hyzor_imdb_gmscore` preference
flag includes the MicroG package name, so a flag left by a build for MicroG-RE 7 does not hide it.
Home, Search and title pages all work logged out, so the ad and tracking checks need no account.

## Port notes

- Upstream supports 9.3.7.109370600. All 17 class/method anchors and the structural Play services
  check resolved unchanged on 9.3.8.109380300.
- IMDb ships one APK with both ARM ABIs and no x86 code, so `Compatibility` is `ApkFileType.APK`.
- The GMS rewrite moves 95 const-strings; the default set makes 71 of 91,190 classes mutable.
- The patched manifest keeps the `com.amazon.identity…` and `com.amazon.dcp…` permissions, which
  Amazon sign-in and DCP use.

## Known issues and limits

- **ARM only.** An x86_64 emulator needs an ARM-translation image and may still hit native-library
  limits.
- **Morphe MicroG 8 is required for Google sign-in and push.** Without it, or without a Google account
  added to it, neither works. IMDb-account sign-in works on the re-signed build (2026-12-21); Amazon
  sign-in may still refuse it, which is a login failure, not an account ban.
- **"No matching IMDb account found" after Google sign-in is IMDb's answer, not a patch failure.**
  `GoogleAuthTokenProvider` gets the Google token, then a `www.imdb.com` web page decides whether
  that Google account belongs to an IMDb account. Creating an Amazon account with the same email
  address doesn't link the two: on 2026-12-25 the next Google sign-in got a valid token and the same
  answer. The IMDb website gives the same answer in a browser, without the patched app. Sign in
  with Amazon instead.
- **No server-side change.** `Hide ads` only stops the client from requesting and showing ads.
- **Disable Braze turns off push**, content cards and in-app messages, so it is off by default.
- **`GmsCoreCheck` runs before `super.onCreate()`** in `IMDbApplication.onCreate()`. It only
  reads the application context and posts a toast; it is wrapped so it cannot break startup.

## Push registration on a re-signed build

Every public patch, including *GmsCore support*, depends on `spoofCertificateHeaderPatch`
([why](../architecture.md#signing-and-what-it-breaks)). Checked statically on 2026-12-24: the stock
SHA-1 is in the patched DEX. Whether the API key is restricted, and push delivery, were not tested.

## Verification

`tools/device_test.py` (2026-12-27, physical Pixel 9, Android 17, clean installs): the patched build passes. The stock
build fails the check for the removed permissions. That is the only patch the flow proves:

- The stock build showed no "Sponsored" banner on the part of Home that was checked, so a missing banner proves
  nothing there.
- The stock build showed "Like the IMDb app?" on one later start but not the next. The flow fails if the prompt
  appears, and otherwise lists it as not tested.

The rest is all on the `Pixel_9` emulator (Android 16, arm64 translation), Morphe Desktop 2.8.0, applied with
`--validate`. Readback of the patched DEX confirmed all 18 hooked methods.

- **Clean install, default set (2026-12-21):** no fatal exception. No "Sponsored" banner on Home,
  search or the Inception title page. `dumpsys package` showed none of the removed permissions. The
  log from launch through onboarding had no comScore, Branch, Pinpoint, ClickStream, install-referrer,
  Braze or Mobile Ads lines. Signing in with an IMDb account worked, with the same silent log.
- **Morphe MicroG 8 (2026-12-25):** installed over the MicroG-RE 7 build, and the IMDb session
  survived. With only MicroG-RE 7.6.2 installed, the first launch showed the toast and a relaunch did
  not. MicroG 8.0.0 copied the account from 7.6.2 and reported that no installed app uses the old one.
  **Sign in with Google** opened its account picker and got a token for IMDb's package and original
  certificate; IMDb then answered "No matching IMDb account found". IMDb creates new accounts only
  through Amazon, so a Google account without an older IMDb link gets no further.
- **Not exercised:** a completed Google sign-in, an Amazon sign-in, push delivery through MicroG,
  trailer playback past the title-page hero, *Disable Braze* on a device (applied and validated only),
  and *Hide rating prompt* end to end (the dialog's conditions were not reached).
