package com.blackdex.crunchyroll.patches.player

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeSubtitlesClasses = removeBeforeExtend(
    "Lcom/crunchyroll/subtitles/SubtitlesView;"
)

/**
 * Hidden dependency patch that installs SubtitlesView hooks.
 */
internal val subtitlesHooksPatch = patch {
    dependsOn(liquidGlassExtensionPatch, playerControlsHooksPatch, removeSubtitlesClasses)
    extendWith("extensions/ov_subtitles.mpe")

    execute { }
}

@Suppress("unused")
val subtitleDragResizePatch = featurePatch(
    name = "Subtitle Drag & Pinch Resize",
    description = "Long-press subtitles to drag vertical offset and pinch-resize scale with separate portrait and landscape persistence.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerSubtitleDragResize",
    subtitlesHooksPatch,
    speedGesturesHooksPatch,
)

@Suppress("unused")
val subtitleAutoLiftPatch = featurePatch(
    name = "Subtitle Auto-Lift Above Controls",
    description = "Automatically lifts subtitles smoothly above the player controls bar whenever HUD controls become visible.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerSubtitleAutoLift",
    subtitlesHooksPatch,
    playerControlsHooksPatch,
)
