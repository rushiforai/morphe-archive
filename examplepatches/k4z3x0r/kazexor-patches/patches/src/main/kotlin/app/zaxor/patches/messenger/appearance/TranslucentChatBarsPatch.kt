// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/TranslucentChatBarsPatch.kt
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
val translucentChatBarsPatch = bytecodePatch(
    name = "Translucent blurred chat bars",
    description = "Applies frosted translucent top header and bottom composer backdrops inside conversations with GPU RenderEffect blur on Android 12+ (clean translucent tint on API 26-30). [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.TRANSLUCENT_CHAT_BARS)
        if (!ensureMsysChatViewCreatedHooked()) {
            throw PatchException("Messenger translucentChatBars: Could not hook MsysThreadViewFragment.onViewCreated")
        }
    }
}
