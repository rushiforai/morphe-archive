// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/MarkReadButtonPatch.kt
// Kotlin / Morphe Patcher 2.7 / Manual Mark-as-Read trigger & top-bar integration

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.ensureTitleBarButtonsHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val markReadButtonPatch = bytecodePatch(
    name = "Mark as read button in chat",
    description = "Integrates manual Mark-as-Read replay with the chat title bar so you can send Seen for a single conversation on demand while Hide read receipts stays active. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.MARK_READ_BUTTON)
        if (!ensureTitleBarButtonsHooked()) {
            throw PatchException("Messenger markReadButton: Could not hook chat title bar builders")
        }
        if (!ensureMsysChatViewCreatedHooked()) {
            throw PatchException("Messenger markReadButton: Could not hook MsysThreadViewFragment.onViewCreated")
        }
    }
}
