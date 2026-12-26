package app.template.patches.ncellapp.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableCrashlyticsCollectionPatch = patch(
    name = "Disable Ncell Crashlytics collection",
    description = "Disables Firebase Crashlytics collection by overriding the existing manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.elementByAttribute("android:name", "firebase_crashlytics_collection_enabled")
                .setAttribute("android:value", "false")
        }
    }
}
