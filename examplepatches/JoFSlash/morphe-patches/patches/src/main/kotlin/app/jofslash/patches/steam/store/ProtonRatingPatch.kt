package app.jofslash.patches.steam.store

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val protonRatingPatch = bytecodePatch(
    name = "ProtonDB rating",
    description = "Shows on a game's page how well it runs on Linux and the Steam Deck, from ProtonDB. " +
            "ProtonDB gets the id of each game you open, and nothing about your account.",
    default = false
) {
    category("Store")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageFinished("protonRating", inClass = "GameInfo")
    }
}
