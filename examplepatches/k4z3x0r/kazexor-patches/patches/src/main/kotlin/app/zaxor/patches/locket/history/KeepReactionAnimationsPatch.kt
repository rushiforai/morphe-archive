// patches/src/main/kotlin/app/zaxor/patches/locket/history/KeepReactionAnimationsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Keep reaction emoji rain visible when Android animations are off
// Inspired by toidicakhia/morphe-app-patches@34a226fd (GPL-3.0).

package app.zaxor.patches.locket.history

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

@Suppress("unused")
val keepReactionAnimationsPatch = patch(
    name = "Keep reaction animations",
    description = "Keeps the emoji rain visible after sending or receiving a reaction even when Android system animations are turned off (e.g. Remove animations). [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_REACTION_ANIMATIONS)

        queueBundleMutations(
            "Keep reaction animations",
            HermesMutation.KeepReactionAnimations,
        )
    }
}
