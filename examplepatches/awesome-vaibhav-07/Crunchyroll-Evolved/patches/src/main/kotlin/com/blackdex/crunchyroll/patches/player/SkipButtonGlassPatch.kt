package com.blackdex.crunchyroll.patches.player

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeSkipButtonClasses = removeBeforeExtend(
    "Lt20/f;"
)

@Suppress("unused")
val skipButtonGlassPatch = patch(
    name = "Skip Intro / Credits Translucent Glass",
    description = "Restyles Compose SkipSegmentButton and overlay skip buttons (Intro, Credits, Recap, Preview) to 50% translucent frosted dark glass (#8023252B / #80121620).",
    default = true
) {
    category(Constants.CATEGORY_PLAYER)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, removeSkipButtonClasses)
    extendWith("extensions/ov_skip_button.mpe")

    execute { }
}
