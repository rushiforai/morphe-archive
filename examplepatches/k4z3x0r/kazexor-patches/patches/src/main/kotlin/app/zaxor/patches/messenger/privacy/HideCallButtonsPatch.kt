// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/HideCallButtonsPatch.kt
package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureCallButtonsHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideCallButtonsPatch = bytecodePatch(
    name = "Hide call buttons",
    description = "Removes audio and video call buttons from chat top bars, business bars, and the New Message screen so you cannot tap one by accident. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CALL_BUTTONS)
        if (!ensureCallButtonsHooked()) {
            throw PatchException("Messenger hideCallButtons: Could not locate audio/video call button builders")
        }
    }
}
