package com.blackdex.crunchyroll.patches.player

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removePlayerControlsClasses = removeBeforeExtend(
    "Lcom/crunchyroll/player/presentation/controls/PlayerControlsLayout;",
    "Lcom/crunchyroll/player/presentation/playerview/InternalPlayerViewLayout;",
    "Lcom/crunchyroll/watchscreen/screen/WatchScreenActivity;"
)

@Suppress("unused")
val playerControlsPatch = patch(
    name = "Liquid Glass Player Controls & PiP",
    description = "50% translucent obsidian bottom toolbar (portrait 8-col & landscape 3-section), Netflix-style Settings & More Options slide-in panels, custom PiP button + receiver, screen lock pill, and fixed Previous Episode switching.",
    default = true
) {
    category(Constants.CATEGORY_PLAYER)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, removePlayerControlsClasses)
    extendWith("extensions/ov_player_controls.mpe")

    execute { }
}
