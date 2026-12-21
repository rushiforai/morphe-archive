package app.southstar21.patches.youtubemusic.layout.askmusic

import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicPatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.util.markExtensionIncluded

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/askmusic/HideAskMusicPatch;"

@Suppress("unused")
val youTubeMusicHideAskMusicButtonPatch = youTubeMusicPatch(
    name = "Hide Ask Music button",
    description = "Removes the Ask Music AI assistant button (the sparkle) from the top bar, the full player, " +
        "the mini player, the video's fullscreen controls and the search bar, with its banner. It can be " +
        "switched off again in the southstar21 Patches menu in the top bar.",
    default = false,
) {
    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        // The extension hides the buttons itself, from the shared hook; this only switches it on.
        markExtensionIncluded(EXTENSION_CLASS)
    }
}
