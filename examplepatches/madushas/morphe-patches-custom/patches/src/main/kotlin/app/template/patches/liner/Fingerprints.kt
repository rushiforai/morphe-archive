package app.template.patches.liner

import app.morphe.patcher.Fingerprint

/** Verified anchors for Liner 26.45.0. */

internal val linerMainActivityOnCreate = Fingerprint(
    definingClass = "Lcom/getliner/liner/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal val linerPlayServicesAvailable = Fingerprint(
    definingClass = "Lcom/reactnativegooglesignin/RNGoogleSigninModule;",
    name = "playServicesAvailable",
    returnType = "V",
    parameters = listOf("Z", "Lcom/facebook/react/bridge/Promise;"),
)

internal val linerGmsAvailability1 = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
)

internal val linerGmsAvailability2 = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

internal val linerSentryInit = Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryAndroid;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lio/sentry/ILogger;",
        "Lio/sentry/Sentry\$OptionsConfiguration;",
    ),
)

internal val linerAirbridgeInit = Fingerprint(
    definingClass = "Lco/ab180/airbridge/reactnative/AirbridgeReactNative;",
    name = "initializeSDK",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Application;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

internal val linerFirebaseLogEvent = Fingerprint(
    definingClass = "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

internal val linerVelocityInitSdk = Fingerprint(
    definingClass = "Lio/velocityads/sdk/VelocityAds;",
    name = "initSDK",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lio/velocityads/sdk/models/VelocityAdsInitRequest;",
        "Lio/velocityads/sdk/listeners/VelocityAdsInitListener;",
    ),
)

internal val linerVelocityLoadAd = Fingerprint(
    definingClass = "Lio/velocityads/sdk/models/VelocityNativeAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Lio/velocityads/sdk/listeners/VelocityNativeAdListener;"),
)

/** Liner publishes its own dynamic launcher shortcuts through expo-quick-actions,
 *  which replaces the whole dynamic list and would wipe the Morphe shortcut. */
internal val linerQuickActionsSetShortcuts = Fingerprint(
    definingClass = "Lexpo/modules/quickactions/ExpoQuickActionsModule;",
    name = "setShortcuts",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
)
