// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideAddFriendPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureTitleBarButtonsHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideAddFriendPatch = bytecodePatch(
    name = "Hide Add friend button",
    description = "Removes the Add Friend shortcut button from conversation title bars in both legacy and newer bar layouts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_ADD_FRIEND)
        if (!ensureTitleBarButtonsHooked()) {
            throw PatchException("Messenger hideAddFriend: Could not hook chat title bar builders")
        }
    }
}
