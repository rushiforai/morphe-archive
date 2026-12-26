package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalPatch = patch(
    name = "Disable OneSignal",
    description = "Disables OneSignal SDK initialization so push registration and OneSignal network calls are not started.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        OneSignalInitWithContextFingerprint.method.returnEarly()
        OneSignalSetAppIdFingerprint.method.returnEarly()
    }
}
