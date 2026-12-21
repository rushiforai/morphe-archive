/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package cv.nguoiquanli.nqlpatches.patches.tuya

import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants.COMPATIBILITY_TUYA_SMART
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.firebase.firebaseManifestPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val APPSFLYER_CORE = "Lcom/appsflyer/internal/AFa1tSDK;"

/** AppsFlyer entry points that start attribution or log an event; `init` returns the library, the rest return nothing. */
private val APPSFLYER_VOID = setOf("start", "logEvent")

/**
 * The app's own switch that turns Firebase Analytics collection back on at runtime, overriding the manifest: a static
 * `(boolean)` method that logs "setAnalyticsCollectionEnabled(". R8 renames it between releases, so it is found by
 * that string.
 */
private object EnableAnalyticsCollectionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith("setAnalyticsCollectionEnabled(") == true
        } == true
    },
)

/**
 * The Tuya SDK's recorders of usage, timing and crash statistics, which queue them for upload with the device ID. Their
 * class and method names are the same in the four apps.
 */
private val TUYA_RECORDERS = mapOf(
    "Lcom/thingclips/smart/statsdk/EventAnalysisImpl;" to
        setOf("event", "eventStat", "eventSync", "eventWithInfos", "reportCrashEvent"),
    "Lcom/thingclips/smart/statsdk/LinkAnalysisImpl;" to setOf("start", "track", "end"),
    "Lcom/thingclips/sdk/log/cfgLog/CfgEventAnalysisImpl;" to setOf("event"),
)

private const val TUYA_BUSINESS = "Lcom/thingclips/smart/android/network/Business;"
private const val TUYA_API_PARAMS = "Lcom/thingclips/smart/android/network/ThingApiParams;"
private const val TUYA_BUSINESS_RESULT = "Lcom/thingclips/smart/android/network/business/BusinessResult;"
private const val TUYA_REAL_TIME_LOG_API = "m.hades.app.real.time.log"

private val tuyaStatisticsPatch = patch {
    execute {
        var stubbed = 0
        var guardedRequests = 0
        classDefForEach { classDef ->
            if (classDef.type == TUYA_BUSINESS) {
                // Drop every upload targeting m.hades.app.real.time.log at the shared Business transport.
                mutableClassDefBy(classDef).methods.forEach { method ->
                    val params = method.parameterTypes.map(CharSequence::toString)
                    val isAsync = method.name == "asyncRequest" && method.returnType == "V" &&
                        (params == listOf(TUYA_API_PARAMS) || params.size == 4 && params[0] == TUYA_API_PARAMS)
                    val isSync = method.name == "syncRequest" && method.returnType == TUYA_BUSINESS_RESULT &&
                        params == listOf(TUYA_API_PARAMS, "Ljava/lang/Class;")
                    if (!isAsync && !isSync) return@forEach

                    val earlyReturn = if (isSync) {
                        """
                            new-instance v0, $TUYA_BUSINESS_RESULT
                            invoke-direct { v0 }, $TUYA_BUSINESS_RESULT-><init>()V
                            return-object v0
                        """.trimIndent()
                    } else {
                        "return-void"
                    }
                    method.addInstructionsWithLabels(
                        0,
                        """
                            if-eqz p1, :proceed
                            invoke-virtual { p1 }, $TUYA_API_PARAMS->getApiName()Ljava/lang/String;
                            move-result-object v0
                            const-string v1, "$TUYA_REAL_TIME_LOG_API"
                            invoke-virtual { v1, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                            move-result v0
                            if-eqz v0, :proceed
                            $earlyReturn
                        """,
                        ExternalLabel("proceed", method.getInstruction(0)),
                    )
                    guardedRequests++
                }
                return@classDefForEach
            }
            val names = TUYA_RECORDERS[classDef.type] ?: return@classDefForEach
            mutableClassDefBy(classDef).methods
                .filter { it.name in names && it.returnType == "V" && it.implementation != null }
                .forEach {
                    it.addInstructions(0, "return-void")
                    stubbed++
                }
        }
        // Six event recorders, three link recorders and two config recorders.
        if (stubbed != 11) throw PatchException("Tuya: expected 11 statistics recorders, found $stubbed")
        // Two asyncRequest overloads and syncRequest on Business.
        if (guardedRequests != 3) throw PatchException("Tuya: expected 3 Business request methods, found $guardedRequests")
    }
}

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable Tuya analytics",
    description = "Turns off analytics and tracking.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUYA_SMART)
    category("Privacy")
    dependsOn(firebaseManifestPatch(), tuyaStatisticsPatch)

    execute {
        // The app turns Firebase Analytics collection on after login; without this it would override the manifest.
        // Some builds include Firebase services without the Analytics runtime switch.
        EnableAnalyticsCollectionFingerprint.methodOrNull?.addInstructions(0, "return-void")

        var stubbed = 0
        classDefForEach { classDef ->
            if (classDef.type != APPSFLYER_CORE) return@classDefForEach
            mutableClassDefBy(classDef).methods.forEach { method ->
                when {
                    method.name == "init" && method.returnType == "Lcom/appsflyer/AppsFlyerLib;" -> {
                        method.addInstructions(0, "return-object p0")
                        stubbed++
                    }
                    method.name in APPSFLYER_VOID && method.returnType == "V" -> {
                        method.addInstructions(0, "return-void")
                        stubbed++
                    }
                }
            }
        }
        // init, three start overloads and two logEvent overloads.
        if (stubbed == 0) throw PatchException("Tuya Smart: no supported AppsFlyer entry points, found $stubbed")
    }
}
