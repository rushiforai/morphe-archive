// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/MessageLogExportPatch.kt
// Kotlin / Morphe Patcher 2.7 / Adds 1-tap offline TXT & JSON archive export to Messenger X0R Message Log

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
val messageLogExportPatch = bytecodePatch(
    name = "Export message log (TXT & JSON)",
    description = "Adds 1-tap TXT and JSON archive export inside the local Message & Unsent Log modal with Android 13+ sensitive clipboard protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch, messageLogPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.MESSAGE_LOG_EXPORT)
    }
}
