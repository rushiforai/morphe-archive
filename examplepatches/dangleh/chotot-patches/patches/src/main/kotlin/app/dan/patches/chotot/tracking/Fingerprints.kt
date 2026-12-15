package app.dan.patches.chotot.tracking

import app.morphe.patcher.Fingerprint

// Carousell ECS analytics wrapper. Every CoreCTTracking.logEvent() ends here and is fanned
// out to the "ECS" engine (gateway.chotot.com/ecs-svc) and the "GA" engine (GA4).
// 6 registers / 3 ins: v0..v2 are free.
object AnalyticsManagerLogFingerprint : Fingerprint(
    definingClass = "Lcom/thecarousell/ecs/wrapper/AnalyticsManager;",
    name = "log",
    returnType = "V",
    parameters = listOf("Lcom/thecarousell/ecs/wrapper/AnalyticsEvent;", "Ljava/util/Map;"),
)

// Google Tag Manager custom tag providers. GTM forwards GA4 events to these, and each one
// re-sends the event to another vendor. Every execute(Map) has at least 5 free registers.
private fun tagProvider(vendor: String) = Fingerprint(
    definingClass = "Lcom/chotot/vn/utils/functioncall/$vendor/CTTagProvider;",
    name = "execute",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;"),
)

val TagProviderFingerprints = listOf("airbridge", "cts", "fb", "onflow").map(::tagProvider)

// App wrapper around com.facebook.appevents.AppEventsLogger. The SDK methods themselves have
// no free registers, so the conditional hook goes here (9 registers / 3 ins).
object FacebookLoggerLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/sd/commons/marketing/FacebookLogger;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
)

// 2 registers / 2 ins: the hook rewrites p1 in place, no scratch register needed.
object SetAnalyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

object SetCrashlyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

object SetCrashlyticsCollectionEnabledBoxedFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

// 39 registers / 1 in: p0 is v38, so the hook must use invoke-static/range.
object AirbridgeOptionBuilderBuildFingerprint : Fingerprint(
    definingClass = "Lco/ab180/airbridge/AirbridgeOptionBuilder;",
    name = "build",
    returnType = "Lco/ab180/airbridge/AirbridgeOption;",
    parameters = listOf(),
)
