/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/amazonmusic/shared/AmazonMusicHookEngine.kt
// Kotlin / Morphe Patcher / Version-agnostic, VerifyError-safe hooks for Amazon Music (com.amazon.mp3)

package app.zaxor.patches.amazonmusic.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.amazonmusic.shared.AmazonMusicConstants.HOOKS_CLASS
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry

private fun BytecodePatchContext.resolveAmazonMusicAppClassType(): String? {
    // 1. Check common Amazon Music Application class names first
    val knownCandidates = listOf(
        "Lcom/amazon/mp3/client/application/AmazonMusicApplication;",
        "Lcom/amazon/mp3/application/AmazonMusicApplication;",
        "Lcom/amazon/mp3/client/AmazonMusicApplication;",
        "Lcom/amazon/mp3/AmazonMusicApplication;",
    )
    for (cand in knownCandidates) {
        if (mutableClassDefByOrNull(cand) != null) return cand
    }
    // 2. Fallback: find any concrete Application subclass under com/amazon/mp3/
    val appSuperTypes = setOf(
        "Landroid/app/Application;",
        "Landroidx/multidex/MultiDexApplication;",
    )
    var found: String? = null
    classDefForEach { cls ->
        if (found == null && cls.type.startsWith("Lcom/amazon/mp3/") && cls.superclass in appSuperTypes) {
            found = cls.type
        }
    }
    return found
}

internal fun BytecodePatchContext.ensureAmazonMusicAppCreateHook() {
    val appType = resolveAmazonMusicAppClassType() ?: return
    val appCls = mutableClassDefByOrNull(appType) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("AmazonMusicHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markAmazonMusicFeatureApplied(featureId: String) {
    val appType = resolveAmazonMusicAppClassType() ?: return
    injectSafeFeatureMarker(appType, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureAmazonMusicAdAndTelemetryHooks() {
    for (clsName in listOf(
        "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;",
        "Lcom/amazon/device/ads/DTBInterstitialActivity;",
        "Lcom/facebook/ads/AudienceNetworkActivity;",
        "Lcom/google/android/gms/ads/AdActivity;",
    )) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val lbl = "zaxor_am_allow_ad_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptAdActivity",
            lbl,
            "interceptAdActivityFallback",
        )
    }

    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            val lbl = "zaxor_am_allow_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", lbl)
        }
    }
}
