/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/UnsendDeletePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor LocketPolicyKernel unsend & delete

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel.bindHermesOptionPolicy
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation

internal val unsendDeletePatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val skipConfirmation by booleanOption(
        key = "skipConfirmation",
        default = false,
        title = "Skip confirmation prompts",
        description = "Unsend messages and delete moments immediately on tap without showing a confirmation dialog.",
        required = false,
    )

    execute {
        val skipConfirm = skipConfirmation ?: false
        bindHermesOptionPolicy(
            featureId = PatchFeatureId.UNSEND_DELETE,
            optionId = PatchOptionId.UNSEND_SKIP_CONFIRMATION,
            optionValue = skipConfirm.toString(),
            label = "Retract & delete sent items",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUnsendMessageEnabled",
                configKey = "android_unsend_message_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.UnlockUnsendAndDelete(
                configKey = "android_unsend_message_enabled",
                skipConfirmation = skipConfirm,
            ),
        )
    }
}
