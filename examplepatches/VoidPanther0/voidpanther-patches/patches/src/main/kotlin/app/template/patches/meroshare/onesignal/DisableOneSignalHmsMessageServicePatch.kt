package app.template.patches.meroshare.onesignal

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableOneSignalHmsMessageServicePatch = patch(
    name = "Disable OneSignal HMS service",
    description = "Disables the OneSignal HMS message service so Huawei push entry points are not active.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.elementByAttribute("android:name", "com.onesignal.HmsMessageServiceOneSignal")
                .setAttribute("android:enabled", "false")
        }
    }
}
