package app.template.patches.myworldlink.notification

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

@Suppress("unused")
val disableNotificationReceiversPatch = patch(
    name = "Disable app notification receivers",
    description = "No-ops the app FCM display interceptor and notification handler receivers to suppress local notification side effects.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        FcmDisplayInterceptorOnReceiveFingerprint.method.returnEarly()
        NotificationHandlerOnReceiveFingerprint.method.returnEarly()
    }
}
