package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_TOUCH
import io.github.jordanwoodson.patches.shared.Dispatch
import io.github.jordanwoodson.patches.shared.askBefore

private const val MAIN_ACTIVITY = "Lcom/rumble/battles/landing/RumbleMainActivity;"

/**
 * The phone player is Media3's PlayerView under Compose controls, so touches are taken where they enter the app: the
 * main activity (named in the manifest) gets a dispatchTouchEvent that asks RumbleTouch first and otherwise
 * dispatches as Activity does. Shared by the patches whose switches RumbleTouch asks.
 */
internal val activityTouchPatch = bytecodePatch(
    description = "Lets the Rumble patches see touches before the app does.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        mutableClassDefBy(MAIN_ACTIVITY).askBefore(Dispatch.TOUCH, RUMBLE_TOUCH, "Rumble")
    }
}
