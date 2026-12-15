/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/facebook/shared/FacebookHookEngine.kt
// Kotlin / Morphe Patcher / Clean-Room Facebook 589 bytecode hook helpers

package app.zaxor.patches.facebook.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.facebook.shared.FacebookConstants.ANALYTICS_LOGGER_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.APP_CLASS
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.BROWSER_LITE_SHEET_ACTIVITY
import app.zaxor.patches.facebook.shared.FacebookConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureFacebookAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: return
    val alreadyHooked = onCreate.implementation!!.instructions.any {
        it.toString().contains("FacebookHooks;->onApplicationCreate")
    }
    if (alreadyHooked) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markFacebookFeatureApplied(featureId: String) {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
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

internal fun BytecodePatchContext.ensureBrowserLiteHook() {
    for (clsName in listOf(BROWSER_LITE_ACTIVITY, BROWSER_LITE_SHEET_ACTIVITY)) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val alreadyHooked = onCreate.implementation!!.instructions.any {
            it.toString().contains("FacebookHooks;->interceptBrowserLite")
        }
        if (alreadyHooked) continue
        onCreate.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->interceptBrowserLite(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :zaxor_fb_allow_iab
                return-void
                :zaxor_fb_allow_iab
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureFacebookTelemetryHook() {
    val cls = mutableClassDefByOrNull(ANALYTICS_LOGGER_CLASS) ?: return
    for (m in cls.methods) {
        if ((m.name == "logRawEvent" || m.name == "logSessionEvent") &&
            m.returnType == "V" &&
            m.implementation != null
        ) {
            val alreadyHooked = m.implementation!!.instructions.any {
                it.toString().contains("FacebookHooks;->shouldSuppressTelemetry")
            }
            if (alreadyHooked) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                    move-result v0
                    if-eqz v0, :zaxor_fb_allow_log
                    return-void
                    :zaxor_fb_allow_log
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureFacebookScreenshotShieldHook() {
    val cls = mutableClassDefByOrNull("Lcom/facebook/fbreact/marketplace/FBMarketplaceScreenshotDetectorModule;") ?: return
    for (m in cls.methods) {
        if ((m.name == "startObserving" || m.name == "addListener") && m.returnType == "V" && m.implementation != null) {
            if (m.implementation!!.instructions.any { it.toString().contains("FacebookHooks;->shouldBlockScreenshotDetector") }) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBlockScreenshotDetector()Z
                    move-result v0
                    if-eqz v0, :zaxor_fb_allow_ss
                    return-void
                    :zaxor_fb_allow_ss
                    nop
                """.trimIndent(),
            )
        }
    }
}
