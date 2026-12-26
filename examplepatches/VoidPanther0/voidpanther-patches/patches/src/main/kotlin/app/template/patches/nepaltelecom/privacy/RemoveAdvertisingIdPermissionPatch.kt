package app.template.patches.nepaltelecom.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

@Suppress("unused")
val removeAdvertisingIdPermissionPatch = patch(
    name = "Remove advertising ID permission",
    description = "Removes the Google advertising ID permission from the manifest.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.elementByAttribute("android:name", "com.google.android.gms.permission.AD_ID").remove()
        }
    }
}
