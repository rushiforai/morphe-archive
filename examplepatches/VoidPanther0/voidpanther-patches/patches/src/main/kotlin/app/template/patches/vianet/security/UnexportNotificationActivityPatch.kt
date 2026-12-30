package app.template.patches.vianet.security

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val unexportNotificationActivityPatch = patch(
    name = "Unexport Vianet NotificationActivity",
    description = "Sets NotificationActivity exported to false in the manifest so external apps cannot launch it with forged extras. In-app notification launches keep working.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .elementByAttribute("android:name", "com.app.vianet.ui.NotificationActivity")
                .setAttribute("android:exported", "false")
        }
    }
}
