package app.d3vv3.patches.mifitness.camera

import app.d3vv3.patches.mifitness.login.fixLoginPatch
import app.d3vv3.patches.mifitness.shared.Constants.COMPATIBILITY_MI_FITNESS
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val enableCameraSettingsPatch = patch(
    name = "Enable camera settings",
    description = "Shows the camera settings page to connect the remote camera shutter of watches that hide it.",
) {
    compatibleWith(COMPATIBILITY_MI_FITNESS)

    dependsOn(fixLoginPatch)

    execute {
        // The page is hidden unless the server-side product config lists the "take_photo" feature.
        IsCameraSettingItemVisibleFingerprint.method.returnEarly(true)
    }
}
