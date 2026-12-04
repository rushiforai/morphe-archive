// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/DisableTrackingPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Disable tracking and analytics patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.guardBooleanReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.guardPromiseBooleanEarly
import io.github.ryuuseiakira.locket.patches.shared.guardVoidEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations
import io.github.ryuuseiakira.locket.patches.shared.setOrAppendMetaData

private const val FIREBASE_ANALYTICS_CLASS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
private const val RN_APPSFLYER_MODULE_CLASS = "Lcom/appsflyer/reactnative/RNAppsFlyerModule;"
private const val AMPLITUDE_RN_MODULE_CLASS = "Lcom/amplitude/reactnative/AmplitudeReactNativeModule;"
private const val ANALYTICS_MODULE_CLASS = "Lcom/locket/Locket/Analytics/AnalyticsModule;"
private const val RN_SENTRY_MODULE_CLASS = "Lio/sentry/react/RNSentryModule;"

private const val CONTEXT_TYPE = "Landroid/content/Context;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val READABLE_MAP_TYPE = "Lcom/facebook/react/bridge/ReadableMap;"
private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

private val cameraDebugSetTelemetryFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/CameraDebug/CameraDebugModule;",
    name = "setTelemetryEnabled",
    parameters = listOf("Z"),
    returnType = "Z",
)

private val firebaseSetAnalyticsCollectionEnabledFingerprint = Fingerprint(
    definingClass = FIREBASE_ANALYTICS_CLASS,
    isStatic = false,
    parameters = listOf("Z"),
    returnType = "V",
)

private val analyticsSetUserIdFingerprint = Fingerprint(
    definingClass = ANALYTICS_MODULE_CLASS,
    name = "setUserId",
    parameters = listOf(STRING_TYPE),
    returnType = "V",
)

internal data class MethodCallSite(
    val definingClass: String,
    val name: String,
    val parameterTypes: List<String>,
    val returnType: String,
)

private fun MethodReference.toCallSite(): MethodCallSite = MethodCallSite(
    definingClass = definingClass,
    name = name,
    parameterTypes = parameterTypes.map { it.toString() },
    returnType = returnType,
)

internal fun resolveNativeAnalyticsHelperClass(
    setUserIdCalls: Sequence<MethodCallSite>,
    analyticsModuleInitCalls: Sequence<MethodCallSite>,
): String? {
    fun isCandidateHelperClass(definingClass: String): Boolean =
        definingClass != ANALYTICS_MODULE_CLASS &&
            !definingClass.startsWith("Ljava/") &&
            !definingClass.startsWith("Landroid/") &&
            !definingClass.startsWith("Landroidx/") &&
            !definingClass.startsWith("Lkotlin/") &&
            !definingClass.startsWith("Lcom/facebook/react/")

    val fromSetUserId = setUserIdCalls.firstOrNull { ref ->
        ref.name != "<init>" &&
            ref.returnType == "V" &&
            ref.parameterTypes == listOf(STRING_TYPE) &&
            isCandidateHelperClass(ref.definingClass)
    }?.definingClass
    if (fromSetUserId != null) return fromSetUserId

    return analyticsModuleInitCalls.firstOrNull { ref ->
        ref.name == "<init>" &&
            ref.returnType == "V" &&
            ref.parameterTypes == listOf(CONTEXT_TYPE) &&
            isCandidateHelperClass(ref.definingClass)
    }?.definingClass
}

private val firebaseVoidHookParamLists = listOf(
    listOf(STRING_TYPE, "Landroid/os/Bundle;"),
    emptyList(),
    listOf("Landroid/os/Bundle;"),
    listOf("J"),
    listOf(STRING_TYPE),
    listOf(STRING_TYPE, STRING_TYPE),
    listOf("Landroid/app/Activity;", STRING_TYPE, STRING_TYPE),
)

private val appsFlyerVoidHooks: List<Pair<String, List<String>>> = listOf(
    "startSdk" to emptyList(),
    "performOnDeepLinking" to emptyList(),
    "logAdRevenue" to listOf(READABLE_MAP_TYPE),
    "logCrossPromotionImpression" to listOf(STRING_TYPE, STRING_TYPE, READABLE_MAP_TYPE),
    "setConsentData" to listOf(READABLE_MAP_TYPE),
    "initSdkWithCallBack" to listOf(
        READABLE_MAP_TYPE,
        "Lcom/facebook/react/bridge/Callback;",
        "Lcom/facebook/react/bridge/Callback;",
    ),
    "logEvent" to listOf(
        STRING_TYPE,
        READABLE_MAP_TYPE,
        "Lcom/facebook/react/bridge/Callback;",
        "Lcom/facebook/react/bridge/Callback;",
    ),
)

private val amplitudePromiseHooks: List<Pair<String, List<String>>> = listOf(
    "initialize" to listOf(STRING_TYPE, STRING_TYPE, REACT_PROMISE_TYPE),
    "identify" to listOf(STRING_TYPE, READABLE_MAP_TYPE, REACT_PROMISE_TYPE),
    "groupIdentify" to listOf(STRING_TYPE, STRING_TYPE, STRING_TYPE, READABLE_MAP_TYPE, REACT_PROMISE_TYPE),
    "logEvent" to listOf(STRING_TYPE, STRING_TYPE, REACT_PROMISE_TYPE),
    "logEventWithProperties" to listOf(STRING_TYPE, STRING_TYPE, READABLE_MAP_TYPE, REACT_PROMISE_TYPE),
    "logRevenueV2" to listOf(STRING_TYPE, READABLE_MAP_TYPE, REACT_PROMISE_TYPE),
    "setUserId" to listOf(STRING_TYPE, STRING_TYPE, REACT_PROMISE_TYPE),
    "setUserProperties" to listOf(STRING_TYPE, READABLE_MAP_TYPE, REACT_PROMISE_TYPE),
    "setAdvertisingIdForDeviceId" to listOf(STRING_TYPE, REACT_PROMISE_TYPE),
    "setAppSetIdForDeviceId" to listOf(STRING_TYPE, REACT_PROMISE_TYPE),
    "uploadEvents" to listOf(STRING_TYPE, REACT_PROMISE_TYPE),
)

private val sentryPromiseBoolHooks: List<Triple<String, List<String>, Boolean>> = listOf(
    Triple("initNativeSdk", listOf(READABLE_MAP_TYPE, REACT_PROMISE_TYPE), false),
    Triple("captureEnvelope", listOf(STRING_TYPE, READABLE_MAP_TYPE, REACT_PROMISE_TYPE), true),
)

private val sentryVoidHooks: List<Pair<String, List<String>>> = listOf(
    "addBreadcrumb" to listOf(READABLE_MAP_TYPE),
    "setUser" to listOf(READABLE_MAP_TYPE, READABLE_MAP_TYPE),
)

internal val MANIFEST_TRACKING_META_DATA: List<Pair<String, String>> = listOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "google_analytics_default_allow_analytics_storage" to "false",
    "google_analytics_default_allow_ad_storage" to "false",
    "google_analytics_default_allow_ad_user_data" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true",
)

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking and analytics",
    description = "Disables AppsFlyer, Amplitude, Sentry crash/tracing, Firebase Analytics/Performance, and native telemetry. [Toggle in Settings: Live (native dispatchers & Promise hooks; manifest flags stay disabled)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.DISABLE_TRACKING)

        val earlyReturnUndefined = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
            0x00,
            HbcOpcodes.OP_RET,
            0x00,
        )

        queueBundleMutations(
            "Disable tracking and analytics",
            HermesMutation.RemoteConfigReturnConst(
                functionName = "androidReadopsAmplitudeLogging",
                getterMethodName = "getBoolean",
                configKey = "android_readops_amplitude_logging",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.RemoteConfigReturnConst(
                functionName = "androidSendDebugInfo",
                getterMethodName = "getBoolean",
                configKey = "android_send_debug_info",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.RemoteConfigReturnConst(
                functionName = "sentryPerformanceTracking",
                getterMethodName = "getBoolean",
                configKey = "sentry_performance_tracking",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.RemoteConfigReturnConst(
                functionName = "sentrySessionTracking",
                getterMethodName = "getBoolean",
                configKey = "sentry_session_tracking",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.RemoteConfigReturnConst(
                functionName = "sentryTombstone",
                getterMethodName = "getBoolean",
                configKey = "sentry_tombstone",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.RemoteConfigReturnConst(
                functionName = "sentrySampleRate",
                getterMethodName = "getNumber",
                configKey = "sentry_sample_rate",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_ZERO,
            ),
            HermesMutation.RemoteConfigReturnConst(
                functionName = "sentryTracesSampleRate",
                getterMethodName = "getNumber",
                configKey = "sentry_trace_sample_rate",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_ZERO,
            ),
            HermesMutation.RemoteConfigReturnConst(
                functionName = "sentryProfilesSampleRate",
                getterMethodName = "getNumber",
                configKey = "sentry_profiles_sample_rate",
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_ZERO,
            ),
            HermesMutation.ForceEntryJumpTrue(
                functionName = "getSentryInitConfig",
                requiredStrings = listOf("SENTRY_DEFAULT_SAMPLE_RATE", "integrations"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "identifySentryUser",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("setUser", "id"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "initAppsFlyer",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("appsFlyer", "initSdk"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "logAppsFlyerEvent",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("logEvent"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "logEventToAppsFlyer",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("logAppsFlyerEvent"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "enableAdServicesAttributionTokenCollection",
                replacement = earlyReturnUndefined,
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "initAmplitudeFlags",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("Identify", "identify"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "logEventToAmplitudeIfEnabled",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("isAmplitudeEventRemotelyEnabled", "logEvent"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "setAnalyticsUserId",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("setUserId", "user_uid"),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "logEventToFirebase",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("logEvent", "Failed to log event \""),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "trackEvent",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf(
                    "Skipping event tracking, the EventsTracker is silent",
                    "eventsQueue",
                ),
            ),
            HermesMutation.FunctionEarlyReturn(
                functionName = "setNativeTelemetryEnabled",
                replacement = earlyReturnUndefined,
                requiredStrings = listOf("CameraDebug", "setTelemetryEnabled"),
            ),
        )

        cameraDebugSetTelemetryFingerprint.method.guardBooleanReturnEarly(
            PatchFeatureId.DISABLE_TRACKING,
            returnValue = false,
        )

        val analyticsEnableMethod = firebaseSetAnalyticsCollectionEnabledFingerprint.method
        val p1Reg = analyticsEnableMethod.implementation!!.registerCount - 1
        analyticsEnableMethod.addInstructions(
            0,
            if (p1Reg <= 15) {
                "const/4 p1, 0x0"
            } else {
                """
                    const/4 v0, 0x0
                    move/16 p1, v0
                """.trimIndent()
            },
        )

        for (params in firebaseVoidHookParamLists) {
            Fingerprint(
                definingClass = FIREBASE_ANALYTICS_CLASS,
                isStatic = false,
                parameters = params,
                returnType = "V",
            ).method.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        for ((methodName, params) in appsFlyerVoidHooks) {
            Fingerprint(
                definingClass = RN_APPSFLYER_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).method.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        for ((methodName, params) in amplitudePromiseHooks) {
            Fingerprint(
                definingClass = AMPLITUDE_RN_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).method.guardPromiseBooleanEarly(PatchFeatureId.DISABLE_TRACKING, resolvedValue = true)
        }

        val setUserIdCalls = analyticsSetUserIdFingerprint.originalMethod.instructions
            .asSequence()
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toCallSite() }
        val analyticsModuleClass = mutableClassDefBy(ANALYTICS_MODULE_CLASS)
        val analyticsModuleInitCalls = analyticsModuleClass.methods
            .asSequence()
            .filter { it.name == "<init>" }
            .flatMap { it.implementation?.instructions?.asSequence() ?: emptySequence() }
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toCallSite() }
        val helperClassType = resolveNativeAnalyticsHelperClass(setUserIdCalls, analyticsModuleInitCalls)

        analyticsSetUserIdFingerprint.method.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)

        if (helperClassType != null) {
            val helperClassDef = mutableClassDefBy(helperClassType)
            val helperInitMethod = helperClassDef.methods.firstOrNull { method ->
                method.name == "<init>" &&
                    method.returnType == "V" &&
                    method.parameterTypes == listOf(CONTEXT_TYPE)
            }
            val helperInstructions = helperInitMethod?.implementation?.instructions
            if (helperInitMethod != null && helperInstructions != null) {
                val superInitIndex = helperInstructions.indexOfFirst { insn ->
                    insn.opcode == Opcode.INVOKE_DIRECT &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
                }
                if (superInitIndex >= 0) {
                    helperInitMethod.addInstructions(superInitIndex + 1, "return-void")
                }
            }

            for (virtualMethod in helperClassDef.virtualMethods) {
                if (virtualMethod.returnType == "V" && virtualMethod.implementation != null) {
                    virtualMethod.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
                }
            }
        }

        for ((methodName, params, resolvedValue) in sentryPromiseBoolHooks) {
            Fingerprint(
                definingClass = RN_SENTRY_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).method.guardPromiseBooleanEarly(PatchFeatureId.DISABLE_TRACKING, resolvedValue = resolvedValue)
        }

        for ((methodName, params) in sentryVoidHooks) {
            Fingerprint(
                definingClass = RN_SENTRY_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).method.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            for ((metaName, metaValue) in MANIFEST_TRACKING_META_DATA) {
                application.setOrAppendMetaData(metaName, metaValue)
            }
        }
    }
}
