package semicoloncolonel.mobilestream.patches.fandango.misc

import semicoloncolonel.mobilestream.patches.fandango.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.fixedRotationLockPatch

// Fandango at Home 10.24: the player's PlayerActivity.onCreate asks for
// SCREEN_ORIENTATION_SENSOR_LANDSCAPE, which flips the video between the two
// landscape sides as the phone turns, even with auto-rotate off. The shared
// patch swaps it for USER_LANDSCAPE, which stays on one side while rotation
// is locked.

@Suppress("unused")
val respectRotationLockPatch = fixedRotationLockPatch(
    Constants.COMPATIBILITY,
    description = "Stops the player from flipping upside down when you turn the phone with auto-rotate " +
        "off. Experimental and not yet confirmed on a device.",
)
