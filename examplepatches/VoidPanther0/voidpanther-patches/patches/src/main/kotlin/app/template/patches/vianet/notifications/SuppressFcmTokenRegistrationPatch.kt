package app.template.patches.vianet.notifications

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val suppressFcmTokenRegistrationPatch = patch(
    name = "Suppress Vianet FCM token registration",
    description = "Skips the new-token callback so the Firebase messaging token is not sent to the app backend.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        FcmTokenRegistrationFingerprint.method.returnEarly()
    }
}
