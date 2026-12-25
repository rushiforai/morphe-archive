// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/privacy/Fingerprints.kt
package me.toidicakhia.patches.w3schools.misc.privacy

import app.morphe.patcher.Fingerprint

internal object FacebookAutoLogAppEventsEnabledFingerprint : Fingerprint(definingClass = "Lcom/facebook/FacebookSdk;",
    name = "getAutoLogAppEventsEnabled", isStatic = true,
    returnType = "Z", parameters = emptyList())

internal object FacebookAdvertiserIdCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/FacebookSdk;", name = "getAdvertiserIDCollectionEnabled",
    isStatic = true, returnType = "Z", parameters = emptyList())

internal object FacebookCodelessSetupEnabledFingerprint : Fingerprint(definingClass = "Lcom/facebook/FacebookSdk;",
    name = "getCodelessSetupEnabled", isStatic = true,
    returnType = "Z", parameters = emptyList())

internal object FacebookPublishInstallAsyncFingerprint : Fingerprint(definingClass = "Lcom/facebook/FacebookSdk;",
    name = "publishInstallAsync", isStatic = true,
    returnType = "V", parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"))

internal object FacebookAppEventsManagerStartFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsManager;", name = "start",
    isStatic = true, returnType = "V", parameters = emptyList())

internal object FacebookLogActivateAppEventFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/internal/AutomaticAnalyticsLogger;", name = "logActivateAppEvent",
    isStatic = true, returnType = "V", parameters = emptyList())

internal object FacebookImplicitPurchaseLoggingEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/internal/AutomaticAnalyticsLogger;",
    name = "isImplicitPurchaseLoggingEnabled", isStatic = true,
    returnType = "Z", parameters = emptyList())

internal object FacebookStartIapLoggingFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/iap/InAppPurchaseAutoLogger;",
    name = "startIapLogging",
    isStatic = true,
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/facebook/appevents/iap/InAppPurchaseUtils${'$'}BillingClientVersion;",
    ),
)

internal object FacebookGpsAraEnableFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/gps/ara/GpsAraTriggersManager;", name = "enable",
    isStatic = true, returnType = "V", parameters = emptyList())

internal object FacebookGpsPaEnableFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/gps/pa/PACustomAudienceClient;", name = "enable",
    isStatic = true, returnType = "V", parameters = emptyList())

internal object FacebookGpsTopicsEnableFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/gps/topics/GpsTopicsManager;", name = "enableTopicsObservation",
    isStatic = true, returnType = "V", parameters = emptyList())

internal object FacebookAndroidIdViaReflectionFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/internal/AttributionIdentifiers${'$'}Companion;", name = "getAndroidIdViaReflection",
    returnType = "Lcom/facebook/internal/AttributionIdentifiers;", parameters = listOf("Landroid/content/Context;"))

internal object FacebookAndroidIdViaServiceFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/internal/AttributionIdentifiers${'$'}Companion;", name = "getAndroidIdViaService",
    returnType = "Lcom/facebook/internal/AttributionIdentifiers;", parameters = listOf("Landroid/content/Context;"))

internal object FacebookInstallReferrerTryUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/internal/InstallReferrerUtil;", name = "tryUpdateReferrerInfo",
    isStatic = true,
    returnType = "V", parameters = listOf("Lcom/facebook/internal/InstallReferrerUtil${'$'}Callback;"))

internal object RevenueCatDiagnosticsTrackEntryFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsTracker;", name = "trackEvent",
    returnType = "V", parameters = listOf("Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsEntry;"))

internal object RevenueCatDiagnosticsTrackNameMapFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsTracker;", name = "trackEvent",
    returnType = "V",
    parameters = listOf("Lcom/revenuecat/purchases/common/diagnostics/DiagnosticsEntryName;", "Ljava/util/Map;"))

internal object RevenueCatEventsTrackFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/events/EventsManager;", name = "track",
    returnType = "V", parameters = listOf("Lcom/revenuecat/purchases/common/events/FeatureEvent;"))

internal object RevenueCatEventsFlushFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/common/events/EventsManager;", name = "flushEvents",
    returnType = "V", parameters = listOf("Lcom/revenuecat/purchases/common/Delay;"))
