// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/ThinStoryRingsPatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureStoryRingHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val thinStoryRingsPatch = bytecodePatch(
    name = "Thin story rings",
    description = "Draws thinner colored story rings around profile pictures at your chosen thickness (and suppresses rings automatically when Stories tray is hidden). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.THIN_STORY_RINGS)
        if (!ensureStoryRingHooked()) {
            throw PatchException("Messenger thinStoryRings: Could not locate 4-color story ring Drawable")
        }
    }
}
