package com.blackdex.crunchyroll.patches.player

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeSubtitlesClasses = removeBeforeExtend(
    "Lcom/crunchyroll/subtitles/SubtitlesView;"
)

@Suppress("unused")
val subtitleCustomizationPatch = patch(
    name = "Subtitle Drag, Pinch Resize & Auto-Lift",
    description = "Long-press subtitles to drag vertical offset and pinch-resize scale with separate portrait/landscape persistence and dynamic lifting above player controls.",
    default = true
) {
    category(Constants.CATEGORY_PLAYER)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, playerControlsPatch, removeSubtitlesClasses)
    extendWith("extensions/ov_subtitles.mpe")

    execute { }
}
