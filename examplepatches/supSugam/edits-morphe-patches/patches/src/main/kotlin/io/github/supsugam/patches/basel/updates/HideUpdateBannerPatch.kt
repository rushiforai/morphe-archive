package io.github.supsugam.patches.basel.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.supsugam.patches.shared.Constants

@Suppress("unused")
val hideUpdateBannerPatch = patch(
    name = "Hide update banner",
    description = "Hides the out-of-date app build update banner on the Projects screen.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_BASEL)

    execute {
        ShouldShowUpdateBuildBannerFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
        )
    }
}
