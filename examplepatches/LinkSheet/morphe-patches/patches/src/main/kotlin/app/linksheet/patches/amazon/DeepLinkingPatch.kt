package app.linksheet.patches.amazon

import app.linksheet.patches.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val deepLinkingPatch = patch(
    "Always allow deep-linking",
    "Open Amazon links, even if the app is not set to handle Amazon links.",
    true
) {
    compatibleWith(Constants.AMAZON)

    execute {
        DeepLinkingFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
