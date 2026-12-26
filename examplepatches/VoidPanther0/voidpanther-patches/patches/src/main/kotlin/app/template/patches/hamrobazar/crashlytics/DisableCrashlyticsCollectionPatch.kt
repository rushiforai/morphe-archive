package app.template.patches.hamrobazar.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val disableCrashlyticsCollectionPatch = patch(
    name = "Disable Hamrobazar Crashlytics collection",
    description = "Disables Crashlytics collection through manifest metadata; crash reporting stops.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("meta-data") {
                setAttribute("android:name", "firebase_crashlytics_collection_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
