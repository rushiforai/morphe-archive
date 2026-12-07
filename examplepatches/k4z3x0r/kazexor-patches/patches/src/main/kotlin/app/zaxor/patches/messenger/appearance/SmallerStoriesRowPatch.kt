// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/SmallerStoriesRowPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val smallerStoriesRowPatch = bytecodePatch(
    name = "Smaller Stories & Notes row",
    description = "Scales down Messenger's horizontal Stories and Notes tray at the top of your inbox (75%-95%) with width-compensated padding so more conversations fit on screen. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SMALLER_STORIES_ROW)
    }
}
