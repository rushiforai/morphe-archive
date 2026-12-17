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
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.shared.isParamIntactBefore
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
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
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

internal fun BytecodePatchContext.ensureWarp1111UpsellDeclutterHook() {
    val upsellActivities = listOf(
        "Lcom/cloudflare/app/presentation/settings/WarpUnlimitedInterstitialActivity;",
        "Lcom/cloudflare/app/presentation/warp/invite/WarpInviteActivity;",
    )
    for ((idx, clsName) in upsellActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptUpsellActivity",
            "zaxor_wp_allow_upsell_$idx",
            "onUpsellActivityCreated",
        )
    }
}

internal fun BytecodePatchContext.ensureWarp1111MainControlGuardHook() {
    val cls = mutableClassDefByOrNull("Lcom/cloudflare/app/presentation/main/maincontrol/MainControlFragment;") ?: return
    val onViewCreated = cls.methods.firstOrNull {
        it.name == "onViewCreated" && it.returnType == "V" &&
            it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == "Landroid/view/View;" &&
            it.parameterTypes[1].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    } ?: return
    val insns = onViewCreated.implementation!!.instructions
    if (insns.any { it.toString().contains("Warp1111Hooks;->onMainControlViewCreated") }) return
    val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    val targetIdx = if (retIdx >= 0 && onViewCreated.isParamIntactBefore(1, retIdx)) retIdx else 0
    onViewCreated.addInstructions(
        targetIdx,
        """
            invoke-static/range {p1 .. p1}, $HOOKS_CLASS->onMainControlViewCreated(Landroid/view/View;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureWarp1111TelemetryHook() {
    val targets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen", "setUserProperty"),
        "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;" to setOf("recordException", "log"),
    )
    var hookIndex = 0
    for ((clsName, methodNames) in targets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name in methodNames && m.returnType == "V" && m.implementation != null) {
                hookIndex++
                m.injectSafeVoidGuardAtEntry(
                    HOOKS_CLASS,
                    "shouldSuppressTelemetry",
                    "zaxor_wp_allow_tel_$hookIndex",
                )
            }
        }
    }
}
