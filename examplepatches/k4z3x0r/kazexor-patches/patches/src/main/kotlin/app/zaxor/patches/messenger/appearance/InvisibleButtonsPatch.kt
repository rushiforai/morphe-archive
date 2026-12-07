// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/InvisibleButtonsPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureMsysChatViewCreatedHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val invisibleButtonsPatch = bytecodePatch(
    name = "Invisible / dimmed buttons",
    description = "Dims or makes chosen toolbar and composer buttons visually transparent (0%-75%) while keeping their full tap areas responsive. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.INVISIBLE_BUTTONS)
        if (!ensureMsysChatViewCreatedHooked()) {
            throw PatchException("Messenger invisibleButtons: Could not hook MsysThreadViewFragment.onViewCreated")
        }
    }
}
