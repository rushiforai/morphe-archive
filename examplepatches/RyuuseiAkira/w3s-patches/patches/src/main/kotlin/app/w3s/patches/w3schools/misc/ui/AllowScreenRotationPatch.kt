// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/AllowScreenRotationPatch.kt
package app.w3s.patches.w3schools.misc.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS

internal val VALID_ROTATION_MODES = setOf("unspecified", "fullSensor")

internal fun isValidRotationMode(value: String?): Boolean =
    value?.trim() in VALID_ROTATION_MODES

@Suppress("unused")
val allowScreenRotationPatch = patch(
    name = "Allow screen rotation",
    description = "Removes the portrait orientation lock on MainActivity in AndroidManifest.xml so W3Schools can rotate to landscape and display its responsive side navigation. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val rotationMode by stringOption(
        key = "rotationMode",
        default = "unspecified",
        values = mapOf(
            "Follow system Auto-Rotate (Recommended)" to "unspecified",
            "Force 4-way sensor rotation" to "fullSensor",
        ),
        title = "Rotation mode",
        description = "Android screenOrientation value applied to MainActivity.",
        validator = { isValidRotationMode(it) },
    )

    dependsOn(pairipLicenseBypassPatch)

    execute {
        val mode = rotationMode?.trim()?.takeIf { it in VALID_ROTATION_MODES } ?: "unspecified"
        var updated = false

        resourceXml("AndroidManifest.xml").use { manifest ->
            for (activity in manifest.elements("activity")) {
                val name = activity.attribute("android:name") ?: continue
                if (name == "com.w3schools.app.MainActivity" || name.endsWith(".MainActivity")) {
                    activity.setAttribute("android:screenOrientation", mode)
                    updated = true
                }
            }
        }

        if (!updated) {
            throw PatchException("Could not find MainActivity in AndroidManifest.xml to update android:screenOrientation.")
        }
    }
}
