package app.template.patches.kimi

import app.morphe.patcher.Fingerprint

// Verified against Kimi 3.2.3 (395), 3.2.5 (397) and 3.2.6 (398).
/** Kimi's event sink. 3.2.3/3.2.5: Luf/i;.T()V; 3.2.6: Loq/w0;.o()V. */
internal fun matchesKimiEventSink(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = returnType == "V" && parameters.isEmpty() && (
    (classType == "Luf/i;" && methodName == "T") ||
        (classType == "Loq/w0;" && methodName == "o")
    )

internal val kimiEventSink = Fingerprint(
    custom = { method, classDef ->
        matchesKimiEventSink(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** Kimi's event forwarder: hands event params to ByteDance AppLog and the Kimi event bus.
 *  3.2.3/3.2.5: Ljv/b;.h(String, Lp00/i;)V; 3.2.6: Lkv/b;.h(String, Lt00/h;)V. */
internal fun matchesKimiAppLogEventForwarder(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = methodName == "h" && returnType == "V" && (
    (classType == "Ljv/b;" && parameters == listOf("Ljava/lang/String;", "Lp00/i;")) ||
        (classType == "Lkv/b;" && parameters == listOf("Ljava/lang/String;", "Lt00/h;"))
    )

internal val kimiAppLogEventForwarder = Fingerprint(
    custom = { method, classDef ->
        matchesKimiAppLogEventForwarder(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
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

/** The ListPromotionalAssets coroutine. 3.2.3/3.2.5: Ljx/c;.a(Z, Ldb0/c;);
 *  3.2.6: Llx/c;.a(Z, Lrb0/c;). */
internal fun matchesPromotionalAssets(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = methodName == "a" && returnType == "Ljava/lang/Object;" && (
    (classType == "Ljx/c;" && parameters == listOf("Z", "Ldb0/c;")) ||
        (classType == "Llx/c;" && parameters == listOf("Z", "Lrb0/c;"))
    )

internal val promotionalAssets = Fingerprint(
    custom = { method, classDef ->
        matchesPromotionalAssets(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** Model availability predicate; keep the original body for the off state.
 *  3.2.3/3.2.5: Ll0/g;.l(Lws/t2; Lxt/h2;)Z; 3.2.6: Ljq/t6;.n(Lws/t2; Lxt/i2;)Z. */
internal fun matchesKimiModelAvailabilityGate(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = returnType == "Z" && (
    (classType == "Ll0/g;" && methodName == "l" &&
        parameters == listOf("Lws/t2;", "Lxt/h2;")) ||
        (classType == "Ljq/t6;" && methodName == "n" &&
            parameters == listOf("Lws/t2;", "Lxt/i2;"))
    )

internal val kimiModelAvailabilityGate = Fingerprint(
    custom = { method, classDef ->
        matchesKimiModelAvailabilityGate(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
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

/** Build-flavor internal check: gates the hidden debug panel (and env overrides).
 *  3.2.3/3.2.5: Lh00/d;.e()Z; 3.2.6: Ll00/c;.e()Z. */
internal fun matchesKimiInternalFlavor(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = methodName == "e" && returnType == "Z" && parameters.isEmpty() &&
    (classType == "Lh00/d;" || classType == "Ll00/c;")

internal val kimiInternalFlavor = Fingerprint(
    custom = { method, classDef ->
        matchesKimiInternalFlavor(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/** ASR debug-panel availability check (seeded from the debug_enable store).
 *  3.2.3/3.2.5: Lvv/v1;.a()Z; 3.2.6: Lwv/m2;.a()Z. */
internal fun matchesKimiAsrDebugPanel(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean = methodName == "a" && returnType == "Z" && parameters.isEmpty() &&
    (classType == "Lvv/v1;" || classType == "Lwv/m2;")

internal val kimiAsrDebugPanel = Fingerprint(
    custom = { method, classDef ->
        matchesKimiAsrDebugPanel(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

// ─── In-app settings entry (Kimi 3.2.3, Compose-only UI) ────────────────────

/** Kimi's single activity: captures the window the Morphe entry is attached to. */
internal val kimiMainActivityOnCreate = Fingerprint(
    definingClass = "Lcom/moonshot/kimichat/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** One handler is constructed per hub row while the hub composes
 *  (3.2.3: p50/u1; 3.2.5: p50/t1; 3.2.6: t50/b with the Lka/c0 host). */
internal val kimiHubRowHandler = Fingerprint(
    custom = { method, classDef ->
        if (method.name != "<init>" || method.returnType != "V") {
            false
        } else {
            val parameters = method.parameterTypes.map { it.toString() }
            ((classDef.type == "Lp50/u1;" || classDef.type == "Lp50/t1;") &&
                parameters == listOf("Lka/b0;", "I")) ||
                (classDef.type == "Lt50/b;" &&
                    parameters == listOf("Lka/c0;", "I"))
        }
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
