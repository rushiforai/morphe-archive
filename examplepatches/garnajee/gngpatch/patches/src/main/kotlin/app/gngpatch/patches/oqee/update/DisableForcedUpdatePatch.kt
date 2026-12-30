package app.gngpatch.patches.oqee.update

import app.gngpatch.patches.oqee.shared.Constants.COMPATIBILITY_OQEE
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * On startup, the app compares its version code with the minimum sent by the backend.
 * If it is older, it opens a screen that can only be left by updating.
 */
@Suppress("unused")
val disableForcedUpdatePatch = patch(
    name = "Disable forced update",
    description = "Keeps the app usable when a newer version is required. Not selected by default.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_OQEE)

    execute {
        // The app reads a missing minimum as 0, so its own version is always recent enough.
        AppVersionGetMinVersionCodeFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return-object p0
            """,
        )
    }
}
