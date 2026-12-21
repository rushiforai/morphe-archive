package app.southstar21.patches.youtubemusic.layout.home

import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicPatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.misc.litho.youTubeMusicComponentFilterPatch
import app.southstar21.util.markExtensionIncluded

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/youtubemusic/home/HomeShelvesPatch;"

@Suppress("unused")
val youTubeMusicHomeShelvesPatch = youTubeMusicPatch(
    name = "Hide Home shelves",
    description = "Hides the Home shelves you pick by their title, like Forgotten favorites or Music videos " +
        "for you, the speed dial if you like, and Premium's smart downloads prompts. Only Home is touched, and " +
        "the titles are in the app's language, so changing the language lists them again. Pick them in the " +
        "southstar21 Patches menu in the top bar.",
    default = false,
) {
    dependsOn(youTubeMusicSharedExtensionPatch, youTubeMusicComponentFilterPatch)

    execute {
        // Shelves go through the component filter (see youTubeMusicComponentFilterPatch).
        markExtensionIncluded(EXTENSION_CLASS)
    }
}
