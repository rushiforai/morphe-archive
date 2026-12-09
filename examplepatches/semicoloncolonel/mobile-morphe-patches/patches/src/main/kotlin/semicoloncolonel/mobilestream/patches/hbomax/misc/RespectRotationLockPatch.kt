package semicoloncolonel.mobilestream.patches.hbomax.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.hbomax.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.routeOrientationCalls

// The HBO Max player (beam.player.ui.activities.PlaybackActivity) asks for
// SCREEN_ORIENTATION_SENSOR_LANDSCAPE (6) when a video plays and never reads
// the system auto-rotate setting, so the picture flips between the two
// landscape sides when the phone turns, even with auto-rotate off. Every
// Activity.setRequestedOrientation call in the app (12 on 22.1.0.340) and every
// getRequestedOrientation call (2) now goes through RotationLock, the helper
// the Netflix patch uses. It swaps each sensor orientation for the matching
// user orientation (6 becomes USER_LANDSCAPE), which turns only when
// auto-rotate is on, and reports the original request back to the app.

@Suppress("unused")
val respectRotationLockPatch = bytecodePatch(
    name = "Respect rotation lock (experimental)",
    description = "Stops the player from flipping upside down when you rotate the phone with " +
        "auto-rotate off. Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PHONE_COMPATIBILITY, Constants.STREAM_PHONE_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        routeOrientationCalls()
    }
}
