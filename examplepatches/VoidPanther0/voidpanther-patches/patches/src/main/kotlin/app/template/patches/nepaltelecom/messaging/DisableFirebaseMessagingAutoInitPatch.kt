package app.template.patches.nepaltelecom.messaging

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

@Suppress("unused")
val disableFirebaseMessagingAutoInitPatch = patch(
    name = "Disable Firebase Messaging auto init",
    description = "Disables Firebase Messaging automatic initialization through manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.appendChild("meta-data") {
                setAttribute("android:name", "firebase_messaging_auto_init_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
