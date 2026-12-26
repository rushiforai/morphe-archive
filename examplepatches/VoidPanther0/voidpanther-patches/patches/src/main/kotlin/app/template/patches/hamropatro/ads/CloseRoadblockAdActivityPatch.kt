package app.template.patches.hamropatro.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val closeRoadblockAdActivityPatch = patch(
    name = "Close roadblock ad activity",
    description = "Finishes the roadblock ad activity as soon as it starts. Content gated " +
        "behind a roadblock may stay locked, so verify the app after applying it.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        RoadblockAdOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Landroid/app/Activity;->finish()V
                return-void
            """,
        )
    }
}
