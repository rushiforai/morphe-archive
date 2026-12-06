package app.bin0culars.patches.reddit.misc.trackers

import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private val MANIFEST_TRACKER_FLAGS = listOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_ssaid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
)

@Suppress("unused")
val disableTrackersPatch =
    patch(
        name = "Disable trackers",
        description = "Stops the AppsFlyer attribution SDK and turns off Firebase Crashlytics, Analytics and Sessions data collection.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.PRIVACY)

        execute {
            AppsFlyerInitFingerprint.method.removeInstruction(
                AppsFlyerInitFingerprint.instructionMatches.first().index,
            )
            AppsFlyerStartFingerprint.method.removeInstruction(
                AppsFlyerStartFingerprint.instructionMatches.first().index,
            )
            disableManifestTrackers()
        }
    }

private fun disableManifestTrackers() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val application = manifest.root.children.firstOrNull { it.tag == "application" }
            ?: throw PatchException("Could not find application element in AndroidManifest.xml")

        for ((name, value) in MANIFEST_TRACKER_FLAGS) {
            val existing = application.children.firstOrNull {
                it.tag == "meta-data" && it.attribute("android:name") == name
            }
            if (existing != null) {
                existing.setAttribute("android:value", value)
            } else {
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            }
        }
    }
}
