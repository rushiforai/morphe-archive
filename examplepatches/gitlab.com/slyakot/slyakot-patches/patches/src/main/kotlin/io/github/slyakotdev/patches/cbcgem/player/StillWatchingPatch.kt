package io.github.slyakotdev.patches.cbcgem.player

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.prepend

@Suppress("unused")
val removeStillWatchingPatch = patch(
    name = "Remove \"Are you still watching?\"",
    description = "Lets CBC Gem keep playing the next episode without stopping to ask if you are still " +
        "watching. The Autoplay switch in the settings still works.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch)

    execute {
        // One year instead of two hours. The app adds this to a timestamp, so not Long.MAX_VALUE.
        methodFrom("GetAutochainingInactivityTimeoutInteractor.kt", "the still-watching timeout") {
            returnType == "J"
        }.prepend(
            """
                const-wide v0, 0x757b12c00L
                return-wide v0
            """,
        )
    }
}
