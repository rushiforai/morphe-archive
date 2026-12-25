package app.template.patches.kimi

import app.morphe.patcher.Fingerprint

// Verified against Kimi 3.2.3 (395).
internal val kimiEventSink = Fingerprint(
    definingClass = "Luf/i;",
    name = "T",
    returnType = "V",
    parameters = emptyList(),
)

/** Kimi's event forwarder: hands event params to ByteDance AppLog and the Kimi event bus. */
internal val kimiAppLogEventForwarder = Fingerprint(
    definingClass = "Ljv/b;",
    name = "h",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lp00/i;"),
)

/** Direct ByteDance AppLog event call, belt-and-suspenders for the app's forwarder. */
internal val byteDanceAppLogEvent = Fingerprint(
    definingClass = "Lcom/bytedance/bdtracker/d;",
    name = "onEventV3",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
)

/** Direct ALink attribution activation on the ByteDance tracker wrapper. */
internal val byteDanceActivateALink = Fingerprint(
    definingClass = "Lcom/bytedance/bdtracker/d;",
    name = "activateALink",
    returnType = "V",
    parameters = listOf("Landroid/net/Uri;"),
)

internal val monitorCrashStart = Fingerprint(
    definingClass = "Lcom/apm/insight/MonitorCrash;",
    name = "start",
    returnType = "V",
    parameters = emptyList(),
)

internal val monitorCrashAppLog = Fingerprint(
    definingClass = "Lcom/apm/insight/MonitorCrash;",
    name = "initAppLog",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z"),
)

internal val monitorCrashAppLogAsync = Fingerprint(
    definingClass = "Lcom/apm/insight/MonitorCrash;",
    name = "initAppLogAsync",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Z"),
)

internal val apmInsightInitialization = Fingerprint(
    definingClass = "Lcom/bytedance/apm/insight/ApmInsight;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/bytedance/apm/insight/ApmInsightInitConfig;",
    ),
)

internal val apmInsightStart = Fingerprint(
    definingClass = "Lcom/bytedance/apm/insight/ApmInsight;",
    name = "start",
    returnType = "V",
    parameters = listOf("Lcom/bytedance/apm/insight/ApmInsightInitConfig;"),
)

internal val appsFlyerStart = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

internal val appsFlyerStartWithListener = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "start",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/appsflyer/attribution/AppsFlyerRequestListener;",
    ),
)

internal val appsFlyerLogEvent = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"),
)

internal val appsFlyerLogEventWithListener = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lcom/appsflyer/attribution/AppsFlyerRequestListener;",
    ),
)

internal val appsFlyerLogSession = Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFa1uSDK;",
    name = "logSession",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal val firebaseLogEvent = Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

internal val firebaseCollectionEnabled = Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

/** The ListPromotionalAssets coroutine, now in jx/c under 3.2.3. */
internal val promotionalAssets = Fingerprint(
    definingClass = "Ljx/c;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "Ldb0/c;"),
)

/** Model availability predicate; keep the original body for the off state. */
internal val kimiModelAvailabilityGate = Fingerprint(
    definingClass = "Ll0/g;",
    name = "l",
    returnType = "Z",
    parameters = listOf("Lws/t2;", "Lxt/h2;"),
)

/** Kimi's AB-variable plugin-list gate (abconfig.a: !internal && o() && b.c()). */
internal val kimiAbPluginListGate = Fingerprint(
    definingClass = "Lcom/moonshot/kimichat/abconfig/a;",
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
)

/** Kimi's AB-variable plugin-enabled gate (abconfig.a.c: DisablePlugin == 0). */
internal val kimiAbPluginEnabledGate = Fingerprint(
    definingClass = "Lcom/moonshot/kimichat/abconfig/a;",
    name = "c",
    returnType = "Z",
    parameters = emptyList(),
)

/** Kimi's AB-variable AudioTranscription gate (abconfig.a.b: audio_transcription_exp == "1"). */
internal val kimiAudioTranscriptionGate = Fingerprint(
    definingClass = "Lcom/moonshot/kimichat/abconfig/a;",
    name = "b",
    returnType = "Z",
    parameters = emptyList(),
)

/** Kimi's AB-variable Claw-group gate (abconfig.a.d: has_claw_group == "1"). */
internal val kimiAbClawGroupGate = Fingerprint(
    definingClass = "Lcom/moonshot/kimichat/abconfig/a;",
    name = "d",
    returnType = "Z",
    parameters = emptyList(),
)

/** Build-flavor internal check: gates the hidden debug panel (and env overrides). */
internal val kimiInternalFlavor = Fingerprint(
    definingClass = "Lh00/d;",
    name = "e",
    returnType = "Z",
    parameters = emptyList(),
)

/** ASR debug-panel availability check (seeded from the debug_enable store). */
internal val kimiAsrDebugPanel = Fingerprint(
    definingClass = "Lvv/v1;",
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
)

// ─── In-app settings entry (Kimi 3.2.3, Compose-only UI) ────────────────────

/** Kimi's single activity: captures the window the Morphe entry is attached to. */
internal val kimiMainActivityOnCreate = Fingerprint(
    definingClass = "Lcom/moonshot/kimichat/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** One handler is constructed per hub row while the hub composes (3.2.3: p50/u1; 3.2.5: p50/t1;). */
internal val kimiHubRowHandler = Fingerprint(
    custom = { method, classDef ->
        (classDef.type == "Lp50/u1;" || classDef.type == "Lp50/t1;") &&
            method.name == "<init>" && method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == listOf("Lka/b0;", "I")
    },
)

/** Kimi's own navigator: destination transitions (push/pop/replace). 3.2.5 flattened the owner to Lkao;. */
internal fun matchesKimiNav(classType: String, methodName: String, returnType: String, parameters: List<String>): Boolean =
    (classType == "Lka/o;" || classType == "Lkao;") && methodName in setOf("a", "c", "f") &&
        returnType == "V" && parameters == listOf("Lka/l;")

internal val kimiNavPush = Fingerprint(
    custom = { method, classDef ->
        (classDef.type == "Lka/o;" || classDef.type == "Lkao;") &&
            method.name == "a" && method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == listOf("Lka/l;")
    },
)

internal val kimiNavPop = Fingerprint(
    custom = { method, classDef ->
        (classDef.type == "Lka/o;" || classDef.type == "Lkao;") &&
            method.name == "c" && method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == listOf("Lka/l;")
    },
)

internal val kimiNavReplace = Fingerprint(
    custom = { method, classDef ->
        (classDef.type == "Lka/o;" || classDef.type == "Lkao;") &&
            method.name == "f" && method.returnType == "V" &&
            method.parameterTypes.map { it.toString() } == listOf("Lka/l;")
    },
)
