# Runna patches

**App:** Runna (`com.runbuddy.prod`) · targets **8.63.0** and **9.0.0** · APKS split bundle · React Native / Hermes.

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
