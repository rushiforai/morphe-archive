/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0. The consent, Blend, Firebase, MoEngage, DataStore and
 * Crashlytics hooks beyond upstream's AppsFlyer start are new work for this bundle.
 */

package dev.hyzor.patches.oneweather.tracking

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import dev.hyzor.patches.oneweather.shared.Constants.APPSFLYER_SDK
import dev.hyzor.patches.oneweather.shared.Constants.COMMON_PREF_MANAGER

/** The owlabs analytics library's event type, funneled to every tracker sink. */
private const val ANALYTICS_EVENT = "Lcom/owlabs/analytics/events/Event;"

/**
 * `AppsFlyerSdk.start(Context, CommonPrefManager, String, Z, AppsFlyerConversionListener,
 * FlavourManager)V` (13.2.0: the obfuscated `g`; the class is not obfuscated).
 *
 * The app's own wrapper method that initialises and starts the AppsFlyer SDK with the
 * conversion listener that fires the install/open attribution events. Making it a no-op
 * keeps every later `logEvent` call inert — AppsFlyer never registers a session to attach
 * them to.
 */
internal object AppsFlyerStartFingerprint : Fingerprint(
    definingClass = APPSFLYER_SDK,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        COMMON_PREF_MANAGER,
        "Ljava/lang/String;",
        "Z",
        "Lcom/appsflyer/AppsFlyerConversionListener;",
        "Lcom/oneweather/flavour/FlavourManager;",
    ),
)

/**
 * `GoogleMobileAdsConsentManager.gatherConsent(Activity, OnConsentGatheringCompleteListener)V`
 * (13.2.0: the obfuscated `f`; the class is not obfuscated).
 *
 * Called from `BaseHomeViewModel` on every home startup: it runs the UMP
 * `requestConsentInfoUpdate` network call and then, on success, shows Google's consent
 * dialog. No-oping it skips both — the dialog never appears and `canRequestAds()` keeps
 * returning false on a fresh install, so the ad SDKs (gated on it) never initialise. The
 * private static lambda helper has the same parameter list but is `private static`, which
 * the access-flag filter excludes.
 */
internal object ConsentGatherFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/blendadsdk/GoogleMobileAdsConsentManager;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/oneweather/blendadsdk/GoogleMobileAdsConsentManager\$OnConsentGatheringCompleteListener;",
    ),
)

/**
 * `BlendAdSdkManager.init(Continuation)Object` (13.2.0: the obfuscated `F`).
 *
 * The suspend initialiser of the Blend ad aggregator (which in turn starts InMobi,
 * CloudX and the blend session/attribution pipeline with the identity manager's user id).
 * Returning `Unit` makes every init path complete without starting the SDK; with the
 * consent gather no-op keeping `canRequestAds()` false, nothing re-arms it. The class is
 * not obfuscated and the `(Continuation)Object` signature is unique on it.
 */
internal object BlendInitFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/blendadsdk/BlendAdSdkManager;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/Continuation;"),
)

/**
 * The three `FirebaseAnalytics` SDK surfaces the app's event code funnels through.
 * 13.2.0 keeps their real names (`logEvent`, `setUserProperty`, `setUserId`) and each
 * signature is unique on the class; the methods are `public` but not `final`, so no
 * access-flag filter is applied.
 */
internal object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

internal object FirebaseSetUserPropertyFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setUserProperty",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

internal object FirebaseSetUserIdFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setUserId",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/**
 * The owlabs funnel's three tracker sinks. `FirebaseTracker` needs no hooks of its own —
 * every method ends in the `FirebaseAnalytics` SDK calls above — but MoEngage and the
 * DataStore (Swish) pipeline run their own transports, so their event and user-attribute
 * entries are no-oped. The classes and the `b`/`a`/`d`/`c` names are the analytics
 * library's own API; they are not obfuscated in 13.2.0.
 */
internal object MoEngageEventFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;",
    name = "b",
    returnType = "V",
    parameters = listOf(ANALYTICS_EVENT),
)

internal object MoEngageUserAttributeFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Object;"),
)

internal object MoEngageUserAttributesMapFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/analyticslibrary/moengage/MoEngageTracker;",
    name = "d",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;"),
)

/**
 * `MoEAnalyticsHelper.trackEvent(Context, String, Properties)V`.
 *
 * MoEngage's own event funnel: both the owlabs `MoEngageTracker` and the SDK's internal
 * handlers (activity lifecycle, token events) end here, so this one no-op covers the
 * app's events and the SDK's own. Push delivery goes through MoEngage's push helpers and
 * is untouched.
 */
internal object MoEngageSdkTrackEventFingerprint : Fingerprint(
    definingClass = "Lcom/moengage/core/analytics/MoEAnalyticsHelper;",
    name = "trackEvent",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/moengage/core/Properties;",
    ),
)

internal object DataStoreEventFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;",
    name = "b",
    returnType = "V",
    parameters = listOf(ANALYTICS_EVENT),
)

internal object DataStoreUserAttributeFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Object;"),
)

internal object DataStoreUserAttributesMapFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;",
    name = "d",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;"),
)

internal object DataStoreHashMapFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/common/dataStore/tracker/DataStoreTracker;",
    name = "c",
    returnType = "V",
    parameters = listOf("Ljava/util/HashMap;"),
)

/**
 * `DataStoreInitiator.b()Z`.
 *
 * The owlabs Initiator's build step that constructs the Swish `AnalyticsSDK` with its
 * plugin list. Left alone, the Swish SDK generates its own INSTALL event (device model,
 * locale, app-set id) and posts it to `events.swishapps.ai` through a WorkManager worker
 * — before any of the tracker hooks above run. Returning true without building leaves the
 * SDK null: `DataStoreTracker` already null-checks it, and the owlabs init continues.
 */
internal object DataStoreInitFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/common/dataStore/tracker/DataStoreInitiator;",
    name = "b",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * `CrashlyticsManager`'s four reporting entry points. The FirebaseCrashlytics instance is
 * resolved lazily inside them, so no-oping all four both silences crash reporting and
 * keeps the SDK from initialising at all.
 */
internal object CrashlyticsLogFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/core/crashlytics/CrashlyticsManager;",
    name = "d",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object CrashlyticsExceptionFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/core/crashlytics/CrashlyticsManager;",
    name = "e",
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
)

internal object CrashlyticsKeyFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/core/crashlytics/CrashlyticsManager;",
    name = "f",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

internal object CrashlyticsUserIdFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/core/crashlytics/CrashlyticsManager;",
    name = "g",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)
