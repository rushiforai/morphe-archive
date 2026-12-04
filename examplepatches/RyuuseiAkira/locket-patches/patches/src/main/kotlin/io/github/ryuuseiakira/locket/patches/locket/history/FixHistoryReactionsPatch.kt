// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/FixHistoryReactionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Fix reactions in History patch

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

@Suppress("unused")
val fixHistoryReactionsPatch = patch(
    name = "Fix reactions in History",
    description = "Includes from_memory: true in History reaction requests so reactions register on the server. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FIX_HISTORY_REACTIONS)

        queueBundleMutations(
            "Fix reactions in History",
            HermesMutation.FixHistoryReactionPayload(),
        )
    }
}
