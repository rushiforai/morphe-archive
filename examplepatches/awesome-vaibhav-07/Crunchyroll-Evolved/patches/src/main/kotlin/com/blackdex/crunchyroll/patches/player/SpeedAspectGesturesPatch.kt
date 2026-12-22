package com.blackdex.crunchyroll.patches.player

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeSpeedGesturesClasses = removeBeforeExtend(
    "Lcom/crunchyroll/player/presentation/playerview/PlayerGesturesLayout;",
    "Ll20/m0;",
    "Lo20/f;",
    "Lz20/f0;",
    "Lz20/z;"
)

@Suppress("unused")
val speedAspectGesturesPatch = patch(
    name = "Speed (0.25x-4x), Aspect Ratio & Gestures HUD",
    description = "Direct playback speed slider (0.25x-4.00x) with hold-and-swipe boost, 5 aspect ratio/crop modes with zoom & pan, center double-tap play/pause, subtitle drag zone, and vertical brightness/volume swipe HUD.",
    default = true
) {
    category(Constants.CATEGORY_PLAYER)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, playerControlsPatch, removeSpeedGesturesClasses)
    extendWith("extensions/ov_speed_gestures.mpe")

    execute { }
}
