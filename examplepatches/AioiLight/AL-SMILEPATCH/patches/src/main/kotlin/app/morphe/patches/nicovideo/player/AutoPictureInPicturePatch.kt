package app.morphe.patches.nicovideo.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.ads.AutoPipGateFingerprint
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO

/**
 * Enables automatic picture-in-picture when leaving the app (e.g. home
 * gesture) on Android 12 and below.
 *
 * The app already implements auto-PiP: MainProcessActivity.onUserLeaveHint
 * calls PictureInPictureDelegate when a gate callback returns true.
 * That gate is a settings-datastore-backed Boolean flag (see
 * AutoPipGateFingerprint). Forcing it to true lets the existing flow run
 * everywhere. (Auto-PiP also needs the PiP permission / app-op for the
 * app, which a sibling check in the same helper class verifies.)
 */
@Suppress("unused")
val autoPictureInPicturePatch = patch(
    name = "Force PiP mode",
    description = "Automatically enters PiP (Picture-in-Picture) when leaving the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        AutoPipGateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
