// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/HideUiClutterPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated UI clutter, upsell, Rollcall & History friend-card hiding patch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: Hermes HBC v96 Remote Config getters for Gold upsells/referrals, Settings
 * `BannerGroup` (`hideInviteFriends`), Rollcall home & profile promotional banners, and History
 * friend-suggestion cards & discovery tooltips.
 * Mechanism: Consolidates `HIDE_UPSELLS`, `HIDE_ROLLCALL_BANNERS`, and `HIDE_HISTORY_FRIEND_CARD`
 * into a single Morphe patch with independent patch-time boolean options while keeping all three
 * `PatchFeatureId`s independently toggleable in Akira Patches Settings.
 * Constraint: Restart required after toggling in Akira Patches Settings.
 */
@Suppress("unused")
val hideUiClutterPatch = patch(
    name = "Hide UI clutter & prompts",
    description = "Hides Gold subscription/referral upsells, Rollcall promotional banners on Home & Profile, and History friend-suggestion cards & discovery tooltips (all 3 remain independently toggleable in Settings). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val hideUpgradePrompts by booleanOption(
        key = "hideUpgradePrompts",
        default = true,
        title = "Hide upgrade & invite prompts",
        description = "Hides Gold subscription banners, feature discovery popups, settings upsells, and rewarded referral prompts.",
        required = false,
    )

    val hideRollcallBanners by booleanOption(
        key = "hideRollcallBanners",
        default = true,
        title = "Hide Rollcall promotional banners",
        description = "Hides intrusive Rollcall promotional banners on the Home camera and Profile screens without breaking friends' Rollcall posts.",
        required = false,
    )

    val hideHistoryFriendCard by booleanOption(
        key = "hideHistoryFriendCard",
        default = true,
        title = "Hide History friend-suggestion cards & tooltips",
        description = "Removes injected friend-suggestion cards from the History feed and dismisses nagging QR & username discovery tooltips.",
        required = false,
    )

    execute {
        val mutations = mutableListOf<HermesMutation>()

        if (hideUpgradePrompts ?: true) {
            markFeatureAppliedInMainApplication(PatchFeatureId.HIDE_UPSELLS)
            mutations.addAll(
                listOf(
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
                    HermesMutation.HideSettingsInviteBanner(
                        configKey = "android_subscribe_gold_button_enabled",
                    ),
                ),
            )
        }

        if (hideRollcallBanners ?: true) {
            markFeatureAppliedInMainApplication(PatchFeatureId.HIDE_ROLLCALL_BANNERS)
            mutations.addAll(
                listOf(
                    HermesMutation.GuardWithRNFBConfig(
                        functionName = "androidRollcallBannerHomeEnabledNow",
                        configKey = "android_rollcall_banner_config",
                        stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                    ),
                    HermesMutation.GuardWithRNFBConfig(
                        functionName = "androidRollcallBannerProfileEnabledNow",
                        configKey = "android_rollcall_banner_config",
                        stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                    ),
                ),
            )
        }

        if (hideHistoryFriendCard ?: true) {
            markFeatureAppliedInMainApplication(PatchFeatureId.HIDE_HISTORY_FRIEND_CARD)
            mutations.addAll(
                listOf(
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
                ),
            )
        }

        if (mutations.isNotEmpty()) {
            queueBundleMutations("Hide UI clutter & prompts", *mutations.toTypedArray())
        }
    }
}
