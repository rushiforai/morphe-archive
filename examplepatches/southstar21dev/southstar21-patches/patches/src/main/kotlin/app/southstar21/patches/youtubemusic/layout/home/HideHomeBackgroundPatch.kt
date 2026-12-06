package app.southstar21.patches.youtubemusic.layout.home

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.markYouTubeMusicPatchIncluded
import app.southstar21.patches.youtubemusic.misc.extension.requireGmsCoreSupport
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/home/HomeBackgroundPatch;"

@Suppress("unused")
val youTubeMusicHideHomeBackgroundPatch = bytecodePatch(
    name = "Hide Home background",
    description = "Removes the colored picture behind the top of Home, so it's plain black like the rest of " +
        "the app. It can be switched off again in the southstar21 Patches menu in the top bar. " +
        "Requires Morphe Patches with GmsCore support, applied together in Expert mode.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        // The extension hides it itself, from the shared hook; this only switches it on.
        markYouTubeMusicPatchIncluded(EXTENSION_CLASS)
    }

    // Stops the build without Morphe Patches' GmsCore support (see requireGmsCoreSupport).
    finalize {
        requireGmsCoreSupport()
    }
}
