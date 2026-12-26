package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalSyncServicesPatch = patch(
    name = "Disable OneSignal sync services",
    description = "Disables OneSignal background sync services used for delayed registration and state sync.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            listOf(
                "com.onesignal.SyncService",
                "com.onesignal.SyncJobService",
            ).forEach { component ->
                application.elementByAttribute("android:name", component)
                    .setAttribute("android:enabled", "false")
            }
        }
    }
}
