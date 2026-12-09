package app.jofslash.patches.steam.store

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.jofslash.patches.steam.shared.onPageStarted
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRecommendationsPatch = bytecodePatch(
    name = "Hide recommendations",
    description = "Hides the banner, gift cards and recommendations on the store's front page, and the " +
            "curators, broadcasts and similar games on game pages. Featured games, discounts and " +
            "your wishlist stay.",
    default = true
) {
    category("Store")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageStarted("hideRecommendations")
        onPageFinished("hideRecommendations")
    }
}
