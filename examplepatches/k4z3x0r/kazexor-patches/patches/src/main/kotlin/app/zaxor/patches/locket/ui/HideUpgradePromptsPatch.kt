/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/HideUpgradePromptsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Hide upgrade and invite prompts patch

package app.zaxor.patches.locket.ui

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

@Suppress("unused")
val hideUpgradePromptsPatch = patch(
    name = "Hide upgrade and invite prompts",
    description = "Hides Gold subscription banners, feature discovery popups, settings upsells, and rewarded referral prompts. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIDE_UPSELLS)

        queueBundleMutations(
            "Hide upgrade and invite prompts",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidSubscribeGoldButtonEnabled",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "getFeatureDiscoveryPopupConfig",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
                requiredStrings = listOf("feature_discovery_popup_config"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "settingsUpsellFeatures",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_NEW_OBJECT,
                requiredStrings = listOf("android_upsell_features"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "rewardedReferralsConfig",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
                requiredStrings = listOf("rewarded_referrals_popup_config"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "linkReferralsEnabled",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                requiredStrings = listOf("rewardedReferralsConfig", "gold"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isEligibleForRewardedReferralsPopup",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                requiredStrings = listOf("linkReferralsEnabled", "isPaidGoldSubscriber"),
            ),
        )
    }
}
