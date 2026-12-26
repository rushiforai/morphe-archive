package app.template.patches.myworldlink.firebase

import app.morphe.patcher.Fingerprint

/*
 * Firebase Remote Config getters. These are stable SDK method signatures;
 * no obfuscated names are used.
 */
object RemoteConfigGetBooleanFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/FirebaseRemoteConfig;",
    name = "getBoolean",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

object RemoteConfigGetLongFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/FirebaseRemoteConfig;",
    name = "getLong",
    returnType = "J",
    parameters = listOf("Ljava/lang/String;"),
)

object RemoteConfigGetDoubleFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/FirebaseRemoteConfig;",
    name = "getDouble",
    returnType = "D",
    parameters = listOf("Ljava/lang/String;"),
)

/*
 * ConfigFetchHandler controls remote fetch/cache validity. Returning valid
 * for cached config prevents network fetches (client-side gate only).
 */
object ConfigFetchHandlerIsCacheValidFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/internal/ConfigFetchHandler;",
    name = "areCachedFetchConfigsValid",
    returnType = "Z",
    parameters = listOf("J", "Ljava/util/Date;"),
)

/*
 * FirebaseAnalytics SDK hooks. Stable public API signatures.
 */
object FirebaseAnalyticsSetCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)
