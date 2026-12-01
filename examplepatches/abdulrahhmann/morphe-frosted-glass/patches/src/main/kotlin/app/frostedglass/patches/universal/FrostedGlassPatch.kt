package app.frostedglass.patches.universal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val INIT_PROVIDER_CLASS = "app.frostedglass.extension.FrostedGlassInitProvider"

@Suppress("unused")
val universalFrostedGlassPatch = patch(
    name = "Universal frosted glass",
    description = "Applies a real-time Android 12+ compositor frosted glass effect with live in-app controls (floating glass button + 3-finger tap).",
    default = false
) {
    // Omitting compatibleWith(...) makes this a universal Morphe patch applicable to any app.
    extendWith("extensions/frosted-glass.mpe")

    execute {
        // Register FrostedGlassInitProvider in AndroidManifest.xml so the hook initializes
        // automatically in any app without needing app-specific fingerprints or patch-time options.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml is missing an <application> element.")

            val alreadyRegistered = manifest.elements("provider").any {
                it.attribute("android:name") == INIT_PROVIDER_CLASS
            }

            if (!alreadyRegistered) {
                val authority = "${packageMetadata.packageName}.frostedglass.init"
                application.appendChild("provider") {
                    setAttribute("android:name", INIT_PROVIDER_CLASS)
                    setAttribute("android:authorities", authority)
                    setAttribute("android:exported", "false")
                    setAttribute("android:initOrder", "999")
                }
            }
        }
    }
}
