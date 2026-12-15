/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/duolingo/shared/DuolingoHookEngine.kt

package app.zaxor.patches.duolingo.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.duolingo.shared.DuolingoConstants.APP_CLASS
import app.zaxor.patches.duolingo.shared.DuolingoConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureDuolingoAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("DuolingoHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markDuolingoFeatureApplied(featureId: String) {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = onCreate.implementation!!.instructions
    val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }.takeIf { it >= 0 } ?: 0
    onCreate.addInstructions(
        returnIdx,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markFeatureApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureDuolingoAdActivityHook() {
    for (clsName in listOf("Lcom/bytedance/sdk/openadsdk/activity/single/TTAdActivity;", "Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenVideoActivity;", "Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenExpressVideoActivity;")) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.implementation!!.instructions.any { it.toString().contains("DuolingoHooks;->interceptAdActivity") }) continue
        onCreate.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->interceptAdActivity(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :zaxor_dl_allow_ad
                return-void
                :zaxor_dl_allow_ad
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureDuolingoSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/adjust/sdk/Adjust;" to setOf("trackEvent", "onCreate"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
        "Lcom/facebook/appevents/AppEventsLogger;" to setOf("logEvent"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            if (m.implementation!!.instructions.any { it.toString().contains("DuolingoHooks;->shouldSuppressTelemetry") }) continue
            val lbl = "zaxor_dl_allow_" + m.name.hashCode().and(0xFFFF)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    return-void
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }
}
