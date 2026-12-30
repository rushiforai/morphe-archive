package app.southstar21.patches.youtubemusic.layout.logo

import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicPatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.util.markExtensionIncluded

/** All in the extension: the logo is an image in Home's top bar, which the menu's button already looks after. */
@Suppress("unused")
val youTubeMusicCustomLogoPatch = youTubeMusicPatch(
    name = "Custom logo",
    description = "Changes the logo at the top of Home: another color, name or size, without the name, or hidden. " +
        "Set it up in the southstar21 Patches menu, which a long press on the logo's spot still opens.",
    default = false,
) {
    dependsOn(youTubeMusicSharedExtensionPatch)

    execute {
        markExtensionIncluded("Lapp/southstar21/extension/youtubemusic/logo/CustomLogoPatch;")
    }
}
