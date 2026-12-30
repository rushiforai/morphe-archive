package app.template.patches.vianet.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val disableFirebaseAnalyticsScreenTrackingPatch = patch(
    name = "Disable Vianet Firebase Analytics screen tracking",
    description = "Skips Firebase Analytics screen reporting calls so screen transitions are not reported to analytics.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        FirebaseAnalyticsSetCurrentScreenFingerprint.method.returnEarly()
    }
}
