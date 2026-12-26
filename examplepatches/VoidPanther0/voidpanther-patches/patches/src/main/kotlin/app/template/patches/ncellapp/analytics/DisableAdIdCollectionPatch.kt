package app.template.patches.ncellapp.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableAdIdCollectionPatch = patch(
    name = "Disable Ncell advertising ID collection",
    description = "Disables Google Analytics advertising ID collection by overriding the existing manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.elementByAttribute("android:name", "google_analytics_adid_collection_enabled")
                .setAttribute("android:value", "false")
        }
    }
}
