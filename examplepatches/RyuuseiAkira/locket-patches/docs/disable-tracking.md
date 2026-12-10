# Disable tracking and analytics

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1` (version code `632`)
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
   - `AnalyticsModule.setUserId(String)` and its R8-renamed native Firebase/Amplitude helper (resolved dynamically from `AnalyticsModule.setUserId` / `AnalyticsModule.<init>`) -> guards `<init>(Context)` right after `Object.<init>()` behind `isActive(DISABLE_TRACKING)` (so turning **Pause all patches** ON or toggling **Disable tracking** OFF and restarting initializes SDK fields normally instead of crashing with a cold-start `NullPointerException`), and guards every void virtual method with per-field `if-nez` null checks before `guardVoidEarly(DISABLE_TRACKING)` so mid-session live toggle-OFF never dereferences uninitialized SDK fields.
   - `RNSentryModule` (`initNativeSdk`, `captureEnvelope`, `addBreadcrumb`, `setUser`) -> resolve `Boolean.FALSE`/`Boolean.TRUE` or return early.
   - `ReactNativeFirebaseCrashlyticsInitProvider`: initializes `LocketPatchesSettings` early via `initFromProvider(ContentProvider)` inside `onCreate()Z` (before `MainApplication.onCreate()`), and guards all 3 static `()Z` config readers (`crashlytics_auto_collection_enabled`, `crashlytics_javascript_exception_handler_chaining_enabled`, `crashlytics_is_error_generation_on_js_crash_enabled`) to return `false`.
   - `FirebaseCrashlytics`: forces `false` / `Boolean.FALSE` on both `setCrashlyticsCollectionEnabled` overloads when active, returns `false` from `isCrashlyticsCollectionEnabled()`, and early-returns from `recordException`, `log`, `setUserId`, and `sendUnsentReports`.
   - `FirebaseSessions` (dynamically resolved from `FirebaseSessionsRegistrar` without hardcoded R8 names): forces `SessionsSettings.getSessionsEnabled()` to `false`, early-returns from `SessionFirelogPublisherImpl.logSession(...)`, and returns `null` from `SessionLifecycleService.onBind(Intent)`.
4. **Pre-JS startup flags (`AndroidManifest.xml`):**
   - Forces `firebase_analytics_collection_enabled`, `google_analytics_adid_collection_enabled`, `google_analytics_ssaid_collection_enabled`, `google_analytics_automatic_screen_reporting_enabled`, all four `google_analytics_default_allow_*` consent flags, `firebase_performance_collection_enabled`, `firebase_crashlytics_collection_enabled`, and `firebase_sessions_enabled` to `false`.
   - Forces `firebase_analytics_collection_deactivated` and `firebase_performance_collection_deactivated` to `true`.
