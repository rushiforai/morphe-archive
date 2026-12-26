package app.template.patches.nepaltelecom.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

@Suppress("unused")
val removeAdServicesPermissionsPatch = patch(
    name = "Remove ad services permissions",
    description = "Removes Google ad services attribution and ad ID permissions from the manifest.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            listOf(
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
            ).forEach { permission ->
                root.elementByAttribute("android:name", permission).remove()
            }
        }
    }
}
