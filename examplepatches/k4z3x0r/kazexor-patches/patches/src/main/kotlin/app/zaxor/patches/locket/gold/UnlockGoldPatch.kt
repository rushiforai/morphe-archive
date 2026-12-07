// patches/src/main/kotlin/app/zaxor/patches/locket/gold/UnlockGoldPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlock Gold patch

package app.zaxor.patches.locket.gold

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Enables client-side Locket Gold gates by rewriting `androidGoldSubscriptionOverride` and
 * `GoldSubscriptionWatcher` behind the cached `RNFBConfigModule` runtime toggle.
 */
@Suppress("unused")
val unlockGoldPatch = patch(
    name = "Unlock Gold",
    description = "Unlocks client-side Locket Gold features and preserves custom Gold app icons, widget frames, and camera themes across launches. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_GOLD)

        queueBundleMutations(
            "Unlock Gold",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidGoldSubscriptionOverride",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "GoldSubscriptionWatcher",
                configKey = "android_gold_subscription_override",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
            ),
        )
    }
}
