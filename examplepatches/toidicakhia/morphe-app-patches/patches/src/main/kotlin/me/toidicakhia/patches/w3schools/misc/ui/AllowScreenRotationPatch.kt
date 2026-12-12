// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/AllowScreenRotationPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import org.w3c.dom.Document
import org.w3c.dom.Element

internal val VALID_ROTATION_MODES = setOf("unspecified", "fullSensor")

internal fun isValidRotationMode(value: String?): Boolean =
    value?.trim() in VALID_ROTATION_MODES

internal fun applyScreenRotationToManifest(doc: Document, mode: String): Boolean {
    var updated = false
    val activities = doc.getElementsByTagName("activity")
    for (i in 0 until activities.length) {
        val activity = activities.item(i) as? Element ?: continue
        val name = activity.getAttribute("android:name")
        if (name == "com.w3schools.app.MainActivity" || name.endsWith(".MainActivity")) {
            activity.setAttribute("android:screenOrientation", mode)
            updated = true
        }
    }
    return updated
}

@Suppress("unused")
val allowScreenRotationPatch = resourcePatch(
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
        val updated = document("AndroidManifest.xml").use { manifest ->
            applyScreenRotationToManifest(manifest, mode)
        }

        if (!updated) {
            throw PatchException("Could not find MainActivity in AndroidManifest.xml to update android:screenOrientation.")
        }
    }
}
