package app.bettercord.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Native entry-point guards; interfaces, constructors, cleanup and operational network APIs stay intact. */
internal object NativePrivacy {
    enum class Result { VOID, TRUE, FALSE, NULL, SELF, EMPTY_STRING, PROMISE_NULL, PROMISE_TRUE, PROMISE_FALSE, PROMISE_EMPTY_ARRAY, NO_AD_ID, AF_SUCCESS, EMPTY_MAP, PROFILE_START, AD_ID_MAP, CALLBACK_NULL, CALLBACK_FALSE, CALLBACK_EMPTY_STRING, BOXED_FALSE, THROWABLE_STRING }
    data class Target(val owner: String, val name: String, val parameters: List<String>, val returns: String, val result: Result) {
        fun matches(method: Method) = method.definingClass == owner && method.name == name &&
            method.parameterTypes.map { it.toString() } == parameters && method.returnType == returns
        fun prefix(method: Method): String {
            val impl = method.implementation
            require(matches(method) && impl != null) { "Native privacy ABI changed: $owner->$name" }
            val registers = impl.registerCount
            require(result == Result.VOID || registers >= 1)
            val isStatic = method.accessFlags and 8 != 0
            fun lastParameter(): Int = parameters.sumOf { if (it == "J" || it == "D") 2 else 1 } - if (isStatic) 1 else 0
            return when (result) {
                Result.VOID -> { require(returns == "V"); "return-void" }
                Result.TRUE, Result.FALSE -> {
                    require(returns == "Z" && registers >= 1)
                    "const/4 v0, ${if (result == Result.TRUE) "0x1" else "0x0"}\nreturn v0"
                }
                Result.NULL -> { require(returns.startsWith("L")); "const/4 v0, 0x0\nreturn-object v0" }
                Result.BOXED_FALSE -> {
                    require(returns == "Ljava/lang/Boolean;")
                    "sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object v0"
                }
                Result.THROWABLE_STRING -> {
                    require(isStatic && parameters == listOf("Ljava/lang/Throwable;") && returns == "Ljava/lang/String;" && registers <= 16)
                    "invoke-virtual {p0}, Ljava/lang/Throwable;->toString()Ljava/lang/String;\nmove-result-object v0\nreturn-object v0"
                }
                Result.CALLBACK_NULL, Result.CALLBACK_FALSE, Result.CALLBACK_EMPTY_STRING -> {
                    require(returns == "V" && parameters.last() == "Lcom/facebook/react/bridge/Callback;" && registers >= 2)
                    val value = when (result) {
                        Result.CALLBACK_FALSE -> "sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
                        Result.CALLBACK_EMPTY_STRING -> "const-string v1, \"\""
                        else -> "const/4 v1, 0x0"
                    }
                    "move-object/from16 v0, p${lastParameter()}\n$value\n" +
                        "filled-new-array {v1}, [Ljava/lang/Object;\nmove-result-object v1\n" +
                        "invoke-interface {v0, v1}, Lcom/facebook/react/bridge/Callback;->invoke([Ljava/lang/Object;)V\nreturn-void"
                }
                Result.SELF -> { require(!isStatic && returns == "Lcom/appsflyer/AppsFlyerLib;"); "return-object p0" }
                Result.EMPTY_STRING -> { require(returns == "Ljava/lang/String;"); "const-string v0, \"\"\nreturn-object v0" }
                Result.NO_AD_ID -> {
                    // An ad ID object saying what Android says after "Delete advertising ID": no ID, and
                    // limited ad tracking. Callers read its fields straight away, so null would crash them.
                    require(isStatic && parameters == listOf("Landroid/content/Context;") && returns.startsWith("L") && registers >= 3)
                    "new-instance v0, $returns\nconst-string v1, \"\"\nconst/4 v2, 0x1\n" +
                        "invoke-direct {v0, v1, v2}, $returns-><init>(Ljava/lang/String;Z)V\nreturn-object v0"
                }
                Result.PROMISE_EMPTY_ARRAY -> {
                    require(returns == "V" && parameters.last() == "Lcom/facebook/react/bridge/Promise;" && registers >= 2)
                    "move-object/from16 v0, p${lastParameter()}\n" +
                        "invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;\n" +
                        "move-result-object v1\n" +
                        "invoke-interface {v0, v1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V\nreturn-void"
                }
                Result.PROMISE_NULL, Result.PROMISE_TRUE, Result.PROMISE_FALSE -> {
                    require(returns == "V" && parameters.last() == "Lcom/facebook/react/bridge/Promise;" && registers >= 2)
                    val value = when (result) {
                        Result.PROMISE_TRUE -> "sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
                        Result.PROMISE_FALSE -> "sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
                        else -> "const/4 v1, 0x0"
                    }
                    // Copy first, then borrow low registers: some bridges have no spare locals.
                    "move-object/from16 v0, p${lastParameter()}\n$value\n" +
                        "invoke-interface {v0, v1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V\nreturn-void"
                }
                Result.EMPTY_MAP, Result.PROFILE_START, Result.AD_ID_MAP -> {
                    require(returns == "Lcom/facebook/react/bridge/WritableMap;" ||
                        (result == Result.AD_ID_MAP && returns == "V" && parameters == listOf("Lcom/facebook/react/bridge/Promise;")))
                    val create = "invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()Lcom/facebook/react/bridge/WritableMap;\nmove-result-object v0\n"
                    when (result) {
                        Result.EMPTY_MAP -> create + "return-object v0"
                        Result.PROFILE_START -> {
                            require(registers >= 3)
                            create + "const-string v1, \"started\"\nconst/4 v2, 0x0\n" +
                                "invoke-interface {v0, v1, v2}, Lcom/facebook/react/bridge/WritableMap;->putBoolean(Ljava/lang/String;Z)V\nreturn-object v0"
                        }
                        else -> {
                            require(registers >= 4 && !isStatic)
                            // Preserve the Ads bridge's limited-tracking response schema, not Promise.resolve(null).
                            "move-object/from16 v3, p1\n" + create +
                                "const-string v1, \"googleAdvertisingId\"\n" +
                                "invoke-interface {v0, v1}, Lcom/facebook/react/bridge/WritableMap;->putNull(Ljava/lang/String;)V\n" +
                                "const-string v1, \"isLimitAdTrackingEnabled\"\nconst/4 v2, 0x1\n" +
                                "invoke-interface {v0, v1, v2}, Lcom/facebook/react/bridge/WritableMap;->putBoolean(Ljava/lang/String;Z)V\n" +
                                "invoke-interface {v3, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V\nreturn-void"
                        }
                    }
                }
                Result.AF_SUCCESS -> {
                    require(returns == "V" && parameters.last() == "Lcom/appsflyer/attribution/AppsFlyerRequestListener;")
                    "move-object/from16 v0, p${lastParameter()}\nif-eqz v0, :bettercord_privacy_done\n" +
                        "invoke-interface {v0}, Lcom/appsflyer/attribution/AppsFlyerRequestListener;->onSuccess()V\n" +
                        ":bettercord_privacy_done\nreturn-void"
                }
            }
        }
        fun install(method: MutableMethod) {
            val insns = method.implementation?.instructions?.toList() ?: throw PatchException("$owner->$name has no code")
            val guard = prefix(method)
            val guardSize = guard.lines().count { it.trim().let { t -> t.isNotEmpty() && !t.startsWith(":") } }
            if (insns.size >= guardSize && insns[0].opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID && result == Result.VOID) {
                throw PatchException("$owner->$name already patched cleanly")
            }
            method.addInstructions(0, guard)
        }
    }
    val crash = listOf(
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "initializeManager", listOf(), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "getDidCrashDuringPreviousExecution", listOf("Lcom/facebook/react/bridge/Callback;"), "V", Result.CALLBACK_FALSE),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "getLastCrashReport", listOf("Lcom/facebook/react/bridge/Callback;"), "V", Result.CALLBACK_NULL),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "getSystemLog", listOf("Lcom/facebook/react/bridge/Callback;"), "V", Result.CALLBACK_EMPTY_STRING),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "markCrashHandled", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lio/sentry/d4;", "j", listOf(), "Ljava/lang/Boolean;", Result.BOXED_FALSE),
        Target("Lox/p;", "e", listOf("Lcom/facebook/react/bridge/ReactApplicationContext;", "Ll00/b;"), "V", Result.VOID),
        Target("Lqg/a;", "a", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lqg/a;", "b", listOf("[B"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/d;", "a", listOf(), "Lcom/discord/crash_reporting/c;", Result.NULL),
        Target("Lcom/discord/crash_reporting/d;", "c", listOf("Lcom/discord/crash_reporting/c;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/WebrtcCrashReporting;", "reportWebrtcException", listOf("Ljava/lang/Throwable;"), "Ljava/lang/String;", Result.THROWABLE_STRING),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "a", listOf("Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/String;", "Lcom/discord/crash_reporting/g;", "Z"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "addBreadcrumbBatchBinary", listOf("Ljava/nio/ByteBuffer;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "c", listOf("Ljava/lang/Throwable;", "Z"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "e", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/discord/crash_reporting/i;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "g", listOf("Lcom/discord/crash_reporting/h;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "h", listOf("J", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "libdiscoreAddBreadcrumb", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "libdiscoreEmitRustPanic", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/String;", Result.EMPTY_STRING),
        Target("Lio/sentry/android/core/d1;", "b", listOf("Landroid/content/Context;", "Lio/sentry/android/core/j0;", "Lio/sentry/c4;"), "V", Result.VOID),
        Target("Lio/sentry/android/core/SentryInitProvider;", "onCreate", listOf(), "Z", Result.TRUE),
        Target("Lcom/discord/crash_reporting/NativeCrashReporting\$Companion;", "initNative", listOf("Z"), "V", Result.VOID),
        Target("Lio/sentry/react/RNSentryModule;", "initNativeSdk", listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_FALSE),
        Target("Lio/sentry/react/RNSentryModule;", "captureEnvelope", listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_TRUE),
        Target("Lio/sentry/react/RNSentryModule;", "captureReplay", listOf("Z", "Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "captureScreenshot", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "fetchViewHierarchy", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "fetchNativeDeviceContexts", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "fetchNativeAppStart", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "fetchNativeFrames", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "fetchNativeLogAttributes", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "initNativeReactNavigationNewFrameTracking", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lio/sentry/react/RNSentryModule;", "addBreadcrumb", listOf("Lcom/facebook/react/bridge/ReadableMap;"), "V", Result.VOID),
        Target("Lio/sentry/react/RNSentryModule;", "setContext", listOf("Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;"), "V", Result.VOID),
        Target("Lio/sentry/react/RNSentryModule;", "setExtra", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lio/sentry/react/RNSentryModule;", "setTag", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lio/sentry/react/RNSentryModule;", "setUser", listOf("Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/ReadableMap;"), "V", Result.VOID),
        Target("Lio/sentry/react/RNSentryModule;", "enableNativeFramesTracking", listOf(), "V", Result.VOID),
        Target("Lio/sentry/react/RNSentryModule;", "startProfiling", listOf("Z"), "Lcom/facebook/react/bridge/WritableMap;", Result.PROFILE_START),
        Target("Lio/sentry/react/RNSentryModule;", "stopProfiling", listOf(), "Lcom/facebook/react/bridge/WritableMap;", Result.EMPTY_MAP),
        Target("Lio/sentry/react/RNSentryModule;", "getCurrentReplayId", listOf(), "Ljava/lang/String;", Result.NULL),
        Target("Lio/sentry/react/RNSentryModule;", "setActiveSpanId", listOf("Ljava/lang/String;"), "Z", Result.FALSE),
        Target("Lcom/discord/crash_reporting/q;", "d", listOf(), "V", Result.VOID),
    )
    val telemetry = listOf(
        Target("Lcom/discord/metric_monitor/MetricMonitorModule;", "addListener", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "enableTouchLogging", listOf(), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "disableTouchLogging", listOf(), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "onEventRecognized", listOf("Ly8/c;"), "V", Result.VOID),
        Target("Ly8/d;", "c", listOf("Landroid/app/Activity;"), "V", Result.VOID),
        Target("Ly8/d;", "b", listOf(), "V", Result.VOID),
        Target("Ly8/d;", "h", listOf(), "V", Result.VOID),
        Target("Ly8/d;", "f", listOf("Ly8/c;"), "V", Result.VOID),
        Target("Ly8/d;", "g", listOf("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"), "V", Result.VOID),
        Target("Ly8/d;", "j", listOf("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/t;", "e", listOf("Landroid/content/ContextWrapper;", "Lcom/discord/crash_reporting/z;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/t;", "a", listOf("Ljava/lang/String;", "J", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/util/List;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/t;", "c", listOf("Lcom/discord/crash_reporting/y;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/TelemetryRingModule;", "append", listOf("Ljava/lang/String;", "D", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/ReadableArray;"), "V", Result.VOID),
        // Jank stats: per-frame timings for every screen, named and saved to disk, then uploaded as
        // ANDROID_JANK_STATS / ANDROID_JANK_SESSION events. Nothing in the app shows or uses them.
        // No frame listeners are attached, so there is nothing to measure, save or send.
        Target("Lg6/g;", "a", listOf("Z"), "V", Result.VOID),
        Target("Lg6/m;", "q", listOf("Z"), "V", Result.VOID),
        Target("Lg6/m;", "m", listOf("Landroid/view/Window;"), "Lg6/a;", Result.NULL),
        // Discord's JankStatsManager skips the upload when the report is null.
        Target("Lcom/discord/jank_stats/JankStatsModule;", "requestReport", listOf(), "Lcom/facebook/react/bridge/WritableMap;", Result.NULL),
        Target("Lcom/discord/jank_stats/JankStatsModule;", "startTracking", listOf(), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankStatsModule;", "stopTracking", listOf(), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "beginScreenTransition", listOf(), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "nameCurrentScreen", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "setScreenContext", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "settleCurrentScreen", listOf(), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankStatsModule;", "setJankHeuristicMultiplier", listOf("D"), "V", Result.VOID),
        // JankSessionManager stops when there are no pending sessions.
        Target("Lcom/discord/jank_stats/JankSessionModule;", "getPendingReports", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_EMPTY_ARRAY),
        // JankSessionRecorder spawns a background thread and opens two SharedPreferences stores on startup,
        // and JankScreenContext locks segmentLock on every screen change. Note: webview/d->run() is R8-merged
        // in 357.17 with WebView & Appearance Runnables, so disableTelemetry guards case 5 via [guardJankRunnable].
        Target("Lmf/h;", "c", listOf(), "V", Result.VOID),
        Target("Lmf/h;", "d", listOf("J"), "V", Result.VOID),
        Target("Lmf/h;", "e", listOf("Lmf/g;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lmf/h;", "g", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lmf/h;", "h", listOf(), "V", Result.VOID),
        Target("Lmf/h;", "i", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lmf/g;", "a", listOf("Lmf/g;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "hydrateLaunchId", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "ackReports", listOf("Lcom/facebook/react/bridge/ReadableArray;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "surfaceClosed", listOf("Ljava/lang/String;"), "V", Result.VOID),
        // Native startup markers and ART profile telemetry only feed TTI analytics.
        Target("Lcom/discord/crash_reporting/q;", "logMarker", listOf("Lcom/facebook/react/bridge/ReactMarkerConstants;", "Ljava/lang/String;", "I"), "V", Result.VOID),
        Target("Lcom/discord/tti_manager/TTIMetrics;", "a", listOf("J", "Ljava/lang/String;", "Ljava/lang/String;", "Z"), "V", Result.VOID),
        Target("Lcom/discord/tti_manager/TTIMetrics;", "b", listOf("Lcom/discord/tti_manager/TTIMetrics;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/tti_manager/TTIModule;", "getAndroidArtProfileTelemetry", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lcom/discord/tti_manager/TTIManagerModule;", "getAllNativeTimestamps", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_EMPTY_ARRAY),
        Target("Lcom/discord/tti_manager/TTIManagerModule;", "trackTTILogged", listOf(), "V", Result.VOID),
        Target("Lcom/discord/tti_manager/TTIManagerModule;", "initialize", listOf(), "V", Result.VOID),
        Target("Lcom/discord/tti_manager/TTIManagerModule;", "invalidate", listOf(), "V", Result.VOID),
        Target("Lcom/discord/tti_manager/TTIManagerModule;", "logToDevice", listOf("Ljava/lang/String;"), "V", Result.VOID),
    )
    val advertising = listOf(
        Target("Lcom/discord/ads/AdsModule;", "getGoogleAdvertisingId", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.AD_ID_MAP),
        // The two places that actually ask Google Play services for the ID: Google's AdvertisingIdClient,
        // and AppsFlyer's own copy of it. AppsFlyer reads the ID itself, so this used to keep working
        // whenever Disable install attribution wasn't selected.
        Target("Lnu/b;", "a", listOf("Landroid/content/Context;"), "Lnu/a;", Result.NO_AD_ID),
        Target("Lcom/appsflyer/internal/AFb1qSDK;", "AFAdRevenueData", listOf("Landroid/content/Context;"), "Lcom/appsflyer/internal/AFb1qSDK\$AFa1uSDK;", Result.NO_AD_ID),
    )
    val attribution = listOf(
        Target("Lcom/discord/analytics/InstallReferrerModule;", "get", listOf("Lcom/facebook/react/bridge/Promise;"), "V", Result.PROMISE_NULL),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "init", listOf("Ljava/lang/String;", "Lcom/appsflyer/AppsFlyerConversionListener;", "Landroid/content/Context;"), "Lcom/appsflyer/AppsFlyerLib;", Result.SELF),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "isStopped", listOf(), "Z", Result.TRUE),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "start", listOf("Landroid/content/Context;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "start", listOf("Landroid/content/Context;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "start", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Lcom/appsflyer/attribution/AppsFlyerRequestListener;"), "V", Result.AF_SUCCESS),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "logEvent", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "logEvent", listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;", "Lcom/appsflyer/attribution/AppsFlyerRequestListener;"), "V", Result.AF_SUCCESS),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "logSession", listOf("Landroid/content/Context;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "logLocation", listOf("Landroid/content/Context;", "D", "D"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "logAdRevenue", listOf("Lcom/appsflyer/AFAdRevenueData;", "Ljava/util/Map;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setCustomerIdAndLogSession", listOf("Ljava/lang/String;", "Landroid/content/Context;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "updateServerUninstallToken", listOf("Landroid/content/Context;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "performOnAppAttribution", listOf("Landroid/content/Context;", "Ljava/net/URI;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "performOnDeepLinking", listOf("Landroid/content/Intent;", "Landroid/content/Context;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setAdditionalData", listOf("Ljava/util/Map;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setAndroidIdData", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setImeiData", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setOaidData", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setInstallId", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setCustomerUserId", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setPhoneNumber", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setUserEmails", listOf("Lcom/appsflyer/AppsFlyerProperties\$EmailsCryptType;", "[Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setUserEmails", listOf("[Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "setPartnerData", listOf("Ljava/lang/String;", "Ljava/util/Map;"), "V", Result.VOID),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "getAppsFlyerUID", listOf("Landroid/content/Context;"), "Ljava/lang/String;", Result.EMPTY_STRING),
        Target("Lcom/appsflyer/internal/AFa1uSDK;", "getAttributionId", listOf("Landroid/content/Context;"), "Ljava/lang/String;", Result.EMPTY_STRING),
    )
}

@Suppress("unused")
val disableAnalytics = rawResourcePatch(
    name = "Disable analytics",
    description = "Stops Discord's usage tracking and the analytics events it uploads. Always on once patched."
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, packagedDiscordBundle)
    execute { HbcPrivacy.apply(get("assets/index.android.bundle"), HbcPrivacy.analytics) }
}

private val crashTransport = rawResourcePatch {
    dependsOn(packagedDiscordBundle)
    execute { HbcPrivacy.apply(get("assets/index.android.bundle"), HbcPrivacy.crash) }
}
private val telemetryProducers = rawResourcePatch {
    dependsOn(packagedDiscordBundle)
    execute { HbcPrivacy.apply(get("assets/index.android.bundle"), HbcPrivacy.telemetry) }
}

private const val OKHTTP_CALL = "Lo90/h;"
internal const val JANK_RUNNABLE = "Lcom/reactnativecommunity/webview/d;"
internal const val JANK_RUNNABLE_CASE = 5
internal const val JANK_RUNNABLE_GUARD_SIZE = 6

internal fun guardJankRunnable(method: MutableMethod) {
    val impl = method.implementation ?: throw PatchException("$JANK_RUNNABLE->run has no code")
    if (method.definingClass != JANK_RUNNABLE || method.name != "run" || method.parameterTypes.isNotEmpty() ||
        method.returnType != "V" || impl.registerCount < 3)
        throw PatchException("JankSessionRecorder Runnable ABI changed")
    val head = impl.instructions.take(6)
    if (head.size >= 6 &&
        head[0].opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_OBJECT_FROM16 &&
        (head[1] as? ReferenceInstruction)?.reference?.toString() == "$JANK_RUNNABLE->d:I" &&
        head[2].opcode == com.android.tools.smali.dexlib2.Opcode.CONST_4 &&
        head[3].opcode == com.android.tools.smali.dexlib2.Opcode.IF_NE &&
        head[4].opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID &&
        head[5].opcode == com.android.tools.smali.dexlib2.Opcode.NOP
    ) {
        throw PatchException("$JANK_RUNNABLE->run already has Bettercord Jank guard")
    }
    method.addInstructions(0, """
        move-object/from16 v0, p0
        iget v0, v0, $JANK_RUNNABLE->d:I
        const/4 v1, $JANK_RUNNABLE_CASE
        if-ne v0, v1, :bettercord_keep_runnable
        return-void
        :bettercord_keep_runnable
        nop
    """.trimIndent())
}

private fun installOkHttpHostGuard(method: MutableMethod, suffix: String, domains: List<String>) {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("$OKHTTP_CALL->${method.name} has no code")
    if (method.definingClass != OKHTTP_CALL || method.returnType != OKHTTP_RESPONSE ||
        method.parameterTypes.isNotEmpty() || (method.implementation?.registerCount ?: 0) < 6)
        throw PatchException("OkHttp RealCall ABI changed")
    requireLowRegisters(method)
    val existingStrings = insns.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
    if (domains.any { it in existingStrings })
        throw PatchException("$OKHTTP_CALL->${method.name} already has $suffix host guard")
    val matchBlocks = domains.joinToString("\n") { dom ->
        """
        const-string v2, "$dom"
        invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v3
        if-nez v3, :bettercord_net_block_$suffix
        const-string v2, ".$dom"
        invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
        move-result v3
        if-nez v3, :bettercord_net_block_$suffix
        """.trimIndent()
    }
    method.addInstructions(0, """
        iget-object v0, p0, $OKHTTP_CALL->e:$OKHTTP_REQUEST
        if-eqz v0, :bettercord_net_ok_$suffix
        iget-object v1, v0, $OKHTTP_REQUEST->a:Lk90/x;
        if-eqz v1, :bettercord_net_ok_$suffix
        iget-object v1, v1, Lk90/x;->d:Ljava/lang/String;
        if-eqz v1, :bettercord_net_ok_$suffix
        sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;
        invoke-virtual {v1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
        move-result-object v1
        $matchBlocks
        goto :bettercord_net_ok_$suffix
        :bettercord_net_block_$suffix
        new-instance v2, Lk90/m0;
        invoke-direct {v2}, Lk90/m0;-><init>()V
        iput-object v0, v2, Lk90/m0;->a:$OKHTTP_REQUEST
        sget-object v3, Lk90/g0;->i:Lk90/g0;
        iput-object v3, v2, Lk90/m0;->b:Lk90/g0;
        const/16 v3, 0xcc
        iput v3, v2, Lk90/m0;->c:I
        const-string v3, "No Content"
        iput-object v3, v2, Lk90/m0;->d:Ljava/lang/String;
        sget-object v3, Ll90/b;->c:Lk90/o0;
        iput-object v3, v2, Lk90/m0;->g:Lk90/p0;
        invoke-virtual {v2}, Lk90/m0;->a()$OKHTTP_RESPONSE
        move-result-object v0
        return-object v0
        :bettercord_net_ok_$suffix
        nop
    """.trimIndent())
}

@Suppress("unused")
val disableCrashReporting = bytecodePatch(
    name = "Disable crash reporting",
    description = "Stops crash reports, screenshots and system logs from being sent to Sentry. Always on once patched."
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, crashTransport)
    execute {
        for (target in NativePrivacy.crash) target.install(Fingerprint(
            definingClass = target.owner, name = target.name, parameters = target.parameters, returnType = target.returns
        ).method)
        installOkHttpHostGuard(
            Fingerprint(definingClass = OKHTTP_CALL, name = "h", returnType = OKHTTP_RESPONSE, parameters = listOf()).method,
            "crash",
            listOf("sentry.io", "bugsnag.com")
        )
    }
}

@Suppress("unused")
val disableTelemetry = bytecodePatch(
    name = "Disable telemetry and touch logging",
    description = "Stops performance tracking, per-screen smoothness stats and records of what you tap. Always on once patched."
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, telemetryProducers)
    execute {
        for (target in NativePrivacy.telemetry) target.install(Fingerprint(
            definingClass = target.owner, name = target.name, parameters = target.parameters, returnType = target.returns
        ).method)
        guardJankRunnable(Fingerprint(
            definingClass = JANK_RUNNABLE, name = "run", parameters = listOf(), returnType = "V"
        ).method)
        installOkHttpHostGuard(
            Fingerprint(definingClass = OKHTTP_CALL, name = "h", returnType = OKHTTP_RESPONSE, parameters = listOf()).method,
            "telemetry",
            listOf("app-measurement.com", "firebaselogging-pa.googleapis.com")
        )
    }
}

@Suppress("unused")
val disableAttribution = bytecodePatch(
    name = "Disable install attribution",
    description = "Stops AppsFlyer from tracking how you installed the app. Some invite links that open before install may not work."
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, discordBundleGuard)
    execute {
        for (target in NativePrivacy.attribution) target.install(Fingerprint(
            definingClass = target.owner, name = target.name, parameters = target.parameters, returnType = target.returns
        ).method)
        installOkHttpHostGuard(
            Fingerprint(definingClass = OKHTTP_CALL, name = "h", returnType = OKHTTP_RESPONSE, parameters = listOf()).method,
            "attr",
            listOf("appsflyer.com", "appsflyersdk.com")
        )
    }
}

@Suppress("unused")
val disableAdvertisingIdentifiers = bytecodePatch(
    name = "Disable advertising identifiers",
    description = "Stops Discord and AppsFlyer from reading your Google advertising ID. Always on once patched."
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, discordBundleGuard)
    execute {
        for (target in NativePrivacy.advertising) target.install(Fingerprint(
            definingClass = target.owner, name = target.name, parameters = target.parameters, returnType = target.returns
        ).method)
    }
}
