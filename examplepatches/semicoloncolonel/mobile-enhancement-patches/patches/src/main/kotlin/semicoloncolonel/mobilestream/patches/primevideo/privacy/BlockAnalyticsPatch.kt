package semicoloncolonel.mobilestream.patches.primevideo.privacy

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.primevideo.misc.renameSharedPermissionsPatch
import semicoloncolonel.mobilestream.patches.primevideo.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.privacy.analyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.blockMinervaMetrics
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers

@Suppress("unused")
val blockAnalyticsPatch = bytecodePatch(
    name = "Block Prime Video analytics & tracking",
    description = "Stops the app's analytics, ad measurement, and marketing services.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    // A re-signed Prime Video that keeps Amazon's permission names blocks
    // installing other Amazon apps, so every Prime Video patch renames them.
    dependsOn(renameSharedPermissionsPatch)

    dependsOn(analyticsKillSwitchesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Amazon's Minerva metrics (hook by ajstrick81, see MinervaMetrics.kt).
        blockMinervaMetrics()
        blockTrackers()
    }
}
