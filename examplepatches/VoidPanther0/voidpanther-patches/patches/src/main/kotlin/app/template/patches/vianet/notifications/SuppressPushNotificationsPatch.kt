package app.template.patches.vianet.notifications

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val suppressPushNotificationsPatch = patch(
    name = "Suppress Vianet FCM push notifications",
    description = "Skips the FCM message handler so incoming push messages are not turned into system notifications.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        FcmPushNotificationFingerprint.method.returnEarly()
    }
}
