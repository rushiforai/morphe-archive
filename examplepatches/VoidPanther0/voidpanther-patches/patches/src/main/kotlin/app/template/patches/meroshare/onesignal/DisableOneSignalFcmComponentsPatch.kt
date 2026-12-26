package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalFcmComponentsPatch = patch(
    name = "Disable OneSignal FCM components",
    description = "Disables OneSignal FCM receiver and services so push message entry points are not active.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            listOf(
                "com.onesignal.FCMBroadcastReceiver",
                "com.onesignal.FCMIntentService",
                "com.onesignal.FCMIntentJobService",
            ).forEach { component ->
                application.elementByAttribute("android:name", component)
                    .setAttribute("android:enabled", "false")
            }
        }
    }
}
