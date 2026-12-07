// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/HideHistoryFriendCardPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hide History friend-suggestion cards & nagging tooltips
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (History friend card & discovery tooltip Remote Config guard concept)

package io.github.ryuuseiakira.locket.patches.locket.history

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
 * Attachment: `androidHistoryFriendCardEnabled`, `androidUsernameTipEnabled`,
 * `getDismissedHomeQrCodeDiscoveryTooltip`, `getDismissedProfileQrCodeDiscoveryTooltip`, and
 * `getDismissedAddByUsernameTip` inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Hides "Add Friends" suggestion cards injected into the History feed and marks QR
 * discovery and add-by-username tips as already dismissed behind `RNFBConfigModule` flag
 * `"android_history_friend_card_enabled"`.
 * Constraint: Restart-toggleable in Locket Patches Settings (default OFF).
 */
@Suppress("unused")
val hideHistoryFriendCardPatch = patch(
    name = "Hide History friend suggestions",
    description = "Removes injected friend-suggestion cards from the History feed and dismisses nagging QR & username discovery tooltips. [Toggle in Settings: Restart, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_APPEARANCE)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
