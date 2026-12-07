package fr.jakubiak.patches.backnavigation

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import fr.jakubiak.patches.shared.Constants.COMPATIBILITY_REMARKABLE

private const val BACK_CALLBACK = "android:enableOnBackInvokedCallback"

@Suppress("unused")
val fixBackNavigationPatch = patch(
    name = "Fix back navigation",
    description = "Makes the system back button and gesture go back inside the app " +
        "instead of closing it on Android 16 and later.",
) {
    compatibleWith(COMPATIBILITY_REMARKABLE)

    execute {
        // The app targets API 36, so Android 16+ stops sending the back key to it unless it opts
        // out of predictive back. Its Qt UI only listens for that key, so the activity just closes.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").single()
            val activities = application.children("activity")
            if ((activities + application).any { it.hasAttribute(BACK_CALLBACK) }) {
                throw PatchException("The app already declares $BACK_CALLBACK")
            }
            application.setAttribute(BACK_CALLBACK, "false")
        }
    }
}
