package app.template.patches.meroshare.integrity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val allowCleartextTrafficPatch = patch(
    name = "Allow cleartext traffic",
    description = "Sets android:usesCleartextTraffic to true so the app can make non-HTTPS connections.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .setAttribute("android:usesCleartextTraffic", "true")
        }
    }
}
