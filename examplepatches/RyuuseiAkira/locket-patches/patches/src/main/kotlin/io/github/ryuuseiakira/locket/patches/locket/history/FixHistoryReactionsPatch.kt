// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/FixHistoryReactionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Fix reactions in History patch

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.patch.booleanOption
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
    description = "Includes from_memory: true in History reaction requests so reactions register on the server, and keeps emoji rain reaction animations visible even when Android system animations are disabled. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val keepReactionAnimations by booleanOption(
        key = "keepReactionAnimations",
        default = true,
        title = "Keep reaction animations",
        description = "Keeps emoji rain visible even when Android system animations are disabled.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FIX_HISTORY_REACTIONS)

        val mutations = mutableListOf<HermesMutation>(
            HermesMutation.FixHistoryReactionPayload(),
        )
        if (keepReactionAnimations ?: true) {
            mutations.add(HermesMutation.KeepReactionAnimations)
        }
        queueBundleMutations(
            "Fix reactions in History",
            *mutations.toTypedArray(),
        )
    }
}
