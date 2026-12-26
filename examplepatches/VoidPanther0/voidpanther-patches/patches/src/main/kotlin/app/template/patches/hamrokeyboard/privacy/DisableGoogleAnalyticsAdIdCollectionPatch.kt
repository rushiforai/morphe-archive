package app.template.patches.hamrokeyboard.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val disableGoogleAnalyticsAdIdCollectionPatch = patch(
    name = "Disable Google Analytics advertising ID collection",
    description = "Disables Google Analytics advertising ID collection through manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            application.appendChild("meta-data") {
                setAttribute("android:name", "google_analytics_adid_collection_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
