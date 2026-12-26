package app.template.patches.esewa.facebook

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val disableFacebookAutoInitPatch = patch(
    name = "Disable Facebook SDK auto-init",
    description = "Turns off automatic Facebook SDK initialization. Facebook login will not work.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .elementByAttribute("android:name", "com.facebook.sdk.AutoInitEnabled")
                .setAttribute("android:value", "false")
        }
    }
}
