package app.template.patches.hamrokeyboard.messaging

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val disableFirebaseMessagingAutoInitPatch = patch(
    name = "Disable Firebase Messaging auto-initialization",
    description = "Disables Firebase Cloud Messaging automatic initialization through manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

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
