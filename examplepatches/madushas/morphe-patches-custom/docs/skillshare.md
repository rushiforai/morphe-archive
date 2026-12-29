# Skillshare patches

**App:** Skillshare (`com.skillshare.Skillshare`) · **targets 5.5.0**
(versionCode 7711, minSdk 23, targetSdk 36) alongside 5.4.81 (7706, minSdk 21) · single signed
APK (signer `CN=fuze.cc`, SHA-256 `da279592…b83aaf4`).

Auth is **Auth0 OIDC** (WebAuthProvider + CredentialsManager) with a legacy cookie session;
there is **no PairIP** and **no ad SDK**. Full static recon lives in
`docs/phase2-analysis.md`; the failures and fixes behind it are in
`docs/phase2-devlog.md`.

## Patches

| Patch | Default | What it does |
|---|---|---|
| **Unlock premium (client-side)** | ✅ | Forces `AppUser.isMember()` → true and `VideoMetadata.isLocked()` → false, so the paywall CTAs, premium badges and locked-lesson chrome are gone and every lesson row is playable/downloadable in the UI. |
| **Remove ads** | ✅ | Force-disables any ad-SDK auto-init provider and strips the advertising-ID / ad-services permissions. The build ships no ad SDK, so this is the defensive pass. |
| **Disable trackers** | ✅ | No-ops Sentry's init when present, Singular's init, the app-owned event sink and Crashlytics user/membership keys. Skillshare 5.5.0 removed the Sentry SDK, so that anchor is optional and skipped there. Firebase push/install-ID are kept. **Firebase Crashlytics collection and legacy Google Analytics remain active; see the 2026-12-08 audit below.** |
| **Disable Blueshift engagement SDK** | ⛔ | No-ops Blueshift's SDK init and app-open event. Off by default — Blueshift also drives rich push and the in-app inbox. |

## Entitlement model — what is client-side and what is not

Three surfaces that are usually conflated, kept apart in this app:

1. **Local membership flag** — `AppUser.isMember()Z` returns `subscription != null`.
   16 call sites, all paywall/checkout/lesson/list/settings chrome
   (`LessonsPresenter`, `CourseDetailsPresenter`, `CourseDetailsActivity.setupPremiumCta`,
   `DownloadsActivity`, `ProjectsFragment`, `SettingsPresenter`, `SplashActivity`, …).
   It also decides the lesson-tap branch: `!isLocked()` → play, `else !isMember()` →
   checkout, `else` → play. So forcing it true makes **every** lesson take the play branch.
2. **Per-lesson lock flag** — `VideoMetadata.isLocked()Z` returns `videoHashedID == null`.
   The API omits `video_hashed_id` for lessons the account may not watch, so this flag is
   **derived server-side**, not computed locally.
3. **The media itself** — playback is `GET /sessions/{session_id}/stream`, which returns
   the HLS/DASH `type`/`url` pairs parsed by `GetVideo$getRemote$1`; downloads are
   `GET /sessions/{video_id}/download` via the system DownloadManager. Both are requested
   from the app's authenticated backend (Auth0 interceptor).

The decisive detail: **`session_id` is `VideoMetadata.id` — a plain integer that is present
for locked lessons too**. Only `video_hashed_id` is withheld. So after the patch the client
*will* request a premium lesson's stream; whether the backend serves it is a server
decision. The Cloudflare variant (`videoHashedIDCf`) is stored in Room but never used to
build a URL, so there is no local signing to exploit.

**Honest classification:** this patch removes the paywall UI and the client-side refusal.
It does **not** grant access to premium media. The patch description says so; a profile
with no subscription should still expect premium lessons to fail to play.

## Telemetry inventory (verified)

| SDK | Size | Init anchor | Fate |
|---|---|---|---|
| **Sentry** | 934 classes (5.4.81; removed in 5.5.0) | `SentryAndroid.b(Context, AndroidLogger, OptionsConfiguration)V` from `Skillshare.onCreate()` | no-op when present |
| **Singular** | 168 classes | `Singular.init(Context, SingularConfig)Z`, keys `skillshare_518a9fdc` / `1e406bb6b13688b03362cdad39634dfa` | no-op (returns false) |
| **Blueshift** | 228 classes | `Blueshift.initialize(Configuration)V` + `trackAppOpen(Z)V` | no-op, **off by default** (it serves rich push / in-app inbox; 13 manifest components) |
| **Firebase** | messaging 114, installations 81 | `FirebaseInitProvider` (auto) | **kept** — push delivery + the Blueshift token resync depend on it |
| **App-owned events** | — | `MixpanelTracker.a(MixpanelEvent)V` → `POST /events/track` | no-op |

Two corrections worth remembering, because both are easy to get wrong:

- **"Mixpanel" is not the Mixpanel SDK.** There is no `com/mixpanel` package (0 classes);
  the app's own event sink is named that way and posts to its own `/events/track`.
- **537 Facebook classes are Stetho**, a debug inspector with no manifest provider and no
  analytics — not a tracker surface.

## Ads: there are none

Zero ad-network classes (no GMS Ads display, AppLovin, Unity, ironSource, Vungle, Pangle,
ByteDance, MoPub, InMobi, AppsFlyer, Adjust, Amplitude, Segment, OneSignal, Sentry-free
ads). The six `com/google/android/gms/ads` classes are the deprecated
`AdvertisingIdClient` identifier — an ad-tracking surface, not a display SDK, and it is
covered by the permission strip. The `cast_ad_label` strings are Google Cast media-router
resources, not app ad inventory.

## Verification (2026-11-19, Morphe CLI on the real 5.4.81 APK)

Patched with `--exclusive --validate` on the unmodified base APK:

- `Unlock premium (client-side)` → `isMember()Z` patched body is
  `const/4 v0, 0x1` / `return v0`; `isLocked()Z` is `const/4 v0, 0x0` / `return v0`
  (original bodies remain but are unreachable — the repo's `returnEarly` idiom).
- `Disable trackers` → `SentryAndroid.b` is `return-void`, `Singular.init` is
  `const/4 v0, 0x0` / `return v0`, `MixpanelTracker.a` is `return-void`.
- `Remove ads` → all three declared ad permissions (`com.google.android.gms.permission.AD_ID`,
  `android.permission.ACCESS_ADSERVICES_ATTRIBUTION`,
  `android.permission.ACCESS_ADSERVICES_AD_ID`) are absent from the patched manifest.

Static verification only: the CLI's DEX verifier flags ~1,949 pre-existing
`androidx/compose/compiler/plugins/kotlin/**` references (the Compose compiler plugin
classes the app bundles reference Kotlin compiler internals that are absent at runtime).
Those are artifacts of the original build, not of this patch, and no other verifier
findings appear.

## Device verification (2026-11-20, physical Android 15)

Device running `/tmp/build/skillshare_patched.apk`, signed in
profile "Madusha Sandaruwan". The question the section above left open — *is full-course
playback obtainable?* — is now answered: **no, it is a server-side gate.**

### Stream / download API paths (traced in `smali_classes2/...` of the decoded 5.4.81 APK)

| Call | Signature | Path | id used |
|---|---|---|---|
| Play (local first) | `GetVideo.b(J)Single` → `CourseDownloadService.c(J)Maybe`, then `a(J)` | — | `VideoMetadata.id` |
| Play (remote) | `video_metadata/Service.get(J)` → `Single<VideoUrls>` | `GET /sessions/{session_id}/stream` | `VideoMetadata.id` |
| Per-lesson metadata | `CourseVideoMetadataApi$Service.show(I)` → `ShowResponse` | `GET /utility/video/metadata?class_sku=<I>` | `VideoMetadata.id` |
| Download | `systemdownloader/AndroidDownloader.b(J, String, Z, String, String)J` | `GET {endpoint}sessions/{id}/download` | `VideoMetadata.id` |

- `session_id` is a `J` long built by `int-to-long` from `VideoMetadata.id`
  (`LocalVideoPresenter.smali` ~1027 and `GlobalCastPlayer.smali` 853-860 both read
  `Lcom/skillshare/Skillshare/core_library/model/Video;->e:I` = `VideoMetadata.id`).
  `videoHashedID` is **never** used to build a URL — only `Video.d` is read by
  `BaseVideoPresenter.u(I)Z` for the auto-advance decision (below).
- `VideoUrls.streams` (Gson `@SerializedName("streams")`) must contain **both** a `dash`
  and an `hls` entry or `GetVideo$getRemote$1$1.invoke` throws
  `Throwable("VideoURL API response missing dash or hls URL")` — an explicit, citable
  client-side failure string.
- `videoHashedIDCf` (`video_hashed_id_alt`) and `isCloudflareReady`
  (`is_cloudflare_ready`) are read **only** by the Room DAO
  (`core_library/data_source/video/download/VideoMetadataDao_Impl*`). The playback and
  download paths never touch them, so there is **no Cloudflare media path** in this build
  to exploit — media always comes from `/sessions/{id}/stream`.
- Downloads use the *same* integer id: `CourseDownloadManager` builds
  `DownloadQueueItem` with `c:J = VideoMetadata.id` and `d = "{parentClassSku}-{id}"`
  (which is also the local filename prefix `skillshare-<n>-001.mp4` seen in
  `/sdcard/Android/data/com.skillshare.Skillshare/files/Movies/`).

### A/B probe (local files deleted so playback cannot be served from disk)

Both downloads in `.../files/Movies/` were deleted (`skillshare-1389260458-001.mp4`
27.8 MB complete, `skillshare-1607370408-001.mp4` 37.8 MB partial) so every tap had to
resolve over the network. Results from `dumpsys audio` player events for uid 10529:

| Tap | AudioTrack created | `event:started` | Outcome |
|---|---|---|---|
| 1. Trailer 2:31 | 13:47:32.102 | 13:47:36.725 (+1.8 s = network fetch) | format 44100 Hz / stereo → device 3 (speaker), played to 13:48:07.624 |
| 3. How to Begin 13:17 | **none** | — | nothing plays; surface stays idle |
| 2. Introduction 12:09 | **none** (after its local file was deleted) | — | nothing plays |
| 2. Introduction 12:09, *with* its 37.8 MB local file present (13:06:27.733) | created | 13:06:28.423 (0.7 s) | played 78 s — **from the local file, not the network** |

So the trailer streams from the server; a full-course lesson does not stream even though
the app builds the same request with the same integer id. Earlier local-file playback was
what previously looked like "lesson 2 works".

**The failure is silent by design.** `LocalVideoPresenter` subscribes the stream Single
with an error consumer that only reads `Throwable.getMessage()` and returns
(`androidx/activity/compose/a.accept`, case `0x1c`, in `smali/androidx/…`), so a refused
stream shows no toast, no dialog, no logcat line and no accessible-surface change — the
player just sits blank. Sighted proof that the player really ran came from a screenshot
(`vision-check`): a player surface with the course title card and no error text.

### Second client gate found (does not explain the failure, but is real)

`BaseVideoPresenter.u(I)Z` returns *true iff the video at index `i` has a non-empty
`videoHashedID* (`Video.d` + `StringUtil.a(String)Z`). It is read by
`LocalVideoPresenter.c(I)V` (the video-completed handler) and `BaseVideoPresenter.o()Z`,
and it decides whether the player auto-advances to the next lesson (`r()V`). Consequence:
after the patched trailer finishes, the client refuses to roll into lesson 2 **because
lesson 2's `videoHashedID` is null** — a second, unpatched client-side effect of the
withheld field. Forcing it would only enable auto-advance into a lesson that the server
still refuses to stream, so it cannot restore playback.

All remaining `isMember()Z` sites are already neutralised by the patch and are UI/flow
gates only: `LessonsPresenter.smali` ~2057 (`if (!isMember && index != 0) →
PlayState.g`, i.e. the "first lesson only" state), `CourseDetailsActivity$setupVideoPlayer$1.smali`
~525 (fullscreen entry, `!isMember() && !course.isFree()`), `LessonsPresenter.j(Z)`
(download gate). Between the lesson tap and the stream request there is **no** entitlement
check: `CourseDetailsPresenter.c(IZ)` → `GetCourseForUser.a(I)` (a local Room read) →
`CourseDetailsPresenter$load$2` → `CourseDetailsPresenter.e(Course,Z)` →
`VideoPlayerInput(course, currentUser)` (stores fields only) →
`ICourseVideoPlayer.e(VideoPlayerInput,Z)` → `VideoPlayerPresenter.s/u` →
`LocalVideoPresenter` → `GetVideo.b(VideoMetadata.id)`.

### Verdict

**Full-course playback is not obtainable by any client patch.** The client already sends
`GET /sessions/{VideoMetadata.id}/stream` for locked lessons (the id is an integer that is
always present, so the "null id can't build the URL" hypothesis is disproven); the backend
simply does not return playable `streams` for those lesson ids for this account, while it
does for the trailer. The unpatched client-side work the patch does — `isMember()` and
`isLocked()` — removes the paywall chrome, the tap refusal and the badge; the remaining
block is the server's response, which `LocalVideoPresenter` swallows silently.

Side effect of this probe: the two local download files listed above were deleted to force
network playback. The "Download all" toggle is still on, so the course will re-download,
but the download DB may report a stale "downloaded" state until it re-runs.

## 5.5.0 target re-verification (2026-12-27)

`SKILLSHARE_COMPATIBILITY` adds 5.5.0 (versionCode 7711, minSdk 23) with the unchanged
Skillshare signer (`da279592…b83aaf4`). The entitlement predicates, Singular, app-owned event
sink, Crashlytics user-key and moderation/Blueshift anchors are unchanged; 5.5.0 removes the
Sentry SDK entirely, so `Disable trackers` now treats `sentryInit` as optional and skips only
that anchor with a log line. Static apply of the 5.5.0 APK with the default patch set succeeds
(`failedPatches: []`); no device verification is claimed for 5.5.0.

## Independent 5.4.81 audit (2026-12-08)

Fresh apktool decode is retained at `~/dev/work/audit/skillshare/apktool` because `/tmp`
is wiped between restarts. The existing device-verified server-media verdict above still
stands; none of the candidates below claims to unlock premium video.

### Corrections to the old telemetry description

Two active paths were omitted:

1. **Legacy Google Analytics is active.** `Skillshare.smali:1403-1435` creates a tracker
   for `UA-18525577-10` and calls `Tracker.c()`. That method registers automatic activity
   lifecycle tracking (`Tracker.smali:351-442`), and `MainActivity` calls
   `GoogleAnalytics.d(Activity)` / `e()` on resume/pause. `AnalyticsReceiver`,
   `AnalyticsService` and `AnalyticsJobService` are enabled in the manifest.
2. **Firebase Crashlytics is still active.** The manifest registers Crashlytics component
   registrars. `FirebaseUserUpdater` also obtains the component in its static initializer.
   The current patch only stops its custom username/membership keys; it does not stop crash
   collection. Therefore the patch description's broad "no crash report is sent" wording
   was incorrect and has been narrowed above.

### Recommended additional patches

| Priority | Patch | Exact static evidence and implementation seam | Boundary |
|---|---|---|---|
| P1 | **Disable legacy Google Analytics** | No-op `com.google.android.gms.analytics.Tracker.c()V`. This prevents the tracker from joining the lifecycle set; MainActivity's subsequent `GoogleAnalytics.d/e` calls then have no registered tracker. As defense in depth, `Tracker.d(Ljava/util/Map;)V` is the hit-dispatch method. | Does not touch Firebase Messaging, Auth0, playback or downloads. |
| P1 | **Disable Firebase Crashlytics collection** | `com.google.firebase.crashlytics.internal.common.DataCollectionArbiter.a()Z` is the collection gate used by CrashlyticsController, IdManager and AppQualitySessions. Return false there rather than removing the registrar (which would break `FirebaseUserUpdater.<clinit>` component lookup). | Keeps the component present while suppressing report collection. Keep the existing custom-key no-op as defense in depth. |
| P1 | **Surface playback/download failures** | `smali/androidx/activity/compose/a.smali:103-125`, consumer case `0x1c`, casts to `LocalVideoPresenter`, checks `VideoPlayerView`, calls `Throwable.getMessage()` and discards it. Add a bounded log and user-visible error Toast at this branch. | This does not make premium media work; it replaces the current blank, silent failure with an honest diagnostic. Do not force `BaseVideoPresenter.u(I)Z`, which would merely auto-advance into another server-refused lesson. |
| P2 | **Disable Blueshift events, keep push/inbox** | `smali/com/blueshift/Blueshift.smali`: `trackAppOpen` at 3441/3461, `trackEvent` at 3472, plus notification-click/page-open event calls from `NotificationClicksActivity`. Suppress these event endpoints while leaving `initialize`, FCM token resync, inbox and notification routing intact. | Safer default than the existing all-or-nothing Blueshift patch. Test rich push, deep links and inbox separately. |
| P2 | **Disable course auto-play** | `CourseDetailsActivity.smali:660-680` reads the `SHOULD_AUTO_PLAY` intent boolean. Force the local result false immediately after `getBooleanExtra`. | Stops opening a course from unexpectedly starting playback/mobile data. Explicit lesson taps still play. |

### Do not add

- Another `isMember`/`isLocked` spoof: both are already patched and the device A/B proved
  that the remaining media gate is the backend stream response.
- `BaseVideoPresenter.u(I)Z → true`: this only removes auto-advance's local check and can
  walk into lessons the server will not stream.
- Generic ad-network removal: this build still has no display-ad SDK. Google Cast's
  `AdBreakClipInfo` is a model class, not evidence of Skillshare ad inventory.

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Skillshare 5.4.81

Fixture: `Skillshare 5.4.81` (`com.skillshare.Skillshare`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 60, 1 match: 10, 2+ matches: 1, renamed-name anchors: 19</summary>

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
| `Fingerprint(definingClass=Lcom/toyberman/RNSslPinningModule$2;, name=c, returnType=V, parameters=[Lcom/facebook/react/bridge/WritableMap;, Ljava/lang/String;])` | 0 | yes | renamed-name |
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
| `Fingerprint(definingClass=Lcom/adobe/marketing/mobile/MobileCore;, name=registerExtensions, returnType=V, parameters=[Ljava/util/List;, Lcom/adobe/marketing/mob` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/appsflyer/reactnative/RNAppsFlyerModule;, name=callSdkInternal, returnType=Ljava/lang/String;, parameters=[Lcom/facebook/react/br` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/CleverTapAPI;, name=H2, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDebuggedMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDevelopmentSettingsMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/learnium/RNDeviceInfo/RNDeviceModule;, name=isEmulatorSync, returnType=Z, parameters=[])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/nike/mpe/capability/design/implementation/internal/DefaultDesignManager;, name=useDarkMode, returnType=Z, parameters=[])` | 0 | no | class-name |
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
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 52 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/application/FirebaseUserUpdater;, name=a, returnType=V, parameters=[Lcom/skillshare/skillshareapi/api/model` | 1 | yes | renamed-name |
| `Fingerprint(definingClass=Lcom/skillshare/Skillshare/util/analytics/mixpanel/MixpanelTracker;, name=a, returnType=V, parameters=[Lcom/skillshare/Skillshare/util` | 1 | yes | renamed-name |
| `Fingerprint(definingClass=Lio/sentry/android/core/SentryAndroid;, name=b, returnType=V, parameters=[Landroid/content/Context;, Lio/sentry/android/core/AndroidLo` | 1 | yes | renamed-name |
| `Fingerprint(custom) (#4)` | 1 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=initialize, returnType=V, parameters=[Lcom/blueshift/model/Configuration;])` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=trackAppOpen, returnType=V, parameters=[Z])` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/singular/sdk/Singular;, name=init, returnType=Z, parameters=[Landroid/content/Context;, Lcom/singular/sdk/SingularConfig;])` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/VideoMetadata;, name=isLocked, returnType=Z, parameters=[])` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/skillshare/skillshareapi/api/models/user/AppUser;, name=isMember, returnType=Z, parameters=[])` | 1 | no | class-name |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 60, 1 match: 10, 2+ matches: 1, renamed-name anchors: 19

</details>
