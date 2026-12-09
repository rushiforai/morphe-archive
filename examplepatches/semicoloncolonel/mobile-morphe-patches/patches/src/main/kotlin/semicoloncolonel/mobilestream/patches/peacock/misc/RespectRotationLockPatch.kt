package semicoloncolonel.mobilestream.patches.peacock.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.peacock.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.routeOrientationCalls

// The Peacock player (legacy/monolith/player/PlayerActivity) asks for sensor
// orientations (SENSOR_LANDSCAPE and SENSOR_PORTRAIT) when a video plays, so the picture flips between the two
// landscape sides when the phone turns, even with auto-rotate off. Every
// Activity.setRequestedOrientation call in the app (20 on 7.11.25) and every
// getRequestedOrientation call (6) now goes through RotationLock, the helper
// the Netflix patch uses. It swaps each sensor orientation for the matching
// user orientation, which turns only when auto-rotate is on, and reports the
// original request back to the app.

@Suppress("unused")
val respectRotationLockPatch = bytecodePatch(
    name = "Respect rotation lock (experimental)",
    description = "Stops the player from flipping upside down when you rotate the phone with " +
        "auto-rotate off. Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        routeOrientationCalls()
    }
}
