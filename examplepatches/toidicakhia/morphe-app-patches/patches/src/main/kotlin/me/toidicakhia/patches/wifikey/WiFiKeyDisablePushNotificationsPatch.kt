package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyDisablePushNotificationsPatch = patch(
    name = "Disable push notifications",
    description = "Drops incoming Firebase push messages, token refreshes and local random push scheduling.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyFcmMessageFingerprint.matchSingle().method.addVoidSwitchGate(
            "disablePushNotifications",
            "wifikey_extra_push_continue",
        )
        WiFiKeyFcmTokenFingerprint.matchSingle().method.addVoidSwitchGate(
            "disablePushNotifications",
            "wifikey_extra_push_continue",
        )
        WiFiKeyLocalPushScheduleFingerprint.matchSingle().method.addVoidSwitchGate(
            "disablePushNotifications",
            "wifikey_extra_push_continue",
        )
        WiFiKeyLocalPushDailyFingerprint.matchSingle().method.addVoidSwitchGate(
            "disablePushNotifications",
            "wifikey_extra_push_continue",
        )
    }
}
