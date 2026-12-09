package app.jofslash.patches.steam.store

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val gameLinksPatch = bytecodePatch(
    name = "Game links",
    description = "Adds links to SteamDB, PCGamingWiki and HowLongToBeat to game pages.",
    default = true
) {
    category("Store")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageFinished("gameLinks")
    }
}
