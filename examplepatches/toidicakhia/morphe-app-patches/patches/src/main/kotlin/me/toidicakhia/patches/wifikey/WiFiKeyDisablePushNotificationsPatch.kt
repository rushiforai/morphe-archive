package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyDisablePushNotificationsPatch = patch(
    name = "Disable push notifications",
    description = "Drops incoming Firebase push messages, token refreshes and local random push scheduling.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        WiFiKeyFcmMessageFingerprint.matchSingle().method.returnEarly()
        WiFiKeyFcmTokenFingerprint.matchSingle().method.returnEarly()
        WiFiKeyLocalPushScheduleFingerprint.matchSingle().method.returnEarly()
        WiFiKeyLocalPushDailyFingerprint.matchSingle().method.returnEarly()
    }
}
