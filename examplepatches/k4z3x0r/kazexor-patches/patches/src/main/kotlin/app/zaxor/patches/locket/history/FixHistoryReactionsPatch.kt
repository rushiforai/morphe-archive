// patches/src/main/kotlin/app/zaxor/patches/locket/history/FixHistoryReactionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Fix reactions in History patch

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
val fixHistoryReactionsPatch = patch(
    name = "Fix reactions in History",
    description = "Includes from_memory: true in History reaction requests so reactions register on the server. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FIX_HISTORY_REACTIONS)

        queueBundleMutations(
            "Fix reactions in History",
            HermesMutation.FixHistoryReactionPayload(),
        )
    }
}
