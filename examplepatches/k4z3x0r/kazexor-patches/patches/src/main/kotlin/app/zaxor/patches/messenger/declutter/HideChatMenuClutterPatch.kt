// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideChatMenuClutterPatch.kt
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
val hideCustomizeButtonPatch = bytecodePatch(
    name = "Hide Customize button",
    description = "Hides the Customize chat action button on conversation details screens. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_CUSTOMIZE_BUTTON)
        hookPluginGates(
            MessengerFeatureId.HIDE_CUSTOMIZE_BUTTON,
            setOf("com.facebook.messaging.customthreads.plugins.core.customize.threadsettingsactionbutton.ThreadSettingsCustomizeChatActionButton"),
            required = true,
        )
    }
}

@Suppress("unused")
val hideMarkReadActionPatch = bytecodePatch(
    name = "Hide Mark as read action",
    description = "Hides the Mark as read row from chat-list long-press menus. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_MARK_READ_ACTION)
        hookPluginGates(
            MessengerFeatureId.HIDE_MARK_READ_ACTION,
            setOf("com.facebook.messaging.threadlist.threaditemmenu.plugins.core.markreadmenuitem.MarkReadMenuItemImplementation"),
            required = true,
        )
    }
}
