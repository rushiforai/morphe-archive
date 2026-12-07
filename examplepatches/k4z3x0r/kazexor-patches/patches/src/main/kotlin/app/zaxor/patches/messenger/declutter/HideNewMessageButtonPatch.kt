// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideNewMessageButtonPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val NEW_MSG_GATES = setOf(
    "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.composerbutton.composertoolbarbutton.ComposeButtonTabButtonImplementation",
)

@Suppress("unused")
val hideNewMessageButtonPatch = bytecodePatch(
    name = "Hide new message button",
    description = "Removes the Compose / New Message button from the top toolbar of the Chats screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_NEW_MESSAGE_BUTTON)
        hookPluginGates(MessengerFeatureId.HIDE_NEW_MESSAGE_BUTTON, NEW_MSG_GATES, required = true)
    }
}
