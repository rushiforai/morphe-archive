// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/AutoReplyPatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.privacy.messageLogPatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val autoReplyPatch = bytecodePatch(
    name = "Auto reply to messages",
    description = "Automatically replies to matching or all incoming messages via Messenger's notification RemoteInput (works in E2EE chats with anti-loop protection & cooldowns). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch, messageLogPatch)
    extendWith(EXTENSION_FILE)

    execute {
        // Piggybacks cleanly on messageLogPatch's verified NewMessageNotification.<init> hook
        // (MessengerMessageLog.recordIncoming -> MessengerPrivacySafetyHelpers.onIncomingNotificationMessage)
        markMessengerFeatureApplied(MessengerFeatureId.AUTO_REPLY)
    }
}
