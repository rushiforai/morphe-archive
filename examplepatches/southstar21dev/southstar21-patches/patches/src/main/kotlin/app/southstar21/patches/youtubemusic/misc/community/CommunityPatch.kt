package app.southstar21.patches.youtubemusic.misc.community

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtubemusic.misc.extension.youTubeMusicSharedExtensionPatch
import app.southstar21.patches.youtubemusic.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.themeLinksPatch

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/shared/community/CommunityPatch;"

@Suppress("unused")
val youTubeMusicCommunityPatch = bytecodePatch(
    name = "Community",
    description = "Beta. Adds Community to the southstar21 Patches menu: Liquid Glass bar themes shared by other people, " +
        "and bug reports and suggestions without a GitHub account. " +
        "It talks to the southstar21 Patches server, but only after you open one of them and agree. " +
        "Your YouTube Music account is never used. The themes need the Liquid Glass navigation bar patch. " +
        "Privacy policy: " +
        "github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(youTubeMusicSharedExtensionPatch, themeLinksPatch("southstar21-youtubemusic"))

    execute {
        markExtensionIncluded(EXTENSION_CLASS)
    }
}
