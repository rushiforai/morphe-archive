package app.archivetune.patches.branding

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE_ANY_VERSION
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

private const val DEFAULT_APP_NAME = "ArchiveTune microG"

@Suppress("unused")
val customAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the name shown under the app icon and in the system's app list, so the patched app is " +
        "easy to tell apart from the official one on any phone. The name used inside the app is not changed.",
    default = false,
) {
    // Only the manifest is changed, never code, so this applies to any ArchiveTune version.
    compatibleWith(COMPATIBILITY_ARCHIVETUNE_ANY_VERSION)

    val appName by stringOption(
        key = "appName",
        default = DEFAULT_APP_NAME,
        values = mapOf(
            DEFAULT_APP_NAME to DEFAULT_APP_NAME,
            "ArchiveTune (patched)" to "ArchiveTune (patched)",
        ),
        title = "App name",
        description = "The name shown under the app icon.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        // In a manifest, a label starting with '@' or '?' would be read as a resource reference; escape it.
        val name = appName!!.trim().let { if (it.startsWith("@") || it.startsWith("?")) "\\$it" else it }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            val appLabel = application.attribute("android:label")
                ?: throw PatchException("The app has no label to replace.")

            application.setAttribute("android:label", name)

            // The launcher entries (ArchiveTune has one per selectable app icon) repeat the app's label. Replace
            // only those, so entries with a label of their own keep it. Entries without a label already use the
            // app's, which was just replaced.
            (manifest.elements("activity") + manifest.elements("activity-alias"))
                .filter { it.attribute("android:label") == appLabel }
                .forEach { it.setAttribute("android:label", name) }
        }
    }
}
