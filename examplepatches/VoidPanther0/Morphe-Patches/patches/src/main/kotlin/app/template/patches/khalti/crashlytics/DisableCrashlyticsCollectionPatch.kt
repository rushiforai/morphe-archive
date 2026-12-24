package app.template.patches.khalti.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_KHALTI

@Suppress("unused")
val disableCrashlyticsCollectionPatch = patch(
    name = "Disable Crashlytics collection",
    description = "Disables Crashlytics collection through manifest metadata; crash reporting stops.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_KHALTI)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("meta-data") {
                setAttribute("android:name", "firebase_crashlytics_collection_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
