package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalNotificationDismissReceiverPatch = patch(
    name = "Disable OneSignal notification dismiss receiver",
    description = "Disables the OneSignal notification dismiss receiver so dismiss callbacks are not processed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.elementByAttribute("android:name", "com.onesignal.NotificationDismissReceiver")
                .setAttribute("android:enabled", "false")
        }
    }
}
