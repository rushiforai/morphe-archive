package app.southstar21.patches.youtubemusic.layout.home

import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicPatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.util.markExtensionIncluded

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/home/HomeBackgroundPatch;"

@Suppress("unused")
val youTubeMusicHideHomeBackgroundPatch = youTubeMusicPatch(
    name = "Hide Home background",
    description = "Removes the colored picture behind the top of Home, so it's plain black like the rest of " +
        "the app. It can be switched off again in the southstar21 Patches menu in the top bar.",
    default = false,
) {
    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        // The extension hides it itself, from the shared hook; this only switches it on.
        markExtensionIncluded(EXTENSION_CLASS)
    }
}
