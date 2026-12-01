package app.frostedglass.patches.universal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val SPEED_PROVIDER_CLASS = "app.frostedglass.extension.speed.SpeedBoosterInitProvider"

@Suppress("unused")
val universalSpeedBoosterPatch = patch(
    name = "Universal speed & animation booster",
    description = "Speeds up per-app animations (0x / 0.25x / 0.5x / 1x), skips screen transition animations, and fast-forwards Android 12+ splash screens via an in-app Speed tab.",
    default = false
) {
    extendWith("extensions/frosted-glass.mpe")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml is missing an <application> element.")

            val alreadyRegistered = manifest.elements("provider").any {
                it.attribute("android:name") == SPEED_PROVIDER_CLASS
            }

            if (!alreadyRegistered) {
                application.appendChild("provider") {
                    setAttribute("android:name", SPEED_PROVIDER_CLASS)
                    setAttribute("android:authorities", "${packageMetadata.packageName}.speedbooster.init")
                    setAttribute("android:exported", "false")
                    setAttribute("android:initOrder", "997")
                }
            }
        }
    }
}
