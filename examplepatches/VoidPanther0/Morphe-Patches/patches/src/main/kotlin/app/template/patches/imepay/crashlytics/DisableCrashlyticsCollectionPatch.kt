package app.template.patches.imepay.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_IME_PAY

@Suppress("unused")
val disableCrashlyticsCollectionPatch = patch(
    name = "Disable IME Pay Crashlytics collection",
    description = "Disables Crashlytics collection through manifest metadata; crash reporting stops.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_IME_PAY)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("meta-data") {
                setAttribute("android:name", "firebase_crashlytics_collection_enabled")
                setAttribute("android:value", "false")
            }
        }
    }
}