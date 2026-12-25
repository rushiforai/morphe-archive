package app.template.patches.ncellapp.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableFirebaseAnalyticsCollectionPatch = patch(
    name = "Disable Ncell Firebase Analytics collection",
    description = "Disables Firebase Analytics collection and automatic screen reporting " +
        "by overriding the existing manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            listOf(
                "firebase_analytics_collection_enabled" to "false",
                "firebase_analytics_collection_deactivated" to "true",
                "google_analytics_automatic_screen_reporting_enabled" to "false",
            ).forEach { (name, value) ->
                application.elementByAttribute("android:name", name)
                    .setAttribute("android:value", value)
            }
        }
    }
}