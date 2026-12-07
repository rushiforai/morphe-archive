// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/AmoledDarkThemePatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val amoledDarkThemePatch = bytecodePatch(
    name = "AMOLED pure black theme",
    description = "Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.AMOLED_DARK_THEME)
    }
}
