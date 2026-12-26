package app.template.patches.hamrobazar.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val removeAdvertisingIdPermissionsPatch = patch(
    name = "Remove Hamrobazar advertising ID permissions",
    description = "Removes Google advertising ID and ad services permissions from the manifest. Ads and telemetry endpoints are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            listOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            ).forEach { permission ->
                root.elementByAttribute("android:name", permission).remove()
            }
        }
    }
}
