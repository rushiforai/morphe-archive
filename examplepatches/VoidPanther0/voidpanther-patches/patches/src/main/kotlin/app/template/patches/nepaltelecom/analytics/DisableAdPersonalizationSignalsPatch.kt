package app.template.patches.nepaltelecom.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

@Suppress("unused")
val disableAdPersonalizationSignalsPatch = patch(
    name = "Disable Google Analytics ad personalization",
    description = "Disables Google Analytics ad personalization signals through manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.appendChild("meta-data") {
                setAttribute("android:name", "google_analytics_default_allow_ad_personalization_signals")
                setAttribute("android:value", "false")
            }
        }
    }
}
