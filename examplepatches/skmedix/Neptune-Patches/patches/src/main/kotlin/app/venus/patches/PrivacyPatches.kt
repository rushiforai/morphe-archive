package app.venus.patches

import app.neptune.patches.DiscordBuild
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.Method

/** Native entry-point guards; interfaces, constructors, cleanup and operational network APIs stay intact. */
internal object NativePrivacy {
    enum class Result { VOID, UNIT, TRUE, FALSE, NULL, SELF, EMPTY_STRING, PROMISE_NULL, PROMISE_TRUE, PROMISE_FALSE, PROMISE_EMPTY_ARRAY, NO_AD_ID, AF_SUCCESS, EMPTY_MAP, PROFILE_START, AD_ID_MAP, CALLBACK_NULL, CALLBACK_FALSE, CALLBACK_EMPTY_STRING, BOXED_FALSE, THROWABLE_STRING }
    /** A method to stub, in Venus names (see [Names]); [fingerprint] and [matches] look it up in the target build. */
    data class Target(val owner: String, val name: String, val parameters: List<String>, val returns: String, val result: Result) {
        val fingerprint get() = named(definingClass = owner, name = name, parameters = parameters, returnType = returns)
        fun matches(method: Method): Boolean {
            val (targetOwner, targetName, descriptor) = Names.method(owner, name, "(${parameters.joinToString("")})$returns")
            return method.definingClass == targetOwner && method.name == targetName &&
                "(${method.parameterTypes.joinToString("")})${method.returnType}" == descriptor
        }
        fun prefix(method: Method): String {
            require(matches(method) && method.implementation != null) { "Native privacy ABI changed: $owner->$name" }
            val registers = method.implementation!!.registerCount
            require(result == Result.VOID || registers >= 1)
            val isStatic = method.accessFlags and 8 != 0
            val actual = method.parameterTypes.map { it.toString() }
            fun lastParameter(): Int = actual.sumOf { if (it == "J" || it == "D") 2 else 1 } - if (isStatic) 1 else 0
            return when (result) {
                Result.VOID -> { require(returns == "V"); "return-void" }
                Result.UNIT -> { require(returns == "Lkotlin/Unit;"); "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0" }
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
                    require(isStatic && parameters == listOf("Ljava/lang/Throwable;") && returns == "Ljava/lang/String;")
                    "invoke-virtual {p0}, Ljava/lang/Throwable;->toString()Ljava/lang/String;\nmove-result-object v0\nreturn-object v0"
                }
                Result.CALLBACK_NULL, Result.CALLBACK_FALSE, Result.CALLBACK_EMPTY_STRING -> {
                    require(returns == "V" && actual.last() == "Lcom/facebook/react/bridge/Callback;" && registers >= 2)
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
                    require(returns == "V" && actual.last() == "Lcom/facebook/react/bridge/Promise;" && registers >= 2)
                    "move-object/from16 v0, p${lastParameter()}\n" +
                        "invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createArray()Lcom/facebook/react/bridge/WritableArray;\n" +
                        "move-result-object v1\n" +
                        "invoke-interface {v0, v1}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V\nreturn-void"
                }
                Result.PROMISE_NULL, Result.PROMISE_TRUE, Result.PROMISE_FALSE -> {
                    require(returns == "V" && actual.last() == "Lcom/facebook/react/bridge/Promise;" && registers >= 2)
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
                    require(returns == "V" && actual.last() == "Lcom/appsflyer/attribution/AppsFlyerRequestListener;")
                    "move-object/from16 v0, p${lastParameter()}\nif-eqz v0, :venus_privacy_done\n" +
                        "invoke-interface {v0}, Lcom/appsflyer/attribution/AppsFlyerRequestListener;->onSuccess()V\n" +
                        ":venus_privacy_done\nreturn-void"
                }
            }
        }
        fun install(method: MutableMethod) { method.addInstructions(0, prefix(method)) }
    }
    val crash = listOf(
        // Also starts the system log capture thread and decides whether Sentry is disabled for this device.
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "initializeManager", listOf(), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "getDidCrashDuringPreviousExecution", listOf("Lcom/facebook/react/bridge/Callback;"), "V", Result.CALLBACK_FALSE),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "getLastCrashReport", listOf("Lcom/facebook/react/bridge/Callback;"), "V", Result.CALLBACK_NULL),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "getSystemLog", listOf("Lcom/facebook/react/bridge/Callback;"), "V", Result.CALLBACK_EMPTY_STRING),
        Target("Lcom/discord/crash_reporting/CrashPersistence;", "getLastCrashInfo", listOf(), "Lcom/discord/crash_reporting/CrashPersistence\$LastCrashInfo;", Result.NULL),
        Target("Lcom/discord/crash_reporting/CrashPersistence;", "setLastCrashInfo", listOf("Lcom/discord/crash_reporting/CrashPersistence\$LastCrashInfo;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/WebrtcCrashReporting;", "reportWebrtcException", listOf("Ljava/lang/Throwable;"), "Ljava/lang/String;", Result.THROWABLE_STRING),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "addBreadcrumb", listOf("Ljava/lang/String;", "Ljava/util/Map;", "Ljava/lang/String;", "Lcom/discord/crash_reporting/CrashReporting\$BreadcrumbLevel;", "Z"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "addBreadcrumbBatchBinary", listOf("Ljava/nio/ByteBuffer;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "captureException", listOf("Ljava/lang/Throwable;", "Z"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "captureMessage", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/discord/crash_reporting/CrashReporting\$ErrorLevel;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "libdiscoreAddBreadcrumb", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lio/sentry/android/core/SentryAndroid;", "init", listOf("Landroid/content/Context;", "Lio/sentry/android/core/AndroidLogger;", "Lio/sentry/c4;"), "V", Result.VOID),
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
        Target("Lcom/discord/crash_reporting/PerformanceTracing;", "start", listOf(), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReporting;", "setTag", listOf("Lcom/discord/crash_reporting/CrashReporting\$CrashReportingReady;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/CrashReportingModule;", "markCrashHandled", listOf("Ljava/lang/String;"), "V", Result.VOID),
        // Runs before Application.onCreate once a launch client is recorded: reads the system's record of how
        // recent app processes ended and saves them as Sentry crash reports for Phoenix to send.
        Target("Lcom/discord/phoenix_launch/PhoenixCrashTakeover\$Handoff;", "onCreate", listOf(), "Z", Result.FALSE),
    )
    val telemetry = listOf(
        // The only path from native metric events to JS, which reports them.
        Target("Lcom/discord/metric_monitor/MetricMonitorModule;", "_init_\$lambda\$0", listOf("Lcom/discord/metric_monitor/MetricMonitorModule;", "Lcom/facebook/react/bridge/ReactApplicationContext;", "Lcom/discord/metric_monitor/MetricEvent;"), "Lkotlin/Unit;", Result.UNIT),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "enableTouchLogging", listOf(), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "disableTouchLogging", listOf(), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "onEventRecognized", listOf("Lcom/discord/analytics/touch/TouchEventDetails;"), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchLogger;", "enable", listOf("Landroid/app/Activity;"), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchLogger;", "disable", listOf(), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchLogger;", "registerListener", listOf("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchLogger;", "unregisterListener", listOf("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;"), "V", Result.VOID),
        Target("Lcom/discord/analytics/touch/TouchLogger;", "notifyListeners\$analytics_release", listOf("Lcom/discord/analytics/touch/TouchEventDetails;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/TelemetryRing;", "init", listOf("Landroid/content/ContextWrapper;", "Lcom/discord/crash_reporting/TelemetryRingTypes\$Budget;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/TelemetryRing;", "append", listOf("Ljava/lang/String;", "J", "Ljava/lang/String;", "Ljava/util/Map;", "Ljava/util/List;"), "V", Result.VOID),
        Target("Lcom/discord/crash_reporting/TelemetryRingModule;", "append", listOf("Ljava/lang/String;", "D", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;", "Lcom/facebook/react/bridge/ReadableArray;"), "V", Result.VOID),
        // Jank stats: per-frame timings for every screen, named and saved to disk, then uploaded as
        // ANDROID_JANK_STATS / ANDROID_JANK_SESSION events. Nothing in the app shows or uses them.
        // JankStats never starts its frame timer, so it measures nothing; the reports and session uploads the
        // bridge methods below hand to JS come back empty.
        Target("Landroidx/metrics/performance/JankStatsApi24Impl;", "setupFrameTimer", listOf("Z"), "V", Result.VOID),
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
        // Starts a per-screen frame segment on every screen change.
        Target("Lcom/discord/jank_stats/JankSessionRecorder;", "openSegment", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "hydrateLaunchId", listOf("Ljava/lang/String;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "ackReports", listOf("Lcom/facebook/react/bridge/ReadableArray;"), "V", Result.VOID),
        Target("Lcom/discord/jank_stats/JankSessionModule;", "surfaceClosed", listOf("Ljava/lang/String;"), "V", Result.VOID),
        // React-native-screens tells its screen listeners here when a transition ends; the only listener is jank
        // stats, which labels and settles the screen's segment.
        Target("Lcom/swmansion/rnscreens/ScreenTransitionNotifier;", "notifyScreenDidAppear", listOf("Ljava/lang/String;"), "V", Result.VOID),
        // Native startup markers and ART profile telemetry only feed TTI analytics.
        Target("Lcom/discord/tti_manager/react/ReactMarkerListener;", "logMarker", listOf("Lcom/facebook/react/bridge/ReactMarkerConstants;", "Ljava/lang/String;", "I"), "V", Result.VOID),
        Target("Lcom/discord/tti_manager/TTIMetrics;", "record", listOf("Z", "Ljava/lang/String;", "Ljava/lang/String;", "J"), "V", Result.VOID),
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
        Target("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;", "getAdvertisingIdInfo", listOf("Landroid/content/Context;"), "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;", Result.NO_AD_ID),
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
    execute { HbcPrivacy.apply(get("assets/index.android.bundle"), DiscordBuild.analytics) }
}

private val crashTransport = rawResourcePatch {
    dependsOn(packagedDiscordBundle)
    execute { HbcPrivacy.apply(get("assets/index.android.bundle"), DiscordBuild.crash) }
}
private val telemetryProducers = rawResourcePatch {
    dependsOn(packagedDiscordBundle)
    execute { HbcPrivacy.apply(get("assets/index.android.bundle"), DiscordBuild.telemetry) }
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
        for (target in NativePrivacy.crash) target.install(target.fingerprint.method)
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
        for (target in NativePrivacy.telemetry) target.install(target.fingerprint.method)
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
        for (target in NativePrivacy.attribution) target.install(target.fingerprint.method)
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
        for (target in NativePrivacy.advertising) target.install(target.fingerprint.method)
    }
}
