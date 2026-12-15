/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/waze/shared/WazeHookEngine.kt

package app.zaxor.patches.waze.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.waze.shared.WazeConstants.APP_CLASS
import app.zaxor.patches.waze.shared.WazeConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureWazeAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("WazeHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markWazeFeatureApplied(featureId: String) {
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

internal fun BytecodePatchContext.ensureWazeBrowserHook() {
    for (clsName in listOf("Lcom/waze/InternalWebBrowser;")) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.implementation!!.instructions.any { it.toString().contains("WazeHooks;->interceptInAppBrowser") }) continue
        onCreate.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->interceptInAppBrowser(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :zaxor_wz_allow_iab
                return-void
                :zaxor_wz_allow_iab
                nop
            """.trimIndent(),
        )
    }
}
internal fun BytecodePatchContext.ensureWazeTelemetryHook() {
    for ((clsName, methodName, _) in listOf(Triple("Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger;", "shouldSendLog", "(J)Z"))) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val m = cls.methods.firstOrNull {
            it.name == methodName && it.returnType == "Z" && it.implementation != null
        } ?: continue
        if (m.implementation!!.instructions.any { it.toString().contains("WazeHooks;->shouldSuppressTelemetry") }) continue
        m.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                move-result v0
                if-eqz v0, :zaxor_wz_allow_tel
                const/4 v0, 0x0
                return v0
                :zaxor_wz_allow_tel
                nop
            """.trimIndent(),
        )
    }
}
