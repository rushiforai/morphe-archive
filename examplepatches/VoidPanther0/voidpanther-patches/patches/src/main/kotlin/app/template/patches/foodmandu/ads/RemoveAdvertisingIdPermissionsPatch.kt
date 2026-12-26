package app.template.patches.foodmandu.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val removeAdvertisingIdPermissionsPatch = patch(
    name = "Remove Foodmandu advertising ID permissions",
    description = "Removes Google advertising ID and ad services permissions from the manifest. Ads and telemetry endpoints are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            listOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
            ).forEach { permission ->
                root.elementByAttribute("android:name", permission).remove()
            }
        }
    }
}
