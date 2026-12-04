// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/gold/LocketGoldRingPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Gold avatar ring & self-only heart badge patch

package io.github.ryuuseiakira.locket.patches.locket.gold

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_GOLD_APPEARANCE
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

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

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
