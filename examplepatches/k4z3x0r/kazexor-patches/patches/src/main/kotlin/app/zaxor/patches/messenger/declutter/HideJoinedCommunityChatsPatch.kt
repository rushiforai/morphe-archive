// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideJoinedCommunityChatsPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureInboxThreadListFilterHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideJoinedCommunityChatsPatch = bytecodePatch(
    name = "Hide joined community chats",
    description = "Keeps subscribed Facebook Community channels out of your main Chats inbox while leaving them accessible in Communities. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_JOINED_COMMUNITY_CHATS)
        if (!ensureInboxThreadListFilterHooked()) {
            throw PatchException("Messenger hideJoinedCommunityChats: Could not hook ThreadListItemSupplierImplementation")
        }
    }
}
