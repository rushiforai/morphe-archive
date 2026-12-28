package com.blackdex.crunchyroll.patches.watchscreen

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.player.playerControlsPatch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch

@Suppress("unused")
val watchScreenGlassPatch = patch(
    name = "Watch Screen Portrait Glass Details",
    description = "Liquid Glass styling for portrait WatchScreenActivity: glowing episode header/actions card, Content Advisory warm-orange rim glow card, clean Next Episode section header with dynamic Dub/Sub availability label, and centered All Episodes pill.",
    default = true
) {
    category(Constants.CATEGORY_UI)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, playerControlsPatch)

    execute { }
}
