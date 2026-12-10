/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/updates/BypassForcedUpdatesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Bypass forced updates patch

package app.zaxor.patches.locket.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardVoidEarly
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

private val appUpdateStartUpdateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/AppUpdateModule;",
    name = "startUpdate",
    parameters = listOf("I"),
    returnType = "V",
)

@Suppress("unused")
val bypassForcedUpdatesPatch = patch(
    name = "Bypass forced updates",
    description = "Prevents forced update dialogs, Google Play in-app update flows, and automatic review prompts. [Toggle in Settings: Live (native Play update flow)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BYPASS_UPDATES)

        queueBundleMutations(
            "Bypass forced updates",
            HermesMutation.GeneratorEarlyReturn(
                functionName = "?anon_0_",
                requiredStrings = listOf(
                    "forceUpgradeVersionPattern",
                    "recommendUpgradeVersionPattern",
                ),
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
            ),
            HermesMutation.GeneratorEarlyReturn(
                functionName = "?anon_0_",
                requiredStrings = listOf(
                    "currentUser",
                    "getNumSentLockets",
                ),
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GeneratorEarlyReturn(
                functionName = "?anon_0_",
                requiredStrings = listOf(
                    "logPromptedForStoreReview",
                    "requestReview",
                ),
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
            ),
        )

        appUpdateStartUpdateFingerprint.method.guardVoidEarly(PatchFeatureId.BYPASS_UPDATES)
    }
}
