// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/KeepScreenAwakePatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val keepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake",
    description = "Keeps the display awake (FLAG_KEEP_SCREEN_ON) while Messenger is active in the foreground. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.KEEP_SCREEN_AWAKE)
    }
}
