// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/ScheduledMessagesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Scheduled message queue + AlarmManager receiver (100% Non-Root)

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.SCHEDULED_RECEIVER_NAME
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureChatLongPressMenuHooked
import app.zaxor.patches.messenger.shared.ensureManifestReceiver
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private const val DIRECT_REPLY_SERVICE = "Lcom/facebook/messaging/notify/service/MessengerDirectReplyService;"

@Suppress("unused")
val scheduledMessagesPatch = patch(
    name = "Scheduled messages",
    description = "Lets you queue scheduled messages (with exact or inexact AlarmManager fallback and reboot re-arming) and dispatch them through Messenger's native DirectReply pipeline. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SCHEDULED_MESSAGES)
        if (classDefByOrNull(DIRECT_REPLY_SERVICE) == null) {
            throw PatchException("Messenger scheduledMessages: Missing $DIRECT_REPLY_SERVICE anchor")
        }
        ensureMsysChatViewCreatedHooked()
        ensureChatLongPressMenuHooked()

        document("AndroidManifest.xml").use { doc ->
            doc.ensureManifestReceiver(
                name = SCHEDULED_RECEIVER_NAME,
                exported = false,
                actions = listOf(
                    "android.intent.action.BOOT_COMPLETED",
                    "android.intent.action.MY_PACKAGE_REPLACED",
                ),
            )
        }
    }
}
