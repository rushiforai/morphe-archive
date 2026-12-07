package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.ReservationReceiverOnReceiveFingerprint

val disableReservationBackgroundPatch = patch(
    name = "Disable reservation background services",
    description = "Stops the reservation receiver so the app does not start resident processes at boot.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        ReservationReceiverOnReceiveFingerprint.method.returnEarly()
    }
}
