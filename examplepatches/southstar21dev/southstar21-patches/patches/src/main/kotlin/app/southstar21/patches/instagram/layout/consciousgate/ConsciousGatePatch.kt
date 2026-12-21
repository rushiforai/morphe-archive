package app.southstar21.patches.instagram.layout.consciousgate

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.southstar21.util.markExtensionIncluded

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/instagram/consciousgate/ConsciousGatePatch;"

@Suppress("unused")
val consciousGatePatch = bytecodePatch(
    name = "Conscious gate",
    description = "Gives the home feed, Reels, Explore, stories and post feeds a daily time budget. In the last 15 seconds they frost " +
        "over and can only be scrolled, then a gate closes them until the next day. Messages, searching for people and " +
        "profiles keep working. " +
        "Off until you switch it on in the settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    // The extension finds the home feed by its class name and runs from the shared
    // main activity hook, so no other hooks are needed.
    dependsOn(sharedExtensionPatch)

    execute {
        markExtensionIncluded(EXTENSION_CLASS)
    }
}
