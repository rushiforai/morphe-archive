package com.blackdex.crunchyroll.patches.player

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeSpeedGesturesClasses = removeBeforeExtend(
    "La30/j0;",
    "La30/q0;",
    "Lcom/crunchyroll/player/presentation/playerview/PlayerGesturesLayout;",
    "Lm20/m0;",
    "Lp20/f;"
)

/**
 * Hidden dependency patch that installs player gesture, speed, aspect ratio, and double-tap hooks.
 */
internal val speedGesturesHooksPatch = patch {
    dependsOn(liquidGlassExtensionPatch, playerControlsHooksPatch, removeSpeedGesturesClasses)
    extendWith("extensions/ov_speed_gestures.mpe")

    execute { }
}

@Suppress("unused")
val playerDoubleTapSkipPatch = featurePatch(
    name = "Double-Tap Glowing Skip Overlay",
    description = "Replaces the gray half-screen skip semicircle with a compact floating glowing chevron & perspective ripple overlay supporting unlimited multi-taps, direction-switch commit, boundary clamping, buffering suppression, and HUD dismissal.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerDoubleTapSkip",
    speedGesturesHooksPatch,
)

@Suppress("unused")
val playerCenterDoubleTapPatch = featurePatch(
    name = "Center Double-Tap Play/Pause",
    description = "Double-tap the center region of the video player to toggle play/pause with an animated center badge.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerCenterDoubleTap",
    speedGesturesHooksPatch,
)

@Suppress("unused")
val playerSpeedControlPatch = featurePatch(
    name = "Playback Speed Slider (0.25x-4x)",
    description = "Direct playback speed slider overlay (0.25x-4.00x) accessible from the bottom toolbar and Settings menu with saved speed persistence.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerSpeedControl",
    speedGesturesHooksPatch,
)

@Suppress("unused")
val playerHoldSwipeSpeedPatch = featurePatch(
    name = "Hold & Swipe Speed Boost",
    description = "Long-press and swipe horizontally on the video player to smoothly adjust playback speed on the fly.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerHoldSwipeSpeed",
    speedGesturesHooksPatch,
)

@Suppress("unused")
val playerAspectRatioPatch = featurePatch(
    name = "Aspect Ratio & Custom Zoom/Pan",
    description = "5 aspect ratio/crop modes (Fit, Full, 100%, Stretch, Custom Zoom & Pan) with quick cycle button, selector dialog, and pinch/drag pan persistence.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerAspectRatio",
    speedGesturesHooksPatch,
)

@Suppress("unused")
val playerBrightnessVolumeHudPatch = featurePatch(
    name = "Brightness & Volume Swipe HUD",
    description = "Vertical edge swipe gestures for brightness (left) and volume (right) with an animated percentage pill HUD using original sensitivity.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerBrightnessVolumeHud",
    speedGesturesHooksPatch,
)
