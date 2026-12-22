package app.template.patches.sider

import app.morphe.patcher.Fingerprint

/** Verified anchors for Sider 4.1.0. */

internal val siderMainActivityOnCreate = Fingerprint(
    definingClass = "Lai/sider/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Sider navigation controller: selects the active bottom tab (Pro or Home, etc.). */
internal val siderSelectTab = Fingerprint(
    definingClass = "Lcza;",
    name = "t",
    returnType = "V",
    parameters = listOf("Ljm7;"),
)

/** AppsFlyer init + start orchestrator (called from MainActivity.onCreate). */
internal val siderAppsFlyerStart = Fingerprint(
    definingClass = "Lfa0;",
    name = "a",
    returnType = "V",
    parameters = listOf("Lue4;"),
)

/** Concrete AppsFlyer SDK initialization; returning this when disabled avoids referrer/executor setup. */
internal val siderAppsFlyerInit = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1tSDK;",
    name = "init",
    returnType = "Lcom/appsflyer/AppsFlyerLib;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/appsflyer/share/AppsFlyerConversionListener;",
        "Landroid/content/Context;",
    ),
)

/** AppsFlyer event chokepoint (3-arg overload) shared by login, registration and purchase wrappers. */
internal val siderAppsFlyerLogEvent = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1tSDK;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
    ),
)

/** AppsFlyer event chokepoint (4-arg overload with request listener). */
internal val siderAppsFlyerLogEventWithListener = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1tSDK;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;",
    ),
)

/** androidx.credentials framework provider (obfuscated). */
internal val siderCredentialFrameworkGet = Fingerprint(
    definingClass = "Ld15;",
    name = "onGetCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lad7;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Lp05;",
    ),
)

/** androidx.credentials play-services provider (named). */
internal val siderCredentialPlayServicesGet = Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onGetCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lad7;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Lp05;",
    ),
)

/** Bundled play-services-base availability check (obfuscated); gates the
 *  play-services provider's isAvailableOnDevice under MicroG. */
internal val siderGmsAvailability = Fingerprint(
    definingClass = "Lpe7;",
    name = "b",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

/** Firebase Analytics' Scion frontend task runner: every logEvent, user
 *  property and screen-view dispatch funnels through this single method. */
internal val siderFirebaseDispatch = Fingerprint(
    definingClass = "Lzch;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ltch;"),
)

/** AWS Amplify/Clickstream initialization entry point. */
internal val siderAmplifyInit = Fingerprint(
    definingClass = "Lvm;",
    name = "c",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/** AWS Amplify Clickstream analytics category: recordEvent(String) is one
 *  event chokepoint (the app also uses the behavior overload and identify/global properties). */
internal val siderAmplifyRecordEvent = Fingerprint(
    definingClass = "Lcom/amplifyframework/analytics/AnalyticsCategory;",
    name = "recordEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** Amplify recordEvent(AnalyticsEventBehavior) overload used by all c74 app events. */
internal val siderAmplifyRecordEventBehavior = Fingerprint(
    definingClass = "Lcom/amplifyframework/analytics/AnalyticsCategory;",
    name = "recordEvent",
    returnType = "V",
    parameters = listOf("Lcom/amplifyframework/analytics/AnalyticsEventBehavior;"),
)

internal val siderAmplifyIdentifyUser = Fingerprint(
    definingClass = "Lcom/amplifyframework/analytics/AnalyticsCategory;",
    name = "identifyUser",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/amplifyframework/analytics/UserProfile;"),
)

internal val siderAmplifyRegisterGlobalProperties = Fingerprint(
    definingClass = "Lcom/amplifyframework/analytics/AnalyticsCategory;",
    name = "registerGlobalProperties",
    returnType = "V",
    parameters = listOf("Lcom/amplifyframework/analytics/AnalyticsProperties;"),
)

internal val siderAmplifyFlushEvents = Fingerprint(
    definingClass = "Lcom/amplifyframework/analytics/AnalyticsCategory;",
    name = "flushEvents",
    returnType = "V",
    parameters = emptyList(),
)

/** Direct upgrade-screen intent factory: callers that bypass the navigation bus
 *  use btg.J(Context, qof) and immediately startActivity the returned Intent. */
internal val siderUpgradeIntentFactory = Fingerprint(
    definingClass = "Lbtg;",
    name = "J",
    returnType = "Landroid/content/Intent;",
    parameters = listOf("Landroid/content/Context;", "Lqof;"),
)

/** Upgrade-screen navigation posts (UpgradeRequest) on the app's navigation
 *  bus: prompt sites build the request and these two functions emit it
 *  (R8-renamed single letters; jadx's deobf names were m15774G/m15777J). */
internal val siderUpgradeNavBus = Fingerprint(
    definingClass = "Lq3a;",
    name = "G",
    returnType = "V",
    parameters = listOf("Lcza;", "Lqof;"),
)

internal val siderUpgradeNavBusDirect = Fingerprint(
    definingClass = "Lq3a;",
    name = "J",
    returnType = "V",
    parameters = listOf("Lqof;"),
)

/**
 * Sider's push startup initializer: the single FCM entry that creates the
 * notification channels, fetches the device token and registers it with the
 * server. Its Object return is ignored by the startup framework, so an early
 * null return cleanly stops push registration.
 */
internal val siderPushInitializer = Fingerprint(
    definingClass = "Lai/sider/push/PushInitializer;",
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/content/Context;"),
)
