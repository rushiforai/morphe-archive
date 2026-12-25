package app.template.patches.meroshare.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableFirebaseAnalyticsCollectionPatch = patch(
    name = "Disable MeroShare Firebase Analytics collection",
    description = "Disables Firebase Analytics collection and automatic screen reporting " +
        "through manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            application.appendChild("meta-data") {
                setAttribute("android:name", "firebase_analytics_collection_enabled")
                setAttribute("android:value", "false")
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "google_analytics_automatic_screen_reporting_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}