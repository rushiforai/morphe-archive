package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_CONTROLS
import io.github.jordanwoodson.patches.rumble.shared.composableFingerprint
import io.github.jordanwoodson.patches.rumble.shared.requireNoBranchTo
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.addInstruction
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.compose.parameters

/**
 * Tells RumbleControls when Rumble's own controls are over the video, for what Lurk draws there. The three
 * composables that draw them on the video page (beside its details and in full screen, portrait and landscape) get
 * whether they are visible as their first argument and the player as their third.
 */
internal val playerControlsPatch = bytecodePatch(
    description = "Lets the Rumble patches see when Rumble's player controls show.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch, pagePlayerPatch)

    execute {
        val player = (pagePlayer ?: throw RUMBLE.error("the video page's player wasn't matched")).type.type
        // Whole labels, so that tests/rumble/verify_compose.py finds them here.
        listOf(
            composableFingerprint("com.rumble.videoplayer.presentation.internal.controlViews.EmbeddedControlsView")
                .single("EmbeddedControlsView") to "onEmbedded",
            composableFingerprint("com.rumble.videoplayer.presentation.internal.controlViews.FullScreenLandscapeControlsView")
                .single("FullScreenLandscapeControlsView") to "onFullScreen",
            composableFingerprint("com.rumble.videoplayer.presentation.internal.controlViews.FullScreenPortraitControlsView")
                .single("FullScreenPortraitControlsView") to "onFullScreen",
        ).forEach { (match, hook) ->
            val controls = match.method
            if (controls.parameters().take(3) != listOf("Z", "Z", player)) {
                throw RUMBLE.error("the controls of $hook no longer start with whether they are visible, a flag and the player")
            }
            controls.requireNoBranchTo(0, "the start of the controls of $hook")
            val visible = controls.argumentRegister(0, "Z")
            controls.addInstruction(
                0,
                "invoke-static/range { v$visible .. v${visible + 2} }, $RUMBLE_CONTROLS->$hook(ZZLjava/lang/Object;)V",
            )
        }
    }
}
