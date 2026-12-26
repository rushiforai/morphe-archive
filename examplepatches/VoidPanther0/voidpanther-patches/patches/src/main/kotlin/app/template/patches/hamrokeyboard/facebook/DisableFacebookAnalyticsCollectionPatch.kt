package app.template.patches.hamrokeyboard.facebook

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val disableFacebookAnalyticsCollectionPatch = patch(
    name = "Disable Facebook SDK analytics collection",
    description = "Disables Facebook SDK auto-initialization, automatic app event logging, and advertiser ID collection through manifest metadata.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            application.appendChild("meta-data") {
                setAttribute("android:name", "com.facebook.sdk.AutoInitEnabled")
                setAttribute("android:value", "false")
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "com.facebook.sdk.AutoLogAppEventsEnabled")
                setAttribute("android:value", "false")
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "com.facebook.sdk.AdvertiserIDCollectionEnabled")
                setAttribute("android:value", "false")
            }
        }
    }
}
