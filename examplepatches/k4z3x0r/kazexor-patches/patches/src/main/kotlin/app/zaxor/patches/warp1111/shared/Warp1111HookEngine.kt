/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/warp1111/shared/Warp1111HookEngine.kt

package app.zaxor.patches.warp1111.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.warp1111.shared.Warp1111Constants.APP_CLASS
import app.zaxor.patches.warp1111.shared.Warp1111Constants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureWarp1111AppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("Warp1111Hooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markWarp1111FeatureApplied(featureId: String) {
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

internal fun BytecodePatchContext.ensureWarp1111SplashHook() {
    val cls = mutableClassDefByOrNull("Lcom/cloudflare/app/presentation/main/SplashActivity;") ?: return
    val onCreate = cls.methods.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("Warp1111Hooks;->onSplashCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onSplashCreate(Landroid/app/Activity;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureWarp1111TelemetryHook() {
    val faCls = mutableClassDefByOrNull("Lcom/google/firebase/analytics/FirebaseAnalytics;")
    faCls?.methods?.forEach { m ->
        if (m.name == "setCurrentScreen" && m.returnType == "V" && m.implementation != null) {
            if (m.implementation!!.instructions.none { it.toString().contains("Warp1111Hooks;->shouldSuppressTelemetry") }) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                        move-result v0
                        if-eqz v0, :zaxor_wp_allow_fa
                        return-void
                        :zaxor_wp_allow_fa
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureWarp1111SslPinningHook() {
    val pinnerCls = mutableClassDefByOrNull("Lokhttp3/CertificatePinner;") ?: return
    for (m in pinnerCls.methods) {
        if ((m.name == "check" || m.name == "check\$okhttp") &&
            m.returnType == "V" &&
            m.implementation != null
        ) {
            if (m.implementation!!.instructions.any { it.toString().contains("Warp1111Hooks;->shouldBypassSslPinning") }) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBypassSslPinning()Z
                    move-result v0
                    if-eqz v0, :zaxor_wp_allow_pin
                    return-void
                    :zaxor_wp_allow_pin
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWarp1111UnlimitedUiHook() {
    val accCls = mutableClassDefByOrNull("Lcom/cloudflare/app/data/warpapi/AccountData;") ?: return
    for (m in accCls.methods) {
        if ((m.name == "<init>" || m.name == "copy") &&
            m.parameterTypes.size >= 2 &&
            m.parameterTypes[1].toString() == "Lcom/cloudflare/app/data/warpapi/WarpPlusState;" &&
            m.implementation != null
        ) {
            if (m.implementation!!.instructions.any { it.toString().contains("Warp1111Hooks;->shouldUseUnlimitedUi") }) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldUseUnlimitedUi()Z
                    move-result v0
                    if-eqz v0, :zaxor_wp_keep_state
                    sget-object p2, Lcom/cloudflare/app/data/warpapi/WarpPlusState;->UNLIMITED:Lcom/cloudflare/app/data/warpapi/WarpPlusState;
                    :zaxor_wp_keep_state
                    nop
                """.trimIndent(),
            )
        }
    }
}
