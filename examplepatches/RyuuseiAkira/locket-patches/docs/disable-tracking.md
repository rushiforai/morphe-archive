# Disable tracking and analytics

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1` (version code `632`)
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + Dalvik bytecode (`classes*.dex`) + `AndroidManifest.xml`

## Mechanism

1. **Remote config & cold-start Sentry disabling (`HermesHbc96`):**
   - Sets `androidReadopsAmplitudeLogging`, `androidSendDebugInfo`, `sentryPerformanceTracking`, `sentrySessionTracking`, and `sentryTombstone` to `false`.
   - Sets `sentrySampleRate`, `sentryTracesSampleRate`, and `sentryProfilesSampleRate` to `0` (`LoadConstZero`).
   - Forces `getSentryInitConfig` onto its disabled branch (`{ integrations }` without `dsn`) and early-returns `undefined` from `identifySentryUser`.
2. **JS attribution & analytics dispatchers (`HermesHbc96`):**
   - Early returns `undefined` from `initAppsFlyer`, `logAppsFlyerEvent`, `logEventToAppsFlyer`, `enableAdServicesAttributionTokenCollection`, `initAmplitudeFlags`, `logEventToAmplitudeIfEnabled`, `setNativeTelemetryEnabled`, `setAnalyticsUserId`, `logEventToFirebase`, and RevenueCat internal `EventsTracker.trackEvent`.
3. **Native SDK hooks (Dalvik):**
   - `CameraDebugModule.setTelemetryEnabled(Z)Z` -> returns `false`.
   - `FirebaseAnalytics` logging/user-property/screen methods -> return early (`return-void`), while `setAnalyticsCollectionEnabled(Z)` forces argument `p1 = 0` (`false`).
   - `RNAppsFlyerModule` void entry points -> return early (`return-void`).
   - `AmplitudeReactNativeModule` tracking/identity async methods (`initialize`, `identify`, `groupIdentify`, `logEvent`, `logEventWithProperties`, `logRevenueV2`, `setUserId`, `setUserProperties`, `setAdvertisingIdForDeviceId`, `setAppSetIdForDeviceId`, `uploadEvents`) -> resolve `Boolean.TRUE` immediately without dispatching native SDK calls.
   - `AnalyticsModule.setUserId(String)` and its R8-renamed native Firebase/Amplitude helper (resolved dynamically from `AnalyticsModule.setUserId` / `AnalyticsModule.<init>`) -> skip SDK initialization cleanly after `Object.<init>()` and no-op all void telemetry methods.
   - `RNSentryModule` (`initNativeSdk`, `captureEnvelope`, `addBreadcrumb`, `setUser`) -> resolve `Boolean.FALSE`/`Boolean.TRUE` or return early.
4. **Pre-JS startup flags (`AndroidManifest.xml`):**
   - Forces `firebase_analytics_collection_enabled`, `google_analytics_adid_collection_enabled`, `google_analytics_ssaid_collection_enabled`, `google_analytics_automatic_screen_reporting_enabled`, all four `google_analytics_default_allow_*` consent flags, and `firebase_performance_collection_enabled` to `false`.
   - Forces `firebase_analytics_collection_deactivated` and `firebase_performance_collection_deactivated` to `true`.
