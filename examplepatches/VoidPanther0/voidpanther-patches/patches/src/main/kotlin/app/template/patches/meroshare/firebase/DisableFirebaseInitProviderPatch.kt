package app.template.patches.meroshare.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableFirebaseInitProviderPatch = patch(
    name = "Disable Firebase init provider",
    description = "Disables FirebaseInitProvider so Firebase services do not auto-initialize at app startup.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            application.elementByAttribute("android:name", "com.google.firebase.provider.FirebaseInitProvider")
                .setAttribute("android:enabled", "false")
        }
    }
}
