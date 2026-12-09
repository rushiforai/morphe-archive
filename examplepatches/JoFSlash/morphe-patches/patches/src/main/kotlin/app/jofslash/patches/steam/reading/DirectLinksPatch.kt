package app.jofslash.patches.steam.reading

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val directLinksPatch = bytecodePatch(
    name = "Direct links",
    description = "Opens links to other sites directly, without Steam's page that says you are leaving. " +
            "That page also warns about known scam sites, so this is off by default.",
    default = false
) {
    category("Reading")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageFinished("directLinks")
    }
}
