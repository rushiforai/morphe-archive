// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/CustomAppNamePatch.kt
package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val customAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes Messenger's launcher display label in AndroidManifest.xml.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val appName by stringOption(
        key = "appName",
        default = "Messenger X0R",
        title = "Custom app name",
        description = "Launcher display name for the patched Messenger app.",
        required = true,
    )

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.CUSTOM_APP_NAME)
        val label = appName?.trim().orEmpty()
        if (label.isEmpty()) {
            throw PatchException("Messenger customAppName: appName must not be blank")
        }
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Messenger customAppName: Missing <application>")
            app.setAttribute("android:label", label)
            val aliases = doc.getElementsByTagName("activity-alias")
            for (i in 0 until aliases.length) {
                val alias = aliases.item(i) as? Element ?: continue
                if (alias.hasAttribute("android:label")) {
                    alias.setAttribute("android:label", label)
                }
            }
        }
    }
}
