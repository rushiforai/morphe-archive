package app.larptok.patches.custom

import app.larptok.patches.hub.larptokHubPatch
import app.larptok.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.larptok.patches.shared.larptokCorePatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val customizationPatch = bytecodePatch(
    name = "Customization",
    description = "Effects over the whole app, feed buttons in your own order, fonts, app icons, " +
        "profile animations and backgrounds. Set it up in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch, larptokCorePatch, iconResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        hookRailOrder()
        hookFonts()
        hookProfileFx()
    }
}
