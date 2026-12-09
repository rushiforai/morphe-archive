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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.delegateOriginalBodyToSyntheticHelper
import io.github.ryuuseiakira.locket.patches.shared.findDeadLocalRegister
import io.github.ryuuseiakira.locket.patches.shared.guardBooleanReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.guardNullReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.guardPromiseBooleanEarly
import io.github.ryuuseiakira.locket.patches.shared.guardVoidEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hookBeforeInstructionPreservingLabels
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations
import io.github.ryuuseiakira.locket.patches.shared.setOrAppendMetaData
import io.github.ryuuseiakira.locket.patches.shared.smaliRegisterName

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

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking and analytics",
    description = "Disables AppsFlyer, Amplitude, Sentry crash/tracing, Firebase Analytics/Performance/Crashlytics/Sessions, and native telemetry. [Toggle in Settings: Live (native dispatchers & Promise hooks; manifest flags stay disabled)]",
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

        val rawAnalyticsEnable = firebaseSetAnalyticsCollectionEnabledFingerprint.method
        val analyticsEnableMethod = if (rawAnalyticsEnable.localRegisterCount() < 1) {
            rawAnalyticsEnable.delegateOriginalBodyToSyntheticHelper(1)
        } else {
            rawAnalyticsEnable
        }
        val p1Reg = (analyticsEnableMethod.implementation?.registerCount ?: 2) - 1
        val forceAnalyticsFalseSmali = if (p1Reg <= 15) {
            "const/4 p1, 0x0"
        } else {
            """
                const/4 v0, 0x0
                move/16 p1, v0
            """.trimIndent()
        }
        analyticsEnableMethod.addInstructions(
            0,
            """
                const-string v0, "${PatchFeatureId.DISABLE_TRACKING}"
                invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :cond_allow_analytics_bool
                $forceAnalyticsFalseSmali
                :cond_allow_analytics_bool
            """.trimIndent(),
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
            var sdkFields: List<FieldReference> = emptyList()
            if (helperInitMethod != null && helperInstructions != null) {
                val insnList = helperInstructions.toList()
                val p0Raw = helperInitMethod.localRegisterCount()
                val superInitIndex = insnList.indexOfFirst { insn ->
                    insn.opcode == Opcode.INVOKE_DIRECT &&
                        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
                }
                val ctxIputIdx = insnList.indexOfFirst { insn ->
                    insn.opcode == Opcode.IPUT_OBJECT &&
                        (insn as? TwoRegisterInstruction)?.registerB == p0Raw &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                            ref.definingClass == helperClassType && ref.type == CONTEXT_TYPE
                        } == true
                }
                if (superInitIndex >= 0) {
                    val insertIndex = maxOf(superInitIndex, ctxIputIdx) + 1
                    sdkFields = insnList.drop(insertIndex)
                        .filter { insn ->
                            insn.opcode == Opcode.IPUT_OBJECT &&
                                (insn as? TwoRegisterInstruction)?.registerB == p0Raw
                        }
                        .mapNotNull { insn ->
                            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.takeIf { ref ->
                                ref.definingClass == helperClassType &&
                                    ref.type.startsWith("L") &&
                                    ref.type != CONTEXT_TYPE
                            }
                        }
                        .distinctBy { "${it.name}:${it.type}" }

                    val guardReg = helperInitMethod.findDeadLocalRegister(
                        startIndex = insertIndex,
                        maxRegisterExclusive = 16,
                    ) ?: throw PatchException(
                        "$helperClassType-><init>($CONTEXT_TYPE)V has no verified-dead local register < 16 at index $insertIndex for live tracking init guard.",
                    )
                    val guardRegName = helperInitMethod.smaliRegisterName(guardReg)
                    helperInitMethod.hookBeforeInstructionPreservingLabels(
                        insertIndex,
                        """
                            const-string $guardRegName, "${PatchFeatureId.DISABLE_TRACKING}"
                            invoke-static {$guardRegName}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                            move-result $guardRegName
                            if-eqz $guardRegName, :cond_allow_tracking_init
                            return-void
                            :cond_allow_tracking_init
                        """.trimIndent(),
                    )
                }
            }

            // Guard every void virtual method on the helper both on `isActive(DISABLE_TRACKING)`
            // AND against uninitialized SDK fields if tracking was toggled OFF live mid-session.
            for (origVirtual in helperClassDef.virtualMethods.toList()) {
                if (origVirtual.returnType == "V" && origVirtual.implementation != null) {
                    val virtualMethod = if (origVirtual.localRegisterCount() < 1) {
                        origVirtual.delegateOriginalBodyToSyntheticHelper(1)
                    } else {
                        origVirtual
                    }
                    if (sdkFields.isNotEmpty()) {
                        val nullChecks = if (virtualMethod.localRegisterCount() in 1..15) {
                            buildString {
                                sdkFields.forEachIndexed { idx, field ->
                                    appendLine("iget-object v0, p0, $helperClassType->${field.name}:${field.type}")
                                    appendLine("if-nez v0, :cond_sdk_ready_$idx")
                                    appendLine("return-void")
                                    appendLine(":cond_sdk_ready_$idx")
                                }
                            }.trimEnd()
                        } else {
                            buildString {
                                sdkFields.forEachIndexed { idx, field ->
                                    appendLine("move-object/from16 v0, p0")
                                    appendLine("iget-object v0, v0, $helperClassType->${field.name}:${field.type}")
                                    appendLine("if-nez v0, :cond_sdk_ready_$idx")
                                    appendLine("return-void")
                                    appendLine(":cond_sdk_ready_$idx")
                                }
                            }.trimEnd()
                        }
                        virtualMethod.addInstructions(0, nullChecks)
                    }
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

        // Firebase Crashlytics: early provider init + 3 static config readers + FirebaseCrashlytics API guards.
        val crashlyticsProviderClass = mutableClassDefBy(RN_CRASHLYTICS_INIT_PROVIDER_CLASS)
        val providerOnCreate = crashlyticsProviderClass.methods.firstOrNull { method ->
            method.name == "onCreate" && method.parameterTypes.isEmpty() && method.returnType == "Z"
        } ?: throw PatchException("Could not locate onCreate()Z on $RN_CRASHLYTICS_INIT_PROVIDER_CLASS.")
        providerOnCreate.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $LOCKET_PATCHES_SETTINGS_CLASS->initFromProvider(Landroid/content/ContentProvider;)V",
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

        val rawCrashlyticsSetBool = Fingerprint(
            definingClass = FIREBASE_CRASHLYTICS_CLASS,
            name = "setCrashlyticsCollectionEnabled",
            parameters = listOf("Z"),
            returnType = "V",
        ).method
        val crashlyticsSetBool = if (rawCrashlyticsSetBool.localRegisterCount() < 1) {
            rawCrashlyticsSetBool.delegateOriginalBodyToSyntheticHelper(1)
        } else {
            rawCrashlyticsSetBool
        }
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

        val rawCrashlyticsSetBoxedBool = Fingerprint(
            definingClass = FIREBASE_CRASHLYTICS_CLASS,
            name = "setCrashlyticsCollectionEnabled",
            parameters = listOf("Ljava/lang/Boolean;"),
            returnType = "V",
        ).method
        val crashlyticsSetBoxedBool = if (rawCrashlyticsSetBoxedBool.localRegisterCount() < 1) {
            rawCrashlyticsSetBoxedBool.delegateOriginalBodyToSyntheticHelper(1)
        } else {
            rawCrashlyticsSetBoxedBool
        }
        val boxedP1Raw = (crashlyticsSetBoxedBool.implementation?.registerCount ?: 2) - 1
        val forceBoxedFalseSmali = if (boxedP1Raw <= 15) {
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

        Fingerprint(
            definingClass = FIREBASE_CRASHLYTICS_CLASS,
            name = "isCrashlyticsCollectionEnabled",
            parameters = emptyList(),
            returnType = "Z",
        ).method.guardBooleanReturnEarly(PatchFeatureId.DISABLE_TRACKING, returnValue = false)

        for ((methodName, params) in crashlyticsVoidHooks) {
            Fingerprint(
                definingClass = FIREBASE_CRASHLYTICS_CLASS,
                name = methodName,
                parameters = params,
                returnType = "V",
            ).method.guardVoidEarly(PatchFeatureId.DISABLE_TRACKING)
        }

        // Firebase Sessions: dynamically resolve obfuscated SessionsSettings & SessionFirelogPublisherImpl
        // from unobfuscated FirebaseSessionsRegistrar without hardcoding R8 class names.
        val sessionsRegistrarClass = mutableClassDefBy(FIREBASE_SESSIONS_REGISTRAR_CLASS)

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

        Fingerprint(
            definingClass = FIREBASE_SESSION_LIFECYCLE_SERVICE_CLASS,
            name = "onBind",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "Landroid/os/IBinder;",
        ).method.guardNullReturnEarly(PatchFeatureId.DISABLE_TRACKING)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            for ((metaName, metaValue) in MANIFEST_TRACKING_META_DATA) {
                application.setOrAppendMetaData(metaName, metaValue)
            }
        }
    }
}
