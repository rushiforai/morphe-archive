package app.template.patches.nagarik.analyticscollection

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP

@Suppress("unused")
val disableFirebaseAnalyticsCollectionMetadataPatch = patch(
    name = "Disable Firebase Analytics collection metadata",
    description = "Adds firebase_analytics_collection_enabled=false to the manifest so the " +
        "Analytics SDK does not collect at startup. This is separate from the event-logging patch.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("meta-data") {
                setAttribute("android:name", "firebase_analytics_collection_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
