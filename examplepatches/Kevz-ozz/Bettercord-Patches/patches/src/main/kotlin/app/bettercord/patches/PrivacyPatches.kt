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
        fun matches(method: Method) = method.definingClass == owner &&
            method.name == name &&
            method.parameterTypes.map { it.toString() } == parameters &&
            method.returnType == returns
        fun prefix(method: Method): String {
            val impl = method.implementation
            require(matches(method) && impl != null) { "Native privacy ABI changed: $owner->$name" }
            val registers = impl.registerCount
            require(result == Result.VOID || registers >= 1)
            val isStatic = method.accessFlags and 8 != 0
            fun lastParameter(): Int = parameters.sumOf { if (it == "J" || it == "D") 2 else 1 } - if (isStatic) 1 else 0
            return when (result) {
                Result.VOID -> {
                    require(returns == "V")
                    "return-void"
                }
                Result.TRUE, Result.FALSE -> {
                    require(returns == "Z" && registers >= 1)
                    "const/4 v0, ${if (result == Result.TRUE) "0x1" else "0x0"}\nreturn v0"
                }
                Result.NULL -> {
                    require(returns.startsWith("L"))
                    "const/4 v0, 0x0\nreturn-object v0"
                }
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
                Result.SELF -> {
                    require(!isStatic && returns == "Lcom/appsflyer/AppsFlyerLib;")
                    "return-object p0"
                }
                Result.EMPTY_STRING -> {
                    require(returns == "Ljava/lang/String;")
                    "const-string v0, \"\"\nreturn-object v0"
                }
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
                    require(
                        returns == "Lcom/facebook/react/bridge/WritableMap;" ||
                            (result == Result.AD_ID_MAP && returns == "V" && parameters == listOf("Lcom/facebook/react/bridge/Promise;")),
                    )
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
                    "move-object/from16 v0, p${lastParameter()}\nif-eqz v0, :lustcord_privacy_done\n" +
                        "invoke-interface {v0}, Lcom/appsflyer/attribution/AppsFlyerRequestListener;->onSuccess()V\n" +
                        ":lustcord_privacy_done\nreturn-void"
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
        // @verified 358.15 (DexInspect operand-exact): ox/p dissolved (now an OkHttp-shaped interceptor:
        // <init>(Lj6/h0;Lpx/f;Lpx/f;I)V + b()Ljava/lang/Object;). The crash system-log builder moved
        // to ox/h1; param type Ll00/b (live enum, but no longer the builder) -> Lju/d0 (crash-data
        // holder: StringBuilder field `e`, C(Object,String)V append). Same method name 'e', static
        // flag 9, V return. Body appends "System:", SDK_INT, libdiscordVersion, exit_reason to
        // ju/d0->e. Caller: CrashReportingModule->getSystemLog (also a target, CALLBACK_EMPTY_STRING).
        Target("Lsz/b;", "o", listOf("Lcom/facebook/react/bridge/ReactApplicationContext;", "Lk00/h;"), "V", Result.VOID),
        // @verified 358.15: qg/a dissolved (now a Rive coroutine lambda <init>(Lqg/b;Lc50/c;)V +
        // invokeSuspend; qg/ package is Rive animation code). No replacement facade found in callers:
        // the string-breadcrumb path runs through CrashReporting;g (already a target, 5 MainApplication->b()
        // callers) and the binary path through CrashReporting;addBreadcrumbBatchBinary (already a target,
        // 0 external callers now). Dropping the two wrappers loses nothing: their work is covered by
        // the underlying CrashReporting entries plus the OkHttp sentry.io/bugsnag.com host guard.
        Target("Lcom/discord/crash_reporting/d;", "a", listOf(), "Lcom/discord/crash_reporting/c;", Result.NULL),
        Target("Lcom/discord/crash_reporting/d;", "c", listOf("Lcom/discord/crash_reporting/c;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/WebrtcCrashReporting;", "reportWebrtcException", listOf("Ljava/lang/Throwable;"), "Ljava/lang/String;", Result.THROWABLE_STRING),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "a", listOf("Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/String;", "Lcom/discord/crash_reporting/g;", "Z"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "addBreadcrumbBatchBinary", listOf("Ljava/nio/ByteBuffer;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "c", listOf("Ljava/lang/Throwable;", "Z"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "e", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/discord/crash_reporting/i;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "h", listOf("Lcom/discord/crash_reporting/h;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "i", listOf("J", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "libdiscoreAddBreadcrumb", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "libdiscoreEmitRustPanic", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/String;", Result.EMPTY_STRING),
        Target("Lio/sentry/android/core/d1;", "b", listOf("Landroid/content/Context;", "Lio/sentry/android/core/k0;", "Lio/sentry/c4;"), "V", Result.VOID),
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
        Target("Lcom/discord/crash_reporting/o;", "d", listOf(), "V", Result.VOID),
    )
    val telemetry = listOf(
        Target("Lcom/discord/metric_monitor/MetricMonitorModule;", "addListener", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "enableTouchLogging", listOf(), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "disableTouchLogging", listOf(), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "onEventRecognized", listOf("La9/c;"), "V", Result.VOID),
        Target("La9/h;", "c", listOf("Landroid/app/Activity;"), "V", Result.VOID),
        Target("La9/h;", "b", listOf(), "V", Result.VOID),
        Target("La9/h;", "h", listOf(), "V", Result.VOID),
        Target("La9/h;", "f", listOf("La9/c;"), "V", Result.VOID),
        Target("La9/h;", "g", listOf("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"), "V", Result.VOID),
        Target("La9/h;", "j", listOf("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/s;", "e", listOf("Landroid/content/ContextWrapper;", "Lcom/discord/crash_reporting/y;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/s;", "a", listOf("Ljava/lang/String;", "J", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/util/List;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/s;", "c", listOf("Lcom/discord/crash_reporting/x;"), "V", Result.VOID),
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
        // @verified 358.15 (DexInspect operand-exact): mf/ -> nf/ package rotation (m->n). JankSessionModule
        // body calls directly into Lnf/h->d(J)V, Lnf/h->c()V, Lnf/h->h()V; Lnf/d, Lnf/l, Lnf/m are the
        // session data types, Lnf/j the aggregator, Lnf/a the screen-context. All 6 nf/h methods match the
        // old mf/h shapes exactly (c()V, d(J)V, e(nf/g,String,String)V, g(String,String)V, h()V, i(String)V);
        // nf/g->a(nf/g;)V matches the old mf/g target. mf/h and mf/g both dissolved at 358.15.
        // JankSessionRecorder spawns a background thread and opens two SharedPreferences stores on startup,
        // and JankScreenContext locks segmentLock on every screen change. Note: webview/d->run() is R8-merged
        // in 358.15 with WebView & Appearance Runnables, so disableTelemetry guards case 5 via [guardJankRunnable].
        Target("Lpf/i;", "c", listOf(), "V", Result.VOID),
        Target("Lpf/i;", "d", listOf("J"), "V", Result.VOID),
        Target("Lpf/i;", "e", listOf("Lpf/h;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lpf/i;", "g", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lpf/i;", "h", listOf(), "V", Result.VOID),
        Target("Lpf/i;", "i", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lpf/h;", "a", listOf("Lpf/h;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "hydrateLaunchId", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "ackReports", listOf("Lcom/facebook/react/bridge/ReadableArray;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "surfaceClosed", listOf("Ljava/lang/String;"), "V", Result.VOID),
        // Native startup markers and ART profile telemetry only feed TTI analytics.
        Target("Lcom/discord/crash_reporting/o;", "logMarker", listOf("Lcom/facebook/react/bridge/ReactMarkerConstants;", "Ljava/lang/String;", "I"), "V", Result.VOID),
        // @verified 358.15: TTIMetrics dissolved entirely (no (J,String,String,Z)V method anywhere in dex,
        // no TTIMetrics class name in the pool, no TTI-adjacent Metrics class). The TTI string
        // "art_profile_telemetry" now lives in Lhk/a (the SharedPreferences key holder that also has
        // jank_session keys). Underlying marker path: crash_reporting/q->logMarker (still a target, hits).
        // Dropping these 2 targets loses nothing meaningful — same logic as qg/a.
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
        // @verified 358.15 (DexInspect operand-exact): nu/ -> ou/ package rotation (matching the
        // established bl->cl, qo->ro, pe->qe shift pattern). Lou/b->a(Context)Lou/a; is public static
        // (flags=9, regs=7), same method name 'a' and signature shape. Callsites unchanged:
        // AdsModule->getAdvertisingIdInfoAsync$lambda$0$0 and AppsFlyer AFe1fSDK->getRevenue both
        // call Lou/b->a(Context). Lou/a is the ad-ID holder with <init>(String, Z)V, matching the
        // generic NO_AD_ID guard (no change needed there).
        Target("Lpu/b;", "a", listOf("Landroid/content/Context;"), "Lpu/a;", Result.NO_AD_ID),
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
    description = "Stops usage tracking and analytics. Always on once patched.",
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

// @verified 358.15 (DexInspect operand-exact): OkHttp package rotation o90/→p90/ (call) and
// k90/→l90/ (response stack). Lo90/h dissolved (o90/ is scheduler code now); Lp90/h is RealCall
// (ctor <init>(Ll90/f0;Ll90/h0;Z)V; has h()Response regs=10 and f()Response regs=4 — name "h"
// matches the guard's registers>=6 requirement; field e is Request (Ll90/h0) as the guard's
// iget-object expects). k90/* all moved to l90/*: x=HttpUrl, m0=Response.Builder, g0=Protocol,
// o0/p0=ResponseBody variants, h0=Request. Ll90/n0 (Response) and Ll90/m0 (Builder) confirmed
// alive; Response.Builder.a() returns Ll90/n0.
private const val OKHTTP_CALL = "Lq90/h;"
internal const val JANK_RUNNABLE = "Lcom/reactnativecommunity/webview/d;"
internal const val JANK_RUNNABLE_CASE = 6
internal const val JANK_RUNNABLE_GUARD_SIZE = 6

internal fun guardJankRunnable(method: MutableMethod) {
    val impl = method.implementation ?: throw PatchException("$JANK_RUNNABLE->run has no code")
    if (method.definingClass != JANK_RUNNABLE ||
        method.name != "run" ||
        method.parameterTypes.isNotEmpty() ||
        method.returnType != "V" ||
        impl.registerCount < 3
    ) {
        throw PatchException("JankSessionRecorder Runnable ABI changed")
    }
    val head = impl.instructions.take(6)
    if (head.size >= 6 &&
        head[0].opcode == com.android.tools.smali.dexlib2.Opcode.MOVE_OBJECT_FROM16 &&
        (head[1] as? ReferenceInstruction)?.reference?.toString() == "$JANK_RUNNABLE->d:I" &&
        head[2].opcode == com.android.tools.smali.dexlib2.Opcode.CONST_4 &&
        head[3].opcode == com.android.tools.smali.dexlib2.Opcode.IF_NE &&
        head[4].opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID &&
        head[5].opcode == com.android.tools.smali.dexlib2.Opcode.NOP
    ) {
        throw PatchException("$JANK_RUNNABLE->run already has Lustcord Jank guard")
    }
    method.addInstructions(
        0,
        """
        move-object/from16 v0, p0
        iget v0, v0, $JANK_RUNNABLE->d:I
        const/4 v1, $JANK_RUNNABLE_CASE
        if-ne v0, v1, :lustcord_keep_runnable
        return-void
        :lustcord_keep_runnable
        nop
        """.trimIndent(),
    )
}

private fun installOkHttpHostGuard(method: MutableMethod, suffix: String, domains: List<String>) {
    val insns = method.implementation?.instructions?.toList()
        ?: throw PatchException("$OKHTTP_CALL->${method.name} has no code")
    if (method.definingClass != OKHTTP_CALL ||
        method.returnType != OKHTTP_RESPONSE ||
        method.parameterTypes.isNotEmpty() ||
        (method.implementation?.registerCount ?: 0) < 6
    ) {
        throw PatchException("OkHttp RealCall ABI changed")
    }
    requireLowRegisters(method)
    val existingStrings = insns.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
    if (domains.any { it in existingStrings }) {
        throw PatchException("$OKHTTP_CALL->${method.name} already has $suffix host guard")
    }
    val matchBlocks = domains.joinToString("\n") { dom ->
        """
        const-string v2, "$dom"
        invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v3
        if-nez v3, :lustcord_net_block_$suffix
        const-string v2, ".$dom"
        invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z
        move-result v3
        if-nez v3, :lustcord_net_block_$suffix
        """.trimIndent()
    }
    method.addInstructions(
        0,
        """
        iget-object v0, p0, $OKHTTP_CALL->e:$OKHTTP_REQUEST
        if-eqz v0, :lustcord_net_ok_$suffix
        iget-object v1, v0, $OKHTTP_REQUEST->a:Lm90/x;
        if-eqz v1, :lustcord_net_ok_$suffix
        iget-object v1, v1, Lm90/x;->d:Ljava/lang/String;
        if-eqz v1, :lustcord_net_ok_$suffix
        sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;
        invoke-virtual {v1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;
        move-result-object v1
        $matchBlocks
        goto :lustcord_net_ok_$suffix
        :lustcord_net_block_$suffix
        new-instance v2, Lm90/n0;
        invoke-direct {v2}, Lm90/n0;-><init>()V
        iput-object v0, v2, Lm90/n0;->a:$OKHTTP_REQUEST
        sget-object v3, Lm90/h0;->i:Lm90/h0;
        iput-object v3, v2, Lm90/n0;->b:Lm90/h0;
        const/16 v3, 0xcc
        iput v3, v2, Lm90/n0;->c:I
        const-string v3, "No Content"
        iput-object v3, v2, Lm90/n0;->d:Ljava/lang/String;
        sget-object v3, Ln90/b;->c:Lm90/p0;
        iput-object v3, v2, Lm90/n0;->g:Lm90/q0;
        invoke-virtual {v2}, Lm90/n0;->a()$OKHTTP_RESPONSE
        move-result-object v0
        return-object v0
        :lustcord_net_ok_$suffix
        nop
        """.trimIndent(),
    )
}

@Suppress("unused")
val disableCrashReporting = bytecodePatch(
    name = "Disable crash reporting",
    description = "Stops crash reports going to Sentry. Always on once patched.",
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, crashTransport)
    execute {
        for (target in NativePrivacy.crash) {
            target.install(
                Fingerprint(
                    definingClass = target.owner,
                    name = target.name,
                    parameters = target.parameters,
                    returnType = target.returns,
                ).method,
            )
        }
        installOkHttpHostGuard(
            Fingerprint(definingClass = OKHTTP_CALL, name = "h", returnType = OKHTTP_RESPONSE, parameters = listOf()).method,
            "crash",
            listOf("sentry.io", "bugsnag.com"),
        )
    }
}

@Suppress("unused")
val disableTelemetry = bytecodePatch(
    name = "Disable telemetry and touch logging",
    description = "Stops performance and tap tracking. Always on once patched.",
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, telemetryProducers)
    execute {
        for (target in NativePrivacy.telemetry) {
            target.install(
                Fingerprint(
                    definingClass = target.owner,
                    name = target.name,
                    parameters = target.parameters,
                    returnType = target.returns,
                ).method,
            )
        }
        guardJankRunnable(
            Fingerprint(
                definingClass = JANK_RUNNABLE,
                name = "run",
                parameters = listOf(),
                returnType = "V",
            ).method,
        )
        installOkHttpHostGuard(
            Fingerprint(definingClass = OKHTTP_CALL, name = "h", returnType = OKHTTP_RESPONSE, parameters = listOf()).method,
            "telemetry",
            // @verified 2026-12-17 (PCAPdroid, 358.15 device): the real Firebase logging host is
            // firebaselogging.googleapis.com (no "-pa"). The old list only had the "-pa" variant,
            // so Firebase's actual telemetry endpoint never matched and leaked through the guard
            // (captured: DNS 01:26:52.814, HTTPS to 172.217.119.4:443 at 01:26:52.834). Keeping
            // both "-pa" and the real host + app-measurement.com for other Firebase/analytics
            // paths. If the next PCAP still shows firebaselogging.googleapis.com after this fix,
            // Firebase is not going through OkHttp RealCall.execute — different fix needed.
            listOf("app-measurement.com", "firebaselogging-pa.googleapis.com", "firebaselogging.googleapis.com"),
        )
    }
}

@Suppress("unused")
val disableAttribution = bytecodePatch(
    name = "Disable install attribution",
    description = "Stops install tracking. Pre-install invite links may break.",
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, discordBundleGuard)
    execute {
        for (target in NativePrivacy.attribution) {
            target.install(
                Fingerprint(
                    definingClass = target.owner,
                    name = target.name,
                    parameters = target.parameters,
                    returnType = target.returns,
                ).method,
            )
        }
        installOkHttpHostGuard(
            Fingerprint(definingClass = OKHTTP_CALL, name = "h", returnType = OKHTTP_RESPONSE, parameters = listOf()).method,
            "attr",
            listOf("appsflyer.com", "appsflyersdk.com"),
        )
    }
}

@Suppress("unused")
val disableAdvertisingIdentifiers = bytecodePatch(
    name = "Disable advertising identifiers",
    description = "Stops advertising ID reading. Always on once patched.",
) {
    compatibleWith(discord)
    section(PRIVACY)
    dependsOn(passkeyErrorHint, discordBundleGuard)
    execute {
        for (target in NativePrivacy.advertising) {
            target.install(
                Fingerprint(
                    definingClass = target.owner,
                    name = target.name,
                    parameters = target.parameters,
                    returnType = target.returns,
                ).method,
            )
        }
    }
}
