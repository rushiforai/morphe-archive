package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalNotificationOpenedComponentsPatch = patch(
    name = "Disable OneSignal notification open components",
    description = "Disables OneSignal notification-open activities and receivers so notification taps do not route through OneSignal.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            listOf(
                "com.onesignal.NotificationOpenedActivityHMS",
                "com.onesignal.NotificationOpenedReceiver",
                "com.onesignal.NotificationOpenedReceiverAndroid22AndOlder",
            ).forEach { component ->
                application.elementByAttribute("android:name", component)
                    .setAttribute("android:enabled", "false")
            }
        }
    }
}
