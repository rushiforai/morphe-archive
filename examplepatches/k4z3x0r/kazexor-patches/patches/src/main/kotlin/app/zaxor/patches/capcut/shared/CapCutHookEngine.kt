/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/capcut/shared/CapCutHookEngine.kt
// Kotlin / Morphe Patcher / Clean-Room CapCut 20.5.0 bytecode hook helpers

package app.zaxor.patches.capcut.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.capcut.shared.CapCutConstants.APPLOVIN_FULLSCREEN_ACTIVITY
import app.zaxor.patches.capcut.shared.CapCutConstants.APPLOVIN_IMMERSIVE_ACTIVITY
import app.zaxor.patches.capcut.shared.CapCutConstants.APP_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.HOOKS_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.SPLASH_AD_ACTIVITY
import app.zaxor.patches.capcut.shared.CapCutConstants.WATERMARK_CONFIG_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureCapCutAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val alreadyHooked = onCreate.implementation!!.instructions.any {
        it.toString().contains("CapCutHooks;->onApplicationCreate")
    }
    if (alreadyHooked) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markCapCutFeatureApplied(featureId: String) {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val target = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = target.implementation!!.instructions
    val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }.takeIf { it >= 0 } ?: 0
    target.addInstructions(
        returnIdx,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markFeatureApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureWatermarkConfigGuardHook() {
    val wmCls = mutableClassDefByOrNull(WATERMARK_CONFIG_CLASS) ?: return
    for (m in wmCls.methods) {
        if ((m.name == "enableExportCheck" || m.name == "enableUseCheck") &&
            m.returnType == "Z" &&
            m.parameterTypes.isEmpty() &&
            m.implementation != null
        ) {
            val already = m.implementation!!.instructions.any {
                it.toString().contains("CapCutHooks;->shouldBypassWatermarkCheck")
            }
            if (already) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBypassWatermarkCheck()Z
                    move-result v0
                    if-eqz v0, :zaxor_cc_allow_wm
                    const/4 v0, 0x0
                    return v0
                    :zaxor_cc_allow_wm
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureSplashAndAdActivityHook() {
    for (clsName in listOf(SPLASH_AD_ACTIVITY, APPLOVIN_FULLSCREEN_ACTIVITY, APPLOVIN_IMMERSIVE_ACTIVITY)) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val already = onCreate.implementation!!.instructions.any {
            it.toString().contains("CapCutHooks;->interceptSplashOrFullscreenAd")
        }
        if (already) continue
        onCreate.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->interceptSplashOrFullscreenAd(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :zaxor_cc_allow_ad
                return-void
                :zaxor_cc_allow_ad
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensurePainterWatermarkHook() {
    val cls = mutableClassDefByOrNull("Lcom/bytedance/ies/painter/sdk/impl/PainterLayerImpl;") ?: return
    for (m in cls.methods) {
        if (m.returnType == "V" &&
            m.parameterTypes.any { it.toString().contains("WaterMarkConfig;") } &&
            m.implementation != null
        ) {
            if (m.implementation!!.instructions.any { it.toString().contains("CapCutHooks;->shouldSuppressWatermarkFilter") }) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressWatermarkFilter()Z
                    move-result v0
                    if-eqz v0, :zaxor_cc_allow_wmf
                    return-void
                    :zaxor_cc_allow_wmf
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureCapCutSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
        "Lcom/facebook/appevents/AppEventsLogger;" to setOf("logEvent"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            if (m.implementation!!.instructions.any { it.toString().contains("CapCutHooks;->shouldSuppressTelemetry") }) continue
            val lbl = "zaxor_cc_allow_" + m.name.hashCode().and(0xFFFF)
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
