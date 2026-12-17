/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/DisableTrackingPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Disable tracking and analytics patch

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_PATCHES_SETTINGS_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardBooleanReturnEarly
import app.zaxor.patches.locket.shared.guardNullReturnEarly
import app.zaxor.patches.locket.shared.guardPromiseBooleanEarly
import app.zaxor.patches.locket.shared.guardVoidEarly
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.queueBundleMutations
import app.zaxor.patches.locket.shared.setOrAppendMetaData
import app.zaxor.patches.locket.shared.LocketPolicyKernel

private const val FIREBASE_ANALYTICS_CLASS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
private const val RN_CRASHLYTICS_INIT_PROVIDER_CLASS =
    "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsInitProvider;"
private const val FIREBASE_CRASHLYTICS_CLASS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
private const val FIREBASE_SESSIONS_REGISTRAR_CLASS = "Lcom/google/firebase/sessions/FirebaseSessionsRegistrar;"
private const val FIREBASE_SESSION_LIFECYCLE_SERVICE_CLASS = "Lcom/google/firebase/sessions/SessionLifecycleService;"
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

private val crashlyticsInitConfigAnchors: List<String> = listOf(
    "crashlytics_auto_collection_enabled",
    "crashlytics_javascript_exception_handler_chaining_enabled",
    "crashlytics_is_error_generation_on_js_crash_enabled",
)

private val crashlyticsVoidHooks: List<Pair<String, List<String>>> = listOf(
    "recordException" to listOf("Ljava/lang/Throwable;"),
    "log" to listOf(STRING_TYPE),
    "setUserId" to listOf(STRING_TYPE),
    "sendUnsentReports" to emptyList(),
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
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
)

internal val disableTrackingPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.DISABLE_TRACKING)

        val earlyReturnUndefined = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
            0x00,
            HbcOpcodes.OP_RET,
            0x00,
        )

        queueBundleMutations(
            "Block telemetry & analytics SDKs",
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

        // Native 2.2.3+ SentryAndroid.init guard (0% hardcode obfuscated class).
        Fingerprint(
            strings = listOf("Fatal error during SentryAndroid.init(...)"),
        ).methodOrNull?.let { sentryInit ->
            if (sentryInit.returnType == "V") {
                sentryInit.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
            } else if (sentryInit.returnType.startsWith("L")) {
                sentryInit.guardNullReturnEarly(PatchFeatureId.DISABLE_TRACKING)
            }
        }

        cameraDebugSetTelemetryFingerprint.methodOrNull?.guardBooleanReturnEarly(
            PatchFeatureId.DISABLE_TRACKING,
            returnValue = false,
        )

        firebaseSetAnalyticsCollectionEnabledFingerprint.methodOrNull?.let { analyticsEnableMethod ->
            if (analyticsEnableMethod.localRegisterCount() < 1) {
                throw PatchException(
                    "$FIREBASE_ANALYTICS_CLASS->setAnalyticsCollectionEnabled requires >= 1 local register.",
                )
            }
            analyticsEnableMethod.addInstructionsWithLabels(
                0,
                """
                    const-string v0, "${PatchFeatureId.DISABLE_TRACKING}"
                    invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_analytics_toggle
                    const/16 p1, 0x0
                    :zaxor_allow_analytics_toggle
                """.trimIndent(),
            )
        }

        for (params in firebaseVoidHookParamLists) {
            Fingerprint(
                definingClass = FIREBASE_ANALYTICS_CLASS,
                isStatic = false,
                parameters = params,
                returnType = "V",
            ).methodOrNull?.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        for ((methodName, params) in appsFlyerVoidHooks) {
            Fingerprint(
                definingClass = RN_APPSFLYER_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).methodOrNull?.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        for ((methodName, params) in amplitudePromiseHooks) {
            Fingerprint(
                definingClass = AMPLITUDE_RN_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).methodOrNull?.guardPromiseBooleanEarly(PatchFeatureId.DISABLE_TRACKING, resolvedValue = true)
        }

        // Native 2.5.0+ structural AppsFlyerLib & Amplitude Android SDK void guards (zero hardcoded R8 names).
        val nativeAppsFlyerImplTypes = linkedSetOf<String>()
        val nativeAmplitudeTypes = linkedSetOf<String>()
        classDefForEach { cd ->
            if (AccessFlags.ABSTRACT.isSet(cd.accessFlags) || AccessFlags.INTERFACE.isSet(cd.accessFlags)) {
                return@classDefForEach
            }
            if (cd.superclass == "Lcom/appsflyer/AppsFlyerLib;") {
                nativeAppsFlyerImplTypes.add(cd.type)
            } else if (cd.type.startsWith("Lcom/amplitude/android/")) {
                nativeAmplitudeTypes.add(cd.type)
            }
        }
        val appsFlyerGuardedNames = setOf("start", "logEvent", "logAdRevenue", "sendPushNotificationData")
        for (afType in nativeAppsFlyerImplTypes) {
            val afClass = mutableClassDefBy(afType)
            for (method in afClass.virtualMethods) {
                if (method.returnType == "V" &&
                    method.implementation != null &&
                    !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
                    method.name in appsFlyerGuardedNames
                ) {
                    method.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
                }
            }
        }
        val amplitudeGuardedNames = setOf("track", "identify", "groupIdentify", "revenue", "flush")
        for (ampType in nativeAmplitudeTypes) {
            val ampClass = mutableClassDefBy(ampType)
            for (method in ampClass.virtualMethods) {
                if (method.returnType == "V" &&
                    method.implementation != null &&
                    !AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
                    method.name in amplitudeGuardedNames
                ) {
                    method.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
                }
            }
        }

        if (analyticsSetUserIdFingerprint.methodOrNull != null) {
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
                        if (helperInitMethod.localRegisterCount() >= 1) {
                            helperInitMethod.addInstructions(
                                superInitIndex + 1,
                                """
                                    const-string v0, "${PatchFeatureId.DISABLE_TRACKING}"
                                    invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                                    move-result v0
                                    if-eqz v0, :cond_allow_tracking_init
                                    return-void
                                    :cond_allow_tracking_init
                                """.trimIndent(),
                            )
                        } else {
                            helperInitMethod.addInstructions(superInitIndex + 1, "return-void")
                        }
                    }
                }

                // Guard every void virtual method on the helper both on `isActive(DISABLE_TRACKING)`
                // AND against uninitialized SDK fields if tracking was toggled OFF live mid-session.
                val sdkFields = helperClassDef.instanceFields.filter { field ->
                    field.type.startsWith("L") && field.type != CONTEXT_TYPE
                }
                for (virtualMethod in helperClassDef.virtualMethods) {
                    if (virtualMethod.returnType == "V" && virtualMethod.implementation != null) {
                        if (virtualMethod.localRegisterCount() in 1..15 && sdkFields.isNotEmpty()) {
                            val nullChecks = buildString {
                                sdkFields.forEachIndexed { idx, field ->
                                    appendLine("iget-object v0, p0, $helperClassType->${field.name}:${field.type}")
                                    appendLine("if-nez v0, :cond_sdk_ready_$idx")
                                    appendLine("return-void")
                                    appendLine(":cond_sdk_ready_$idx")
                                }
                            }.trimEnd()
                            virtualMethod.addInstructions(0, nullChecks)
                        }
                        virtualMethod.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
                    }
                }
            }
        }

        for ((methodName, params, resolvedValue) in sentryPromiseBoolHooks) {
            Fingerprint(
                definingClass = RN_SENTRY_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).methodOrNull?.guardPromiseBooleanEarly(PatchFeatureId.DISABLE_TRACKING, resolvedValue = resolvedValue)
        }

        for ((methodName, params) in sentryVoidHooks) {
            Fingerprint(
                definingClass = RN_SENTRY_MODULE_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).methodOrNull?.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        // Firebase Crashlytics: early provider init + 3 static config readers + FirebaseCrashlytics API guards.
        runCatching { mutableClassDefBy(RN_CRASHLYTICS_INIT_PROVIDER_CLASS) }.getOrNull()?.let { crashlyticsProviderClass ->
            val providerOnCreate = crashlyticsProviderClass.methods.firstOrNull { method ->
                method.name == "onCreate" && method.parameterTypes.isEmpty() && method.returnType == "Z"
            } ?: throw PatchException("Could not locate onCreate()Z on $RN_CRASHLYTICS_INIT_PROVIDER_CLASS.")
            providerOnCreate.addInstructions(
                0,
                "invoke-static {p0}, $LOCKET_PATCHES_SETTINGS_CLASS->initFromProvider(Landroid/content/ContentProvider;)V",
            )

            for (anchor in crashlyticsInitConfigAnchors) {
                val matches = crashlyticsProviderClass.methods.filter { method ->
                    AccessFlags.STATIC.isSet(method.accessFlags) &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "Z" &&
                        method.instructions.any { insn ->
                            ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == anchor
                        }
                }
                if (matches.size != 1) {
                    throw PatchException(
                        "Expected 1 static ()Z method containing '$anchor' on $RN_CRASHLYTICS_INIT_PROVIDER_CLASS, found ${matches.size}.",
                    )
                }
                matches.single().guardBooleanReturnEarly(PatchFeatureId.DISABLE_TRACKING, returnValue = false)
            }
        }

        Fingerprint(
            definingClass = FIREBASE_CRASHLYTICS_CLASS,
            name = "setCrashlyticsCollectionEnabled",
            parameters = listOf("Z"),
            returnType = "V",
        ).methodOrNull?.let { crashlyticsSetBool ->
            if (crashlyticsSetBool.localRegisterCount() >= 1) {
                val p1Raw = (crashlyticsSetBool.implementation?.registerCount ?: 2) - 1
                val forceFalseSmali = if (p1Raw <= 15) {
                    "const/4 p1, 0x0"
                } else {
                    """
                        const/4 v0, 0x0
                        move/16 p1, v0
                    """.trimIndent()
                }
                crashlyticsSetBool.addInstructions(
                    0,
                    """
                        const-string v0, "${PatchFeatureId.DISABLE_TRACKING}"
                        invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :cond_allow_crashlytics_bool
                        $forceFalseSmali
                        :cond_allow_crashlytics_bool
                    """.trimIndent(),
                )
            } else {
                crashlyticsSetBool.addInstructions(0, "const/4 p1, 0x0")
            }
        }

        Fingerprint(
            definingClass = FIREBASE_CRASHLYTICS_CLASS,
            name = "setCrashlyticsCollectionEnabled",
            parameters = listOf("Ljava/lang/Boolean;"),
            returnType = "V",
        ).methodOrNull?.let { crashlyticsSetBoxedBool ->
            if (crashlyticsSetBoxedBool.localRegisterCount() >= 1) {
                val p1Raw = (crashlyticsSetBoxedBool.implementation?.registerCount ?: 2) - 1
                val forceBoxedFalseSmali = if (p1Raw <= 15) {
                    "sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
                } else {
                    """
                        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        move-object/16 p1, v0
                    """.trimIndent()
                }
                crashlyticsSetBoxedBool.addInstructions(
                    0,
                    """
                        const-string v0, "${PatchFeatureId.DISABLE_TRACKING}"
                        invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :cond_allow_crashlytics_boxed
                        $forceBoxedFalseSmali
                        :cond_allow_crashlytics_boxed
                    """.trimIndent(),
                )
            } else {
                crashlyticsSetBoxedBool.addInstructions(0, "sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
            }
        }

        Fingerprint(
            definingClass = FIREBASE_CRASHLYTICS_CLASS,
            name = "isCrashlyticsCollectionEnabled",
            parameters = emptyList(),
            returnType = "Z",
        ).methodOrNull?.guardBooleanReturnEarly(PatchFeatureId.DISABLE_TRACKING, returnValue = false)

        for ((methodName, params) in crashlyticsVoidHooks) {
            Fingerprint(
                definingClass = FIREBASE_CRASHLYTICS_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).methodOrNull?.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        // Firebase Sessions: dynamically resolve obfuscated SessionsSettings & SessionFirelogPublisherImpl
        // from unobfuscated FirebaseSessionsRegistrar without hardcoding R8 class names.
        runCatching { mutableClassDefBy(FIREBASE_SESSIONS_REGISTRAR_CLASS) }.getOrNull()?.let { sessionsRegistrarClass ->
            val settingsLambdaMatches = sessionsRegistrarClass.methods.filter { method ->
                method.instructions.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "container[blockingDispatcher]"
                }
            }
            if (settingsLambdaMatches.size != 1) {
                throw PatchException(
                    "Expected 1 FirebaseSessionsRegistrar lambda referencing 'container[blockingDispatcher]', found ${settingsLambdaMatches.size}.",
                )
            }
            val sessionsSettingsClass = mutableClassDefBy(settingsLambdaMatches.single().returnType)
            val sessionsEnabledGetters = sessionsSettingsClass.virtualMethods.filter { method ->
                method.parameterTypes.isEmpty() && method.returnType == "Z" && method.implementation != null
            }
            if (sessionsEnabledGetters.size != 1) {
                throw PatchException(
                    "Expected 1 zero-arg ()Z getter on ${sessionsSettingsClass.type}, found ${sessionsEnabledGetters.size}.",
                )
            }
            sessionsEnabledGetters.single().guardBooleanReturnEarly(PatchFeatureId.DISABLE_TRACKING, returnValue = false)

            val publisherLambdaMatches = sessionsRegistrarClass.methods.filter { method ->
                method.instructions.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "container.getProvider(transportFactory)"
                }
            }
            if (publisherLambdaMatches.size != 1) {
                throw PatchException(
                    "Expected 1 FirebaseSessionsRegistrar lambda referencing 'container.getProvider(transportFactory)', found ${publisherLambdaMatches.size}.",
                )
            }
            val publisherLambda = publisherLambdaMatches.single()
            val publisherInterfaceClass = mutableClassDefBy(publisherLambda.returnType)
            val publisherIfaceMethods = publisherInterfaceClass.virtualMethods.filter { method ->
                method.parameterTypes.size == 1 && method.returnType == "V"
            }
            if (publisherIfaceMethods.size != 1) {
                throw PatchException(
                    "Expected 1 single-arg void method on ${publisherInterfaceClass.type}, found ${publisherIfaceMethods.size}.",
                )
            }
            val logSessionSig = publisherIfaceMethods.single()

            val publisherImplType = publisherLambda.instructions
                .asSequence()
                .filter { it.opcode == Opcode.NEW_INSTANCE }
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
                .firstOrNull()
                ?: throw PatchException(
                    "Could not resolve SessionFirelogPublisherImpl via new-instance in $FIREBASE_SESSIONS_REGISTRAR_CLASS.",
                )
            val publisherImplClass = mutableClassDefBy(publisherImplType)
            val logSessionParamType = logSessionSig.parameterTypes[0].toString()
            val logSessionMatches = publisherImplClass.virtualMethods.filter { method ->
                method.name == logSessionSig.name &&
                    method.returnType == "V" &&
                    method.parameterTypes.size == 1 &&
                    method.parameterTypes[0].toString() == logSessionParamType &&
                    method.implementation != null
            }
            if (logSessionMatches.size != 1) {
                throw PatchException(
                    "Expected 1 ${logSessionSig.name}($logSessionParamType)V on $publisherImplType, found ${logSessionMatches.size}.",
                )
            }
            logSessionMatches.single().guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        Fingerprint(
            definingClass = FIREBASE_SESSION_LIFECYCLE_SERVICE_CLASS,
            name = "onBind",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "Landroid/os/IBinder;",
        ).methodOrNull?.guardNullReturnEarly(PatchFeatureId.DISABLE_TRACKING)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            for ((metaName, metaValue) in MANIFEST_TRACKING_META_DATA) {
                application.setOrAppendMetaData(metaName, metaValue)
            }
        }
    }
}
