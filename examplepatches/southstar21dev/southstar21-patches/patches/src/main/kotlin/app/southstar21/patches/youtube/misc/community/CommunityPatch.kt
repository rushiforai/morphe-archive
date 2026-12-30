package app.southstar21.patches.youtube.misc.community

import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.youtube.layout.liquidglass.youTubeLiquidGlassNavBarPatch
import app.southstar21.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.themeLinksPatch

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/shared/community/CommunityPatch;"

@Suppress("unused")
val youTubeCommunityPatch = bytecodePatch(
    name = "Community",
    description = "Beta. Adds Community to the southstar21 Patches menu: Liquid Glass bar themes shared by other people, " +
        "and bug reports and suggestions without a GitHub account. " +
        "It talks to the southstar21 Patches server, but only after you open one of them and agree. " +
        "Your YouTube account is never used. It needs the Liquid Glass navigation bar patch and brings it in. " +
        "Privacy policy: " +
        "github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    // It lives in the menu that comes with the bar.
    dependsOn(youTubeLiquidGlassNavBarPatch, themeLinksPatch("southstar21-youtube"))

    execute {
        markExtensionIncluded(EXTENSION_CLASS)
    }
}
