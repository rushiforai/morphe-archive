/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/GhostModePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor LocketPolicyKernel ghost mode

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel.bindHermesPolicy
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardVoidEarly
import app.zaxor.patches.locket.shared.hermes.HermesMutation

private val nativeViewedMomentFingerprint = Fingerprint(
    parameters = listOf("[Ljava/lang/String;"),
    returnType = "V",
    strings = listOf("viewed_moment"),
)

internal val ghostModePatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        bindHermesPolicy(
            featureId = PatchFeatureId.GHOST_MODE,
            label = "Stealth moment viewing mode",
            HermesMutation.GhostMomentManualView(
                configKey = "android_mark_moment_as_viewed",
            ),
        )

        // Native 2.2.3+ Ghost Mode guard suppressing viewed_moment reporting.
        nativeViewedMomentFingerprint.methodOrNull?.let { viewedMethod ->
            mutableClassDefBy(viewedMethod.definingClass).methods
                .firstOrNull { it.name == viewedMethod.name && it.parameterTypes == viewedMethod.parameterTypes }
                ?.guardVoidEarly(PatchFeatureId.GHOST_MODE)
        }
    }
}
