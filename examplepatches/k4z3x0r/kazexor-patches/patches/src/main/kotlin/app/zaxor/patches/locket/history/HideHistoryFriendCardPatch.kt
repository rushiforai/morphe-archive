/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/HideHistoryFriendCardPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hide History friend-suggestion cards & nagging tooltips

package app.zaxor.patches.locket.history

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Hides "Add Friends" suggestion cards injected into the History feed and marks QR discovery and
 * add-by-username tips as already dismissed for a clean, distraction-free History stream.
 */
@Suppress("unused")
val hideHistoryFriendCardPatch = patch(
    name = "Hide History friend suggestions",
    description = "Removes injected friend-suggestion cards from the History feed and dismisses nagging QR & username discovery tooltips. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIDE_HISTORY_FRIEND_CARD)

        queueBundleMutations(
            "Hide History friend suggestions",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidHistoryFriendCardEnabled",
                configKey = "android_history_friend_card_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUsernameTipEnabled",
                configKey = "android_history_friend_card_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "getDismissedHomeQrCodeDiscoveryTooltip",
                configKey = "android_history_friend_card_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "getDismissedProfileQrCodeDiscoveryTooltip",
                configKey = "android_history_friend_card_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "getDismissedAddByUsernameTip",
                configKey = "android_history_friend_card_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
