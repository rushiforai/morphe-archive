/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/soundcloud/shared/SoundCloudHookEngine.kt

package app.zaxor.patches.soundcloud.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.APP_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureSoundCloudAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markSoundCloudFeatureApplied(featureId: String) {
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

internal fun BytecodePatchContext.ensureSoundCloudAdActivityHook() {
    for (clsName in listOf(
        "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;",
        "Lcom/amazon/device/ads/DTBInterstitialActivity;",
        "Lcom/facebook/ads/AudienceNetworkActivity;",
        "Lcom/google/android/gms/ads/AdActivity;",
        "Lcom/vungle/ads/internal/ui/VungleActivity;",
        "Lcom/vungle/ads/internal/embeddedbrowser/EmbeddedBrowserActivity;",
    )) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->interceptAdActivity") }) continue
        onCreate.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->interceptAdActivity(Landroid/app/Activity;)Z
                move-result v0
                if-eqz v0, :zaxor_sc_allow_ad
                return-void
                :zaxor_sc_allow_ad
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureSoundCloudUpsellBannerHook() {
    val cls = mutableClassDefByOrNull("Lcom/soundcloud/android/ads/display/ui/banner/base/SmallUpsellBanner;") ?: return
    val m = cls.methods.firstOrNull {
        it.name == "setOnUpsellClickListener" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (m.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->shouldHideUpsellBanner") }) return
    m.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->shouldHideUpsellBanner()Z
            move-result v0
            if-eqz v0, :zaxor_sc_allow_upsell
            return-void
            :zaxor_sc_allow_upsell
            nop
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureSoundCloudSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            if (m.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->shouldSuppressTelemetry") }) continue
            val lbl = "zaxor_sc_allow_" + m.name.hashCode().and(0xFFFF)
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
