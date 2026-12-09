package app.jofslash.patches.steam.reading

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val filterReviewsPatch = bytecodePatch(
    name = "Filter reviews",
    description = "Hides reviews shorter than 40 characters, and those that people found funny rather " +
            "than helpful, on game pages.",
    default = false
) {
    category("Reading")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    execute {
        onPageFinished("filterReviews")
    }
}
