package app.template.patches.sider

import app.morphe.patcher.Fingerprint

/** Verified anchors for Sider 4.1.0 and 4.2.1. */

internal val siderMainActivityOnCreate = Fingerprint(
    definingClass = "Lai/sider/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Sider navigation controller: selects the active Home tab (Profile/Settings, etc.).
 *  4.1.0: Lcza;.t(Ljm7;)V; 4.2.1: Lq1b;.t(Lfn7;)V. The 4.2.1 Profile route is
 *  `La8d;` (class name reported to SiderHooks.onTab as `a8d`; 4.1.0 was `h5d`). */
internal fun matchesSiderSelectTab(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = methodName == "t" && returnType == "V" && (
    (classType == "Lcza;" && parameters == listOf("Ljm7;")) ||
        (classType == "Lq1b;" && parameters == listOf("Lfn7;"))
    )

internal val siderSelectTab = Fingerprint(
    custom = { method, classDef ->
        matchesSiderSelectTab(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** AppsFlyer init + start orchestrator. 4.1.0: Lfa0;.a(Lue4;)V; 4.2.1 starts the
 *  SDK through concrete AFa1tSDK.start()V (also covered by the init guard). */
internal fun matchesSiderAppsFlyerStart(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = returnType == "V" && (
    (classType == "Lfa0;" && methodName == "a" && parameters == listOf("Lue4;")) ||
        (classType == "Lcom/appsflyer/internal/AFa1tSDK;" &&
            methodName == "start" && parameters.isEmpty())
    )

internal val siderAppsFlyerStart = Fingerprint(
    custom = { method, classDef ->
        matchesSiderAppsFlyerStart(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** AppsFlyer start overload that accepts a request listener (4.2.1+). */
internal val siderAppsFlyerStartWithListener = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1tSDK;",
    name = "start",
    returnType = "V",
    parameters = listOf("Lcom/appsflyer/share/attribution/AppsFlyerRequestListener;"),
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

/** androidx.credentials framework provider (obfuscated; 4.1.0: Ld15;, 4.2.1: Ld25;). */
internal fun matchesSiderCredentialFramework(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean {
    if (methodName != "onGetCredential" || returnType != "V") return false
    val old = listOf(
        "Landroid/content/Context;", "Lad7;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lp05;",
    )
    val new = listOf(
        "Landroid/content/Context;", "Lyd7;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lp15;",
    )
    return (classType == "Ld15;" && parameters == old) ||
        (classType == "Ld25;" && parameters == new)
}

internal val siderCredentialFrameworkGet = Fingerprint(
    custom = { method, classDef ->
        matchesSiderCredentialFramework(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** androidx.credentials play-services provider (named; accepts old and new request/callback types). */
internal fun matchesSiderCredentialPlayServices(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean {
    if (classType != "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;" ||
        methodName != "onGetCredential" || returnType != "V"
    ) return false
    val old = listOf(
        "Landroid/content/Context;", "Lad7;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lp05;",
    )
    val new = listOf(
        "Landroid/content/Context;", "Lyd7;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lp15;",
    )
    return parameters == old || parameters == new
}

internal val siderCredentialPlayServicesGet = Fingerprint(
    custom = { method, classDef ->
        matchesSiderCredentialPlayServices(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** Bundled play-services-base availability check; gates the play-services
 *  provider's isAvailableOnDevice under MicroG. 4.1.0: Lpe7;, 4.2.1: Lmf7;. */
internal fun matchesSiderGmsAvailability(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = methodName == "b" && returnType == "I" &&
    parameters == listOf("Landroid/content/Context;", "I") &&
    (classType == "Lpe7;" || classType == "Lmf7;")

internal val siderGmsAvailability = Fingerprint(
    custom = { method, classDef ->
        matchesSiderGmsAvailability(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** Firebase Analytics' Scion frontend task runner: every logEvent, user
 *  property and screen-view dispatch funnels through this single method.
 *  4.1.0: Lzch;.a(Ltch;)V; 4.2.1: Lsfh;.a(Lmfh;)V. */
internal fun matchesSiderFirebaseDispatch(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = methodName == "a" && returnType == "V" && (
    (classType == "Lzch;" && parameters == listOf("Ltch;")) ||
        (classType == "Lsfh;" && parameters == listOf("Lmfh;"))
    )

internal val siderFirebaseDispatch = Fingerprint(
    custom = { method, classDef ->
        matchesSiderFirebaseDispatch(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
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
 *  build the Intent and immediately startActivity it. 4.1.0: btg.J(Context, qof);
 *  4.2.1: rrh.U(Context, UpgradeRequest = Lkrf;). */
internal fun matchesSiderUpgradeIntentFactory(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = returnType == "Landroid/content/Intent;" && (
    (classType == "Lbtg;" && methodName == "J" &&
        parameters == listOf("Landroid/content/Context;", "Lqof;")) ||
        (classType == "Lrrh;" && methodName == "U" &&
            parameters == listOf("Landroid/content/Context;", "Lkrf;"))
    )

internal val siderUpgradeIntentFactory = Fingerprint(
    custom = { method, classDef ->
        matchesSiderUpgradeIntentFactory(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** Upgrade-screen navigation posts (UpgradeRequest) on the app's navigation bus:
 *  prompt sites build the request and these two functions emit it.
 *  4.1.0: Lq3a;.G(Lcza;Lqof;)V / J(Lqof;)V; 4.2.1: Lky9;.L(Lq1b;Lkrf;)V / R(Lkrf;)V. */
internal fun matchesSiderUpgradeNavBus(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean {
    if (returnType != "V") return false
    val old = classType == "Lq3a;" && (
        (methodName == "G" && parameters == listOf("Lcza;", "Lqof;")) ||
            (methodName == "J" && parameters == listOf("Lqof;"))
        )
    val new = classType == "Lky9;" && (
        (methodName == "L" && parameters == listOf("Lq1b;", "Lkrf;")) ||
            (methodName == "R" && parameters == listOf("Lkrf;"))
        )
    return old || new
}

internal val siderUpgradeNavBus = Fingerprint(
    custom = { method, classDef ->
        matchesSiderUpgradeNavBus(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        ) && method.name in setOf("G", "L")
    },
)

internal val siderUpgradeNavBusDirect = Fingerprint(
    custom = { method, classDef ->
        matchesSiderUpgradeNavBus(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        ) && method.name in setOf("J", "R")
    },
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
