package dev.hyzor.patches.nytgames.tracking

import app.morphe.patcher.Fingerprint

/**
 * `Datadog.b(Lcom/nytimes/games/core/ReleaseAppCrosswordApplication;Lcom/datadog/android/core/configuration/Configuration;)Lcom/datadog/android/api/SdkCore;`
 * — `Datadog.initialize()` in Datadog's 2.x Android SDK, renamed by R8.
 *
 * Datadog is the app's RUM, log and tracing backend: `DatadogModule` builds the RUM
 * configuration, `DatadogGamesWebViewTracker` records the hybrid WebView sessions and the
 * OkHttp tracing interceptor attaches Datadog headers to every request. Only this entry point
 * starts the SDK; with it returning early, `Datadog.a(instanceName)` resolves to the SDK's
 * own no-op core and every logger/tracker the app builds becomes inert.
 *
 * The name is obfuscated, so the fingerprint pins the class, the obfuscated name and the
 * `(ReleaseAppCrosswordApplication, Configuration)` signature, which is unique in the class.
 * The first parameter is the app's own `Application` subclass: R8 narrowed it from
 * `Application` in 6.52.0, where the method also changed from returning `V` to returning the
 * created `SdkCore`. The sole caller (`DatadogModuleKt.c`) null-checks that result and skips
 * the rest of setup on null — the SDK itself already returns null when the site hash fails —
 * so returning null early is indistinguishable from a failed initialisation. 6.53.0 kept the same
 * class, name, signature and return type.
 */
object DatadogInitFingerprint : Fingerprint(
    definingClass = "Lcom/datadog/android/Datadog;",
    name = "b",
    returnType = "Lcom/datadog/android/api/SdkCore;",
    parameters = listOf(
        "Lcom/nytimes/games/core/ReleaseAppCrosswordApplication;",
        "Lcom/datadog/android/core/configuration/Configuration;",
    ),
)

/**
 * `DataCollectionArbiter.isAutomaticDataCollectionEnabled()Z` — Crashlytics' collection gate.
 *
 * The app's `CrosswordApplication.onCreate` calls
 * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled(true)` unconditionally, which overrides
 * the `firebase_crashlytics_collection_enabled` manifest value on every start. This getter is
 * what `CrashlyticsController` and `IdManager` consult before uploading a report, so forcing it
 * to `false` keeps the whole component silent even if something sets the flag back to true.
 */
object CrashlyticsCollectionFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;",
    name = "isAutomaticDataCollectionEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * `AppsFlyerLib.init(String, AppsFlyerConversionListener, Context)Lcom/appsflyer/AppsFlyerLib;`
 * — implemented by `com.appsflyer.internal.AFb1tSDK`, the SDK's singleton implementation class.
 *
 * `CrosswordApplication.onCreate` inlines the whole AppsFlyer setup (the NYT wrapper never
 * survives R8): `subscribeForDeepLink(...)`, then `init(apiKey, listener, app)`, then
 * `getAppsFlyerUID(app)` and `start(app)`. Patching `init` to return before it stores the key
 * and registers the conversion listener stops the attribution pipeline; [AppsFlyerStartFingerprint]
 * additionally stops the session that sends the install/open events.
 *
 * `AFb1tSDK` is an R8-obfuscated implementation name that moves with the AppsFlyer SDK, so it
 * is pinned together with `init`'s signature (unique in the class).
 */
object AppsFlyerInitFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFb1tSDK;",
    name = "init",
    returnType = "Lcom/appsflyer/AppsFlyerLib;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/appsflyer/AppsFlyerConversionListener;",
        "Landroid/content/Context;",
    ),
)

/**
 * `AFb1tSDK.start(Context)V` — the AppsFlyer session start the app calls right after `init`.
 *
 * This is the call that turns attribution into network traffic (install registration, session
 * events, deep-link resolution). Returning early leaves the SDK uninitialised and silent.
 */
object AppsFlyerStartFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFb1tSDK;",
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * `AFb1tSDK.getAppsFlyerUID(Context)Ljava/lang/String;` — the AppsFlyer device ID.
 *
 * `CrosswordApplication.onCreate` reads it and sends it to the app's own ET2 analytics as the
 * `appsflyer-id` event. Returning null makes that value empty, so the stored ID cannot be
 * re-linked to the attribution graph even if a future build starts AppsFlyer again.
 */
object AppsFlyerUidFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFb1tSDK;",
    name = "getAppsFlyerUID",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)
