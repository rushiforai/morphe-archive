package app.template.patches.myworldlink.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

@Suppress("unused")
val disableFirebaseAnalyticsCollectionPatch = patch(
    name = "Disable Firebase Analytics collection",
    description = "Disables Firebase Analytics collection by overriding existing manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            listOf(
                "firebase_analytics_collection_enabled" to "false",
                "firebase_analytics_collection_deactivated" to "true",
            ).forEach { (name, value) ->
                application.elementByAttribute("android:name", name)
                    .setAttribute("android:value", value)
            }
        }
    }
}
