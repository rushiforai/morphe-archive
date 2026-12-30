package app.template.patches.vianet.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val removeAdServicesPermissionsPatch = patch(
    name = "Remove Vianet ad services permissions",
    description = "Removes the ad-services advertising ID and attribution permissions from the manifest.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            listOf(
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            ).forEach { permission ->
                root.elementByAttribute("android:name", permission).remove()
            }
        }
    }
}
