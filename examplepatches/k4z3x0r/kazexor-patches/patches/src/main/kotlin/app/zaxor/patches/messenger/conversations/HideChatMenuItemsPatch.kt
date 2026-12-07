// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/HideChatMenuItemsPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureChatLongPressMenuHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideChatMenuItemsPatch = bytecodePatch(
    name = "Hide chat menu items",
    description = "Lets you hide chosen entries from the chat-list long-press context menu while keeping at least one row visible. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CHAT_MENU_ITEMS)
        if (!ensureChatLongPressMenuHooked()) {
            throw PatchException("Messenger hideChatMenuItems: Could not locate chat long-press menu builder")
        }
    }
}
