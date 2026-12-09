// patches/src/main/kotlin/app/zaxor/patches/discord/privacy/DiscordPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 8 Privacy & Telemetry Patches (Native DEX + Hermes JS)

package app.zaxor.patches.discord.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.discord.settings.discordSettingsMenuPatch
import app.zaxor.patches.discord.shared.DiscordConstants.CALLBACK_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.CATEGORY_PRIVACY
import app.zaxor.patches.discord.shared.DiscordConstants.COMPATIBILITY_DISCORD
import app.zaxor.patches.discord.shared.DiscordConstants.EXTENSION_FILE
import app.zaxor.patches.discord.shared.DiscordConstants.PROMISE_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.READABLE_ARRAY_DESC
import app.zaxor.patches.discord.shared.DiscordConstants.READABLE_MAP_DESC
import app.zaxor.patches.discord.shared.DiscordFeatureId
import app.zaxor.patches.discord.shared.NativeStubKind
import app.zaxor.patches.discord.shared.findDiscordClassBySuperclass
import app.zaxor.patches.discord.shared.injectGuardedStub
import app.zaxor.patches.discord.shared.markDiscordFeatureApplied

private data class NativeTargetSpec(
    val owner: String,
    val name: String,
    val params: List<String>,
    val ret: String,
    val kind: NativeStubKind,
)

private fun patchTargets(targets: List<NativeTargetSpec>, guardMethod: String): Int {
    var patched = 0
    for (spec in targets) {
        val cls = classDefByOrNull(spec.owner) ?: continue
        val mut = mutableClassDefBy(cls.type)
        val method = mut.methods.firstOrNull { m ->
            m.name == spec.name &&
                m.returnType == spec.ret &&
                m.parameterTypes.map { it.toString() } == spec.params
        } ?: continue
        if (injectGuardedStub(method, guardMethod, spec.kind)) {
            patched++
        }
    }
    return patched
}

// 1. Block Discord analytics & tracking
@Suppress("unused")
val discordBlockAnalyticsPatch = patch(
    name = "Block Discord analytics & tracking",
    description = "Blocks native TouchEventAnalyticsModule and MetricMonitorModule listeners and suppresses Flux TRACK / /science analytics events in Hermes JS (live-toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BLOCK_ANALYTICS, jsDefaultOn = true)
        val targets = listOf(
            NativeTargetSpec("Lcom/discord/metric_monitor/MetricMonitorModule;", "addListener", listOf("Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "enableTouchLogging", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/analytics/touch/TouchEventAnalyticsModule;", "disableTouchLogging", emptyList(), "V", NativeStubKind.VOID),
        )
        val count = patchTargets(targets, "shouldBlockAnalytics")
        if (count == 0) {
            throw PatchException("Discord: No native analytics entry points matched on this APK.")
        }
    }
}

// 2. Block crash reporting & Sentry
@Suppress("unused")
val discordBlockCrashReportingPatch = patch(
    name = "Block crash reporting & Sentry",
    description = "Neutralizes native CrashReportingModule, CrashReporting, WebrtcCrashReporting, SentryInitProvider, and RNSentryModule so stack traces and view hierarchies are not uploaded.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BLOCK_CRASH_REPORTING, jsDefaultOn = true)
        val targets = listOf(
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReportingModule;", "initializeManager", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReportingModule;", "getDidCrashDuringPreviousExecution", listOf(CALLBACK_DESC), "V", NativeStubKind.CALLBACK_FALSE),
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReportingModule;", "getLastCrashReport", listOf(CALLBACK_DESC), "V", NativeStubKind.CALLBACK_NULL),
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReportingModule;", "getSystemLog", listOf(CALLBACK_DESC), "V", NativeStubKind.CALLBACK_EMPTY_STRING),
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReportingModule;", "markCrashHandled", listOf("Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/crash_reporting/WebrtcCrashReporting;", "reportWebrtcException", listOf("Ljava/lang/Throwable;"), "Ljava/lang/String;", NativeStubKind.THROWABLE_STRING),
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReporting;", "addBreadcrumbBatchBinary", listOf("Ljava/nio/ByteBuffer;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReporting;", "libdiscoreAddBreadcrumb", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/crash_reporting/CrashReporting;", "libdiscoreEmitRustPanic", listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"), "Ljava/lang/String;", NativeStubKind.RETURN_EMPTY_STRING),
            NativeTargetSpec("Lio/sentry/android/core/SentryInitProvider;", "onCreate", emptyList(), "Z", NativeStubKind.RETURN_TRUE),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "initNativeSdk", listOf(READABLE_MAP_DESC, PROMISE_DESC), "V", NativeStubKind.PROMISE_FALSE),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "captureEnvelope", listOf("Ljava/lang/String;", READABLE_MAP_DESC, PROMISE_DESC), "V", NativeStubKind.PROMISE_TRUE),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "captureReplay", listOf("Z", PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "captureScreenshot", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "fetchViewHierarchy", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "fetchNativeDeviceContexts", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "fetchNativeAppStart", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "fetchNativeFrames", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "fetchNativeLogAttributes", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "initNativeReactNavigationNewFrameTracking", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "addBreadcrumb", listOf(READABLE_MAP_DESC), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "setContext", listOf("Ljava/lang/String;", READABLE_MAP_DESC), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "setExtra", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "setTag", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "setUser", listOf(READABLE_MAP_DESC, READABLE_MAP_DESC), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "enableNativeFramesTracking", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "startProfiling", listOf("Z"), "Lcom/facebook/react/bridge/WritableMap;", NativeStubKind.PROFILE_START),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "stopProfiling", emptyList(), "Lcom/facebook/react/bridge/WritableMap;", NativeStubKind.EMPTY_MAP),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "getCurrentReplayId", emptyList(), "Ljava/lang/String;", NativeStubKind.RETURN_NULL),
            NativeTargetSpec("Lio/sentry/react/RNSentryModule;", "setActiveSpanId", listOf("Ljava/lang/String;"), "Z", NativeStubKind.RETURN_FALSE),
        )
        val count = patchTargets(targets, "shouldBlockCrashReporting")
        if (count < 5) {
            throw PatchException("Discord: Expected >= 5 crash reporting targets, patched only $count.")
        }
    }
}

// 3. Block JankStats & TTI telemetry
@Suppress("unused")
val discordBlockJankTtiPatch = patch(
    name = "Block JankStats & TTI telemetry",
    description = "Disables background JankStatsModule, JankSessionModule, TelemetryRingModule, TTIModule, and TTIManagerModule profiling to reduce battery and memory overhead.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BLOCK_JANK_TTI_TELEMETRY, jsDefaultOn = true)
        val targets = listOf(
            NativeTargetSpec("Lcom/discord/crash_reporting/TelemetryRingModule;", "append", listOf("Ljava/lang/String;", "D", "Ljava/lang/String;", READABLE_MAP_DESC, READABLE_ARRAY_DESC), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankStatsModule;", "requestReport", emptyList(), "Lcom/facebook/react/bridge/WritableMap;", NativeStubKind.RETURN_NULL),
            NativeTargetSpec("Lcom/discord/jank_stats/JankStatsModule;", "startTracking", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankStatsModule;", "stopTracking", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankStatsModule;", "setJankHeuristicMultiplier", listOf("D"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "beginScreenTransition", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "nameCurrentScreen", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "setScreenContext", listOf("Ljava/lang/String;", "Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "settleCurrentScreen", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "getPendingReports", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_EMPTY_ARRAY),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "hydrateLaunchId", listOf("Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "ackReports", listOf(READABLE_ARRAY_DESC), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/jank_stats/JankSessionModule;", "surfaceClosed", listOf("Ljava/lang/String;"), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/tti_manager/TTIModule;", "getAndroidArtProfileTelemetry", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            NativeTargetSpec("Lcom/discord/tti_manager/TTIManagerModule;", "getAllNativeTimestamps", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_EMPTY_ARRAY),
            NativeTargetSpec("Lcom/discord/tti_manager/TTIManagerModule;", "trackTTILogged", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/tti_manager/TTIManagerModule;", "initialize", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/tti_manager/TTIManagerModule;", "invalidate", emptyList(), "V", NativeStubKind.VOID),
            NativeTargetSpec("Lcom/discord/tti_manager/TTIManagerModule;", "logToDevice", listOf("Ljava/lang/String;"), "V", NativeStubKind.VOID),
        )
        val count = patchTargets(targets, "shouldBlockJankTti")
        if (count < 5) {
            throw PatchException("Discord: Expected >= 5 JankStats/TTI targets, patched only $count.")
        }
    }
}

// 4. Disable Advertising ID & AppsFlyer
@Suppress("unused")
val discordBlockAdsAttributionPatch = patch(
    name = "Disable Advertising ID & AppsFlyer",
    description = "Returns Limit-Ad-Tracking on AdsModule, resolves InstallReferrerModule to null, and dynamically neutralizes AppsFlyerLib implementation subclasses without hardcoded R8 names.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.BLOCK_ADS_ATTRIBUTION, jsDefaultOn = true)
        var count = patchTargets(
            listOf(
                NativeTargetSpec("Lcom/discord/ads/AdsModule;", "getGoogleAdvertisingId", listOf(PROMISE_DESC), "V", NativeStubKind.AD_ID_MAP),
                NativeTargetSpec("Lcom/discord/ads/AdsModule;", "resolveWithNullId", listOf(PROMISE_DESC), "V", NativeStubKind.AD_ID_MAP),
                NativeTargetSpec("Lcom/discord/analytics/InstallReferrerModule;", "get", listOf(PROMISE_DESC), "V", NativeStubKind.PROMISE_NULL),
            ),
            "shouldBlockAdsAttribution",
        )

        // Dynamic superclass discovery for AppsFlyerLib concrete implementation (resilient to AppsFlyer R8 renames!)
        val afImpls = findDiscordClassBySuperclass("Lcom/appsflyer/AppsFlyerLib;")
        for (afCls in afImpls) {
            val mutAf = mutableClassDefBy(afCls.type)
            for (m in mutAf.methods) {
                val params = m.parameterTypes.map { it.toString() }
                val kind = when {
                    m.name == "init" && m.returnType == "Lcom/appsflyer/AppsFlyerLib;" -> NativeStubKind.RETURN_SELF
                    m.name == "isStopped" && params.isEmpty() && m.returnType == "Z" -> NativeStubKind.RETURN_TRUE
                    m.name in setOf("start", "logEvent") && m.returnType == "V" &&
                        params.lastOrNull() == "Lcom/appsflyer/attribution/AppsFlyerRequestListener;" -> NativeStubKind.AF_SUCCESS
                    m.name in setOf(
                        "start", "logEvent", "logSession", "logLocation", "logAdRevenue",
                        "setCustomerIdAndLogSession", "updateServerUninstallToken",
                        "performOnAppAttribution", "performOnDeepLinking", "setAdditionalData",
                        "setAndroidIdData", "setImeiData", "setOaidData", "setInstallId",
                        "setCustomerUserId", "setPhoneNumber", "setUserEmails", "setPartnerData",
                    ) && m.returnType == "V" -> NativeStubKind.VOID
                    m.name in setOf("getAppsFlyerUID", "getAttributionId") && m.returnType == "Ljava/lang/String;" ->
                        NativeStubKind.RETURN_EMPTY_STRING
                    else -> null
                }
                if (kind != null && injectGuardedStub(m, "shouldBlockAdsAttribution", kind)) {
                    count++
                }
            }
        }
        // Dynamic AppsFlyer GAID helper neutralization (structural, zero hardcoded R8 class names!)
        val afGaidClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith("Lcom/appsflyer/internal/")) return@classDefForEach
            val hasGaidCode = cls.methods.any { m ->
                m.name == "getMonetizationNetwork" &&
                    m.returnType == "I" &&
                    m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;")
            }
            val hasGaidFlag = cls.methods.any { m ->
                (m.name == "getCurrencyIso4217Code" || m.name == "getRevenue") &&
                    m.returnType == "Z" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "Landroid/content/Context;"
            }
            if (hasGaidCode && hasGaidFlag) afGaidClasses.add(cls.type)
        }
        for (gaidType in afGaidClasses) {
            val mutGaid = mutableClassDefBy(gaidType)
            for (m in mutGaid.methods) {
                val params = m.parameterTypes.map { it.toString() }
                val kind = when {
                    m.name == "getMonetizationNetwork" && m.returnType == "I" &&
                        params == listOf("Landroid/content/Context;") -> NativeStubKind.RETURN_ZERO_INT
                    (m.name == "getCurrencyIso4217Code" || m.name == "getRevenue") &&
                        m.returnType == "Z" && params.size == 2 && params[0] == "Landroid/content/Context;" ->
                        NativeStubKind.RETURN_FALSE
                    else -> null
                }
                if (kind != null && injectGuardedStub(m, "shouldBlockAdsAttribution", kind)) {
                    count++
                }
            }
        }
        if (count < 3) {
            throw PatchException("Discord: Expected >= 3 Ads/Attribution targets, patched only $count.")
        }
    }
}

// 5. Clean tracking links
@Suppress("unused")
val discordCleanTrackingLinksPatch = patch(
    name = "Clean tracking links",
    description = "Strips utm_*, fbclid, gclid, igsh, si, and ref_src tracking parameters when sending or opening links in Discord.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.CLEAN_TRACKING_LINKS, jsDefaultOn = true)
    }
}

// 6. Reveal masked & suspicious links
@Suppress("unused")
val discordRevealMaskedLinksPatch = patch(
    name = "Reveal masked & suspicious links",
    description = "Annotates Markdown [label](url) links with their true destination host domain to guard against phishing links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.REVEAL_MASKED_LINKS, jsDefaultOn = true)
    }
}

// 7. Always open links externally
@Suppress("unused")
val discordOpenLinksExternallyPatch = patch(
    name = "Always open links externally",
    description = "Routes external HTTP(S) links directly to Android's default browser instead of Discord's built-in Custom Tabs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.OPEN_LINKS_EXTERNALLY, jsDefaultOn = false)
    }
}

// 8. Anonymous upload file names
@Suppress("unused")
val discordAnonymousFileNamesPatch = patch(
    name = "Anonymous upload file names",
    description = "Randomizes outgoing attachment filenames locally while preserving extensions so device model and capture timestamps are not leaked.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DISCORD)
    category(CATEGORY_PRIVACY)
    dependsOn(discordSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markDiscordFeatureApplied(DiscordFeatureId.ANONYMOUS_FILE_NAMES, jsDefaultOn = false)
    }
}
