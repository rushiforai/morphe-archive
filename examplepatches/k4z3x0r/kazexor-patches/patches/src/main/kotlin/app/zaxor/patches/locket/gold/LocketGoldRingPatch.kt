// patches/src/main/kotlin/app/zaxor/patches/locket/gold/LocketGoldRingPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Gold avatar ring & self-only heart badge patch

package app.zaxor.patches.locket.gold

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Displays Locket's client-side Gold `#FFB800` avatar ring and self-only Gold heart badge
 * (`ic_gold_heart`) locally on the device, with independent toggles in Locket Patches settings.
 */
@Suppress("unused")
val locketGoldRingPatch = patch(
    name = "Locket Gold ring & badge",
    description = "Shows the client-side Locket Gold avatar ring and self-only Gold heart badge locally. [Toggle in Settings: Restart (badge defaults OFF)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.GOLD_RING)
        markFeatureAppliedInMainApplication(PatchFeatureId.GOLD_BADGE)

        queueBundleMutations(
            "Locket Gold ring & badge",
            HermesMutation.ForceGoldAvatarRing(
                configKey = "withBorderInGold",
            ),
            HermesMutation.ForceSelfGoldBadge(
                configKey = "gold_badge_enabled",
            ),
        )
    }
}
