package com.blackdex.crunchyroll.patches.player

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removePlayerControlsClasses = removeBeforeExtend(
    "Lcom/crunchyroll/player/presentation/controls/PlayerControlsLayout;",
    "Lcom/crunchyroll/player/presentation/playerview/InternalPlayerViewLayout;",
    "Lcom/crunchyroll/watchscreen/screen/WatchScreenActivity;"
)

/**
 * Hidden dependency patch that installs the player controls & WatchScreenActivity hooks.
 */
internal val playerControlsHooksPatch = patch {
    dependsOn(liquidGlassExtensionPatch, removePlayerControlsClasses)
    extendWith("extensions/ov_player_controls.mpe")

    execute { }
}

@Suppress("unused")
val playerControlsGlassPatch = featurePatch(
    name = "Liquid Glass Player Controls",
    description = "50% translucent obsidian bottom toolbar (portrait 8-col & landscape 3-section), balanced medium icons (42dp/46dp), and restyled orange timeline.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerControlsGlass",
    playerControlsHooksPatch,
)

@Suppress("unused")
val playerSeekbarEdgeFixPatch = featurePatch(
    name = "SeekBar Thumb Edge Fix",
    description = "Adds 10dp horizontal inset and disables clipping on timeline parents so the orange SeekBar thumb stays fully circular at 0:00 and end-of-video.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerSeekbarEdgeFix",
    playerControlsHooksPatch,
)

@Suppress("unused")
val playerRemainingTimeTogglePatch = featurePatch(
    name = "Tap-to-Toggle Remaining Time",
    description = "Tap the player elapsed time, separator, or duration label to toggle between total duration and remaining time (e.g. 17:15 / -6:25).",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerRemainingTimeToggle",
    playerControlsHooksPatch,
)

@Suppress("unused")
val playerPipPatch = featurePatch(
    name = "Picture-in-Picture (PiP) Button & Controls",
    description = "Adds a custom PiP button next to fullscreen with broadcast receiver and Previous, Play/Pause, and Next PiP remote actions.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerPip",
    playerControlsHooksPatch,
)

@Suppress("unused")
val playerNetflixSettingsPatch = featurePatch(
    name = "Netflix-Style Settings Panel",
    description = "Replaces stock player settings popups with a sleek translucent right slide-in Settings panel.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerNetflixSettings",
    playerControlsHooksPatch,
)

@Suppress("unused")
val playerMoreOptionsMenuPatch = featurePatch(
    name = "Player More Options Slide Panel",
    description = "Adds the right slide-in More Options panel (•••) in the video player bottom toolbar.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerMoreOptionsMenu",
    playerControlsHooksPatch,
)

@Suppress("unused")
val playerScreenLockPatch = featurePatch(
    name = "Player Screen Lock Pill",
    description = "Adds the Screen Lock button to the player bottom toolbar and a floating translucent Unlock pill to prevent accidental touches.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerScreenLock",
    playerControlsHooksPatch,
)

@Suppress("unused")
val playerPrevEpisodeFixPatch = featurePatch(
    name = "Previous Episode Switch Fix",
    description = "Fixes Previous Episode switching from the player controls toolbar using the WatchScreen adjacent episode resolver.",
    category = Constants.CATEGORY_PLAYER,
    flagMethod = "isPlayerPrevEpisodeFix",
    playerControlsHooksPatch,
)
