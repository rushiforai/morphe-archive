package io.github.slyakotdev.patches.cbcgem.player

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_TRUE
import io.github.slyakotdev.patches.cbcgem.shared.fillStub

@Suppress("unused")
val playbackSpeedPatch = patch(
    name = "Playback speed",
    description = "Adds a speed button (0.5x to 2x) next to the Cast button on the CBC Gem player. The " +
        "chosen speed is kept for the next episodes until the app is closed. Live streams always play " +
        "at normal speed and do not show the button. On Android TV, press up while the player controls are showing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(playerHooksPatch)

    execute {
        fillStub("PlayerHooks", "speedEnabled", RETURN_TRUE)
    }
}
