package semicoloncolonel.mobilestream.patches.netflix.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.netflix.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.OrientationCall
import semicoloncolonel.mobilestream.patches.shared.misc.routeOrientationCalls

// Netflix asks for SCREEN_ORIENTATION_SENSOR_LANDSCAPE (6) when a video
// plays, and a few other sensor orientations elsewhere. Sensor orientations
// follow the phone's position even when auto-rotate is off, so the player
// flips between the two landscape sides while the phone is locked. Every
// Activity.setRequestedOrientation call in the app (33 on 9.93.0) now goes
// through RotationLock, which swaps each sensor orientation for the matching
// user orientation (6 becomes USER_LANDSCAPE). User orientations turn the
// screen only when auto-rotate is on, so Netflix still turns to landscape for
// a video but stays on one side while rotation is locked.
//
// Netflix also reads the orientation back and compares it with 6: the player
// keeps landscape only while getRequestedOrientation still returns
// SENSOR_LANDSCAPE, and switches to FULL_USER otherwise, which would follow a
// portrait rotation lock. Every Activity.getRequestedOrientation call (7 on
// 9.93.0) also goes through RotationLock, which returns the value Netflix
// asked for while the swapped one is in effect. The call routing is shared with
// the HBO Max and Peacock patches (shared/misc/RotationLockCalls.kt).

@Suppress("unused")
val respectRotationLockPatch = bytecodePatch(
    name = "Respect rotation lock",
    description = "Stops the player from flipping upside down when you rotate the phone with " +
        "auto-rotate off.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // Without the reads, Netflix would see the swapped value and leave
        // landscape, so both kinds of call must be there.
        routeOrientationCalls(required = OrientationCall.entries.toSet())
    }
}
