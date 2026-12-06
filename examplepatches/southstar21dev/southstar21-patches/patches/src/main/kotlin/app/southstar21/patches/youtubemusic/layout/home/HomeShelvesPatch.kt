package app.southstar21.patches.youtubemusic.layout.home

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.markYouTubeMusicPatchIncluded
import app.southstar21.patches.youtubemusic.misc.extension.requireGmsCoreSupport
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.misc.litho.youTubeMusicComponentFilterPatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/home/HomeShelvesPatch;"

@Suppress("unused")
val youTubeMusicHomeShelvesPatch = bytecodePatch(
    name = "Hide Home shelves",
    description = "Hides the Home shelves you pick by their title, like Forgotten favorites or Music videos " +
        "for you, the speed dial if you like, and Premium's smart downloads prompts. Pick them in the southstar21 " +
        "Patches menu in the top bar. " +
        "Requires Morphe Patches with GmsCore support, applied together in Expert mode.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(youTubeMusicSharedExtensionPatch, youTubeMusicComponentFilterPatch)

    execute {
        // Shelves go through the component filter (see youTubeMusicComponentFilterPatch).
        markYouTubeMusicPatchIncluded(EXTENSION_CLASS)
    }

    // Stops the build without Morphe Patches' GmsCore support (see requireGmsCoreSupport).
    finalize {
        requireGmsCoreSupport()
    }
}
