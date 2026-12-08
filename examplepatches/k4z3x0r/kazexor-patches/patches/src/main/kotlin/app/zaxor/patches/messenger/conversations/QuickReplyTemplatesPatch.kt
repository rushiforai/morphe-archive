// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/QuickReplyTemplatesPatch.kt
// Kotlin / Morphe Patcher 2.7 / Offline reusable quick-reply templates & canned phrases vault

package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val quickReplyTemplatesPatch = bytecodePatch(
    name = "Quick reply templates & canned phrases",
    description = "Stores up to 32 offline reusable reply templates with category tags, instant keyword search, and 1-tap clipboard copy inside Messenger X0R Settings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.QUICK_REPLY_TEMPLATES)
    }
}
