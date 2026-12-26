package app.template.patches.foodmandu.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val disableFirebaseAnalyticsCollectionPatch = patch(
    name = "Disable Foodmandu Firebase Analytics collection",
    description = "Disables Firebase Analytics collection, automatic screen reporting, and ad ID collection through manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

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
            application.appendChild("meta-data") {
                setAttribute("android:name", "google_analytics_adid_collection_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
