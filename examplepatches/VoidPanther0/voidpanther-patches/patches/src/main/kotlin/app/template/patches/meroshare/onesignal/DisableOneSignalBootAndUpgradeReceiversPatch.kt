package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalBootAndUpgradeReceiversPatch = patch(
    name = "Disable OneSignal boot receivers",
    description = "Disables OneSignal boot and upgrade receivers so the SDK does not restart on device boot or app upgrade.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            listOf(
                "com.onesignal.BootUpReceiver",
                "com.onesignal.UpgradeReceiver",
            ).forEach { component ->
                application.elementByAttribute("android:name", component)
                    .setAttribute("android:enabled", "false")
            }
        }
    }
}
