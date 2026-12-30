package app.southstar21.patches.instagram.misc.community

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.layout.liquidglass.liquidGlassNavBarPatch
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.themeLinksPatch

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/shared/community/CommunityPatch;"

@Suppress("unused")
val communityPatch = bytecodePatch(
    name = "Community",
    description = "Beta. Adds Community, Liquid Glass bar themes shared by other people, and Bug reports, " +
        "to report a bug or suggest a feature from the app without a GitHub account. " +
        "It talks to the southstar21 Patches server, but only after you open one of them and agree. " +
        "Your Instagram account is never used. It needs the Liquid Glass navigation bar patch and brings it in. " +
        "Privacy policy: " +
        "github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    // The themes are glass bar builds, shown and tried with the glass bar's own garage.
    dependsOn(sharedExtensionPatch, liquidGlassNavBarPatch, themeLinksPatch("southstar21"))

    execute {
        markExtensionIncluded(EXTENSION_CLASS)
    }
}
