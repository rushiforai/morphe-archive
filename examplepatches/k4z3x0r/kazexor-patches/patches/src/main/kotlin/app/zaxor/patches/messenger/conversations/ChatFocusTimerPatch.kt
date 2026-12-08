// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/ChatFocusTimerPatch.kt
// Kotlin / Morphe Patcher 2.7 / On-device chat focus timer & mindful break reminder

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val chatFocusTimerPatch = bytecodePatch(
    name = "Chat focus timer & break reminder",
    description = "Tracks active foreground Messenger session duration 100% locally (zero background battery drain) and displays a gentle break reminder after your chosen focus limit (15-60 min). [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CHAT_FOCUS_TIMER)
    }
}
