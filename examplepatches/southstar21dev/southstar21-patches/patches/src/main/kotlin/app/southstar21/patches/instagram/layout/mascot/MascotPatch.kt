package app.southstar21.patches.instagram.layout.mascot

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.misc.extension.markPatchIncluded
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/instagram/mascot/MascotPatch;"

@Suppress("unused")
val mascotPatch = bytecodePatch(
    name = "Mascot",
    description = "Beta. Adds a little drawn friend to the tab bar. It follows your finger, naps when you stop, " +
        "catches your likes and can be petted, thrown and tucked away. " +
        "Off until you switch it on in the settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    // The extension draws on top of the main activity and runs from the shared main activity
    // hook, reading everything it reacts to from the window, so no other hooks are needed.
    dependsOn(sharedExtensionPatch)

    execute {
        markPatchIncluded(EXTENSION_CLASS)
    }
}
