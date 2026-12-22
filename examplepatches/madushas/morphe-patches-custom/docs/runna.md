# Runna patches

**App:** Runna (`com.runbuddy.prod`) · targets **8.63.0**, **9.0.0** and **9.1.0** · APKS split bundle · React Native / Hermes.

Evidence for this audit: current patch sources plus the 8.63.0 apktool tree at
`~/dev/sandbox/runna_patch/work/apktool` and decompiled Hermes at
`~/dev/sandbox/runna_patch/work/hermes/index.android.bundle.js`; the 9.0.0 port
was verified against `~/dev/sandbox/runna_patch/work/apktool-9.0.0` and
`hermes-9.0.0/` (merged container versionCode 2098, targetSdk 36).

## 9.0.0 port (2026-12-12)

Anchor re-verification — the native structure did **not** change materially:

| Anchor | 9.0.0 state |
|---|---|
| RevenueCat `EntitlementInfosMapperKt.map(EntitlementInfos)Map` | unchanged (`.locals 6`) |
| expo-updates enabled check `expo/modules/updates/d$b.l(Context,Map)Z` | unchanged, both literals intact |
| Iterable `com.iterable.iterableapi.I.I0(Context)V` | unchanged |
| Intercom `initialize(Application,String,String)V`, Embrace `start(Context)V` (now instance method via `Companion`), Sentry/AppsFlyer/Mixpanel bridges | unchanged |
| Manifest: 3 expo-dev-client links, Facebook flags, 3 AppMeasurement + 3 Sentry components, `extractNativeLibs="false"`, `app_name` | unchanged |
| JS: `entitlements.active.premium` checks, `lockedV3` (241 refs), `FREE_TRIAL_LOCKED`, `subscriptionStatusV2`, `ROUTE_PAYWALL_STACK` | unchanged |
| expo/fetch text callback | **renamed**: lambda `Vi/e$c` → `zj/e$c`, resolver interface `Lkj/s;` → `LOj/s;` (fingerprint updated) |
| Firebase Installations SDK | **R8-minified**: `FirebaseInstallationServiceClient` → `Re/c`, hash getter → `Re/c.f()`; the header call site keeps both fingerprint literals. Shared patch extended with a behaviour fingerprint on the sole `AndroidUtilsLight.getPackageCertificateHashBytes` caller (globally unique) |

New patches for 9.0.0: `Fix Firebase (push after re-signing)` (enables the shared
cert-hash fix for Runna; fixes the FirebaseInstallations 403 so FCM push can
register) and the premium rewrite scoping below. `Debug: log premium hooks
(alpha)` is a triage aid — remove before release.

## Architecture: native Morphe settings (hushgram pattern, 2026-12-12)

Runna follows the repo's hushgram-adapted architecture (the MyDialog implementation):

- `Morphe settings` ships a native settings screen with its **own launcher icon**
  (activity-alias) — Runna's own settings screen is JavaScript, so there is no native
  fragment to hook; the alias is the entry point.
- Runtime switches follow the **SettingsStatus double gate**: a hook acts only when
  the patch was applied (status stamped at patch time via `markRunnaStatus`) AND the
  user switch is on (`MorpheSettings.effectiveBoolean`, SharedPreferences, fail-open
  to stock behavior when settings never initialize). The settings page shows a
  switch only when `RunnaSettingsStatus.installed(key)` — a switch for a patch that
  was not applied can never act.
- Extension payload: `app.template.extension.runna.*` in the shared
  `extensions/extension.mpe` (`extendWith` once, from `runnaSettingsPatch`).
- Hooks never throw: every bridge gate falls through to the app's own path on any
  failure.

Runtime switches (all default on, Privacy section):
| Switch | Hooks |
|---|---|
| Disable Firebase Analytics events | 5 invertase bridge methods (logEvent, setAnalyticsCollectionEnabled, setDefaultEventParameters, setUserId, setUserProperty) resolve null |
| Disable Facebook app events | 5 fbsdk bridge methods (logEvent, logProductItem, logPurchase, logPushNotificationOpen, setUserData) return early; login untouched |
| Disable Intercom event tracking | `IntercomModule.logEvent` resolves TRUE; Support untouched |

Patch-time debloat (no switch):
| Patch | Effect |
|---|---|
| Remove advertising identifier permissions | strips AD_ID + 4 ACCESS_ADSERVICES_* entries (fail-closed) |
| Neutralize JavaScript event trackers | Hermes same-length rewrite of the EventsTracker endpoint (`https://www.runna.com/events` → `.invalid`) |
| (existing) Disable startup trackers / analytics components | Embrace, Iterable, AppsFlyer, Mixpanel, Sentry bridges; AppMeasurement + Sentry providers |
| (existing) Fix Firebase / Disable Expo OTA / dev tools / premium | unchanged |

Known gap: the Snowplow collector endpoint is resolved at runtime (no static URL
literal in the 9.0.0 bundle), so it cannot be neutralized by a same-length Hermes
rewrite; its JS init remains, with the native transport-side telemetry already cut.

## Current coverage

| Area | Current implementation | Important boundary |
|---|---|---|
| Premium | `EntitlementInfosMapperKt.map()` returns an active `premium` RevenueCat entitlement; Expo response text rewrites `lockedV3` and subscription fields. | Local entitlement and already-delivered plan payloads only. It does not create a Play purchase or make the backend accept paid operations. |
| OTA | `Disable Expo OTA updates` forces the expo-updates enabled check false. | Static startup behavior; required so a later OTA bundle cannot silently replace the patched Hermes bundle. |
| Startup trackers | Embrace, Iterable, AppsFlyer, Mixpanel and native Sentry startup are suppressed. | Intercom initialization deliberately remains because Support depends on it. |
| Manifest/native analytics | Firebase AppMeasurement components and Sentry providers are disabled; official Firebase opt-outs and Facebook automatic-event flag are set. | Facebook initialization remains because removing it caused the logged-in splash hang. Explicit JS event bridges are not covered by these flags alone. |
| Expo dev surface | Three expo-development-client deep links are removed. | Native dev-menu modules are not removed by this patch. |

## Google Maps API key (9.1.0, 2026-12-20)

Runna reads its Google Maps key from the string resource
`google_maps_api_key_android` through the manifest meta-data
`com.google.android.geo.API_KEY`. After Morphe re-signs the APK, the stock key fails
Google's package + signing-certificate restriction: real GMS (26.49.34) logs
`Error requesting API token. StatusCode=INVALID_ARGUMENT` and the in-app Maps SDK logs
`Authorization failure` with the new certificate. The recording screen then shows a
blank map with the Google watermark.

**What does not fix it:** app-process signature spoofing (`Spoof app signature` /
`PackageInfo.CREATOR`) changes the certificate printed by the in-app SDK, but GMS
validates the token out of process and still rejects it. Native `TileOverlay` also does
not render on an unauthorized Google map (`TileProvider.getTile` is never called).
MicroG-RE's Mapbox renderer can draw OSM tiles, but the Runna recording camera/location
did not follow without probe-only workarounds and the whole GMS reroute had FCM/AD-ID
regressions; it is not a shipping path in this bundle.

**What ships:** `Custom Google Maps API key` (`default = false`, Morphe option
`apiKey`). Supply your own billing-enabled Google Cloud Maps SDK for Android key,
restricted to package `com.runbuddy.prod` and the **SHA-1 of the certificate the
patched build is signed with** (the Morphe key or your own key). The patch validates
the key format (`AIza...`, 39 chars), refuses missing/duplicate/nested manifest string
entries and XML DTD/entity/XInclude declarations before editing, never logs or echoes
the key, and replaces only `google_maps_api_key_android`. Leaving `apiKey` empty keeps
Runna's original key; there is no environment variable and no placeholder fallback.

The `Provide Original app certificate` / `Fix Firebase` certificate path also now lets
manual `manualCertSha1`/`manualCertSha256`/`manualCertBase64` values override auto
extraction (and derives/validates digests from Base64 DER), so apps with rotated
signing keys like Runna 9.1.0 do not silently use the wrong signer.

## OpenStreetMap base map (no API key) (9.1.0, 2026-12-20)

**What ships:** `OpenStreetMap base map (no API key)` (`com.runbuddy.prod`, `default = false`,
no options). Enable it in Morphe Manager for a keyless map; it requires internet access for
the selected tile provider and shows that provider's attribution. It is off by default so
stock builds and the Google-key path are unchanged unless chosen.

**How it works:**

- Patch anchor: `com.rnmaps.maps.c0.c(rd.c)` (the react-native-maps on-map-ready callback,
  classes4.dex in Runna 9.1.0). The single injection calls
  `RunnaOsmMap.onMapReady(host, map)`; a missing/ambiguous anchor fails patch time.
- `extensions/extension.mpe` ships `app.template.extension.runna.RunnaOsmMap`, a WebView
  slippy map rendering raster tiles on a canvas with a provider attribution line.
- The WebView overlay is added inside the Google map container view (`FrameLayout`) above the
  unauthorized Google surface. Map touches are handled by the overlay: one-finger drag pans,
  two-finger pinch zooms, double-tap zooms in; a manual drag turns off auto-follow for the
  current map instance. The overlay owns map gestures because the unauthorized Google map
  does not process camera gestures on a re-signed build.
- **Map styles:** the on-map `Map` pill button (top-left) opens a native popup with four
  keyless styles and persists the choice in `morphe_runna_osm` SharedPreferences (`map_style`):
  - `Roads (OpenStreetMap)` — `tile.openstreetmap.org` raster roads, attribution
    `© OpenStreetMap contributors`.
  - `Satellite (Esri)` — Esri `World_Imagery` (`server.arcgisonline.com`), attribution
    `Imagery © Esri, Maxar, Earthstar Geographics`.
  - `Terrain (Esri Topo)` — Esri `World_Topo_Map`, attribution
    `Tiles © Esri - DeLorme, NAVTEQ, USGS, NPS, OpenStreetMap contributors`.
  - `Dark (OSM style)` — OpenStreetMap roads tiles drawn through a canvas grayscale/invert
    filter, attribution `© OpenStreetMap contributors (dark style)`.
  The style button label updates to `Map` / `Sat` / `Topo` / `Dark`.
  (OpenTopoMap was evaluated and its tiles did not render on the device; CARTO dark tiles
  returned an `API KEY REQUIRED` watermark, so neither ships.)
- **Direction marker:** Android `Location` fixes are converted to a heading in
  `updateHeading()` — provider bearing/speed when available, otherwise the bearing between
  consecutive accepted fixes (1.5–200 m moves). The canvas draws a blue navigation arrow
  rotated to `lastHeading` with a white outline and a translucent accuracy ring sized from
  the fix accuracy in metres; the initial/unmoving heading is north.
- **Recenter:** the circular `◎` control below the style button sets `followUser = true` and
  `userInteracted = false`, resets the camera dedupe keys, and centers the OSM canvas on the
  latest fix at zoom 15.5 in the same combined camera/location JS call. Subsequent location
  fixes follow again.
- **Responsiveness (2026-12-20):** the OSM overlay owns its camera
  (`directCamera = true` from `start`) and drives it directly from each accepted location fix
  with one `window.osmSetCameraAndLocation(...)` call; the previous 50 ms main-thread
  `cameraPoll` that reflected `rd.c.i()` (a Binder IPC) and waited for a host camera write +
  poll read-back is removed. Route mirroring polls only every 500 ms, caches the
  `getFeatureCount`/`e0(index)`/coordinate/LatLng reflection handles once, computes a cheap
  route signature and skips unchanged geometry, sends only appended points to
  `window.osmAppendRoutes(...)` for a growing last polyline (full `window.osmSetRoutes(...)`
  only on reset/style), and the WebView tile cache is capped at 192 tiles. The overlay also
  registers GPS + network (no duplicate `PASSIVE`) and the mock-location preference in
  `shouldAcceptLocation` was corrected so a real fix can replace a mock fix.
- Location comes from Android `LocationManager` (GPS and network). The filter prefers newer,
  more accurate fixes and does not let a stale network/fused fix overwrite GPS. Auto-follow
  centers the OSM canvas on the current location at zoom 15.5 per accepted fix. Runna's own
  location event listener still receives forwarded fixes through the react-native-maps inner
  location callback (`c0$e.a(Location)`), preserving its JS location state.
- Runna's live route is a react-native-maps polyline feature child
  (`com.rnmaps.maps.u`, coordinates list of `LatLng`). The extension reads the feature list via
  `c0.getFeatureCount()` / `c0.e0(index)`, extracts each polyline's coordinate list, and mirrors
  it into the OSM canvas as an orange stroke (`window.osmSetRoutes` initially, then
  `window.osmAppendRoutes` for appended points). This is needed because the native Google
  polyline is drawn underneath the OSM overlay.
- **Sign-in note:** Runna 9.1.0 login is browser/OIDC AppAuth (`react-native-app-auth` against
  `https://oauth.identity.strava.com/oauth2/auth`, client `runna-mobile`), not a GMS
  `SignInHubActivity` path. Do **not** add GmsCore as a Runna sign-in fix; its Android Google
  client ID is only for Google Health linking.

**Device verification (2026-12-20):** Runna 9.1.0 (APKS container code 2099) patched with the
default bundle plus this patch, signed with the Morphe key, installed on the test device
(Android 15, arm64-v8a). With the phone stationary and mock GPS locations changing every
~1.5–2 s along a predictable London path (`adb shell cmd location providers set-test-provider-location`):

- Pre-run and expanded recording map showed map tiles around the simulated location (not the
  blank Google watermark map).
- When started, the run timer/distance advanced (e.g. 0.12–0.18 km, ~3:40–11:30/km over the
  synthetic route), the map auto-followed the moving arrow, and the orange route polyline grew
  behind it.
- The directional arrow pointed north-east along the simulated route and the accuracy ring was
  visible. A swipe on the map panned the canvas (before/after screenshots differed across the
  map region); double-tap zoom changed the zoom level; auto-follow stayed off after the manual
  pan. Tapping the `◎` recenter control re-centered the map on the arrow, and a subsequent
  simulated GPS fix followed the arrow again.
- The on-map style menu was opened and all four styles were loaded and inspected on device:
  Roads (OSM streets), Satellite (Esri imagery), Terrain (Esri `World_Topo_Map`) and Dark
  (filtered OSM streets), with the button label and attribution updating each time and the
  route/arrow staying visible; the chosen style persisted across app restart.
- No `FATAL EXCEPTION` or extension failure logs appeared. The test workout was discarded.

**Boundaries / known gaps:** all styles are online tiles only (no offline cache; respect each
provider's tile usage policy), Google map layers/traffic/POI overlays and Google markers are
not mirrored, only the route polyline is mirrored, and the dark style is OSM roads tiles with
a canvas filter rather than a dedicated dark vector style. Auto-follow resumes when a new map
view is created or when the `◎` recenter control is tapped. The patch is intentionally opt-in
(`default = false`) pending wider device verification across Runna versions.

## Ready additional patch candidates

### P1 — Close explicit Firebase Analytics events and re-enablement

`io/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule.smali` exposes
`logEvent` at lines 858-899 and `setAnalyticsCollectionEnabled` at 936-969.
The first reaches Firebase's `c(name,bundle)` method; the second reaches
`FirebaseAnalytics.e(Z)`. Therefore the manifest defaults can be overridden by
JavaScript, and `AutoLogAppEventsEnabled=false` is not a complete privacy gate.

Patch the bridge, not the whole Firebase stack:

- `logEvent(name, params, promise)` → resolve the promise with `null` and return.
- `setAnalyticsCollectionEnabled(value, promise)` → resolve with `null` without
  calling the SDK, or force the value false before the original call.
- Also review `setUserId`, `setUserProperty`, `setUserProperties` and
  `setDefaultEventParameters` for the same privacy patch; they are identification
  and event-context paths, not required for messaging.

Firebase Messaging classes are separate and should remain intact.

### P1 — Suppress explicit Facebook AppEvents without breaking login

`com/facebook/reactnative/androidsdk/FBAppEventsLoggerModule.smali` contains
`logEvent` (852), `logProductItem` (878), `logPurchase` (995),
`logPushNotificationOpen` (1037), `flush` (91), and user/attribution-ID methods.
The Hermes module exports these functions at lines 1937441-1937484.
`AutoLogAppEventsEnabled=false` only handles automatic events; it does not make
these explicit calls inert.

No-op the event/purchase methods in this React Native bridge and preserve
`FacebookSdk.sdkInitialize`, `FBAccessToken`, login and account linking. Do not
repeat the previously disproved provider-removal approach.

### P1 — Disable Intercom event tracking while retaining Support

`com/intercom/reactnative/IntercomModule.smali:978-1056` resolves the JS promise
after calling `io.intercom.android.sdk.Intercom.logEvent` with or without a map.
This is an event-only chokepoint: replace the method body with
`promise.resolve(Boolean.TRUE)` and return. Leave initialization, Help Center,
conversations, push and `present*` methods untouched.

This is preferable to disabling Intercom: the existing note records that doing so
breaks “Speak to Runna Support”.

### P1 — Stop the pure-JavaScript Snowplow tracker

The Hermes function `initializeSnowplowTracker` (around lines 1272380-1272486)
loads `@snowplow/react-native-tracker` and calls `newTracker` with namespace
`Runna`, a remote `SNOWPLOW_ENDPOINT_URL`, app/build information and lifecycle,
install, platform, session and deep-link autotracking enabled. Later code calls
`trackSelfDescribingEvent` (1273091-1273112) and sets the Snowplow user id.

There is no corresponding native `com.snowplowanalytics` package in this APK, so a
native Snowplow fingerprint would miss the actual path. Suppress the Hermes
`newTracker` initialization (or return a harmless tracker stub whose track methods
resolve), then verify that the existing “tracker not initialized” guard handles
subsequent calls without errors. Do not confuse this with Strava's native
Snowplow emitter.

### P1 — Stop Runna's independent EventsTracker uploader

The Hermes `EventsTracker.doFlush` (1901287-1901384) batches events and calls
JavaScript `fetch(eventsUrl, {method: POST, headers, body, keepalive: true})`.
This is independent of the native startup SDKs and is not covered by the current
patch. `trackPaywallEvent` is also present around 1900848.

A Hermes patch should make `doFlush` resolve successfully without calling fetch
and should prevent unbounded queue growth (for example, suppress `trackEvent`
enqueue or return a resolved no-op tracker result). Only returning a rejected
promise would create retries/log noise and is not the desired form. Validate both
paywall and ordinary event flows.

### P2 — Suppress paywall presentation independently of entitlement state

The bundle contains `ROUTE_PAYWALL_STACK`, `RevenueCatPaywallProvider`,
`enable_revenue_cat_paywall`, and the NTR_RTR paywall experiments. These are real
presentation paths, but names alone do not prove that they still appear after the
entitlement spoof. Before changing them, run a free-account A/B and identify the
navigation call that presents the paywall. Do not globally force all
paywall-looking feature flags off: some may select the purchase/restore flow that
must remain reachable.

## Correction needed in the existing premium hook — IMPLEMENTED 2026-12-12

`UnlockPremiumPatch` used to perform these replacements in **every** Expo fetch
text response:

- `"isLocked":true` → false
- `"lockedType":"FREE_TRIAL_LOCKED"` → `"NOT_LOCKED"`
- `"subscriptionStatus":"FREE_TRIAL"` → `"ACTIVE"`
- `"subscriptionStatusV2":"FREE_USER"` → `"PREMIUM"`

The hook is in the shared Expo UTF-8 response callback, not a plan-specific
Apollo deserializer. Consequently account, billing, restore-purchase, remote-config
and unrelated GraphQL responses are also rewritten. That can misreport account
state outside the intended plan UI and violates the narrow-scope goal.

Narrow it before adding more response patches:

1. Require plan-response markers such as `lockedV3` before altering lock fields.
2. Apply subscription-status replacements only when the same payload contains the
   expected plan/subscription schema; do not alter every response carrying a
   similarly named field.
3. Keep RevenueCat's `getActiveSubscriptions()` unmodified, as the existing KDoc
   already requires, so restore-purchase and subscription management remain
   truthful.

This is a correctness fix, not a request to remove the plan unlock.
**Implemented** for 9.0.0: all four replacements are now gated on the payload
containing the `"lockedV3"` plan marker, so only plan-shaped responses are
rewritten. This is also the prime suspect for the reported screen freezes on
non-plan screens (account/billing payloads were being rewritten into
inconsistent state).

## Rejected / unsupported candidates

- **Firebase Crashlytics bridge patch:** the Hermes namespace exists, but no
  `io/invertase/firebase/crashlytics` native package is present in this build.
  Do not fingerprint a native module that is not installed.
- **Native Snowplow emitter patch:** Snowplow is JavaScript-driven here; there is
  no matching native package in the Runna dex.
- **Disable all Intercom:** contradicted by the device-verified Support failure.
- **Remove Facebook initialization:** contradicted by the logged-in splash hang.
  Suppress only its event methods.
- **Force all paywall flags off:** presentation and purchase/restore flows need to
  remain distinguishable; a navigation A/B is required first.

## Verification required for implementation

- Unit/fixture checks for every native bridge method: promise resolved, original
  SDK method not called, and no new cross-dex references.
- Hermes offset verification on the exact 8.63.0 bundle, plus successful Hermes
  execution through onboarding, plan, support and paywall flows.
- Network verification for `eventsUrl`, Snowplow, Firebase and Facebook event
  endpoints while allowing login, plan download and Support traffic.
- A free-account plan A/B to confirm the narrowed subscription replacements still
  unlock the same weeks without changing restore/subscription-management state.

## 9.1.0 re-anchor (2026-12-18)

VersionCode 2099 (BuildConfig 0x833), targetSdk 36. Full verification:

| Surface | Result |
|---|---|
| Native anchors | 39/40 class refs resolve; the only absent name is the 8.63.0-era `Lkj/s;` mentioned in a Fingerprints.kt comment — the live fingerprint uses `LOj/s;`, present |
| RevenueCat EntitlementInfosMapperKt.map | present, name-stable (premium unlock holds) |
| expo-fetch premium-rewrite callback | unchanged from 9.0.0: lambda `Lzj/e$c;`, resolver `LOj/s;` |
| Hermes anchors | lockedV3, FREE_TRIAL_LOCKED, subscriptionStatusV2, ROUTE_PAYWALL_STACK, runna.com/events all present in the bundle |
| Refer-card hijack | "Refer a friend" + "Each friend you refer" labels present |
| Tree diff 9.0.0 to 9.1.0 | one Embrace ProjectConfigImpl class, BuildConfig, two tab icons (support to messaging), expo runtime-version string, bundle bytes |
| Fixture patch | 17 patches applied, 0 failures |
| Device | launches 0 FATAL; profile card hijacked ("Morphe patches"); Morphe settings opens with all sections (PREMIUM / STARTUP TRACKERS / PRIVACY) |

<!-- FINGERPRINT_HEALTH_GENERATED -->
## Generated fingerprint health — Runna 8.63.0

Fixture: `Runna 8.63.0` (`com.runbuddy.prod`) — matched against the 71 fingerprints registered by bundle class initialisation (fingerprints built lazily inside patch execute bodies are not enumerable without running each app's patches) on 2026-12-19. Generated by `tools/fingerprint-health --format markdown <fixture>`; rerun after re-anchoring. Historical re-anchor notes above remain version-specific prose.

<details>
<summary>Totals: 71 fingerprints — 0 matches: 61, 1 match: 8, 2+ matches: 2, renamed-name anchors: 19</summary>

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
| `ExpoFetchTextResponseFingerprint` | 0 | no | behavioural/other |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[This should never happen., MetadataValueReader, com.google.android.gms])` | 0 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=I, parameters=[L, I], strings=[com.google.android.gms.version, com.google.app.id])` | 0 | no | strings |
| `Fingerprint(accessFlags=static constructor, parameters=[], custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#2)` | 0 | no | behavioural/other |
| `Fingerprint(custom) (#3)` | 0 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/adobe/marketing/mobile/MobileCore;, name=registerExtensions, returnType=V, parameters=[Ljava/util/List;, Lcom/adobe/marketing/mob` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=initialize, returnType=V, parameters=[Lcom/blueshift/model/Configuration;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/blueshift/Blueshift;, name=trackAppOpen, returnType=V, parameters=[Z])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/clevertap/android/sdk/CleverTapAPI;, name=H2, returnType=V, parameters=[Landroid/os/Bundle;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDebuggedMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise;])` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/gantix/JailMonkey/JailMonkeyModule;, name=isDevelopmentSettingsMode, returnType=V, parameters=[Lcom/facebook/react/bridge/Promise` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/installations/remote/FirebaseInstallationServiceClient;, name=getFingerprintHashForPackage, accessFlags=private, ` | 0 | no | class-name |
| `Fingerprint(definingClass=Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;, name=instrument, returnType=Ljava/lang/Object;, parameters=[Ljava/lang/O` | 0 | no | class-name |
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
| `Fingerprint(custom) (#4)` | 2 | no | behavioural/other |
| `Fingerprint(returnType=V, parameters=[Landroid/os/Bundle;], custom)` | 21 | no | behavioural/other |
| `EntitlementInfosMapperFingerprint` | 1 | no | class-name |
| `ExpoUpdatesEnabledFingerprint` | 1 | no | strings |
| `Fingerprint(accessFlags=public static, returnType=V, parameters=[L, I], strings=[Google Play Services not available])` | 1 | no | strings |
| `Fingerprint(accessFlags=public, returnType=V, parameters=[], custom)` | 1 | no | behavioural/other |
| `Fingerprint(definingClass=Lcom/appsflyer/reactnative/RNAppsFlyerModule;, name=callSdkInternal, returnType=Ljava/lang/String;, parameters=[Lcom/facebook/react/br` | 1 | no | class-name |
| `Fingerprint(definingClass=Lcom/learnium/RNDeviceInfo/RNDeviceModule;, name=isEmulatorSync, returnType=Z, parameters=[])` | 1 | no | class-name |
| `Fingerprint(returnType=Ljava/lang/String;, custom)` | 1 | no | behavioural/other |
| `Fingerprint(returnType=Ljava/net/HttpURLConnection;, parameters=[Ljava/net/URL;, Ljava/lang/String;], strings=[X-Android-Cert, Firebase Installations Service is` | 1 | no | strings |

Totals: 71 fingerprints — 0 matches: 61, 1 match: 8, 2+ matches: 2, renamed-name anchors: 19

</details>
