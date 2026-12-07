// patches/src/main/kotlin/app/zaxor/patches/messenger/conversations/JumpToFirstOrDatePatch.kt
package app.zaxor.patches.messenger.conversations

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_CONVERSATIONS
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val jumpToFirstOrDatePatch = bytecodePatch(
    name = "Jump to first message or date",
    description = "Adds a floating Jump-to-Top & Date-Picker control inside conversations so you can page back to the very first message or any calendar date automatically. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_CONVERSATIONS)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.JUMP_TO_FIRST_OR_DATE)
        if (!ensureMsysChatViewCreatedHooked()) {
            throw PatchException("Messenger jumpToFirstOrDate: Could not hook MsysThreadViewFragment.onViewCreated")
        }
    }
}
