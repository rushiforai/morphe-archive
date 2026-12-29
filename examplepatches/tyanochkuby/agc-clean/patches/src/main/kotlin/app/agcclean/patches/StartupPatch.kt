package app.agcclean.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val frozenStartPatch = patch(
    name = "No frozen camera after a restart",
    description = "After an update or a restart of the phone, the camera could open frozen and ignore the shutter. This handles the error that caused it.",
    default = true,
) {
    compatibleWith(AGC)
    extendWith(EXTENSION)

    execute {
        // Google's method for keeping the camera in memory. An error in it ended the app's main thread, but not the app.
        method("Lmhz;", "C", "Landroid/content/Context;").addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_PACKAGE/KeepAlive;->start(Landroid/content/Context;)V
                return-void
            """,
        )
    }
}
