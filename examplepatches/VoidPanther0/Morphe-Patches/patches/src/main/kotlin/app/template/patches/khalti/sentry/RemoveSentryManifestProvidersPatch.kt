package app.template.patches.khalti.sentry

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_KHALTI

@Suppress("unused")
val removeSentryManifestProvidersPatch = patch(
    name = "Remove Sentry manifest providers",
    description = "Removes Sentry's manifest providers, disabling app-start performance " +
        "instrumentation and NDK crash capture.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_KHALTI)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()

            listOf(
                "io.sentry.android.core.SentryPerformanceProvider",
                "io.sentry.ndk.SentryNdkPreloadProvider",
            ).forEach { provider ->
                application.elementByAttribute("android:name", provider).remove()
            }
        }
    }
}
