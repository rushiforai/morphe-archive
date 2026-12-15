/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/booking/shared/BookingHookEngine.kt

package app.zaxor.patches.booking.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.booking.shared.BookingConstants.APP_CLASS
import app.zaxor.patches.booking.shared.BookingConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureBookingAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("BookingHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markBookingFeatureApplied(featureId: String) {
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

internal fun BytecodePatchContext.ensureBookingTelemetryHook() {
    val trackerCls = mutableClassDefByOrNull("Lcom/booking/appsflyerservices/consent/AppsFlyerMarketingConsentTracker;")
    trackerCls?.methods?.firstOrNull {
        it.name == "setConsent" && it.returnType == "V" && it.parameterTypes.size == 1 && it.implementation != null
    }?.let { m ->
        if (m.implementation!!.instructions.none { it.toString().contains("BookingHooks;->shouldSuppressTelemetry") }) {
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                    move-result v0
                    if-eqz v0, :zaxor_bk_allow_consent
                    const/4 p1, 0x0
                    :zaxor_bk_allow_consent
                    nop
                """.trimIndent(),
            )
        }
    }
    val helperCls = mutableClassDefByOrNull("Lcom/booking/appsflyerservices/consent/AppsFlyerConsentHelper;")
    helperCls?.methods?.firstOrNull {
        it.name == "setDMAConsentOnAppsFlyer" && it.returnType == "V" && it.implementation != null
    }?.let { m ->
        if (m.implementation!!.instructions.none { it.toString().contains("BookingHooks;->shouldSuppressTelemetry") }) {
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                    move-result v0
                    if-eqz v0, :zaxor_bk_allow_dma
                    return-void
                    :zaxor_bk_allow_dma
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureBookingScreenshotShieldHook() {
    val cls = mutableClassDefByOrNull("Lcom/booking/debug/screenshot/ScreenshotDetector;") ?: return
    val start = cls.methods.firstOrNull {
        it.name == "start" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
    } ?: return
    if (start.implementation!!.instructions.any { it.toString().contains("BookingHooks;->shouldBlockScreenshotDetector") }) return
    start.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->shouldBlockScreenshotDetector()Z
            move-result v0
            if-eqz v0, :zaxor_bk_allow_ss
            return-void
            :zaxor_bk_allow_ss
            nop
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureBookingSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            if (m.implementation!!.instructions.any { it.toString().contains("BookingHooks;->shouldSuppressTelemetry") }) continue
            val lbl = "zaxor_bk_allow_" + m.name.hashCode().and(0xFFFF)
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
