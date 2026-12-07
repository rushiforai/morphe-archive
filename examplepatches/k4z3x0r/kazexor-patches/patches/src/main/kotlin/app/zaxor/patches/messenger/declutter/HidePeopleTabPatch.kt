// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HidePeopleTabPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hidePeopleTabPatch = bytecodePatch(
    name = "Hide People tab",
    description = "Hides the People tab from the bottom navigation bar. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_PEOPLE_TAB)
        hookPluginGates(
            MessengerFeatureId.HIDE_PEOPLE_TAB,
            setOf("com.facebook.messaging.peopletab.plugins.tab.tabcontent.PeopleTabContentImplementation"),
            required = true,
        )
    }
}
