package app.template.patches.ncellapp.performance

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableFirebasePerformanceCollectionPatch = patch(
    name = "Disable Ncell Firebase Performance collection",
    description = "Disables Firebase Performance monitoring collection by overriding the " +
        "existing manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            listOf(
                "firebase_performance_collection_enabled" to "false",
                "firebase_performance_collection_deactivated" to "true",
            ).forEach { (name, value) ->
                application.elementByAttribute("android:name", name)
                    .setAttribute("android:value", value)
            }
        }
    }
}