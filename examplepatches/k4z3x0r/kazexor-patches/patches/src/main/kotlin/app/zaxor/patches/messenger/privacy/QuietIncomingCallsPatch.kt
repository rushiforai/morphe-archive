// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/QuietIncomingCallsPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureQuietCallHooksInstalled
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val quietIncomingCallsPatch = bytecodePatch(
    name = "Quiet incoming calls",
    description = "Silences incoming call ringtones, vibration, and full-screen pop-ups while keeping Answer/Decline in the notification shade. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.QUIET_INCOMING_CALLS)
        if (!ensureQuietCallHooksInstalled()) {
            throw PatchException("Messenger quietIncomingCalls: Could not match ring decider or RtcNotificationForegroundService")
        }
    }
}
