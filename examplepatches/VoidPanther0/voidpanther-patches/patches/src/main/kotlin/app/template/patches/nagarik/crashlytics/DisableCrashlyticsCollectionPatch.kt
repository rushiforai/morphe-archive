package app.template.patches.nagarik.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP

@Suppress("unused")
val disableCrashlyticsCollectionPatch = patch(
    name = "Disable Crashlytics crash reporting",
    description = "Adds firebase_crashlytics_collection_enabled=false to the manifest. " +
        "Crash reporting stops, so crashes are no longer sent to Crashlytics.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("meta-data") {
                setAttribute("android:name", "firebase_crashlytics_collection_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
